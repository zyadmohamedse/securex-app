package com.securex

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Captures only debug fixtures. Never dumps the real app, keyboard, camera or notifications. */
@RunWith(AndroidJUnit4::class)
class UiAuditCaptureTest {
    private val mode = InstrumentationRegistry.getArguments().getString("auditConfig") ?: "ar-light"
    private val scenario = ActivityScenarioRule<UiAuditActivity>(
        Intent(
            InstrumentationRegistry.getInstrumentation().targetContext,
            UiAuditActivity::class.java
        )
            .putExtra("auditConfig", mode)
    )

    @get:Rule
    val compose = AndroidComposeTestRule(activityRule = scenario, activityProvider = { rule ->
        var activity: UiAuditActivity? = null
        rule.scenario.onActivity { activity = it }
        checkNotNull(activity)
    })

    @Test
    fun captureScreensAndVisibleElementBounds() {
        val directory = File(compose.activity.getExternalFilesDir(null), "ui-audit/$mode")
        check(directory.mkdirs() || directory.isDirectory)
        val requested = InstrumentationRegistry.getArguments().getString("auditScreens")
        val screens = requested?.split(',') ?: UiAuditActivity.screens
        for (name in screens) {
            scenario.scenario.onActivity { it.show(name) }
            compose.waitForIdle()
            if (name == "device-populated") {
                val label = compose.activity.createConfigurationContext(
                    Configuration(compose.activity.resources.configuration).apply {
                        setLocale(Locale.forLanguageTag(mode.substringBefore('-')))
                    }
                ).getString(com.securex.feature.analyze.R.string.device_protection)
                compose.onAllNodesWithText(label)[0].performScrollTo().performClick()
                compose.waitForIdle()
            }
            var page = 0
            while (page < 20) {
                save(directory, name, page)
                if (name == "data-confirm") break
                val scroll =
                    roots().flatMap(::descendants)
                        .firstOrNull {
                            it.config.contains(SemanticsActions.ScrollBy) &&
                                it.config.contains(SemanticsProperties.VerticalScrollAxisRange)
                        }
                        ?: break
                val range = scroll.config[SemanticsProperties.VerticalScrollAxisRange]
                val before = range.value()
                if (before >= range.maxValue()) break
                compose.runOnIdle {
                    scroll.config[SemanticsActions.ScrollBy].action?.invoke(
                        0f,
                        scroll.boundsInRoot.height * 0.7f
                    )
                }
                compose.waitForIdle()
                if (range.value() <= before) break
                page++
            }
            // A bounded catalogue must disclose truncation rather than silently claim completeness.
            assertTrue("Screen exceeded 20 capture viewports: $name", page < 20)
            if (name.endsWith("result")) {
                val configuration = Configuration(compose.activity.resources.configuration).apply {
                    setLocale(Locale.forLanguageTag(mode.substringBefore('-')))
                }
                val context = compose.activity.createConfigurationContext(configuration)
                for (id in listOf(
                    com.securex.core.ui.R.string.ui_show_evidence,
                    com.securex.core.ui.R.string.ui_show_technical
                )) {
                    val label = context.getString(id)
                    repeat(5) { index ->
                        val matches = compose.onAllNodesWithText(label)
                        if (matches.fetchSemanticsNodes().isNotEmpty()) {
                            matches[0].performScrollTo().performClick()
                            compose.waitForIdle()
                            save(directory, "$name-expanded-$id", index)
                        }
                    }
                }
            }
        }
    }

    private fun roots() = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()

    private fun save(directory: File, name: String, page: Int) {
        for (index in roots().indices) saveRoot(directory, name, page, index)
    }

    private fun saveRoot(directory: File, name: String, page: Int, index: Int) {
        val stem = "$name-${page.toString().padStart(2, '0')}-root$index"
        val image = compose.onAllNodes(isRoot())[index].captureToImage().asAndroidBitmap()
        File(directory, "$stem.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        val nodes = JSONArray()
        for (node in descendants(roots()[index])) {
            val bounds = node.boundsInRoot
            if (bounds.width <= 0 || bounds.height <= 0) continue
            val windowBounds = node.boundsInWindow
            val config = node.config
            nodes.put(
                JSONObject().apply {
                    put(
                        "boundsInWindowPx",
                        JSONArray(
                            listOf(
                                windowBounds.left,
                                windowBounds.top,
                                windowBounds.right,
                                windowBounds.bottom
                            )
                        )
                    )
                    put(
                        "boundsPx",
                        JSONArray(listOf(bounds.left, bounds.top, bounds.right, bounds.bottom))
                    )
                    put(
                        "text",
                        config.getOrElseNullable(SemanticsProperties.Text) {
                            null
                        }?.joinToString(" ") { it.text }
                    )
                    put(
                        "description",
                        config.getOrElseNullable(SemanticsProperties.ContentDescription) {
                            null
                        }?.joinToString(" ")
                    )
                    put(
                        "role",
                        config.getOrElseNullable(SemanticsProperties.Role) {
                            null
                        }?.toString()
                    )
                    put("selected", config.getOrElseNullable(SemanticsProperties.Selected) { null })
                    put(
                        "toggleState",
                        config.getOrElseNullable(SemanticsProperties.ToggleableState) {
                            null
                        }?.toString()
                    )
                    put("disabled", config.contains(SemanticsProperties.Disabled))
                    put("clickable", config.contains(SemanticsActions.OnClick))
                }
            )
        }
        File(directory, "$stem.json").writeText(
            JSONObject().apply {
                put("screen", name)
                put("configuration", mode)
                put("page", page)
                put("fixture", true)
                put("widthPx", image.width)
                put("heightPx", image.height)
                put("nodes", nodes)
            }.toString(2)
        )
    }

    private fun descendants(node: SemanticsNode): List<SemanticsNode> =
        listOf(node) + node.children.flatMap(::descendants)
}
