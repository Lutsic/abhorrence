import subprocess
import time
from pathlib import Path

GREEN = "\033[0;32m"
RESET = "\033[0m"
BOLD_RED = "\033[1;31m"
THREAD = 2

def shaders(disabled: bool, messages, release=False):
    if disabled:
        return

    if release:
        saving_path = "build/mrpack/overrides/shaderpacks/IterationT-Abhorrence.zip"
        Path("build/mrpack/overrides/shaderpacks").mkdir(parents=True, exist_ok=True)
    else:
        saving_path = "build/shaderpacks/IterationT-Abhorrence.zip"
        Path("build/shaderpacks").mkdir(parents=True, exist_ok=True)

    messages.put((THREAD, "Zipping Shaders..."))

    try:
        with open("build/build_logs/shaders.log", "w") as log:
            subprocess.run(
                ["zip", "-r", "-9", saving_path, "shaders"],
                stdout=log,
                stderr=log,
                check=True
            )
    except Exception as e:
        messages.put((THREAD, f"{BOLD_RED}TASK FAILED{RESET}"))
