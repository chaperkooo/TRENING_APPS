# -*- coding: utf-8 -*-
"""Dane wszystkich cwiczen: opisy (po polsku) i pozycje do animacji."""
import math

from rig import HIP_Y


def S(**kw):
    """Stanie, widok z boku (postac patrzy w prawo)."""
    pose = dict(hip=(80, HIP_Y), torso=0, aN=('rel', 1, -28.6), aF=('rel', 1, -28.6),
                lN=('ik', 81, 3.5), lF=('ik', 79, 3.5), fN=0, fF=0, props=[])
    pose.update(kw)
    return pose


def F(**kw):
    """Stanie, widok z przodu."""
    pose = dict(view='front', hip=(80, HIP_Y), torso=0, aL=('fk', 264, 267), aR=('fk', -84, -87),
                lL=('ik', 73, 3.5), lR=('ik', 87, 3.5), props=[])
    pose.update(kw)
    return pose


def line_body(shoulder_y, pivot, length_leg=45.0, length=71.0):
    """Cialo w jednej linii od punktu podparcia (kostka lub kolano) do barku."""
    a = math.asin((shoulder_y - pivot[1]) / length)
    hip = (pivot[0] + length_leg * math.cos(a), pivot[1] + length_leg * math.sin(a))
    return hip, 90 - math.degrees(a)


def prone(shoulder_y, **kw):
    hip, torso = line_body(shoulder_y, (34, 5))
    pose = dict(hip=hip, torso=torso, aN=('ik', 101, 2.5), aF=('ik', 101, 2.5), lN=('ik', 34, 5),
                lF=('ik', 34, 5), fN=-80, fF=-80, ep=(-1, 0.7), props=[('mat', 24, 124)])
    pose.update(kw)
    return pose


def quad(**kw):
    """Klek podparty."""
    pose = dict(hip=(62, 27), torso=81, aN=('ik', 90, 2.5), aF=('ik', 90, 2.5), lN=('fk', -90, 180),
                lF=('fk', -90, 180), fN=180, fF=180, props=[('mat', 34, 112)])
    pose.update(kw)
    return pose


def back(**kw):
    """Lezenie na plecach, glowa po lewej."""
    pose = dict(hip=(86, 6), torso=-90, aN=('fk', 0, 0), aF=('fk', 0, 0), lN=('ik', 108, 3.8),
                lF=('ik', 108, 3.8), fN=0, fF=0, kp=(0, 1), props=[('mat', 38, 124)])
    pose.update(kw)
    return pose


def E(id, name, cat, eq, req, tempo, cues, mistake, muscles, keys=None, mode='pp', count=7, ms=110,
      timed=False, cardio=False, frames=None):
    return dict(id=id, name=name, cat=cat, eq=eq, req=req, tempo=tempo, cues=cues, mistake=mistake,
                muscles=muscles, keys=keys, mode=mode, count=len(frames) if frames else count, ms=ms,
                timed=timed, cardio=cardio, frames=frames)


NONE, MAT = 'Bez sprzętu', 'Bez sprzętu · mata'
DB, KB, BB, BENCH, BAR, BANDS, TRX = ('Hantle', 'Kettlebell', 'Sztanga + obciążenie', 'Ławka', 'Drążek',
                                      'Gumy oporowe', 'TRX')
DBS = [('db', 'N'), ('db', 'F')]
DBF = [('db', 'L'), ('db', 'R')]

EX = []

# ------------------------------------------------------------ nogi i posladki
EX.append(E('squat_bw', 'Przysiad', 'nogi', NONE, [], '2 s w dół · 1 s w górę',
    ['Stopy na szerokość bioder, palce lekko na zewnątrz.', 'Biodra w tył i w dół, kolana podążają za palcami.',
     'Schodź do uda równoległego z podłogą, plecy proste.'], 'Pięty odrywają się od podłogi.',
    [('quads', 85), ('glutes', 70), ('hamstrings', 30), ('abs', 30), ('calves', 20)],
    [S(aN=('fk', -80, -75), aF=('fk', -80, -75)),
     S(hip=(66, 28), torso=38, aN=('fk', 2, 2), aF=('fk', 2, 2))]))

EX.append(E('squat_goblet', 'Przysiad goblet', 'nogi', 'Hantla lub kettlebell', [[DB, KB]], '2 s w dół · 1 s w górę',
    ['Trzymaj ciężar przy mostku, łokcie w dół.', 'Schodź między kolana, tułów wyprostowany.',
     'Wypychaj się z całych stóp.'], 'Plecy zaokrąglają się na dole.',
    [('quads', 90), ('glutes', 75), ('abs', 40), ('hamstrings', 35), ('lowerback', 35), ('upperback', 30)],
    [S(aN=('rel', 9, -10), aF=('rel', 9, -10), ep=(0, -1), props=[('kb', 1.0, -2.0)]),
     S(hip=(68, 27), torso=26, aN=('rel', 11, -9), aF=('rel', 11, -9), ep=(0, -1), props=[('kb', 1.0, -2.0)])]))

EX.append(E('split', 'Przysiad w wykroku', 'nogi', 'Bez sprzętu (opcj. hantle)', [], '2 s w dół · 1 s w górę',
    ['Długi rozkrok, tylne kolano opada pionowo.', 'Tułów prosto, ciężar na przedniej nodze.',
     'Przednie kolano nad stopą.'], 'Zbyt krótki rozkrok.',
    [('quads', 85), ('glutes', 80), ('hamstrings', 40), ('calves', 30), ('obliques', 30)],
    [S(hip=(77, 44), lN=('ik', 95, 3.5), lF=('ik', 57, 7), fF=-50, kpF=(0.4, -1)),
     S(hip=(76, 28), lN=('ik', 95, 3.5), lF=('ik', 55, 7), fF=-60, kpF=(0.4, -1))]))

EX.append(E('bulgarian', 'Przysiad bułgarski', 'nogi', 'Ławka (opcj. hantle)', [[BENCH]], '2 s w dół · 1 s w górę',
    ['Tylna stopa oparta na ławce.', 'Przednia stopa daleko od ławki.', 'Schodź pionowo, kolano za palcami stopy.'],
    'Przednia stopa za blisko ławki.',
    [('quads', 90), ('glutes', 85), ('hamstrings', 40), ('abs', 25)],
    [S(hip=(77, 44), lN=('ik', 94, 3.5), lF=('ik', 48, 22), fF=185, kpF=(0.3, -1), aN=('rel', 1, -28.6),
       props=[('bench', 30, 52, 19)] + DBS),
     S(hip=(75, 28), torso=8, lN=('ik', 94, 3.5), lF=('ik', 48, 22), fF=185, kpF=(0.3, -1),
       props=[('bench', 30, 52, 19)] + DBS)]))

