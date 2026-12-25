# Kompilacja

Potrzebne: **JDK 21** i internet przy pierwszym budowaniu.

```bash
./gradlew build          # Windows: gradlew.bat build
```

Wynik: `build/libs/realisticseasons-2.0.0.jar` (plik `-sources.jar` nie jest potrzebny do gry).

| Polecenie | Co robi |
|---|---|
| `./gradlew test` | testy jednostkowe logiki symulacji |
| `./gradlew runClient` | gra z modem w trybie deweloperskim |
| `./gradlew runServer` | serwer z modem |
| `python3 tools/ci/smoke_test.py server` | automatyczny test serwera |
| `python3 tools/generate_assets.py` | ponowne wygenerowanie tekstur, dźwięków, modeli i tłumaczeń (Pillow, NumPy, ffmpeg) |

Wersje zależności są w `gradle.properties`.

## Struktura

| Katalog | Zawartość |
|---|---|
| `src/main/java/.../core` | czysta logika (kalendarz, temperatura, pogoda, śnieg, rośliny), bez klas Minecrafta |
| `src/main/java/.../world` | zapis świata, pogoda, symulacja terenu |
| `src/main/java/.../player`, `entity` | temperatura ciała, zachowanie zwierząt |
| `src/main/java/.../registry`, `block`, `network`, `command`, `mixin` | rejestry, bloki, synchronizacja, komendy, zmiany w grze |
| `src/client/java` | HUD, kolory, cząsteczki, mgła, dźwięki |
| `src/test/java` | testy |
| `tools/` | generator zasobów i testy CI |
