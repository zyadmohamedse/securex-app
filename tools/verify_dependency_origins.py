"""Compare Gradle checksum candidates with HTTPS Maven origins; never bless cache-only hashes.

Run after --write-verification-metadata sha256. No application data is read or sent.
This verifies repository consistency, not publisher identity, absence of vulnerabilities or signatures.
"""

from __future__ import annotations

import argparse
from concurrent.futures import ThreadPoolExecutor
import hashlib
import json
from pathlib import Path
import re
import urllib.error
import urllib.request
import urllib.parse
import xml.etree.ElementTree as ET


REPOSITORIES = (
    "https://repo.maven.apache.org/maven2/",
    "https://dl.google.com/dl/android/maven2/",
    "https://plugins.gradle.org/m2/",
)
MAX_ARTIFACT_BYTES = 128 * 1024 * 1024


def remote_digest(url: str) -> str:
    request = urllib.request.Request(url, headers={"User-Agent": "SecureX-build-integrity-review/1"})
    with urllib.request.urlopen(request, timeout=30) as response:
        digest = hashlib.sha256()
        total = 0
        while chunk := response.read(1024 * 1024):
            total += len(chunk)
            if total > MAX_ARTIFACT_BYTES:
                raise ValueError("Artifact exceeds review bound")
            digest.update(chunk)
        return digest.hexdigest()


def artifact_digest(url: str) -> str:
    try:
        with urllib.request.urlopen(url + ".sha256", timeout=15) as response:
            text = response.read(1024).decode("ascii").strip()
        match = re.match(r"([0-9a-fA-F]{64})(?:\s|$)", text)
        return match.group(1).lower() if match else remote_digest(url)
    except urllib.error.HTTPError as error:
        if error.code != 404:
            raise
        return remote_digest(url)


def published_artifact_url(repository: str, item: dict) -> str:
    directory = repository + "/".join((item["group"].replace(".", "/"),
                                        item["module"], item["version"])) + "/"
    module_url = directory + item["module"] + "-" + item["version"] + ".module"
    with urllib.request.urlopen(module_url, timeout=30) as response:
        raw = response.read(4 * 1024 * 1024 + 1)
    if len(raw) > 4 * 1024 * 1024:
        raise ValueError("Module metadata exceeds review bound")
    metadata = json.loads(raw)
    for variant in metadata.get("variants", []):
        for file in variant.get("files", []):
            if file.get("name") == item["artifact"]:
                url = urllib.parse.urljoin(directory, file["url"])
                if not url.startswith(repository) or urllib.parse.urlsplit(url).query:
                    raise ValueError("Published artifact must remain inside its HTTPS repository")
                return url
    raise ValueError("No published filename for logical artifact")


def verify_artifact(item: dict) -> dict:
    relative = "/".join((item["group"].replace(".", "/"), item["module"],
                         item["version"], item["artifact"]))
    errors = []
    for repository in REPOSITORIES:
        url = repository + relative
        try:
            try:
                actual = artifact_digest(url)
            except urllib.error.HTTPError as error:
                if error.code != 404:
                    raise
                # KMP modules can publish "animation.aar" at a versioned or sibling URL.
                url = published_artifact_url(repository, item)
                actual = artifact_digest(url)
            if set(item["expected_sha256"]) != {actual}:
                return {**item, "status": "MISMATCH", "origin": url, "actual_sha256": actual}
            return {**item, "status": "verified", "origin": url, "actual_sha256": actual}
        except (OSError, ValueError, UnicodeError) as error:
            # Dependency coordinates are public; do not print exception/environment details.
            errors.append(type(error).__name__)
    return {**item, "status": "unverified", "failure_types": errors}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--metadata", type=Path, default=Path("gradle/verification-metadata.xml"))
    parser.add_argument("--report", type=Path,
                        default=Path("docs/testing/dependency-origin-verification.json"))
    parser.add_argument("--workers", type=int, default=4)
    parser.add_argument("--retry-unverified", action="store_true",
                        help="Reuse prior verified facts only for identical metadata bytes")
    args = parser.parse_args()
    metadata_bytes = args.metadata.read_bytes()
    metadata_hash = hashlib.sha256(metadata_bytes).hexdigest()
    root = ET.fromstring(metadata_bytes)
    namespace = {"v": root.tag.split("}")[0].strip("{")}
    if root.findall("v:configuration/v:trusted-artifacts/v:trust", namespace):
        raise ValueError("Origin review does not permit trusted-artifact exemptions")
    items = []
    for component in root.findall("v:components/v:component", namespace):
        for artifact in component.findall("v:artifact", namespace):
            expected = [e.attrib["value"].lower()
                        for e in artifact.findall("v:sha256", namespace)]
            if not expected:
                raise ValueError("Every artifact requires an explicit SHA-256")
            items.append({"group": component.attrib["group"], "module": component.attrib["name"],
                          "version": component.attrib["version"], "artifact": artifact.attrib["name"],
                          "expected_sha256": expected})
    if not items:
        raise ValueError("No checksum candidates found")
    prior = {}
    def key(item):
        return tuple(item[x] for x in ("group", "module", "version", "artifact"))
    if args.retry_unverified:
        old = json.loads(args.report.read_text(encoding="utf-8"))
        if old["metadata_sha256"] != metadata_hash:
            raise ValueError("Metadata changed; a full origin review is required")
        prior = {key(x): x for x in old["results"] if x["status"] == "verified"}
    def review(item):
        previous = prior.get(key(item))
        if previous and previous["expected_sha256"] == item["expected_sha256"]:
            return previous
        return verify_artifact(item)
    with ThreadPoolExecutor(max_workers=max(1, min(args.workers, 8))) as executor:
        results = []
        for result in executor.map(review, items):
            results.append(result)
            if len(results) % 50 == 0:
                print(f"Reviewed {len(results)}/{len(items)} public artifact candidates", flush=True)
    failures = [r for r in results if r["status"] != "verified"]
    report = {"scope": "Public HTTPS repository digest comparison; no vulnerability/publisher certification",
              "metadata_sha256": metadata_hash,
              "metadata_unchanged": args.metadata.read_bytes() == metadata_bytes,
              "reused_verified_facts": len(prior),
              "artifacts": len(results), "verified": len(results) - len(failures),
              "failures": len(failures), "results": results}
    args.report.parent.mkdir(parents=True, exist_ok=True)
    args.report.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(f"Repository review: {report['verified']}/{len(results)} verified; {len(failures)} unresolved")
    return int(bool(failures) or not report["metadata_unchanged"])


if __name__ == "__main__":
    raise SystemExit(main())
