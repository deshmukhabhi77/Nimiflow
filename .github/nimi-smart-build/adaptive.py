#!/usr/bin/env python3
"""Final Nimi Smart Build: conservative validation lane selection; never signs or publishes."""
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

def read_request(path, app):
    from datetime import datetime, timedelta, timezone
    import json
    import re
    def unique_object(pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                raise ValueError("Duplicate request key")
            result[key] = value
        return result
    with open(path, encoding="utf-8") as f:
        data = json.load(f, object_pairs_hook=unique_object)
    required = {"request_id", "base_sha", "source_sha", "mode", "budget_verified", "verified_at_utc"}
    if app == "nimivue":
        required |= {"version", "version_code"}
    if not isinstance(data, dict) or set(data) != required:
        raise ValueError("Unexpected or missing request fields")
    if data["budget_verified"] is not True:
        raise ValueError("Manual zero-dollar budget verification required")
    if not isinstance(data["request_id"], str) or not re.fullmatch(r"[A-Za-z0-9_-]{8,64}", data["request_id"]):
        raise ValueError("Invalid unique request ID")
    for key in ("base_sha", "source_sha"):
        if not isinstance(data[key], str) or not re.fullmatch(r"[0-9a-f]{40}", data[key]):
            raise ValueError("Exact full lowercase commit SHA required")
    if data["mode"] not in ("auto", "full-preview"):
        raise ValueError("Only auto or full-preview are allowed; no release mode")
    verified = data["verified_at_utc"]
    if not isinstance(verified, str) or not re.fullmatch(r"[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z", verified):
        raise ValueError("Invalid verification timestamp")
    stamp = datetime.strptime(verified, "%Y-%m-%dT%H:%M:%SZ").replace(tzinfo=timezone.utc)
    age = datetime.now(timezone.utc) - stamp
    if not timedelta(minutes=-2) <= age <= timedelta(minutes=30):
        raise ValueError("Budget verification expired; refresh before requesting a run")
    if app == "nimivue":
        if not isinstance(data["version"], str) or not re.fullmatch(r"[0-9]{1,4}\.[0-9]{1,4}\.[0-9]{1,4}", data["version"]):
            raise ValueError("Invalid preview version")
        if type(data["version_code"]) is not int or not 1 <= data["version_code"] <= 2100000000:
            raise ValueError("Invalid version code")
    return data

def emit_request(path, app):
    data = read_request(path, app)
    # All values are validated before being written to CI outputs.
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as f:
        for key in ("base_sha", "source_sha", "mode", "request_id"):
            f.write(f"{key}={data[key]}\n")
        if app == "nimivue":
            f.write(f"version={data['version']}\nversion_code={data['version_code']}\n")
    print(f"Validated explicit preview request {data['request_id']}; mode: {data['mode']}.")

def request_self_test():
    from datetime import datetime, timezone
    import json
    import tempfile
    from pathlib import Path
    checks = 0
    with tempfile.TemporaryDirectory() as directory:
        path = Path(directory) / "request.json"
        for app in ("nimivue", "nimiflow"):
            request = {
                "request_id": "test-request",
                "base_sha": "1" * 40,
                "source_sha": "2" * 40,
                "mode": "auto",
                "budget_verified": True,
                "verified_at_utc": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
            }
            if app == "nimivue":
                request.update(version="1.0.6", version_code=2007)
            path.write_text(json.dumps(request), encoding="utf-8")
            assert read_request(path, app) == request
            checks += 1
            failures = [
                {"budget_verified": False}, {"budget_verified": 1},
                {"base_sha": "main"}, {"source_sha": "x" * 40},
                {"mode": "release"}, {"request_id": "bad\noutput=x"},
                {"verified_at_utc": "2000-01-01T00:00:00Z"},
                {"verified_at_utc": "2099-01-01T00:00:00Z"},
                {"unexpected": True},
            ]
            if app == "nimivue":
                failures += [{"version": "1.0.6\ninvalid"}, {"version_code": True}]
            for failure in failures:
                path.write_text(json.dumps({**request, **failure}), encoding="utf-8")
                try:
                    read_request(path, app)
                except (ValueError, TypeError):
                    checks += 1
                else:
                    raise AssertionError("Unsafe request accepted")
    print(f"{checks} request guard checks passed")

def main():
    p = argparse.ArgumentParser()
    p.add_argument("--self-test", action="store_true")
    p.add_argument("--read-request")
    p.add_argument("--base")
    p.add_argument("--head")
    p.add_argument("--app", choices=["nimivue", "nimiflow"])
    p.add_argument("--force-full", action="store_true")
    a = p.parse_args()
    if a.self_test:
        self_test()
        request_self_test()
        return
    if a.read_request:
        if not a.app:
            p.error("--app required with --read-request")
        emit_request(a.read_request, a.app)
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
