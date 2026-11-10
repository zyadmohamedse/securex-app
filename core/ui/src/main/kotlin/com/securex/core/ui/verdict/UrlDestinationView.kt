package com.securex.core.ui.verdict

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import com.securex.core.designsystem.component.SecureXCard
import com.securex.core.designsystem.component.SecureXDisclosure
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.model.UrlAnalysisResult
import com.securex.core.ui.R
/** The actual destination is prominent in every flow, including SMS user-info tricks. */
@Composable
fun UrlDestinationView(result: UrlAnalysisResult, modifier: Modifier = Modifier) {
    var expanded by remember(result) { mutableStateOf(false) }
    SecureXCard(modifier) {
        Text(
            stringResource(R.string.ui_destination_host),
            style = MaterialTheme.typography.bodySmall,
            color = SecureXTheme.colors.muted
        )
        Text(
            result.host,
            style = MaterialTheme.typography.headlineSmall.merge(
                TextStyle(textDirection = TextDirection.Ltr)
            ),
            color = SecureXTheme.colors.ink,
            modifier = Modifier.fillMaxWidth()
        )
        SecureXDisclosure(
            stringResource(R.string.ui_submitted_link),
            expanded,
            { expanded = !expanded },
            stringResource(
                if (expanded) R.string.redesign_expanded else R.string.redesign_collapsed
            )
        ) {
            UrlDetail("", result.analyzedUrl)
            if (result.analyticalUrl !=
                result.analyzedUrl
            ) {
                UrlDetail(stringResource(R.string.ui_analytical_link), result.analyticalUrl)
            }
        }
    }
}

@Composable
private fun UrlDetail(label: String, value: String) {
    if (label.isNotEmpty()) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = SecureXTheme.colors.muted
        )
    }
    Text(
        value,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium.merge(
            TextStyle(textDirection = TextDirection.Ltr)
        ),
        color = SecureXTheme.colors.ink
    )
}
