import subprocess
from pathlib import Path
import shutil
import time

GREEN = "\033[0;32m"
RESET = "\033[0m"
BOLD_RED = "\033[1;31m"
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
        with open("build/build_logs/chemistry.log", "w") as log:
            subprocess.run(
                ["./gradlew", "build"],
                stdout=log,
                stderr=log,
                cwd="chemistry",
                check=True
            )
    except Exception as e:
        messages.put((THREAD, f"{BOLD_RED}TASK FAILED{RESET}"))


    jars = list(Path("chemistry/build/libs").glob("chemistry-*.jar"))

    if not jars:
        error_message()

    for jar in jars:
        shutil.copy2(jar, saving_path)

    messages.put((THREAD, f"{GREEN}IDLE{RESET}"))
    return