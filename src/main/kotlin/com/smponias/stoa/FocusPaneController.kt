package com.smponias.stoa

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Splitter
import java.awt.Component
import java.awt.KeyboardFocusManager
import java.beans.PropertyChangeListener
import javax.swing.SwingUtilities

/**
 * Project-level coordinator.
 *
 * It deliberately listens to normal Swing focus rather than IdeaVim actions.
 * Therefore IdeaVim <C-w>h / <C-w>l, IntelliJ shortcuts and mouse focus changes
 * all go through exactly the same path.
 */
@Service(Service.Level.PROJECT)
class FocusPaneController(
  private val project: Project,
) : Disposable {
    private val focusManager = KeyboardFocusManager.getCurrentKeyboardFocusManager()

    private val animator = SplitAnimator()

    private val settingsService = StoaSettings.getInstance()
    private var settings = settingsService.snapshot()

    private var started = false

    private var disposed = false

    private var activeEditor: Editor? = null

    private val focusListener = PropertyChangeListener { event ->
      val owner = event.newValue as? Component ?: return@PropertyChangeListener

      // Let Swing finish moving focus before resolving the editor/splitter hierarchy.
      SwingUtilities.invokeLater {
        if (!disposed && !project.isDisposed) handleFocus(owner)
      }
    }

    override fun dispose() {
      disposed = true
      if (started) {
        focusManager.removePropertyChangeListener(
          "permanentFocusOwner",
          focusListener,
        )
      }

      animator.dispose()
    }

    fun start() {
      if (!SwingUtilities.isEventDispatchThread()) {
        SwingUtilities.invokeLater {
          if (!disposed && !project.isDisposed) start()
        }
        return
      }

      if (disposed || project.isDisposed) return
      if (started) return
      started = true
      focusManager.addPropertyChangeListener("permanentFocusOwner", focusListener)
      ApplicationManager.getApplication().messageBus.connect(this).subscribe(
        StoaSettingsListener.TOPIC,
        StoaSettingsListener(::settingsChanged),
      )

      // The plugin can be started while an editor already owns focus. Seed the state
      // immediately instead of requiring the user to change panes once first.
      focusManager.permanentFocusOwner?.let { owner ->
        SwingUtilities.invokeLater {
          if (!disposed && !project.isDisposed) handleFocus(owner)
        }
      }
    }

    private fun handleFocus(focusOwner: Component) {
      if (!settings.enabled) {
        activeEditor = null
        return
      }

      val currentEditor = activeEditor
      if (
        currentEditor != null &&
        !currentEditor.isDisposed &&
        contains(currentEditor.component, focusOwner)
      ) {
        return
      }

      val editors = visibleProjectEditors()
      val editor = editors.firstOrNull { contains(it.component, focusOwner) } ?: return

      activeEditor = editor

      val root = findRootEditorSplitter(editor, editors) ?: return
      val targets = targetProportions(root, editor, editors)

      animator.animate(targets, settings.animationDurationMs)
    }

    private fun settingsChanged(newSettings: StoaSettings.Snapshot) {
      if (!SwingUtilities.isEventDispatchThread()) {
        SwingUtilities.invokeLater {
          if (!disposed && !project.isDisposed) settingsChanged(newSettings)
        }
        return
      }

      settings = newSettings
      activeEditor = null
      if (!newSettings.enabled) animator.cancel()

      focusManager.permanentFocusOwner?.let { owner ->
        SwingUtilities.invokeLater {
          if (!disposed && !project.isDisposed) handleFocus(owner)
        }
      }
    }

    private fun visibleProjectEditors(): List<Editor> =
      EditorFactory.getInstance().allEditors.filter {
        it.project === project && !it.isDisposed && it.component.isShowing
      }

    /**
     * Finds the highest horizontal Splitter whose two branches both contain editors.
     * That gives us the root of the side-by-side editor split tree to rebalance.
     */
    private fun findRootEditorSplitter(
      editor: Editor,
      editors: List<Editor>,
    ): Splitter? {
      var current: Component? = editor.component
      var best: Splitter? = null

      while (current != null) {
        if (
          current is Splitter &&
          !current.isVertical &&
          editorCount(current.firstComponent, editors) > 0 &&
          editorCount(current.secondComponent, editors) > 0
        ) {
          best = current
        }

        current = current.parent
      }

      return best
    }

    /**
     * IntelliJ represents N panes as a tree of binary Splitters. We solve the target
     * proportion for every horizontal splitter by summing editor weights on its left
     * and right branch. This is independent of the exact tree shape IntelliJ created.
     */
    private fun targetProportions(
      root: Splitter,
      active: Editor,
      editors: List<Editor>,
    ): Map<Splitter, Float> {
      val result = linkedMapOf<Splitter, Float>()

      walkSplitters(root) visit@{ splitter ->
        if (splitter.isVertical) return@visit

        val firstEditors = editors.filter {
          contains(splitter.firstComponent, it.component)
        }
        val secondEditors = editors.filter {
          contains(splitter.secondComponent, it.component)
        }

        if (firstEditors.isEmpty() || secondEditors.isEmpty()) return@visit

        val firstWeight = firstEditors
          .sumOf { editorWeight(it, active).toDouble() }
          .toFloat()
        val secondWeight = secondEditors
          .sumOf { editorWeight(it, active).toDouble() }
          .toFloat()

        result[splitter] = firstWeight / (firstWeight + secondWeight)
      }

      return result
    }

    private fun editorWeight(
      editor: Editor,
      active: Editor,
    ): Float = if (editor === active) settings.activePaneWeight else 1f

    private fun editorCount(
      component: Component?,
      editors: List<Editor>,
    ): Int = editors.count { contains(component, it.component) }

    private fun contains(
      ancestor: Component?,
      child: Component?,
    ): Boolean {
      if (ancestor == null || child == null) return false
      return ancestor === child || SwingUtilities.isDescendingFrom(child, ancestor)
    }

    private fun walkSplitters(
      component: Component?,
      visitor: (Splitter) -> Unit,
    ) {
      val splitter = component as? Splitter ?: return
      visitor(splitter)
      walkSplitters(splitter.firstComponent, visitor)
      walkSplitters(splitter.secondComponent, visitor)
    }
}
