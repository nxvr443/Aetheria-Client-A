package org.aetheria.vpn.core.vpn.tile.di

import me.tatarka.inject.annotations.Provides
import org.aetheria.vpn.core.vpn.tile.data.QuickSettingsTileRepositoryImpl
import org.aetheria.vpn.core.vpn.tile.domain.repository.QuickSettingsTileRepository
import org.aetheria.vpn.di.AppScope

interface QuickSettingsTileModule {

    @AppScope
    @Provides
    fun bindQuickSettingsTileRepository(
        impl: QuickSettingsTileRepositoryImpl,
    ): QuickSettingsTileRepository = impl
}