EX.append(E('lunge_fwd', 'Wykrok w przód', 'nogi', NONE, [], '1 s w przód · 1 s powrót',
    ['Zrób długi krok w przód.', 'Opuść tylne kolano tuż nad podłogę.', 'Odepchnij się piętą i wróć.'],
    'Kolano ucieka do środka.',
    [('quads', 85), ('glutes', 75), ('hamstrings', 40), ('calves', 30), ('abs', 25)],
    [S(hip=(66, HIP_Y), lN=('ik', 67, 3.5), lF=('ik', 65, 3.5), fF=0, kpF=(0.5, -0.4)),
     S(hip=(78, 41), lN=('ik', 94, 10), lF=('ik', 63, 5), fF=-20, kpF=(0.5, -0.6)),
     S(hip=(81, 28), lN=('ik', 100, 3.5), lF=('ik', 62, 8), fF=-60, kpF=(0.4, -1))]))

EX.append(E('lunge_rev', 'Wykrok w tył', 'nogi', NONE, [], '1 s w tył · 1 s powrót',
    ['Zrób krok w tył na palce.', 'Tułów prosto, brzuch napięty.', 'Wróć, pchając przednią piętą.'],
    'Tułów mocno pochyla się do przodu.',
    [('glutes', 85), ('quads', 75), ('hamstrings', 45), ('calves', 20)],
    [S(hip=(90, HIP_Y), lN=('ik', 91, 3.5), lF=('ik', 89, 3.5), fF=0, kpF=(0.5, -0.4)),
     S(hip=(82, 41), lN=('ik', 91, 3.5), lF=('ik', 66, 10), fF=-35, kpF=(0.5, -0.6)),
     S(hip=(73, 28), torso=6, lN=('ik', 91, 3.5), lF=('ik', 52, 8), fF=-60, kpF=(0.4, -1))]))

EX.append(E('side_lunge', 'Wykrok w bok', 'nogi', NONE, [], '2 s w dół · 1 s w górę',
    ['Szeroki rozkrok, stopy płasko.', 'Biodra w tył i nad jedną nogę.', 'Druga noga zostaje prosta.'],
    'Pięta uginanej nogi odrywa się.',
    [('glutes', 80), ('quads', 80), ('hamstrings', 35), ('abs', 20)],
    [F(hip=(80, 41), lL=('ik', 57, 3.5), lR=('ik', 103, 3.5), aL=('ik', 78, 59), aR=('ik', 82, 59),
       kpL=(-1, 0.3), kpR=(1, 0.3)),
     F(hip=(91, 29), lL=('ik', 57, 3.5), lR=('ik', 103, 3.5), aL=('ik', 89, 47), aR=('ik', 93, 47),
       kpL=(-0.3, 1), kpR=(1, 0.3))]))

EX.append(E('sumo_squat', 'Przysiad sumo', 'nogi', 'Hantla lub kettlebell (opcj.)', [], '2 s w dół · 1 s w górę',
    ['Stopy szerzej niż barki, palce na zewnątrz.', 'Kolana pchaj w stronę palców.', 'Na górze mocno napnij pośladki.'],
    'Kolana zapadają się do środka.',
    [('glutes', 85), ('quads', 75), ('hamstrings', 35), ('abs', 25)],
    [F(hip=(80, 45), lL=('ik', 61, 3.5), lR=('ik', 99, 3.5), aL=('ik', 78, 43), aR=('ik', 82, 43),
       fL=205, fR=-25, props=[('kb', 0, -4.5)]),
     F(hip=(80, 28), lL=('ik', 61, 3.5), lR=('ik', 99, 3.5), aL=('ik', 78, 26), aR=('ik', 82, 26),
       fL=205, fR=-25, props=[('kb', 0, -4.5)])]))

EX.append(E('wall_sit', 'Krzesełko przy ścianie', 'nogi', 'Ściana', [], 'trzymaj',
    ['Plecy całe przy ścianie.', 'Uda równolegle do podłogi.', 'Kolana nad kostkami, oddychaj spokojnie.'],
    'Opieranie rąk na udach.',
    [('quads', 90), ('glutes', 45), ('calves', 30), ('abs', 20)],
    [S(hip=(66, 38), lN=('ik', 89, 3.5), lF=('ik', 87, 3.5), aN=('rel', 4, -28), aF=('rel', 4, -28),
       props=[('wall', 60)]),
     S(hip=(66, 26), lN=('ik', 89, 3.5), lF=('ik', 87, 3.5), aN=('rel', 4, -28), aF=('rel', 4, -28),
       props=[('wall', 60)])], timed=True, ms=140))

EX.append(E('step_up', 'Wejścia na ławkę', 'nogi', 'Ławka lub stabilny stopień', [[BENCH]], '1 s w górę · 2 s w dół',
    ['Cała stopa na ławce.', 'Wejdź, pchając piętą górnej nogi.', 'Schodź powoli i kontrolowanie.'],
    'Odbijanie się dolną nogą.',
    [('quads', 85), ('glutes', 80), ('hamstrings', 35), ('calves', 30)],
    [S(hip=(76, 46), torso=10, lN=('ik', 93, 22.5), lF=('ik', 72, 3.5), props=[('bench', 84, 114, 19)] + DBS),
     S(hip=(86, 59), torso=8, lN=('ik', 93, 22.5), lF=('ik', 82, 20), fF=-30, props=[('bench', 84, 114, 19)] + DBS),
     S(hip=(93, 67.3), lN=('ik', 94, 22.5), lF=('ik', 92, 22.5), props=[('bench', 84, 114, 19)] + DBS)]))

EX.append(E('calf_raise', 'Wspięcia na palce', 'nogi', 'Bez sprzętu (opcj. hantle)', [], '1 s w górę · pauza · 2 s w dół',
    ['Stań prosto, stopy na szerokość bioder.', 'Unieś pięty najwyżej, jak umiesz.', 'Zatrzymaj sekundę i opuść powoli.'],
    'Sprężynowanie i za szybkie tempo.',
    [('calves', 95), ('abs', 15)],
    [S(props=DBS),
     S(hip=(81.5, HIP_Y + 5), lN=('ik', 82.5, 8.5), lF=('ik', 80.5, 8.5), fN=-42, fF=-42, props=DBS)]))

EX.append(E('rdl', 'Martwy ciąg rumuński', 'nogi', 'Hantle, kettlebell lub sztanga', [[DB, KB, BB]], '3 s w dół · 1 s w górę',
    ['Kolana lekko ugięte i nieruchome.', 'Biodra w tył, ciężar blisko nóg.', 'Wróć, napinając pośladki.'],
    'Zaokrąglone plecy.',
    [('hamstrings', 90), ('glutes', 80), ('lowerback', 60), ('forearms', 40), ('upperback', 30)],
    [S(aN=('rel', 4, -28), aF=('rel', 4, -28), props=DBS),
     S(hip=(66, 45), torso=72, aN=('rel', -1, -28.8), aF=('rel', -1, -28.8), props=DBS)], ms=130))

