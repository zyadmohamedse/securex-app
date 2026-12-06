package com.securex.core.data.apk

import com.securex.core.domain.apk.ApkMalwareCatalog
import com.securex.core.model.apk.ApkMalwareCampaign
import com.securex.core.model.apk.ApkMalwareCheck
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApkFingerprintTest {
    @Test
    fun hashesTheWholeCopyIncludingBytesAfterTheFirstBuffer() = runTest {
        val bytes = ByteArray(20_000) { (it % 251).toByte() }
        val target = ByteArrayOutputStream()
        val fingerprint = copyApkAndFingerprint(bytes.inputStream(), target, bytes.size.toLong())
        assertArrayEquals(bytes, target.toByteArray())
        assertEquals(
            "93a6015a3874a774dd59fdd5db19414b301525381eb5ddcc265cdcc68bb9d350",
            fingerprint
        )
    }

    @Test
    fun sizeLimitDoesNotReturnAPartialDigest() = runTest {
        val target = ByteArrayOutputStream()
        assertNull(copyApkAndFingerprint("abcdef".byteInputStream(), target, maxBytes = 5))
        assertEquals(0, target.size())
    }

    @Test(expected = CancellationException::class)
    fun propagatesProviderCancellation() = runTest {
        copyApkAndFingerprint(
            object : InputStream() {
                override fun read(): Int = throw CancellationException()
            },
            ByteArrayOutputStream(),
            maxBytes = 8
        )
        Unit
    }

    @Test(expected = IOException::class)
    fun propagatesReadFailureWithoutProducingADigest() = runTest {
        val input = object : InputStream() {
            override fun read(): Int = throw IOException()
        }
        copyApkAndFingerprint(input, ByteArrayOutputStream(), maxBytes = 8)
        Unit
    }

    @Test
    fun bundledCatalogMatchesEveryReviewedSourceAndReportsItsRealSize() {
        val catalog = checkNotNull(
            File("src/main/assets/apk_malware/catalog.bin").inputStream()
                .use(ApkMalwareCatalog::read)
        )
        val sourceDirectory = File("src/main/apk-catalog")
        val sourceCampaigns = sourceDirectory.resolve("sources.tsv").readLines()
            .drop(1).associate { line ->
                val (key, name, catalogId) = line.split('\t')
                val campaign = ApkMalwareCampaign.valueOf(name)
                assertEquals(catalogId.toInt(), campaign.catalogId)
                key to campaign
            }
        val lines = sourceDirectory.resolve("catalog.tsv").readLines()
        val version = lines.first()
        val entries = lines.drop(1)
        assertEquals(85, entries.size)
        assertEquals(3, entries.count { it.endsWith("\tNGATE_2026") })
        assertEquals(14, entries.count { it.endsWith("\tNGATE_SPANISH_2026") })
        assertEquals(1, entries.count { it.endsWith("\tGHOSTCHAT") })
        entries.forEach { line ->
            val (hash, sourceKey) = line.split('\t')
            assertEquals(
                ApkMalwareCheck.KnownMatch(
                    campaign = sourceCampaigns.getValue(sourceKey),
                    version = version
                ),
                catalog.check(hash)
            )
        }
        val droidware = sourceDirectory.resolve("droidware-v2.sha256.bin").readBytes()
        assertEquals(124_685 * 32, droidware.size)
        for (hash in listOf(droidware.take(32), droidware.takeLast(32))) {
            assertEquals(
                ApkMalwareCheck.KnownMatch(
                    campaign = ApkMalwareCampaign.DROIDWARE_V2,
                    version = version
                ),
                catalog.check(hash.toByteArray().toHexString())
            )
        }
        assertEquals(
            ApkMalwareCheck.NoKnownMatch(referenceCount = 124_770, version = version),
            catalog.check("0".repeat(64))
        )
    }
}
