import json
import requests
from pathlib import Path

GREEN = "\033[0;32m"
RESET = "\033[0m"
THREAD = 5

def download_file(url: str, path: str):
     with requests.get(url, stream=True, timeout=(10, 60)) as response:
        response.raise_for_status()

        with open(path, "wb") as file:
            for chunk in response.iter_content(chunk_size=1024 * 1024):
                if not chunk:
                    continue

                file.write(chunk)

def external(disabled: bool, messages, release=False):
    if disabled:
        messages.put((THREAD, f"{GREEN}IDLE{RESET}"))
        return

    if release:
        build_dir = Path("build/mrpack/overrides")
    else:
        build_dir = Path("build")

    with open("modpack_builder/modrinth.index.json", "r", encoding="utf-8") as file:
        modrith_index = json.load(file)

    with open("modpack_builder/other.index.json", "r", encoding="utf-8") as file:
        other_index = json.load(file)

    total = 0
    current = 0
    for mod in other_index["files"]:
        total += 1

    if not release:
        for mod in modrith_index["files"]:
            total += 1

        for mod in modrith_index["files"]:
            current += 1
            messages.put((THREAD, f"Downloading {current}/{total}..."))
            url = mod["downloads"][0]
            path = build_dir / mod["path"]

            path.parent.mkdir(parents=True, exist_ok=True)

            download_file(url, str(path))

    for mod in other_index["files"]:
        current += 1
        messages.put((THREAD, f"Downloading {current}/{total}..."))
        url = mod["downloads"][0]
        path = build_dir / mod["path"]

        path.parent.mkdir(parents=True, exist_ok=True)

        download_file(url, str(path))

    messages.put((THREAD, f"{GREEN}IDLE{RESET}"))
    return
    