EX.append(E('swing', 'Swing kettlebell', 'nogi', 'Kettlebell', [[KB]], 'dynamicznie',
    ['Ruch wychodzi z bioder, nie z ramion.', 'Mocny wyprost bioder wyrzuca ciężar.', 'Na dole plecy proste.'],
    'Robienie przysiadu zamiast zgięcia bioder.',
    [('glutes', 90), ('hamstrings', 75), ('lowerback', 55), ('abs', 45), ('forearms', 35), ('delts', 30)],
    [S(hip=(68, 40), torso=55, aN=('fk', 248, 244), aF=('fk', 248, 244), props=[('kb', -2.0, -5.0)]),
     S(hip=(76, 46), torso=22, aN=('fk', 292, 292), aF=('fk', 292, 292), props=[('kb', 2.0, -5.0)]),
     S(aN=('fk', 360, 362), aF=('fk', 360, 362), props=[('kb', 6.0, 0.0)])], ms=90))

EX.append(E('bridge', 'Mostek biodrowy', 'nogi', MAT, [], '1 s w górę · pauza · 2 s w dół',
    ['Stopy blisko pośladków, na szerokość bioder.', 'Unieś biodra do linii kolano–bark.', 'Napnij pośladki na 1–2 s.'],
    'Wyginanie lędźwi zamiast pracy pośladków.',
    [('glutes', 90), ('hamstrings', 55), ('lowerback', 40), ('abs', 25)],
    [back(hip=(88, 6)),
     back(hip=(84.5, 19), torso=-120, head=30)], ms=120))

EX.append(E('hip_thrust', 'Hip thrust przy ławce', 'nogi', 'Ławka (opcj. ciężar)', [[BENCH]], '1 s w górę · pauza · 2 s w dół',
    ['Łopatki oparte o brzeg ławki.', 'Unieś biodra do poziomu.', 'Broda lekko przy klatce.'],
    'Przeprost w lędźwiach na górze.',
    [('glutes', 95), ('hamstrings', 55), ('quads', 30), ('abs', 25)],
    [back(hip=(77, 7), torso=-53, head=15, lN=('ik', 107, 3.8), lF=('ik', 107, 3.8), aN=('rel', 17, -16),
          aF=('rel', 17, -16), props=[('bench', 36, 58, 18), ('db', 'N')]),
     back(hip=(83, 22), torso=-90, head=25, lN=('ik', 107, 3.8), lF=('ik', 107, 3.8), aN=('rel', 25, -2),
          aF=('rel', 25, -2), props=[('bench', 36, 58, 18), ('db', 'N')])]))

EX.append(E('donkey_kick', 'Wykopy nogi w klęku', 'nogi', MAT, [], '1 s w górę · 2 s w dół',
    ['Dłonie pod barkami, kolana pod biodrami.', 'Unieś zgiętą nogę piętą do sufitu.', 'Miednica nieruchoma.'],
    'Wyginanie pleców, żeby unieść nogę wyżej.',
    [('glutes', 90), ('hamstrings', 40), ('lowerback', 30), ('abs', 25)],
    [quad(),
     quad(lN=('fk', -192, 98), fN=95)]))

# ------------------------------------------------------------ klatka
EX.append(E('pushup', 'Pompki', 'klatka', NONE, [], '2 s w dół · 1 s w górę',
    ['Dłonie pod barkami, ciało w jednej linii.', 'Łokcie ok. 45° od tułowia.', 'Klatka prawie dotyka podłogi.'],
    'Opadające biodra.',
    [('chest', 85), ('triceps', 75), ('delts', 55), ('abs', 45)],
    [prone(31.5), prone(12)]))

_kh, _kt = line_body(31.5, (55, 5), 23.0, 49.0)
_kh2, _kt2 = line_body(12, (55, 5), 23.0, 49.0)
EX.append(E('knee_pushup', 'Pompki na kolanach', 'klatka', MAT, [], '2 s w dół · 1 s w górę',
    ['Oprzyj kolana, ciało proste od kolan do głowy.', 'Łokcie ok. 45° od tułowia.', 'Zejdź klatką nisko.'],
    'Zostawianie bioder z tyłu.',
    [('chest', 75), ('triceps', 65), ('delts', 45), ('abs', 35)],
    [prone(31.5, hip=_kh, torso=_kt, lN=('fk', 270 - _kt, 150), lF=('fk', 270 - _kt, 150), fN=150, fF=150,
           aN=('ik', 98, 2.5), aF=('ik', 98, 2.5)),
     prone(12, hip=_kh2, torso=_kt2, lN=('fk', 270 - _kt2, 150), lF=('fk', 270 - _kt2, 150), fN=150, fF=150,
           aN=('ik', 98, 2.5), aF=('ik', 98, 2.5))]))

EX.append(E('incline_pushup', 'Pompki z rękami na ławce', 'klatka', 'Ławka lub stabilny blat', [[BENCH]],
    '2 s w dół · 1 s w górę',
    ['Dłonie na brzegu ławki.', 'Ciało proste od pięt do głowy.', 'Opuszczaj klatkę do ławki.'],
    'Ławka, która może się przesunąć.',
    [('chest', 75), ('triceps', 60), ('delts', 40), ('abs', 35)],
    [prone(50.5, aN=('ik', 92, 22), aF=('ik', 92, 22), ep=(-1, -0.3), props=[('bench', 82, 118, 20)]),
     prone(33, aN=('ik', 92, 22), aF=('ik', 92, 22), ep=(-1, 0.4), props=[('bench', 82, 118, 20)])]))

EX.append(E('bench', 'Wyciskanie hantli na ławce', 'klatka', 'Hantle + ławka', [[DB, BB], [BENCH]],
    '2 s w dół · 1 s w górę',
    ['Łopatki ściągnięte i wbite w ławkę.', 'Opuszczaj do linii klatki.', 'Stopy mocno na podłodze.'],
    'Odrywanie bioder od ławki.',
    [('chest', 90), ('triceps', 70), ('delts', 55), ('forearms', 20)],
    [back(hip=(84, 23), aN=('rel', 0, 28.6), aF=('rel', 0, 28.6), ep=(1, -0.6), lN=('ik', 105, 3.8),
          lF=('ik', 105, 3.8), props=[('bench', 44, 94, 18)] + DBS),
     back(hip=(84, 23), aN=('rel', 2, 9), aF=('rel', 2, 9), ep=(1, -0.6), lN=('ik', 105, 3.8),
          lF=('ik', 105, 3.8), props=[('bench', 44, 94, 18)] + DBS)]))

