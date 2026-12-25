"""Convert base recipes from the pinned Sifter release into 26.1.2 datapack JSON."""
import hashlib
import json
import sys
from pathlib import Path
from zipfile import ZipFile

SOURCE_HASH = "79868995cab8e0002ee27245450b24f22ed84d87296bb93fdab312d02c178cbc"
ROOT = Path(__file__).resolve().parents[1] / "src/main/resources"


def ingredient(value):
    if isinstance(value, list):
        return [ingredient(entry) for entry in value]
    if isinstance(value, dict):
        if set(value) == {"item"}:
            return value["item"]
        if set(value) == {"tag"}:
            return "#" + value["tag"]
    return value


def write(path, data):
    target = ROOT / path
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n")


def convert(original):
    if hashlib.file_digest(original.open("rb"), "sha256").hexdigest() != SOURCE_HASH:
        raise SystemExit("Expected the official Create Sifting 2.3.0 JAR")
    with ZipFile(original) as archive:
        for name in archive.namelist():
            if not name.startswith("data/createsifter/recipe/") or not name.endswith(".json"):
                continue
            folder = name.split("/")[3]
            if folder not in {"crafting", "sifting", "milling"} or "/compat/" in name:
                continue
            recipe = json.loads(archive.read(name))
            if "key" in recipe:
                recipe["key"] = {key: ingredient(value) for key, value in recipe["key"].items()}
            if "ingredients" in recipe:
                recipe["ingredients"] = [ingredient(value) for value in recipe["ingredients"]]
            if "input" in recipe:
                recipe["input"] = ingredient(recipe["input"])
            write(name, recipe)


if __name__ == "__main__":
    convert(Path(sys.argv[1]))
