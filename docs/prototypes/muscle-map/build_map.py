"""Compose the zoomable muscle-map demo from the Ryan Graves body-atlas SVGs (CC BY 4.0)."""
import re
import sys
from pathlib import Path

src_dir, out_file = Path(sys.argv[1]), Path(sys.argv[2])


def load(name, prefix):
    s = (src_dir / f"muscle_layer_{name}.svg").read_text()
    s = re.sub(r'<svg[^>]*viewBox="([^"]+)"[^>]*>', lambda m: '<svg viewBox="%s" width="%s" height="%s" class="fig" data-view="%s">' % (m.group(1), *m.group(1).split()[2:], name), s, count=1)
    s = re.sub(r'\bid="([^"]+)"', lambda m: f'id="{prefix}-{m.group(1)}" data-k="{m.group(1)}"', s)
    return s


page = (Path(__file__).parent / "map_template.html").read_text()
page = page.replace("<!--FRONT-->", load("front", "f")).replace("<!--BACK-->", load("back", "b"))
out_file.write_text(page)
print(f"wrote {out_file} ({len(page)//1024} KB)")
