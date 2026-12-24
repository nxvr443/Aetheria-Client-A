package org.aetheria.vpn.feature.session.domain.repository

import org.aetheria.vpn.feature.session.domain.model.SessionInfo

interface SessionInfoRepository {
    suspend fun fetch(): Result<SessionInfo>
}
