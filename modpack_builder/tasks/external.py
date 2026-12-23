import json
import requests
from pathlib import Path

GREEN = "\033[0;32m"
RESET = "\033[0m"

def download_file(url: str, path: str):
     with requests.get(url, stream=True, timeout=(10, 60)) as response:
        response.raise_for_status()

        with open(path, "wb") as file:
            for chunk in response.iter_content(chunk_size=1024 * 1024):
                if not chunk:
                    continue

                file.write(chunk)

def external(disabled: bool, release=False):
    if disabled:
        return [5, f"{GREEN}IDLE{RESET}"]
    if release:
        build_dir = Path("build/mrpack/overrides")
    else:
        build_dir = Path("build")

    with open("modpack_builder/modrinth.index.json", "r", encoding="utf-8") as file:
        modrith_index = json.load(file)

    with open("modpack_builder/other.index.json", "r", encoding="utf-8") as file:
        other_index = json.load(file)

    if not release:
        for mod in modrith_index["files"]:
            url = mod["downloads"][0]
            path = build_dir / mod["path"]

            path.parent.mkdir(parents=True, exist_ok=True)

            download_file(url, str(path))

    for mod in other_index["files"]:
        url = mod["downloads"][0]
        path = build_dir / mod["path"]

        path.parent.mkdir(parents=True, exist_ok=True)

        download_file(url, str(path))

    return [5, f"{GREEN}IDLE{RESET}"]
    