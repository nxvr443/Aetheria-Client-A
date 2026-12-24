package org.aetheria.vpn.core.power.di

import me.tatarka.inject.annotations.Provides
import org.aetheria.vpn.core.power.data.PowerReliabilityRepositoryImpl
import org.aetheria.vpn.core.power.domain.repository.PowerReliabilityRepository
import org.aetheria.vpn.di.AppScope

interface PowerModule {

    @AppScope
    @Provides
    fun bindPowerReliabilityRepository(
        impl: PowerReliabilityRepositoryImpl,
    ): PowerReliabilityRepository = impl
}
