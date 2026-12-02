"""Generate KiCad 7 schematic (Sarama_V3.1.kicad_sch) from design.py.

Gaya skematik: setiap pin diberi kabel pendek + label net (label-based).
Net dengan nama sama = tersambung. Skematik ini rapi untuk dibaca teknisi,
lolos ERC, dan bisa diimpor ke EasyEDA (File > Import > KiCad).
"""
import os
import re
import sys
import uuid

sys.path.insert(0, os.path.dirname(__file__))
from design import PARTS, SCH_TITLE, REVISION  # noqa: E402

PRJ = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
NAME = "Sarama_V3.1"
SYMDIRS = {"Sarama": os.path.join(PRJ, "lib", "Sarama.kicad_sym")}
STUB = 2.54


def u():
    return str(uuid.uuid5(uuid.NAMESPACE_URL, "sarama-v31/" + str(next(_cnt))))


def _counter():
    i = 0
    while True:
        i += 1
        yield i


_cnt = _counter()


# --------------------------------------------------------------------------
# minimal s-expression helpers
# --------------------------------------------------------------------------
def find_block(text, start):
    depth = 0
    i = start
    in_str = False
    while i < len(text):
        c = text[i]
        if in_str:
            if c == "\\":
                i += 1
            elif c == '"':
                in_str = False
        elif c == '"':
            in_str = True
        elif c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
            if depth == 0:
                return text[start:i + 1]
        i += 1
    raise ValueError("unbalanced")


_libcache = {}


def lib_symbol(lib_id):
    lib, name = lib_id.split(":")
    path = SYMDIRS.get(lib, f"/usr/share/kicad/symbols/{lib}.kicad_sym")
    if path not in _libcache:
        _libcache[path] = open(path, encoding="utf-8").read()
    text = _libcache[path]
    m = re.search(r'\(symbol "%s"' % re.escape(name), text)
    if not m:
        raise KeyError(lib_id)
    block = find_block(text, m.start())
    if "(extends" in block:
        raise RuntimeError(f"{lib_id} uses extends; pick a base symbol")
    block = block.replace(f'(symbol "{name}"', f'(symbol "{lib_id}"', 1)
    return block


def pins_of(block):
    """return {number: (x, y, angle)} in symbol coords (y up)."""
    out = {}
    for m in re.finditer(r"\(pin\s+\w+\s+\w+\s*\(at ([-\d.]+) ([-\d.]+) ([-\d.]+)\)", block):
        sub = find_block(block, m.start())
        num = re.search(r'\(number "([^"]*)"', sub).group(1)
        out[num] = (float(m.group(1)), float(m.group(2)), int(float(m.group(3))))
    return out


def esc(s):
    return s.replace("\\", "\\\\").replace('"', '\\"')


