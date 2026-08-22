package com.smponias.stoa

import org.junit.Assert.assertEquals
import org.junit.Test

class StoaSettingsTest {
  @Test
  fun `loaded values are constrained to safe ranges`() {
    val settings = StoaSettings()
    settings.loadState(
      StoaSettings.State().apply {
        activePanePercent = Int.MAX_VALUE
        animationDurationMs = Int.MIN_VALUE
        previewPaneCount = Int.MAX_VALUE
      },
    )

    assertEquals(3f, settings.snapshot().activePaneWeight)
    assertEquals(0, settings.snapshot().animationDurationMs)
    assertEquals(4, settings.snapshot().previewPaneCount)
  }
}
