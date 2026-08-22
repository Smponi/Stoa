package com.smponias.stoa

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.messages.Topic

@Service(Service.Level.APP)
@State(
  name = "StoaSettings",
  storages = [Storage("stoa.xml")],
)
class StoaSettings : SimplePersistentStateComponent<StoaSettings.State>(State()) {
  override fun loadState(state: State) {
    state.activePanePercent = state.activePanePercent.coerceIn(MIN_PANE_PERCENT, MAX_PANE_PERCENT)
    state.animationDurationMs = state.animationDurationMs.coerceIn(0, MAX_ANIMATION_MS)
    state.previewPaneCount = state.previewPaneCount.coerceIn(MIN_PREVIEW_PANES, MAX_PREVIEW_PANES)
    super.loadState(state)
  }

  fun snapshot(): Snapshot = state.run {
    Snapshot(
      enabled = enabled,
      activePaneWeight = activePanePercent.coerceIn(MIN_PANE_PERCENT, MAX_PANE_PERCENT) / 100f,
      animationDurationMs = animationDurationMs.coerceIn(0, MAX_ANIMATION_MS),
      previewPaneCount = previewPaneCount.coerceIn(MIN_PREVIEW_PANES, MAX_PREVIEW_PANES),
    )
  }

  fun notifyChanged() {
    ApplicationManager.getApplication().messageBus
      .syncPublisher(StoaSettingsListener.TOPIC)
      .settingsChanged(snapshot())
  }

  companion object {
    const val MIN_PANE_PERCENT = 100
    const val MAX_PANE_PERCENT = 300
    const val MAX_ANIMATION_MS = 500
    const val MIN_PREVIEW_PANES = 2
    const val MAX_PREVIEW_PANES = 4

    fun getInstance(): StoaSettings =
      ApplicationManager.getApplication().getService(StoaSettings::class.java)
  }

  class State : BaseState() {
    var enabled by property(true)
    var activePanePercent by property(220)
    var animationDurationMs by property(160)
    var previewPaneCount by property(3)
  }

  data class Snapshot(
    val enabled: Boolean,
    val activePaneWeight: Float,
    val animationDurationMs: Int,
    val previewPaneCount: Int,
  )
}

fun interface StoaSettingsListener {
  fun settingsChanged(settings: StoaSettings.Snapshot)

  companion object {
    @JvmField
    val TOPIC = Topic.create(
      "Stoa settings changed",
      StoaSettingsListener::class.java,
    )
  }
}
