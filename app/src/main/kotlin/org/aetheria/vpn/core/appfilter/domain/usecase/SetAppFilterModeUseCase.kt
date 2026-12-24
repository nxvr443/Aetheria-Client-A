package org.aetheria.vpn.core.appfilter.domain.usecase

import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.appfilter.domain.model.AppFilterMode
import org.aetheria.vpn.core.appfilter.domain.repository.AppFilterRepository

@Inject
class SetAppFilterModeUseCase(private val repository: AppFilterRepository) {
    suspend operator fun invoke(mode: AppFilterMode) = repository.setMode(mode)
}
