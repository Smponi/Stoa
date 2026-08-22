package com.smponias.stoa

import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.ui.JBColor
import com.intellij.ui.dsl.builder.Align
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindValue
import com.intellij.ui.dsl.builder.columns
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.builder.selected
import com.intellij.ui.dsl.builder.showValueHint
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import java.awt.BasicStroke
import java.awt.Dimension
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import javax.swing.JComponent
import kotlin.math.roundToInt

/** A calm, native settings page centered on pane sizing instead of implementation details. */
class StoaConfigurable : BoundConfigurable("Stoa") {
  private val settings = StoaSettings.getInstance()
  private val preview = PaneSizingPreview(settings.snapshot())

  override fun createPanel() = panel {
    val state = settings.state

    row {
      cell(preview)
        .align(Align.FILL)
        .resizableColumn()
    }.resizableRow()

    group("Preview") {
      row("Layout:") {
        comboBox(PreviewLayout.entries)
          .bindItem(
            { PreviewLayout.forPaneCount(state.previewPaneCount) },
            { state.previewPaneCount = it?.paneCount ?: PreviewLayout.THREE.paneCount },
          )
          .columns(12)
          .onChanged {
            preview.paneCount = (it.selectedItem as? PreviewLayout)?.paneCount
              ?: PreviewLayout.THREE.paneCount
          }
          .comment("Switch between two, three, and four panes to preview the final proportions.")
      }
    }

    lateinit var enabledControl: com.intellij.ui.dsl.builder.Cell<com.intellij.ui.components.JBCheckBox>

    group("Pane sizing") {
      row {
        enabledControl = checkBox("Resize the pane I’m working in")
          .bindSelected({ state.enabled }, { state.enabled = it })
          .onChanged { preview.resizingEnabled = it.isSelected }
      }

      row("Focused pane:") {
        slider(
          StoaSettings.MIN_PANE_PERCENT,
          StoaSettings.MAX_PANE_PERCENT,
          10,
          50,
        )
          .bindValue({ state.activePanePercent }, { state.activePanePercent = it })
          .showValueHint()
          .applyToComponent {
            addChangeListener {
              preview.activePaneWeight = value / 100f
            }
          }
          .comment("Relative size compared with every other pane. 220% is recommended.")
      }.enabledIf(enabledControl.selected)

      row("Transition:") {
        comboBox(MotionPreset.entries)
          .bindItem(
            { MotionPreset.closestTo(state.animationDurationMs) },
            { state.animationDurationMs = it?.durationMs ?: MotionPreset.SMOOTH.durationMs },
          )
          .columns(16)
          .comment("Smooth keeps navigation clear without making the interface feel delayed.")
      }.enabledIf(enabledControl.selected)
    }

    group("Privacy and performance") {
      row {
        comment(
          "Stoa runs entirely inside the IDE. It does not read file contents, access the " +
            "network, collect telemetry, or start background tasks.",
          72,
        )
      }
    }

    onApply {
      preview.readFrom(settings.snapshot())
      settings.notifyChanged()
    }
    onReset {
      preview.readFrom(settings.snapshot())
    }
  }

  private enum class PreviewLayout(
    val paneCount: Int,
    private val label: String,
  ) {
    TWO(2, "2 panes"),
    THREE(3, "3 panes"),
    FOUR(4, "4 panes");

    override fun toString(): String = label

    companion object {
      fun forPaneCount(paneCount: Int): PreviewLayout = entries.firstOrNull {
        it.paneCount == paneCount
      } ?: THREE
    }
  }

  private enum class MotionPreset(
    val label: String,
    val durationMs: Int,
  ) {
    OFF("Off", 0),
    QUICK("Quick", 100),
    SMOOTH("Smooth", 160),
    GENTLE("Gentle", 240);

    override fun toString(): String = label

    companion object {
      fun closestTo(durationMs: Int): MotionPreset = entries.minBy {
        kotlin.math.abs(it.durationMs - durationMs)
      }
    }
  }

