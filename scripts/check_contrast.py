#!/usr/bin/env python3
"""WCAG contrast audit: reads Theme.kt and prints every pair below its threshold (4.5 text, 3 UI)."""
import re, sys, os
src = open(os.path.join(os.path.dirname(__file__), "..", "app/src/main/java/com/owlex/devmanager/ui/theme/Theme.kt"), encoding="utf-8").read()
def lum(h):
    c = [int(h[i:i+2], 16) / 255 for i in (0, 2, 4)]
    c = [x / 12.92 if x <= 0.03928 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]
def cr(a, b):
    la, lb = sorted((lum(a), lum(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)
pal = {}
for m in re.finditer(r'val (\w+) = Palette\(.*?(?=\n    val \w+ = Palette|\n\n    val all)', src, re.S):
    body = m.group(0)
    d = {k: v.upper() for k, v in re.findall(r'(\w+) = Color\(0xFF([0-9A-Fa-f]{6})\)', body)}
    if "pill" not in d and "Color.White" in body: d["pill"] = "FFFFFF"
    d.setdefault("pill", "FFFFFF"); d.setdefault("onInk", "FFFFFF")
    if "onInk" in body and "Color.White" in body.split("onInk =")[1][:20]: d["onInk"] = "FFFFFF"
    pal[m.group(1)] = d
bad = 0
for n, d in pal.items():
    checks = [("ink/bg", d["ink"], d["bg"], 4.5), ("ink/panel", d["ink"], d["panel"], 4.5),
              ("muted/bg", d["muted"], d["bg"], 4.5), ("muted/panel", d["muted"], d["panel"], 4.5),
              ("muted/pill", d["muted"], d["pill"], 4.5), ("onInk/ink", d["onInk"], d["ink"], 4.5),
              ("inactive/panel", d["inactive"], d["panel"], 3.0), ("stroke/bg", d["stroke"], d["bg"], 3.0),
              ("stroke/pill", d["stroke"], d["pill"], 3.0)]
    for name, a, b, lim in checks:
        r = cr(a, b)
        flag = "FAIL" if r < lim else "ok  "
        if r < lim: bad += 1
        print(f"{flag} {n:6} {name:15} {r:5.2f} (>= {lim})")
sp = open(os.path.join(os.path.dirname(__file__), "..", "app/src/main/java/com/owlex/devmanager/ui/theme/Spacing.kt"), encoding="utf-8").read()
ex = {}
for nm in ("LightExtraColors", "DarkExtraColors"):
    blk = re.search(nm + r" = ExtraColors\((.*?)\n\)", sp, re.S).group(1)
    ex[nm] = {k: v.upper() for k, v in re.findall(r"(\w+) = Color\(0xFF([0-9A-Fa-f]{6})\)", blk)}
for n, d in pal.items():
    e = ex["DarkExtraColors" if n.endswith("Dark") else "LightExtraColors"]
    for k in ("success", "warning", "info"):
        for name, a, b, lim in ((k + "/container", e[k], e[k + "Container"], 4.5), (k + "/panel", e[k], d["panel"], 4.5)):
            r = cr(a, b); flag = "FAIL" if r < lim else "ok  "; bad += r < lim
            print(f"{flag} {n:6} {name:15} {r:5.2f} (>= {lim})")
    r = cr(d["accent"], d["panel"]); flag = "FAIL" if r < 3 else "ok  "; bad += r < 3
    print(f"{flag} {n:6} accent/panel    {r:5.2f} (>= 3.0)")
print("failures:", bad); sys.exit(1 if bad else 0)
