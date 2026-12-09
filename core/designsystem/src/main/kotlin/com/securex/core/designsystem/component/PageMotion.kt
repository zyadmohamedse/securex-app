package com.securex.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private const val PAGE_MILLIS = 240
private const val EXIT_MILLIS = 150
private const val FADE_DELAY_MILLIS = 40

/** The incoming detail moves from the reading end of the current layout. */
@Composable
fun secureXDetailOffset(): Int {
    val distance = with(LocalDensity.current) { 24.dp.roundToPx() }
    return if (LocalLayoutDirection.current == LayoutDirection.Rtl) -distance else distance
}

fun secureXPageEnter(offset: Int): EnterTransition = if (offset == 0) {
    fadeIn(tween(PAGE_MILLIS - FADE_DELAY_MILLIS, FADE_DELAY_MILLIS, LinearOutSlowInEasing))
} else {
    fadeIn(tween(PAGE_MILLIS, easing = LinearOutSlowInEasing)) +
        slideInHorizontally(tween(PAGE_MILLIS, easing = LinearOutSlowInEasing)) { offset }
}

fun secureXPageExit(offset: Int): ExitTransition {
    val fade = fadeOut(tween(EXIT_MILLIS, easing = FastOutLinearInEasing))
    return if (offset == 0) {
        fade
    } else {
        fade +
            slideOutHorizontally(tween(EXIT_MILLIS, easing = FastOutLinearInEasing)) { -offset / 2 }
    }
}

/** In-route pages share the navigation motion without changing their state ownership. */
@Composable
fun <T> SecureXPageTransition(
    page: T,
    label: String,
    depth: (T) -> Int = { 0 },
    contentKey: (T) -> Any? = { it },
    content: @Composable (T) -> Unit
) {
    val distance = secureXDetailOffset()
    AnimatedContent(
        targetState = page,
        modifier = Modifier.clipToBounds(),
        contentKey = contentKey,
        transitionSpec = {
            val offset = distance * depth(targetState).compareTo(depth(initialState))
            (secureXPageEnter(offset) togetherWith secureXPageExit(offset)).using(null)
        },
        label = label
    ) { visiblePage ->
        val outgoing = contentKey(visiblePage) != contentKey(page)
        Box(Modifier.fillMaxSize().whileLeaving(outgoing)) { content(visiblePage) }
    }
}

@Composable
fun SecureXReveal(
    visible: Boolean,
    from: Alignment.Vertical = Alignment.Top,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(
            tween(EXIT_MILLIS),
            expandFrom = from
        ) + fadeIn(tween(EXIT_MILLIS)),
        exit =
            shrinkVertically(tween(EXIT_MILLIS), shrinkTowards = from) + fadeOut(tween(EXIT_MILLIS))
    ) {
        Box(Modifier.whileLeaving(!visible)) { content() }
    }
}

private fun Modifier.whileLeaving(outgoing: Boolean): Modifier = if (outgoing) {
    clearAndSetSemantics { hideFromAccessibility() }.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
    }
} else {
    this
}
