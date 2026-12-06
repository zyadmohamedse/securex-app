"""Compare APK fingerprints with public, labeled metadata without opening APKs."""

import argparse
import csv
import hashlib
import io
import json
from pathlib import Path
import re
from urllib.parse import urlsplit
from zipfile import ZipFile


SHA256 = re.compile(r"[0-9a-f]{64}")
V1_CAMPAIGNS = {"SPYLOAN", "PROMPTSPY_REPORT", "PROSPY_TOSPY"}
V1_FINGERPRINT_SET_DIGEST = "be0f25dd19b460aa65db8304b48afb56d3db456f46c19327c5c6f706435a7de7"


def read_catalog(path):
    version, *rows = path.read_text(encoding="ascii").splitlines()
    catalog = {}
    for row in rows:
        fingerprint, campaign = row.split("\t")
        if not SHA256.fullmatch(fingerprint) or fingerprint in catalog:
            raise ValueError("Invalid or duplicate catalog fingerprint")
        catalog[fingerprint] = campaign
    baseline = {key for key, value in catalog.items() if value in V1_CAMPAIGNS}
    baseline_digest = hashlib.sha256("\n".join(sorted(baseline)).encode("ascii")).hexdigest()
    if baseline_digest != V1_FINGERPRINT_SET_DIGEST:
        raise ValueError("Version 1 fingerprints changed. Use the frozen baseline.")
    return version, baseline, set(catalog)


def mh100k_cohorts(path):
    votes_by_hash = {}
    invalid_rows = 0
    with ZipFile(path) as dataset:
        (labels,) = [name for name in dataset.namelist() if name.endswith("/mh_100k_labels.csv")]
        with dataset.open(labels) as source:
            rows = csv.DictReader(io.TextIOWrapper(source, encoding="utf-8-sig", newline=""))
            for row in rows:
                fingerprint = (row.get("SHA256") or "").strip().lower()
                votes = (row.get("vt_detection") or "").strip()
                if not SHA256.fullmatch(fingerprint) or not votes.isascii() or not votes.isdecimal():
                    invalid_rows += 1
                    continue
                votes_by_hash.setdefault(fingerprint, set()).add(int(votes))

    cohorts = {"at_least_four_engine_votes": set(), "zero_engine_votes": set()}
    ambiguous = 0
    for fingerprint, votes in votes_by_hash.items():
        if len(votes) == 1 and min(votes) >= 4:
            cohorts["at_least_four_engine_votes"].add(fingerprint)
        elif votes == {0}:
            cohorts["zero_engine_votes"].add(fingerprint)
        else:
            ambiguous += 1

    return cohorts, {"invalid_rows": invalid_rows, "ambiguous_fingerprints": ambiguous}


def androtruth_cohorts(path):
    cohorts = {"non_eset_reports": set(), "eset_reports": set()}
    with path.open(encoding="utf-8-sig", newline="") as source:
        for row in csv.DictReader(source):
            fingerprint = row["File hash"].strip().lower()
            source_name = row["Source"].strip().casefold()
            report_host = urlsplit(row["Report URL"].strip()).hostname or ""
            if not SHA256.fullmatch(fingerprint) or not source_name or not report_host:
                raise ValueError("AndroTruth row lacks a usable fingerprint or provenance")
            eset = (
                source_name == "eset"
                or report_host == "welivesecurity.com"
                or report_host.endswith(".welivesecurity.com")
                or report_host == "eset.com"
                or report_host.endswith(".eset.com")
            )
            cohorts["eset_reports" if eset else "non_eset_reports"].add(fingerprint)
    # Exclude any cross-published sample from the independent cohort.
    cohorts["non_eset_reports"] -= cohorts["eset_reports"]
    return cohorts


def compare(cohorts, baseline, current):
    return {
        name: {
            "samples": len(hashes),
            "v1_matches": len(hashes & baseline),
            "current_matches": len(hashes & current),
        }
        for name, hashes in cohorts.items()
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("catalog", type=Path, help="SecureX catalog.tsv")
    parser.add_argument("mh100k", type=Path, help="MH-100K v2 from Figshare")
    parser.add_argument("androtruth", type=Path, help="AndroTruth.csv from the authors")
    args = parser.parse_args()

    version, baseline, current = read_catalog(args.catalog)
    mh100k, exclusions = mh100k_cohorts(args.mh100k)
    print(json.dumps({
        "catalog": {"version": version, "v1_fingerprints": len(baseline), "fingerprints": len(current)},
        "mh100k": compare(mh100k, baseline, current),
        "mh100k_excluded": exclusions,
        "androtruth": compare(androtruth_cohorts(args.androtruth), baseline, current),
    }, indent=2))


if __name__ == "__main__":
    main()
