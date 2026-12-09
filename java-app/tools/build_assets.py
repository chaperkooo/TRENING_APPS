# -*- coding: utf-8 -*-
"""Tworzy wszystkie obrazki aplikacji i plik Catalog.java z danych w exercises.py.

Uruchomienie (z folderu tools):  python3 build_assets.py
Potrzebne: Python 3, biblioteka Pillow, kompilator gcc i czcionka DejaVu Sans.
Obrazki 3D rysuje scene3d.py (geometria) i r3d.c (renderowanie).
"""
import glob
import json
import os
import sys

sys.dont_write_bytecode = True

import rig                                      # noqa: E402
import scene3d                                  # noqa: E402
import muscle_maps                              # noqa: E402
from exercises import EX, MUSCLE_IDS            # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'common', 'src', 'main', 'resources')
CORE = os.path.join(HERE, '..', 'common', 'src', 'main', 'java', 'pl', 'szkic', 'trening', 'core')


def save(img, name):
    img.save(os.path.join(RES, name), 'JPEG', quality=82, optimize=True)


def frames_of(e):
    return e['frames'] or rig.poses_for(e['keys'], e['mode'], e['count'])


def peak_index(e, frames):
    """Klatka najlepiej pokazujaca ruch."""
    if e['mode'] == 'pp':
        return len(frames) - 1
    return {'burpee': 6, 'jump_squat': 6, 'rope': 4}.get(e['id'], 0)


def exercise_images(e):
    frames = frames_of(e)
    active = dict(e['muscles'])
    for i, img in enumerate(scene3d.sequence(frames, active)):
        save(img, 'a_%s_%d.jpg' % (e['id'], i))
    peak = frames[peak_index(e, frames)]
    thumb = scene3d.sequence([peak], active, size=(240, 180), ss=3, minimum=50.0, pad=1.06)[0]
    save(thumb, 't_%s.jpg' % e['id'])
    save(muscle_maps.muscle_map(e['muscles']), 'm_%s.jpg' % e['id'])


# ---------------------------------------------------------------- okladki

COVERS = {
    'seven': ('jumping_jack', (255, 120, 70)),
    'abs': ('leg_raise', (255, 190, 40)),
    'glutes': ('lunge_rev', (255, 70, 170)),
    'upper': ('pushup', (70, 130, 255)),
    'hiit': ('jump_squat', (255, 60, 90)),
    'stretch': ('down_dog', (40, 230, 170)),
    'back': ('birddog', (160, 100, 255)),
    'dumbbell': ('ohp', (40, 200, 255)),
}


def cover(key, exercise_id, accent):
    e = next(x for x in EX if x['id'] == exercise_id)
    frames = frames_of(e)
    save(scene3d.cover(frames[peak_index(e, frames)], dict(e['muscles']), accent), 'w_%s.jpg' % key)


# ---------------------------------------------------------------- Java

def java(s):
    return json.dumps(s, ensure_ascii=False)


def strings(items):
    return 'new String[]{' + ', '.join(java(x) for x in items) + '}'


def write_catalog():
    path = os.path.join(CORE, 'Catalog.java')
    old = open(path, encoding='utf-8').read()
    muscles = old[old.index('        // krotka nazwa'):old.index('    private Catalog()')]
    muscles = muscles.rstrip()
    muscles = muscles[:muscles.rindex('}')].rstrip() if muscles.endswith('}') else muscles
    out = ['package pl.szkic.trening.core;', '', 'import java.util.LinkedHashMap;', 'import java.util.Map;', '',
           '/** Wygenerowane przez tools/build_assets.py. Zmiany rob w tools/exercises.py. */',
           'public final class Catalog {',
           '    public static final Map<String, Exercise> EXERCISES = new LinkedHashMap<String, Exercise>();',
           '    public static final Map<String, String[]> MUSCLES = new LinkedHashMap<String, String[]>();', '',
           '    private static void add(Exercise e) {', '        EXERCISES.put(e.id, e);', '    }', '']
    # Osobne metody: jedna wielka przekroczylaby limit rozmiaru metody w Javie.
    groups = [EX[i:i + 12] for i in range(0, len(EX), 12)]
    for n, group in enumerate(groups):
        out.append('    private static void load%d() {' % n)
        for e in group:
            req = 'new String[][]{' + ', '.join('{' + ', '.join(java(x) for x in g) + '}' for g in e['req']) + '}'
            out.append('        add(new Exercise(%s, %s, %s, %s,' % (java(e['id']), java(e['name']), java(e['cat']), java(e['eq'])))
            out.append('                %s, %s, %s, %s,' % (req, java(e['tempo']), java(e['timed']), java(e['cardio'])))
            out.append('                %s,' % strings(e['cues']))
            out.append('                %s,' % java(e['mistake']))
            out.append('                %s, new int[]{%s},' % (strings([m for m, _ in e['muscles']]),
                                                             ', '.join(str(p) for _, p in e['muscles'])))
            out.append('                %d, %s, %d));' % (e['count'], java(e['mode'] == 'pp'), e['ms']))
        out += ['    }', '']
    out.append('    static {')
    out += ['        load%d();' % n for n in range(len(groups))]
    out.append(muscles)
    out += ['    }', '', '    private Catalog() {', '    }', '}', '']
    open(path, 'w', encoding='utf-8').write('\n'.join(out))


def main():
    ids = [e['id'] for e in EX]
    assert len(ids) == len(set(ids))
    for e in EX:
        assert all(m in MUSCLE_IDS for m, _ in e['muscles']), e['id']
    for pattern in ('a_*', 't_*', 'm_*', 'w_*', 'ex_*', 'xray_*'):
        for f in glob.glob(os.path.join(RES, pattern)):
            os.remove(f)
    for e in EX:
        exercise_images(e)
        print(e['id'], flush=True)
    for key, spec in COVERS.items():
        cover(key, *spec)
    import photo_frames
    print('zdjecia:', ', '.join(photo_frames.build(EX)))
    write_catalog()
    print(len(EX), 'cwiczen,', len(glob.glob(os.path.join(RES, '*.jpg'))), 'obrazkow')


if __name__ == '__main__':
    main()
