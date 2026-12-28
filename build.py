import argparse
import time
import shutil
from pathlib import Path
import sys
from concurrent.futures import ThreadPoolExecutor
import os
import traceback
import json
import subprocess
import queue

from modpack_builder.tasks.chemistry import chemistry
from modpack_builder.tasks.shaders import shaders
from modpack_builder.tasks.resourcepacks import resourcepacks
from modpack_builder.tasks.core import core
from modpack_builder.tasks.external import external
from modpack_builder.tasks.asm import asm

from modpack_builder.prism import launch_instance

start_time = time.perf_counter()

SCRIPT_DIR = Path(__file__).resolve().parent
os.chdir(SCRIPT_DIR)

#ANSI ESCAPE CODES
RESET = "\033[0m"
BOLD_GREEN = "\033[1;32m"
GREEN = "\033[0;32m"
BOLD_RED = "\033[1;31m"
BOLD = "\033[1m"
BOLD_YELLOW = "\033[1;33m"

CLEAR_LINE = "\033[2K"
CLEAR_BELOW = "\033[J"
CURSOR_UP_6 = "\033[6A"

#ARGUMENTS
parser = argparse.ArgumentParser(description="Build tool for Abhorrence")
parser.add_argument("-target", help="Target .minecraft directory")
parser.add_argument("--no_resourcepacks", action="store_true")
parser.add_argument("--no_chemistry", action="store_true")
parser.add_argument("--no_core", action="store_true")
parser.add_argument("--no_external", action="store_true")
parser.add_argument("--no_shaders", action="store_true")
parser.add_argument("--no_asm", action="store_true")
parser.add_argument("--run", action="store_true")
parser.add_argument("--no_run", action="store_true")
parser.add_argument("--release", action="store_true")
parser.add_argument("--v", action="store_true")

args = parser.parse_args()

def get_target_dir(target_from_args):
    found = False
    target_folder = ""

    if target_from_args is not None:
        found = True
        target_folder = target_from_args
        if not Path(target_folder).is_dir():
            raise ValueError(f"{target_folder} is not a valid directory.")

    if not found:
        with open("build.config.json", "r") as f:
            for line in f:
                if not line or line.startswith("#"):
                    continue
                if not found:
                    if Path(line.strip()).is_dir():
                        target_folder = line.strip()
                        found = True
                        break
            if not found:
                print(f"\n{BOLD_RED}Error:{RESET}")
                print("No valid target directory is specified!")
                print(f"\n\n{BOLD_RED}BUILD FAILED{RESET} in {time.perf_counter() - start_time:.2f} seconds.")

    return target_folder

def get_config(args):
    with open("build.config.json", "r", encoding="utf-8") as file:
        config = json.load(file)

    if args.target is not None:
        config["target_dir"] = args.target
    if args.no_resourcepacks: config["no_resourcepacks"] = True
    if args.no_shaders: config["no_shaders"] = True
    if args.no_core: config["no_core"] = True
    if args.no_chemistry: config["no_chemistry"] = True
    if args.no_external: config["no_external"] = True
    if args.no_asm: config["no_asm"] = True

    if args.no_run:
        config["run"] = False
    elif args.run:
        config["run"] = True

    return config




class Progress:
    def __init__(self):
        self.thread1_status = f"{GREEN}IDLE{RESET}"
        self.thread2_status = f"{GREEN}IDLE{RESET}"
        self.thread3_status = f"{GREEN}IDLE{RESET}"
        self.thread4_status = f"{GREEN}IDLE{RESET}"
        self.thread5_status = f"{GREEN}IDLE{RESET}"
        self.thread6_status = f"{GREEN}IDLE{RESET}"

    def update(self, thread: int, status: str):
        if thread == 1:
            self.thread1_status = status
        elif thread == 2:
            self.thread2_status = status
        elif thread == 3:
            self.thread3_status = status
        elif thread == 4:
            self.thread4_status = status
        elif thread == 5:
            self.thread5_status = status
        elif thread == 6:
            self.thread6_status = status
        print(CURSOR_UP_6, end="")
        print(CLEAR_BELOW, end="")
        print(f"> {self.thread1_status}\n> {self.thread2_status}\n> {self.thread3_status}\n> {self.thread4_status}\n> {self.thread5_status}\n> {self.thread6_status}", flush=True)




