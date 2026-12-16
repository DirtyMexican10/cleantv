#!/usr/bin/env python3
"""Undo this project's changes on the TV.

  restore.py                  # re-enable all packages, restore settings, give Home back to the stock launcher
  restore.py com.foo.bar ...  # re-enable just these packages

Reads backup/disabled-by-us.txt, settings-changes.tsv, appops-changes.tsv and stock-home.txt.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from tvlib import BACKUP, q, sh  # noqa: E402


def read(name):
    path = os.path.join(BACKUP, name)
    return open(path, encoding="utf-8").read() if os.path.exists(path) else ""


def main(args):
    pkgs = args or read("disabled-by-us.txt").split()
    failed = 0
    for p in pkgs:
        out = sh(f"pm enable {q(p)}")
        failed += "new state: enabled" not in out
        print(f"{p}: {out}")
    if not args:
        for line in read("settings-changes.tsv").splitlines():
            if not line.strip():
                continue
            ns, key, old = (line.split("\t") + ["null"])[:3]
            cmd = f"settings delete {ns} {q(key)}" if old == "null" else f"settings put {ns} {q(key)} {q(old)}"
            out = sh(cmd)
            # put prints nothing on success; delete prints "Deleted N rows".
            ok = not out or out.startswith("Deleted")
            failed += not ok
            print(f"{ns} {key} -> {old}" + ("" if ok else f"  FAILED: {out}"))
        for line in read("appops-changes.tsv").splitlines():
            if not line.strip():
                continue
            pkg, op, old = line.split("\t")
            out = sh(f"cmd appops set {q(pkg)} {op} {q(old)}")
            failed += bool(out)
            print(f"{pkg} {op} -> {old}" + (f"  FAILED: {out}" if out else ""))
        stock = read("stock-home.txt").strip()
        if stock:
            print(f"home -> {stock}: {sh(f'cmd package set-home-activity {q(stock)}')}")
    if failed:
        print(f"\n{failed} item(s) did not restore; see the lines above.")
    if not args:
        print("done. Remove the launcher with: adb uninstall com.cleantv.launcher")
    return 1 if failed else 0

if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
