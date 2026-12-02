"""Generate KiCad 7 PCB (Sarama_V3.1.kicad_pcb) + project (.kicad_pro) from design.py.

Tahap 1 (`--place`):
  - Membuat .kicad_pro (dengan netclass & aturan desain JLCPCB 2-layer)
  - Menempatkan semua 48 komponen (SMD 0805/SOIC + MP1584 5V + 6x relay THT) pada outline 90x65 mm ber-notch sudut Box X3
  - Mengecek tumpang-tindih courtyard & tabrakan tepi/notch semua komponen
  - Membuat zona keepout antena WiFi WeMos D1 Mini (F.Cu & B.Cu)
  - Menarik jalur arus besar relay (NO, COM, NC) 2.4 mm ganda (F.Cu + B.Cu) & dikunci
  - Menambahkan label silkscreen teknisi untuk setiap terminal & header
  - Mengekspor Specctra .dsn untuk autorouter FreeRouting

Tahap 2 (`--finish <ses>`):
  - Mengimpor hasil routing .ses dari FreeRouting
  - Menambahkan GND copper pour (B.Cu + F.Cu dengan clearance 0.4 mm) & mengisi zona
  - Menjalankan DRC resmi KiCad (`pcbnew.WriteDRCReport`)
  - Menyimpan Sarama_V3.1.kicad_pcb final
"""
import fnmatch
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import pcbnew  # noqa: E402
from design import (  # noqa: E402
    BOARD_H,
    BOARD_W,
    CORNER_NOTCH,
    NETCLASSES,
    PARTS,
    RELAYS,
    RELAY_X,
    REVISION,
    SCH_TITLE,
    TB_BOT_Y,
    TB_TOP_Y,
)

PRJ = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
NAME = "Sarama_V3.1"
PCB_PATH = os.path.join(PRJ, NAME + ".kicad_pcb")
PRO_PATH = os.path.join(PRJ, NAME + ".kicad_pro")
DSN_PATH = os.path.join(PRJ, "tools", NAME + ".dsn")
KICAD_FP_DIR = "/usr/share/kicad/footprints"
LOCAL_FP_DIR = os.path.join(PRJ, "lib")


def mm(v):
    return pcbnew.FromMM(float(v))


def pt(x, y):
    return pcbnew.VECTOR2I(mm(x), mm(y))


def load_sch_uuids():
    out = {}
    p = os.path.join(PRJ, "tools", "sch_uuids.txt")
    if os.path.exists(p):
        for line in open(p):
            parts = line.strip().split()
            if len(parts) == 2:
                out[parts[0]] = parts[1]
    return out


def netclass_for(netname):
    for nc_name, width, clr, patterns in NETCLASSES:
        if any(fnmatch.fnmatch(netname, pat) for pat in patterns):
            return nc_name, width, clr
    return "Default", 0.3, 0.2


