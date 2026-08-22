package com.smponias.stoa

import com.intellij.openapi.Disposable
import com.intellij.openapi.ui.Splitter
import javax.swing.Timer
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val FRAME_MS = 16

/**
 * Animates IntelliJ Splitter proportions on Swing's EDT.
 *
 * Calling animate() while an animation is running retargets from the current
 * proportions, which is important when navigating quickly with IdeaVim.
 */
class SplitAnimator : Disposable {
    private var timer: Timer? = null

    override fun dispose() {
      cancel()
    }

    fun cancel() {
      timer?.stop()
      timer = null
    }

    fun animate(
      targets: Map<Splitter, Float>,
      animationDurationMs: Int,
    ) {
      cancel()

      val safeDurationMs = animationDurationMs.coerceIn(0, MAX_ANIMATION_MS)

      if (safeDurationMs == 0) {
        targets.forEach { (splitter, target) ->
          splitter.proportion = target.coerceIn(0.05f, 0.95f)
        }
        return
      }

      val transitions = targets.map { (splitter, target) ->
        Transition(
          splitter = splitter,
          from = splitter.proportion,
          to = target.coerceIn(0.05f, 0.95f),
        )
      }.filter { abs(it.from - it.to) > MIN_PROPORTION_DELTA }

      if (transitions.isEmpty()) return

      val startedAt = System.nanoTime()

      timer = Timer(FRAME_MS) {
        val elapsedMs = (System.nanoTime() - startedAt) / 1_000_000.0
        val t = min(1.0, max(0.0, elapsedMs / safeDurationMs))
        val eased = easeOutCubic(t).toFloat()

        transitions.forEach { transition ->
          if (transition.splitter.parent != null) {
            transition.splitter.proportion = lerp(
              transition.from,
              transition.to,
              eased,
            )
          }
        }

        if (t >= 1.0) {
          timer?.stop()
          timer = null
        }
      }.apply {
        isCoalesce = true
        start()
      }
    }

    private fun lerp(
      from: Float,
      to: Float,
      t: Float,
    ): Float = from + (to - from) * t

    private fun easeOutCubic(t: Double): Double {
      val x = 1.0 - t
      return 1.0 - x * x * x
    }

    private data class Transition(
      val splitter: Splitter,
      val from: Float,
      val to: Float,
    )

    companion object {
      private const val MAX_ANIMATION_MS = 500
      private const val MIN_PROPORTION_DELTA = 0.001f
    }
}
