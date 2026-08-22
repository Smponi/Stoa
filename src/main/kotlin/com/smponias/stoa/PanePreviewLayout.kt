package com.smponias.stoa

/** Shared preview math that mirrors Stoa's equal-weight pane balancing. */
internal object PanePreviewLayout {
  fun fractions(
    paneCount: Int,
    activePaneWeight: Float,
  ): List<Float> {
    val safePaneCount = paneCount.coerceIn(
      StoaSettings.MIN_PREVIEW_PANES,
      StoaSettings.MAX_PREVIEW_PANES,
    )
    val safeWeight = activePaneWeight.coerceIn(1f, 3f)
    val totalWeight = safeWeight + safePaneCount - 1

    return List(safePaneCount) { index ->
      if (index == 0) safeWeight / totalWeight else 1f / totalWeight
    }
  }
}
