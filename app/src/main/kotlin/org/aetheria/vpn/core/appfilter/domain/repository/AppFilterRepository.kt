package org.aetheria.vpn.core.appfilter.domain.repository

import kotlinx.coroutines.flow.Flow
import org.aetheria.vpn.core.appfilter.domain.model.AppFilter
import org.aetheria.vpn.core.appfilter.domain.model.AppFilterMode

interface AppFilterRepository {
    fun observe(): Flow<AppFilter>
    suspend fun get(): AppFilter
    suspend fun setMode(mode: AppFilterMode)
    suspend fun setPackages(packages: Set<String>)
    suspend fun togglePackage(pkg: String)
}