EX.append(E('floor_press', 'Wyciskanie hantli z podłogi', 'klatka', 'Hantle · mata', [[DB]], '2 s w dół · 1 s w górę',
    ['Leżysz na plecach, kolana ugięte.', 'Opuszczaj, aż ramiona dotkną maty.', 'Wyciskaj nad barki.'],
    'Uderzanie łokciami o podłogę.',
    [('chest', 85), ('triceps', 75), ('delts', 45), ('forearms', 20)],
    [back(aN=('fk', 90, 90), aF=('fk', 90, 90), props=[('mat', 38, 124)] + DBS),
     back(aN=('fk', -8, 92), aF=('fk', -8, 92), props=[('mat', 38, 124)] + DBS)]))

# ------------------------------------------------------------ ramiona i barki
EX.append(E('ohp', 'Wyciskanie nad głowę', 'ramiona', 'Hantle, kettlebell, sztanga lub guma', [[DB, KB, BB, BANDS]],
    '1 s w górę · 2 s w dół',
    ['Napnij brzuch i pośladki.', 'Wyciskaj pionowo nad głowę.', 'Opuszczaj do wysokości brody.'],
    'Wyginanie lędźwi.',
    [('delts', 90), ('triceps', 70), ('traps', 50), ('abs', 40), ('upperback', 30)],
    [F(aL=('pt', -13, -6, -12, 8), aR=('pt', 13, -6, 12, 8), props=DBF),
     F(aL=('pt', -3.5, 14.5, -2.5, 28.5), aR=('pt', 3.5, 14.5, 2.5, 28.5), props=DBF)]))

EX.append(E('lateral_raise', 'Unoszenie ramion bokiem', 'ramiona', 'Hantle lub guma', [[DB, BANDS]],
    '1 s w górę · 2 s w dół',
    ['Łokcie lekko ugięte.', 'Unoś ramiona do wysokości barków.', 'Opuszczaj wolniej niż unosisz.'],
    'Za duży ciężar i bujanie tułowiem.',
    [('delts', 90), ('traps', 40), ('forearms', 25)],
    [F(props=DBF), F(aL=('fk', 182, 178), aR=('fk', -2, 2), props=DBF)]))

EX.append(E('front_raise', 'Unoszenie ramion w przód', 'ramiona', 'Hantle lub guma', [[DB, BANDS]],
    '1 s w górę · 2 s w dół',
    ['Stań prosto, brzuch napięty.', 'Unoś ręce przed siebie do barków.', 'Nie odchylaj się w tył.'],
    'Zarzucanie ciężaru biodrami.',
    [('delts', 85), ('chest', 35), ('traps', 30), ('abs', 20)],
    [S(aN=('fk', -85, -85), aF=('fk', -85, -85), props=DBS),
     S(aN=('fk', 2, 4), aF=('fk', 2, 4), props=DBS)]))

EX.append(E('curl', 'Uginanie ramion (biceps)', 'ramiona', 'Hantle, sztanga lub guma', [[DB, BB, BANDS]],
    '1 s w górę · 2 s w dół',
    ['Łokcie przyklejone do boków.', 'Ugnij ręce do końca.', 'Opuszczaj do pełnego wyprostu.'],
    'Bujanie plecami.',
    [('biceps', 95), ('forearms', 55), ('delts', 15)],
    [S(aN=('fk', -88, -80), aF=('fk', -88, -80), props=DBS),
     S(aN=('fk', -88, 72), aF=('fk', -88, 72), props=DBS)]))

EX.append(E('triceps_ext', 'Prostowanie ramion nad głową', 'ramiona', 'Hantla lub kettlebell', [[DB, KB]],
    '2 s w dół · 1 s w górę',
    ['Łokcie skierowane w górę, blisko głowy.', 'Opuść ciężar za głowę.', 'Wyprostuj ręce do góry.'],
    'Rozchodzące się na boki łokcie.',
    [('triceps', 95), ('delts', 25), ('abs', 20)],
    [S(aN=('fk', 90, 90), aF=('fk', 90, 90), props=[('db', 'N')]),
     S(aN=('fk', 82, 232), aF=('fk', 82, 232), props=[('db', 'N')])]))

EX.append(E('dips', 'Pompki tyłem na ławce', 'ramiona', 'Ławka', [[BENCH]], '2 s w dół · 1 s w górę',
    ['Dłonie na brzegu ławki, palce w przód.', 'Zginaj łokcie prosto w tył.', 'Biodra blisko ławki.'],
    'Zbyt głębokie zejście obciąża barki.',
    [('triceps', 90), ('delts', 45), ('chest', 40)],
    [S(hip=(75, 27), lN=('ik', 108, 3.5), lF=('ik', 106, 3.5), kp=(0.3, 1), aN=('ik', 67, 22), aF=('ik', 67, 22),
       ep=(-1, 0.1), fN=15, fF=15, props=[('bench', 40, 69, 19)]),
     S(hip=(75, 15), lN=('ik', 108, 3.5), lF=('ik', 106, 3.5), kp=(0.3, 1), aN=('ik', 67, 22), aF=('ik', 67, 22),
       ep=(-1, 0.1), fN=15, fF=15, props=[('bench', 40, 69, 19)])]))

EX.append(E('pike_pushup', 'Pompki w pozycji V', 'ramiona', MAT, [], '2 s w dół · 1 s w górę',
    ['Biodra wysoko, ciało w kształcie V.', 'Opuszczaj czubek głowy przed dłonie.', 'Wypchnij się do góry.'],
    'Opuszczanie bioder do zwykłej pompki.',
    [('delts', 85), ('triceps', 70), ('chest', 35), ('abs', 35), ('traps', 35)],
    [dict(hip=(70, 43), torso=120, aN=('ik', 107, 2.5), aF=('ik', 107, 2.5), lN=('ik', 48, 4.5), lF=('ik', 48, 4.5),
          fN=-55, fF=-55, ep=(-0.2, 1), props=[('mat', 36, 124)]),
     dict(hip=(76, 40), torso=137, aN=('ik', 107, 2.5), aF=('ik', 107, 2.5), lN=('ik', 48, 4.5), lF=('ik', 48, 4.5),
          fN=-55, fF=-55, ep=(-0.2, 1), props=[('mat', 36, 124)])]))

EX.append(E('shrug', 'Szrugsy (kaptury)', 'ramiona', 'Hantle lub kettlebell', [[DB, KB]], '1 s w górę · pauza',
    ['Ręce proste wzdłuż ciała.', 'Unieś barki prosto w stronę uszu.', 'Zatrzymaj i opuść powoli.'],
    'Krążenie barkami.',
    [('traps', 95), ('forearms', 45), ('upperback', 35)],
    [F(aL=('rel', -3, -28.4), aR=('rel', 3, -28.4), shrug=-0.5, props=DBF),
     F(aL=('rel', -3, -28.4), aR=('rel', 3, -28.4), shrug=4.5, props=DBF)]))

