package org.aetheria.vpn.core.appfilter.domain.usecase

import kotlinx.coroutines.flow.Flow
import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.appfilter.domain.model.AppFilter
import org.aetheria.vpn.core.appfilter.domain.repository.AppFilterRepository

@Inject
class ObserveAppFilterUseCase(private val repository: AppFilterRepository) {
    operator fun invoke(): Flow<AppFilter> = repository.observe()
}
