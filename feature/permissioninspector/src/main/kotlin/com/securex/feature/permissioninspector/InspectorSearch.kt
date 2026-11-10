package com.securex.feature.permissioninspector

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.securex.core.designsystem.component.SecureXTextField
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.ui.R as UiR

@Composable
internal fun InspectorSearch(query: String, onSearch: (String) -> Unit) {
    var open by remember { mutableStateOf(query.isNotEmpty()) }
    val label = stringResource(R.string.inspector_search)
    val status =
        stringResource(if (open) UiR.string.redesign_expanded else UiR.string.redesign_collapsed)
    val ink = SecureXTheme.colors.blueText
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.inspector_search_heading),
                Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = SecureXTheme.colors.ink
            )
            IconButton(
                onClick = {
                    open = !open
                    if (!open) onSearch("")
                },
                modifier = Modifier.semantics {
                    contentDescription = label
                    stateDescription =
                        status
                }
            ) {
                Canvas(Modifier.size(22.dp)) {
                    drawCircle(
                        ink,
                        size.width * .28f,
                        Offset(size.width * .4f, size.height * .4f),
                        style = Stroke(2.dp.toPx())
                    )
                    drawLine(
                        ink,
                        Offset(size.width * .6f, size.height * .6f),
                        Offset(size.width * .9f, size.height * .9f),
                        2.dp.toPx()
                    )
                }
            }
        }
        if (open) SecureXTextField(query, onSearch, label)
    }
}
