package com.securex.core.data.health

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class InspectionLabelBoundaryTest {
    private suspend fun inspect(label: String): String? {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = shadowOf(context.packageManager)
        val name = "example.label"
        manager.installPackage(
            PackageInfo().apply {
                packageName = name
                applicationInfo = ApplicationInfo().apply {
                    packageName = name
                    nonLocalizedLabel = label
                }
            }
        )
        manager.addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            ResolveInfo().apply { activityInfo = ActivityInfo().apply { packageName = name } }
        )
        return AndroidAppInspector(context, AndroidSpecialAccessReader(context)).inspect()
            .apps.single().displayName
    }

    @Test fun blankLabelFallsBackToThePackageIdentity() = runBlocking {
        assertNull(inspect(" \t\n "))
    }

    @Test fun invisibleLabelFallsBackToThePackageIdentity() = runBlocking {
        assertNull(inspect("\u200C\u200D\uFE0F"))
    }

    @Test fun directionalOverridesAndLineBreaksCannotForgeLabelPresentation() = runBlocking {
        assertEquals("Trusted Reader", inspect("\u202ETrusted\u202C\nReader\u2066"))
    }

    @Test fun truncationDoesNotSplitASupplementaryCharacter() = runBlocking {
        val label = inspect("a".repeat(119) + "\uD83D\uDE00")!!
        assertFalse(label.last().isHighSurrogate())
        assertEquals(119, label.length)
    }

    @Test fun arabicLettersAndJoiningControlsArePreserved() = runBlocking {
        val label = "قارئ\u200D المستندات"
        assertEquals(label, inspect(label))
    }
}
