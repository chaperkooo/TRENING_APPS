# -*- coding: utf-8 -*-
"""Zamienia plaskie pozy (exercises.py) na postac 3D z miesniami i renderuje ja przez r3d.c.

Os x: w prawo, y: w gore, z: w strone widza. Podloga na y = 0.
"""
import copy
import ctypes
import math
import os
import subprocess
import tempfile
from array import array

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

import rig as flat

HERE = os.path.dirname(os.path.abspath(__file__))
BODY, MUSCLE, MAIN, HELP, LIGHT, METAL, NEON, DARK, MAT = range(9)
CYAN = (40, 200, 255)


# ---------------------------------------------------------------- wektory

def V(x, y, z=0.0):
    return (float(x), float(y), float(z))


def add(*vs):
    return tuple(sum(c) for c in zip(*vs))


def sub(a, b):
    return tuple(x - y for x, y in zip(a, b))


def mul(a, k):
    return tuple(x * k for x in a)


def dot(a, b):
    return sum(x * y for x, y in zip(a, b))


def length(a):
    return math.sqrt(dot(a, a))


def norm(a, fallback=(0.0, 1.0, 0.0)):
    d = length(a)
    return mul(a, 1 / d) if d > 1e-6 else fallback


def cross(a, b):
    return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])


def mix(a, b, t=0.5):
    return tuple(x + (y - x) * t for x, y in zip(a, b))


def ortho(axis, hint):
    """Wektor prostopadly do axis, mozliwie zgodny z hint."""
    v = sub(hint, mul(axis, dot(hint, axis)))
    if length(v) < 1e-3:
        v = cross(axis, (0.0, 0.0, 1.0))
        if length(v) < 1e-3:
            v = cross(axis, (1.0, 0.0, 0.0))
    return norm(v)


# ---------------------------------------------------------------- prymitywy

class Scene:
    def __init__(self):
        self.prims = []
        self.group = 0

    def new_group(self):
        self.group += 1
        return self.group

    def cone(self, a, b, ra, rb, mat, group=None, k=0.0):
        g = self.new_group() if group is None else group
        self.prims.append([0, mat, g, k] + list(a) + list(b) + [ra, rb])

    def ellipsoid(self, c, axes, radii, mat, group=None, k=0.0):
        g = self.new_group() if group is None else group
        self.prims.append([1, mat, g, k] + list(c) + list(axes[0]) + list(axes[1]) + list(axes[2]) + list(radii))

    def ball(self, c, r, mat, group=None, k=0.0):
        self.cone(c, c, r, r, mat, group, k)

    def box(self, c, half, mat, rad=0.6, axes=((1, 0, 0), (0, 1, 0), (0, 0, 1))):
        self.prims.append([2, mat, self.new_group(), 0.0] + list(c) + list(axes[0]) + list(axes[1]) + list(axes[2])
                          + list(half) + [rad])

    def packed(self):
        data = array('f')
        for p in sorted(self.prims, key=lambda q: q[2]):
            data.extend((p + [0.0] * 20)[:20])
        return data


def level(percent):
    if percent is None:
        return MUSCLE
    return MAIN if percent >= 70 else HELP if percent >= 40 else LIGHT


# ---------------------------------------------------------------- szkielet 3D

