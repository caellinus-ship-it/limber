"""Turn the body-atlas muscle SVGs into Limber's muscle map resource.

Reads art/body-atlas/muscle_layer_{front,back}.svg (Ryan Graves, CC BY 4.0) and writes
composeApp/src/commonMain/composeResources/files/muscle_map.json: every path with its kind
(how it is drawn, whether a tap can hit it) and, for muscles, the art key the BodyAreas catalog
maps to an area. Also places the four areas the art has no shape for as ellipses anchored on
nearby muscles. Stdlib only. Run from the repo root: python3 -I scripts/muscle-art/build_muscle_map.py
"""
import json
import re
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ART = ROOT / "art" / "body-atlas"
OUT = ROOT / "composeApp" / "src" / "commonMain" / "composeResources" / "files" / "muscle_map.json"
# The catalog (core BodyAreas) was generated from this table; MuscleArtResourceTest proves they agree.
NAMES_SOURCE = ROOT / "docs" / "prototypes" / "muscle-map" / "map_template.html"

SKIN_GROUPS = {"face", "head", "hand", "hands", "palm", "wrist", "foot", "ankle"}
SVG_NS = "{http://www.w3.org/2000/svg}"


def muscle_bases():
    text = NAMES_SOURCE.read_text()
    bases = set(re.findall(r"(\w+):\['[^']+','[^']+'\]", text))
    bases |= {f"external_oblique_{i}" for i in range(1, 9)}
    return bases


def base_of(key):
    return re.sub(r"_[lr]$", "", key)


def points(d):
    """Every on-curve and control point of an absolute-command path (enough for bounding boxes)."""
    pts, x, y = [], 0.0, 0.0
    for cmd, args in re.findall(r"([MLHVCZ])([^MLHVCZ]*)", d):
        nums = [float(n) for n in re.findall(r"-?\d*\.?\d+(?:[eE][-+]?\d+)?", args)]
        if cmd in "MLC":
            for i in range(0, len(nums) - 1, 2):
                x, y = nums[i], nums[i + 1]
                pts.append((x, y))
        elif cmd == "H":
            for n in nums:
                x = n
                pts.append((x, y))
        elif cmd == "V":
            for n in nums:
                y = n
                pts.append((x, y))
    if re.search(r"[a-z]", re.sub(r"[eE]", "", d)):
        raise ValueError(f"relative path command in art: {d[:60]}")
    return pts


def bbox(ds):
    pts = [p for d in ds for p in points(d)]
    xs, ys = [p[0] for p in pts], [p[1] for p in pts]
    return min(xs), min(ys), max(xs), max(ys)


def shapes_of(svg_path, bases):
    tree = ET.parse(svg_path)
    root = tree.getroot()
    out = []

    def walk(el, ancestors):
        tag = el.tag.replace(SVG_NS, "")
        chain = ancestors + [el]
        if tag == "path":
            ids = [a.get("id") for a in reversed(chain) if a.get("id")]
            art_key = next((i for i in ids if base_of(i) in bases), None)
            fill = (el.get("fill") or "none").strip()
            if art_key:
                kind = "MUSCLE"
            elif fill == "none":
                kind = "LINE"
            elif any(base_of(i) in SKIN_GROUPS for i in ids):
                # Before non_muscle: the back view nests hands and head inside it.
                kind = "SKIN"
            elif "non_muscle" in ids:
                kind = "TENDON"
            else:
                kind = "DEEP"
            shape = {"kind": kind, "d": " ".join(el.get("d").split())}
            if art_key:
                shape["artKey"] = art_key
            out.append(shape)
        for child in el:
            walk(child, chain)

    walk(root, [])
    width, height = float(root.get("width")), float(root.get("height"))
    return width, height, out


def ds_for(shapes, key):
    found = [s["d"] for s in shapes if s.get("artKey") == key]
    if not found:
        raise KeyError(f"anchor shape {key} not found")
    return found


def ellipse(cx, cy, rx, ry):
    return {"cx": round(cx, 1), "cy": round(cy, 1), "rx": round(rx, 1), "ry": round(ry, 1)}


def front_overlays(svg_path, shapes):
    tree = ET.parse(svg_path)
    feet = {}
    for el in tree.iter(f"{SVG_NS}path"):
        if el.get("id") in ("foot_l", "foot_r"):
            feet[el.get("id")] = [el.get("d")]
    out = []
    for side in ("l", "r"):
        l, t, r, b = bbox(ds_for(shapes, f"rectus_femoris_{side}"))
        out.append({"areaId": f"hip_flexor_{side}", "ellipse": ellipse((l + r) / 2, t - 14, 0.45 * (r - l), 16)})
        fl, ft, fr, fb = bbox(feet[f"foot_{side}"])
        out.append({"areaId": f"foot_sole_{side}", "ellipse": ellipse((fl + fr) / 2, (ft + fb) / 2, 0.4 * (fr - fl), 0.25 * (fb - ft))})
    return out


def back_overlays(width, shapes):
    out = []
    for side in ("l", "r"):
        l, t, r, b = bbox(ds_for(shapes, f"gluteus_maximus_{side}"))
        out.append({"areaId": f"lower_back_{side}", "ellipse": ellipse((width / 2 + (l + r) / 2) / 2, t - 28, 22, 26)})
        l, t, r, b = bbox(ds_for(shapes, f"gastrocnemius_{side}"))
        out.append({"areaId": f"lower_calf_{side}", "ellipse": ellipse((l + r) / 2, b + 18, 0.35 * (r - l), 22)})
    return out


def main():
    bases = muscle_bases()
    views = []
    for view_id, name in (("FRONT", "front"), ("BACK", "back")):
        svg = ART / f"muscle_layer_{name}.svg"
        width, height, shapes = shapes_of(svg, bases)
        overlays = front_overlays(svg, shapes) if view_id == "FRONT" else back_overlays(width, shapes)
        views.append({"id": view_id, "width": width, "height": height, "shapes": shapes, "overlays": overlays})
    OUT.write_text(json.dumps({"views": views}, separators=(",", ":")) + "\n")
    counts = {v["id"]: len(v["shapes"]) for v in views}
    print(f"wrote {OUT.relative_to(ROOT)}: {counts}")


if __name__ == "__main__":
    main()
