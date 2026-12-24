package org.aetheria.vpn.core.appfilter.domain.repository

import org.aetheria.vpn.core.appfilter.domain.model.InstalledApp

interface InstalledAppsRepository {
    suspend fun list(): List<InstalledApp>
}