def joints3d(pose):
    """Rozszerza plaski szkielet o glebokosc i osie ciala."""
    front = pose.get('view') == 'front'
    face = pose.get('face', 1)
    j = flat.skeleton(pose)
    out = {'front': front, 'face': face}
    t = pose.get('torso', 0)
    t2 = t[1] if isinstance(t, (tuple, list)) else t
    spine = norm(V(*flat.up(t2)))

    kinds = [p[0] for p in pose.get('props', [])]
    close_hands = 'kb' in kinds or (kinds.count('db') == 1 and pose.get('aN', ('',))[0] == 'fk')

    if front:
        lat = ortho(spine, (1, 0, 0))
        fwd = (0.0, 0.0, 1.0)
        for k in ('hip', 'waist', 'chest', 'head'):
            out[k] = V(*j[k])
        for n, s in (('L', -1), ('R', 1)):
            sh, el, hd = V(*j['sh' + n]), V(*j['el' + n]), V(*j['hd' + n])
            if pose['a' + n][0] == 'pt':
                # Skrot perspektywiczny: brakujaca dlugosc kosci to glebokosc (w przod).
                d1 = math.sqrt(max(0.0, flat.UARM ** 2 - length(sub(el, sh)) ** 2))
                d2 = math.sqrt(max(0.0, flat.FARM ** 2 - length(sub(hd, el)) ** 2))
                d1 = d1 if d1 > 4 else 0.0
                el = (el[0], el[1], d1)
                hd = (hd[0], hd[1], d1 + (d2 if d2 > 4 else 0.0))
            out['sh' + n], out['el' + n], out['hd' + n] = sh, el, hd
            out['hp' + n], out['kn' + n], out['ft' + n] = V(*j['hp' + n]), V(*j['kn' + n]), V(*j['ft' + n])
        pairs = (('L', 'L', -1), ('R', 'R', 1))
    else:
        side_on = face == 0
        if side_on:      # deska bokiem: klatka zwrocona do widza
            lat = ortho(spine, (0, 1, 0))
            fwd = (0.0, 0.0, 1.0)
        else:
            lat = (0.0, 0.0, 1.0)
            fwd = norm(V(spine[1] * face, -spine[0] * face))
        shift = mul(lat, 6.5) if side_on else (0.0, 0.0, 0.0)
        for k in ('hip', 'waist', 'chest', 'head'):
            out[k] = add(V(*j[k]), shift)
        for n, s in (('N', 1), ('F', -1)):
            if side_on:
                off_arm = mul(lat, 13.0) if n == 'F' else (0.0, 0.0, 0.0)
                off_leg = mul(lat, 4.0) if n == 'F' else (0.0, 0.0, 0.0)
                za = zh = ze = zl = 0.0
            else:
                off_arm = off_leg = (0.0, 0.0, 0.0)
                za, ze, zl = 8.6 * s, 9.4 * s, 4.6 * s
                zh = (2.4 if close_hands else 8.6) * s
            out['sh' + n] = add(V(*j['sh' + n]), off_arm, (0, 0, za))
            out['el' + n] = add(V(*j['el' + n]), off_arm, (0, 0, ze))
            out['hd' + n] = add(V(*j['hd' + n]), off_arm, (0, 0, zh))
            out['hp' + n] = add(V(*j['hp' + n]), off_leg, (0, 0, zl))
            out['kn' + n] = add(V(*j['kn' + n]), off_leg, (0, 0, zl))
            out['ft' + n] = add(V(*j['ft' + n]), off_leg, (0, 0, zl))
        pairs = (('N', 'N', 1), ('F', 'F', -1))

    head_dir = norm(V(*flat.up(j['head_angle'])))
    out.update(spine=spine, lat=lat, fwd=fwd, head_dir=head_dir, pairs=pairs)
    return out


def anterior(j, a, b):
    """Przednia strona konczyny biegnacej od a do b."""
    d = norm(sub(b, a))
    if j['front'] or j['face'] == 0:
        return ortho(d, add(j['fwd'], mul(j['spine'], 0.05)))
    return ortho(d, norm(V(-d[1] * j['face'], d[0] * j['face'])))


# ---------------------------------------------------------------- cialo