# ------------------------------------------------------------ plecy
EX.append(E('pullup', 'Podciąganie na drążku', 'plecy', 'Drążek', [[BAR]], '1 s w górę · 2 s w dół',
    ['Chwyt nieco szerszy niż barki.', 'Najpierw ściągnij łopatki.', 'Broda nad drążek, w dół powoli.'],
    'Bujanie całym ciałem.',
    [('lats', 90), ('biceps', 70), ('upperback', 60), ('forearms', 55), ('abs', 35)],
    [F(hip=(80, 50), aL=('ik', 66, 101), aR=('ik', 94, 101), lL=('ik', 75.5, 5.4), lR=('ik', 84.5, 5.4),
       epL=(-1, -0.3), epR=(1, -0.3), arms_behind=False, props=[('pullbar', 101)]),
     F(hip=(80, 66), aL=('ik', 66, 101), aR=('ik', 94, 101), lL=('ik', 75.5, 21.4), lR=('ik', 84.5, 21.4),
       epL=(-1, -0.6), epR=(1, -0.6), arms_behind=False, props=[('pullbar', 101)])], ms=130))

EX.append(E('row_db', 'Wiosłowanie hantlami', 'plecy', 'Hantle lub kettlebell', [[DB, KB]], '1 s w górę · 2 s w dół',
    ['Plecy proste, tułów mocno pochylony.', 'Ciągnij łokcie w stronę bioder.', 'Ściągnij łopatki na sekundę.'],
    'Szarpanie i unoszenie tułowia.',
    [('lats', 85), ('upperback', 80), ('biceps', 55), ('delts', 45), ('lowerback', 40), ('forearms', 35)],
    [S(hip=(66, 41), torso=68, lN=('ik', 80, 3.5), lF=('ik', 75, 3.5), aN=('rel', 1, -28.6), aF=('rel', 1, -28.6),
       props=DBS),
     S(hip=(66, 41), torso=68, lN=('ik', 80, 3.5), lF=('ik', 75, 3.5), aN=('rel', -5, -13), aF=('rel', -5, -13),
       ep=(-1, 0.8), props=DBS)]))

EX.append(E('trxrow', 'Wiosłowanie na TRX', 'plecy', 'TRX', [[TRX]], '1 s do siebie · 2 s powrót',
    ['Ciało sztywne jak deska.', 'Ciągnij łokcie w tył.', 'Im bardziej poziomo, tym trudniej.'],
    'Opadające biodra.',
    [('upperback', 85), ('lats', 75), ('biceps', 55), ('delts', 45), ('abs', 45)],
    [S(hip=(68, 38), torso=-38, lN=('ik', 96, 3.5), lF=('ik', 94, 3.5), fN=35, fF=35, aN=('rel', 24, 15),
       aF=('rel', 24, 15), props=[('strap', 124, 106)]),
     S(hip=(82, 46.5), torso=-18, lN=('ik', 96, 3.5), lF=('ik', 94, 3.5), fN=18, fF=18, aN=('rel', 8, -7),
       aF=('rel', 8, -7), props=[('strap', 124, 106)])]))

EX.append(E('band_row', 'Wiosłowanie gumą siedząc', 'plecy', 'Guma oporowa · mata', [[BANDS]], '1 s do siebie · 2 s powrót',
    ['Usiądź prosto, guma o stopy.', 'Ciągnij łokcie blisko tułowia.', 'Ściągnij łopatki.'],
    'Odchylanie się mocno w tył.',
    [('upperback', 80), ('lats', 75), ('biceps', 50), ('delts', 30)],
    [S(hip=(60, 7), torso=6, lN=('ik', 104, 6), lF=('ik', 104, 5), fN=80, fF=80, kp=(0, 1), aN=('rel', 28, -6),
       aF=('rel', 28, -6), props=[('mat', 46, 122), ('band', 'hdN', 'ftN')]),
     S(hip=(60, 7), torso=-5, lN=('ik', 104, 6), lF=('ik', 104, 5), fN=80, fF=80, kp=(0, 1), aN=('rel', 5, -14),
       aF=('rel', 5, -14), props=[('mat', 46, 122), ('band', 'hdN', 'ftN')])]))

EX.append(E('band_apart', 'Rozciąganie gumy przed sobą', 'plecy', 'Guma oporowa', [[BANDS]], '1 s na boki · 2 s powrót',
    ['Ręce proste na wysokości barków.', 'Rozciągnij gumę na boki.', 'Ściągnij łopatki, barki nisko.'],
    'Unoszenie barków do uszu.',
    [('upperback', 85), ('delts', 70), ('traps', 40)],
    [F(aL=('pt', 2.5, -2, 7.5, -1), aR=('pt', -2.5, -2, -7.5, -1), props=[('band', 'hdL', 'hdR')]),
     F(aL=('pt', -15, 0, -29, 0), aR=('pt', 15, 0, 29, 0), props=[('band', 'hdL', 'hdR')])]))

EX.append(E('superman', 'Superman', 'plecy', MAT, [], '1 s w górę · 2 s pauza',
    ['Leżysz na brzuchu, ręce przed sobą.', 'Unieś ręce, klatkę i nogi.', 'Wzrok w podłogę.'],
    'Zadzieranie głowy.',
    [('lowerback', 85), ('upperback', 70), ('glutes', 55), ('hamstrings', 45), ('delts', 30)],
    [dict(hip=(66, 6), torso=(90, 90), aN=('fk', -2, 0), aF=('fk', -2, 0), lN=('fk', 180, 180), lF=('fk', 180, 180),
          fN=180, fF=180, props=[('mat', 18, 124)]),
     dict(hip=(66, 6), torso=(82, 66), aN=('fk', 22, 20), aF=('fk', 22, 20), lN=('fk', 168, 170),
          lF=('fk', 168, 170), fN=170, fF=170, props=[('mat', 18, 124)])], ms=130))

# ------------------------------------------------------------ brzuch
def _plank(dy):
    hip, torso = line_body(18 + dy, (34, 5))
    return prone(18 + dy, hip=hip, torso=torso, aN=('fk', -90, 0), aF=('fk', -90, 0))


EX.append(E('plank', 'Deska na przedramionach', 'brzuch', MAT, [], 'trzymaj',
    ['Łokcie pod barkami.', 'Ciało w jednej linii od głowy do pięt.', 'Napnij brzuch i pośladki, oddychaj.'],
    'Biodra za wysoko lub opadają.',
    [('abs', 85), ('obliques', 65), ('delts', 40), ('glutes', 35), ('quads', 25)],
    [_plank(0), _plank(0.9)], timed=True, count=4, ms=300))


