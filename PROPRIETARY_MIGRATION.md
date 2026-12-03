# Proprietary migration

The `proprietary-migration` branch removes the bundled GPL-2.0 OpenVPN engine.

## OpenVPN behavior
NoyaVPN now connects to the separately installed **OpenVPN for Android** application
through its documented external AIDL API. The OpenVPN engine is not bundled in
NoyaVPN. Users must install the provider app and approve its API and VPN permission
prompts. OpenVPN sessions are managed by that external provider, so its own
notification is shown. NoyaVPN cannot guarantee OpenVPN traffic counters through
this external API.

OpenVPN split-app routing is not supported through this provider API. The adapter
returns a clear error if per-app split tunneling is enabled for an OpenVPN profile.
Custom DNS is added to the inline OpenVPN profile where supported.

## WireGuard behavior
WireGuard remains embedded using the Apache-2.0 tunnel API and its GoBackend.
The Maven AAR also contains `libwg.so` and `libwg-quick.so` from GPL-2.0
wireguard-tools. Those two native binaries are excluded from the APK. The app
uses `libwg-go.so` (wireguard-go, MIT) through GoBackend.

## Distribution status
The NoyaVPN application source is marked proprietary, with third-party components
remaining under their respective licenses. A successful APK build and inspection
of the final APK are required before claiming that the distributed binary excludes
all GPL-licensed components. This branch is a migration implementation, not a
legal opinion; the full resolved dependency graph and binary contents still need
a final release audit.