def build_body(sc, pose, active, detail=False):
    j = joints3d(pose)
    u, lat, f = j['spine'], j['lat'], j['fwd']
    hip, waist, chest, head = j['hip'], j['waist'], j['chest'], j['head']
    u_low = norm(sub(waist, hip), u)
    f_low = ortho(u_low, f)

    def m(name):
        return level(active.get(name))

    def at(base, x=0.0, y=0.0, z=0.0, up=u, forward=f):
        return add(base, mul(lat, x), mul(up, y), mul(forward, z))

    t = sc.new_group()
    axes = (lat, u, f)
    sc.cone(at(hip, -3.0), at(hip, 3.0), 4.4, 4.4, BODY, t, 2.2)
    sc.ellipsoid(at(mix(hip, waist, 0.8), up=u_low, forward=f_low), (lat, u_low, f_low), (5.0, 8.0, 3.7), BODY, t, 2.2)
    sc.ellipsoid(at(chest, y=-5.5), axes, (7.4, 9.2, 4.7), BODY, t, 2.6)
    sc.cone(at(chest, -6.8, -1.2), at(chest, 6.8, -1.2), 2.7, 2.7, BODY, t, 2.0)
    sc.cone(at(chest, y=0.5), mix(chest, head, 0.72), 2.3, 2.1, BODY, t, 1.2)

    for s in (-1, 1):
        sc.ellipsoid(at(chest, 3.55 * s, -4.0, 3.55), axes, (3.9, 2.55, 1.45), m('chest'))
        for row, y in enumerate((4.2, 7.9, 11.6)):
            sc.ellipsoid(at(hip, 1.65 * s, y, 3.25 + 0.22 * row, u_low, f_low), (lat, u_low, f_low),
                         (1.5, 1.72, 1.25), m('abs'))
        sc.ellipsoid(at(waist, 4.0 * s, -3.0, 1.7), axes, (1.5, 5.0, 2.3), m('obliques'))
        sc.cone(at(chest, 1.0 * s, 2.6, -1.6), at(chest, 7.0 * s, -0.4, -1.7), 1.9, 1.35, m('traps'))
        sc.ellipsoid(at(chest, 2.5 * s, -5.0, -3.8), axes, (2.5, 4.6, 1.6), m('upperback'))
        sc.ellipsoid(at(waist, 4.4 * s, 3.4, -2.8), axes, (2.5, 6.4, 1.9), m('lats'))
        sc.cone(at(hip, 1.55 * s, 3.4, -3.3, u_low, f_low), at(waist, 1.55 * s, 2.0, -3.4), 1.55, 1.45, m('lowerback'))
        sc.ellipsoid(at(hip, 2.9 * s, -0.6, -3.0, u_low, f_low), (lat, u_low, f_low), (3.3, 3.8, 2.9), m('glutes'))

    for s in (-1, 1) if detail else ():
        # dodatkowe pasma widoczne na mapie miesni
        for i, (dy, dz) in enumerate(((-2.0, 0.0), (-4.3, 0.35), (-6.4, 0.1))):
            sc.cone(at(chest, 0.9 * s, dy, 4.0 + dz), at(chest, 7.0 * s, -1.9 - 0.45 * i, 2.3), 1.2, 0.75, m('chest'))
        for i in range(3):
            sc.cone(at(waist, 5.2 * s, 2.6 - 2.4 * i, 2.2), at(hip, 2.9 * s, 7.6 - 2.5 * i, 3.1, u_low, f_low),
                    1.0, 0.7, m('obliques'))
            sc.cone(at(waist, 6.4 * s, 4.8 - 2.3 * i, 0.2), at(waist, 1.4 * s, -0.6 - 2.3 * i, -3.9), 1.05, 0.7, m('lats'))
        sc.cone(at(chest, 0.8 * s, 0.8, -3.9), at(chest, 0.7 * s, -8.5, -4.5), 1.25, 0.7, m('traps'))
        sc.cone(at(chest, 1.0 * s, 0.6, -3.6), at(chest, 6.6 * s, -0.6, -2.7), 1.6, 1.0, m('traps'))

    # glowa z neonowym wizjerem
    hd = j['head_dir']
    hf = ortho(hd, f)
    g = sc.new_group()
    sc.ellipsoid(add(head, mul(hd, 0.6)), (lat, hd, hf), (4.2, 5.3, 4.6), BODY, g, 1.5)
    sc.ellipsoid(add(head, mul(hd, -2.0), mul(hf, 1.4)), (lat, hd, hf), (2.9, 2.8, 3.1), BODY, g, 1.5)
    if j['face'] != 0 or j['front']:
        sc.ellipsoid(add(head, mul(hd, 1.0), mul(hf, 3.95)), (lat, hd, hf), (2.9, 0.65, 1.05), NEON)

    for n, _, s in j['pairs']:
        sh, el, hand = j['sh' + n], j['el' + n], j['hd' + n]
        d1, d2 = norm(sub(el, sh), (0, -1, 0)), norm(sub(hand, el), (0, -1, 0))
        a1 = anterior(j, sh, el)
        side1 = norm(cross(d1, a1))
        g = sc.new_group()
        sc.cone(sh, el, 2.55, 1.9, BODY, g, 1.0)
        sc.cone(el, mix(el, hand, 0.9), 2.0, 1.15, BODY, g, 1.0)
        sc.ellipsoid(hand, (d2, anterior(j, el, hand), norm(cross(d2, anterior(j, el, hand)))), (2.1, 1.4, 1.7),
                     BODY, g, 0.8)
        if detail:
            sc.ellipsoid(add(mix(sh, el, 0.13), mul(a1, 1.2)), (d1, a1, side1), (4.2, 2.2, 2.2), m('delts'))
            sc.ellipsoid(add(mix(sh, el, 0.10), mul(side1, 1.3 * s * (-1 if j['front'] else 1))), (d1, a1, side1),
                         (4.4, 2.3, 2.1), m('delts'))
            sc.ellipsoid(add(mix(sh, el, 0.13), mul(a1, -1.2)), (d1, a1, side1), (4.2, 2.2, 2.2), m('delts'))
        else:
            sc.ellipsoid(mix(sh, el, 0.12), (d1, a1, side1), (4.3, 3.2, 3.2), m('delts'))
        sc.ellipsoid(add(mix(sh, el, 0.60), mul(a1, 1.15)), (d1, a1, side1), (4.2, 1.85, 2.0), m('biceps'))
        sc.ellipsoid(add(mix(sh, el, 0.58), mul(a1, -1.15)), (d1, a1, side1), (5.0, 1.9, 2.05), m('triceps'))
        a2 = anterior(j, el, hand)
        sc.ellipsoid(mix(el, hand, 0.30), (d2, a2, norm(cross(d2, a2))), (4.8, 2.15, 2.2), m('forearms'))

        hp, kn, ft = j['hp' + n], j['kn' + n], j['ft' + n]
        t1, t2 = norm(sub(kn, hp), (0, -1, 0)), norm(sub(ft, kn), (0, -1, 0))
        q = anterior(j, hp, kn)
        r = anterior(j, kn, ft)
        g = sc.new_group()
        sc.cone(hp, kn, 3.9, 2.35, BODY, g, 1.2)
        sc.cone(kn, ft, 2.35, 1.35, BODY, g, 1.2)
        side = norm(cross(t1, q))
        if detail:
            out = side if side[0] * (-1 if n == 'L' else 1) > 0 else mul(side, -1)
            sc.ellipsoid(add(mix(hp, kn, 0.47), mul(q, 2.3)), (t1, q, side), (9.2, 1.9, 1.55), m('quads'))
            sc.ellipsoid(add(mix(hp, kn, 0.52), mul(q, 1.2), mul(out, 1.9)), (t1, q, side), (8.4, 1.9, 1.5), m('quads'))
            sc.ellipsoid(add(mix(hp, kn, 0.73), mul(q, 1.5), mul(out, -1.55)), (t1, q, side), (4.6, 1.8, 1.55),
                         m('quads'))
            for z in (-1.35, 1.35):
                sc.ellipsoid(add(mix(hp, kn, 0.52), mul(q, -1.8), mul(side, z)), (t1, q, side), (8.6, 2.0, 1.55),
                             m('hamstrings'))
            side2 = norm(cross(t2, r))
            for z in (-1.1, 1.1):
                sc.ellipsoid(add(mix(kn, ft, 0.29), mul(r, -1.4), mul(side2, z)), (t2, r, side2), (5.9, 1.8, 1.35),
                             m('calves'))
            sc.ellipsoid(add(mix(kn, ft, 0.34), mul(r, 1.25), mul(side2, 0.6)), (t2, r, side2), (5.6, 1.0, 1.05), MUSCLE)
        else:
            sc.ellipsoid(add(mix(hp, kn, 0.50), mul(q, 1.75)), (t1, q, side), (9.4, 2.7, 3.3), m('quads'))
            sc.ellipsoid(add(mix(hp, kn, 0.52), mul(q, -1.75)), (t1, q, side), (8.4, 2.45, 3.0), m('hamstrings'))
            sc.ellipsoid(add(mix(kn, ft, 0.30), mul(r, -1.35)), (t2, r, norm(cross(t2, r))), (6.2, 2.1, 2.4),
                         m('calves'))
        shoe(sc, j, pose, n, ft)
    return j


