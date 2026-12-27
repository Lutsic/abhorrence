import subprocess
from pathlib import Path
import shutil

GREEN = "\033[0;32m"
RESET = "\033[0m"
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
        subprocess.run(
            ["cargo", "build", "--release"],
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
            cwd="asm",
            check=True
        )
    except subprocess.CalledProcessError as e:
        raise e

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