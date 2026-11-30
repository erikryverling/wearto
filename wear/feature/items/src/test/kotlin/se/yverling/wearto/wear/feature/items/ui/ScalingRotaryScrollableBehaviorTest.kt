package se.yverling.wearto.wear.feature.items.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.wear.compose.foundation.rotary.RotaryScrollableBehavior
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.plusOrMinus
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
        ScalingRotaryScrollableBehavior(delegate)

    private suspend fun CoroutineScope.scroll(
        behavior: ScalingRotaryScrollableBehavior,
        timestampMillis: Long,
        delta: Float,
        inputDeviceId: Int = 1,
        orientation: Orientation = Orientation.Vertical,
    ) {
        with(behavior) {
            performScroll(
                timestampMillis = timestampMillis,
                delta = delta,
                inputDeviceId = inputDeviceId,
                orientation = orientation,
            )
        }
    }

    @Test
    fun `performScroll should delegate the initial event delta scaled by the base 4_5 multiplier`() =
        runTest {
            val delegate = FakeDelegateBehavior()

            scroll(behaviorWith(delegate), timestampMillis = 1_000L, delta = 10f)

            delegate.events shouldHaveSize 1
            delegate.events.single().delta shouldBe 45f
        }

    @Test
    fun `performScroll should apply the base 4_5 multiplier after a pause longer than the gesture timeout`() =
        runTest {
            val delegate = FakeDelegateBehavior()
            val behavior = behaviorWith(delegate)

            scroll(behavior, timestampMillis = 1_000L, delta = 10f)
            scroll(behavior, timestampMillis = 1_400L, delta = 10f)

            delegate.events shouldHaveSize 2
            delegate.events[0].delta shouldBe 45f
            delegate.events[1].delta shouldBe 45f
        }

    @Test
    fun `performScroll should ramp the multiplier linearly up to the velocity threshold for continuous spins`() =
        runTest {
            val delegate = FakeDelegateBehavior()
            val behavior = behaviorWith(delegate)

            scroll(behavior, timestampMillis = 1_000L, delta = 10f)
            scroll(behavior, timestampMillis = 1_100L, delta = 45f)
            scroll(behavior, timestampMillis = 1_200L, delta = 90f)
            scroll(behavior, timestampMillis = 1_300L, delta = 180f)

            delegate.events[0].delta shouldBe 45f
            // 450 px/s -> velocity progress 0.25 -> 5.875x multiplier
            delegate.events[1].delta shouldBe 264.375f.plusOrMinus(0.01f)
            // 900 px/s -> velocity progress 0.5 -> 7.25x multiplier
            delegate.events[2].delta shouldBe 652.5f.plusOrMinus(0.01f)
            // 1800 px/s -> velocity progress 1 -> 10x multiplier
            delegate.events[3].delta shouldBe 1800f.plusOrMinus(0.01f)
        }

    @Test
    fun `performScroll should clamp the multiplier at 10x for speeds above the velocity threshold`() =
        runTest {
            val delegate = FakeDelegateBehavior()
            val behavior = behaviorWith(delegate)

            scroll(behavior, timestampMillis = 1_000L, delta = 10f)
            scroll(behavior, timestampMillis = 1_100L, delta = 360f)

            delegate.events[0].delta shouldBe 45f
            // 3600 px/s -> velocity progress clamped to 1 -> 10x multiplier
            delegate.events[1].delta shouldBe 3600f
        }

    @Test
    fun `performScroll should respond immediately in the reversed direction`() = runTest {
        val delegate = FakeDelegateBehavior()
        val behavior = behaviorWith(delegate)

        scroll(behavior, timestampMillis = 1_000L, delta = 10f)
        scroll(behavior, timestampMillis = 1_100L, delta = 180f)
        scroll(behavior, timestampMillis = 1_200L, delta = -180f)

        delegate.events[1].delta shouldBe 1800f.plusOrMinus(0.01f)
        delegate.events[2].delta shouldBe (-1800f).plusOrMinus(0.01f)
    }

    @Test
    fun `performScroll should preserve sign for clockwise events`() = runTest {
        val delegate = FakeDelegateBehavior()

        scroll(behaviorWith(delegate), timestampMillis = 1_000L, delta = 8f)

        delegate.events.single().delta shouldBe 36f
    }

    @Test
    fun `performScroll should preserve sign for counter-clockwise events`() = runTest {
        val delegate = FakeDelegateBehavior()

        scroll(behaviorWith(delegate), timestampMillis = 1_000L, delta = -8f)

        delegate.events.single().delta shouldBe -36f
    }

    @Test
    fun `performScroll should treat a zero timestamp delta as a new gesture at the base multiplier`() =
        runTest {
            val delegate = FakeDelegateBehavior()
            val behavior = behaviorWith(delegate)

            scroll(behavior, timestampMillis = 1_000L, delta = 10f)
            scroll(behavior, timestampMillis = 1_000L, delta = 10f)

            delegate.events shouldHaveSize 2
            delegate.events[0].delta shouldBe 45f
            delegate.events[1].delta shouldBe 45f
        }

    @Test
    fun `performScroll should treat non-increasing timestamps as a new gesture at the base multiplier`() =
        runTest {
            val delegate = FakeDelegateBehavior()
            val behavior = behaviorWith(delegate)

            scroll(behavior, timestampMillis = 2_000L, delta = 10f)
            scroll(behavior, timestampMillis = 1_500L, delta = 10f)

            delegate.events shouldHaveSize 2
            delegate.events[0].delta shouldBe 45f
            delegate.events[1].delta shouldBe 45f
        }

    @Test
    fun `performScroll should forward timestamp, input device id and orientation unchanged`() =
        runTest {
            val delegate = FakeDelegateBehavior()

            scroll(
                behaviorWith(delegate),
                timestampMillis = 42_000L,
                delta = 10f,
                inputDeviceId = 7,
            )

            val event = delegate.events.single()
            event.timestampMillis shouldBe 42_000L
            event.inputDeviceId shouldBe 7
            event.orientation shouldBe Orientation.Vertical
        }
}
