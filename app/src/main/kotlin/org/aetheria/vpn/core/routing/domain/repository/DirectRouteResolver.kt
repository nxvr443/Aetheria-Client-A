package org.aetheria.vpn.core.routing.domain.repository

import org.aetheria.vpn.core.routing.domain.model.Cidr
import org.aetheria.vpn.core.routing.domain.model.DirectRouteSource

interface DirectRouteResolver {
    suspend fun resolve(source: DirectRouteSource): Result<List<Cidr>>
}
