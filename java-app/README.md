# Szkic — wersja Java (Codename One)

Jeden kod w Javie na Androida i iPhone'a.
Aplikacja w Kotlinie w tym repozytorium została bez zmian.

## Co działa
- Ciemny, granatowo-niebieski wygląd wzorowany na Muscle Booster: karty „Wynik siły” i „Wiek mięśni”, ekran „Teraz → Cel”, ekran ćwiczenia z zegarem i kartami „Dziś / Ostatnio / Seria”. Wyniki to szacunki z ankiety.
- Powitanie, ankieta, podsumowanie z prognozą.
- Zakładki: Dzisiaj, Plan, Treningi, Ćwiczenia, Postępy.
- 57 ćwiczeń z animacjami (25 z realistycznym mężczyzną z Midjourney, reszta z prostą postacią 3D), obok animacji mapa mięśni, opisem techniki i częstym błędem.
- Mapy mięśni na realistycznej postaci (przód i tył, obrazy z Midjourney): czerwony to mięśnie główne, pomarańczowy pomocnicze, żółty w mniejszym stopniu.
- 8 gotowych treningów z okładkami.
- Trening z przerwami, odliczaniem czasu i pauzą.

## Skąd są obrazki
Animacje ćwiczeń rysuje własny program z folderu `tools` (prosta postać 3D, to nie są filmy z człowiekiem).
Układ ćwiczeń nie był sprawdzany przez trenera.

- `exercises.py` — opisy ćwiczeń i pozycje postaci (tu się je zmienia),
- `rig.py` — szkielet i klatki pośrednie, `scene3d.py` — ciało, sprzęt i kamera, `r3d.c` — renderowanie,
- `build_assets.py` — tworzy wszystkie obrazki i plik `Catalog.java`,
- `sheet.py` — arkusz do szybkiego obejrzenia ćwiczeń,
- `photo_frames.py` i folder `photos` — ćwiczenia z realistycznym mężczyzną z Midjourney (pozycja startowa i końcowa); na razie 25 ćwiczeń, reszta to postać 3D,
- `muscle_maps.py` i folder `anatomy` — mapy mięśni (same mapy odtwarza `python3 muscle_maps.py`).

Odtworzenie obrazków (Python 3, Pillow, gcc, czcionka DejaVu; kilka minut): w folderze `tools`
`python3 build_assets.py`.

## Postępy
- Dane zapisują się w telefonie (ankieta, historia, waga, oceny).
- Wykres wagi z pomiarami (jeden na dzień) i zmianą od pierwszego pomiaru.
- Wyzwanie 28 dni: 4 tygodnie, kolejny odblokowuje się po zrobieniu wszystkich treningów z poprzedniego.
- Ocena trudności po treningu („Za łatwo / W sam raz / Za ciężko”) zmienia liczbę serii w planie o jedną w górę lub w dół.
- Zdjęcia sylwetki z przodu i z boku z aparatu, zapisane tylko w telefonie.

## Co sprawdzono
Kod przeklikano w teście bez ekranu. GitHub buduje plik APK na Androida
(zakładka Actions, „Java app - Android APK”, plik `Szkic-android`).
Wyglądu ekranów **nie** sprawdzono na telefonie. Wersji na iPhone'a nie budowano.

## Uruchomienie na komputerze
Potrzebna Java 17 i internet. W folderze `java-app`: `./run.sh` (Windows: `run.bat`).
Tej drogi jeszcze nie sprawdzono.
