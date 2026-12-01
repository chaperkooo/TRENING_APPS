# Szkic — trening na wymiar (Android)

Natywna aplikacja na Androida (Kotlin + Jetpack Compose), zbudowana według projektu z Claude Design
(`Szkic Trening.dc.html`, system projektowy „Industry”).

## Przepływ

1. **Start**: zapętlona animacja 3D i „Najpierw pomiar. Potem plan.”
2. **Twoje dane**: płeć, wiek, wzrost, waga, aktywność, doświadczenie, liczba treningów w tygodniu, czas treningu.
3. **Zdjęcia sylwetki**: przód i bok z aparatu (systemowa aplikacja aparatu, bez uprawnienia CAMERA; gdy jej brak, otwiera się wybór zdjęcia) albo zdjęcia przykładowe.
4. **Analiza**: animacja skanowania, BMI, szacowany % tkanki tłuszczowej (Deurenberg), postawa, TDEE (Mifflin–St Jeor) i wnioski dla planu.
5. **Miejsce treningu**: dom, siłownia albo plener. **Sprzęt**: 11 pozycji dla domu, 5 dla pleneru.
6. **Cel**: 6 celów do wyboru. Potem „Układam plan…”.
7. **Zakładki**: Plan tygodnia · Ćwiczenia (18 ćwiczeń, niedostępne są wyszarzone) · Rezultaty (prognoza na 4/8/12 tyg. z wykresem i kamieniami milowymi) · Postępy (zapis wagi na tle prognozy, historia).
8. **Dzień treningowy → Szczegóły ćwiczenia**: animacja 3D, rentgen mięśni, aktywacja w %, rola mięśnia, rozwijane przyczepy i funkcje, technika.
9. **Trening na żywo**: stoper, serie, przerwa z „+15 s” i „Pomiń przerwę”, podsumowanie.

Analiza zdjęć jest symulowana, tak jak w prototypie. BMI, kalorie, plan i prognozy liczą się naprawdę z wpisanych danych.

## Struktura

| Moduł | Zawartość |
|---|---|
| `core/` | Czysty Kotlin/JVM: katalog ćwiczeń i mięśni, układanie planu, prognozy, analiza ciała, maszyna stanów treningu, wykres wagi, eksport bazy JSON. Ma testy jednostkowe. |
| `app/` | Aplikacja Compose: motyw „Industry” (`ui/theme`), komponenty (`blueprint`, przyciski, `.seg`, tagi, siatki), ekrany (`ui/screens`), `AppViewModel`, wideo w ExoPlayerze (`ui/components/Media.kt`). |

Media wygenerowane w Midjourney są w `app/src/main/res`:
`drawable-nodpi/ex_<id>.png` (render 3D), `drawable-nodpi/xray_<id>.png` (rentgen mięśni), `raw/anim_<id>.mp4` (zapętlona animacja).
Filtr „duotone” z projektu (skala szarości + `mix-blend-mode: color` z kolorem akcentu) to jedna macierz koloru (`duotoneMatrix()`), nakładana na obrazy i na warstwę `TextureView` z wideo.

Przy starcie aplikacja zapisuje bazę ćwiczeń do `SharedPreferences` pod kluczem `szkic.cwiczenia.v1`, tak jak `localStorage` w prototypie.

Fonty Barlow i Barlow Condensed (licencja SIL OFL, `licenses/OFL-Barlow.txt`) są dołączone do aplikacji.

## Budowanie

Wymagania: JDK 17+, Android SDK (compileSdk 35).

```bash
./gradlew :core:test          # testy logiki
./gradlew :app:assembleDebug  # APK: app/build/outputs/apk/debug/
```

Wersje: AGP 8.7.3, Kotlin 2.1.0, Compose BOM 2024.12.01, Media3 1.5.0, minSdk 26, targetSdk 35.
