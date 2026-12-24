package org.aetheria.vpn.feature.update.domain.repository

import kotlinx.coroutines.flow.Flow
import org.aetheria.vpn.feature.update.domain.model.AppUpdate
import org.aetheria.vpn.feature.update.domain.model.DownloadEvent

interface UpdateRepository {
    val availableVersion: Flow<String?>
    fun installedVersion(): String
    suspend fun checkForUpdate(): AppUpdate?
    suspend fun fetchUpdate(): AppUpdate?
    fun downloadApk(update: AppUpdate): Flow<DownloadEvent>
    suspend fun skipVersion(versionName: String)
    suspend fun skipsLeft(versionName: String): Int
}
