package org.aetheria.vpn.core.appfilter.domain.usecase

import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.appfilter.domain.model.InstalledApp
import org.aetheria.vpn.core.appfilter.domain.repository.InstalledAppsRepository

@Inject
class GetInstalledAppsUseCase(private val repository: InstalledAppsRepository) {
    suspend operator fun invoke(): List<InstalledApp> = repository.list()
}
