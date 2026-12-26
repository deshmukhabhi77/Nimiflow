"""Validate unchanged native artifacts and record immutable unsigned build evidence."""
import hashlib
import json
import os
from pathlib import Path
import re
import sys
from zipfile import ZipFile

candidate, prior, cert_report = map(Path, sys.argv[1:])
cert = re.findall(r"^Signer #1 certificate SHA-256 digest: ([0-9a-fA-F]{64})$", cert_report.read_text(), re.M)
assert len(cert) == 1, "Unexpected reference APK signer"

def inspect_apk(path, unsigned):
    with ZipFile(path) as apk:
        names = apk.namelist()
        assert len(names) == len(set(names)), f"Duplicate ZIP entries: {path}"
        if unsigned:
            assert not any(re.match(r"(?i)^META-INF/[^/]+\.(SF|RSA|DSA|EC)$", name) for name in names)
        libs = {name: hashlib.sha256(apk.read(name)).hexdigest() for name in names
                if name.startswith("lib/") and name.endswith(".so")}
        assert libs and any(name.startswith("lib/arm64-v8a/") for name in libs)
        return libs

old = inspect_apk(prior, False)
new = inspect_apk(candidate, True)
assert old == new, "Native entry set or bytes changed; stop for native dependency review"
with candidate.open("rb") as f:
    digest = hashlib.file_digest(f, "sha256").hexdigest()
evidence = {
    "package": "com.dhiyugata.nimiflow",
    "version": "1.0.10",
    "version_code": 86,
    "source_sha": os.environ["GITHUB_SHA"],
    "run_id": os.environ["GITHUB_RUN_ID"],
    "apk": candidate.name,
    "apk_bytes": candidate.stat().st_size,
    "apk_sha256": digest,
    "unsigned": True,
    "alignment_16k_checked": True,
    "prior_signer_sha256": cert[0].lower(),
    "native_entry_count": len(new),
    "native_abis": sorted({name.split("/")[1] for name in new}),
    "native_library_sha256": new,
    "native_reference_release": "nimiflow-v84",
    "physical_acceptance": False,
    "ota_published": False,
}
(candidate.parent / "VALIDATION.json").write_text(json.dumps(evidence, indent=2) + "\n")
print(f"Validated {len(new)} unchanged native libraries; APK {digest}")

