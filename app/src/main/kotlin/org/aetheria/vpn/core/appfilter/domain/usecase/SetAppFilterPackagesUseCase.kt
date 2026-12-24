package org.aetheria.vpn.core.appfilter.domain.usecase

import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.appfilter.domain.repository.AppFilterRepository

@Inject
class SetAppFilterPackagesUseCase(private val repository: AppFilterRepository) {
    suspend operator fun invoke(packages: Set<String>) = repository.setPackages(packages)
}
