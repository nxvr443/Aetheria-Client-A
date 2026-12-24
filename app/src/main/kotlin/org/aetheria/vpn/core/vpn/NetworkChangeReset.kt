package org.aetheria.vpn.core.vpn

import org.aetheria.hysteria.api.HysteriaClient

suspend fun HysteriaClient.resetAfterNetworkChange() = resetConnectionsKeepingDnsCache()
