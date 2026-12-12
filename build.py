import subprocess
import os
import argparse
import time
import shutil
from pathlib import Path
import sys

start_time = time.perf_counter()

parser = argparse.ArgumentParser(
    description="Build tool for Abhorrence"
)

parser.add_argument(
    "-target",
    help="Target .minecraft directory"
)

parser.add_argument(
    "--no_resourcepacks",
    action="store_true"
)

parser.add_argument(
    "--no_chemistry",
    action="store_true"
)

parser.add_argument(
    "--no_core",
    action="store_true"
)

parser.add_argument(
    "--no_external",
    action="store_true"
)

parser.add_argument(
    "--no_shaders",
    action="store_true"
)

args = parser.parse_args()

found = False
target_folder = ""

if args.target != None:
    found = True
    target_folder = args.target
    if not os.path.isdir(target_folder):
        raise ValueError(f"{target_folder} is not a valid directory.")

with open("build.config", "r") as f:
    for line in f:
        if line[0] == "#" or line == "\n":
            continue
        if not found:
            if os.path.isdir(line.strip()):
                target_folder = line.strip()
                found = True
                break
    if not found:
        raise ValueError("Valid target .minecraft folder path not found in build.config file.")

def update_progress(stage, text=""):
    total = 6
    full = 10/total * stage
    empty = 10 - full
    print("\033[2A", end="")
    print(f"\033[2K<{"\033[0;32m=\033[0m" * int(full)}{"-" * int(empty)}> \033[1m{stage}/{total}\033[0m")
    if text != "":
        print(f"\033[2K \033[1m> {text}\033[0m")

def error_message():
    print(f"\n\n\033[1;31mBuild failed\033[0m in {time.perf_counter() - start_time:.2f} seconds.")
    sys.exit(1)

print("Target directory:", target_folder, end="\n\n")
print("Building Abhorrence Modpack\n")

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

os.remove("build/mods/credits.md")
update_progress(6, "Copying build to target directory...")
shutil.copytree(
    Path("build"),
    Path(target_folder),
    dirs_exist_ok=True,
    copy_function=shutil.copy2
)
update_progress(6, "")
print(f"\n\n\033[1;32mBUILD SUCCESSFUL\033[0m in {time.perf_counter() - start_time:.2f} seconds.")