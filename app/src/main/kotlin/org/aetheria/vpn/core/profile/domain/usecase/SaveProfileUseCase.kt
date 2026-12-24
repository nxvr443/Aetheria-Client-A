package org.aetheria.vpn.core.profile.domain.usecase

import me.tatarka.inject.annotations.Inject
import org.aetheria.vpn.core.profile.domain.model.Profile
import org.aetheria.vpn.core.profile.domain.repository.ProfileRepository

@Inject
class SaveProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(profile: Profile): Profile {
        val touched = profile.copy(updatedAt = System.currentTimeMillis())
        repository.upsert(touched)
        return touched
    }
}