def write_kicad_pro():
    """Write KiCad 7 .kicad_pro with JLCPCB 2-layer DRC rules & netclasses."""
    classes = []
    patterns = []
    for nc_name, width, clr, pats in NETCLASSES:
        classes.append({
            "bus_width": 12,
            "clearance": clr,
            "diff_pair_gap": 0.25,
            "diff_pair_via_gap": 0.25,
            "diff_pair_width": 0.2,
            "line_style": 0,
            "microvia_diameter": 0.3,
            "microvia_drill": 0.1,
            "name": nc_name,
            "pcb_color": "rgba(0, 0, 0, 0.000)",
            "schematic_color": "rgba(0, 0, 0, 0.000)",
            "track_width": width,
            "via_diameter": 0.8 if width >= 0.5 else 0.7,
            "via_drill": 0.4 if width >= 0.5 else 0.35,
            "wire_width": 6,
        })
        if nc_name != "Default":
            for p in pats:
                patterns.append({"netclass": nc_name, "pattern": p})
                patterns.append({"netclass": nc_name, "pattern": "/" + p})

    pro = {
        "board": {
            "3dviewports": [],
            "design_settings": {
                "defaults": {
                    "board_outline_line_width": 0.15,
                    "copper_line_width": 0.2,
                    "copper_text_size_h": 1.5,
                    "copper_text_size_v": 1.5,
                    "copper_text_thickness": 0.3,
                    "other_line_width": 0.15,
                    "silk_line_width": 0.15,
                    "silk_text_size_h": 1.0,
                    "silk_text_size_v": 1.0,
                    "silk_text_thickness": 0.15,
                },
                "rules": {
                    "min_clearance": 0.2,
                    "min_copper_edge_clearance": 0.4,
                    "min_hole_clearance": 0.25,
                    "min_hole_to_hole": 0.25,
                    "min_silk_clearance": 0.1,
                    "min_text_height": 0.8,
                    "min_text_thickness": 0.15,
                    "min_through_hole_diameter": 0.3,
                    "min_track_width": 0.2,
                    "min_via_annular_width": 0.15,
                    "min_via_diameter": 0.6,
                    "solder_mask_clearance": 0.05,
                    "solder_mask_min_width": 0.1,
                },
            },
            "layer_presets": [],
        },
        "boards": [],
        "cvpcb": {"equivalence_files": []},
        "erc": {"erc_exclusions": [], "meta": {"version": 0}},
        "libraries": {"pinned_footprint_libs": ["Sarama"], "pinned_symbol_libs": ["Sarama"]},
        "meta": {"filename": NAME + ".kicad_pro", "version": 1},
        "net_settings": {
            "classes": classes,
            "meta": {"version": 3},
            "net_colors": None,
            "netclass_assignments": None,
            "netclass_patterns": patterns,
        },
        "pcbnew": {"last_paths": {}, "page_layout_descr_file": ""},
        "schematic": {
            "legacy_lib_dir": "",
            "legacy_lib_list": [],
            "meta": {"version": 1},
        },
        "sheets": [],
        "text_variables": {},
    }
    with open(PRO_PATH, "w", encoding="utf-8") as f:
        json.dump(pro, f, indent=2)


def notched_polygon(w, h, n, inset=0.0):
    """Return 12-point clockwise polygon for a w x h board with n x n corner notches."""
    i = inset
    # Keep inner notch edges clear by +inset so copper pour respects Edge.Cuts clearance everywhere
    ni = n + i
    return [
        (ni, i), (w - ni, i),
        (w - ni, ni), (w - i, ni),
        (w - i, h - ni), (w - ni, h - ni),
        (w - ni, h - i), (ni, h - i),
        (ni, h - ni), (i, h - ni),
        (i, ni), (ni, ni),
    ]


def add_notched_outline(board, w, h, n=6.5):
    """Add Edge.Cuts closed outline with 4 corner cutouts for Box Hitam X3 lid screw posts."""
    pts = notched_polygon(w, h, n, inset=0.0)
    for idx in range(len(pts)):
        x1, y1 = pts[idx]
        x2, y2 = pts[(idx + 1) % len(pts)]
        s = pcbnew.PCB_SHAPE(board)
        s.SetShape(pcbnew.SHAPE_T_SEGMENT)
        s.SetLayer(pcbnew.Edge_Cuts)
        s.SetWidth(mm(0.15))
        s.SetStart(pt(x1, y1))
        s.SetEnd(pt(x2, y2))
        board.Add(s)


def load_fp(fp_spec):
    lib, name = fp_spec.split(":")
    if lib == "Sarama":
        lib_path = os.path.join(LOCAL_FP_DIR, "Sarama.pretty")
    else:
        lib_path = os.path.join(KICAD_FP_DIR, lib + ".pretty")
    fp = pcbnew.FootprintLoad(lib_path, name)
    if fp is None:
        raise RuntimeError(f"Footprint not found: {fp_spec} in {lib_path}")
    fp.SetFPID(pcbnew.LIB_ID(lib, name))
    return fp


def add_silk(board, text, x, y, size=1.0, thick=0.16, rot=0, layer=pcbnew.F_SilkS,
             horiz=pcbnew.GR_TEXT_H_ALIGN_CENTER):
    t = pcbnew.PCB_TEXT(board)
    t.SetText(text)
    t.SetLayer(layer)
    t.SetPosition(pt(x, y))
    t.SetTextSize(pcbnew.VECTOR2I(mm(size), mm(size)))
    t.SetTextThickness(mm(thick))
    t.SetTextAngleDegrees(rot)
    t.SetHorizJustify(horiz)
    if layer == pcbnew.B_SilkS:
        t.SetMirrored(True)
    board.Add(t)


