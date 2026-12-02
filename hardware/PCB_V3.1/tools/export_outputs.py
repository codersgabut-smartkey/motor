"""Export manufacturing & EasyEDA import deliverables for Sarama Smart Key PCB V3.1.

Outputs written under `hardware/PCB_V3.1/output/`:
  - Sarama_V3.1_Gerber_JLCPCB.zip       (siap upload langsung ke JLCPCB / PCBWay)
  - Sarama_V3.1_Import_EasyEDA_Pro.zip  (siap File > Import > KiCad di EasyEDA Pro)
  - Sarama_V3.1_BOM_JLCPCB.csv          (BOM format LCSC/JLCPCB)
  - Sarama_V3.1_CPL.csv                 (Pick & Place koordinat komponen)
  - Sarama_V3.1_Schematic.pdf           (skematik A3 siap cetak)
  - Sarama_V3.1_Top.png / Bottom.png    (preview visual PCB untuk pemeriksaan)
"""
import collections
import csv
import os
import shutil
import subprocess
import sys
import zipfile

sys.path.insert(0, os.path.dirname(__file__))
from design import BOARD_H, BOARD_W, PARTS, RELAYS, REVISION  # noqa: E402

PRJ = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
NAME = "Sarama_V3.1"
OUT = os.path.join(PRJ, "output")
GERB = os.path.join(OUT, "_gerber_tmp")


def run(cmd):
    print("+", " ".join(cmd))
    subprocess.run(cmd, check=True, cwd=PRJ)


def export_bom():
    """Group identical parts into JLCPCB BOM CSV."""
    groups = collections.OrderedDict()
    for ref, p in PARTS.items():
        if ref.startswith("H"):
            continue
        key = (p["value"], p["fp"], p["lcsc"], p["mpn"])
        groups.setdefault(key, []).append((ref, p["desc"]))

    bom_csv = os.path.join(OUT, f"{NAME}_BOM_JLCPCB.csv")
    with open(bom_csv, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["Comment", "Designator", "Footprint", "LCSC Part #", "Qty", "MPN / Spesifikasi", "Keterangan"])
        for (val, fp, lcsc, mpn), items in groups.items():
            refs = ", ".join(r for r, _ in items)
            fp_short = fp.split(":")[-1]
            desc = items[0][1]
            if len(items) > 1 and items[0][0].startswith("K"):
                desc = "Relay 12V SPDT 15A (KONTAK, STARTER, REM, STANDAR, JOK, BEEP)"
            elif len(items) > 1 and items[0][0].startswith("J"):
                desc = "Pad solder kabel 3-pin langsung di PCB (drill 1.6mm, tanpa beli terminal blok)"
            w.writerow([val, refs, fp_short, lcsc, len(items), mpn, desc])
    print("Wrote", bom_csv, f"({len(groups)} unique lines)")


def export_gerbers():
    if os.path.exists(GERB):
        shutil.rmtree(GERB)
    os.makedirs(GERB, exist_ok=True)
    layers = "F.Cu,B.Cu,F.Paste,B.Paste,F.SilkS,B.SilkS,F.Mask,B.Mask,Edge.Cuts"
    run([
        "kicad-cli", "pcb", "export", "gerbers",
        "--layers", layers,
        "--subtract-soldermask",
        "--use-drill-file-origin",
        "-o", GERB + "/",
        f"{NAME}.kicad_pcb",
    ])
    run([
        "kicad-cli", "pcb", "export", "drill",
        "--format", "excellon",
        "--excellon-units", "mm",
        "--generate-map",
        "--map-format", "gerberx2",
        "-o", GERB + "/",
        f"{NAME}.kicad_pcb",
    ])
    zip_path = os.path.join(OUT, f"{NAME}_Gerber_JLCPCB.zip")
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as zf:
        for fn in sorted(os.listdir(GERB)):
            zf.write(os.path.join(GERB, fn), fn)
    shutil.rmtree(GERB)
    print("Wrote", zip_path)


def export_easyeda_zip():
    zip_path = os.path.join(OUT, f"{NAME}_Import_EasyEDA_Pro.zip")
    include_files = [
        f"{NAME}.kicad_pro",
        f"{NAME}.kicad_sch",
        f"{NAME}.kicad_pcb",
        "sym-lib-table",
        "fp-lib-table",
    ]
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as zf:
        for fn in include_files:
            zf.write(os.path.join(PRJ, fn), fn)
        lib_dir = os.path.join(PRJ, "lib")
        for root, _, files in os.walk(lib_dir):
            for fn in sorted(files):
                full = os.path.join(root, fn)
                rel = os.path.relpath(full, PRJ)
                zf.write(full, rel)
    print("Wrote", zip_path)


def export_visuals_and_docs():
    # Schematic PDF & SVG->PNG
    run(["kicad-cli", "sch", "export", "pdf", "-o", os.path.join(OUT, f"{NAME}_Schematic.pdf"), f"{NAME}.kicad_sch"])
    sch_svg_dir = os.path.join(OUT, "_sch_svg")
    os.makedirs(sch_svg_dir, exist_ok=True)
    run(["kicad-cli", "sch", "export", "svg", "-o", sch_svg_dir, f"{NAME}.kicad_sch"])
    for fn in os.listdir(sch_svg_dir):
        if fn.endswith(".svg"):
            run(["rsvg-convert", "-w", "2200", os.path.join(sch_svg_dir, fn),
                 "-o", os.path.join(OUT, f"{NAME}_Schematic.png")])
    shutil.rmtree(sch_svg_dir)

    # CPL Pick & Place
    run(["kicad-cli", "pcb", "export", "pos", "--format", "csv", "--units", "mm",
         "-o", os.path.join(OUT, f"{NAME}_CPL.csv"), f"{NAME}.kicad_pcb"])

    # PCB Top & Bottom SVG -> high-res PNG renders
    top_svg = os.path.join(OUT, "_top.svg")
    bot_svg = os.path.join(OUT, "_bot.svg")
    run(["kicad-cli", "pcb", "export", "svg",
         "--layers", "F.Cu,F.SilkS,F.Mask,Edge.Cuts",
         "--page-size-mode", "2",
         "--exclude-drawing-sheet",
         "-o", top_svg, f"{NAME}.kicad_pcb"])
    run(["kicad-cli", "pcb", "export", "svg",
         "--layers", "B.Cu,B.SilkS,B.Mask,Edge.Cuts",
         "--page-size-mode", "2",
         "--exclude-drawing-sheet",
         "--mirror",
         "-o", bot_svg, f"{NAME}.kicad_pcb"])
    run(["rsvg-convert", "-w", "1800", "-b", "#14191e", top_svg, "-o", os.path.join(OUT, f"{NAME}_Top.png")])
    run(["rsvg-convert", "-w", "1800", "-b", "#14191e", bot_svg, "-o", os.path.join(OUT, f"{NAME}_Bottom.png")])
    os.remove(top_svg)
    os.remove(bot_svg)
    print("Wrote visual PNGs and Schematic PDF")


def main():
    os.makedirs(OUT, exist_ok=True)
    export_bom()
    export_gerbers()
    export_easyeda_zip()
    export_visuals_and_docs()
    print("ALL EXPORTS COMPLETE in", OUT)


if __name__ == "__main__":
    main()
