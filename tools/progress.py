#!/usr/bin/env python3
"""Rewrites README.md's progress bar from progress.json.

    python3 tools/progress.py           rewrites what stands between <!-- progress --> and <!-- /progress -->
    python3 tools/progress.py --check   changes nothing; fails if the README isn't up to date
"""
import json
import pathlib
import re
import sys
import textwrap

ROOT = pathlib.Path(__file__).resolve().parent.parent
BEGIN, END = "<!-- progress -->", "<!-- /progress -->"


def bar(written, total, width):
    full = round(width * written / total)
    return "\u2588" * full + "\u2591" * (width - full)


def block(p):
    groups, parts = p["groups"], p["parts"]
    total = {k: sum(g[k] for g in groups) for k in ("classes", "methods", "written", "refuse")}
    if total != p["all"]:
        sys.exit(f"progress.json: the groups add up to {total}, not to 'all' {p['all']}")
    pct = lambda w, t: f"{100 * w / t:4.1f} %"
    rows = []
    for part in parts:
        gs = [g for g in groups if g["part"] == part["part"]]
        w, t = sum(g["written"] for g in gs), sum(g["methods"] for g in gs)
        rows.append((part["label"], w, t))
    width = max(len(r[0]) for r in rows)
    w, t = total["written"], total["methods"]
    mek, iron = p["mods"]
    lines = [
        BEGIN,
        "```",
        f"{bar(w, t, 40)}  {pct(w, t)}  {w:,} of {t:,} methods",
        "",
    ]
    lines += [f"{label:<{width}}  {bar(rw, rt, 20)}  {pct(rw, rt)}  {rw:>6,} of {rt:>7,}" for label, rw, rt in rows]
    lines += ["```", ""]
    lines += textwrap.wrap(
        f"Measured on {p['date']}, it counts every public or protected method a NeoForge 1.21.1 mod can call, in the game, NeoForge and the eight"
        f" open libraries shipped with them, and whether this repository's own version of it answers; {total['refuse']:,}"
        f" more are there but say they aren't modelled yet, and aren't counted. A mod calls few of them, which is why it"
        f" can be played long before 100 %: {mek['name']} calls {mek['calls']:,} different ones, {mek['written_percent']} %"
        f" written, {iron['name']} {iron['calls']:,}, {iron['written_percent']} %. A mod's own methods are translated"
        f" from its bytecode and not counted here ({mek['name']}'s {mek['own_methods']:,}: all of them).",
        120, break_on_hyphens=False)
    lines.append(END)
    return "\n".join(lines)


def main():
    check = sys.argv[1:] == ["--check"]
    if sys.argv[1:] not in ([], ["--check"]):
        sys.exit(__doc__)
    p = json.loads((ROOT / "progress.json").read_text(encoding="utf-8"))
    readme = ROOT / "README.md"
    text = readme.read_text(encoding="utf-8")
    pattern = re.compile(re.escape(BEGIN) + ".*?" + re.escape(END), re.S)
    if not pattern.search(text):
        sys.exit(f"README.md: no {BEGIN} ... {END}")
    new = pattern.sub(lambda _: block(p), text, count=1)
    if check:
        if new != text:
            sys.exit("README.md's progress bar isn't up to date: run python3 tools/progress.py")
        print("README.md's progress bar is up to date.")
    elif new != text:
        readme.write_text(new, encoding="utf-8")
        print("README.md: progress bar rewritten.")


if __name__ == "__main__":
    main()
