package org.aetheria.vpn.core.routing.domain.model

import org.aetheria.vpn.core.appfilter.domain.model.AppFilter
import org.aetheria.hysteria.api.DnsUpstream
import org.aetheria.hysteria.api.DirectDnsDomain

data class RoutePlan(
    val claimedV4: List<Cidr.V4>,
    val claimedV6: List<Cidr.V6>,
    val excludedV4: List<Cidr.V4>,
    val excludedV6: List<Cidr.V6>,
    val dnsServers: List<String>,
    val dnsUpstream: DnsUpstream,
    val appFilter: AppFilter,
    val ipv6Enabled: Boolean,
    val ipv6Mode: Ipv6Mode = Ipv6Mode.Disabled,
    val dnsCacheEnabled: Boolean = true,
    val directDnsDomains: List<DirectDnsDomain> = emptyList(),
    val mtu: Int,
)
