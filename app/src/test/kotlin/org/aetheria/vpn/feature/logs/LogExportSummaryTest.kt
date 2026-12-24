package org.aetheria.vpn.feature.logs

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.aetheria.vpn.core.appfilter.domain.model.AppFilter
import org.aetheria.vpn.core.appfilter.domain.model.AppFilterMode
import org.aetheria.vpn.core.routing.domain.model.DirectRouteSource
import org.aetheria.vpn.core.routing.domain.model.DnsMode
import org.aetheria.vpn.core.routing.domain.model.Ipv6Mode
import org.aetheria.vpn.core.routing.domain.model.ResolvedSource
import org.aetheria.vpn.core.routing.domain.model.RoutingConfig
import org.aetheria.vpn.feature.logs.data.connectionSummary
import org.aetheria.vpn.feature.logs.data.routingSummary
import org.aetheria.vpn.testing.testConnected
import org.aetheria.hysteria.ConnectionState
import org.aetheria.hysteria.api.DisconnectReason
import org.aetheria.hysteria.api.DnsTransport
import java.time.LocalDateTime
import java.time.ZoneOffset

class LogExportSummaryTest {

    private fun asn(asn: Int, enabled: Boolean) = ResolvedSource(
        source = DirectRouteSource.Asn("as$asn", asn, "", enabled, 0),
        cidrs = emptyList(),
        lastResolvedMillis = null,
        lastError = null,
    )

    @Test
    fun `the default routing reads as one line`() {
        assertEquals(
            "Remote DNS Cloudflare over TCP · Direct DNS System over UDP · DNS cache on · IPv6 on · MTU auto (1280) · all apps · LAN bypass on · 0 direct-route sources",
            routingSummary(RoutingConfig(), AppFilter()),
        )
    }

    @Test
    fun `the summary names the effective DNS transport and custom servers count`() {
        val routing = RoutingConfig(
            dnsMode = DnsMode.Custom,
            dnsTransport = DnsTransport.Doq,
            customDns = listOf("dns.example:853", "9.9.9.9:853"),
            ipv6Mode = Ipv6Mode.BypassOnly,
            mtu = 1400,
            bypassLan = false,
            sources = listOf(asn(1, true), asn(2, false), asn(3, true)),
        )
        val apps = AppFilter(AppFilterMode.Allowlist, setOf("a", "b", "c"))

        assertEquals(
            "Remote DNS Custom (2 servers) over QUIC · Direct DNS System over UDP · DNS cache on · IPv6 bypass only · MTU 1400 · allowlist of 3 apps · LAN bypass off · 2 direct-route sources",
            routingSummary(routing, apps),
        )
    }

    @Test
    fun `an unsupported preset transport reports the one in use`() {
        val routing = RoutingConfig(
            dnsMode = DnsMode.Google,
            dnsTransport = DnsTransport.Doq,
            ipv6Mode = Ipv6Mode.Disabled,
        )
        val apps = AppFilter(AppFilterMode.Blocklist, setOf("a"))

        assertEquals(
            "Remote DNS Google over TLS · Direct DNS System over UDP · DNS cache on · IPv6 off · MTU auto (1280) · blocklist of 1 app · LAN bypass on · 0 direct-route sources",
            routingSummary(routing, apps),
        )
    }

    @Test
    fun `each connection state reads plainly`() {
        val zone = ZoneOffset.ofHours(3)
        val since = LocalDateTime.of(2026, 9, 24, 15, 0, 1).toInstant(zone).toEpochMilli()

        assertEquals(
            "Connected since 2026-09-24 15:00:01, UDP relay on",
            connectionSummary(testConnected(since), zone),
        )
        assertEquals("Connecting", connectionSummary(ConnectionState.Connecting, zone))
        assertEquals(
            "Reconnecting, attempt 3: network changed",
            connectionSummary(ConnectionState.Reconnecting(3, "network changed"), zone),
        )
        assertEquals(
            "Disconnected (USER)",
            connectionSummary(ConnectionState.Disconnected(DisconnectReason.USER), zone),
        )
        assertEquals("Error: handshake timeout", connectionSummary(ConnectionState.Error("handshake timeout"), zone))
    }
}
