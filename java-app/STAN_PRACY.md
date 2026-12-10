# Stan pracy — 10 grudnia 2026

## Aktualizacja 10 grudnia (gałąź `claude/project-thread-6nk9vx`)
- Dodane: wykres wagi, wyzwanie 28 dni z blokadą tygodni, ocena trudności po treningu
  (zmienia liczbę serii o ±1), zdjęcia sylwetki z aparatu. Test zrzutów przechodzi (pliki 26–31 na gałęzi `screens`).
- Midjourney: NIE używać Ace Data Cloud. Generować na midjourney.com w przeglądarce właściciela.
  W historii zleceń na midjourney.com jest ok. 240 wczorajszych obrazów z ćwiczeniami: najpierw je przejrzeć,
  zanim zleci się nowe. Do pobrania plików potrzebny jest dostęp sieciowy do `cdn.midjourney.com`.
- Pompki na kolanach i wykopy w klęku: decyzja właściciela (10 grudnia) — zostają z animacją 3D, nie generować ich w Midjourney.

## Obrazy ćwiczeń — naprawa 10 grudnia (gałąź `claude/project-thread-7u33ij`)
- Wcześniejsze pliki w `tools/photos/` miały pomylone nazwy (np. `squat_bw_start` pokazywał wejście
  na ławkę, `crunch_end` odwodzenie ramion z gumą). Każdy obraz porównano z zleceniami z historii
  Midjourney (ten sam obraz = to samo zlecenie) i ułożono zestaw od nowa według treści promptów.
- Teraz 51 ćwiczeń ma obrazy Midjourney. Animację 3D mają: knee_pushup i donkey_kick (decyzja
  właściciela) oraz pullup, dead_bug, hip_thrust i jump_squat — Midjourney po 2 rundach nie narysował
  poprawnie wiszenia na drążku, dead buga, górnej pozycji hip thrustu ani skoku w powietrzu.
- Obrazy dogenerowane 10 grudnia: deska bokiem (oba), pompka dół, wiosłowanie hantlami (koniec),
  TRX (koniec), bird dog (koniec). Pojedynczy obraz (pozycja statyczna): plank, wall_sit, hollow.
- Wybór (ćwiczenie, pozycja → zlecenie Midjourney i numer wariantu) jest w `tools/photo_choice.txt`.
  Plik z cdn: `https://cdn.midjourney.com/<zlecenie>/0_<wariant>.png` (curl potrzebuje nagłówka
  User-Agent przeglądarki, inaczej 403). Obrazy skalowane do 600×450.
- `tools/photos_pending/` usunięty: też miał pomylone nazwy.

## Stan z 9 grudnia


Praca zatrzymana na prośbę właściciela. Tu jest wszystko, czego trzeba, żeby ją wznowić.

## Co jest gotowe (w aplikacji i w pliku APK)
- Ciemny wygląd w stylu Muscle Booster: karty „Wynik siły” i „Wiek mięśni”, ekran „Teraz → Cel”
  z sylwetkami z Midjourney, ekran treningu z zegarem i kartami „Dziś / Ostatnio / Seria”,
  mapa mięśni obok animacji, ekran końca treningu, zakładka Postępy.
- Zapisywanie danych w telefonie (ankieta, historia, postępy).
- **25 ćwiczeń w jednym, spójnym stylu Midjourney** (ten sam mężczyzna, kamera z boku,
  granatowe studio z niebieską siatką): band_apart, band_row, bridge, bulgarian, cardio, cat_cow,
  close_pushup, cobra, crunch, hip_stretch, incline_pushup, lateral_raise, lunge_fwd, lunge_rev,
  ohp, plank, rope, run, side_lunge, split, squat_bw, squat_goblet, step_up, sumo_squat, wall_sit.
  Pozostałe ćwiczenia mają na razie animację prostej postaci 3D.
- Pompki tyłem na ławce (dips) zastąpione „Pompkami wąskimi” (close_pushup) — Midjourney
  nie umiał narysować poprawnej techniki dipów.
- Każda budowa na GitHubie robi 25 zrzutów ekranu z symulatora (gałąź `screens`).
- Plik do pobrania: https://github.com/chaperkooo/TRENING_APPS/releases/download/java-test/Szkic.apk

## Gdzie są pliki
- `tools/photos/<id>_start.png` i `<id>_end.png` — zaakceptowane obrazy z Midjourney.
  `tools/photo_frames.py` robi z nich klatki animacji, miniatury i okładki.
- `tools/poses/p_<id>_<n>.jpg` — neutralne wzory pozycji (bez kolorowych mięśni) dla Midjourney.
- `tools/photos/body_*.png` — sylwetki „teraz / cel” (kobieta, mężczyzna), zaakceptowane.
- Pełne odtworzenie obrazków: w `tools` uruchom `python3 build_assets.py`.

## Formuła Midjourney (V7, tryb relax) — używać dokładnie tej
```
<RAW>/tools/poses/p_<id>_<n>.jpg <POZYCJA>, realistic athletic man with dark skin in plain red
t-shirt and black shorts, barefoot, full body, seen exactly from the side, 90 degree profile view,
eye level, dark navy studio, cyan floor grid, soft rim light, 3D render --ar 4:3 --iw 0.6 --raw
--s 50 --oref <RAW>/tools/photos/body_m_goal.png --ow 150 --sref <RAW>/tools/photos/body_m_goal.png
--sw 200 --seed 1234 --no glowing lines, neon outlines, orange glow, x-ray, skeleton, hologram,
text, logo, extra limbs --v 7
```
`<RAW>` = https://raw.githubusercontent.com/chaperkooo/trening_apps/claude/szkic-java-codename-one/java-app
Dla ćwiczeń z przodu zamień „seen exactly from the side…” na „front view”.
Przy powtórce trudnej pozycji użyj `--iw 1.6` i dokładniejszego opisu pozycji.

## Co zostało do zrobienia (obrazy do wygenerowania lub sprawdzenia)
Część z nich mogła się już wygenerować w Midjourney po zatrzymaniu (zadania wysłane do kolejki),
trzeba je przejrzeć na midjourney.com:
rdl_6, bridge_6, hip_thrust_0, hip_thrust_6, bench_0, bench_6, floor_press_0, pike_pushup_0,
pike_pushup_6, pullup_0, pullup_6, calf_raise_6, swing_0, swing_6, rdl_0, pushup_6, front_raise_0,
curl_6, triceps_ext_6, shrug_0, shrug_6, trxrow_0, trxrow_6, side_plank_0, side_plank_4, birddog_6,
bicycle_0, bicycle_4, leg_raise_6, dead_bug_0, dead_bug_6, hollow_0, mountain_climber_0,
mountain_climber_2, row_db_6, superman_6, jumping_jack_5, burpee_0, burpee_7, cardio_0 (jest już
inny dobry), butt_kicks_4, jump_squat_4, child_pose_6, down_dog_6, ham_stretch_6.

Zaakceptowane pojedyncze pozycje (bez pary) są w `tools/photos_pending/` — wystarczy
dogenerować brakującą drugą pozycję i przenieść oba pliki do `tools/photos/`.

Ćwiczenia, których Midjourney nie potrafi narysować poprawnie (po kilku próbach):
pompki na kolanach (knee_pushup), wykop nogi w klęku (donkey_kick). Do decyzji: zostawić animację
3D albo zamienić na inne ćwiczenie.

## Znane ograniczenia
- Wyglądu nie sprawdzono na prawdziwym telefonie, tylko w symulatorze.
- Wersji na iPhone'a nie budowano.
- Wynik siły, wiek mięśni i tkanka tłuszczowa to szacunki z ankiety.