def dev_build(config):
    def resourcepacks_and_shaders():
        resourcepacks(config["no_resourcepacks"], messages)
        shaders(config["no_shaders"], messages)
        messages.put((2, f"{GREEN}IDLE{RESET}"))

    target_folder = Path(config["target_dir"])

    progress = Progress()
    messages = queue.Queue()

    print("Target directory:", target_folder, end="\n\n")
    print(f"{BOLD}Building Abhorrence modpack...{RESET}", end="\n\n\n\n\n\n")
    progress.update(1, "Preparing build directory...")

    shutil.rmtree("build", ignore_errors=True)

    Path("build").mkdir(parents=True, exist_ok=True)
    Path("build/build_logs").mkdir(parents=True, exist_ok=True)

    progress.update(1, "Copying game files to build...")
    shutil.copytree(
        Path("game_files"),
        Path("build/"),
        dirs_exist_ok=True,
        copy_function=shutil.copy2
    )
    Path("build/mods/credits.md").unlink(missing_ok=True)

    progress.update(1,  f"{GREEN}IDLE{RESET}")

    try:
        with ThreadPoolExecutor(max_workers=5) as executor:
            futures = [
                executor.submit(resourcepacks_and_shaders),
                executor.submit(chemistry, config["no_chemistry"], messages),
                executor.submit(core, config["no_core"], messages),
                executor.submit(external, config["no_external"], messages),
                executor.submit(asm, config["no_asm"], messages),
            ]

            while any(not f.done() for f in futures) or not messages.empty():
                try:
                    thread, status = messages.get(timeout=0.1)
                    if status == f"{BOLD_RED}TASK FAILED{RESET}":
                        progress.update(thread, status)
                        print(f"\n{BOLD_RED}Task in thread #{thread} failed!{RESET}")
                        print(f"\n{BOLD_YELLOW}Check build logs at:{RESET} build/build_logs/")
                        print(f"\n{BOLD_RED}BUILD FAILED{RESET} in {time.perf_counter() - start_time:.2f} seconds.")
                        sys.exit(1)
                    progress.update(thread, status)
                except queue.Empty:
                    continue

            for future in futures:
                future.result()

    except Exception as e:
        print(f"\n{BOLD_RED}Error:{RESET}")
        traceback.print_exc()
        print(f"\n\n{BOLD_YELLOW}Check build logs at:{RESET} build/build_logs/")
        print(f"\n\n{BOLD_RED}INTERNAL ERROR{RESET}")
        print(f"\n{BOLD_RED}BUILD FAILED{RESET} in {time.perf_counter() - start_time:.2f} seconds.")
        sys.exit(1)

    progress.update(1,  f"Copying build to target directory...")
    shutil.copytree(
        Path("build"),
        Path(target_folder),
        dirs_exist_ok=True,
        copy_function=shutil.copy2
    )
    progress.update(1,  f"{GREEN}IDLE{RESET}")
    print(f"\n{BOLD_GREEN}BUILD SUCCESSFUL{RESET} in {time.perf_counter() - start_time:.2f} seconds.")




def release_build(config):
    def resourcepacks_and_shaders():
        resourcepacks(config["no_resourcepacks"], messages, release=True)
        shaders(config["no_shaders"], messages, release=True)
        messages.put((2, f"{GREEN}IDLE{RESET}"))

    progress = Progress()
    messages = queue.Queue()
    print(f"Building a release build to {BOLD}build/Abhorrence-{config["release_version"]}.mrpack{RESET}", end="\n\n")
    print(f"{BOLD}Building Abhorrence modpack...{RESET}", end="\n\n\n\n\n\n")
    progress.update(1, "Preparing build directory...")

    shutil.rmtree("build", ignore_errors=True)

    Path("build/mrpack/overrides/").mkdir(parents=True, exist_ok=True)

    progress.update(1, "Copying game files to build...")
    shutil.copytree(
        Path("game_files"),
        Path("build/mrpack/overrides/"),
        dirs_exist_ok=True,
        copy_function=shutil.copy2
    )
    Path("build/mrpack/overrides/mods/credits.md").unlink(missing_ok=True)

    progress.update(1,  f"{GREEN}IDLE{RESET}")

    try:
        with ThreadPoolExecutor(max_workers=5) as executor:
            futures = [
                executor.submit(resourcepacks_and_shaders),
                executor.submit(chemistry, config["no_chemistry"], messages, release=True),
                executor.submit(core, config["no_core"], messages, release=True),
                executor.submit(external, config["no_external"], messages, release=True),
                executor.submit(asm, config["no_asm"], messages, release=True),
            ]

            while any(not f.done() for f in futures) or not messages.empty():
                try:
                    thread, status = messages.get(timeout=0.1)
                    if status == f"{BOLD_RED}TASK FAILED{RESET}":
                        progress.update(thread, status)
                        print(f"\n{BOLD_RED}Task in thread #{thread} failed!{RESET}")
                        print(f"\n{BOLD_YELLOW}Check build logs at:{RESET} build/build_logs/")
                        print(f"\n{BOLD_RED}BUILD FAILED{RESET} in {time.perf_counter() - start_time:.2f} seconds.")
                        sys.exit(1)
                    progress.update(thread, status)
                except queue.Empty:
                    continue

            for future in futures:
                future.result()

    except Exception as e:
        print(f"\n{BOLD_RED}Error:{RESET}")
        traceback.print_exc()
        print(f"\n\n{BOLD_YELLOW}Check build logs at:{RESET} build/build_logs/")
        print(f"\n\n{BOLD_RED}INTERNAL ERROR{RESET}")
        print(f"\n{BOLD_RED}BUILD FAILED{RESET} in {time.perf_counter() - start_time:.2f} seconds.")
        sys.exit(1)

    progress.update(1, "Copying modrinth index...")
    shutil.copy2(
        "modpack_builder/modrinth.index.json",
        "build/mrpack/modrinth.index.json"
    )
    progress.update(1, "Zipping final mrpack...")
    try:
        subprocess.run(
            ["zip", "-r", "-9", f"../Abhorrence-{config["release_version"]}.mrpack", "."],
            stdout=subprocess.DEVNULL,
            cwd="build/mrpack",
            check=True
        )
    except Exception as e:
        print(f"\n{BOLD_RED}Error:{RESET}")
        traceback.print_exc()
        print(f"\n\n{BOLD_RED}BUILD FAILED{RESET} in {time.perf_counter() - start_time:.2f} seconds.")
        sys.exit(1)

    progress.update(1,  f"{GREEN}IDLE{RESET}")
    print(f"\n{BOLD_GREEN}BUILD SUCCESSFUL{RESET} in {time.perf_counter() - start_time:.2f} seconds.")




if __name__ == "__main__":
    config = get_config(args)

    if args.release:
        release_build(config)
    else:
        dev_build(config)
        if config["run"]:
            if config["prism_integration"]:
                launch_instance(config["instance"])
            else:
                print(f"{BOLD_YELLOW}[WARN] Run option enabled while Prism Integration is disabled{RESET}")
                print(f"{BOLD_YELLOW}[WARN] Skipped launching the game!{RESET}")