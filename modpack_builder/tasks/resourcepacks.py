import subprocess
from pathlib import Path

GREEN = "\033[0;32m"
RESET = "\033[0m"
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

    subprocess.run(
        ["zip", "-r", "-9", saving_path, "."],
        stdout=subprocess.DEVNULL,
        cwd="resourcepacks/AE2Textures/",
        check=True
    )

    if release:
        saving_path = "../../build/mrpack/overrides/resourcepacks/Abhorrence.zip"
    else:
        saving_path = "../../build/resourcepacks/Abhorrence.zip"

    messages.put((THREAD, "Zipping Abhorrence resources..."))

    subprocess.run(
        ["zip", "-r", "-9", saving_path, "."],
        stdout=subprocess.DEVNULL,
        cwd="resourcepacks/Abhorrence/",
        check=True
    )