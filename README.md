# NoyaVPN · Native Android

Kotlin + Jetpack Compose + Material 3 Android client scaffold for the OneVPN server-profile collection.

## Implemented in this repository

- Native Android/Compose project structure and dark Material 3 dashboard.
- GitHub `.ovpn` profile discovery and download.
- OpenVPN profile endpoint parser, including multiple `remote` entries and TCP/UDP protocol distinction.
- Fastest reachable TCP endpoint selection. This is a TCP socket reachability measurement only, not an OpenVPN handshake measurement.
- JVM unit tests for profile parsing.
- GitHub Actions workflow for unit tests and debug APK compilation.

## Not complete / release blockers

This repository is **not yet a functioning VPN client**. The Connect action intentionally fails closed because no OpenVPN native engine is bundled or connected. The following production work remains:

1. Integrate a supported OpenVPN native core (JNI/AAR) and verify its license permits this distribution.
2. Implement Android `VpnService`, user consent, foreground notification, TUN setup, and revoke/network-change lifecycle.
3. Connect/disconnect through the native engine and expose authenticated tunnel state.
4. Read actual tunnel byte counters for upload/download speed.
5. Add monotonic session timing and bounded, redacted native engine logs.
6. Measure server latency using protocol-correct OpenVPN handshakes, including UDP. TCP socket probes must not be presented as VPN latency.
7. Run CI, device-level leak/reconnect tests, and signed release validation.

A bare `VpnService` does not provide OpenVPN encryption or protocol handling. The app must not claim Connected until the native engine confirms a completed tunnel handshake.

## Build

The GitHub Actions workflow uses JDK 17 and Gradle 8.13 to run `:app:testDebugUnitTest` and `:app:assembleDebug`. Local builds require Android SDK 35.