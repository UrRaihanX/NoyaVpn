# NoyaVPN

Native Android VPN client built with Kotlin, Jetpack Compose and Material 3. This project is based on the OneVPN Kotlin rewrite, with NoyaVPN branding and its own launcher logo.

## Features
- OpenVPN using the ics-openvpn-based engine
- WireGuard using the official userspace GoBackend
- Server discovery, latency checks, smart-fastest selection and local caching
- Custom DNS and per-app split tunneling
- Connection history, traffic statistics and notifications
- Appearance, accent and connection preferences

## Build
- JDK 17
- Android SDK 35
- `./gradlew assembleRelease`

GitHub Actions builds a release APK on pushes to `main`.

## Server data
The app reads server metadata and profiles from `UrRaihanX/OneVpnServer`, branch `data`, matching the upstream OneVPN configuration.

## Licensing
The OpenVPN engine dependency `com.github.nizwar:openvpn_library:ccd61bc39b` is GPL-2.0. Because this app incorporates that engine, the combined distributed application must be treated as GPL-2.0-compatible. See `LICENSE`, `LICENSE-OPENVPN-GPL-2.0`, and `THIRD_PARTY_NOTICES.md`. Do not distribute this build as proprietary software.
