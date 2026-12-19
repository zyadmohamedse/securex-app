package com.securex.feature.applock

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.password
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.securex.core.designsystem.component.secureXNumber
import com.securex.core.designsystem.icon.SecureXIcons
import com.securex.core.designsystem.theme.SecureXShapes
import com.securex.core.designsystem.theme.SecureXTheme
import com.securex.core.domain.applock.LockMethod

@Composable
internal fun LockSecretInput(
    state: AppLockUiState,
    onDigit: (Int) -> Unit,
    onErase: () -> Unit,
    onNode: (Int) -> Unit,
    onClear: () -> Unit,
    onComplete: () -> Unit = {}
) {
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides
            androidx.compose.ui.unit.LayoutDirection.Ltr
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { LockSecretInputContent(state, onDigit, onErase, onNode, onClear, onComplete) }
    }
}

@Composable
private fun LockSecretInputContent(
    state: AppLockUiState,
    onDigit: (Int) -> Unit,
    onErase: () -> Unit,
    onNode: (Int) -> Unit,
    onClear: () -> Unit,
    onComplete: () -> Unit = {}
) {
    val colors = SecureXTheme.colors
    val keyTile = colors.paper
    val keyColors = androidx.compose.material3.ButtonDefaults.textButtonColors(
        contentColor = colors.ink,
        disabledContentColor = colors.muted
    )
    val entered = stringResource(R.string.lock_entered, state.digits)
    if (state.method == LockMethod.PIN) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp).semantics {
                password()
                contentDescription = entered
            },
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(6) { index ->
                Box(
                    Modifier.padding(7.dp).size(12.dp).then(
                        if (index < state.digits) {
                            Modifier.background(colors.blueText, CircleShape)
                        } else {
                            Modifier.border(1.dp, colors.muted, CircleShape)
                        }
                    )
                )
            }
        }
        Column(
            Modifier.widthIn(max = 350.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (row in listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    row.forEach { digit ->
                        TextButton(
                            colors = keyColors,
                            onClick = { onDigit(digit) },
                            enabled = state.credentialInputEnabled,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                .background(keyTile, SecureXShapes.control)
                                .border(1.dp, colors.line, SecureXShapes.control)
                        ) {
                            Text(
                                secureXNumber(digit),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 22.sp
                                )
                            )
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    colors = keyColors,
                    onClick = onClear,
                    enabled = state.credentialInputEnabled,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        .background(keyTile, SecureXShapes.control)
                        .border(1.dp, colors.line, SecureXShapes.control)
                ) {
                    Text(stringResource(R.string.lock_clear))
                }
                TextButton(
                    colors = keyColors,
                    onClick = {
                        onDigit(0)
                    },
                    enabled = state.credentialInputEnabled,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        .background(keyTile, SecureXShapes.control)
                        .border(1.dp, colors.line, SecureXShapes.control)
                ) {
                    Text(
                        secureXNumber(0),
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp)
                    )
                }
                IconButton(
                    onClick = onErase,
                    enabled = state.credentialInputEnabled,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        .background(keyTile, SecureXShapes.control)
                        .border(1.dp, colors.line, SecureXShapes.control)
                ) {
                    Icon(
                        painterResource(SecureXIcons.ArrowBack),
                        stringResource(R.string.lock_erase)
                    )
                }
            }
        }
    } else {
        PatternInput(state.nodes, state.credentialInputEnabled, onNode, onComplete)
        TextButton(onClick = onClear, enabled = state.credentialInputEnabled) {
            Text(stringResource(R.string.lock_clear))
        }
    }
}

/** Drag completion submits; sequential accessibility node entry has a semantic finish action. */
@Composable
internal fun PatternInput(
    nodes: List<Int>,
    enabled: Boolean,
    onNode: (Int) -> Unit,
    onComplete: () -> Unit = {}
) {
    val finishLabel = stringResource(R.string.lock_finish_pattern)
    val latestComplete by rememberUpdatedState(onComplete)
    val latestNode by rememberUpdatedState(onNode)
    val latestNodes by rememberUpdatedState(nodes)
    var cursor by remember { mutableStateOf<Offset?>(null) }
    val ink = SecureXTheme.colors.ink
    val line = SecureXTheme.colors.muted
    val gold = SecureXTheme.colors.goldText
    Box(
        Modifier.widthIn(
            max = 240.dp
        ).fillMaxWidth().aspectRatio(
            1f
        ).background(SecureXTheme.colors.paper, SecureXShapes.card).clipToBounds()
            .testTag("lock-pattern-input")
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(finishLabel) {
                        if (enabled) latestComplete()
                        enabled
                    }
                )
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down =
                        awaitFirstDown(requireUnconsumed = true, pass = PointerEventPass.Initial)
                    val visited = latestNodes.toMutableSet()
                    fun hit(from: Offset, to: Offset) {
                        patternSegmentHits(from, to, size.width.toFloat(), size.height.toFloat())
                            .forEach { node -> if (visited.add(node)) latestNode(node) }
                    }
                    var previous = down.position
                    var dragged = false
                    var released = false
                    hit(previous, previous)
                    cursor = previous
                    down.consume()
                    try {
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.isConsumed) break
                            for (sample in change.historical) {
                                hit(previous, sample.position)
                                previous = sample.position
                            }
                            hit(previous, change.position)
                            previous = change.position
                            cursor = previous
                            dragged = dragged ||
                                (previous - down.position).getDistance() >
                                viewConfiguration.touchSlop
                            change.consume()
                            val pressed = change.pressed
                            released = !pressed
                        } while (pressed)
                        if (dragged && released) latestComplete()
                    } finally {
                        cursor = null
                    }
                }
            }
    ) {
        Canvas(Modifier.matchParentSize()) {
            fun center(node: Int) = Offset(
                ((node - 1) % 3 + .5f) * size.width / 3f,
                ((node - 1) / 3 + .5f) * size.height / 3f
            )
            nodes.zipWithNext().forEach { (from, to) ->
                drawLine(gold, center(from), center(to), 4.dp.toPx(), cap = StrokeCap.Round)
            }
            val tip = cursor
            val last = nodes.lastOrNull()
            if (tip != null && last != null) {
                drawLine(gold, center(last), tip, 4.dp.toPx(), cap = StrokeCap.Round)
            }
            for (node in 1..9) {
                drawCircle(
                    if (node in
                        nodes
                    ) {
                        gold.copy(alpha = .18f)
                    } else {
                        line.copy(alpha = .09f)
                    },
                    19.dp.toPx(),
                    center(node)
                )
                drawCircle(
                    if (node in nodes) ink else line,
                    7.dp.toPx(),
                    center(node)
                )
            }
        }
        Column(Modifier.matchParentSize()) {
            for (row in 0..2) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    for (column in 0..2) {
                        val node = row * 3 + column + 1
                        val selected = node in nodes
                        val nodeLabel = stringResource(R.string.lock_node, node)
                        val status =
                            stringResource(
                                if (selected) R.string.lock_selected else R.string.lock_not_selected
                            )
                        Box(
                            Modifier.weight(1f).heightIn(min = 48.dp).aspectRatio(1f)
                                .clickable(enabled = enabled, role = Role.Button) {
                                    latestNode(node)
                                }
                                .semantics {
                                    stateDescription = status
                                    contentDescription = nodeLabel
                                }
                        )
                    }
                }
            }
        }
    }
}