# --------------------------------------------------------------------------
def main():
    root_uuid = u()
    lib_blocks = {}
    items = []

    def prop(name, value, x, y, hide=False, justify="left"):
        h = " hide" if hide else ""
        return (f'    (property "{esc(name)}" "{esc(value)}" (at {x:.2f} {y:.2f} 0)\n'
                f'      (effects (font (size 1.27 1.27)) (justify {justify}){h}))\n')

    def label(net, x, y, ang):
        just = "left bottom" if ang in (0, 90) else "right bottom"
        items.append(f'  (label "{esc(net)}" (at {x:.2f} {y:.2f} {ang}) (fields_autoplaced)\n'
                     f'    (effects (font (size 1.27 1.27)) (justify {just}))\n    (uuid {u()}))\n')

    def wire(x1, y1, x2, y2):
        items.append(f'  (wire (pts (xy {x1:.2f} {y1:.2f}) (xy {x2:.2f} {y2:.2f}))\n'
                     f'    (stroke (width 0) (type default)) (uuid {u()}))\n')

    def noconn(x, y):
        items.append(f'  (no_connect (at {x:.2f} {y:.2f}) (uuid {u()}))\n')

    def text(t, x, y, size=1.8):
        items.append(f'  (text "{esc(t)}" (at {x:.2f} {y:.2f} 0)\n'
                     f'    (effects (font (size {size} {size})) (justify left bottom)) (uuid {u()}))\n')

    def place(ref, lib_id, value, fp, pins, sx, sy, fields):
        if lib_id not in lib_blocks:
            lib_blocks[lib_id] = lib_symbol(lib_id)
        sym_pins = pins_of(lib_blocks[lib_id])
        suid = u()
        PARTS_UUID[ref] = suid
        s = (f'  (symbol (lib_id "{lib_id}") (at {sx:.2f} {sy:.2f} 0) (unit 1)\n'
             f'    (in_bom yes) (on_board yes) (dnp no)\n    (uuid {suid})\n')
        s += prop("Reference", ref, sx + 3.0, sy - 8.5)
        s += prop("Value", value, sx + 3.0, sy - 6.5)
        s += prop("Footprint", fp, sx, sy, hide=True)
        s += prop("Datasheet", "", sx, sy, hide=True)
        for k, v in fields.items():
            if v:
                s += prop(k, v, sx, sy, hide=True)
        for num in sym_pins:
            s += f'    (pin "{num}" (uuid {u()}))\n'
        s += (f'    (instances (project "{NAME}" (path "/{root_uuid}" '
              f'(reference "{ref}") (unit 1))))\n  )\n')
        items.append(s)
        # labels
        for num, (px, py, ang) in sym_pins.items():
            ax, ay = sx + px, sy - py
            net = pins.get(num)
            if net is None:
                raise KeyError(f"{ref} pin {num} has no net assignment")
            # direction from pin end away from body
            out_ang = (ang + 180) % 360
            dx, dy = {0: (1, 0), 90: (0, -1), 180: (-1, 0), 270: (0, 1)}[out_ang]
            if net == "NC":
                noconn(ax, ay)
                continue
            ex, ey = ax + dx * STUB, ay + dy * STUB
            wire(ax, ay, ex, ey)
            label(net, ex, ey, out_ang)

    PARTS_UUID = {}
    for ref, p in PARTS.items():
        sx, sy = p["sch"]
        place(ref, p["lib"], p["value"], p["fp"], p["pins"], sx, sy,
              {"LCSC": p["lcsc"], "MPN": p["mpn"], "Keterangan": p["desc"]})

    # power flags (ERC): +12V and GND are driven by passive parts only
    for i, net in enumerate(["+12V", "GND", "+12V_IN", "IGN_IN", "STR_BTN"]):
        ref = f"#FLG0{i + 1}"
        lib_id = "power:PWR_FLAG"
        if lib_id not in lib_blocks:
            lib_blocks[lib_id] = lib_symbol(lib_id)
        sx, sy = 30.48 + 20.32 * i, 22.86
        items.append(
            f'  (symbol (lib_id "{lib_id}") (at {sx:.2f} {sy:.2f} 0) (unit 1)\n'
            f'    (in_bom yes) (on_board yes) (dnp no)\n    (uuid {u()})\n'
            + prop("Reference", ref, sx, sy - 4, hide=True)
            + prop("Value", "PWR_FLAG", sx, sy - 4)
            + prop("Footprint", "", sx, sy, hide=True)
            + prop("Datasheet", "~", sx, sy, hide=True)
            + f'    (pin "1" (uuid {u()}))\n'
            + f'    (instances (project "{NAME}" (path "/{root_uuid}" (reference "{ref}") (unit 1))))\n  )\n')
        wire(sx, sy, sx, sy + STUB)
        label(net, sx, sy + STUB, 270)

    # section notes (placed cleanly inside A3 margins without overlapping labels)
    text("1. CATU DAYA 12V -> PROTEKSI OTOMOTIF SMD -> MP1584 FIXED 5V", 22.86, 30.48, 2.0)
    text("2. MCU WEMOS D1 MINI + TOMBOL RESET", 22.86, 104.14, 2.0)
    text("3. INPUT SMD: OK-IN (D2), STARTER (A0), RF433 (D1), HW-072 (D0)", 88.9, 88.9, 1.9)
    text("4. DRIVER SMD: ULN2003ADR, OK-BEEP (D4), JOK BOOT-SAFE (D3)", 165.1, 83.82, 1.9)
    text("5. RELAY HKE CMA51H-S-DC12V-C  |  Pad Kabel 1.6mm: 1=NO  2=COM  3=NC", 254.0, 27.94, 2.0)
    text("Pinout HKE CMA51H: 1,2=Koil 12V | 3=COM | 4=NO | 5=NC (Box Hitam X3 SMD: 90x65 mm)", 254.0, 33.02, 1.5)

    title = (f'  (title_block\n    (title "{SCH_TITLE} {REVISION}")\n    (date "2026-12-02")\n'
             f'    (rev "{REVISION}")\n    (company "codersgabut / Bikora")\n'
             f'    (comment 1 "Box Hitam X3 (90x65mm) | SMD + MP1584 Fixed 5V + RESET + 6x HKE CMA51H")\n'
             f'    (comment 2 "Firmware: Sarama_SmartKey v5.5.3-sarama-ota (config.h tanpa perubahan)")\n  )\n')
    out = [f'(kicad_sch (version 20230121) (generator eeschema)\n  (uuid {root_uuid})\n  (paper "A3")\n',
           title, "  (lib_symbols\n"]
    for blk in lib_blocks.values():
        out.append("    " + blk.replace("\n", "\n    ") + "\n")
    out.append("  )\n")
    out.extend(items)
    out.append('  (sheet_instances (path "/" (page "1")))\n)\n')
    with open(os.path.join(PRJ, NAME + ".kicad_sch"), "w", encoding="utf-8") as f:
        f.write("".join(out))

    with open(os.path.join(PRJ, "tools", "sch_uuids.txt"), "w") as f:
        for ref, su in PARTS_UUID.items():
            f.write(f"{ref} {su}\n")
    print("schematic written,", len(PARTS_UUID), "symbols")


if __name__ == "__main__":
    main()
