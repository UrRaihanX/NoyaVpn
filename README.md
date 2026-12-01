# OneVPN · Native Android

Kotlin + Jetpack Compose + Material 3 implementation based on the OneVpn feature brief.

## Current status

This repository initially contained only this placeholder README. The native Android project is being added here. It includes a Compose dashboard, GitHub `.ovpn` profile sync/import, profile parsing and TCP latency probes.

**Not yet a production VPN client:** a real OpenVPN native core is not bundled or wired into the app. The engine adapter deliberately fails closed. No connection is reported as active unless a real engine reports it. A `VpnService` shell alone is not an OpenVPN implementation.

## Build

Open in Android Studio with JDK 17+ and Android SDK 35, then sync and run `app`.

## Release blockers

- Integrate and license a supported OpenVPN Android native engine (JNI/AAR).
- Wire Android VPN consent, foreground service, notifications, tunnel lifecycle and reconnect handling.
- Feed real tunnel byte counters into live speed metrics and session duration.
- Probe every server profile and rank successful endpoints by measured latency.
- Add real engine logs, automated tests, device leak tests, and release signing.

The original project describes the Flutter `openvpn_flutter` dependency. That Flutter plugin cannot be consumed directly by a Kotlin-only Android app.