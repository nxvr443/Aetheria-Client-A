package org.aetheria.vpn.testing

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.aetheria.vpn.core.power.domain.model.AlwaysOnVpnState
import org.aetheria.vpn.core.power.domain.model.PowerReliabilitySnapshot
import org.aetheria.vpn.core.power.domain.repository.PowerReliabilityRepository

class FakePowerReliabilityRepository(
    initial: PowerReliabilitySnapshot = powerSnapshot(),
) : PowerReliabilityRepository {

    val snapshots = MutableStateFlow(initial)
    val confirmed = MutableStateFlow<String?>(null)
    val confirmedFingerprints = mutableListOf<String>()
    var snapshotGate: CompletableDeferred<Unit>? = null
    var snapshotReads = 0
        private set

    override val confirmedFingerprint: Flow<String?> = confirmed

    override suspend fun snapshot(): PowerReliabilitySnapshot {
        snapshotReads++
        snapshotGate?.await()
        return snapshots.value
    }

    override suspend fun markConfirmed(fingerprint: String) {
        confirmedFingerprints += fingerprint
        confirmed.value = fingerprint
    }

    override suspend fun writeAlwaysOnState(state: AlwaysOnVpnState) = Unit
}
