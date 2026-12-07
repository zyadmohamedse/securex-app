"""Fail closed on selected SecureX release invariants; not a penetration test.

Run after assembleRelease. Reports contain paths/check names, never input or source text.
Python standard library only, for local use and CI.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

ANDROID = "{http://schemas.android.com/apk/res/android}"
PERMISSIONS = {
    # ADR-0014: explicit session-only HTTPS test.
    "android.permission.INTERNET",
    "android.permission.CAMERA",
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.USE_BIOMETRIC",
    # ADR-0019: Android Usage Access for user-requested traffic totals.
    "android.permission.PACKAGE_USAGE_STATS",
    # ADR-0015: user-started local VPN with an ongoing notification.
    "android.permission.FOREGROUND_SERVICE",
    "android.permission.FOREGROUND_SERVICE_SYSTEM_EXEMPTED",
    # ADR-0015 owner-requested restoration of explicitly enabled rules after normal boot.
    "android.permission.RECEIVE_BOOT_COMPLETED",
    "com.securex.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
}
TABLES = {
    "health_snapshot": {"id", "checkedAtMillis", "policyVersion"},
    "health_checks": {"checkId", "availability", "outcome", "observation", "number"},
    "health_issues": {"id", "checkId", "severity", "status", "observedAtMillis", "action"},
    "health_events": {"id", "checkId", "change", "assessedAtMillis", "policyVersion"},
    "url_history": {"id", "host", "checkedAtMillis", "verdict", "confidence", "engineKind", "engineVersion", "policyVersion"},
}
BACKUP_DOMAINS = {"root", "file", "database", "sharedpref", "external"}


def manifest_errors(root: ET.Element) -> list[str]:
    errors = []
    permissions = {node.get(ANDROID + "name") for node in root if node.tag.startswith("uses-permission")}
    if permissions != PERMISSIONS:
        errors.append("Release permission allowlist changed")
    app = root.find("application")
    if app is None:
        return errors + ["Release application missing"]
    # Android defaults debuggable to false when omitted. Backup/cleartext require explicit opt-out.
    if app.get(ANDROID + "debuggable", "false") != "false":
        errors.append("Release debuggable must be false")
    for name, expected in {"allowBackup": "false", "usesCleartextTraffic": "false"}.items():
        if app.get(ANDROID + name) != expected:
            errors.append(f"Release {name} must be {expected}")
    if any(node.get(ANDROID + "shell") == "true" for node in app.findall("profileable")):
        errors.append("Production release must not expose benchmark shell profiling")
    exported = []
    for tag in ("activity", "activity-alias", "service", "receiver", "provider"):
        for node in app.findall(tag):
            value = node.get(ANDROID + "exported")
            if value == "true" or (value is None and node.find("intent-filter") is not None):
                exported.append((tag, node.get(ANDROID + "name")))
    if set(exported) != {("activity", "com.securex.MainActivity"), ("service", "com.securex.applock.AppLockService"), ("service", "com.securex.core.data.network.InternetFirewallService")}:
        errors.append("Exported component allowlist changed (ADRs 0013/0015)")
    boot = app.find("receiver[@" + ANDROID + "name='com.securex.core.data.network.FirewallBootReceiver']")
    if boot is None or boot.get(ANDROID + "exported") != "false" or {
        node.get(ANDROID + "name") for node in boot.findall("intent-filter/action")
    } != {"android.intent.action.BOOT_COMPLETED"}:
        errors.append("Firewall restoration receiver must be private and normal-boot-only")
    vpn = app.find("service[@" + ANDROID + "name='com.securex.core.data.network.InternetFirewallService']")
    if vpn is None or vpn.get(ANDROID + "permission") != "android.permission.BIND_VPN_SERVICE":
        errors.append("Local firewall service must require Android VPN binding permission")
    elif vpn.get(ANDROID + "foregroundServiceType") != "systemExempted":
        errors.append("Local firewall must declare its approved foreground type")
    elif not any(node.get(ANDROID + "name") == "android.net.VpnService.SUPPORTS_ALWAYS_ON" and node.get(ANDROID + "value") == "false" for node in vpn.findall("meta-data")):
        errors.append("Local firewall must not claim always-on support")
    lock_service = app.find("service[@" + ANDROID + "name='com.securex.applock.AppLockService']")
    if lock_service is None or lock_service.get(ANDROID + "permission") != "android.permission.BIND_ACCESSIBILITY_SERVICE":
        errors.append("App Lock service must be protected by Android binding permission")
    lock_activity = app.find("activity[@" + ANDROID + "name='com.securex.applock.AppLockActivity']")
    if lock_activity is None or lock_activity.get(ANDROID + "exported") != "false":
        errors.append("App Lock authentication activity must remain private")
    launcher = next((node for node in app.findall("activity") if node.get(ANDROID + "name") == "com.securex.MainActivity"), None)
    if launcher is None:
        errors.append("MainActivity missing")
    else:
        for intent_filter in launcher.findall("intent-filter"):
            actions = {node.get(ANDROID + "name") for node in intent_filter.findall("action")}
            if actions not in ({"android.intent.action.MAIN"}, {"android.intent.action.SEND"}):
                errors.append("Unexpected external action")
            if "android.intent.action.SEND" in actions:
                data = intent_filter.findall("data")
                if len(data) != 1 or data[0].attrib != {ANDROID + "mimeType": "text/plain"}:
                    errors.append("Share intake must accept text/plain only")
    return errors


def schema_errors(schema: dict) -> list[str]:
    errors = []
    entities = schema["database"]["entities"]
    names = {entity["tableName"] for entity in entities}
    if names not in ({"url_history"}, {"health_snapshot", "health_checks", "health_issues", "health_events"}):
        errors.append("Persisted table allowlist changed")
    for entity in entities:
        name = entity["tableName"]
        columns = {field["columnName"] for field in entity["fields"]}
        if columns != TABLES.get(name):
            errors.append(f"Persisted columns changed in {name}")
    return errors


def backup_errors(root: ET.Element) -> list[str]:
    groups = [root] if root.tag == "full-backup-content" else [root.find("cloud-backup"), root.find("device-transfer")]
    for group in groups:
        if group is None or group.findall("include"):
            return ["Backup exclusion group missing or includes data"]
        excluded = {node.get("domain") for node in group.findall("exclude") if node.get("path") == "."}
        if excluded != BACKUP_DOMAINS:
            return ["Backup domain exclusions changed"]
    return []


def accessibility_errors(root: ET.Element) -> list[str]:
    expected = {
        "accessibilityEventTypes": "typeWindowStateChanged",
        "canRetrieveWindowContent": "false",
        "canPerformGestures": "false",
        "isAccessibilityTool": "false",
    }
    errors = []
    if root.tag != "accessibility-service" or any(root.get(ANDROID + k) != v for k, v in expected.items()):
        errors.append("App Lock Accessibility capability allowlist changed")
    if root.get(ANDROID + "accessibilityFlags"):
        errors.append("App Lock must not request additional Accessibility flags")
    return errors


def logging_errors(repository: Path) -> list[str]:
    # Comments can trigger the source gate. Report only paths, never the matching text.
    logging = re.compile(r"\b(?:Log\s*\.\s*[vdiewtf]+\s*\(|println\s*\(|printStackTrace\s*\(|System\.(?:out|err)\.)")
    source_directories = [repository / "app/src"]
    for area in ("core", "feature"):
        source_directories.extend((repository / area).glob("*/src"))
    errors = []
    for directory in source_directories:
        for source_set in ("main", "release"):
            for source in sorted((directory / source_set).rglob("*.kt")):
                if logging.search(source.read_text(encoding="utf-8")):
                    errors.append(f"Production logging requires review: {source.relative_to(repository).as_posix()}")
    return errors


def audit(repository: Path) -> list[str]:
    errors = []
    manifest = repository / "app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml"
    errors.extend(manifest_errors(ET.parse(manifest).getroot()))
    errors.extend(accessibility_errors(ET.parse(repository / "app/src/main/res/xml/app_lock_service.xml").getroot()))
    for name in ("backup_rules.xml", "data_extraction_rules.xml"):
        errors.extend(backup_errors(ET.parse(repository / "app/src/main/res/xml" / name).getroot()))
    for schema in ("com.securex.core.data.health.HealthDatabase/2.json", "com.securex.core.data.history.UrlHistoryDatabase/1.json"):
        errors.extend(schema_errors(json.loads((repository / "core/data/schemas" / schema).read_text(encoding="utf-8"))))
    errors.extend(logging_errors(repository))
    mapping = repository / "app/build/outputs/mapping/release/mapping.txt"
    if not mapping.is_file() or mapping.stat().st_size == 0:
        errors.append("Release shrinking mapping missing")
    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    args = parser.parse_args()
    try:
        errors = audit(args.root)
    except (OSError, ValueError, KeyError, ET.ParseError):
        print("FAIL: required release evidence unreadable; build release and inspect artifacts")
        return 1
    for error in errors:
        print("FAIL: " + error)
    if not errors:
        print("PASS: release manifest, schema allowlists, backup exclusions, logging scan and R8 mapping")
    print("Scope: selected static invariants only; no device, SDK runtime, encryption or MASVS certification claim")
    return int(bool(errors))


if __name__ == "__main__":
    sys.exit(main())
