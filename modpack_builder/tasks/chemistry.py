import subprocess
from pathlib import Path
import shutil

GREEN = "\033[0;32m"
RESET = "\033[0m"
THREAD = 3

def chemistry(disabled: bool, messages, release=False):
    if disabled:
        messages.put((THREAD, f"{GREEN}IDLE{RESET}"))
        return

    if release:
        saving_path = "build/mrpack/overrides/mods/"
        Path("build/mrpack/overrides/mods").mkdir(parents=True, exist_ok=True)
    else:
        saving_path = "build/mods/"
        Path("build/mods").mkdir(parents=True, exist_ok=True)

    messages.put((THREAD, "Compiling chemistry module..."))

    try:
        subprocess.run(
            ["./gradlew", "build"],
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
            cwd="chemistry",
            check=True
        )
    except subprocess.CalledProcessError as e:
        raise e

    jars = list(Path("chemistry/build/libs").glob("chemistry-*.jar"))

    if not jars:
        error_message()

    for jar in jars:
        shutil.copy2(jar, saving_path)

    messages.put((THREAD, f"{GREEN}IDLE{RESET}"))
    return