def shoe(sc, j, pose, n, ft):
    if j['front']:
        s = -1 if n == 'L' else 1
        heel, toe = add(ft, V(0, -1.4, -1.2)), add(ft, V(s * 1.2, -1.8, 4.4))
        down = (0.0, -1.0, 0.0)
    else:
        ang = flat.polar(pose.get('f' + n, 0))
        u = V(*ang)
        down = V(ang[1], -ang[0])
        if down[1] > 0:
            down = mul(down, -1)
        heel = add(ft, mul(u, -1.2), mul(down, 1.2))
        toe = add(ft, mul(u, 5.4), mul(down, 1.7))
    sc.cone(heel, toe, 2.1, 1.55, DARK)
    sc.cone(add(heel, mul(down, 1.75)), add(toe, mul(down, 1.25)), 0.55, 0.5, NEON)


# ---------------------------------------------------------------- sprzet

def dumbbell(sc, c, axis):
    sc.cone(add(c, mul(axis, -3.7)), add(c, mul(axis, 3.7)), 0.75, 0.75, METAL)
    up = ortho(axis, (0, 1, 0))
    side = norm(cross(axis, up))
    for s in (-1, 1):
        p = add(c, mul(axis, 3.4 * s))
        sc.ellipsoid(p, (axis, up, side), (1.35, 3.0, 3.0), METAL)
        sc.ellipsoid(add(p, mul(axis, 1.2 * s)), (axis, up, side), (0.45, 1.2, 1.2), NEON)


