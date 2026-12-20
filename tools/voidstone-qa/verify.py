"""Check saved survey outputs; compare the packaged mod against its frozen predecessor."""
import argparse
import csv
import hashlib
import json
import math
from collections import Counter, defaultdict
from pathlib import Path

VOID = "dreamingofvisitingcoraltrees:voidstone_ore"
TARGETS = {"port": "sunken_port", "woods": "withered_woods",
           "crypt": "deep_necropolis", "crypt_east": "deep_necropolis"}
AREA_SIZES = {"port": 81, "woods": 81, "crypt": 28, "crypt_east": 28, "cloud": 169,
              "grove": 25, "snow": 25, "sky": 25, "abyss": 25, "vanilla": 25}


def rows(directory, name):
    with (directory / name).open(encoding="utf-8", newline="") as stream:
        yield from csv.DictReader(stream)


def require(condition, message):
    if not condition:
        raise ValueError(message)


def snapshot(directory, filename, accept=lambda row: True):
    return {tuple(row.values()) for row in rows(directory, filename) if accept(row)}


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def seed(directory):
    return int((directory / "survey-complete.txt").read_text().split("=")[1])


def paired(old, new):
    require(seed(old) == seed(new), f"seed mismatch: {old}, {new}")
    for folder in (old, new):
        require(Counter(r["area"] for r in rows(folder, "chunks.csv")) == AREA_SIZES,
                f"{folder}: incomplete sampling rectangles")
    before = snapshot(old, "ores.csv", lambda r: r["ore"] != VOID)
    after = snapshot(new, "ores.csv", lambda r: r["ore"] != VOID)
    require(before == after, f"{new}: {len(before-after)} other ores lost, {len(after-before)} added")
    require(not any(r["area"] in TARGETS and r["ore"] == VOID for r in rows(old,"ores.csv")),
            f"{old}: frozen ruins already contained voidstone")
    overworld = [r for r in before if r[0] == "vanilla"]
    require(overworld and all(r[4].startswith("minecraft:") for r in overworld),
            f"{old}: invalid overworld control")
    require(not any(r["area"] == "vanilla" and r["ore"] == VOID for r in rows(new,"ores.csv")),
            f"{new}: voidstone leaked into overworld")
    return {"matched_dream_nonvoid": len(before)-len(overworld),
            "matched_overworld": len(overworld), "overworld_types": sorted({r[4] for r in overworld})}


def distribution(directory):
    result = defaultdict(Counter)
    for row in rows(directory, "chunks.csv"):
        area = row["area"]
        result[area]["chunks"] += 1
        result[area]["eligible"] += row["eligible"] == "true"
    for row in rows(directory, "ores.csv"):
        if row["ore"] != VOID:
            continue
        area, y = row["area"], int(row["y"])
        if area in TARGETS:
            require(row["biome"] == TARGETS[area] and -36 <= y <= 0, f"invalid ore {row}")
        result[area]["crystals"] += 1
        result[area]["min_y"] = min(result[area].get("min_y", y), y)
        result[area]["max_y"] = max(result[area].get("max_y", y), y)
    centers = set()
    for row in rows(directory, "chambers.csv"):
        area = row["area"]
        key = (area, row["x"], row["y"], row["z"])
        require(key not in centers and int(row["ore_blocks"]) == 3, f"invalid chamber {row}")
        centers.add(key)
        result[area]["rooms"] += 1
        if area in TARGETS:
            require(row["biome"] == TARGETS[area], f"invalid chamber biome {row}")
    for area in TARGETS:
        require(result[area]["crystals"] == 3 * result[area]["rooms"], f"{directory}/{area}: incomplete chamber count")
    for region in set(TARGETS.values()):
        require(sum(result[a]["rooms"] for a in TARGETS if TARGETS[a] == region) > 0,
                f"{directory}: no naturally generated chamber in {region}")
    return result


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--pair", nargs=2, type=Path, action="append", required=True)
    parser.add_argument("--upgrade", nargs=2, type=Path, required=True)
    parser.add_argument("--replay", nargs=2, type=Path, required=True)
    args = parser.parse_args()
    totals = defaultdict(Counter)
    report = {}
    for old, new in args.pair:
        key = seed(new)
        require(key not in report, f"duplicate seed {key}")
        areas = distribution(new)
        report[key] = {"control": paired(old,new), "areas": areas,
                       "ore_csv_sha256": digest(new/"ores.csv")}
        for area, counts in areas.items():
            region = TARGETS.get(area,area)
            for field in ("chunks","eligible","crystals","rooms"):
                totals[region][field] += counts[field]
    for region in {*TARGETS.values(), "cloud"}:
        # Design the sample for a conditional geological acceptance of 25%. It is a planning assumption.
        probability = 0.25 / (24 if region == "cloud" else 8)
        minimum = math.ceil(math.log(0.01) / math.log1p(-probability))
        require(totals[region]["eligible"] >= minimum and totals[region]["rooms"] > 0, f"coverage {region}")
    ruins = sum((totals[b] for b in set(TARGETS.values())), Counter())
    ratio = (ruins["crystals"]/ruins["eligible"]) / (totals["cloud"]["crystals"]/totals["cloud"]["eligible"])
    require(ratio >= 2, f"ruins/cloud measured rate ratio {ratio:.3f}")
    original,replay = args.replay
    require(seed(original) == seed(replay), "replay seed mismatch")
    for name in ("chunks.csv","ores.csv","chambers.csv"):
        require(snapshot(original,name) == snapshot(replay,name), f"replay drift {name}")
    old,upgrade = args.upgrade
    require(seed(old) == seed(upgrade), "upgrade seed mismatch")
    frontier_counts = Counter(r["area"] for r in rows(upgrade, "chunks.csv") if r["area"].startswith("new_"))
    require(frontier_counts == {"new_port": 81, "new_woods": 81, "new_crypt": 28},
            f"upgrade frontier incomplete: {frontier_counts}")
    for name in ("ores.csv","chambers.csv"):
        require(snapshot(old,name) == snapshot(upgrade,name,lambda r:not r["area"].startswith("new_")),
                f"old chunk changed {name}")
    added = Counter(r["biome"] for r in rows(upgrade,"chambers.csv") if r["area"].startswith("new_"))
    require(set(added) == set(TARGETS.values()), f"missing new frontier chambers {added}")
    print(json.dumps({"seeds":report,"totals":totals,"ruins_cloud_ratio":ratio,
                      "upgrade_new_rooms":added,"result":"PASS"}, indent=2))


if __name__ == "__main__":
    main()
