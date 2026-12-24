# Realistic Seasons (Fabric, Minecraft 1.21.11)

**Stan: wersja 1.1.0.** GitHub Actions kompiluje mod i uruchamia go w grze (automatyczny test HUD, komendy i ponownego wejścia do świata).
Reszta mechanik nie była sprawdzana ręcznie. Gotowy plik .jar: folder [`dist/`](dist/). Zrzuty ekranu: [`docs/screenshots/`](docs/screenshots/).

## Pory roku
Każda trwa domyślnie 7 dni Minecrafta (`seasonDays`, 1-1000). Nowy świat zaczyna od wiosny. Pora jest zapisywana w świecie.

| Pora | Co się dzieje |
|---|---|
| Wiosna | częsty deszcz i lekkie burze, topnienie śniegu i lodu, kwiaty, plony ok. +75% |
| Lato | słońce, rzadkie, ale częściej burzowe deszcze, dni o 25% dłuższe, noce o 20% krótsze, plony ok. +40% |
| Jesień | częsty deszcz, kolorowe liście, opadłe liście (1-4 warstwy) przesuwane przez wiatr |
| Zima | śnieg w nierównych zaspach (do 8 warstw), lód, zamiecie, brak wzrostu plonów i działania mączki kostnej |

## HUD
Pora roku, dzień, następna pora, czas do zmiany (w grze i rzeczywisty), temperatura, pogoda i pasek postępu.

- `H` - pokaż / ukryj
- `J` - ustawienia: przeciąganie myszą, skala 50-200%, animacje
- Ustawienia zapisują się w `config/realisticseasons-hud.properties`
- Serwer wysyła dane co sekundę. Czas rzeczywisty zakłada 20 TPS i brak spania.

## Komendy
- `/seasons` działa tak samo jak `/season`
- `/season` - aktualna pora
- `/season info` - dzień, temperatura, następna pora
- `/season set spring|summer|autumn|winter`
- `/season next`

`set` i `next` wymagają uprawnień operatora (w singleplayer: włączone komendy/cheaty).

## Zamieć
Zima + burza. Po 10 s bez schronienia tracisz pół serca co 3 s. Chronią: dach (także szklany),
ciepłe światło (np. pochodnia, ognisko) w pobliżu albo pełna skórzana zbroja.

## Konfiguracja
`config/realisticseasons.properties` - każdą funkcję można wyłączyć (`false`), `seasonDays` ustawia długość pory roku.
Po zmianie zrestartuj grę lub serwer. Serwer i gracze muszą mieć tę samą wersję moda.

## Uproszczenia i ograniczenia
- Efekt upału to delikatne smużki i ciepły filtr, nie prawdziwe falowanie obrazu (wymagałoby shadera).
- Drzewa nie tracą bloków liści; zmieniają kolor. Liście wiśni i azalii nie zmieniają koloru.
- Kolory odświeżają się raz na dzień gry (możliwe krótkie przycięcie).
- Śnieg, lód i opadłe liście pojawiają się w promieniu 48 bloków od graczy.
- Roztopy usuwają też ręcznie ułożone warstwy śniegu w ciepłych biomach oraz powierzchniowy lód nad wodą.
  Przed użyciem na ważnym świecie zrób kopię zapasową.
- Długość dnia i pogoda są sterowane tylko wtedy, gdy włączone są zasady `advance_time` i `advance_weather`.
  Komendę `/weather` mod nadpisze po ok. 5 minutach (wyłącz `controlWeather`).
- Zgodność z Sodium, Iris i innymi modami nie była sprawdzana.

## Struktura
- `src/main/java` - kod
- `src/main/resources/assets` - tekstury, modele, tłumaczenia
