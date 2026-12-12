import subprocess
import argparse
import time
import shutil
from pathlib import Path
import sys
import importlib.util

start_time = time.perf_counter()

#ANSI ESCAPE CODES
RESET = "\033[0m"
BOLD_GREEN = "\033[1;32m"
GREEN = "\033[0;32m"
BOLD_RED = "\033[1;31m"
BOLD = "\033[1m"

CLEAR_LINE = "\033[2K"
CURSOR_UP_2 = "\033[2A"

#ARGUMENTS
parser = argparse.ArgumentParser(description="Build tool for Abhorrence")
parser.add_argument("-target", help="Target .minecraft directory")
parser.add_argument("--no_resourcepacks", action="store_true")
parser.add_argument("--no_chemistry", action="store_true")
parser.add_argument("--no_core", action="store_true")
parser.add_argument("--no_external", action="store_true")
parser.add_argument("--no_shaders", action="store_true")

args = parser.parse_args()

found = False
target_folder = ""

if args.target is not None:
    found = True
    target_folder = args.target
    if not Path(target_folder).is_dir():
        raise ValueError(f"{target_folder} is not a valid directory.")

with open("build.config", "r") as f:
    for line in f:
        if line[0] == "#" or line == "\n":
            continue
        if not found:
            if Path(line.strip()).is_dir():
                target_folder = line.strip()
                found = True
                break
    if not found:
        raise ValueError("Valid target folder path not found in build.config file.")

def update_progress(stage: int, text=""):
    total = 6
    full = int(10/total * stage)
    empty = 10 - full
    print(CLEAR_LINE, end="")
    print(f"{CURSOR_UP_2}{CLEAR_LINE}<{f"{GREEN}={RESET}" * full}{"-" * empty}> {BOLD}{stage}/{total}{RESET}")
    if text != "":
        print(f"{CLEAR_LINE} {BOLD} {text}{RESET}")

def error_message():
    print(f"\n\n{BOLD_RED}BUILD FAILED{RESET} in {time.perf_counter() - start_time:.2f} seconds.")
    sys.exit(1)

print("Target directory:", target_folder, end="\n\n")
print("Building Abhorrence Modpack\n\n")

update_progress(0, "Deleting old build directory...")
shutil.rmtree("build", ignore_errors=True)

update_progress(0, "Creating build directory...")
Path("build").mkdir(parents=True, exist_ok=True)

update_progress(0, "Copying game files...")
shutil.copytree(
    Path("game_files"),
    Path("build/"),
    dirs_exist_ok=True,
    copy_function=shutil.copy2
)

if not args.no_resourcepacks:
    update_progress(1, "Creating resourcepacks directory...")
    Path("build/resourcepacks").mkdir(parents=True, exist_ok=True)
    update_progress(1, "Zipping AE2 textures backport...")
    try:
        subprocess.run(
        ["zip", "-r", "-9", "../../build/resourcepacks/AE2 textures backport.zip", "."],
        stdout=subprocess.DEVNULL,
        cwd="resourcepacks/AE2Textures/",
        check=True
        )
    except subprocess.CalledProcessError as e:
        error_message()
    update_progress(2, "Added AE2 textures backport to build")

if not args.no_shaders:
    update_progress(2, "Creating shaderpacks directory...")
    Path("build/shaderpacks").mkdir(parents=True, exist_ok=True)
    update_progress(2, "Zipping iterationT 3.2.0 Abhorrence...")
    try:
        subprocess.run(
        ["zip", "-r", "-9", "build/shaderpacks/IterationT-Abhorrence.zip", "shaders"],
        stdout=subprocess.DEVNULL,
        check=True
        )
    except subprocess.CalledProcessError as e:
        error_message()
    update_progress(3, "Added iterationT 3.2.0 Abhorrence to build")

if not args.no_chemistry:
    update_progress(3, "Compiling chemistry mod...")
    try:
        subprocess.run(
        ["./gradlew", "build"],
        stdout=subprocess.DEVNULL,
        cwd="chemistry",
        check=True
        )
    except subprocess.CalledProcessError as e:
        error_message()
    update_progress(3, "Copying chemistry mod to build...")
    Path("build/mods").mkdir(parents=True, exist_ok=True)
    jars = list(Path("chemistry/build/libs").glob("chemistry-*.jar"))

    if not jars:
        error_message()

    for jar in jars:
        shutil.copy2(jar, "build/mods/")
    update_progress(4, "Added chemistry mod to build")

if not args.no_core:
    update_progress(4, "Compiling core mod...")
    try:
        subprocess.run(
            ["./gradlew", "build"],
            stdout=subprocess.DEVNULL,
            cwd="core",
            check=True
        )
    except subprocess.CalledProcessError as e:
        error_message()
    update_progress(4, "Copying core mod to build...")
    Path("build/mods").mkdir(parents=True, exist_ok=True)
    jars = list(Path("core/build/libs").glob("abhorrence-*.jar"))

    if not jars:
        error_message()

    for jar in jars:
        shutil.copy2(jar, "build/mods/")
    update_progress(5, "Added core mod to build")

if not args.no_external:
    update_progress(5, "Copying external mods to build...")
    update_progress(5, "")
    try:
        subprocess.run(
        ["python", "modpack_builder/external.py"],
        check=True
        )
    except subprocess.CalledProcessError as e:
        error_message()
    update_progress(5, "Added external mods to build")

Path("build/mods/credits.md").unlink()
update_progress(6, "Copying build to target directory...")
shutil.copytree(
    Path("build"),
    Path(target_folder),
    dirs_exist_ok=True,
    copy_function=shutil.copy2
)
update_progress(6, "Finishing...")
print(f"\n{BOLD_GREEN}BUILD SUCCESSFUL{RESET} in {time.perf_counter() - start_time:.2f} seconds.")