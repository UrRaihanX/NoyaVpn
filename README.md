# NoyaVPN

Native Android VPN client built with Kotlin, Jetpack Compose and Material 3. This project is based on the OneVPN Kotlin rewrite, with NoyaVPN branding and its own launcher logo.

## Features
- OpenVPN through the separately installed OpenVPN for Android app's external AIDL API. The OpenVPN engine is not bundled in NoyaVPN.
- Embedded WireGuard using the official userspace GoBackend
- Server discovery, latency checks, smart-fastest selection and local caching
- Custom DNS for both protocols where supported
- WireGuard per-app split tunneling. The external OpenVPN provider API does not expose per-app split tunneling.
- Connection history and notifications. OpenVPN traffic counters are not exposed by the external API.

## OpenVPN requirement
Install OpenVPN for Android separately. The first connection asks you to authorize NoyaVPN in the provider app and grant its VPN permission. The external provider manages the OpenVPN tunnel and its notification.

## Build
- JDK 17
- Android SDK 35
- `./gradlew assembleRelease`

GitHub Actions builds release APKs on pushes to `main` and `proprietary-migration`.

## Server data
The app reads server metadata and profiles from `UrRaihanX/OneVpnServer`, branch `data`, matching the upstream OneVPN configuration.

## Licensing
The NoyaVPN application source is proprietary. The GPL-2.0 OpenVPN engine has been removed. OpenVPN connections are delegated to the separately installed provider through its Apache-2.0 remote API. The embedded WireGuard tunnel API is Apache-2.0; its Go userspace engine is MIT. GPL-2.0 `libwg.so` and `libwg-quick.so` tools from the upstream WireGuard AAR are excluded from the NoyaVPN APK. See `THIRD_PARTY_NOTICES.md`, `LICENSE-APACHE-2.0`, `LICENSE-WIREGUARD-GO-MIT`, and `LICENSE-FONTS-OFL.txt`.
