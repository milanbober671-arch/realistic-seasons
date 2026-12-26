# Realistic Seasons

Mod czterech pór roku dla **Minecraft Java 1.21.11 (Fabric)**: klimat zależny od biomu, własna pogoda, temperatura ciała, śnieg, opadłe liście, sezonowa roślinność i zwierzęta.

![ikona](src/main/resources/assets/realisticseasons/icon.png)

> **Stan projektu (2.2.0):** logika symulacji ma testy jednostkowe. Zachowanie w grze sprawdza GitHub Actions (serwer: komendy, pogoda, zapis; klient: start i zasoby). Wygląd, HUD, multiplayer i wydajność trzeba sprawdzić ręcznie według [listy testów](docs/TESTY.md). Przeczytaj też [znane ograniczenia](docs/OGRANICZENIA.md).

## Wymagania

| Składnik | Wersja |
|---|---|
| Minecraft Java Edition | 1.21.11 |
| Fabric Loader | 0.18.1 lub nowszy |
| Fabric API | 0.141.3+1.21.11 lub nowsza dla 1.21.11 |
| Java | 21 lub nowsza |

Mod musi być zainstalowany **na serwerze i u każdego gracza**.

## Najważniejsze funkcje

- Wiosna, lato, jesień, zima (domyślnie po 30 dni), zapisywane w świecie.
- HUD: pora roku, dzień, następna pora, dni i dokładny czas do zmiany, temperatura, pogoda, temperatura ciała.
- Jesienne kolory, opadające liście, warstwy liści przenoszone przez wiatr.
- Śnieg z zaspami, lód na wodzie, gołoledź, ślady na śniegu, śnieżyce.
- Mgła, ulewy, burze, grad, marznący deszcz, fale upałów, susza.
- Wychłodzenie i przegrzanie, słomkowy kapelusz i futrzana czapka.
- Sezonowe kwiaty, cykl upraw, wilgotność gleby, zwierzęta szukające schronienia.

Pełny opis: [docs/FUNKCJE.md](docs/FUNKCJE.md).

## Sterowanie i komendy

| Klawisz | Działanie |
|---|---|
| `H` | pokaż / ukryj HUD |
| `J` | ustawienia HUD i efektów (przeciąganie, rozmiar kółkiem) |

| Komenda | Uprawnienia |
|---|---|
| `/seasons info` | każdy |
| `/seasons set spring\|summer\|autumn\|winter` | operator |
| `/seasons weather` (lista) i `/seasons weather <typ>` | operator |
| `/seasons skip <dni>` | operator |
| `/seasons reload` | operator |
| `/seasons length` (podgląd) | każdy |
| `/seasons length <pora\|all> <dni>` | operator lub właściciel świata |

## Dokumentacja

- [Instalacja i aktualizacja](docs/INSTALACJA.md)
- [Kompilacja](docs/KOMPILACJA.md)
- [Funkcje](docs/FUNKCJE.md)
- [Konfiguracja](docs/KONFIGURACJA.md)
- [Testy](docs/TESTY.md)
- [Publikacja na GitHubie](docs/PUBLIKACJA.md)
- [Znane ograniczenia](docs/OGRANICZENIA.md)
- [Lista zmian](CHANGELOG.md)

## Licencja

MIT. Tekstury i dźwięki są generowane skryptem [`tools/generate_assets.py`](tools/generate_assets.py); repozytorium nie zawiera cudzych zasobów.
