#!/usr/bin/env python3
"""Prints release notes: the changelog entry plus requirements and update steps."""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent


def main():
    version = sys.argv[1]
    properties = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines()
                      if "=" in line and not line.startswith("#"))
    changelog = (ROOT / "CHANGELOG.md").read_text(encoding="utf-8")
    entry = re.search(rf"^## {re.escape(version)}\b[^\n]*\n(.*?)(?=^## |\Z)", changelog, re.M | re.S)
    if not entry:
        sys.exit(f"CHANGELOG.md has no section for version {version}")
    print(f"""## Realistic Seasons {version}

{entry.group(1).strip()}

## Wymagania

- Minecraft Java Edition **{properties['minecraft_version']}**
- Fabric Loader **0.18.1 lub nowszy** (budowane z {properties['loader_version']})
- Fabric API **{properties['fabric_api_version']}** lub nowszy dla tej wersji gry
- Java **21** lub nowsza

## Aktualizacja

1. Zrób kopię zapasową świata.
2. Usuń z folderu `mods` starszy plik `realisticseasons-*.jar`.
3. Wgraj nowy plik `realisticseasons-{version}.jar` (na serwerze i u każdego gracza).
4. Ustawienia w `config/` i postęp pór roku w świecie zostają zachowane.
""")


if __name__ == "__main__":
    main()
