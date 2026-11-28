#!/usr/bin/env python3
"""Convert Iconsax SVGs to Android VectorDrawables.

Usage:
  git clone --depth 1 https://github.com/rendinjast/iconsax-react /tmp/iconsax-react
  python3 scripts/iconsax_to_vd.py Linear home-2 search-normal-1
  python3 scripts/iconsax_to_vd.py Bold home-2

Output: app/src/main/res/drawable/ix_<style>_<name>.xml  (dashes become underscores)
Styles: Linear Bold Bulk Broken Outline TwoTone (supports <path> only;
every color is replaced with black so it can be tinted at runtime).
Set ICONSAX_DIR to override the checkout path (default /tmp/iconsax-react).
"""
import os, re, sys, glob
import xml.etree.ElementTree as ET

ROOT = os.path.join(os.environ.get("ICONSAX_DIR", "/tmp/iconsax-react"), "icons")
OUT = os.path.join(os.path.dirname(__file__), "..", "app/src/main/res/drawable")
NS = "{http://www.w3.org/2000/svg}"


def convert(svg_path):
    root = ET.parse(svg_path).getroot()
    paths = []

    def walk(el, op):
        tag = el.tag.replace(NS, "")
        op = op * float(el.get("opacity", 1))
        if tag == "path":
            paths.append((el, op))
        elif tag in ("svg", "g"):
            for c in el:
                walk(c, op)
        elif tag in ("defs", "title", "desc"):
            return
        else:
            raise ValueError(f"unsupported element <{tag}> in {svg_path}")

    walk(root, 1.0)
    lines = [
        '<?xml version="1.0" encoding="utf-8"?>',
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        '    android:width="24dp" android:height="24dp"',
        '    android:viewportWidth="24" android:viewportHeight="24">',
    ]
    for el, op in paths:
        a = ['        android:pathData="%s"' % el.get("d")]
        fill, stroke = el.get("fill"), el.get("stroke")
        if fill and fill != "none":
            a.append('        android:fillColor="#000000"')
            fo = op * float(el.get("fill-opacity", 1))
            if fo < 1: a.append(f'        android:fillAlpha="{fo:g}"')
            if el.get("fill-rule") == "evenodd": a.append('        android:fillType="evenOdd"')
        if stroke and stroke != "none":
            a.append('        android:strokeColor="#000000"')
            a.append('        android:strokeWidth="%s"' % el.get("stroke-width", "1"))
            if el.get("stroke-linecap"): a.append('        android:strokeLineCap="%s"' % el.get("stroke-linecap"))
            if el.get("stroke-linejoin"): a.append('        android:strokeLineJoin="%s"' % el.get("stroke-linejoin"))
            so = op * float(el.get("stroke-opacity", 1))
            if so < 1: a.append(f'        android:strokeAlpha="{so:g}"')
        lines.append("    <path\n" + "\n".join(a) + " />")
    lines.append("</vector>")
    return "\n".join(lines) + "\n"


def main(style, names):
    os.makedirs(OUT, exist_ok=True)
    for n in names:
        hits = glob.glob(os.path.join(ROOT, style, "*", n + ".svg"))
        if not hits:
            print("MISSING", style, n); continue
        out = os.path.join(OUT, f"ix_{style.lower()}_{re.sub('[^a-z0-9]', '_', n.lower())}.xml")
        open(out, "w").write(convert(hits[0]))
        print("ok", os.path.basename(out))


if __name__ == "__main__":
    if len(sys.argv) < 3: sys.exit(__doc__)
    main(sys.argv[1], sys.argv[2:])
