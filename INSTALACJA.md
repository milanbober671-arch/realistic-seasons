# 1. Zbudowanie pliku .jar

## Sposób A: GitHub (bez instalowania narzędzi, najlepiej z komputera)
1. Załóż konto na github.com i nowe repozytorium.
2. Rozpakuj ZIP i wgraj CAŁĄ zawartość folderu do repozytorium, razem z ukrytym folderem `.github`
   (najłatwiej programem GitHub Desktop).
3. Otwórz zakładkę **Actions**, wybierz **Build mod** i poczekaj na wynik.
4. Po zielonym znaku pobierz artefakt **realistic-seasons-jar**. Plik moda to ten BEZ `-sources` w nazwie.

## Sposób B: własny komputer
1. Zainstaluj JDK 21.
2. W folderze projektu uruchom `gradlew.bat build` (Windows) albo `sh gradlew build` (Linux/macOS).
3. Plik moda znajdziesz w `build/libs/`.

Jeśli budowanie się nie powiedzie, skopiuj cały czerwony fragment logu i wklej go na czacie.

# 2. Instalacja w grze
1. Zainstaluj Fabric Loader (0.18.1 lub nowszy) dla Minecraft 1.21.11 ze strony fabricmc.net.
2. Pobierz Fabric API dla 1.21.11.
3. Wrzuć Fabric API i `realistic-seasons-...jar` do folderu `mods`.
4. Uruchom profil Fabric.

**Multiplayer:** mod i Fabric API muszą być na serwerze i u każdego gracza.
