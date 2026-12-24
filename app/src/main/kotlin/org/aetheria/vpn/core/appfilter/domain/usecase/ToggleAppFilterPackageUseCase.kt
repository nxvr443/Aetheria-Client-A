package org.aetheria.vpn.core.appfilter.domain.usecase

import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.appfilter.domain.repository.AppFilterRepository

@Inject
class ToggleAppFilterPackageUseCase(private val repository: AppFilterRepository) {
    suspend operator fun invoke(pkg: String) = repository.togglePackage(pkg)
}
