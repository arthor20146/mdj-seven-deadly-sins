"""Dessine les 33 icônes de pouvoir (32x32) du pack SDS. Formes originales et génériques."""
import math
import os
import sys
from PIL import Image, ImageDraw

N = 32


def canvas():
    im = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def rgb(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def outline(im, color="#1b1420"):
    """Contour sombre d'1 pixel autour de la forme, style pixel art."""
    src = im.copy()
    px, out = src.load(), im.load()
    c = rgb(color)
    for y in range(N):
        for x in range(N):
            if px[x, y][3] > 0:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < N and 0 <= ny < N and px[nx, ny][3] > 128:
                    out[x, y] = c
                    break
    return im


def poly(d, pts, fill):
    d.polygon(pts, fill=rgb(fill))


def ell(d, box, fill, width=0, line=None):
    if width:
        d.ellipse(box, outline=rgb(line or fill), width=width)
    else:
        d.ellipse(box, fill=rgb(fill))


def line(d, pts, fill, w=1):
    d.line(pts, fill=rgb(fill), width=w)


def star(d, cx, cy, r1, r2, n, fill, rot=-90):
    pts = []
    for i in range(n * 2):
        r = r1 if i % 2 == 0 else r2
        a = math.radians(rot + i * 180 / n)
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    poly(d, pts, fill)


def heart(d, cx, cy, s, fill):
    ell(d, (cx - s, cy - s * 0.8, cx, cy + s * 0.2), fill)
    ell(d, (cx, cy - s * 0.8, cx + s, cy + s * 0.2), fill)
    poly(d, [(cx - s, cy - s * 0.25), (cx + s, cy - s * 0.25), (cx, cy + s * 1.05)], fill)


def spiral(d, cx, cy, turns, rmax, fill, w=2, start=0):
    pts = []
    steps = 80
    for i in range(steps + 1):
        t = i / steps
        a = start + t * turns * 2 * math.pi
        r = 1 + t * rmax
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    d.line(pts, fill=rgb(fill), width=w)


def sword(d, x0, y0, x1, y1, blade="#d9dee6", edge="#9aa3b0", guard="#d4a640", grip="#8a2b2b"):
    # lame en diagonale de (x0,y0) pointe vers (x1,y1) garde
    d.line([(x0, y0), (x1, y1)], fill=rgb(blade), width=4)
    d.line([(x0 + 1, y0), (x1 + 1, y1)], fill=rgb(edge), width=1)
    gx, gy = x1, y1
    d.line([(gx - 4, gy - 4 + 8), (gx + 4, gy - 4)], fill=rgb(guard), width=3)
    d.line([(gx, gy), (gx + 4, gy + 4)], fill=rgb(grip), width=3)
    ell(d, (gx + 4, gy + 4, gx + 7, gy + 7), guard)


# ---------------------------------------------------------------- icônes

def full_counter():
    im, d = canvas()
    d.arc((2, 2, 29, 29), 200, 520, fill=rgb("#ff8a1f"), width=3)
    poly(d, [(26, 4), (30, 10), (23, 10)], "#ff8a1f")
    sword(d, 8, 8, 20, 20)
    return outline(im)


def mere_gaia():
    im, d = canvas()
    for row in range(4):
        y = 8 + row * 5
        off = 0 if row % 2 == 0 else 4
        for col in range(-1, 4):
            x = 4 + off + col * 8
            x0, x1 = max(4, x), min(27, x + 7)
            if x1 > x0:
                d.rectangle((x0, y, x1, y + 4), fill=rgb("#8d8f93" if (row + col) % 2 else "#a3a5a9"))
                d.line([(x0, y + 4), (x1, y + 4)], fill=rgb("#5e6064"))
    d.rectangle((4, 6, 27, 8), fill=rgb("#5fa043"))
    for x in (6, 12, 19, 24):
        d.point((x, 9), fill=rgb("#5fa043"))
    return outline(im)


def snatch():
    im, d = canvas()
    heart(d, 21, 9, 6, "#e0303a")
    # main ouverte qui attrape
    d.rounded_rectangle((5, 16, 17, 27), 3, fill=rgb("#e7b48f"))
    for i, x in enumerate((6, 9, 12, 15)):
        d.rounded_rectangle((x, 9 + (i % 2), x + 2, 17), 1, fill=rgb("#e7b48f"))
    d.rounded_rectangle((16, 17, 21, 20), 1, fill=rgb("#e7b48f"))
    d.line([(7, 22), (15, 22)], fill=rgb("#c78e68"))
    return outline(im)


def chastiefol():
    im, d = canvas()
    d.line([(6, 26), (22, 10)], fill=rgb("#7a5230"), width=3)
    poly(d, [(20, 12), (28, 3), (25, 13)], "#4caf50")
    poly(d, [(20, 12), (28, 3), (18, 7)], "#7ed957")
    line(d, [(21, 11), (27, 4)], "#2e7d32")
    ell(d, (4, 24, 9, 29), "#d4a640")
    return outline(im)


def invasion():
    im, d = canvas()
    ell(d, (3, 9, 28, 23), "#f5f0f6")
    ell(d, (10, 9, 21, 22), "#e85aa8")
    ell(d, (13, 12, 18, 19), "#2a0f22")
    d.point((14, 13), fill=rgb("#ffffff"))
    d.arc((3, 6, 28, 26), 200, 340, fill=rgb("#b03a82"), width=2)
    return outline(im)


def perfect_cube():
    im, d = canvas()
    top = [(16, 4), (28, 10), (16, 16), (4, 10)]
    left = [(4, 10), (16, 16), (16, 29), (4, 23)]
    right = [(16, 16), (28, 10), (28, 23), (16, 29)]
    poly(d, top, "#b9a6ff")
    poly(d, left, "#7c5ce0")
    poly(d, right, "#5a3fc0")
    for a, b in ((top[0], top[1]), (top[1], right[2]), (left[2], left[3])):
        line(d, [a, b], "#e6dcff")
    d.point((10, 9), fill=rgb("#ffffff"))
    return outline(im)


def the_one():
    im, d = canvas()
    star(d, 16, 16, 15, 9, 12, "#ffb31a")
    ell(d, (8, 8, 24, 24), "#ffd84a")
    ell(d, (11, 11, 21, 21), "#fff3a8")
    return outline(im, "#7a3d00")


def lumiere_deesse():
    im, d = canvas()
    heart(d, 16, 15, 10, "#fff6d6")
    heart(d, 16, 15, 6, "#ffd86b")
    for (x, y) in ((4, 5), (27, 6), (26, 25)):
        star(d, x, y, 3, 1, 4, "#fff6a0")
    return outline(im, "#7a5a10")


def charge_porc():
    im, d = canvas()
    ell(d, (8, 6, 29, 27), "#f2a2b5")
    poly(d, [(10, 9), (12, 2), (16, 7)], "#e88aa0")
    poly(d, [(21, 7), (26, 2), (27, 10)], "#e88aa0")
    ell(d, (14, 15, 25, 23), "#e57d98")
    ell(d, (16, 18, 18, 20), "#7a2b3d")
    ell(d, (21, 18, 23, 20), "#7a2b3d")
    d.point((14, 12), fill=rgb("#2a1a1a"))
    d.point((22, 11), fill=rgb("#2a1a1a"))
    for y in (10, 16, 22):
        line(d, [(1, y), (6, y)], "#ffffff")
    return outline(im)


def lecture_coeur():
    im, d = canvas()
    heart(d, 16, 14, 9, "#79c7ef")
    heart(d, 16, 14, 5, "#c9ecff")
    d.arc((1, 14, 15, 30), 180, 330, fill=rgb("#e6f7ff"), width=2)
    d.arc((17, 14, 31, 30), 210, 360, fill=rgb("#e6f7ff"), width=2)
    return outline(im)


def ominous_nebula():
    im, d = canvas()
    ell(d, (2, 2, 29, 29), "#2b1640")
    spiral(d, 16, 16, 2.6, 13, "#a64dff", 2)
    spiral(d, 16, 16, 2.6, 13, "#e0b3ff", 1, start=math.pi)
    ell(d, (13, 13, 18, 18), "#0d0614")
    return outline(im)


def tenebres():
    im, d = canvas()
    ell(d, (4, 3, 26, 25), "#c8c8e0")
    ell(d, (10, 1, 30, 21), (0, 0, 0, 0)) if False else None
    d.ellipse((10, 1, 30, 21), fill=(0, 0, 0, 0))
    for (x, y, r) in ((6, 24, 4), (13, 26, 5), (21, 25, 4), (27, 22, 3)):
        ell(d, (x - r, y - r, x + r, y + r), "#2a2333")
    return outline(im)


def critical_over():
    im, d = canvas()
    d.line([(7, 28), (22, 7)], fill=rgb("#6b4a2b"), width=3)
    poly(d, [(18, 6), (27, 3), (29, 12), (22, 13)], "#c92a2a")
    poly(d, [(20, 7), (26, 5), (27, 11), (22, 11)], "#f0c040")
    poly(d, [(22, 7), (25, 0), (24, 7)], "#c92a2a")
    return outline(im)


def silence():
    im, d = canvas()
    d.rounded_rectangle((3, 4, 26, 21), 6, fill=rgb("#e8e2f2"))
    poly(d, [(8, 20), (6, 28), (14, 20)], "#e8e2f2")
    for x in (9, 14, 19):
        ell(d, (x - 1, 11, x + 1, 13), "#6a4c93")
    line(d, [(18, 14), (30, 28)], "#d6243a", 3)
    line(d, [(30, 14), (18, 28)], "#d6243a", 3)
    return outline(im)


def elan():
    im, d = canvas()
    for i, y in enumerate((9, 15, 21)):
        line(d, [(1, y), (9 - i, y)], "#ffd8a8", 2)
    star(d, 19, 15, 12, 5, 5, "#ff7b1c")
    star(d, 19, 15, 7, 3, 5, "#ffc04d")
    return outline(im)


def ground_gladius():
    im, d = canvas()
    d.rectangle((1, 24, 30, 29), fill=rgb("#6b4a2b"))
    d.line([(1, 24), (30, 24)], fill=rgb("#5fa043"), width=2)
    for (x, h, w) in ((8, 14, 5), (17, 21, 6), (25, 12, 4)):
        poly(d, [(x - w, 25), (x, 25 - h), (x + w, 25)], "#9a8b78")
        poly(d, [(x, 25), (x, 25 - h), (x + w, 25)], "#7a6b58")
    return outline(im)


def arbre_sacre():
    im, d = canvas()
    d.rectangle((14, 18, 18, 29), fill=rgb("#7a5230"))
    poly(d, [(14, 29), (10, 30), (22, 30), (18, 29)], "#7a5230")
    for (x, y, r, c) in ((16, 10, 9, "#3f8f3a"), (9, 14, 6, "#4caf50"), (23, 14, 6, "#4caf50"), (16, 6, 6, "#66c25a")):
        ell(d, (x - r, y - r, x + r, y + r), c)
    for (x, y) in ((11, 9), (20, 7), (24, 16)):
        d.point((x, y), fill=rgb("#ffe36b"))
    return outline(im)


def nymphose():
    im, d = canvas()
    ell(d, (8, 2, 24, 30), "#a8b39a")
    for y in range(6, 28, 4):
        line(d, [(9, y), (23, y + 2)], "#7c8670")
    line(d, [(16, 0), (16, 3)], "#e0e0e0")
    return outline(im)


def forme_geante():
    im, d = canvas()
    poly(d, [(7, 12), (3, 2), (11, 8)], "#e8d9c0")
    poly(d, [(25, 12), (29, 2), (21, 8)], "#e8d9c0")
    ell(d, (6, 6, 26, 26), "#6d3b8f")
    d.rectangle((10, 22, 22, 28), fill=rgb("#6d3b8f"))
    ell(d, (10, 13, 15, 18), "#ffde3b")
    ell(d, (17, 13, 22, 18), "#ffde3b")
    for x in (11, 14, 17, 20):
        d.rectangle((x, 24, x + 1, 26), fill=rgb("#f2f2f2"))
    return outline(im)


def poison_mortel():
    im, d = canvas()
    poly(d, [(16, 2), (7, 17), (25, 17)], "#3fbf3f")
    ell(d, (6, 11, 26, 29), "#3fbf3f")
    ell(d, (10, 15, 15, 20), "#a8f0a8")
    for (x, y) in ((24, 5), (27, 10)):
        ell(d, (x - 1, y - 1, x + 2, y + 2), "#7de07d")
    return outline(im, "#0f3a10")


def thunderbolt():
    im, d = canvas()
    poly(d, [(19, 1), (6, 18), (14, 18), (10, 31), (26, 12), (17, 12), (23, 1)], "#ffe23b")
    poly(d, [(19, 3), (10, 16), (15, 16)], "#fff7b0")
    return outline(im, "#5a4300")


def tempete():
    im, d = canvas()
    for i, (y, w) in enumerate(((5, 12), (10, 10), (15, 8), (20, 6), (25, 3))):
        x = 16 + (i % 2) * 2 - 1
        d.rounded_rectangle((x - w, y, x + w, y + 3), 2, fill=rgb("#cfe8f5" if i % 2 else "#9fd0ea"))
    line(d, [(15, 28), (17, 31)], "#9fd0ea", 2)
    return outline(im, "#1d3f55")


def mur():
    im, d = canvas()
    poly(d, [(4, 4), (28, 4), (28, 15), (16, 30), (4, 15)], "#d4a640")
    poly(d, [(7, 7), (25, 7), (25, 15), (16, 26), (7, 15)], "#2f5fbf")
    line(d, [(16, 8), (16, 24)], "#d4a640", 2)
    line(d, [(9, 13), (23, 13)], "#d4a640", 2)
    return outline(im)


def explosion():
    im, d = canvas()
    star(d, 21, 11, 10, 5, 9, "#ff6a00")
    star(d, 21, 11, 6, 3, 9, "#ffd23b")
    d.line([(3, 29), (17, 15)], fill=rgb("#8b6a3e"), width=2)
    poly(d, [(2, 26), (6, 30), (3, 31), (0, 28)], "#e8e8e8")
    return outline(im)


def ruee():
    im, d = canvas()
    for x, c in ((3, "#7fc8ff"), (12, "#3a9bff"), (21, "#1f6fe0")):
        poly(d, [(x, 6), (x + 5, 6), (x + 11, 16), (x + 5, 26), (x, 26), (x + 6, 16)], c)
    return outline(im)


def break_():
    im, d = canvas()
    poly(d, [(4, 4), (15, 4), (12, 12), (15, 18), (10, 30), (4, 15)], "#9aa3b0")
    poly(d, [(18, 4), (28, 4), (28, 15), (20, 27), (21, 18), (17, 12)], "#b8c0cc")
    for (x, y) in ((16, 9), (17, 15), (15, 22)):
        d.point((x, y), fill=rgb("#ffe36b"))
    return outline(im)


def dimension_sombre():
    im, d = canvas()
    ell(d, (2, 2, 29, 29), "#3a1f5c")
    ell(d, (6, 6, 25, 25), "#120a1e")
    d.arc((4, 4, 27, 27), 30, 150, fill=rgb("#a66bff"), width=2)
    d.arc((4, 4, 27, 27), 210, 330, fill=rgb("#a66bff"), width=2)
    for (x, y) in ((12, 13), (19, 17), (15, 20)):
        d.point((x, y), fill=rgb("#d9c2ff"))
    return outline(im)


def chaos():
    im, d = canvas()
    cols = ["#ff4d4d", "#ffb31a", "#ffe23b", "#4cd964", "#3a9bff", "#a64dff", "#ff5ac8", "#ffffff"]
    for i, c in enumerate(cols):
        a = math.radians(i * 45 - 90)
        poly(d, [(16, 16), (16 + 15 * math.cos(a - 0.25), 16 + 15 * math.sin(a - 0.25)),
                 (16 + 15 * math.cos(a + 0.25), 16 + 15 * math.sin(a + 0.25))], c)
    ell(d, (11, 11, 21, 21), "#1a1a2a")
    spiral(d, 16, 16, 1.5, 4, "#ffffff", 1)
    return outline(im)


def acide():
    im, d = canvas()
    d.rectangle((13, 3, 19, 11), fill=rgb("#d9eef2"))
    d.rectangle((12, 2, 20, 4), fill=rgb("#8b6a3e"))
    poly(d, [(13, 11), (19, 11), (28, 27), (4, 27)], "#d9eef2")
    poly(d, [(9, 18), (23, 18), (28, 27), (4, 27)], "#7cff3a")
    for (x, y) in ((12, 22), (18, 24), (21, 20)):
        ell(d, (x - 1, y - 1, x + 1, y + 1), "#d4ffb0")
    return outline(im, "#173300")


def feu_noir():
    im, d = canvas()
    poly(d, [(16, 1), (25, 13), (26, 22), (21, 29), (11, 29), (6, 22), (7, 14), (11, 18), (12, 8)], "#5a2a8a")
    poly(d, [(16, 9), (21, 17), (21, 24), (16, 28), (11, 24), (12, 18), (14, 20)], "#1e0f2e")
    poly(d, [(16, 16), (19, 22), (16, 26), (13, 22)], "#9b5de5")
    return outline(im, "#0b0612")


def berceuse():
    im, d = canvas()
    ell(d, (2, 2, 14, 14), "#f2e6a8")
    d.ellipse((6, 0, 17, 11), fill=(0, 0, 0, 0))
    ell(d, (8, 21, 15, 27), "#c38bff")
    ell(d, (20, 18, 27, 24), "#c38bff")
    line(d, [(14, 24), (14, 9)], "#c38bff", 2)
    line(d, [(26, 21), (26, 6)], "#c38bff", 2)
    poly(d, [(14, 9), (26, 6), (26, 10), (14, 13)], "#c38bff")
    return outline(im)


def chatiment():
    im, d = canvas()
    poly(d, [(4, 26), (4, 10), (10, 17), (16, 5), (22, 17), (28, 10), (28, 26)], "#3a0d12")
    d.rectangle((4, 22, 28, 27), fill=rgb("#8a1420"))
    for x in (9, 16, 23):
        ell(d, (x - 2, 23, x + 2, 26), "#ff3030")
    poly(d, [(2, 10), (0, 2), (6, 8)], "#d9cfc0")
    poly(d, [(30, 10), (31, 2), (26, 8)], "#d9cfc0")
    return outline(im)


def jugement_divin():
    im, d = canvas()
    d.ellipse((8, 2, 24, 9), outline=rgb("#ffd84a"), width=2)
    poly(d, [(15, 14), (2, 8), (4, 14), (1, 17), (6, 20), (4, 24), (15, 20)], "#fffbea")
    poly(d, [(17, 14), (30, 8), (28, 14), (31, 17), (26, 20), (28, 24), (17, 20)], "#fffbea")
    poly(d, [(17, 12), (13, 20), (16, 20), (14, 30), (20, 18), (17, 18), (19, 12)], "#ffe23b")
    return outline(im, "#6b5310")


def demon_ecarlate():
    im, d = canvas()
    poly(d, [(6, 12), (2, 1), (12, 8)], "#f2e2c8")
    poly(d, [(26, 12), (30, 1), (20, 8)], "#f2e2c8")
    ell(d, (5, 6, 27, 28), "#c8102e")
    ell(d, (9, 10, 23, 26), "#e0303a")
    poly(d, [(9, 15), (15, 17), (9, 18)], "#ffd23b")
    poly(d, [(23, 15), (17, 17), (23, 18)], "#ffd23b")
    d.rectangle((11, 22, 21, 24), fill=rgb("#5a0610"))
    for x in (12, 15, 18):
        poly(d, [(x, 22), (x + 1, 25), (x + 2, 22)], "#f2f2f2")
    for (x, h) in ((9, 4), (16, 6), (23, 4)):
        poly(d, [(x - 3, 6), (x, 6 - h), (x + 3, 6)], "#ff8a1f")
    return outline(im)


def demon_gris():
    im, d = canvas()
    poly(d, [(7, 11), (4, 1), (13, 8)], "#cfcfd6")
    poly(d, [(25, 11), (28, 1), (19, 8)], "#cfcfd6")
    ell(d, (5, 6, 27, 29), "#6e6f78")
    ell(d, (9, 10, 23, 27), "#8c8d96")
    ell(d, (10, 14, 15, 19), "#1b1420")
    ell(d, (17, 14, 22, 19), "#1b1420")
    d.point((12, 16), fill=rgb("#b48cff"))
    d.point((19, 16), fill=rgb("#b48cff"))
    line(d, [(12, 23), (20, 23)], "#3c3d44", 2)
    spiral(d, 26, 26, 1.2, 4, "#b48cff", 1)
    return outline(im)


def pack_icon():
    im = Image.new("RGBA", (64, 64), rgb("#1b1420"))
    d = ImageDraw.Draw(im)
    star(d, 32, 32, 30, 14, 7, "#c92a2a")
    star(d, 32, 32, 20, 9, 7, "#ffb31a")
    ell(d, (24, 24, 40, 40), "#fff3a8")
    return im


ICONS = {
    "sds_full_counter": full_counter, "sds_mere_gaia": mere_gaia, "sds_snatch": snatch,
    "sds_chastiefol": chastiefol, "sds_invasion": invasion, "sds_perfect_cube": perfect_cube,
    "sds_the_one": the_one, "sds_lumiere_deesse": lumiere_deesse, "sds_charge_porc": charge_porc,
    "sds_lecture_coeur": lecture_coeur, "sds_ominous_nebula": ominous_nebula, "sds_tenebres": tenebres,
    "sds_critical_over": critical_over, "sds_silence": silence, "sds_elan": elan,
    "sds_ground_gladius": ground_gladius, "sds_arbre_sacre": arbre_sacre, "sds_nymphose": nymphose,
    "sds_forme_geante": forme_geante, "sds_poison_mortel": poison_mortel, "sds_thunderbolt": thunderbolt,
    "sds_tempete": tempete, "sds_mur": mur, "sds_explosion": explosion, "sds_ruee": ruee,
    "sds_break": break_, "sds_dimension_sombre": dimension_sombre, "sds_chaos": chaos,
    "sds_acide": acide, "sds_feu_noir": feu_noir, "sds_berceuse": berceuse,
    "sds_chatiment": chatiment, "sds_jugement_divin": jugement_divin,
    "sds_demon_ecarlate": demon_ecarlate, "sds_demon_gris": demon_gris,
}

if __name__ == "__main__":
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    for name, fn in ICONS.items():
        fn().save(os.path.join(out, name + ".png"))
    pack_icon().save(os.path.join(out, "pack.png"))
    # planche d'aperçu
    cols = 7
    rows = math.ceil(len(ICONS) / cols)
    sheet = Image.new("RGBA", (cols * 140, rows * 140), (60, 60, 70, 255))
    sd = ImageDraw.Draw(sheet)
    for i, (name, fn) in enumerate(ICONS.items()):
        x, y = (i % cols) * 140, (i // cols) * 140
        sheet.paste(fn().resize((128, 128), Image.NEAREST), (x + 6, y + 2), fn().resize((128, 128), Image.NEAREST))
        sd.text((x + 6, y + 128), name[4:], fill=(255, 255, 255, 255))
    sheet.save(os.path.join(out, "_apercu.png"))
    print(len(ICONS), "icônes")


# ================================================================ Trésors Sacrés (armes en main)

def w_lostvayne():
    im, d = canvas()
    poly(d, [(29, 1), (31, 3), (14, 20), (10, 18), (12, 16)], "#e6e9ef")
    poly(d, [(29, 1), (30, 2), (13, 19), (12, 18)], "#b5bcc8")
    line(d, [(26, 5), (16, 15)], "#c92a2a", 1)
    poly(d, [(7, 15), (10, 14), (17, 21), (16, 24)], "#c9962a")
    line(d, [(12, 20), (5, 27)], "#5a2a1a", 3)
    ell(d, (2, 26, 6, 30), "#c9962a")
    return outline(im)


def w_gideon():
    im, d = canvas()
    line(d, [(4, 28), (20, 12)], "#6b4a2b", 3)
    poly(d, [(14, 6), (22, 0), (31, 9), (25, 15), (20, 13), (17, 10)], "#8a8f99")
    poly(d, [(16, 7), (22, 2), (29, 9), (25, 13)], "#b8bec8")
    poly(d, [(20, 13), (25, 15), (22, 18), (17, 16)], "#5d626b")
    ell(d, (2, 26, 6, 30), "#c9962a")
    return outline(im)


def w_courechouse():
    im, d = canvas()
    for (x0, y0, x1, y1, c) in ((3, 28, 11, 20, "#7a4a2a"), (13, 18, 21, 10, "#8a5a32"), (23, 8, 30, 1, "#7a4a2a")):
        line(d, [(x0, y0), (x1, y1)], c, 3)
    for (x, y) in ((12, 19), (22, 9)):
        ell(d, (x - 2, y - 2, x + 2, y + 2), "#c9c9d1")
    for (x, y) in ((4, 27), (29, 2)):
        ell(d, (x - 2, y - 2, x + 2, y + 2), "#c92a2a")
    return outline(im)


def w_chastiefol():
    im, d = canvas()
    line(d, [(3, 29), (22, 10)], "#e8e0c8", 2)
    poly(d, [(20, 12), (31, 0), (25, 15)], "#3f9a3a")
    poly(d, [(20, 12), (31, 0), (17, 7)], "#7ed957")
    line(d, [(21, 11), (30, 1)], "#2e6b2a")
    poly(d, [(18, 16), (14, 12), (20, 13)], "#7ed957")
    ell(d, (1, 27, 5, 31), "#7ed957")
    return outline(im)


def w_herritt():
    im, d = canvas()
    d.arc((2, 2, 30, 30), 230, 400, fill=rgb("#d9b3ff"), width=2)
    d.arc((6, 6, 26, 26), 230, 400, fill=rgb("#ff8ad8"), width=2)
    line(d, [(6, 26), (26, 6)], "#fff3fb", 1)
    ell(d, (14, 14, 18, 18), "#ffd84a")
    return outline(im)


def w_aldan():
    im, d = canvas()
    line(d, [(3, 29), (15, 17)], "#6a4c93", 2)
    ell(d, (13, 3, 29, 19), "#ff8a1f")
    ell(d, (16, 6, 26, 16), "#ffd84a")
    ell(d, (18, 7, 21, 10), "#fff7d0")
    d.arc((11, 1, 31, 21), 120, 240, fill=rgb("#c9962a"), width=2)
    return outline(im)


def w_rhitta():
    im, d = canvas()
    line(d, [(3, 29), (21, 11)], "#4a3020", 3)
    poly(d, [(15, 9), (19, 1), (31, 6), (30, 18), (23, 17), (19, 13)], "#d4a640")
    poly(d, [(18, 9), (20, 4), (28, 7), (27, 15), (22, 14)], "#ffe07a")
    star(d, 24, 10, 4, 2, 6, "#ff8a1f")
    ell(d, (1, 27, 5, 31), "#d4a640")
    return outline(im)


def w_excalibur():
    im, d = canvas()
    poly(d, [(29, 1), (31, 3), (14, 20), (10, 18), (12, 16)], "#f4f8ff")
    poly(d, [(29, 1), (30, 2), (13, 19), (12, 18)], "#a9c6ff")
    poly(d, [(6, 14), (9, 12), (19, 22), (17, 25)], "#3a6bd1")
    line(d, [(12, 20), (5, 27)], "#e8e0c8", 3)
    ell(d, (2, 26, 6, 30), "#3a6bd1")
    star(d, 25, 5, 3, 1, 4, "#ffffff")
    return outline(im)


WEAPONS = {
    "sds_lostvayne": w_lostvayne, "sds_gideon": w_gideon, "sds_courechouse": w_courechouse,
    "sds_chastiefol_lance": w_chastiefol, "sds_herritt": w_herritt, "sds_aldan": w_aldan,
    "sds_rhitta": w_rhitta, "sds_excalibur": w_excalibur,
}


def save_weapons(out):
    for name, fn in WEAPONS.items():
        fn().save(os.path.join(out, name + ".png"))
    sheet = Image.new("RGBA", (4 * 140, 2 * 140), (60, 60, 70, 255))
    sd = ImageDraw.Draw(sheet)
    for i, (name, fn) in enumerate(WEAPONS.items()):
        x, y = (i % 4) * 140, (i // 4) * 140
        big = fn().resize((128, 128), Image.NEAREST)
        sheet.paste(big, (x + 6, y + 2), big)
        sd.text((x + 6, y + 128), name[4:], fill=(255, 255, 255, 255))
    sheet.save(os.path.join(out, "_apercu_armes.png"))


if __name__ == "__main__":
    save_weapons(sys.argv[1])
    print(len(WEAPONS), "armes")