def add_track(board, x1, y1, x2, y2, width_mm, layer, net, locked=False):
    tr = pcbnew.PCB_TRACK(board)
    tr.SetStart(pt(x1, y1))
    tr.SetEnd(pt(x2, y2))
    tr.SetWidth(mm(width_mm))
    tr.SetLayer(layer)
    tr.SetNet(net)
    tr.SetLocked(locked)
    board.Add(tr)


def add_keepout(board, x1, y1, x2, y2):
    """Copper/track/via keepout for WeMos D1 Mini WiFi PCB antenna."""
    z = pcbnew.ZONE(board)
    z.SetIsRuleArea(True)
    z.SetDoNotAllowCopperPour(True)
    z.SetDoNotAllowTracks(True)
    z.SetDoNotAllowVias(True)
    lset = pcbnew.LSET()
    lset.AddLayer(pcbnew.F_Cu)
    lset.AddLayer(pcbnew.B_Cu)
    z.SetLayerSet(lset)
    outline = z.Outline()
    outline.NewOutline()
    for px, py in [(x1, y1), (x2, y1), (x2, y2), (x1, y2)]:
        outline.Append(mm(px), mm(py))
    board.Add(z)


def add_gnd_zone(board, gnd_net, layer, clearance=0.25):
    z = pcbnew.ZONE(board)
    z.SetNet(gnd_net)
    z.SetLayer(layer)
    z.SetLocalClearance(mm(clearance))
    z.SetMinThickness(mm(0.20))
    z.SetThermalReliefGap(mm(0.22))
    z.SetThermalReliefSpokeWidth(mm(0.28))
    z.SetPadConnection(pcbnew.ZONE_CONNECTION_THERMAL)
    z.SetIslandRemovalMode(pcbnew.ISLAND_REMOVAL_MODE_ALWAYS)
    outline = z.Outline()
    outline.NewOutline()
    for px, py in notched_polygon(BOARD_W, BOARD_H, CORNER_NOTCH, inset=0.5):
        outline.Append(mm(px), mm(py))
    board.Add(z)
    return z


def check_overlaps(board):
    """Print any footprint courtyard overlaps or edge/corner-notch collisions."""
    boxes = []
    for fp in board.GetFootprints():
        ref = fp.GetReference()
        pts = []
        for g in fp.GraphicalItems():
            if g.GetLayer() == pcbnew.F_CrtYd:
                bb = g.GetBoundingBox()
                pts.append((bb.GetLeft(), bb.GetTop(), bb.GetRight(), bb.GetBottom()))
        if pts:
            x1 = min(p[0] for p in pts)
            y1 = min(p[1] for p in pts)
            x2 = max(p[2] for p in pts)
            y2 = max(p[3] for p in pts)
        else:
            bb = fp.GetBoundingBox(False, False)
            x1, y1, x2, y2 = bb.GetLeft(), bb.GetTop(), bb.GetRight(), bb.GetBottom()
        boxes.append((ref, pcbnew.ToMM(x1), pcbnew.ToMM(y1), pcbnew.ToMM(x2), pcbnew.ToMM(y2)))

    overlaps = []
    for i in range(len(boxes)):
        r1, ax1, ay1, ax2, ay2 = boxes[i]
        for j in range(i + 1, len(boxes)):
            r2, bx1, by1, bx2, by2 = boxes[j]
            ox = min(ax2, bx2) - max(ax1, bx1)
            oy = min(ay2, by2) - max(ay1, by1)
            if ox > 0.05 and oy > 0.05:
                overlaps.append((r1, r2, ox, oy, (ax1, ay1, ax2, ay2), (bx1, by1, bx2, by2)))

    notches = [
        ("TL", 0, 0, CORNER_NOTCH + 0.3, CORNER_NOTCH + 0.3),
        ("TR", BOARD_W - CORNER_NOTCH - 0.3, 0, BOARD_W, CORNER_NOTCH + 0.3),
        ("BL", 0, BOARD_H - CORNER_NOTCH - 0.3, CORNER_NOTCH + 0.3, BOARD_H),
        ("BR", BOARD_W - CORNER_NOTCH - 0.3, BOARD_H - CORNER_NOTCH - 0.3, BOARD_W, BOARD_H),
    ]
    oob = []
    for r, x1, y1, x2, y2 in boxes:
        if x1 < 0.2 or y1 < 0.2 or x2 > BOARD_W - 0.2 or y2 > BOARD_H - 0.2:
            oob.append((r, "EDGE", x1, y1, x2, y2))
        for ntag, nx1, ny1, nx2, ny2 in notches:
            if min(x2, nx2) - max(x1, nx1) > 0.05 and min(y2, ny2) - max(y1, ny1) > 0.05:
                oob.append((r, f"NOTCH_{ntag}", x1, y1, x2, y2))
    print(f"Placement check: {len(boxes)} footprints, {len(overlaps)} courtyard overlaps, {len(oob)} edge/notch collisions")
    for r1, r2, ox, oy, b1, b2 in overlaps:
        print(f"  OVERLAP {r1} <-> {r2} by {ox:.2f}x{oy:.2f}mm  {tuple(round(v,1) for v in b1)} vs {tuple(round(v,1) for v in b2)}")
    for r, why, x1, y1, x2, y2 in oob:
        print(f"  {why:8s} {r}: [{x1:.1f}..{x2:.1f}, {y1:.1f}..{y2:.1f}]")
    return len(overlaps) + len(oob)


