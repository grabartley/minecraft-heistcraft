#!/usr/bin/env python3
import random, sys
from PIL import Image
RAMPS = {
 "iron":     ("#E4E7EA", "#B4B9BE", "#8C9196", "#5D6166"),
 "darkiron": ("#6E7377", "#4A4E52", "#36393D", "#222427"),
 "gold":     ("#FFF0A0", "#F2C53D", "#C98F1E", "#8C5A11"),
 "copper":   ("#F2B28C", "#D67E52", "#A85A36", "#6E3820"),
 "brass":    ("#F5E08A", "#CFA840", "#9E7A28", "#655018"),
 "bronze":   ("#C9A06A", "#96703F", "#6E4F2B", "#46311A"),
 "netherite":("#6B6468", "#4A4346", "#352F31", "#1F1B1C"),
 "wood_dark":("#6A4A2C", "#4E3420", "#3A2616", "#28190E"),
}
sheet = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
px = sheet.load()
rng = random.Random(7)
def rgb(h): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5)) + (255,)
for row, (name, (light, base, mid, dark)) in enumerate(RAMPS.items()):
    for col, kind in enumerate(("bevel", "flat", "stud", "rough")):
        ox, oy = col * 8, row * 8
        for y in range(8):
            for x in range(8):
                c = base
                if kind in ("bevel", "stud"):
                    if x == 0 or y == 0: c = light
                    elif x == 7 or y == 7: c = dark
                    elif x == 6 or y == 6: c = mid
                if kind == "stud":
                    c = dark
                    if 2 <= x <= 5 and 2 <= y <= 5: c = base
                    if x in (2, 3) and y in (2, 3): c = light
                    if x == 5 or y == 5:
                        if 2 <= x <= 5 and 2 <= y <= 5: c = mid
                if kind == "rough":
                    c = rng.choice((base, base, mid, mid, light if rng.random() < .3 else dark))
                px[ox + x, oy + y] = rgb(c)
sheet.save(sys.argv[1])
print(list(RAMPS))
