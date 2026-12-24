package org.aetheria.vpn.core.profile.domain.usecase

import kotlinx.coroutines.flow.Flow
import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.profile.domain.model.Profile
import org.aetheria.vpn.core.profile.domain.repository.ProfileRepository

@Inject
class GetProfilesUseCase(private val repository: ProfileRepository) {
    operator fun invoke(): Flow<List<Profile>> = repository.observeAll()
}
