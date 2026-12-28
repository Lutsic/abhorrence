import subprocess
from pathlib import Path
import time

GREEN = "\033[0;32m"
RESET = "\033[0m"
BOLD_RED = "\033[1;31m"
THREAD = 2

def resourcepacks(disabled: bool, messages, release=False):
    if disabled:
        return

    if release:
        saving_path = "../../build/mrpack/overrides/resourcepacks/AE2 textures backport.zip"
        Path("build/mrpack/overrides/resourcepacks").mkdir(parents=True, exist_ok=True)
    else:
        saving_path = "../../build/resourcepacks/AE2 textures backport.zip"
        Path("build/resourcepacks").mkdir(parents=True, exist_ok=True)

    messages.put((THREAD, "Zipping AE2Textures..."))

    try:
        with open("build/build_logs/ae2textures.log", "w") as log:
            subprocess.run(
                ["zip", "-r", "-9", saving_path, "."],
                stdout=log,
                stderr=log,
                cwd="resourcepacks/AE2Textures/",
                check=True
            )
    except Exception as e:
        messages.put((THREAD, f"{BOLD_RED}TASK FAILED{RESET}"))

    if release:
        saving_path = "../../build/mrpack/overrides/resourcepacks/Abhorrence.zip"
    else:
        saving_path = "../../build/resourcepacks/Abhorrence.zip"

    messages.put((THREAD, "Zipping Abhorrence resources..."))

    try:
        with open("build/build_logs/abhorrence_resources.log", "w") as log:
            subprocess.run(
                ["zip", "-r", "-9", saving_path, "."],
                stdout=log,
                stderr=log,
                cwd="resourcepacks/Abhorrence/",
                check=True
            )
    except Exception as e:
        messages.put((THREAD, f"{BOLD_RED}TASK FAILED{RESET}"))