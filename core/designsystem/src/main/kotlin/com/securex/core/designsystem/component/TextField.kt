package com.securex.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
/** Standard SecureX text input. Supporting/error text is shown below the field. */
@Composable
fun SecureXTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    textDirection: TextDirection = TextDirection.Content,
    showLabel: Boolean = true,
    leadingIcon: Int? = null
) {
    val colors = SecureXTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showLabel) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = colors.ink
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder?.let { { Text(it) } },
            leadingIcon = leadingIcon?.let { icon ->
                { Icon(painterResource(icon), null, Modifier.size(20.dp), tint = colors.muted) }
            },
            isError = errorText != null,
            supportingText = errorText?.let { { Text(it) } },
            singleLine = singleLine,
            minLines = minLines,
            enabled = enabled,
            shape = SecureXShapes.control,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            textStyle = MaterialTheme.typography.bodyLarge.merge(
                TextStyle(textDirection = textDirection)
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.paper,
                unfocusedContainerColor = colors.paper,
                focusedBorderColor = colors.brand,
                unfocusedBorderColor = colors.line,
                focusedLabelColor = colors.brand,
                cursorColor = colors.brand
            ),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label }
        )
    }
}
