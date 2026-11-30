package se.yverling.wearto.wear.feature.items.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.wear.compose.foundation.rotary.RotaryScrollableBehavior
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs

/**
 * Base speed multiplier applied to crown (rotary) scroll deltas on the items list.
 *
 * Touch scrolling stays at native speed; crown scrolling moves `CROWN_BASE_MULTIPLIER` times
 * faster so that the middle or bottom of a long list can be reached with minimal effort.
 */
internal const val CROWN_BASE_MULTIPLIER = 4.5f

/**
 * Speed multiplier reached when crown events arrive at [CROWN_VELOCITY_THRESHOLD_PX_PER_SEC] or
 * faster, letting a brisk continuous spin traverse the whole list in one or two turns.
 */
internal const val CROWN_MAX_VELOCITY_MULTIPLIER = 10.0f

/**
 * Crown speed in pixels per second at which the multiplier has ramped all the way up to
 * [CROWN_MAX_VELOCITY_MULTIPLIER]. Speeds above the threshold stay clamped at the max multiplier.
 */
internal const val CROWN_VELOCITY_THRESHOLD_PX_PER_SEC = 1800f

/**
 * Gap in milliseconds between crown events above which the next event is treated as the start of
 * a new gesture, resetting the multiplier to [CROWN_BASE_MULTIPLIER].
 */
internal const val CROWN_GESTURE_TIMEOUT_MS = 260L

/**
 * Computes the crown scroll multiplier for a rotary event, ramping linearly from
 * [CROWN_BASE_MULTIPLIER] for a new gesture up to [CROWN_MAX_VELOCITY_MULTIPLIER] as consecutive
 * events arrive faster.
 *
 * A gap greater than [CROWN_GESTURE_TIMEOUT_MS] since the previous event — including the first
 * event of a gesture and zero or non-increasing timestamp deltas — starts a new gesture at the
 * base multiplier without dividing by zero. Speed is derived from the absolute delta so that
 * reversing the crown direction keeps the current velocity and responds immediately in the
 * opposite direction.
 */
internal fun crownScrollMultiplier(
    previousTimestampMs: Long,
    timestampMillis: Long,
    delta: Float,
): Float {
    val dtMs = if (previousTimestampMs > 0L) timestampMillis - previousTimestampMs else -1L

    val speedPxPerSec = if (dtMs in 1..CROWN_GESTURE_TIMEOUT_MS) {
        (abs(delta) / dtMs) * 1000f
    } else {
        0f
    }

    val velocityProgress = (speedPxPerSec / CROWN_VELOCITY_THRESHOLD_PX_PER_SEC).coerceIn(0f, 1f)

    return CROWN_BASE_MULTIPLIER +
        (CROWN_MAX_VELOCITY_MULTIPLIER - CROWN_BASE_MULTIPLIER) * velocityProgress
}

/**
 * A [RotaryScrollableBehavior] that scales crown scroll deltas by a velocity-based multiplier
 * (see [crownScrollMultiplier]) before delegating to the wrapped behavior.
 *
 * Delegating preserves Wear Compose's native rotary fling momentum, edge filtering and rotary
 * haptics. The timestamp, input device id and orientation are forwarded unchanged, and the delta
 * sign is preserved so crown direction reversals respond immediately.
 */
internal class ScalingRotaryScrollableBehavior(
    private val delegate: RotaryScrollableBehavior,
) : RotaryScrollableBehavior {
    private var previousTimestampMs = 0L

    override suspend fun CoroutineScope.performScroll(
        timestampMillis: Long,
        delta: Float,
        inputDeviceId: Int,
        orientation: Orientation,
    ) {
        val multiplier = crownScrollMultiplier(previousTimestampMs, timestampMillis, delta)
        previousTimestampMs = timestampMillis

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
 * crown scroll deltas by a velocity-based multiplier ramping from [CROWN_BASE_MULTIPLIER] up to
 * [CROWN_MAX_VELOCITY_MULTIPLIER] on brisk spins.
 */
@Composable
internal fun rememberCrownScalingScrollBehavior(
    scrollableState: ScrollableState,
): RotaryScrollableBehavior {
    val delegate = RotaryScrollableDefaults.behavior(scrollableState = scrollableState)
    return remember(delegate) { ScalingRotaryScrollableBehavior(delegate) }
}
