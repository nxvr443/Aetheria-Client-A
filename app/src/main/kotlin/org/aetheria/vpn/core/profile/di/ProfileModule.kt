package org.aetheria.vpn.core.profile.di

import me.tatarka.inject.annotations.Provides
import org.aetheria.vpn.core.profile.data.ProfileRepositoryImpl
import org.aetheria.vpn.core.profile.domain.repository.ProfileRepository
import org.aetheria.vpn.di.AppScope

interface ProfileModule {

    @AppScope
    @Provides
    fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository = impl
}
