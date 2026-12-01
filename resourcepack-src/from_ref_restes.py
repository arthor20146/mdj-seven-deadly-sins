"""Découpe les 7 restes de Hawk de l'image de référence et en fait des textures 32x32."""
import sys, os
from collections import deque
import numpy as np
from PIL import Image

src, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
im = np.array(Image.open(src).convert("RGB")).astype(np.int32)
SIZE = 32
NAMES = ["sds_reste_roti", "sds_reste_patate", "sds_reste_biscuit", "sds_reste_poisson",
         "sds_reste_melon", "sds_reste_pain", "sds_reste_aile_demon"]

# colonnes occupées par chaque objet (fond noir)
fgcol = (im.sum(axis=2) > 60).any(axis=0)
segs, start = [], None
for x, c in enumerate(fgcol):
    if c and start is None:
        start = x
    elif not c and start is not None:
        if x - start > 5:
            segs.append((start, x))
        start = None
assert len(segs) == len(NAMES), segs


def mask_of(crop):
    """Tout sauf le fond noir relié au bord."""
    h, w, _ = crop.shape
    bgish = crop.sum(axis=2) < 45
    fg = np.ones((h, w), bool)
    seen = np.zeros((h, w), bool)
    q = deque([(y, x) for x in range(w) for y in (0, h - 1)] + [(y, x) for y in range(h) for x in (0, w - 1)])
    while q:
        y, x = q.popleft()
        if y < 0 or x < 0 or y >= h or x >= w or seen[y, x] or not bgish[y, x]:
            continue
        seen[y, x] = True
        fg[y, x] = False
        q.extend(((y + 1, x), (y - 1, x), (y, x + 1), (y, x - 1)))
    return fg


for name, (x0, x1) in zip(NAMES, segs):
    crop = im[:, max(0, x0 - 4):x1 + 4]
    fg = mask_of(crop)
    ys, xs = np.where(fg)
    crop = crop[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
    fg = fg[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
    h, w = fg.shape
    side = int(max(h, w) * 1.06)
    rgba = np.zeros((side, side, 4), np.float64)
    oy, ox = (side - h) // 2, (side - w) // 2
    a = fg.astype(np.float64)
    rgba[oy:oy + h, ox:ox + w, :3] = crop * a[..., None]
    rgba[oy:oy + h, ox:ox + w, 3] = a * 255
    small = np.array(Image.fromarray(rgba.astype(np.uint8), "RGBA").resize((SIZE, SIZE), Image.BOX)).astype(np.float64)
    alpha = small[..., 3]
    rgb = np.where(alpha[..., None] > 0, small[..., :3] * 255 / np.maximum(alpha[..., None], 1), 0)
    res = np.zeros((SIZE, SIZE, 4), np.uint8)
    res[..., :3] = np.clip(rgb, 0, 255).astype(np.uint8)
    res[..., 3] = np.where(alpha > 100, 255, 0)
    Image.fromarray(res, "RGBA").save(os.path.join(out, name + ".png"))

sheet = Image.new("RGBA", (7 * 140, 140), (60, 60, 70, 255))
for i, n in enumerate(NAMES):
    t = Image.open(os.path.join(out, n + ".png")).resize((128, 128), Image.NEAREST)
    sheet.paste(t, (i * 140 + 6, 6), t)
sheet.save(os.path.join(out, "_apercu_restes.png"))
print("ok", segs)
