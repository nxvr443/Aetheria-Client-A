# Aetheria Client A (Android)

Android VPN client built on the [Aetheria](https://github.com/nxvr443/Aetheria) protocol core.

It runs an in-process gVisor TUN stack driven from Kotlin and wraps QUIC traffic in the RFC 7983 WebRTC transport layer (`STUN`, `DTLS 1.2` via `pion/dtls/v3`, and `SRTP AEAD_AES_128_GCM`). Signed per-ABI APKs are published through GitHub Releases.

## Features

- **WebRTC transport & TLS options**: RFC 7983 framing (`STUN` + `DTLS 1.2` + RTP VP8/Opus framing with SSRC rotation), custom SNI, custom CA, certificate pinning, and mTLS.
- **Congestion control**: Smart-Brutal (dampens pacing when loss > 20% or RTT spikes) and BBR.
- **Port hopping**: hops across configured UDP port ranges via STUN migration without re-running DTLS.
- **In-process gVisor TUN**: handles TCP and UDP directly without external proxy binaries or root access.
- **Realm rendezvous mode**: UDP hole punching through NAT when no public IP is available on the peer.
- **Config import**: `aetheria://` / Hysteria 2 URIs and JSON configs via clipboard or deep link.
- **Routing & DNS**: per-app split tunneling, CIDR/ASN prefix rules, domain rules with direct system DNS, and encrypted remote DNS (DoH, DoT, DoQ).
- **Resilience**: QUIC keepalive watchdog, automatic reconnect on Wi-Fi/mobile handoff, and a quick settings tile.

## Routing & MTU

CIDR ranges and ASNs create direct or tunnel IP routes. Unmatched domain queries go through encrypted remote DNS. MTU is configurable from 1280 to 9000 bytes (default: 1280 bytes to reduce fragmentation on mobile networks).

## License

GPL-3.0-or-later.