def _side(dy):
    hip, torso = line_body(18.5 + dy, (34, 4.5))
    return dict(hip=hip, torso=torso, face=0, aN=('fk', -90, -8, 1.0, 0.35), aF=('fk', 90, 90),
                lN=('ik', 34, 4.5), lF=('ik', 34, 6), fN=-20, fF=-20, props=[('mat', 24, 124)])


EX.append(E('side_plank', 'Deska bokiem', 'brzuch', MAT, [], 'trzymaj · obie strony',
    ['Łokieć pod barkiem.', 'Unieś biodra do linii prostej.', 'Nie obracaj tułowia.'],
    'Zapadające się biodra.',
    [('obliques', 90), ('abs', 55), ('delts', 45), ('glutes', 40)],
    [_side(-2.5), _side(1.5)], timed=True, count=5, ms=220))

EX.append(E('birddog', 'Bird dog', 'brzuch', MAT, [], '2 s wyprost · 2 s pauza',
    ['Dłonie pod barkami, kolana pod biodrami.', 'Wyprostuj przeciwną rękę i nogę.', 'Miednica nieruchoma.'],
    'Przekręcanie bioder.',
    [('lowerback', 75), ('glutes', 70), ('abs', 55), ('obliques', 45), ('delts', 35)],
    [quad(aN=('fk', -86, -88), lF=('fk', -90, -180), fF=-180),
     quad(aN=('fk', 6, 8), lF=('fk', -180, -182), fF=-185)], ms=140))

EX.append(E('crunch', 'Spięcia brzucha', 'brzuch', MAT, [], '1 s w górę · 2 s w dół',
    ['Lędźwie przy macie.', 'Unieś łopatki, żebra do bioder.', 'Dłonie lekko przy głowie.'],
    'Ciągnięcie głowy rękami.',
    [('abs', 90), ('obliques', 40)],
    [back(torso=(-90, -90), aN=('rel', -8, 3), aF=('rel', -8, 3), ep=(0.5, 1)),
     back(torso=(-84, -52), aN=('rel', -6.5, 8), aF=('rel', -6.5, 8), ep=(0.8, 0.7))]))

EX.append(E('bicycle', 'Rowerek na brzuch', 'brzuch', MAT, [], 'płynnie, naprzemiennie',
    ['Łopatki lekko nad matą.', 'Przyciągaj kolano do przeciwnego łokcia.', 'Druga noga prosta nisko.'],
    'Pośpiech i szarpanie szyi.',
    [('abs', 85), ('obliques', 85), ('quads', 30)],
    [back(torso=(-82, -58), aN=('rel', -6, 8), aF=('rel', -6, 8), ep=(0.8, 0.7), lN=('fk', 112, 8),
          lF=('fk', 22, 16)),
     back(torso=(-82, -58), aN=('rel', -6, 8), aF=('rel', -6, 8), ep=(0.8, 0.7), lN=('fk', 22, 16),
          lF=('fk', 112, 8))], mode='cy', count=8, ms=130))

EX.append(E('leg_raise', 'Unoszenie nóg leżąc', 'brzuch', MAT, [], '2 s w górę · 3 s w dół',
    ['Lędźwie dociśnięte do maty.', 'Unoś proste nogi do pionu.', 'Opuszczaj powoli, nie dotykaj podłogi.'],
    'Odrywanie lędźwi od maty.',
    [('abs', 90), ('obliques', 40), ('quads', 35)],
    [back(hip=(70, 6), lN=('fk', 8, 8), lF=('fk', 8, 8), fN=60, fF=60, props=[('mat', 22, 118)]),
     back(hip=(70, 6), lN=('fk', 90, 90), lF=('fk', 90, 90), fN=180, fF=180, props=[('mat', 22, 118)])], ms=130))

_tt = dict(hip=(74, 6), props=[('mat', 20, 120)])
_db0 = back(aN=('fk', 90, 90), aF=('fk', 90, 90), lN=('fk', 90, 0), lF=('fk', 90, 0), **_tt)
EX.append(E('dead_bug', 'Martwy robak', 'brzuch', MAT, [], 'wolno, z wydechem',
    ['Lędźwie przy macie przez cały czas.', 'Opuść przeciwną rękę i nogę.', 'Wróć i zmień stronę.'],
    'Wyginanie pleców.',
    [('abs', 85), ('obliques', 60), ('quads', 25)],
    [_db0, back(aN=('fk', 170, 172), aF=('fk', 90, 90), lN=('fk', 90, 0), lF=('fk', 14, 10), **_tt),
     _db0, back(aN=('fk', 90, 90), aF=('fk', 170, 172), lN=('fk', 14, 10), lF=('fk', 90, 0), **_tt)],
    mode='cy', count=12, ms=170))


def _hollow(k):
    return back(hip=(78, 6), torso=(-86 + k, -70 + k), aN=('fk', 162 - k, 162 - k), aF=('fk', 162 - k, 162 - k),
                lN=('fk', 17 + k * 0.5, 17 + k * 0.5), lF=('fk', 17 + k * 0.5, 17 + k * 0.5), fN=20, fF=20)


EX.append(E('hollow', 'Pozycja łódki (hollow)', 'brzuch', MAT, [], 'trzymaj',
    ['Lędźwie w macie.', 'Unieś barki i proste nogi.', 'Za trudno? Ugnij kolana.'],
    'Wstrzymywanie oddechu.',
    [('abs', 90), ('obliques', 50), ('quads', 35)],
    [_hollow(0), _hollow(3)], timed=True, count=4, ms=280))

EX.append(E('mountain_climber', 'Wspinaczka (mountain climber)', 'cardio', MAT, [], 'szybko, naprzemiennie',
    ['Pozycja pompki, dłonie pod barkami.', 'Przyciągaj kolana na zmianę.', 'Biodra nisko i stabilnie.'],
    'Biodra podskakują wysoko.',
    [('abs', 75), ('quads', 65), ('delts', 45), ('glutes', 35), ('obliques', 40)],
    [prone(31.5, hip=(75, 24), torso=76, lN=('ik', 72, 9), lF=('ik', 34, 6), fN=-70),
     prone(31.5, hip=(75, 27), torso=80, lN=('ik', 54, 13), lF=('ik', 54, 13), fN=-75),
     prone(31.5, hip=(75, 24), torso=76, lN=('ik', 34, 6), lF=('ik', 72, 9), fF=-70),
     prone(31.5, hip=(75, 27), torso=80, lN=('ik', 54, 13), lF=('ik', 54, 13), fN=-75)],
    mode='cy', count=4, ms=140, timed=True, cardio=True))

