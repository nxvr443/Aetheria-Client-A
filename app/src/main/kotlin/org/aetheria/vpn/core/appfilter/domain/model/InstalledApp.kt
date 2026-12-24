package org.aetheria.vpn.core.appfilter.domain.model

data class InstalledApp(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
)
