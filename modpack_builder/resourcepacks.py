import subprocess
from pathlib import Path

GREEN = "\033[0;32m"
RESET = "\033[0m"

def resourcepacks(disabled: bool):
    if disabled:
        return
    Path("build/resourcepacks").mkdir(parents=True, exist_ok=True)
    try:
        subprocess.run(
            ["zip", "-r", "-9", "../../build/resourcepacks/AE2 textures backport.zip", "."],
            stdout=subprocess.DEVNULL,
            cwd="resourcepacks/AE2Textures/",
            check=True
        )
    except subprocess.CalledProcessError as e:
        raise e