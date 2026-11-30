package se.yverling.wearto.wear.feature.items.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.wear.compose.foundation.rotary.RotaryScrollableBehavior
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

private class FakeDelegateBehavior : RotaryScrollableBehavior {
    data class ScrollEvent(
        val timestampMillis: Long,
        val delta: Float,
        val inputDeviceId: Int,
        val orientation: Orientation,
    )

    val events = mutableListOf<ScrollEvent>()

    override suspend fun CoroutineScope.performScroll(
        timestampMillis: Long,
        delta: Float,
        inputDeviceId: Int,
        orientation: Orientation,
    ) {
        events += ScrollEvent(timestampMillis, delta, inputDeviceId, orientation)
    }
}

private class ScalingRotaryScrollableBehaviorTest {
    private fun behaviorWith(delegate: FakeDelegateBehavior) =
        ScalingRotaryScrollableBehavior(delegate, CROWN_BASE_MULTIPLIER)

    @Test
    fun `performScroll should delegate delta scaled by the base 4_5 multiplier`() = runTest {
        val delegate = FakeDelegateBehavior()

        with(behaviorWith(delegate)) {
            performScroll(
                timestampMillis = 1_000L,
                delta = 10f,
                inputDeviceId = 1,
                orientation = Orientation.Vertical,
            )
        }

        delegate.events shouldHaveSize 1
        delegate.events.single().delta shouldBe 45f
    }

    @Test
    fun `performScroll should preserve sign for clockwise events`() = runTest {
        val delegate = FakeDelegateBehavior()

        with(behaviorWith(delegate)) {
            performScroll(
                timestampMillis = 1_000L,
                delta = 8f,
                inputDeviceId = 1,
                orientation = Orientation.Vertical,
            )
        }

        delegate.events.single().delta shouldBe 36f
    }

    @Test
    fun `performScroll should preserve sign for counter-clockwise events`() = runTest {
        val delegate = FakeDelegateBehavior()

        with(behaviorWith(delegate)) {
            performScroll(
                timestampMillis = 1_000L,
                delta = -8f,
                inputDeviceId = 1,
                orientation = Orientation.Vertical,
            )
        }

        delegate.events.single().delta shouldBe -36f
    }

    @Test
    fun `performScroll should forward timestamp, input device id and orientation unchanged`() =
        runTest {
            val delegate = FakeDelegateBehavior()

            with(behaviorWith(delegate)) {
                performScroll(
                    timestampMillis = 42_000L,
                    delta = 10f,
                    inputDeviceId = 7,
                    orientation = Orientation.Vertical,
                )
            }

            val event = delegate.events.single()
            event.timestampMillis shouldBe 42_000L
            event.inputDeviceId shouldBe 7
            event.orientation shouldBe Orientation.Vertical
        }
}
