# -*- coding: utf-8 -*-
"""Mapy miesni: realistyczna postac (Midjourney, przod i tyl) z podswietlonymi miesniami.

Samodzielnie: python3 muscle_maps.py  - odtwarza tylko obrazki m_<id>.jpg.
Obrysy sa we wspolrzednych obrazka anatomy/*.png powiekszonego 3 razy.
"""
import os
import sys

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont, ImageOps

HERE = os.path.dirname(os.path.abspath(__file__))

FRONT = {
    'chest': [[(492, 462), (500, 420), (530, 392), (580, 383), (622, 400), (628, 500), (600, 516), (555, 516), (518, 495)],
              [(655, 400), (690, 384), (735, 392), (765, 420), (778, 470), (750, 505), (712, 522), (672, 516), (652, 500)]],
    'delts': [[(420, 468), (426, 428), (447, 398), (478, 382), (506, 386), (514, 400), (494, 430), (484, 465), (462, 480), (438, 502), (418, 505)],
              [(750, 394), (778, 391), (802, 406), (826, 440), (833, 492), (815, 497), (793, 484), (781, 468), (773, 432), (757, 413)]],
    'biceps': [[(420, 508), (445, 488), (478, 482), (474, 520), (452, 562), (420, 598), (394, 596), (383, 572), (394, 535)],
               [(772, 494), (800, 490), (826, 503), (848, 545), (866, 588), (862, 606), (838, 606), (807, 582), (780, 544), (766, 518)]],
    'forearms': [[(378, 588), (418, 606), (402, 635), (372, 682), (332, 724), (308, 740), (284, 728), (302, 690), (326, 640), (350, 602)],
                 [(842, 616), (870, 600), (892, 614), (926, 662), (960, 716), (982, 752), (963, 768), (937, 755), (902, 718), (868, 688), (840, 646)]],
    'abs': [[(592, 535), (622, 524), (646, 538), (668, 530), (694, 546), (694, 600), (690, 652), (682, 694), (658, 699), (628, 699), (599, 692), (590, 640), (586, 575)]],
    'obliques': [[(494, 548), (540, 548), (584, 560), (588, 640), (596, 694), (560, 699), (524, 692), (522, 648), (500, 598)],
                 [(700, 548), (752, 543), (748, 590), (734, 648), (737, 695), (697, 700), (693, 650), (697, 600)]],
    'traps': [[(506, 384), (530, 362), (576, 336), (590, 374), (560, 381)],
              [(668, 336), (702, 356), (744, 384), (700, 382), (670, 372)]],
    'quads': [[(512, 750), (545, 765), (568, 800), (576, 862), (608, 925), (600, 985), (580, 1040), (556, 1068), (522, 1062), (495, 1048), (483, 990), (481, 920), (488, 850), (500, 790)],
              [(736, 750), (760, 782), (778, 852), (781, 922), (773, 990), (755, 1048), (727, 1062), (696, 1060), (676, 1030), (661, 988), (698, 902), (710, 815)]],
    'calves': [[(490, 1130), (522, 1138), (554, 1132), (559, 1190), (548, 1268), (520, 1328), (505, 1378), (486, 1370), (481, 1300), (466, 1232), (471, 1172)],
               [(680, 1134), (714, 1138), (744, 1132), (759, 1180), (761, 1240), (744, 1300), (729, 1378), (712, 1382), (705, 1320), (681, 1260), (666, 1190)]],
}

BACK = {
    'traps': [[(578, 250), (652, 250), (700, 300), (790, 345), (725, 380), (662, 440), (625, 520), (588, 440), (525, 380), (455, 345), (540, 300)]],
    'delts': [[(378, 372), (430, 340), (482, 344), (470, 400), (452, 458), (402, 470), (368, 440)],
              [(770, 344), (822, 340), (872, 372), (892, 432), (858, 470), (808, 458), (788, 400)]],
    'upperback': [[(472, 402), (548, 392), (610, 440), (612, 498), (560, 492), (500, 468)],
                  [(780, 402), (702, 392), (640, 440), (638, 498), (690, 492), (752, 468)]],
    'lats': [[(468, 472), (556, 500), (606, 530), (600, 610), (585, 685), (535, 700), (512, 640), (490, 560)],
             [(782, 472), (694, 500), (644, 530), (650, 610), (665, 685), (715, 700), (738, 640), (760, 560)]],
    'lowerback': [[(586, 545), (612, 530), (638, 530), (664, 545), (676, 620), (668, 700), (642, 722), (608, 722), (582, 700), (574, 620)]],
    'glutes': [[(522, 722), (618, 722), (624, 800), (610, 852), (558, 852), (526, 808)],
               [(632, 722), (728, 722), (734, 808), (702, 852), (650, 852), (636, 800)]],
    'hamstrings': [[(472, 880), (520, 852), (565, 852), (600, 872), (606, 950), (592, 1040), (562, 1080), (512, 1080), (476, 1000), (462, 920)],
                   [(652, 872), (688, 852), (735, 852), (772, 880), (790, 920), (780, 1000), (746, 1080), (692, 1080), (660, 1040), (648, 950)]],
    'calves': [[(446, 1130), (530, 1120), (550, 1180), (540, 1270), (510, 1330), (470, 1320), (446, 1240), (440, 1170)],
               [(720, 1120), (810, 1130), (822, 1180), (816, 1250), (790, 1320), (746, 1330), (714, 1270), (704, 1180)]],
    'triceps': [[(332, 470), (382, 440), (432, 470), (402, 540), (352, 590), (310, 590), (300, 540)],
                [(868, 440), (920, 470), (952, 540), (942, 590), (900, 590), (850, 540), (820, 470)]],
    'forearms': [[(232, 620), (302, 600), (330, 642), (292, 700), (262, 730), (226, 720), (216, 670)],
                 [(950, 600), (1020, 620), (1036, 670), (1030, 720), (996, 730), (962, 700), (922, 640)]],
}

