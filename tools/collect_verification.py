"""Write portable host evidence without raw tool diagnostics or application content."""

import argparse
import hashlib
import json
from pathlib import Path
import xml.etree.ElementTree as ET


def collect(root: Path) -> dict:
    suites = []
    lint = []
    for module_root in ("app", "core", "feature", "build-logic"):
        for report in (root / module_root).rglob("TEST-*.xml"):
            if "test-results" not in report.parts or report.parent.name not in ("test", "testDebugUnitTest"):
                continue
            suite = ET.parse(report).getroot()
            suites.append({"path": report.relative_to(root).as_posix(),
                           **{key: int(suite.get(key, 0))
                              for key in ("tests", "failures", "errors", "skipped")}})
        for report in (root / module_root).rglob("lint-results-debug.xml"):
            findings = ET.parse(report).getroot().findall("issue")
            lint.append({"path": report.relative_to(root).as_posix(),
                         "issues": len(findings),
                         "errors": sum(i.get("severity") in ("Error", "Fatal") for i in findings),
                         "warnings": sum(i.get("severity") == "Warning" for i in findings),
                         "findings": [{"id": i.get("id"), "severity": i.get("severity"),
                                       "message": i.get("message")} for i in findings]})
    apks = {}
    for variant, filename in (("debug", "app-debug.apk"), ("release", "app-release-unsigned.apk")):
        path = root / "app/build/outputs/apk" / variant / filename
        if path.is_file():
            apks[variant] = hashlib.sha256(path.read_bytes()).hexdigest()
    coverage_path = root / "core/domain/build/reports/jacoco/test/jacocoTestReport.xml"
    coverage = None
    if coverage_path.is_file():
        coverage = {counter.get("type"): {"covered": int(counter.get("covered")),
                                          "missed": int(counter.get("missed"))}
                    for counter in ET.parse(coverage_path).getroot().findall("counter")}
    return {"scope": "Existing local reports; use gate logs to establish execution freshness",
            "tests": {key: sum(s[key] for s in suites)
                      for key in ("tests", "failures", "errors", "skipped")},
            "suites": suites, "lint": lint, "domain_coverage": coverage, "apk_sha256": apks,
            "limits": "Host only. No device, signed-delivery, performance or whole-app coverage claim."}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    report = collect(args.root)
    if not report["suites"] or not report["lint"]:
        raise ValueError("Required host test/lint reports are missing")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(f"Collected {len(report['suites'])} suites and {len(report['lint'])} lint reports")
    return int(any(report["tests"][k] for k in ("failures", "errors")) or
               any(r["errors"] for r in report["lint"]))


if __name__ == "__main__":
    raise SystemExit(main())
