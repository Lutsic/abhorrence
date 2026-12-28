import subprocess
from pathlib import Path
import shutil
import time

GREEN = "\033[0;32m"
RESET = "\033[0m"
BOLD_RED = "\033[1;31m"
THREAD = 6

def asm(disabled: bool, messages, release=False):
    if disabled:
        messages.put((THREAD, f"{GREEN}IDLE{RESET}"))
        return

    if release:
        saving_path = "build/mrpack/overrides/abhorrence/native/"
        Path("build/mrpack/overrides/abhorrence/native/").mkdir(parents=True, exist_ok=True)
    else:
        saving_path = "build/abhorrence/native/"
        Path("build/abhorrence/native/").mkdir(parents=True, exist_ok=True)


    messages.put((THREAD, "Compiling ASM native Rust library..."))

    try:
        with open("build/build_logs/asm.log", "w") as log:
            subprocess.run(
                ["cargo", "build", "--release"],
                stdout=log,
                stderr=log,
                cwd="asm",
                check=True
            )
    except Exception as e:
        messages.put((THREAD, f"{BOLD_RED}TASK FAILED{RESET}"))

    files = {
        Path("asm/target/release/abhorrence_asm.dll"),
        Path("asm/target/release/libabhorrence_asm.so"),
        Path("asm/target/release/libabhorrence_asm.dylib")
    }

    for file in files:
        if file.is_file():
            shutil.copy2(file, saving_path)

    messages.put((THREAD, f"{GREEN}IDLE{RESET}"))
    return