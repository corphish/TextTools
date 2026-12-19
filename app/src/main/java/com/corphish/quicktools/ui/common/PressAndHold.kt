package com.corphish.quicktools.ui.common

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Wraps [content] so that pressing and holding it reports a hold, and releasing reports its end.
 * A plain tap passes through to [content] untouched. A hold does not: the release that ends it
 * is consumed, so a button inside does not also count it as a click.
 *
 * The press is watched before [content] sees it, so [content] can be a regular button.
 *
 * @param onHoldStart Called, with a haptic tick, once the press lasts as long as a long press.
 * @param onHoldEnd Called when the hold ends, however it ends (release, cancel or the wrapper
 * leaving the screen).
 * @param modifier Modifier for the wrapper.
 * @param enabled Whether holds are detected; taps always pass through.
 * @param content The wrapped content.
 */
@Composable
fun PressAndHold(
    onHoldStart: () -> Unit,
    onHoldEnd: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val currentOnHoldStart by rememberUpdatedState(onHoldStart)
    val currentOnHoldEnd by rememberUpdatedState(onHoldEnd)
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier.pointerInput(enabled) {
            if (!enabled) return@pointerInput

            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)

                var released = false
                withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                    waitForUpOrCancellation(PointerEventPass.Initial)
                    released = true
                }
                if (released) return@awaitEachGesture

                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                currentOnHoldStart()
                try {
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                } finally {
                    currentOnHoldEnd()
                }
            }
        },
        content = content,
    )
}
