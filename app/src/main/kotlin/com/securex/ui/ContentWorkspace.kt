package com.securex.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.securex.R
import com.securex.core.designsystem.component.SecureXMasthead
import com.securex.core.designsystem.component.SecureXSegment
import com.securex.core.designsystem.component.SecureXSegments
import com.securex.core.designsystem.icon.SecureXIcons

/** App-shell wiring only; independent tools share chrome, not ViewModels or raw content. */
@Composable
internal fun ContentWorkspaceHeader(selected: Int, onSelect: (Int) -> Unit) {
    Column {
        SecureXMasthead(stringResource(R.string.consumer_workspace_title))
        Column(Modifier.padding(horizontal = 20.dp, vertical = 5.dp)) {
            SecureXSegments(
                listOf(
                    SecureXSegment(stringResource(R.string.consumer_link), SecureXIcons.Link),
                    SecureXSegment(stringResource(R.string.consumer_qr), SecureXIcons.Qr),
                    SecureXSegment(stringResource(R.string.consumer_message), SecureXIcons.Message)
                ),
                selected,
                onSelect,
                accentSelection = true
            )
        }
    }
}
