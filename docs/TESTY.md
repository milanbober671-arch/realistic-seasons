# Testy

## Automatyczne (GitHub Actions)

| Zadanie | Sprawdza |
|---|---|
| build | kompilację i 15 testów logiki (sezony, licznik, własne długości, temperatura, pogoda, śnieg, uprawy, kolory, konfiguracja) |
| server-test | start serwera z modem, komendy `/seasons`, rodzaje pogody, zmianę sezonów i zapis po restarcie |
| client-test | start gry, mixiny klienta przy ładowaniu, brakujące modele i tekstury |

Testy gry nie wchodzą w świat jako gracz.

## Ręczne (przed uznaniem wydania za stabilne)

- [ ] HUD pokazuje dane, przesuwa się, skaluje, ukrywa; ustawienia zostają po restarcie.
- [ ] `/seasons set autumn`: liście zmieniają kolor, opadają, tworzą warstwy, szeleszczą.
- [ ] `/seasons set winter` + `/seasons weather blizzard`: śnieg, zaspy, mgła, ślady, lód.
- [ ] `/seasons set spring`: topnienie, kwiaty, kałuże.
- [ ] `/seasons set summer`: grad, fala upałów, przegrzanie, słomkowy kapelusz.
- [ ] Mróz w trybie przetrwania: efekty hipotermii, ognisko i czapka pomagają.
- [ ] Śmierć od zimna pokazuje poprawny komunikat.
- [ ] Dwóch graczy: ten sam sezon i pogoda, widoczne ślady.
- [ ] `F3`: porównaj FPS i czas ticku (`/tick query`) z modem i bez niego.
