#!/usr/bin/env python3
import argparse
import glob
import os

import door_preview as dp


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--assets", required=True)
    p.add_argument("--size", default="1x2")
    p.add_argument("--per-row", type=int, default=12)
    p.add_argument("--out", default=os.path.expanduser("~/blockbench/more_doors/previews/lineup.bbmodel"))
    a = p.parse_args()
    styles = sorted(
        os.path.basename(f)[:-5]
        for f in glob.glob(os.path.join(a.assets, "blockstates", "*_door.json"))
    )
    w, h = map(int, a.size.split("x"))
    stage = dp.Stage(a.assets)
    for index, style in enumerate(styles):
        stage_x = (index % a.per_row) * (w + 1) * 16
        before = len(stage.elements)
        dp.stage_door(stage, style, w, h, stage_x, False)
        rise = (index // a.per_row) * (h + 1) * 16
        for cube in stage.elements[before:]:
            cube["from"][1] -= rise
            cube["to"][1] -= rise
            cube["origin"][1] -= rise
    stage.save(a.out)


if __name__ == "__main__":
    main()
