"""Compile the reviewed SecureX APK fingerprint catalog into the bundled index."""

import argparse
import csv
from datetime import date
import hashlib
import json
from pathlib import Path
import re
import struct
from tempfile import TemporaryDirectory


ROOT = Path(__file__).resolve().parents[1]
MAIN_DIR = ROOT / "core/data/src/main"
SOURCE_DIR = MAIN_DIR / "apk-catalog"
TARGET = MAIN_DIR / "assets/apk_malware/catalog.bin"
PRIVATE_TARGET = ROOT / "output/tmp/apk-catalog-private/assets/apk_malware/catalog.bin"
DROIDWARE_HASHES = SOURCE_DIR / "droidware-v2.sha256.bin"
DROIDWARE_COUNT = 124_685
DROIDWARE_CHECKSUM = "46787c1ae6222e619d2445a1ed7ebe8d9d2bc1911a52f190ea2218026f8c1c07"
DROIDWARE_PROJECTION_CHECKSUM = "e563d24c58821fe4bf03d656c4f56f9336955f61f9e1abd7282ff70be2c78b0e"
ZIMPERIUM_CHECKSUM = "886694c3fafa982f7078fdacacb18c7f9f709f8d43089565002704fd01012fa7"
ZIMPERIUM_ID = 12
PRIVATE_VERSION = "2026-11-22.4"
MAX_ENTRIES = 200_000
SHA256 = re.compile(r"[0-9a-f]{64}")
VERSION = re.compile(r"[0-9]{4}-[0-9]{2}-[0-9]{2}\.[1-9][0-9]{0,2}")


def read_sources(path, release_date):
    sources = {}
    campaigns = {}
    ids = {}
    with path.open(encoding="ascii", newline="") as stream:
        for row in csv.DictReader(stream, delimiter="\t"):
            key, campaign = row["source_key"], row["campaign"]
            number = int(row["catalog_id"])
            report_date = date.fromisoformat(row["report_date"])
            if not key or key in sources or not campaign or not 1 <= number <= 255:
                raise ValueError(f"Invalid or duplicate catalog source {key!r}")
            if report_date > release_date:
                raise ValueError(f"Report date is later than the catalog version for {key}")
            if (row["publisher"], row["license"]) not in {
                ("ESET Research", "BSD-2-Clause"),
                ("Prasad and Kumar", "CC-BY-4.0"),
            }:
                raise ValueError(f"Publisher and license are not approved for the standard catalog: {key}")
            link_fields = ("report_url", "fingerprints_url")
            if not all(row[field].startswith("https://") for field in link_fields):
                raise ValueError(f"Missing evidence links for {key}")
            mapped_id = campaigns.setdefault(campaign, number)
            mapped_campaign = ids.setdefault(number, campaign)
            if mapped_id != number or mapped_campaign != campaign:
                raise ValueError(f"Conflicting binary campaign ID for {key}")
            sources[key] = number
    return sources


def import_droidware(path):
    with path.open("rb") as stream:
        if hashlib.file_digest(stream, "sha256").hexdigest() != DROIDWARE_CHECKSUM:
            raise ValueError("The Droidware CSV does not match the pinned v2 checksum")
    benign = set()
    malware = set()
    with path.open(encoding="utf-8-sig", newline="") as stream:
        for row in csv.DictReader(stream):
            digest = row["Sha256"].strip().lower()
            label = row["Label"].strip()
            if not SHA256.fullmatch(digest):
                continue
            if label == "1":
                malware.add(bytes.fromhex(digest))
            elif label == "0":
                benign.add(bytes.fromhex(digest))
            else:
                raise ValueError("Unexpected Droidware label")
    fingerprints = sorted(malware - benign)
    if len(fingerprints) != DROIDWARE_COUNT:
        raise ValueError("Unexpected number of unambiguous Droidware fingerprints")
    write_atomic(DROIDWARE_HASHES, b"".join(fingerprints))


