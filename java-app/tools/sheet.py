# -*- coding: utf-8 -*-
"""Arkusz kontrolny: python3 sheet.py wynik.png [id,id,...]  - pierwsza i druga kluczowa klatka cwiczen."""
import sys

sys.dont_write_bytecode = True

from PIL import Image, ImageDraw   # noqa: E402

import rig                         # noqa: E402
import scene3d                     # noqa: E402
from exercises import EX           # noqa: E402

W, H, COLS = 300, 225, 3
ids = sys.argv[2].split(',') if len(sys.argv) > 2 else [e['id'] for e in EX]
by_id = {e['id']: e for e in EX}
sheet = Image.new('RGB', (W * 2 * COLS, H * ((len(ids) + COLS - 1) // COLS)), 'black')
draw = ImageDraw.Draw(sheet)
for n, name in enumerate(ids):
    e = by_id[name]
    frames = e['frames'] or rig.poses_for(e['keys'], e['mode'], e['count'])
    picks = [frames[0], frames[-1] if e['mode'] == 'pp' else frames[len(frames) // 3]]
    x, y = (n % COLS) * W * 2, (n // COLS) * H
    for k, img in enumerate(scene3d.sequence(picks, dict(e['muscles']), size=(W, H))):
        sheet.paste(img, (x + k * W, y))
    draw.text((x + 4, y + 3), name, fill='white')
    draw.rectangle([x, y, x + W * 2 - 1, y + H - 1], outline=(255, 255, 255))
sheet.save(sys.argv[1])