def build_prop(sc, pose, j, prop):
    kind, a = prop[0], prop[1:]
    axis_x, axis_z = (1.0, 0.0, 0.0), (0.0, 0.0, 1.0)
    if kind == 'mat':
        sc.box(V((a[0] + a[1]) / 2, -0.2, 0), ((a[1] - a[0]) / 2, 0.8, 12), MAT, 0.7)
        for z in (-12, 12):
            sc.cone(V(a[0], 0.2, z), V(a[1], 0.2, z), 0.35, 0.35, NEON)
    elif kind in ('bench', 'box'):
        x0, x1, h = a
        sc.box(V((x0 + x1) / 2, h - 2.2, 0), ((x1 - x0) / 2, 2.2, 8.5), DARK, 1.6)
        sc.cone(V(x0 + 1.5, h - 3.6, 8.4), V(x1 - 1.5, h - 3.6, 8.4), 0.45, 0.45, NEON)
        for x in (x0 + 4, x1 - 4):
            for z in (-6, 6):
                sc.cone(V(x, 0.8, z), V(x, h - 4, z), 1.1, 1.1, METAL)
            sc.cone(V(x, 0.8, -8), V(x, 0.8, 8), 1.1, 1.1, METAL)
    elif kind == 'wall':
        x = a[0]
        sc.box(V(x - 2.5, 50, -2), (2.5, 52, 14), MAT, 0.6)
        sc.cone(V(x, 1, 12), V(x, 101, 12), 0.45, 0.45, NEON)
    elif kind == 'db':
        n = a[0]
        axis = axis_x if n in ('L', 'R') else axis_z
        dumbbell(sc, j['hd' + n], axis)
    elif kind == 'kb':
        names = ('N', 'F') if 'hdN' in j else ('L', 'R')
        base = mix(j['hd' + names[0]], j['hd' + names[1]])
        ball = add(base, V(a[0], a[1]))
        sc.ball(ball, 4.9, METAL)
        sc.ball(add(ball, V(0, 0, 4.4)), 1.2, NEON)
        top = mix(base, ball, 0.1)
        for s in (-2.6, 2.6):
            sc.cone(add(ball, V(s, 2.4)), add(top, V(s * 0.8, 0.4)), 0.8, 0.8, METAL)
        sc.cone(add(top, V(-2.1, 0.4)), add(top, V(2.1, 0.4)), 0.8, 0.8, METAL)
    elif kind == 'pullbar':
        y = a[0]
        for x in (46, 114):
            sc.cone(V(x, 0, 0), V(x, y + 2, 0), 1.4, 1.4, METAL)
            sc.cone(V(x, 1, -9), V(x, 1, 9), 1.4, 1.4, METAL)
        sc.cone(V(46, y, 0), V(114, y, 0), 1.15, 1.15, METAL)
        for x in (47.5, 112.5):
            sc.ball(V(x, y, 0), 1.9, NEON)
    elif kind == 'strap':
        anchor = V(a[0], a[1], 0)
        for n in ('N', 'F'):
            sc.cone(anchor, j['hd' + n], 0.45, 0.45, NEON)
            sc.cone(add(j['hd' + n], V(0, 0, -2.2)), add(j['hd' + n], V(0, 0, 2.2)), 0.9, 0.9, DARK)
        sc.ball(anchor, 1.8, METAL)
    elif kind == 'band':
        names = [q for q in a if isinstance(q, str)]
        if names == ['hdL', 'hdR']:
            sc.cone(j['hdL'], j['hdR'], 0.6, 0.6, NEON)
        else:
            for s in (('N', 'N'), ('F', 'F')):
                sc.cone(j['hd' + s[0]], j['ft' + s[1]], 0.55, 0.55, NEON)
    elif kind == 'rope':
        theta = a[0] * 2 * math.pi
        left, right = j['hdL'], j['hdR']
        pts = []
        for i in range(19):
            t = i / 18
            s = math.sin(math.pi * t) ** 0.6
            p = mix(left, right, t)
            x = p[0] + math.sin(math.pi * t) * (t - 0.5) * 24
            y = p[1] + math.cos(theta) * 56 * s
            pts.append(V(x, max(0.6, y), p[2] + math.sin(theta) * 30 * s))
        g = sc.new_group()
        for p, q in zip(pts, pts[1:]):
            sc.cone(p, q, 0.5, 0.5, NEON, g)
    elif kind == 'roller':
        sc.cone(V(a[0], 5, -8), V(a[0], 5, 8), 5, 5, DARK)
        for z in (-8.4, 8.4):
            sc.ellipsoid(V(a[0], 5, z), (axis_x, (0, 1, 0), axis_z), (3.2, 3.2, 0.8), NEON)
    elif kind == 'bike':
        hub, rear, seat, bars, crank = V(104, 17), V(62, 15), V(71, 43), V(108, 60), V(86, 20.5)
        sc.ellipsoid(hub, (axis_x, (0, 1, 0), axis_z), (14, 14, 2.2), METAL)
        sc.ellipsoid(hub, (axis_x, (0, 1, 0), axis_z), (5, 5, 2.8), DARK)
        g = sc.new_group()
        for i in range(24):
            p, q = i / 24 * 2 * math.pi, (i + 1) / 24 * 2 * math.pi
            sc.cone(add(hub, V(14 * math.cos(p), 14 * math.sin(p), 2.2)),
                    add(hub, V(14 * math.cos(q), 14 * math.sin(q), 2.2)), 0.45, 0.45, NEON, g)
        for p, q in ((rear, crank), (crank, seat), (crank, V(104, 40)), (V(104, 40), bars), (hub, V(104, 40)),
                     (rear, V(62, 2)), (hub, V(106, 2))):
            sc.cone(p, q, 1.5, 1.5, DARK)
        for x0, x1 in ((52, 72), (92, 118)):
            sc.cone(V(x0, 1.6, 0), V(x1, 1.6, 0), 1.5, 1.5, METAL)
        sc.cone(add(seat, V(-6, 0.5)), add(seat, V(5, 0.5)), 1.9, 1.5, DARK)
        sc.cone(add(bars, V(0, 0, -8.6)), add(bars, V(0, 0, 8.6)), 1.2, 1.2, METAL)
        sc.ball(crank, 3.2, METAL)
        for n, z in (('N', 4.6), ('F', -4.6)):
            foot = add(j['ft' + n], V(0, -3.4, 0))
            sc.cone(V(crank[0], crank[1], z * 0.6), V(foot[0], foot[1], z), 0.8, 0.8, METAL)
            sc.box(V(foot[0] + 1.5, foot[1], z), (3.4, 0.7, 2.2), DARK, 0.3)


