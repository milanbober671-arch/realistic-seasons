# Publikacja na GitHubie

Repozytorium: https://github.com/milanbober671-arch/realistic-seasons

Wersja 1.1.0 jest na gałęzi `claude/hud-1.1.0`. Wersję 2.0.0 wgrywa się na **osobną gałąź**, żeby niczego nie nadpisać.

## 1. Wgranie plików

W pustym katalogu, obok rozpakowanego projektu:

```bash
git clone https://github.com/milanbober671-arch/realistic-seasons.git
cd realistic-seasons
git switch -c realistic-seasons-2.0.0 origin/main
cp -r ../RealisticSeasons/. .
git add .
git update-index --chmod=+x gradlew
git commit -m "Realistic Seasons 2.0.0"
git push -u origin realistic-seasons-2.0.0
```

Wgrywanie przez stronę WWW ma limit 100 plików naraz i łatwo gubi ukryty folder `.github`.

## 2. Sprawdzenie budowania

Zakładka **Actions** → `build`. Wszystkie trzy zadania powinny być zielone. Gotowy jar jest w artefakcie `realisticseasons-jar`.

## 3. Wydanie

Gdy testy przejdą, na tej gałęzi:

```bash
git tag v2.0.0
git push origin v2.0.0
```

Po sukcesie jar pojawi się w **Releases**. Przycisk „Run workflow” dla `release` pojawia się dopiero, gdy plik workflow trafi na gałąź `main`.

Kolejne wersje: zmień `mod_version` w `gradle.properties`, dopisz sekcję w `CHANGELOG.md`, utwórz tag `vX.Y.Z`.