# ------------------------------------------------------------ cardio
_bike_frames = []
for i in range(8):
    a = -i / 8 * 2 * math.pi
    _bike_frames.append(S(hip=(72, 46), torso=36, kp=(0.8, 0.5), aN=('ik', 108, 61), aF=('ik', 108, 61),
        ep=(-0.2, -1), lN=('ik', 86 + 9 * math.cos(a), 20.5 + 9 * math.sin(a)),
        lF=('ik', 86 - 9 * math.cos(a), 20.5 - 9 * math.sin(a)), props=[('bike',)]))
EX.append(E('cardio', 'Interwały: rower', 'cardio', 'Rower lub bieżnia', [['Rower / bieżnia']],
    '30 s szybko / 30 s spokojnie',
    ['3 minuty spokojnej rozgrzewki.', '30 s szybko, 30 s spokojnie.', 'Szybko = trudno Ci mówić.'],
    'Siodełko ustawione za nisko.',
    [('quads', 80), ('calves', 60), ('glutes', 55), ('hamstrings', 45)],
    frames=_bike_frames, mode='cy', ms=90, timed=True, cardio=True))

_rope_frames = []
for i in range(8):
    p = i / 8
    h = max(0.0, -math.cos(p * 2 * math.pi)) * 6
    _rope_frames.append(F(hip=(80, HIP_Y + h), lL=('ik', 76, 3.5 + h), lR=('ik', 84, 3.5 + h),
        aL=('rel', -10, -23), aR=('rel', 10, -23), fL=250, fR=-70, props=[('rope', p)]))
EX.append(E('rope', 'Skakanka', 'cardio', 'Skakanka', [['Skakanka']], 'ok. 120 skoków na minutę',
    ['Skacz nisko, na przodostopiu.', 'Kręć nadgarstkami.', 'Łokcie blisko ciała.'],
    'Za wysokie skoki.',
    [('calves', 85), ('quads', 45), ('delts', 30), ('forearms', 30), ('abs', 25)],
    frames=_rope_frames, mode='cy', ms=70, timed=True, cardio=True))

_run_a = S(hip=(80, HIP_Y + 1), torso=6, lN=('fk', -4, -88), lF=('fk', -93, -90), fN=-15, fF=-10,
           aN=('fk', -118, -35), aF=('fk', -52, 42))
_run_b = S(hip=(80, HIP_Y + 1), torso=6, lN=('fk', -93, -90), lF=('fk', -4, -88), fN=-10, fF=-15,
           aN=('fk', -52, 42), aF=('fk', -118, -35))
EX.append(E('run', 'Bieg w miejscu (skip A)', 'cardio', NONE, [], '30 s praca / 30 s marsz',
    ['Kolana wysoko, na wysokość bioder.', 'Ląduj na przodostopiu.', 'Pracuj ramionami naprzemiennie.'],
    'Odchylanie tułowia w tył.',
    [('quads', 75), ('calves', 70), ('glutes', 55), ('abs', 40), ('hamstrings', 40)],
    [_run_a, _run_b], mode='cy', count=8, ms=80, timed=True, cardio=True))

_butt_a = S(hip=(80, HIP_Y + 1), torso=6, lN=('fk', -97, -222), lF=('fk', -90, -90), fN=-215, aN=('fk', -105, -30),
            aF=('fk', -62, 40))
_butt_b = S(hip=(80, HIP_Y + 1), torso=6, lN=('fk', -90, -90), lF=('fk', -97, -222), fF=-215, aN=('fk', -62, 40),
            aF=('fk', -105, -30))
EX.append(E('butt_kicks', 'Bieg z piętami do pośladków', 'cardio', NONE, [], '30 s praca / 30 s marsz',
    ['Pięty kieruj do pośladków.', 'Kolana skierowane w dół.', 'Lekko i rytmicznie.'],
    'Mocne pochylanie się w przód.',
    [('hamstrings', 80), ('calves', 60), ('quads', 35), ('abs', 25)],
    [_butt_a, _butt_b], mode='cy', count=8, ms=80, timed=True, cardio=True))

EX.append(E('jumping_jack', 'Pajacyki', 'cardio', NONE, [], 'równy rytm',
    ['Skok w rozkrok, ręce nad głowę.', 'Skok z powrotem.', 'Ląduj miękko.'],
    'Lądowanie na sztywnych nogach.',
    [('calves', 60), ('delts', 55), ('quads', 50), ('glutes', 40), ('abs', 25)],
    [F(lL=('ik', 76, 3.5), lR=('ik', 84, 3.5)),
     F(hip=(80, HIP_Y - 4), aL=('fk', 112, 98), aR=('fk', 68, 82), lL=('ik', 62, 3.5), lR=('ik', 98, 3.5))],
    count=6, ms=70, timed=True, cardio=True))

_stand_up = S(hip=(78, HIP_Y), aN=('fk', -85, -80), aF=('fk', -85, -80), lN=('ik', 80, 3.5), lF=('ik', 78, 3.5))
_crouch = dict(hip=(66, 24), torso=66, aN=('ik', 94, 2.5), aF=('ik', 94, 2.5), lN=('ik', 78, 3.8),
               lF=('ik', 76, 3.8), fN=0, fF=0, props=[], kp=(1, 0.2))
_bh, _bt = line_body(31.5, (36, 5))
_plk = dict(hip=_bh, torso=_bt, aN=('ik', 102, 2.5), aF=('ik', 102, 2.5), lN=('ik', 36, 5), lF=('ik', 36, 5),
            fN=-80, fF=-80, props=[], kp=(1, 0.2))
_jump = dict(hip=(78, HIP_Y + 8), torso=0, aN=('fk', 88, 88), aF=('fk', 88, 88), lN=('ik', 80, 11.5),
             lF=('ik', 78, 11.5), fN=-40, fF=-40, props=[], kp=(1, 0.2))


def _full(p):
    q = dict(p)
    # Ramiona jako punkty wzgledem barku, zeby dalo sie je plynnie mieszac.
    from rig import skeleton
    j = skeleton(q)
    for n in ('N', 'F'):
        q['a' + n] = ('pt', j['el' + n][0] - j['sh' + n][0], j['el' + n][1] - j['sh' + n][1],
                      j['hd' + n][0] - j['sh' + n][0], j['hd' + n][1] - j['sh' + n][1])
        q['l' + n] = ('ik', p['l' + n][1], p['l' + n][2])
    q.setdefault('kp', (1, 0.2))
    return q


EX.append(E('burpee', 'Burpee', 'cardio', MAT, [], 'płynnie, bez pośpiechu',
    ['Przysiad i dłonie na podłogę.', 'Nogi w tył do deski i z powrotem.', 'Wstań i podskocz.'],
    'Opadające biodra w desce.',
    [('quads', 80), ('chest', 50), ('glutes', 60), ('abs', 60), ('delts', 45), ('calves', 45)],
    [_full(_stand_up), _full(_crouch), _full(_plk), _full(_crouch), _full(_jump)],
    mode='cy', count=15, ms=120, timed=True, cardio=True))

