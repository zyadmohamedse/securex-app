"""Negative probes for release gate failures, using synthetic inputs."""
import copy
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
import xml.etree.ElementTree as ET

from release_privacy_check import ANDROID, PERMISSIONS, accessibility_errors, backup_errors, logging_errors, manifest_errors, schema_errors


class ReleasePrivacyGateTest(unittest.TestCase):
    def manifest(self):
        root = ET.Element("manifest")
        for permission in PERMISSIONS:
            ET.SubElement(root, "uses-permission", {ANDROID + "name": permission})
        app = ET.SubElement(root, "application", {ANDROID + "allowBackup": "false", ANDROID + "debuggable": "false", ANDROID + "usesCleartextTraffic": "false"})
        ET.SubElement(app, "activity", {ANDROID + "name": "com.securex.MainActivity", ANDROID + "exported": "true"})
        ET.SubElement(app, "activity", {ANDROID + "name": "com.securex.applock.AppLockActivity", ANDROID + "exported": "false"})
        ET.SubElement(app, "service", {ANDROID + "name": "com.securex.applock.AppLockService", ANDROID + "exported": "true", ANDROID + "permission": "android.permission.BIND_ACCESSIBILITY_SERVICE"})
        vpn = ET.SubElement(app, "service", {ANDROID + "name": "com.securex.core.data.network.InternetFirewallService", ANDROID + "exported": "true", ANDROID + "permission": "android.permission.BIND_VPN_SERVICE", ANDROID + "foregroundServiceType": "systemExempted"})
        ET.SubElement(vpn, "meta-data", {ANDROID + "name": "android.net.VpnService.SUPPORTS_ALWAYS_ON", ANDROID + "value": "false"})
        receiver = ET.SubElement(app, "receiver", {ANDROID + "name": "com.securex.core.data.network.FirewallBootReceiver", ANDROID + "exported": "false"})
        ET.SubElement(ET.SubElement(receiver, "intent-filter"), "action", {ANDROID + "name": "android.intent.action.BOOT_COMPLETED"})
        return root

    def test_boot_restore_cannot_be_exported_or_receive_other_commands(self):
        root = self.manifest()
        root.find("application/receiver").set(ANDROID + "exported", "true")
        self.assertTrue(manifest_errors(root))
        root = self.manifest()
        root.find("application/receiver/intent-filter/action").set(ANDROID + "name", "synthetic.command")
        self.assertTrue(manifest_errors(root))

    def test_firewall_binding_and_foreground_contract_cannot_be_relaxed(self):
        for field, value in (("permission", ""), ("foregroundServiceType", "dataSync")):
            root = self.manifest()
            root.findall("application/service")[1].set(ANDROID + field, value)
            self.assertTrue(manifest_errors(root))
        root = self.manifest()
        root.find("application/service/meta-data").set(ANDROID + "value", "true")
        self.assertTrue(manifest_errors(root))

    def test_new_sensitive_permission_is_rejected(self):
        root = self.manifest()
        self.assertEqual([], manifest_errors(root))
        ET.SubElement(root, "uses-permission", {ANDROID + "name": "android.permission.ACCESS_FINE_LOCATION"})
        self.assertTrue(manifest_errors(root))

    def test_debug_backup_cleartext_or_extra_export_is_rejected(self):
        original = self.manifest()
        for key in ("allowBackup", "debuggable", "usesCleartextTraffic"):
            root = copy.deepcopy(original)
            root.find("application").set(ANDROID + key, "true")
            self.assertTrue(manifest_errors(root))
        ET.SubElement(original.find("application"), "provider", {ANDROID + "name": "synthetic", ANDROID + "exported": "true"})
        self.assertTrue(manifest_errors(original))

    def test_raw_content_column_and_extra_table_are_rejected(self):
        fields = ("id", "host", "checkedAtMillis", "verdict", "confidence", "engineKind", "engineVersion", "policyVersion")
        schema = {"database": {"entities": [{"tableName": "url_history", "fields": [{"columnName": field} for field in fields]}]}}
        self.assertEqual([], schema_errors(schema))
        schema["database"]["entities"][0]["fields"].append({"columnName": "rawSms"})
        self.assertTrue(schema_errors(schema))
        schema["database"]["entities"].append({"tableName": "inventory", "fields": []})
        self.assertTrue(schema_errors(schema))

    def test_app_lock_cannot_drop_bind_permission_or_export_authentication(self):
        root = self.manifest()
        service = root.find("application/service")
        del service.attrib[ANDROID + "permission"]
        self.assertTrue(manifest_errors(root))

    def test_accessibility_cannot_gain_screen_content_or_gestures(self):
        root = ET.Element("accessibility-service", {ANDROID + "accessibilityEventTypes": "typeWindowStateChanged", ANDROID + "canRetrieveWindowContent": "false", ANDROID + "canPerformGestures": "false", ANDROID + "isAccessibilityTool": "false"})
        self.assertEqual([], accessibility_errors(root))
        for key in ("canRetrieveWindowContent", "canPerformGestures", "isAccessibilityTool"):
            changed = copy.deepcopy(root)
            changed.set(ANDROID + key, "true")
            self.assertTrue(accessibility_errors(changed))
        root = self.manifest()
        activity = root.findall("application/activity")[1]
        activity.set(ANDROID + "exported", "true")
        self.assertTrue(manifest_errors(root))

    def test_backup_missing_transfer_or_domain_is_rejected(self):
        self.assertTrue(backup_errors(ET.fromstring("<data-extraction-rules><cloud-backup/></data-extraction-rules>")))
        self.assertTrue(backup_errors(ET.fromstring('<full-backup-content><exclude domain="database" path="."/></full-backup-content>')))

    def test_benchmark_profileable_flag_cannot_leak_to_release(self):
        root = self.manifest()
        ET.SubElement(root.find("application"), "profileable", {ANDROID + "shell": "true"})
        self.assertTrue(manifest_errors(root))

    def test_default_debuggable_is_false_and_exported_tool_receiver_is_rejected(self):
        root = self.manifest()
        app = root.find("application")
        del app.attrib[ANDROID + "debuggable"]
        self.assertEqual([], manifest_errors(root))
        ET.SubElement(app, "receiver", {ANDROID + "name": "androidx.profileinstaller.ProfileInstallReceiver", ANDROID + "exported": "true", ANDROID + "permission": "android.permission.DUMP"})
        self.assertTrue(manifest_errors(root))


    def test_logging_in_main_and_release_is_reported_but_debug_is_ignored(self):
        with TemporaryDirectory() as directory:
            root = Path(directory)
            paths = [f"core/data/src/{variant}/kotlin/Diagnostics.kt" for variant in ("main", "release", "debug")]
            for path in paths:
                source = root / path
                source.parent.mkdir(parents=True)
                source.write_text('fun diagnostic() { Log.d("Fixture", "synthetic") }', encoding="utf-8")
            self.assertEqual(
                [f"Production logging requires review: {path}" for path in paths[:2]],
                logging_errors(root),
            )


if __name__ == "__main__":
    unittest.main()
