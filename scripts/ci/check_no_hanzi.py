#!/usr/bin/env python3
"""Fail when tracked active source/resource files contain Hanzi characters."""
from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HANZI = re.compile(r"[\u4e00-\u9fff]")
ROOTS = (
    "app/src/main/",
    "app/src/github/",
    "ai/src/main/",
    "oauth/src/main/",
    "search/src/main/",
    "ui/src/main/",
    "scripts/",
)
TEXT_SUFFIXES = {
    ".kt", ".kts", ".java", ".xml", ".js", ".ts", ".tsx", ".json",
    ".yml", ".yaml", ".properties", ".gradle", ".sh", ".py", ".md",
    ".txt", ".toml", ".conf", ".ini", ".html", ".css",
}
SKIP_PARTS = {"build", ".gradle", "assets", "icons", "__pycache__"}

def main() -> int:
    tracked = subprocess.run(
        ["git", "ls-files", "-z"], cwd=ROOT, check=True, capture_output=True
    ).stdout.decode("utf-8").split("\0")
    findings: list[str] = []
    scanned = 0
    for name in filter(None, tracked):
        if not name.startswith(ROOTS):
            continue
        path = Path(name)
        if any(part in SKIP_PARTS for part in path.parts):
            continue
        if path.suffix.lower() not in TEXT_SUFFIXES or not path.is_file():
            continue
        try:
            content = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        scanned += 1
        for line_number, line in enumerate(content.splitlines(), 1):
            if HANZI.search(line):
                findings.append(f"{name}:{line_number}:{line.strip()}")
    if findings:
        print("Hanzi scan FAILED:")
        print("\n".join(findings))
        return 1
    print(f"PASS: zero Hanzi characters in {scanned} tracked active source/resource files.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
