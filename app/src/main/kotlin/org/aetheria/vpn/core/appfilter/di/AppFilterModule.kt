package org.aetheria.vpn.core.appfilter.di

import me.tatarka.inject.annotations.Provides
import org.aetheria.vpn.core.appfilter.data.AppFilterRepositoryImpl
import org.aetheria.vpn.core.appfilter.data.InstalledAppsRepositoryImpl
import org.aetheria.vpn.core.appfilter.domain.repository.AppFilterRepository
import org.aetheria.vpn.core.appfilter.domain.repository.InstalledAppsRepository
import org.aetheria.vpn.di.AppScope

interface AppFilterModule {

    @AppScope
    @Provides
    fun bindAppFilterRepository(impl: AppFilterRepositoryImpl): AppFilterRepository = impl

    @AppScope
    @Provides
    fun bindInstalledAppsRepository(impl: InstalledAppsRepositoryImpl): InstalledAppsRepository =
        impl
}
