package org.aetheria.vpn.core.power.domain.repository

import kotlinx.coroutines.flow.Flow
import org.aetheria.vpn.core.power.domain.model.AlwaysOnVpnState
import org.aetheria.vpn.core.power.domain.model.PowerReliabilitySnapshot

interface PowerReliabilityRepository {
    val confirmedFingerprint: Flow<String?>

    suspend fun snapshot(): PowerReliabilitySnapshot

    suspend fun markConfirmed(fingerprint: String)
    suspend fun writeAlwaysOnState(state: AlwaysOnVpnState)
}
