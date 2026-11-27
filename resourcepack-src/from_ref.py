"""Découpe les 8 armes de l'image de référence et en fait des textures 64x64."""
import sys, os
from collections import deque
import numpy as np
from PIL import Image

src, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
im = np.array(Image.open(src).convert("RGB")).astype(np.int32)
BG = np.array([15, 15, 17])
SIZE = 64
# (nom, x0, y0, x1, y1, rotation 180°)
CELLS = [
    ("sds_lostvayne", 40, 25, 384, 380, False), ("sds_gideon", 424, 25, 768, 380, False),
    ("sds_courechouse", 790, 25, 1170, 380, False), ("sds_chastiefol_lance", 1160, 15, 1530, 380, False),
    ("sds_herritt", 40, 515, 384, 875, False), ("sds_aldan", 424, 545, 768, 830, False),
    ("sds_rhitta", 780, 505, 1152, 880, False), ("sds_excalibur", 1160, 505, 1530, 880, True),
]

def mask_of(crop):
    h, w, _ = crop.shape
    dist = np.abs(crop - BG).sum(axis=2)
    bgish = dist < 40
    fg = np.ones((h, w), bool)
    seen = np.zeros((h, w), bool)
    q = deque()
    for x in range(w):
        for y in (0, h - 1):
            q.append((y, x))
    for y in range(h):
        for x in (0, w - 1):
            q.append((y, x))
    while q:
        y, x = q.popleft()
        if y < 0 or x < 0 or y >= h or x >= w or seen[y, x] or not bgish[y, x]:
            continue
        seen[y, x] = True
        fg[y, x] = False
        q.extend(((y + 1, x), (y - 1, x), (y, x + 1), (y, x - 1)))
    return fg

for name, x0, y0, x1, y1, rot in CELLS:
    crop = im[y0:y1, x0:x1]
    fg = mask_of(crop)
    if name == "sds_herritt":  # fond enfermé entre l'arc et la corde
        fg &= np.abs(crop - BG).sum(axis=2) >= 40
    ys, xs = np.where(fg)
    crop, fg = crop[ys.min():ys.max() + 1, xs.min():xs.max() + 1], fg[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
    h, w = fg.shape
    side = max(h, w) + 8
    rgba = np.zeros((side, side, 4), np.float64)
    oy, ox = (side - h) // 2, (side - w) // 2
    a = fg.astype(np.float64)
    rgba[oy:oy + h, ox:ox + w, :3] = crop * a[..., None]   # prémultiplié
    rgba[oy:oy + h, ox:ox + w, 3] = a * 255
    big = Image.fromarray(rgba.astype(np.uint8), "RGBA")
    small = np.array(big.resize((SIZE, SIZE), Image.BOX)).astype(np.float64)
    alpha = small[..., 3]
    rgb = np.where(alpha[..., None] > 0, small[..., :3] * 255 / np.maximum(alpha[..., None], 1), 0)
    keep = alpha > 90
    res = np.zeros((SIZE, SIZE, 4), np.uint8)
    res[..., :3] = np.clip(rgb, 0, 255).astype(np.uint8)
    res[..., 3] = np.where(keep, 255, 0)
    img = Image.fromarray(res, "RGBA")
    if rot:
        img = img.rotate(180)
    img.save(os.path.join(out, name + ".png"))

names = [c[0] for c in CELLS]
sheet = Image.new("RGBA", (4 * 270, 2 * 270), (60, 60, 70, 255))
for i, n in enumerate(names):
    t = Image.open(os.path.join(out, n + ".png")).resize((256, 256), Image.NEAREST)
    sheet.paste(t, ((i % 4) * 270 + 7, (i // 4) * 270 + 7), t)
sheet.save(os.path.join(out, "_apercu_armes.png"))
print("ok")
