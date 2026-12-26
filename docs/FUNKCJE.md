# Funkcje

## Pory roku

- Domyślnie 30 dni każda; długości zmienisz w grze (przycisk „Pory roku” w menu pauzy, `/seasons length`) lub w konfiguracji.
- Stan (dzień, pogoda, wiatr, śnieg, wilgotność, temperatury ciał) zapisuje się w danych świata.
- Kalendarz idzie razem z zegarem świata: sen przyspiesza, cofnięcie czasu nie cofa pory roku.
- Temperatura zmienia się płynnie przez cały rok, z cyklem dzień/noc i spadkiem z wysokością.

Średnie temperatury (°C) w środku sezonu:

| Klimat (przykłady) | Wiosna | Lato | Jesień | Zima |
|---|---|---|---|---|
| śnieżny | -7 | 6 | -8 | -22 |
| chłodny (tajga) | 3 | 17 | 4 | -13 |
| umiarkowany (równiny, las) | 11 | 25 | 10 | -5 |
| ciepły | 20 | 31 | 21 | 11 |
| tropikalny (dżungla, namorzyny) | 27 | 31 | 27 | 23 |
| suchy (pustynia, sawanna) | 27 | 42 | 28 | 13 |

## HUD

Pora roku z ikoną i kolorem, dzień, następna pora, liczba dni i dokładny czas rzeczywisty do zmiany, temperatura, pogoda, temperatura ciała, pasek postępu. Panel wsuwa się i pokazuje napis przy zmianie sezonu. Można go ukryć, przesunąć i skalować (0,5–2×). Dane z serwera co sekundę.

## Pogoda

Pogoda jest losowana z wagami zależnymi od pory roku i można ją wybrać komendą `/seasons weather`.

| Pogoda | Komenda | Wiosna | Lato | Jesień | Zima |
|---|---|---|---|---|---|
| Bezchmurnie, pochmurno, mgła, wiatr | `clear`, `cloudy`, `fog`, `wind` | tak | tak | tak | tak |
| Mżawka, deszcz, ulewa, burza | `drizzle`, `rain`, `downpour`, `thunderstorm` | tak | tak | tak | — |
| Grad | `hail` | tak | tak | — | — |
| Fala upałów | `heatwave` | — | tak | — | — |
| Śnieg, śnieżyca, marznący deszcz | `snow`, `blizzard`, `freezing_rain` | — | — | — | tak |

Zimą we wszystkich biomach pada śnieg (przy marznącym deszczu tylko deszcz), w pozostałych porach deszcz, więc oba nie pojawiają się obok siebie. Na pustyni nie pada. Wiatr ma siłę i kierunek i działa na liście, śnieg i cząsteczki. Komenda `/weather` i sen są respektowane.

## Jesień

- Liście zmieniają kolor stopniowo: każde drzewo w swoim tempie, na żółto, pomarańczowo lub czerwono, pod koniec na brązowo.
- Opadające liście niesione wiatrem.
- Pod koronami powstaje ściółka 1–4 warstw; silny wiatr ją przenosi i podrywa.
- Szelest przy chodzeniu. Liście brązowieją i rozkładają się (szybciej w deszczu).

## Zima

- Warstwy śniegu (domyślnie do 5), nierówne zaspy wędrujące z wiatrem, większe za przeszkodami.
- Śnieg na drzewach i dachach, topnienie przy odwilży.
- Woda zamarza od brzegów; unoszący się na wodzie lód topnieje (lód w budowlach zostaje).
- Gołoledź po marznącym deszczu (śliska).
- Ślady butów wszystkich graczy, znikające szybciej przy opadach; skrzypienie śniegu.
- Śnieżyca: widoczność ok. 26 bloków, zawieje i huk wiatru.

## Wiosna

Topnienie, zielenienie liści i trawy, przebiśniegi i krokusy, motyle, śpiew ptaków, częstsze deszcze i kałuże.

## Lato

Fale upałów, burze, grad (niszczy uprawy i rani graczy bez nakrycia głowy), susza (żółknąca trawa, wysychające pola, więdnące uprawy), drżące powietrze (cząsteczki), świetliki, świerszcze, łubin. Jesienią kwitną astry.

## Temperatura ciała

Zależy od powietrza (pora roku, biom, pogoda, wysokość, pora dnia), źródeł ciepła (ognisko, piec, lawa, ogień, magma, pochodnie), wody, przemoczenia, sprintu i ubioru.

| Temperatura | Stan | Skutek | Regeneracja |
|---|---|---|---|
| ≤ 33 | ciężka hipotermia | spowolnienie II, osłabienie, zmęczenie kopania, obrażenia | 25% |
| ≤ 35 | hipotermia | spowolnienie, zmęczenie kopania | 50% |
| ≤ 36 | chłód | — | 75% |
| 36–37,8 | komfort | — | 100% |
| < 39 | gorąco | — | 75% |
| < 40,5 | wyczerpanie cieplne | osłabienie, głód | 50% |
| ≥ 40,5 | udar | spowolnienie, osłabienie II, mdłości, obrażenia | 25% |

Ochrona: **futrzana czapka** (3 skóry + 2 wełny), skórzana zbroja, **słomkowy kapelusz** (4 pszenice). Metalowa zbroja pogarsza upał. Tagi `realisticseasons:warm_clothing` i `cooling_clothing` pozwalają dodać ubrania z innych modów. W trybie kreatywnym system nie działa.

## Rośliny, gleba i zwierzęta

- Pszenica, marchew, ziemniaki, buraki, łodygi dyni i arbuza oraz sadzonki rosną z inną szybkością w każdej porze roku i przestają rosnąć poniżej progu temperatury.
- Susza spowalnia uprawy, o ile pole nie jest nawodnione. Szkło nad uprawą (do 12 bloków) działa jak szklarnia.
- Zwierzęta chowają się pod dach w burzę, śnieżycę, grad, mróz i upał; zimą nie da się ich rozmnażać.
