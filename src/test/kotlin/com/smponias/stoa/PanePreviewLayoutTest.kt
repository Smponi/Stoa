package com.smponias.stoa

import org.junit.Assert.assertEquals
import org.junit.Test

class PanePreviewLayoutTest {
  @Test
  fun `focused pane receives the configured weight with two panes`() {
    assertFractions(
      expected = listOf(0.6875f, 0.3125f),
      actual = PanePreviewLayout.fractions(2, 2.2f),
    )
  }

  @Test
  fun `three pane preview keeps inactive panes equal`() {
    assertFractions(
      expected = listOf(0.52380955f, 0.23809524f, 0.23809524f),
      actual = PanePreviewLayout.fractions(3, 2.2f),
    )
  }

  @Test
  fun `four pane preview keeps inactive panes equal`() {
    assertFractions(
      expected = listOf(0.42307693f, 0.1923077f, 0.1923077f, 0.1923077f),
      actual = PanePreviewLayout.fractions(4, 2.2f),
    )
  }

  private fun assertFractions(
    expected: List<Float>,
    actual: List<Float>,
  ) {
    assertEquals(expected.size, actual.size)
    expected.zip(actual).forEach { (expectedValue, actualValue) ->
      assertEquals(expectedValue, actualValue, 0.0001f)
    }
    assertEquals(1f, actual.sum(), 0.0001f)
  }
}
