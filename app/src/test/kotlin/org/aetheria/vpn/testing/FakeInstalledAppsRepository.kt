package org.aetheria.vpn.testing

import org.aetheria.vpn.core.appfilter.domain.model.InstalledApp
import org.aetheria.vpn.core.appfilter.domain.repository.InstalledAppsRepository

class FakeInstalledAppsRepository(
    var apps: List<InstalledApp> = emptyList(),
) : InstalledAppsRepository {

    override suspend fun list(): List<InstalledApp> = apps
}
