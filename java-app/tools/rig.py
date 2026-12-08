# -*- coding: utf-8 -*-
"""Szkielet postaci: pozycje stawow z opisu pozycji i klatki posrednie animacji."""
import math

THIGH, SHIN, TORSO, NECK, HEAD_R, UARM, FARM = 23.0, 22.0, 26.0, 4.0, 6.3, 15.0, 14.0
ANKLE = 3.5          # wysokosc kostki nad podloga w pozycji stojacej
HIP_Y = ANKLE + THIGH + SHIN


def add(a, b):
    return (a[0] + b[0], a[1] + b[1])


def sub(a, b):
    return (a[0] - b[0], a[1] - b[1])


def mul(a, k):
    return (a[0] * k, a[1] * k)


def norm(a):
    d = math.hypot(*a) or 1.0
    return (a[0] / d, a[1] / d)


def mid(a, b, t=0.5):
    return (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)


def polar(deg):
    """Kat liczony od osi x przeciwnie do wskazowek zegara."""
    r = math.radians(deg)
    return (math.cos(r), math.sin(r))


def up(deg):
    """Kat tulowia: 0 = pionowo, dodatni = pochylenie w prawo."""
    r = math.radians(deg)
    return (math.sin(r), math.cos(r))


def solve(root, target, a, b, pole):
    """Dwie kosci: zwraca (staw, koniec). pole wskazuje, w ktora strone zgina sie staw."""
    v = sub(target, root)
    d = math.hypot(*v)
    d = max(abs(a - b) + 0.05, min(a + b - 0.02, d))
    base = math.atan2(v[1], v[0])
    alpha = math.acos(max(-1, min(1, (a * a + d * d - b * b) / (2 * a * d))))
    best = None
    for s in (1, -1):
        j = add(root, (a * math.cos(base + s * alpha), a * math.sin(base + s * alpha)))
        score = (j[0] - root[0]) * pole[0] + (j[1] - root[1]) * pole[1]
        if best is None or score > best[0]:
            best = (score, j)
    j = best[1]
    end = add(root, (d * math.cos(base), d * math.sin(base)))
    return j, add(j, mul(norm(sub(end, j)), b))


def limb(root, spec, a, b, pole):
    kind = spec[0]
    if kind == 'fk':      # ('fk', kat pierwszej kosci, kat drugiej[, skrot1, skrot2])
        s1 = spec[3] if len(spec) > 3 else 1.0
        s2 = spec[4] if len(spec) > 4 else 1.0
        j = add(root, mul(polar(spec[1]), a * s1))
        return j, add(j, mul(polar(spec[2]), b * s2))
    if kind == 'ik':      # punkt bezwzgledny
        return solve(root, (spec[1], spec[2]), a, b, pole)
    if kind == 'rel':     # punkt wzgledem poczatku konczyny
        return solve(root, add(root, (spec[1], spec[2])), a, b, pole)
    if kind == 'pt':      # staw i koniec podane wprost (skroty perspektywiczne)
        return add(root, (spec[1], spec[2])), add(root, (spec[3], spec[4]))
    raise ValueError(kind)


def skeleton(pose):
    """Liczy polozenie wszystkich stawow."""
    front = pose.get('view') == 'front'
    hip = pose['hip']
    t = pose.get('torso', 0)
    t1, t2 = t if isinstance(t, (tuple, list)) else (t, t)
    waist = add(hip, mul(up(t1), TORSO / 2))
    chest = add(waist, mul(up(t2), TORSO / 2))
    head_angle = t2 + pose.get('head', 0)
    head = add(chest, mul(up(head_angle), NECK + HEAD_R - 0.5))
    j = {'hip': hip, 'waist': waist, 'chest': chest, 'head': head, 'head_angle': head_angle}
    if front:
        side = (math.cos(math.radians(t2)), -math.sin(math.radians(t2)))
        sw = pose.get('shoulders', 9.2)
        for name, s in (('L', -1), ('R', 1)):
            sh = add(chest, add(mul(side, s * sw), mul(up(t2), -1.5 + pose.get('shrug', 0))))
            hp = add(hip, (s * 4.8, 0))
            j['sh' + name], j['hp' + name] = sh, hp
            j['el' + name], j['hd' + name] = limb(sh, pose['a' + name], UARM, FARM, pose.get('ep' + name, (s, -0.3)))
            j['kn' + name], j['ft' + name] = limb(hp, pose['l' + name], THIGH, SHIN, pose.get('kp' + name, (s, 0)))
    else:
        for name, off in (('N', (0, 0)), ('F', pose.get('flat_offset', (0, 0)))):
            sh = add(chest, add(mul(up(t2), -1.5), off))
            hp = add(hip, off)
            j['sh' + name], j['hp' + name] = sh, hp
            j['el' + name], j['hd' + name] = limb(sh, pose['a' + name], UARM, FARM, pose.get('ep', (-1, -0.2)))
            kp = pose.get('kp' + name, pose.get('kp', (1, 0.2)))
            j['kn' + name], j['ft' + name] = limb(hp, pose['l' + name], THIGH, SHIN, kp)
    return j


# ---------------------------------------------------------------- postac


# ---------------------------------------------------------------- animacja

def lerp(a, b, t):
    if isinstance(a, (int, float)) and not isinstance(a, bool):
        return a + (b - a) * t
    if isinstance(a, tuple):
        if len(a) != len(b):
            raise ValueError('rozne dlugosci %r %r' % (a, b))
        return tuple(lerp(x, y, t) for x, y in zip(a, b))
    if isinstance(a, list):
        return [lerp(x, y, t) for x, y in zip(a, b)]
    if isinstance(a, dict):
        ta, tb = a.get('torso'), b.get('torso')
        if isinstance(ta, tuple) != isinstance(tb, tuple):
            a = dict(a, torso=ta if isinstance(ta, tuple) else (ta, ta))
            b = dict(b, torso=tb if isinstance(tb, tuple) else (tb, tb))
        keys = list(a) + [k for k in b if k not in a]
        return {k: lerp(a.get(k, DEFAULTS.get(k, b.get(k))), b.get(k, DEFAULTS.get(k, a.get(k))), t) for k in keys}
    return a


DEFAULTS = {'head': 0, 'shrug': 0}


def smooth(t):
    return t * t * (3 - 2 * t)


def poses_for(keys, mode, count):
    """mode 'pp': tam i z powrotem (zapisujemy tylko droge tam). 'cy': petla."""
    out = []
    if mode == 'pp':
        a, b = keys[0], keys[-1]
        for i in range(count):
            t = i / (count - 1)
            if len(keys) == 2:
                out.append(lerp(a, b, smooth(t)))
            else:
                s = t * (len(keys) - 1)
                k = min(int(s), len(keys) - 2)
                out.append(lerp(keys[k], keys[k + 1], s - k))
    else:
        for i in range(count):
            s = i * len(keys) / count
            k = int(s)
            out.append(lerp(keys[k], keys[(k + 1) % len(keys)], s - k))
    return out