def build_placed_board():
    write_kicad_pro()
    board = pcbnew.NewBoard(PCB_PATH)

    # Set title block & 2-layer design settings
    tb = board.GetTitleBlock()
    tb.SetTitle(f"{SCH_TITLE} {REVISION}")
    tb.SetRevision(REVISION)
    tb.SetCompany("codersgabut / Bikora")
    tb.SetDate("2026-12-02")
    tb.SetComment(0, "Box Hitam X3 (90x65mm) | SMD 0805/SOIC + MP1584 Fixed 5V + RESET + 6x HKE CMA51H")
    tb.SetComment(1, "Firmware: Sarama_SmartKey v5.5.3-sarama-ota (config.h tanpa ubahan)")

    ds = board.GetDesignSettings()
    ds.SetCopperLayerCount(2)
    ds.m_TrackMinWidth = mm(0.2)
    ds.m_ViasMinSize = mm(0.6)
    ds.m_ViasMinDrill = mm(0.3)
    ds.m_MinClearance = mm(0.2)
    ds.m_CopperEdgeClearance = mm(0.4)
    ds.m_HoleToHoleMin = mm(0.25)
    ds.m_HoleClearance = mm(0.25)
    ds.m_MinSilkTextHeight = mm(0.8)
    ds.m_MinSilkTextThickness = mm(0.15)
    ds.m_SilkClearance = mm(0.1)

    # Configure default netclass (0.30mm track / 0.20mm clearance glides cleanly between WeMos 2.54mm pins)
    nc_def = ds.m_NetSettings.m_DefaultNetClass
    nc_def.SetTrackWidth(mm(0.30))
    nc_def.SetClearance(mm(0.20))
    nc_def.SetViaDiameter(mm(0.75))
    nc_def.SetViaDrill(mm(0.35))

    add_notched_outline(board, BOARD_W, BOARD_H, n=CORNER_NOTCH)

    # Create all nets
    net_names = sorted({n for p in PARTS.values() for n in p["pins"].values() if n != "NC"})
    nets = {}
    for i, name in enumerate(net_names, 1):
        ni = pcbnew.NETINFO_ITEM(board, name, i)
        board.Add(ni)
        nets[name] = ni

    # Place all footprints
    sch_uuids = load_sch_uuids()
    fps = {}
    for ref, p in PARTS.items():
        fp = load_fp(p["fp"])
        fp.SetReference(ref)
        fp.SetValue(p["value"])
        x, y, rot = p["pcb"]
        fp.SetPosition(pt(x, y))
        fp.SetOrientationDegrees(rot)
        fp.Value().SetVisible(False)
        fp.Reference().SetTextSize(pcbnew.VECTOR2I(mm(0.8), mm(0.8)))
        fp.Reference().SetTextThickness(mm(0.15))
        if ref in ("JP1", "JP2", "J1", "J2", "J3", "J4", "J5", "J6", "J7", "U1", "U2", "SW1"):
            fp.Reference().SetVisible(False)
        elif ref.startswith("K"):
            fp.Reference().SetPosition(pt(x, y))
        elif ref == "C1":
            fp.Reference().SetPosition(pt(x, y - 3.2))
        elif ref == "D1":
            fp.Reference().SetPosition(pt(x - 5.0, y))
        elif ref == "D2":
            fp.Reference().SetPosition(pt(x - 5.0, y))
        elif ref == "C2":
            fp.Reference().SetPosition(pt(x + 0.3, y - 2.8))
            fp.Reference().SetTextAngleDegrees(0)
        elif ref == "C3":
            fp.Reference().SetPosition(pt(x, y + 2.0))
        elif ref == "C4":
            fp.Reference().SetPosition(pt(x + 1.9, y))
        elif ref == "C5":
            fp.Reference().SetPosition(pt(x + 1.9, y))
        elif ref == "C6":
            fp.Reference().SetPosition(pt(x, y + 1.75))
        elif ref == "Q1":
            fp.Reference().SetPosition(pt(x, y - 2.5))
        elif ref == "F1":
            fp.Reference().SetPosition(pt(x, y - 2.4))
        elif ref == "D3":
            fp.Reference().SetPosition(pt(x - 2.3, y))
        elif ref == "R1":
            fp.Reference().SetPosition(pt(x - 2.3, y))
        elif ref == "D5":
            fp.Reference().SetPosition(pt(x + 2.6, y))
        elif ref == "U3":
            fp.Reference().SetPosition(pt(x, y))
        elif ref in ("U4", "U5"):
            fp.Reference().SetPosition(pt(x, y))
        if ref in sch_uuids:
            fp.SetPath(pcbnew.KIID_PATH("/" + sch_uuids[ref]))

        for pad in fp.Pads():
            num = pad.GetNumber()
            if not num:
                continue
            netname = p["pins"].get(num, "NC")
            if netname != "NC":
                pad.SetNet(nets[netname])
        board.Add(fp)
        fps[ref] = fp

    # Keepout strictly under WeMos D1 Mini WiFi PCB antenna (U1 origin at 10.5, 38.0 -> pads 1/16 at y=38.0)
    add_keepout(board, 9.7, 29.3, 34.1, 36.3)

    # Pre-route all 18 high-current relay contact nets (2.4 mm on BOTH F.Cu and B.Cu!)
    for name, kref, jref, row, col in RELAYS:
        kfp = fps[kref]
        jfp = fps[jref]
        kpad = {pad.GetNumber(): pad for pad in kfp.Pads()}
        jpad = {pad.GetNumber(): pad for pad in jfp.Pads()}
        pairs = [("4", "1", f"{name}_NO"), ("3", "2", f"{name}_COM"), ("5", "3", f"{name}_NC")]
        for kp, jp, netname in pairs:
            p1 = kpad[kp].GetPosition()
            p2 = jpad[jp].GetPosition()
            x1, y1 = pcbnew.ToMM(p1.x), pcbnew.ToMM(p1.y)
            x2, y2 = pcbnew.ToMM(p2.x), pcbnew.ToMM(p2.y)
            for layer in (pcbnew.F_Cu, pcbnew.B_Cu):
                add_track(board, x1, y1, x2, y2, 2.4, layer, nets[netname], locked=True)

    # Pre-bridge each 2-hole pair on U2 (MP1584 Fixed 5V: IN+, IN-, OUT+, OUT-) with 1.0mm F.Cu+B.Cu bars
    u2_groups = {}
    for pad in fps["U2"].Pads():
        u2_groups.setdefault(pad.GetNumber(), []).append(pad)
    for pnum, pads in u2_groups.items():
        if len(pads) == 2:
            p1, p2 = pads[0].GetPosition(), pads[1].GetPosition()
            x1, y1 = pcbnew.ToMM(p1.x), pcbnew.ToMM(p1.y)
            x2, y2 = pcbnew.ToMM(p2.x), pcbnew.ToMM(p2.y)
            net = pads[0].GetNet()
            for layer in (pcbnew.F_Cu, pcbnew.B_Cu):
                add_track(board, x1, y1, x2, y2, 1.0, layer, net, locked=True)

    # Silkscreen helper labels for technicians (Box X3 SMD 90x65 mm)
    for i, lbl in enumerate(["+12V", "GND", "IGN", "STR"]):
        add_silk(board, lbl, 0.9, 10.0 + i * 3.81, size=0.8, thick=0.15, rot=90)

    # Relay wire-pad labels top & bottom: NO/C/NC on outer edge, channel name inside
    for name, kref, jref, row, col in RELAYS:
        x = RELAY_X[col]
        if row == "top":
            add_silk(board, name, x, 5.45, size=0.8, thick=0.15)
            add_silk(board, "NC", x - 5.0, 0.85, size=0.8, thick=0.15)
            add_silk(board, "C", x, 0.85, size=0.8, thick=0.15)
            add_silk(board, "NO", x + 5.0, 0.85, size=0.8, thick=0.15)
        else:
            add_silk(board, name, x, BOARD_H - 5.45, size=0.8, thick=0.15)
            add_silk(board, "NO", x - 5.0, BOARD_H - 0.85, size=0.8, thick=0.15)
            add_silk(board, "C", x, BOARD_H - 0.85, size=0.8, thick=0.15)
            add_silk(board, "NC", x + 5.0, BOARD_H - 0.85, size=0.8, thick=0.15)

    # Header RF433 (tepi kanan), Header HW-072 & Tombol RESET (tepi kiri)
    add_silk(board, "RF433", 86.5, 9.6, size=0.8, thick=0.15)
    add_silk(board, "5V", 84.0, 12.5, size=0.8, thick=0.15)
    add_silk(board, "G", 84.3, 15.04, size=0.8, thick=0.15)
    add_silk(board, "D", 84.3, 17.58, size=0.8, thick=0.15)

    add_silk(board, "HW072", 3.5, 39.8, size=0.8, thick=0.15)
    add_silk(board, "3V", 6.4, 42.5, size=0.8, thick=0.15)
    add_silk(board, "G", 6.1, 45.04, size=0.8, thick=0.15)
    add_silk(board, "D0", 6.4, 47.58, size=0.8, thick=0.15)
    add_silk(board, "RST", 6.2, 54.0, size=0.8, thick=0.15)
    add_silk(board, "PWR", 86.0, 52.2, size=0.8, thick=0.15)

    add_silk(board, "ANTENNA NO COPPER", 21.9, 32.8, size=0.85, thick=0.15)
    add_silk(board, "USB", 21.9, 62.6, size=0.85, thick=0.15)
    add_silk(board, "SARAMA V3.1 SMD", 21.9, 46.5, size=1.15, thick=0.2)
    add_silk(board, "BOX-X3 | MP1584 5V", 21.9, 49.0, size=0.8, thick=0.15)
    add_silk(board, "SARAMA V3.1 X3 SMD", 21.9, 52.0, size=1.0, thick=0.18, layer=pcbnew.B_SilkS)
    add_silk(board, "90x65mm | HKE CMA51H", 21.9, 54.5, size=0.85, thick=0.15, layer=pcbnew.B_SilkS)

    overlaps = check_overlaps(board)
    board.Save(PCB_PATH)
    ok = pcbnew.ExportSpecctraDSN(board, DSN_PATH)
    print(f"Saved {PCB_PATH}; ExportSpecctraDSN -> {ok} ({DSN_PATH})")
    return overlaps


