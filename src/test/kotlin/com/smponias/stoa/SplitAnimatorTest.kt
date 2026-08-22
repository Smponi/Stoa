package com.smponias.stoa

import com.intellij.openapi.ui.Splitter
import java.awt.BorderLayout
import javax.swing.JPanel
import javax.swing.SwingUtilities
import org.junit.Assert.assertEquals
import org.junit.Test

class SplitAnimatorTest {
  @Test
  fun `zero duration applies a clamped target immediately`() {
    SwingUtilities.invokeAndWait {
      val splitter = Splitter(false).apply {
        firstComponent = JPanel()
        secondComponent = JPanel()
      }
      JPanel(BorderLayout()).add(splitter)
      val animator = SplitAnimator()

      try {
        animator.animate(mapOf(splitter to 2f), 0)
        assertEquals(0.95f, splitter.proportion, 0.0001f)
      } finally {
        animator.dispose()
      }
    }
  }
}
