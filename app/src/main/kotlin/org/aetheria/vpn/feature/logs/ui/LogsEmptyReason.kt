package org.aetheria.vpn.feature.logs.ui

import org.aetheria.vpn.feature.logs.presentation.LogsStore

internal enum class LogsEmptyReason { Filtered, Paused, Idle }

internal fun LogsStore.State.emptyReason(): LogsEmptyReason? = when {
    visibleEntries.isNotEmpty() -> null
    (pausedSnapshot ?: liveEntries).isNotEmpty() -> LogsEmptyReason.Filtered
    isPaused -> LogsEmptyReason.Paused
    else -> LogsEmptyReason.Idle
}