# Te same progi co w aplikacji (ExerciseScreens): >=70 glowne, >=40 pomocnicze.
COLORS = {'main': (255, 52, 30), 'help': (255, 140, 20), 'light': (250, 205, 45)}
BOXES = {'front': (216, 110, 1056, 1500), 'back': (205, 110, 1045, 1500)}
_BASE = {}


def level(percent):
    return 'main' if percent >= 70 else 'help' if percent >= 40 else 'light'


def base(view):
    if view not in _BASE:
        tile = Image.open(os.path.join(HERE, 'anatomy', view + '.png')).convert('RGB')
        _BASE[view] = tile.resize((tile.width * 3, tile.height * 3), Image.LANCZOS)
    return _BASE[view]


def ramp(gray, color):
    """Koloruje wlokna: cienie ciemne, srodek w kolorze, blyski prawie biale."""
    mid = tuple(int(c * 0.88) for c in color)
    return ImageOps.colorize(gray, black=(18, 4, 6), mid=mid, white=(255, 240, 215), blackpoint=0, midpoint=92,
                             whitepoint=225)


def highlight(view, muscles):
    img = base(view)
    shapes = FRONT if view == 'front' else BACK
    gray = ImageOps.grayscale(img)
    out = Image.merge('RGB', (gray.point(lambda v: int(v * 0.66)), gray.point(lambda v: int(v * 0.82)),
                              gray.point(lambda v: min(255, int(v * 1.05 + 3)))))
    r, g, b = img.split()
    reddish = ImageChops.subtract(r, b).point(lambda v: 255 if v > 14 else 0)
    bright = gray.point(lambda v: 255 if v > 85 else 0)
    body = ImageChops.lighter(reddish, bright).filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.GaussianBlur(2))
    glow = Image.new('RGB', img.size)
    # Najpierw slabsze, potem glowne, zeby glowne byly na wierzchu.
    for name, percent in sorted(muscles, key=lambda m: m[1]):
        if name not in shapes:
            continue
        color = COLORS[level(percent)]
        mask = Image.new('L', img.size, 0)
        draw = ImageDraw.Draw(mask)
        for poly in shapes[name]:
            draw.polygon(poly, fill=255)
        mask = ImageChops.multiply(mask.filter(ImageFilter.GaussianBlur(6)), body)
        out = Image.composite(ramp(gray, color), out, mask)
        glow = ImageChops.lighter(glow, Image.composite(Image.new('RGB', img.size, color), Image.new('RGB', img.size),
                                                        mask))
    out = ImageChops.screen(out, glow.filter(ImageFilter.GaussianBlur(16)).point(lambda v: int(v * 0.45)))
    return out.crop(BOXES[view])


def muscle_map(muscles, size=(720, 660)):
    half_w, label_h = size[0] // 2, 52
    half_h = size[1] - label_h
    img = Image.new('RGB', size, (8, 11, 18))
    draw = ImageDraw.Draw(img)
    font = ImageFont.truetype('DejaVuSans-Bold.ttf', 24)
    for k, (view, label) in enumerate((('front', 'PRZÓD'), ('back', 'TYŁ'))):
        part = highlight(view, muscles)
        scale = min(half_w / part.width, half_h / part.height)
        part = part.resize((int(part.width * scale), int(part.height * scale)), Image.LANCZOS)
        img.paste(part, (k * half_w + (half_w - part.width) // 2, (half_h - part.height) // 2))
        draw.text((k * half_w + half_w // 2, size[1] - label_h // 2), label, font=font, fill=(120, 230, 255),
                  anchor='mm')
    draw.line([(half_w, 30), (half_w, size[1] - 20)], fill=(40, 70, 100), width=2)
    return img


if __name__ == '__main__':
    sys.dont_write_bytecode = True
    from exercises import EX
    res = os.path.join(HERE, '..', 'common', 'src', 'main', 'resources')
    only = sys.argv[1].split(',') if len(sys.argv) > 1 else None
    for e in EX:
        if only is None or e['id'] in only:
            muscle_map(e['muscles']).save(os.path.join(res, 'm_%s.jpg' % e['id']), 'JPEG', quality=84, optimize=True)
    print('mapy miesni gotowe')