def build(pose, active):
    sc = Scene()
    j = build_body(sc, pose, active)
    for prop in pose.get('props', []):
        build_prop(sc, pose, j, prop)
    return sc


# ---------------------------------------------------------------- kamera i render

def camera_angles(pose):
    if pose.get('view') == 'front':
        return math.radians(24), math.radians(9)
    if pose.get('face', 1) == 0:
        return math.radians(14), math.radians(10)
    t = pose.get('torso', 0)
    t = t[0] if isinstance(t, (tuple, list)) else t
    lying = abs(t) > 55
    side = pose.get('face', 1)
    return (math.radians(22) * side, math.radians(18)) if lying else (math.radians(34) * side, math.radians(9))


def basis(yaw, pitch):
    back = (math.sin(yaw) * math.cos(pitch), math.sin(pitch), math.cos(yaw) * math.cos(pitch))
    f = mul(back, -1)
    r = norm(cross(f, (0, 1, 0)))
    return r, cross(r, f), f


def extents(scene, r, u, f):
    xs, ys, zs = [], [], []
    for p in scene.prims:
        mat = p[1]
        if mat == MAT:
            continue
        if p[0] == 0:
            ends = [(p[4:7], p[10]), (p[7:10], p[11])]
        elif p[0] == 1:
            ends = [(p[4:7], max(p[16:19]))]
        else:
            c, h = p[4:7], p[16:19]
            ends = [((c[0] + sx * h[0], c[1] + sy * h[1], c[2] + sz * h[2]), 0)
                    for sx in (-1, 1) for sy in (-1, 1) for sz in (-1, 1)]
        for c, rad in ends:
            xs += [dot(c, r) - rad, dot(c, r) + rad]
            ys += [dot(c, u) - rad, dot(c, u) + rad]
            zs.append(dot(c, f))
    return min(xs), max(xs), min(ys), max(ys), min(zs), max(zs)


