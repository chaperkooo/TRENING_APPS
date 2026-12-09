# -*- coding: utf-8 -*-
"""Klatki animacji z obrazkow Midjourney (folder photos: <id>_start.png i <id>_end.png).

Dla cwiczen, ktore maja zdjecia, zastepuje klatki a_<id>_<n>.jpg z modelu 3D:
pierwsza klatka to start, ostatnia to koniec, posrednie to plynne przejscie.
Liczba klatek zostaje taka sama, wiec Catalog.java nie trzeba zmieniac.
Samodzielnie: python3 photo_frames.py
"""
import glob
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
PHOTOS = os.path.join(HERE, 'photos')
RES = os.path.join(HERE, '..', 'common', 'src', 'main', 'resources')


def fit(img, size):
    """Przycina do proporcji 4:3 i skaluje."""
    w, h = img.size
    target = size[0] / size[1]
    if w / h > target:
        nw = int(h * target)
        img = img.crop(((w - nw) // 2, 0, (w - nw) // 2 + nw, h))
    else:
        nh = int(w / target)
        img = img.crop((0, (h - nh) // 2, w, (h - nh) // 2 + nh))
    return img.resize(size, Image.LANCZOS)


def ids():
    return sorted(os.path.basename(f)[:-len('_start.png')] for f in glob.glob(os.path.join(PHOTOS, '*_start.png')))


def build(exercises):
    by_id = {e['id']: e for e in exercises}
    done = []
    for ex_id in ids():
        e = by_id[ex_id]
        count = len(glob.glob(os.path.join(RES, 'a_%s_*.jpg' % ex_id))) or e['count']
        start = Image.open(os.path.join(PHOTOS, ex_id + '_start.png')).convert('RGB')
        end_path = os.path.join(PHOTOS, ex_id + '_end.png')
        end = Image.open(end_path).convert('RGB') if os.path.exists(end_path) else start
        a, b = fit(start, (600, 450)), fit(end, (600, 450))
        for i in range(count):
            if e['mode'] == 'cy':
                # Ruch w kolko: start -> koniec -> start, zeby petla nie skakala.
                t = 1 - abs(1 - 2 * i / count)
            else:
                t = i / (count - 1) if count > 1 else 0
            # Krotkie przejscie w srodku: wiekszosc czasu widac wyrazna pozycje.
            t = min(1.0, max(0.0, (t - 0.3) / 0.4))
            Image.blend(a, b, t).save(os.path.join(RES, 'a_%s_%d.jpg' % (ex_id, i)), 'JPEG', quality=84)
        fit(end, (240, 180)).save(os.path.join(RES, 't_%s.jpg' % ex_id), 'JPEG', quality=84)
        done.append(ex_id)
    return done


if __name__ == '__main__':
    sys.dont_write_bytecode = True
    sys.path.insert(0, HERE)
    from exercises import EX
    print('zdjecia:', ', '.join(build(EX)))