def _parse_sexp(text):
    import re
    tokens = re.findall(r'\(|\)|"(?:[^"\\]|\\.)*"|[^\s()]+', text)
    stack = [[]]
    for tok in tokens:
        if tok == "(":
            stack.append([])
        elif tok == ")":
            node = stack.pop()
            stack[-1].append(node)
        else:
            stack[-1].append(tok[1:-1] if tok.startswith('"') else tok)
    return stack[0][0]


def import_ses_direct(board, ses_path):
    """Import routed tracks & vias from Specctra .ses directly via pcbnew."""
    root = _parse_sexp(open(ses_path, encoding="utf-8").read())
    routes = next(x for x in root if isinstance(x, list) and x[0] == "routes")
    res = next(x for x in routes if isinstance(x, list) and x[0] == "resolution")
    unit, mult = res[1], float(res[2])
    scale_mm = 1.0 / (mult * 1000.0) if unit == "um" else 0.0254 / mult
    net_out = next(x for x in routes if isinstance(x, list) and x[0] == "network_out")

    layer_map = {"F.Cu": pcbnew.F_Cu, "B.Cu": pcbnew.B_Cu}
    locked_nets = {
        tr.GetNetname()
        for tr in board.GetTracks()
        if tr.IsLocked() and tr.GetNetname().endswith(("_NO", "_COM", "_NC"))
    }

    ntracks = 0
    nvias = 0
    for item in net_out[1:]:
        if not (isinstance(item, list) and item[0] == "net"):
            continue
        netname = item[1]
        if netname in locked_nets:
            continue
        net = board.FindNet(netname)
        if net is None:
            print("  WARN: net not found in board:", netname)
            continue
        for elem in item[2:]:
            if not isinstance(elem, list):
                continue
            if elem[0] == "wire":
                path = next((c for c in elem[1:] if isinstance(c, list) and c[0] == "path"), None)
                if not path:
                    continue
                layer = layer_map.get(path[1])
                if layer is None:
                    continue
                width_mm = float(path[2]) * scale_mm
                coords = [float(v) * scale_mm for v in path[3:]]
                for i in range(0, len(coords) - 2, 2):
                    x1, y1 = coords[i], -coords[i + 1]
                    x2, y2 = coords[i + 2], -coords[i + 3]
                    if abs(x1 - x2) < 1e-4 and abs(y1 - y2) < 1e-4:
                        continue
                    add_track(board, x1, y1, x2, y2, width_mm, layer, net, locked=False)
                    ntracks += 1
            elif elem[0] == "via":
                import re
                m = re.search(r"_(\d+):(\d+)_um", elem[1])
                vdia = int(m.group(1)) / 1000.0 if m else 0.75
                vdrl = int(m.group(2)) / 1000.0 if m else 0.35
                x = float(elem[2]) * scale_mm
                y = -float(elem[3]) * scale_mm
                via = pcbnew.PCB_VIA(board)
                via.SetPosition(pt(x, y))
                via.SetViaType(pcbnew.VIATYPE_THROUGH)
                via.SetLayerPair(pcbnew.F_Cu, pcbnew.B_Cu)
                via.SetWidth(mm(vdia))
                via.SetDrill(mm(vdrl))
                via.SetNet(net)
                board.Add(via)
                nvias += 1
    print(f"Imported {ntracks} track segments and {nvias} vias from {ses_path}")


def finish_board(ses_path):
    board = pcbnew.LoadBoard(PCB_PATH)
    import_ses_direct(board, ses_path)

    # GND copper pours on B.Cu & F.Cu following notched Box X3 outline
    gnd = board.FindNet("GND")
    add_gnd_zone(board, gnd, pcbnew.B_Cu, clearance=0.25)
    add_gnd_zone(board, gnd, pcbnew.F_Cu, clearance=0.25)

    filler = pcbnew.ZONE_FILLER(board)
    filler.Fill(board.Zones())

    board.Save(PCB_PATH)

    drc_rpt = os.path.join(PRJ, "tools", "drc_report.txt")
    pcbnew.WriteDRCReport(board, drc_rpt, pcbnew.EDA_UNITS_MILLIMETRES, True)
    print(f"Saved routed board {PCB_PATH} and DRC report {drc_rpt}")
    print(open(drc_rpt).read())


if __name__ == "__main__":
    if len(sys.argv) >= 2 and sys.argv[1] == "--finish":
        finish_board(sys.argv[2])
    else:
        build_placed_board()
