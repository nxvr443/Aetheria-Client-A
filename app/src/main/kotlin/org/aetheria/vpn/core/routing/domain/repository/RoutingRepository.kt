package org.aetheria.vpn.core.routing.domain.repository

import kotlinx.coroutines.flow.Flow
import org.aetheria.vpn.core.routing.domain.model.Cidr
import org.aetheria.vpn.core.routing.domain.model.DirectRouteSource
import org.aetheria.vpn.core.routing.domain.model.DnsMode
import org.aetheria.vpn.core.routing.domain.model.Ipv6Mode
import org.aetheria.vpn.core.routing.domain.model.RoutingConfig
import org.aetheria.hysteria.api.DnsTransport

interface RoutingRepository {
    fun observe(): Flow<RoutingConfig>
    suspend fun get(): RoutingConfig

    suspend fun setBypassLan(enabled: Boolean)
    suspend fun setIpv6Mode(mode: Ipv6Mode)
    suspend fun setDnsMode(mode: DnsMode)
    suspend fun setDnsTransport(transport: DnsTransport)
    suspend fun setCustomDns(servers: List<String>)
    suspend fun setDirectDnsMode(mode: DnsMode)
    suspend fun setDirectDnsTransport(transport: DnsTransport)
    suspend fun setDirectCustomDns(servers: List<String>)
    suspend fun setDnsCacheEnabled(enabled: Boolean)
    suspend fun setMtu(mtu: Int)

    suspend fun upsertSource(source: DirectRouteSource)
    suspend fun removeSource(id: String)
    suspend fun setSourceEnabled(id: String, enabled: Boolean)

    suspend fun hasEquivalent(source: DirectRouteSource): Boolean
    suspend fun recordResolution(source: DirectRouteSource, cidrs: List<Cidr>, error: String?)
    suspend fun recordResolutionError(source: DirectRouteSource, error: String?)
}