EX.append(E('jump_squat', 'Przysiad z wyskokiem', 'cardio', NONE, [], 'dynamicznie',
    ['Zejdź do przysiadu.', 'Wyskocz mocno w górę.', 'Ląduj miękko na całych stopach.'],
    'Twarde lądowanie.',
    [('quads', 85), ('glutes', 80), ('calves', 65), ('hamstrings', 35), ('abs', 30)],
    [S(hip=(68, 30), torso=36, aN=('fk', -125, -110), aF=('fk', -125, -110)),
     S(aN=('fk', -20, 0), aF=('fk', -20, 0)),
     S(hip=(80, HIP_Y + 10), lN=('ik', 81, 13.5), lF=('ik', 79, 13.5), fN=-40, fF=-40, aN=('fk', 60, 75),
       aF=('fk', 60, 75))], mode='cy', count=9, ms=100, timed=True, cardio=True))

# ------------------------------------------------------------ rozciaganie
EX.append(E('cat_cow', 'Koci grzbiet', 'stretch', MAT, [], 'wolno, z oddechem',
    ['Wydech: zaokrąglij plecy, broda do klatki.', 'Wdech: opuść brzuch, unieś wzrok.', 'Ruszaj każdym kręgiem.'],
    'Szybkie, szarpane ruchy.',
    [('lowerback', 70), ('upperback', 60), ('abs', 45)],
    [quad(torso=(56, 108), head=40, aN=('ik', 88, 2.5), aF=('ik', 88, 2.5)),
     quad(torso=(104, 60), head=-28, aN=('ik', 88, 2.5), aF=('ik', 88, 2.5))], timed=True, ms=220))

EX.append(E('child_pose', 'Pozycja dziecka', 'stretch', MAT, [], 'trzymaj, oddychaj',
    ['Usiądź na piętach.', 'Połóż tułów na udach.', 'Wyciągnij ręce daleko w przód.'],
    'Napinanie barków.',
    [('lowerback', 60), ('lats', 55), ('glutes', 35)],
    [dict(hip=(58, 24), torso=60, aN=('ik', 93, 3), aF=('ik', 93, 3), lN=('fk', -62, 180), lF=('fk', -62, 180),
          fN=180, fF=180, props=[('mat', 30, 120)]),
     dict(hip=(52, 13), torso=100, aN=('ik', 105, 3), aF=('ik', 105, 3), lN=('fk', -22, 180), lF=('fk', -22, 180),
          fN=180, fF=180, props=[('mat', 30, 120)])], timed=True, ms=250))

EX.append(E('cobra', 'Pozycja kobry', 'stretch', MAT, [], 'trzymaj, oddychaj',
    ['Leżysz na brzuchu, dłonie przy barkach.', 'Unieś klatkę, biodra zostają.', 'Barki z dala od uszu.'],
    'Wciskanie się w ból pleców.',
    [('abs', 55), ('lowerback', 45), ('chest', 30)],
    [dict(hip=(64, 6), torso=(90, 90), aN=('ik', 85, 2.5), aF=('ik', 85, 2.5), lN=('fk', 180, 180),
          lF=('fk', 180, 180), fN=180, fF=180, ep=(-1, 0.6), props=[('mat', 18, 122)]),
     dict(hip=(64, 6), torso=(66, 30), aN=('ik', 85, 2.5), aF=('ik', 85, 2.5), lN=('fk', 180, 180),
          lF=('fk', 180, 180), fN=180, fF=180, ep=(-1, 0.1), props=[('mat', 18, 122)])], timed=True, ms=220))

EX.append(E('down_dog', 'Pies z głową w dół', 'stretch', MAT, [], 'trzymaj, oddychaj',
    ['Z deski unieś biodra wysoko.', 'Wypychaj podłogę dłońmi.', 'Kolana mogą być lekko ugięte.'],
    'Zaokrąglone plecy.',
    [('hamstrings', 65), ('calves', 60), ('delts', 45), ('lats', 35)],
    [dict(hip=(76, 25), torso=77, aN=('ik', 106, 2.5), aF=('ik', 106, 2.5), lN=('ik', 40, 6), lF=('ik', 40, 6),
          fN=-60, fF=-60, ep=(-1, 0.4), props=[('mat', 28, 124)]),
     dict(hip=(70, 42), torso=128, aN=('ik', 106, 2.5), aF=('ik', 106, 2.5), lN=('ik', 47, 4), lF=('ik', 47, 4),
          fN=-10, fF=-10, ep=(-1, 0.4), props=[('mat', 28, 124)])], timed=True, ms=170))

EX.append(E('hip_stretch', 'Rozciąganie zginaczy bioder', 'stretch', MAT, [], 'trzymaj · obie strony',
    ['Klęk na jednym kolanie.', 'Napnij pośladek tylnej nogi.', 'Przesuń biodra w przód.'],
    'Wyginanie lędźwi.',
    [('quads', 60), ('glutes', 30), ('abs', 20)],
    [dict(hip=(73, 24), torso=0, aN=('ik', 90, 30), aF=('ik', 90, 30), lN=('ik', 101, 3.8), lF=('fk', -102, 180),
          fN=0, fF=180, kpN=(0.4, 1), props=[('mat', 40, 116)]),
     dict(hip=(82, 21.5), torso=-4, aN=('ik', 96, 29), aF=('ik', 96, 29), lN=('ik', 101, 3.8),
          lF=('fk', -128, 180), fN=0, fF=180, kpN=(0.4, 1), props=[('mat', 40, 116)])], timed=True, ms=220))

EX.append(E('ham_stretch', 'Skłon w siadzie prostym', 'stretch', MAT, [], 'trzymaj, oddychaj',
    ['Usiądź z prostymi nogami.', 'Pochyl się z bioder.', 'Sięgaj w stronę stóp bez bólu.'],
    'Garbienie się i szarpanie.',
    [('hamstrings', 85), ('lowerback', 50), ('calves', 35)],
    [S(hip=(60, 7), torso=4, lN=('ik', 104.5, 6), lF=('ik', 104.5, 5), fN=85, fF=85, kp=(0, 1),
       aN=('rel', 16, -21), aF=('rel', 16, -21), props=[('mat', 46, 122)]),
     S(hip=(60, 7), torso=(48, 70), lN=('ik', 104.5, 6), lF=('ik', 104.5, 5), fN=85, fF=85, kp=(0, 1),
       aN=('rel', 27, -8), aF=('rel', 27, -8), props=[('mat', 46, 122)])], timed=True, ms=220))

MUSCLE_IDS = ['quads', 'glutes', 'hamstrings', 'chest', 'delts', 'triceps', 'biceps', 'lats', 'upperback',
              'traps', 'lowerback', 'abs', 'obliques', 'calves', 'forearms']