def read_private_zimperium(path):
    with path.open("rb") as stream:
        if hashlib.file_digest(stream, "sha256").hexdigest() != ZIMPERIUM_CHECKSUM:
            raise ValueError("The Zimperium research export does not match the reviewed snapshot")
    research = json.loads(path.read_text(encoding="utf-8"))
    digests = {
        row["sha256"]
        for row in research["fingerprints"]
        if any(source.startswith("zimperium/") for source in row["source_ids"])
    }
    if len(digests) != 916 or not all(SHA256.fullmatch(digest) for digest in digests):
        raise ValueError("Unexpected Zimperium fingerprint count or format")
    return (bytes.fromhex(digest) for digest in digests)


def build_catalog(private_zimperium=None):
    version, *lines = (SOURCE_DIR / "catalog.tsv").read_text(encoding="ascii").splitlines()
    if not VERSION.fullmatch(version) or not 1 <= len(lines) <= MAX_ENTRIES:
        raise ValueError("Invalid catalog version or fingerprint count")
    sources = read_sources(SOURCE_DIR / "sources.tsv", date.fromisoformat(version[:10]))
    fingerprints = {}
    for line in lines:
        digest, source = line.split("\t")
        if not SHA256.fullmatch(digest) or source not in sources:
            raise ValueError("Invalid fingerprint, duplicate hash, or unreviewed source")
        hash_bytes = bytes.fromhex(digest)
        if hash_bytes in fingerprints:
            raise ValueError("Duplicate fingerprint in the curated catalog")
        fingerprints[hash_bytes] = sources[source]

    with DROIDWARE_HASHES.open("rb") as stream:
        payload = stream.read(DROIDWARE_COUNT * 32 + 1)
    if len(payload) != DROIDWARE_COUNT * 32:
        raise ValueError("Invalid Droidware hash payload length")
    if hashlib.sha256(payload).hexdigest() != DROIDWARE_PROJECTION_CHECKSUM:
        raise ValueError("Droidware hash payload differs from the reviewed extraction")
    previous = b""
    for offset in range(0, len(payload), 32):
        digest = payload[offset:offset + 32]
        if digest <= previous:
            raise ValueError("The Droidware hashes must be unique and sorted")
        fingerprints.setdefault(digest, sources["DROIDWARE_V2"])
        previous = digest

    if private_zimperium:
        version = PRIVATE_VERSION
        for digest in read_private_zimperium(private_zimperium):
            fingerprints.setdefault(digest, ZIMPERIUM_ID)
    if len(fingerprints) > MAX_ENTRIES:
        raise ValueError("The merged catalog exceeds the supported entry limit")

    encoded_version = version.encode("ascii")
    index = bytearray(b"SXAP")
    index.extend((1, len(encoded_version)))
    index.extend(encoded_version)
    index.extend(struct.pack(">I", len(fingerprints)))
    for digest, number in sorted(fingerprints.items()):
        index.extend(digest)
        index.append(number)
    return index, len(fingerprints)


def write_atomic(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory(dir=path.parent) as temporary:
        staged = Path(temporary) / path.name
        staged.write_bytes(data)
        staged.replace(path)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--check", action="store_true", help="Check the existing bundled index")
    mode.add_argument("--import-droidware-csv", type=Path, help="Import the pinned metadata CSV")
    mode.add_argument(
        "--private-zimperium-json",
        type=Path,
        help="Generate the separate private debug catalog using the reviewed Zimperium research export",
    )
    args = parser.parse_args()
    if args.import_droidware_csv:
        import_droidware(args.import_droidware_csv)
    index, count = build_catalog(args.private_zimperium_json)
    target = PRIVATE_TARGET if args.private_zimperium_json else TARGET
    if args.check:
        if not TARGET.is_file() or TARGET.read_bytes() != index:
            parser.error("The bundled APK catalog is stale. Run this script without --check.")
    else:
        write_atomic(target, index)
        if args.private_zimperium_json:
            write_atomic(
                target.with_name("NOTICE-ZIMPERIUM.txt"),
                b"Zimperium zLabs, private defensive evaluation.\n"
                b"2026 campaign APK SHA-256 indicators, pinned source revision:\n"
                b"https://github.com/Zimperium/IOC/tree/dbf8d22255e492fa578934387a75476195ee55a5\n"
                b"The public distribution terms are unconfirmed.\n",
            )
    print(f"{count} fingerprints, {len(index)} bytes in {target.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
