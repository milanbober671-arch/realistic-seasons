#!/usr/bin/env python3
"""Fails if a JSON file is broken or code and resources point at something missing."""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/realisticseasons"
errors = []


def check(condition, message):
    if not condition:
        errors.append(message)


def walk(value, key):
    """All values stored under a key anywhere in a JSON document."""
    if isinstance(value, dict):
        for name, child in value.items():
            if name == key:
                yield child
            yield from walk(child, key)
    elif isinstance(value, list):
        for child in value:
            yield from walk(child, key)


def own(reference, folder, suffix):
    if reference.startswith("realisticseasons:"):
        path = ASSETS / folder / (reference.split(":", 1)[1] + suffix)
        check(path.is_file(), f"missing {path.relative_to(ROOT)}")


documents = {}
for path in [*ROOT.glob("src/*/resources/**/*.json")]:
    try:
        documents[path] = json.loads(path.read_text(encoding="utf-8"))
    except ValueError as error:
        errors.append(f"{path.relative_to(ROOT)}: {error}")

for path, data in documents.items():
    name = path.as_posix()
    if "/blockstates/" in name or "/items/" in name and "/assets/" in name:
        for model in walk(data, "model"):
            if isinstance(model, str):
                own(model, "models", ".json")
    if "/models/" in name:
        for textures in walk(data, "textures"):
            for texture in textures.values():
                if not texture.startswith("#"):
                    own(texture, "textures", ".png")
    if "/particles/" in name:
        for texture in data["textures"]:
            own(texture.replace(":", ":particle/"), "textures", ".png")
    if path.name == "sounds.json":
        for sound in data.values():
            for entry in sound["sounds"]:
                own(entry["name"] if isinstance(entry, dict) else entry, "sounds", ".ogg")

english = documents[ASSETS / "lang/en_us.json"]
polish = documents[ASSETS / "lang/pl_pl.json"]
check(english.keys() == polish.keys(), "en_us and pl_pl have different keys")

code = "\n".join(p.read_text(encoding="utf-8") for p in ROOT.glob("src/*/java/**/*.java"))
for key in re.findall(r'"((?:hud|command|screen|message|key)\.[a-z_.]*realisticseasons\.[a-z_.]+)"', code):
    if not key.endswith("."):
        check(key in english, f"no translation for {key}")
for key in re.findall(r'button\([^;]*?"([a-z]+)",', code):
    check(f"screen.realisticseasons.{key}" in english, f"no translation for button {key}")
for name in re.findall(r'(?:create|flower)\("([a-z_]+)"', (ROOT / "src/main/java/pl/realisticseasons/registry/ModBlocks.java").read_text()):
    check(f"block.realisticseasons.{name}" in english, f"no name for block {name}")
    check((ASSETS / f"blockstates/{name}.json").is_file(), f"no blockstate for {name}")
    check((ASSETS / f"items/{name}.json").is_file(), f"no item model for {name}")
for enum, prefix in (("Season", "season"), ("Weather", "weather")):
    source = (ROOT / f"src/main/java/pl/realisticseasons/core/{enum}.java").read_text()
    constants = re.search(r"enum " + enum + r"[^{]*\{\s*([A-Z_,\s]+)", source).group(1)
    for constant in re.findall(r"[A-Z_]+", constants):
        check(f"{prefix}.realisticseasons.{constant.lower()}" in english, f"no translation for {constant}")
for name in re.findall(r'create\("([a-z._]+)"\)', (ROOT / "src/main/java/pl/realisticseasons/registry/ModParticles.java").read_text()):
    check((ASSETS / f"particles/{name}.json").is_file(), f"no particle definition for {name}")
for name in re.findall(r'create\("([a-z._]+)"\)', (ROOT / "src/main/java/pl/realisticseasons/registry/ModSounds.java").read_text()):
    check(name in documents[ASSETS / "sounds.json"], f"sounds.json lacks {name}")
for texture in re.findall(r'id\("(textures/[a-z_/]+\.png)"\)', code):
    check((ASSETS / texture).is_file(), f"missing {texture}")

for config, source in (("src/main/resources/realisticseasons.mixins.json", "main"),
                       ("src/client/resources/realisticseasons.client.mixins.json", "client")):
    data = documents[ROOT / config]
    for mixin in data.get("mixins", []) + data.get("client", []):
        path = ROOT / f"src/{source}/java" / data["package"].replace(".", "/") / f"{mixin}.java"
        check(path.is_file(), f"mixin {mixin} has no source")

if errors:
    print("\n".join(errors))
    sys.exit(f"{len(errors)} resource problems")
print(f"Resources OK ({len(documents)} JSON files)")
