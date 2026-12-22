#!/usr/bin/env python3
"""EXP 03.1: conservative validation lane selection; never signs or publishes."""
import argparse
import os
import subprocess

VUE_BASE = "1e9bc8f85e0667d6af452b1c2cf1a32459328f78"
VUE_HEAD = "4822a9540a00a85695069073129155f324273638"
REVIEWED_VUE_AUX = {
    ".github/scripts/nimivue-21-3-controlled-ui.py",
    ".github/scripts/nimivue-21-3-storage.sh",
    ".github/workflows/nimivue-lunar-wolf-106-cache.yml",
    ".github/workflows/nimivue-optimize-105-cache.yml",
    ".github/workflows/nimivue-verify-105-cache.yml",
    "NOTICE",
    "scripts/nimivue_105_source.py",
    "scripts/nimivue_106_branding.py",
    "scripts/nimivue_106_candidate.py",
    "scripts/nimivue_106_source.py",
}

def doc(path):
    return ((path.startswith("docs/") and path.endswith(".md"))
            or path in {"README.md", "CHANGELOG.md", "RELEASE_NOTES.md", "RELEASE_AUDIT.md"})

def route(paths, force_full=False, reviewed_aux=frozenset()):
    if force_full or not paths:
        return "full-preview"
    paths = set(paths) - reviewed_aux
    if not paths:
        return "full-preview"
    if all(doc(p) for p in paths):
        return "docs-only"
    if all(doc(p) or p.startswith(("app/src/main/res/", "app/src/main/assets/")) for p in paths):
        return "resource-check"
    return "full-preview"

def self_test():
    tests = [
        (["README.md"], "docs-only"),
        (["docs/guide.md"], "docs-only"),
        (["app/src/main/res/drawable/icon.png"], "resource-check"),
        (["app/src/main/assets/licenses/NOTICE.txt", "README.md"], "resource-check"),
        (["app/src/main/res/drawable/icon.png", "app/build.gradle.kts"], "full-preview"),
        (["app/src/main/AndroidManifest.xml"], "full-preview"),
        (["app/src/main/java/Main.kt"], "full-preview"),
        (["gradle/libs.versions.toml"], "full-preview"),
        ([".github/workflows/ci.yml"], "full-preview"),
        (["shared/src/main/res/image.png"], "full-preview"),
        (["build-logic/convention.gradle.kts"], "full-preview"),
        (["docs/unknown.py"], "full-preview"),
        ([], "full-preview"),
    ]
    for paths, expected in tests:
        assert route(paths) == expected, (paths, route(paths), expected)
    assert route(["README.md"], force_full=True) == "full-preview"
    assert route(["app/src/main/res/drawable/icon.png"] + list(REVIEWED_VUE_AUX),
                 reviewed_aux=REVIEWED_VUE_AUX) == "resource-check"
    assert route(["app/src/main/res/drawable/icon.png", ".github/workflows/unknown.yml"],
                 reviewed_aux=REVIEWED_VUE_AUX) == "full-preview"
    assert route(["app/src/main/res/drawable/icon.png"], force_full=True) == "full-preview"
    assert route(["README.md", "app/src/main/AndroidManifest.xml"]) == "full-preview"
    assert route(["app/src/main/res/drawable/icon.png", "app/src/main/kotlin/Main.kt"]) == "full-preview"
    print("19 adaptive routing checks passed")

def main():
    p = argparse.ArgumentParser()
    p.add_argument("--self-test", action="store_true")
    p.add_argument("--base")
    p.add_argument("--head")
    p.add_argument("--app", choices=["nimivue", "nimiflow"])
    p.add_argument("--force-full", action="store_true")
    a = p.parse_args()
    if a.self_test:
        self_test()
        return
    if not (a.base and a.head and a.app):
        p.error("base, head, and app required")
    subprocess.run(["git", "merge-base", "--is-ancestor", a.base, a.head], check=True)
    actual = subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip()
    if actual != a.head:
        raise SystemExit("Unexpected source commit")
    raw = subprocess.check_output(["git", "diff", "--no-renames", "--name-only", "-z", a.base, a.head])
    paths = [os.fsdecode(b) for b in raw.split(b"\0") if b]
    aux = REVIEWED_VUE_AUX if (a.app, a.base, a.head) == ("nimivue", VUE_BASE, VUE_HEAD) else frozenset()
    lane = route(paths, a.force_full, aux)
    print(f"Adaptive route: {lane}; changed files: {len(paths)}; reviewed historical auxiliary files: {len(set(paths) & aux)}")
    with open(os.environ["GITHUB_ENV"], "a") as f:
        f.write(f"MODE={lane}\n")
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a") as f:
        f.write(f"Adaptive route: **{lane}** ({len(paths)} files). A resource check is not an APK.\n")

if __name__ == "__main__":
    main()
