# Third-party notices

NoyaVPN's original application code is proprietary. The following third-party
components and interfaces retain their own licenses.

## WireGuard Android tunnel library
- Dependency: `com.wireguard.android:tunnel:1.0.20251231`
- License: Apache License 2.0
- Source: https://git.zx2c4.com/wireguard-android
- Maven metadata identifies the embeddable tunnel artifact as Apache-2.0.

## WireGuard userspace implementation
- Component: wireguard-go (`libwg-go.so`)
- License: MIT
- Source: https://git.zx2c4.com/wireguard-go

## OpenVPN external control API
- NoyaVPN does not bundle the OpenVPN engine or the OpenVPN for Android application.
- NoyaVPN communicates with the separately installed OpenVPN for Android app using its documented AIDL remote API.
- The remoteExample API interface is distributed under Apache License 2.0; the upstream APIVpnProfile interface source explicitly states that it is exempt from GPLv2.
- Source: https://github.com/schwabe/ics-openvpn/tree/master/remoteExample
- License: Apache License 2.0. See https://www.apache.org/licenses/LICENSE-2.0.

## JetBrains Mono fonts
- License: SIL Open Font License 1.1
- See `LICENSE-FONTS-OFL.txt` and the bundled font notice.

## AndroidX, Kotlin and Jetpack Compose
- These dependencies are distributed under their respective Apache License 2.0 terms.
- Their upstream copyright and license notices remain applicable.

## OpenVPN runtime requirement
OpenVPN connections require the user to install OpenVPN for Android separately and grant NoyaVPN access through its external API. The external app owns the OpenVPN tunnel service and its notification. NoyaVPN's APK does not contain the GPL-licensed OpenVPN engine.
