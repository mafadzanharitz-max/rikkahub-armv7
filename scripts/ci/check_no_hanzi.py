#!/usr/bin/env python3
"""Guard user-facing text and newly added files against Hanzi."""
from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HANZI = re.compile(r"[\u4e00-\u9fff]")
ROOTS = (
    "app/src/main/", "app/src/github/", "ai/src/main/", "oauth/src/main/",
    "search/src/main/", "ui/src/main/", "scripts/",
)
TEXT_SUFFIXES = {
    ".kt", ".kts", ".java", ".xml", ".js", ".ts", ".tsx", ".json",
    ".yml", ".yaml", ".properties", ".gradle", ".sh", ".py", ".md",
    ".txt", ".toml", ".conf", ".ini", ".html", ".css",
}
SKIP_PARTS = {"build", ".gradle", "assets", "icons", "__pycache__"}
PROTECTED_NAMES = {"ChatGPTProvider.kt", "GrokAuth.kt"}

def git(*args: str) -> str:
    return subprocess.run(
        ["git", *args], cwd=ROOT, check=True, capture_output=True, text=True
    ).stdout

def strip_comments(source: str) -> str:
    """Remove Kotlin/Java-style comments while preserving quoted literals."""
    out: list[str] = []
    i = 0
    quote: str | None = None
    triple = False
    while i < len(source):
        if quote:
            if triple and source.startswith('"""', i):
                out.append('"""'); i += 3; quote = None; triple = False; continue
            if not triple and source[i] == "\\":
                out.append(source[i:i + 2]); i += 2; continue
            if not triple and source[i] == quote:
                out.append(source[i]); i += 1; quote = None; continue
            out.append(source[i]); i += 1; continue
        if source.startswith('"""', i):
            out.append('"""'); i += 3; quote = '"'; triple = True; continue
        if source[i] in ('"', "'"):
            quote = source[i]; out.append(source[i]); i += 1; continue
        if source.startswith("//", i):
            end = source.find("\n", i)
            if end < 0: break
            out.append("\n"); i = end + 1; continue
        if source.startswith("/*", i):
            depth = 1; i += 2
            while i < len(source) and depth:
                if source.startswith("/*", i): depth += 1; i += 2
                elif source.startswith("*/", i): depth -= 1; i += 2
                else: i += 1
            continue
        out.append(source[i]); i += 1
    return "".join(out)

def main() -> int:
    tracked = [p for p in git("ls-files", "-z").split("\0") if p]
    added = set(filter(None, git("diff-tree", "--no-commit-id", "--name-only", "-r", "HEAD").splitlines()))
    findings: list[str] = []
    scanned = 0
    for name in tracked:
        if not name.startswith(ROOTS):
            continue
        path = Path(name)
        if any(part in SKIP_PARTS for part in path.parts):
            continue
        if path.name in PROTECTED_NAMES or "FloatingX" in path.name:
            continue
        if path.suffix.lower() not in TEXT_SUFFIXES or not path.is_file():
            continue
        try:
            content = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        scanned += 1
        is_resource = "/res/values" in name and path.suffix.lower() == ".xml"
        is_provider_catalog = path.name == "DefaultProviders.kt"
        is_new = name in added
        checked = content if (is_resource or is_provider_catalog or is_new) else strip_comments(content)
        for line_number, line in enumerate(checked.splitlines(), 1):
            if HANZI.search(line):
                findings.append(f"{name}:{line_number}:{line.strip()}")
    if findings:
        print("Hanzi policy FAILED:")
        print("\n".join(findings))
        return 1
    print(f"PASS: no Hanzi in protected user-facing scope ({scanned} tracked files inspected).")
    return 0

if __name__ == "__main__":
    sys.exit(main())