def framing(scenes, yaw, pitch, aspect, pad=1.14, minimum=62.0):
    """Wspolny kadr dla calej animacji: (cel, wysokosc widoku)."""
    r, u, f = basis(yaw, pitch)
    boxes = [extents(s, r, u, f) for s in scenes]
    x0, x1 = min(b[0] for b in boxes), max(b[1] for b in boxes)
    y0, y1 = min(b[2] for b in boxes), max(b[3] for b in boxes)
    height = max((y1 - y0) * pad + 5, (x1 - x0) * pad / aspect, minimum)
    cx, cy = (x0 + x1) / 2, (y0 + y1) / 2 - 1.5
    cz = (min(b[4] for b in boxes) + max(b[5] for b in boxes)) / 2
    target = add(mul(r, cx), mul(u, cy), mul(f, cz))
    return target, height


_LIB = None


def library():
    global _LIB
    if _LIB is None:
        out = os.path.join(tempfile.mkdtemp(prefix='szkic3d_'), 'r3d.so')
        subprocess.check_call(['gcc', '-O3', '-march=native', '-ffast-math', '-fopenmp', '-shared', '-fPIC',
                               os.path.join(HERE, 'r3d.c'), '-o', out, '-lm'])
        _LIB = ctypes.CDLL(out)
    return _LIB


