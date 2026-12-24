package org.aetheria.vpn.feature.update.di

import me.tatarka.inject.annotations.Provides
import org.aetheria.vpn.di.AppScope
import org.aetheria.vpn.feature.update.data.ApkInstallerImpl
import org.aetheria.vpn.feature.update.data.UpdateRepositoryImpl
import org.aetheria.vpn.feature.update.domain.repository.UpdateInstaller
import org.aetheria.vpn.feature.update.domain.repository.UpdateRepository

interface UpdateModule {

    @AppScope
    @Provides
    fun bindUpdateRepository(impl: UpdateRepositoryImpl): UpdateRepository = impl

    @Provides
    fun bindUpdateInstaller(impl: ApkInstallerImpl): UpdateInstaller = impl
}
