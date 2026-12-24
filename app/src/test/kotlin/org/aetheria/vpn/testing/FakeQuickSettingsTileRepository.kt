package org.aetheria.vpn.testing

import kotlinx.coroutines.flow.MutableStateFlow
import org.aetheria.vpn.core.vpn.tile.domain.repository.QuickSettingsTileRepository

class FakeQuickSettingsTileRepository : QuickSettingsTileRepository {

    override val added = MutableStateFlow(false)

    override suspend fun setAdded(added: Boolean) {
        this.added.value = added
    }
}
