import subprocess
from pathlib import Path

GREEN = "\033[0;32m"
RESET = "\033[0m"

def shaders(disabled: bool):
    if disabled:
        return
    Path("build/shaderpacks").mkdir(parents=True, exist_ok=True)
    try:
        subprocess.run(
            ["zip", "-r", "-9", "build/shaderpacks/IterationT-Abhorrence.zip", "shaders"],
            stdout=subprocess.DEVNULL,
            check=True
        )
    except subprocess.CalledProcessError as e:
        raise e