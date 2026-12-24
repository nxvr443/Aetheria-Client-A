package org.aetheria.vpn.feature.update.domain.usecase

import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.feature.update.domain.model.AppUpdate
import org.aetheria.vpn.feature.update.domain.repository.UpdateRepository

@Inject
class CheckForUpdateUseCase(private val repository: UpdateRepository) {
    suspend operator fun invoke(): AppUpdate? = repository.checkForUpdate()
}
