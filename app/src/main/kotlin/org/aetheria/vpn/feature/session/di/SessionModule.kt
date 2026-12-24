package org.aetheria.vpn.feature.session.di

import me.tatarka.inject.annotations.Provides
import org.aetheria.vpn.di.AppScope
import org.aetheria.vpn.feature.session.data.SessionInfoRepositoryImpl
import org.aetheria.vpn.feature.session.domain.repository.SessionInfoRepository

interface SessionModule {

    @AppScope
    @Provides
    fun bindSessionInfoRepository(impl: SessionInfoRepositoryImpl): SessionInfoRepository = impl
}
