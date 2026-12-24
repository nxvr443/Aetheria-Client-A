package org.aetheria.vpn.feature.update.domain.usecase

import kotlinx.coroutines.flow.Flow
import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.feature.update.domain.repository.UpdateRepository

@Inject
class ObserveAvailableVersionUseCase(private val repository: UpdateRepository) {
    operator fun invoke(): Flow<String?> = repository.availableVersion
}
