package se.yverling.wearto.wear.feature.items.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.wear.compose.foundation.rotary.RotaryScrollableBehavior
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import kotlinx.coroutines.CoroutineScope

/**
 * Base speed multiplier applied to crown (rotary) scroll deltas on the items list.
 *
 * Touch scrolling stays at native speed; crown scrolling moves `CROWN_BASE_MULTIPLIER` times
 * faster so that the middle or bottom of a long list can be reached with minimal effort.
 */
internal const val CROWN_BASE_MULTIPLIER = 4.5f

/**
 * A [RotaryScrollableBehavior] that scales crown scroll deltas by [multiplier] before delegating
 * to the wrapped behavior.
 *
 * Delegating preserves Wear Compose's native rotary fling momentum, edge filtering and rotary
 * haptics. The timestamp, input device id and orientation are forwarded unchanged, and the delta
 * sign is preserved so crown direction reversals respond immediately.
 */
internal class ScalingRotaryScrollableBehavior(
    private val delegate: RotaryScrollableBehavior,
    private val multiplier: Float,
) : RotaryScrollableBehavior {
    override suspend fun CoroutineScope.performScroll(
        timestampMillis: Long,
        delta: Float,
        inputDeviceId: Int,
        orientation: Orientation,
    ) {
        with(delegate) {
            performScroll(
                timestampMillis = timestampMillis,
                delta = delta * multiplier,
                inputDeviceId = inputDeviceId,
                orientation = orientation,
            )
        }
    }
}

/**
 * Remembers Wear Compose's default rotary scroll behavior for [scrollableState], wrapped to scale
 * crown scroll deltas by [CROWN_BASE_MULTIPLIER].
 */
@Composable
internal fun rememberCrownScalingScrollBehavior(
    scrollableState: ScrollableState,
): RotaryScrollableBehavior {
    val delegate = RotaryScrollableDefaults.behavior(scrollableState = scrollableState)
    return ScalingRotaryScrollableBehavior(delegate, CROWN_BASE_MULTIPLIER)
}