  /**
   * Signature preview: pane proportions are the visual centerpiece. Theme colors and the IDE
   * font keep the page native; a single blue accent identifies the active editor at a glance.
   */
  private class PaneSizingPreview(
    initialSettings: StoaSettings.Snapshot,
  ) : JComponent() {
    var activePaneWeight = initialSettings.activePaneWeight
      set(value) {
        field = value.coerceIn(1f, 3f)
        repaint()
      }

    var paneCount = initialSettings.previewPaneCount
      set(value) {
        field = value.coerceIn(StoaSettings.MIN_PREVIEW_PANES, StoaSettings.MAX_PREVIEW_PANES)
        repaint()
      }

    var resizingEnabled = initialSettings.enabled
      set(value) {
        field = value
        repaint()
      }

    init {
      preferredSize = Dimension(JBUI.scale(560), JBUI.scale(220))
      minimumSize = Dimension(JBUI.scale(360), JBUI.scale(190))
      isOpaque = false
      isFocusable = false
      toolTipText = "Preview the focused pane across two, three, or four editor splits"
    }

    fun readFrom(settings: StoaSettings.Snapshot) {
      activePaneWeight = settings.activePaneWeight
      paneCount = settings.previewPaneCount
      resizingEnabled = settings.enabled
    }

    override fun paintComponent(graphics: Graphics) {
      super.paintComponent(graphics)
      if (width <= 0 || height <= 0) return

      val g = graphics.create() as Graphics2D
      try {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)

        val cardX = JBUI.scale(1)
        val cardY = JBUI.scale(4)
        val cardWidth = width - JBUI.scale(2)
        val cardHeight = height - JBUI.scale(8)
        val cardArc = JBUI.scale(18)

        g.color = CARD_BACKGROUND
        g.fillRoundRect(cardX, cardY, cardWidth, cardHeight, cardArc, cardArc)
        g.color = CARD_BORDER
        g.stroke = BasicStroke(JBUI.scale(1).toFloat())
        g.drawRoundRect(cardX, cardY, cardWidth - 1, cardHeight - 1, cardArc, cardArc)

        val horizontalPadding = JBUI.scale(24)
        g.color = UIUtil.getLabelForeground()
        g.font = UIUtil.getLabelFont().deriveFont(Font.BOLD, JBUI.scaleFontSize(16f).toFloat())
        g.drawString("Space follows focus", horizontalPadding, JBUI.scale(36))

        g.color = UIUtil.getContextHelpForeground()
        g.font = UIUtil.getLabelFont()
        g.drawString(
          "The active editor gets room to breathe; every other pane remains within reach.",
          horizontalPadding,
          JBUI.scale(57),
        )

        val previewX = horizontalPadding
        val previewY = JBUI.scale(78)
        val previewWidth = cardWidth - horizontalPadding * 2
        val previewHeight = cardHeight - previewY - JBUI.scale(18)
        drawEditorSurface(g, previewX, previewY, previewWidth, previewHeight)
      } finally {
        g.dispose()
      }
    }

    private fun drawEditorSurface(
      g: Graphics2D,
      x: Int,
      y: Int,
      width: Int,
      height: Int,
    ) {
      val arc = JBUI.scale(10)
      g.color = EditorColorsManager.getInstance().globalScheme.defaultBackground
      g.fillRoundRect(x, y, width, height, arc, arc)

      val effectiveWeight = if (resizingEnabled) activePaneWeight else 1f
      val fractions = PanePreviewLayout.fractions(paneCount, effectiveWeight)
      var paneX = x
      var consumedFraction = 0f

      fractions.forEachIndexed { index, fraction ->
        consumedFraction += fraction
        val paneEnd = if (index == fractions.lastIndex) {
          x + width
        } else {
          x + (width * consumedFraction).roundToInt()
        }
        val paneWidth = (paneEnd - paneX).coerceAtLeast(1)

        if (index == 0) {
          g.color = ACTIVE_PANE_BACKGROUND
          g.fillRoundRect(
            paneX + JBUI.scale(3),
            y + JBUI.scale(3),
            (paneWidth - JBUI.scale(6)).coerceAtLeast(1),
            (height - JBUI.scale(6)).coerceAtLeast(1),
            JBUI.scale(7),
            JBUI.scale(7),
          )
        }

        drawPaneContent(g, paneX, y, paneWidth, index)

        if (index < fractions.lastIndex) {
          g.color = DIVIDER
          g.fillRect(paneEnd, y, JBUI.scale(1), height)
        }

        paneX = paneEnd
      }
    }

    private fun drawPaneContent(
      g: Graphics2D,
      x: Int,
      y: Int,
      width: Int,
      index: Int,
    ) {
      val focused = index == 0
      val left = x + JBUI.scale(12)

      g.color = if (focused) ACTIVE_TAB_BACKGROUND else TAB_BACKGROUND
      g.fillRect(x, y, width, JBUI.scale(25))

      g.font = UIUtil.getLabelFont().deriveFont(if (focused) Font.BOLD else Font.PLAIN)
      g.color = if (focused) ACTIVE_BLUE else UIUtil.getContextHelpForeground()
      val label = if (focused) "Focused" else "Pane ${index + 1}"
      g.drawString(label, left, y + JBUI.scale(17))

      g.color = if (focused) ACTIVE_CODE_LINE else CODE_LINE
      repeat(3) { lineIndex ->
        val lineWidth = (width * (0.58f - lineIndex * 0.08f)).roundToInt()
          .coerceAtLeast(JBUI.scale(12))
        g.fillRoundRect(
          left,
          y + JBUI.scale(43 + lineIndex * 17),
          lineWidth.coerceAtMost((width - JBUI.scale(24)).coerceAtLeast(1)),
          JBUI.scale(4),
          JBUI.scale(4),
          JBUI.scale(4),
        )
      }
    }

    companion object {
      private val CARD_BACKGROUND = JBColor(0xF2F2F7, 0x2C2C2E)
      private val CARD_BORDER = JBColor(0xD1D1D6, 0x48484A)
      private val TAB_BACKGROUND = JBColor(0xE5E5EA, 0x3A3A3C)
      private val ACTIVE_TAB_BACKGROUND = JBColor(0xE6EDFF, 0x26355C)
      private val ACTIVE_PANE_BACKGROUND = JBColor(0xF3F6FF, 0x202A42)
      private val ACTIVE_BLUE = JBColor(0x2F5BFF, 0x6F91FF)
      private val DIVIDER = JBColor(0xC7C7CC, 0x545458)
      private val CODE_LINE = JBColor(0xAEAEB2, 0x636366)
      private val ACTIVE_CODE_LINE = JBColor(0x8EA6F2, 0x5E76C3)
    }
  }
}
