"""Negative integrity-check cases use synthetic bytes, never the network or application data."""

import hashlib
import io
import json
import unittest
import urllib.error
from unittest.mock import patch

import verify_dependency_origins as origins


class OriginVerificationTest(unittest.TestCase):
    def item(self, digest):
        return {"group": "example", "module": "fixture", "version": "1",
                "artifact": "fixture-1.jar", "expected_sha256": [digest]}

    def test_matching_official_sidecar_is_verified(self):
        digest = "a" * 64
        with patch.object(origins.urllib.request, "urlopen", return_value=io.BytesIO(digest.encode())):
            self.assertEqual("verified", origins.verify_artifact(self.item(digest))["status"])

    def test_changed_artifact_is_a_mismatch_not_a_repository_fallback(self):
        with patch.object(origins.urllib.request, "urlopen", return_value=io.BytesIO(b"b" * 64)) as request:
            self.assertEqual("MISMATCH", origins.verify_artifact(self.item("a" * 64))["status"])
            self.assertEqual(1, request.call_count)

    def test_missing_sha256_sidecar_hashes_actual_origin_bytes(self):
        payload = b"synthetic artifact"

        def open_url(request, timeout):
            url = request if isinstance(request, str) else request.full_url
            if url.endswith(".sha256"):
                raise urllib.error.HTTPError(url, 404, "fixture", None, None)
            return io.BytesIO(payload)

        with patch.object(origins.urllib.request, "urlopen", side_effect=open_url):
            self.assertEqual("verified", origins.verify_artifact(
                self.item(hashlib.sha256(payload).hexdigest()))["status"])

    def test_unavailable_origins_never_become_verified(self):
        with patch.object(origins.urllib.request, "urlopen", side_effect=OSError("synthetic")):
            self.assertEqual("unverified", origins.verify_artifact(self.item("a" * 64))["status"])

    def test_matching_one_hash_cannot_bless_an_additional_unreviewed_hash(self):
        item = self.item("a" * 64)
        item["expected_sha256"].append("b" * 64)
        with patch.object(origins.urllib.request, "urlopen", return_value=io.BytesIO(b"a" * 64)):
            self.assertEqual("MISMATCH", origins.verify_artifact(item)["status"])

    def test_download_bound_is_enforced(self):
        with patch.object(origins, "MAX_ARTIFACT_BYTES", 4), \
                patch.object(origins.urllib.request, "urlopen", return_value=io.BytesIO(b"12345")):
            with self.assertRaises(ValueError):
                origins.remote_digest("https://repo.maven.apache.org/synthetic.jar")

    def test_logical_artifact_uses_the_official_module_filename(self):
        item = self.item("a" * 64)
        item["artifact"] = "fixture.aar"

        def open_url(request, timeout):
            request = request if isinstance(request, str) else request.full_url
            if request.endswith(".module"):
                return io.BytesIO(json.dumps({"variants": [{"files": [
                    {"name": "fixture.aar", "url": "fixture-1.aar"}]}]}).encode())
            if request.endswith("fixture-1.aar.sha256"):
                return io.BytesIO(b"a" * 64)
            raise urllib.error.HTTPError(request, 404, "fixture", None, None)

        with patch.object(origins.urllib.request, "urlopen", side_effect=open_url):
            result = origins.verify_artifact(item)
            self.assertEqual("verified", result["status"])
            self.assertTrue(result["origin"].endswith("fixture-1.aar"))

    def test_module_metadata_cannot_redirect_review_to_another_host(self):
        data = {"variants": [{"files": [
            {"name": "fixture-1.jar", "url": "https://untrusted.example/fixture.jar"}]}]}
        with patch.object(origins.urllib.request, "urlopen",
                          return_value=io.BytesIO(json.dumps(data).encode())):
            with self.assertRaises(ValueError):
                origins.published_artifact_url(origins.REPOSITORIES[0], self.item("a" * 64))


if __name__ == "__main__":
    unittest.main()
