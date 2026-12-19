package com.securex.feature.wifianalyzer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.theme.SecureXTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Country silhouette for the observed egress country. Geometry uses a 240 × 160 viewport. */
@Composable
internal fun CountryOutline(code: String, countryName: String) {
    val resources = LocalResources.current
    val outline by produceState<Path?>(null, resources, code) {
        value = null
        value = withContext(Dispatchers.IO) {
            val data = resources.openRawResource(
                R.raw.network_country_outlines
            ).bufferedReader().use {
                it.readText()
            }
            JSONObject(data).optString(code).takeIf { it.isNotEmpty() }?.let {
                PathParser().parsePathString(it).toPath().apply { fillType = PathFillType.EvenOdd }
            }
        }
    }
    val path = outline ?: return
    val colors = SecureXTheme.colors
    val description = stringResource(R.string.country_outline, countryName)
    Canvas(Modifier.fillMaxWidth().height(128.dp).semantics { contentDescription = description }) {
        val factor = minOf(size.width / 240f, size.height / 160f)
        withTransform({
            translate((size.width - 240 * factor) / 2, (size.height - 160 * factor) / 2)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(path, colors.blueText.copy(alpha = .18f))
            drawPath(path, colors.blueText, style = Stroke(width = 1.5.dp.toPx() / factor))
        }
    }
}
