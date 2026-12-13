import subprocess
from pathlib import Path
import shutil

GREEN = "\033[0;32m"
RESET = "\033[0m"

def core(disabled: bool):

    if disabled:
        return [4, f"{GREEN}IDLE{RESET}"]
    try:
        subprocess.run(
            ["./gradlew", "build"],
            stdout=subprocess.DEVNULL,
            cwd="core",
            check=True
        )
    except subprocess.CalledProcessError as e:
        error_message()
    Path("build/mods").mkdir(parents=True, exist_ok=True)
    jars = list(Path("core/build/libs").glob("abhorrence-*.jar"))

    if not jars:
        error_message()

    for jar in jars:
        shutil.copy2(jar, "build/mods/")

    return [4, f"{GREEN}IDLE{RESET}"]