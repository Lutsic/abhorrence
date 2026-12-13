import subprocess
from pathlib import Path
import shutil

GREEN = "\033[0;32m"
RESET = "\033[0m"

def chemistry(disabled: bool):
    if disabled:
        return [3, f"{GREEN}IDLE{RESET}"]
    try:
        subprocess.run(
            ["./gradlew", "build"],
            stdout=subprocess.DEVNULL,
            cwd="chemistry",
            check=True
        )
    except subprocess.CalledProcessError as e:
        raise e
    Path("build/mods").mkdir(parents=True, exist_ok=True)
    jars = list(Path("chemistry/build/libs").glob("chemistry-*.jar"))

    if not jars:
        error_message()

    for jar in jars:
        shutil.copy2(jar, "build/mods/")
    return [3, f"{GREEN}IDLE{RESET}"]