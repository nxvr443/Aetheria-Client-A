package org.aetheria.vpn.core.routing.di

import android.os.Build
import me.tatarka.inject.annotations.Provides
import org.aetheria.vpn.core.routing.data.RoutingRepositoryImpl
import org.aetheria.vpn.core.routing.data.SystemDnsProvider
import org.aetheria.vpn.core.routing.data.resolver.DirectRouteResolverImpl
import org.aetheria.vpn.core.routing.domain.model.Cidr
import org.aetheria.vpn.core.routing.domain.repository.DirectRouteResolver
import org.aetheria.vpn.core.routing.domain.repository.RoutingRepository
import org.aetheria.vpn.core.routing.engine.RoutePlanner
import org.aetheria.vpn.di.AppScope
import org.aetheria.hysteria.api.TunConfig

interface RoutingModule {

    @AppScope
    @Provides
    fun bindRoutingRepository(impl: RoutingRepositoryImpl): RoutingRepository = impl

    @AppScope
    @Provides
    fun bindDirectRouteResolver(impl: DirectRouteResolverImpl): DirectRouteResolver = impl

    @AppScope
    @Provides
    fun provideRoutePlanner(systemDnsProvider: SystemDnsProvider): RoutePlanner = RoutePlanner(
        supportsExcludeRoute = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        tunPrefixV4 = Cidr.parseV4(TunConfig.IPV4_CIDR),
        tunPrefixV6 = Cidr.parseV6(TunConfig.IPV6_CIDR),
        resolverV4 = TunConfig.IPV4_DNS_ADDRESS,
        resolverV6 = TunConfig.IPV6_DNS_ADDRESS,
        systemDnsServers = systemDnsProvider::publicDnsServers,
    )
}
