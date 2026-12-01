"""Textures 32x32 des 7 restes de Hawk (pack CIT). Même style que icons.py."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from icons import canvas, rgb, outline, poly, ell, line, star, heart
from PIL import Image, ImageDraw


def roti():
    """Rôti : gigot doré avec son os, traits de vitesse (Charge du Porc)."""
    im, d = canvas()
    ell(d, (9, 5, 29, 25), "#8a3f1c")
    ell(d, (11, 7, 27, 23), "#b8622a")
    ell(d, (13, 8, 22, 15), "#de8a45")
    d.point((15, 10), fill=rgb("#ffd09a")); d.point((16, 10), fill=rgb("#ffd09a"))
    line(d, [(12, 22), (5, 29)], "#efe6d2", 3)
    ell(d, (1, 26, 6, 31), "#efe6d2")
    ell(d, (3, 28, 7, 31), "#efe6d2")
    for y, x0 in ((9, 1), (14, 0), (19, 2)):
        line(d, [(x0, y), (x0 + 5, y)], "#ffffff")
    return outline(im)


def patate():
    """Patate au four : pomme de terre dorée ouverte, beurre, petit bouclier (Résistance)."""
    im, d = canvas()
    ell(d, (3, 9, 29, 27), "#7a4a20")
    ell(d, (5, 10, 27, 25), "#c7893d")
    ell(d, (9, 12, 23, 21), "#f3d98a")
    d.rectangle((13, 13, 19, 17), fill=rgb("#fff4b0"))
    d.rectangle((14, 14, 18, 16), fill=rgb("#ffe866"))
    for (x, y) in ((7, 20), (24, 13), (21, 23)):
        d.point((x, y), fill=rgb("#5a3412"))
    poly(d, [(23, 1), (30, 1), (30, 6), (26.5, 9), (23, 6)], "#5f87c9")
    poly(d, [(25, 3), (28, 3), (28, 5), (26.5, 7), (25, 5)], "#a9c6ff")
    return outline(im)


def biscuit():
    """Biscuit : gros cookie aux pépites en forme de cœur (Régénération)."""
    im, d = canvas()
    ell(d, (3, 3, 29, 29), "#9a5a22")
    ell(d, (5, 5, 27, 27), "#d39248")
    ell(d, (7, 6, 20, 15), "#e2a85e")
    heart(d, 16, 16, 5, "#e0305a")
    heart(d, 16, 16, 3, "#ff6a8a")
    for (x, y) in ((9, 9), (22, 10), (10, 21), (21, 22), (24, 16)):
        d.rectangle((x, y, x + 1, y + 1), fill=rgb("#4a2410"))
    d.ellipse((25, 2, 32, 9), fill=(0, 0, 0, 0))
    return outline(im)


def poisson():
    """Poisson grillé : marques du gril, nez qui renifle (Flair du Porc)."""
    im, d = canvas()
    ell(d, (4, 9, 24, 23), "#9c5a2a")
    ell(d, (5, 10, 23, 21), "#d68a45")
    poly(d, [(22, 16), (31, 8), (29, 16), (31, 24)], "#9c5a2a")
    poly(d, [(23, 16), (29, 11), (28, 16), (29, 21)], "#c87538")
    for x in (10, 14, 18):
        line(d, [(x + 2, 11), (x - 1, 20)], "#5a2c10")
    ell(d, (6, 13, 9, 16), "#ffffff")
    d.point((7, 14), fill=rgb("#1b1420"))
    for (x, y) in ((3, 4), (7, 2), (11, 5)):
        line(d, [(x, y), (x + 2, y - 2)], "#c9c9d6")
    return outline(im)


def melon():
    """Tranche de melon : écorce verte, chair rouge, pépins, petite flèche de saut."""
    im, d = canvas()
    poly(d, [(2, 12), (30, 12), (16, 30)], "#2f7a2a")
    poly(d, [(4, 12), (28, 12), (16, 27)], "#9bd36a")
    poly(d, [(6, 12), (26, 12), (16, 25)], "#e83a3a")
    poly(d, [(8, 12), (24, 12), (16, 22)], "#ff5a52")
    for (x, y) in ((11, 15), (16, 14), (21, 15), (14, 19), (18, 19)):
        d.rectangle((x, y, x, y + 1), fill=rgb("#2a1a1a"))
    poly(d, [(16, 1), (21, 6), (18, 6), (18, 10), (14, 10), (14, 6), (11, 6)], "#ffffff")
    return outline(im)


def pain():
    """Pain : miche dorée avec sa grigne (Estomac sans fond)."""
    im, d = canvas()
    ell(d, (2, 8, 30, 26), "#8a4f1a")
    ell(d, (3, 8, 29, 24), "#d79b4a")
    ell(d, (6, 9, 22, 17), "#efc27a")
    for x in (8, 14, 20):
        line(d, [(x, 18), (x + 4, 11)], "#a86224", 2)
    for (x, y) in ((10, 21), (18, 22), (25, 18)):
        d.point((x, y), fill=rgb("#b87a34"))
    return outline(im)


def aile_demon():
    """Aile de démon : aile de chauve-souris sombre, os clairs, flammes (Fire Aspect)."""
    im, d = canvas()
    poly(d, [(4, 25), (16, 6), (29, 3), (30, 10), (26, 13), (27, 19), (21, 19), (20, 25), (14, 22), (9, 28)], "#4a0f18")
    poly(d, [(8, 23), (16, 9), (26, 7), (26, 11), (23, 14), (23, 17), (19, 17), (18, 21), (14, 19), (11, 23)], "#8a1a26")
    for tip in ((30, 10), (27, 19), (20, 25)):
        line(d, [(16, 6), tip], "#d8c8b4")
    line(d, [(4, 25), (16, 6)], "#e8dccc", 2)
    line(d, [(16, 6), (29, 3)], "#e8dccc", 2)
    poly(d, [(28, 1), (31, 0), (30, 4)], "#ffffff")
    for (x, y, h) in ((5, 31, 6), (10, 31, 8), (15, 31, 4)):
        poly(d, [(x - 3, y), (x, y - h), (x + 3, y)], "#ff6a1f")
        poly(d, [(x - 1, y), (x, y - h + 3), (x + 1, y)], "#ffd23b")
    return outline(im)


RESTES = {
    "sds_reste_roti": roti, "sds_reste_patate": patate, "sds_reste_biscuit": biscuit,
    "sds_reste_poisson": poisson, "sds_reste_melon": melon, "sds_reste_pain": pain,
    "sds_reste_aile_demon": aile_demon,
}

if __name__ == "__main__":
    out = sys.argv[1]
    for name, fn in RESTES.items():
        fn().save(os.path.join(out, name + ".png"))
    sheet = Image.new("RGBA", (7 * 140, 150), (60, 60, 70, 255))
    sd = ImageDraw.Draw(sheet)
    for i, (name, fn) in enumerate(RESTES.items()):
        big = fn().resize((128, 128), Image.NEAREST)
        sheet.paste(big, (i * 140 + 6, 2), big)
        sd.text((i * 140 + 6, 134), name[10:], fill=(255, 255, 255, 255))
    sheet.save(os.path.join(out, "_apercu_restes.png"))
    print(len(RESTES), "restes")
