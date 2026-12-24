package org.aetheria.vpn.testing

import org.aetheria.vpn.core.routing.domain.model.Cidr
import org.aetheria.vpn.core.routing.domain.model.DirectRouteSource
import org.aetheria.vpn.core.routing.domain.repository.DirectRouteResolver

class FakeDirectRouteResolver(
    var result: Result<List<Cidr>> = Result.success(emptyList()),
) : DirectRouteResolver {

    override suspend fun resolve(source: DirectRouteSource): Result<List<Cidr>> = result
}
