# Konfiguracja

## Świat / serwer: `config/realisticseasons.json`

Plik powstaje przy pierwszym uruchomieniu. Po zmianie: `/seasons reload`.

| Klucz | Domyślnie | Opis |
|---|---|---|
| `springLengthDays` … `winterLengthDays` | 30 | długość pory roku w dniach (1–1000) |
| `startingSeason` | `spring` | pora roku nowego świata |
| `customWeather` | true | własny system pogody |
| `snowAccumulation`, `waterFreezing`, `iceGlaze`, `puddles` | true | śnieg, lód, gołoledź, kałuże |
| `fallenLeaves`, `seasonalFlowers` | true | ściółka i kwiaty |
| `soilMoisture`, `cropSeasons`, `animalBehaviour` | true | gleba, uprawy, zwierzęta |
| `bodyTemperature`, `temperatureDamage` | true | temperatura ciała i obrażenia |
| `weatherIntensity` | 1.0 | 0 wyłącza gwałtowne zjawiska, 2 podwaja ich częstość |
| `leafFallAmount` | 1.0 | ilość opadłych liści (0–3) |
| `temperatureEffectStrength` | 1.0 | siła wpływu temperatury (0–2) |
| `maxSnowLayers` | 5 | maksymalna grubość śniegu (1–8) |
| `surfaceSamplesPerTick` | 48 | liczba kolumn terenu na gracza na tick; zmniejsz na słabym serwerze |
| `simulationRadiusChunks` | 5 | promień symulacji (1–10) |

Aktualną porę roku ustawia `/seasons set …`.

## Gracz: `config/realisticseasons-client.json`

`hudEnabled`, `hudX`, `hudY` (0–1), `hudScale` (0,5–2), `effectQuality` (0 wyłączone … 3 wysokie), `ambientSounds`, `ambientVolume`, `seasonalColors`, `weatherFog`, `footprints`, `temperatureOverlay`. Większość zmienisz w grze klawiszem `J`.

**Słaby komputer:** `effectQuality` = 1 lub 0, wyłącz `footprints`.