def draw(scene, target, height, yaw, pitch, size, ss=2, accent=CYAN, floor=True, dist=420.0):
    w, h = size[0] * ss, size[1] * ss
    prims = scene.packed()
    cam = array('f', [yaw, pitch, target[0], target[1], target[2], height, dist,
                      accent[0], accent[1], accent[2], 1.0 if floor else 0.0])
    rgb = (ctypes.c_ubyte * (w * h * 3))()
    glow = (ctypes.c_ubyte * (w * h * 3))()
    ptr = (ctypes.c_float * len(prims)).from_buffer(prims)
    cptr = (ctypes.c_float * len(cam)).from_buffer(cam)
    library().render(ptr, len(prims) // 20, cptr, w, h, rgb, glow)
    base = Image.frombuffer('RGB', (w, h), rgb, 'raw', 'RGB', 0, 1).resize(size, Image.LANCZOS)
    light = Image.frombuffer('RGB', (w, h), glow, 'raw', 'RGB', 0, 1).resize((size[0] // 2, size[1] // 2),
                                                                             Image.BILINEAR)
    radius = size[0] / 90.0
    wide = light.filter(ImageFilter.GaussianBlur(radius)).resize(size, Image.BILINEAR)
    tight = light.filter(ImageFilter.GaussianBlur(radius / 3)).resize(size, Image.BILINEAR)
    base = ImageChops.screen(base, wide)
    return ImageChops.screen(base, tight.point(lambda v: v // 2))


def sequence(poses, active, size=(600, 450), accent=CYAN, ss=2, minimum=62.0, pad=1.14):
    """Renderuje liste pozycji z jedna, wspolna kamera."""
    yaw, pitch = camera_angles(poses[0])
    scenes = [build(copy.deepcopy(p), active) for p in poses]
    target, height = framing(scenes, yaw, pitch, size[0] / size[1], pad, minimum)
    return [draw(s, target, height, yaw, pitch, size, ss, accent) for s in scenes]


def cover(pose, active, accent, size=(800, 400)):
    """Okladka programu: postac po prawej stronie, lewa strona z poswiata i naroznikami HUD."""
    pose = copy.deepcopy(pose)
    pose['props'] = [p for p in pose.get('props', []) if p[0] != 'mat']
    yaw, pitch = camera_angles(pose)
    sc = build(pose, active)
    target, height = framing([sc], yaw, pitch, size[0] / size[1], 1.12, 66.0)
    r = basis(yaw, pitch)[0]
    box = extents(sc, *basis(yaw, pitch))
    free = height * size[0] / size[1] - (box[1] - box[0])
    target = sub(target, mul(r, max(0.0, free * 0.28)))
    img = draw(sc, target, height, yaw, pitch, size, 2, accent)
    d = ImageDraw.Draw(img)
    hud(d, size, accent)
    for i in range(5):
        d.rectangle([34 + i * 22, size[1] - 40, 48 + i * 22, size[1] - 34], fill=accent)
    return img


# ---------------------------------------------------------------- mapa miesni (przod i tyl)

MAP_POSE = dict(view='front', hip=(80, flat.THIGH + flat.SHIN + 3.0), torso=0, aL=('fk', 247, 255),
                aR=('fk', -67, -75), lL=('ik', 73, 3.5), lR=('ik', 87, 3.5), props=[])


def muscle_map(muscles, size=(720, 700)):
    sc = Scene()
    build_body(sc, copy.deepcopy(MAP_POSE), dict(muscles), detail=True)
    half = (size[0] // 2, size[1])
    img = Image.new('RGB', size)
    for k, yaw in enumerate((0.0, math.pi)):
        pitch = math.radians(4)
        target, height = framing([sc], yaw, pitch, half[0] / half[1], pad=1.07)
        height *= 1.06
        target = add(target, (0.0, -3.0, 0.0))
        img.paste(draw(sc, target, height, yaw, pitch, half, ss=2), (k * half[0], 0))
    d = ImageDraw.Draw(img)
    font = ImageFont.truetype('DejaVuSans-Bold.ttf', 24)
    for k, label in enumerate(('PRZÓD', 'TYŁ')):
        d.text((half[0] * k + half[0] // 2, size[1] - 30), label, font=font, fill=(120, 230, 255), anchor='mm')
    d.line([(half[0], 40), (half[0], size[1] - 40)], fill=(32, 92, 130), width=2)
    hud(d, size)
    return img


def hud(d, size, color=(60, 190, 230), arm=34, inset=12):
    """Narozniki jak na wyswietlaczu przeziernym."""
    w, h = size
    for x, sx in ((inset, 1), (w - 1 - inset, -1)):
        for y, sy in ((inset, 1), (h - 1 - inset, -1)):
            d.line([(x, y + sy * arm), (x, y), (x + sx * arm, y)], fill=color, width=3)
