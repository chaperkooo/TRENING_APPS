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


# Okladki gotowych treningow: (cwiczenie ze zdjeciem, ktora pozycja, kolor akcentu).
COVERS = {
    'seven': ('squat_bw', 'end', (255, 120, 70)),
    'abs': ('crunch', 'end', (255, 190, 40)),
    'glutes': ('bulgarian', 'end', (255, 70, 170)),
    'upper': ('ohp', 'end', (70, 130, 255)),
    'hiit': ('split', 'end', (255, 60, 90)),
    'stretch': ('side_lunge', 'end', (40, 230, 170)),
    'back': ('band_row', 'end', (160, 100, 255)),
    'dumbbell': ('lateral_raise', 'end', (40, 200, 255)),
}


def cover(photo, accent, size=(800, 400)):
    """Szeroki kadr ze zdjecia, ciemniejszy brzeg i narozniki w kolorze treningu."""
    from PIL import ImageDraw
    img = fit(photo, (size[0], size[0] * 3 // 4))
    top = (img.height - size[1]) // 2
    img = img.crop((0, top, size[0], top + size[1]))
    d = ImageDraw.Draw(img)
    w, h = size
    for x, sx in ((14, 1), (w - 15, -1)):
        for y, sy in ((14, 1), (h - 15, -1)):
            d.line([(x, y + sy * 38), (x, y), (x + sx * 38, y)], fill=accent, width=4)
    for i in range(5):
        d.rectangle([36 + i * 22, h - 40, 50 + i * 22, h - 34], fill=accent)
    return img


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
        # Miniatura: przyciety srodek, zeby postac byla wieksza na liscie.
        w, h = end.size
        zoom = end.crop((int(w * 0.17), int(h * 0.12), int(w * 0.83), int(h * 0.98)))
        fit(zoom, (240, 180)).save(os.path.join(RES, 't_%s.jpg' % ex_id), 'JPEG', quality=86)
        done.append(ex_id)
    for key, (ex_id, which, accent) in COVERS.items():
        path = os.path.join(PHOTOS, '%s_%s.png' % (ex_id, which))
        if os.path.exists(path):
            cover(Image.open(path).convert('RGB'), accent).save(os.path.join(RES, 'w_%s.jpg' % key), 'JPEG', quality=85)
    return done


if __name__ == '__main__':
    sys.dont_write_bytecode = True
    sys.path.insert(0, HERE)
    from exercises import EX
    print('zdjecia:', ', '.join(build(EX)))
