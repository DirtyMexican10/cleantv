#!/usr/bin/env python3
"""Stop apps from running in the background (they still work when opened).

  appops.py restrict com.vk.tv ru.kinopoisk.tv
  appops.py allow com.vk.tv

Original modes are kept in backup/appops-changes.tsv for restore.py.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from tvlib import BACKUP, appop_mode, ensure_backup_dir, q, sh  # noqa: E402

LOG = os.path.join(BACKUP, "appops-changes.tsv")
OP = "RUN_ANY_IN_BACKGROUND"


def mode(pkg):
    return appop_mode(pkg, OP)


def main(a):
    if len(a) < 2 or a[0] not in ("restrict", "allow"):
        sys.exit(__doc__)
    ensure_backup_dir()
    seen = set()
    if os.path.exists(LOG):
        seen = {tuple(l.rstrip("\n").split("\t")[:2]) for l in open(LOG, encoding="utf-8") if l.strip()}
    with open(LOG, "a", encoding="utf-8") as log:
        for pkg in a[1:]:
            old = mode(pkg)
            if (pkg, OP) not in seen:
                log.write(f"{pkg}\t{OP}\t{old}\n")
                seen.add((pkg, OP))
            sh(f"cmd appops set {q(pkg)} {OP} {'ignore' if a[0] == 'restrict' else 'allow'}")
            print(f"{pkg}: {old} -> {mode(pkg)}")


if __name__ == "__main__":
    main(sys.argv[1:])
