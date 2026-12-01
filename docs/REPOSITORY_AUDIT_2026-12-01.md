# NoyaVPN repository audit

Date: 2026-12-01

## Scope reviewed

- Gradle root and app configuration
- Android manifest and application entry point
- Compose dashboard and VPN engine adapter
- GitHub server/profile repository and OpenVPN profile parser
- Unit tests and GitHub Actions Android build workflow
- OpenVPN 3 Core submodule pin and integration documentation

## Findings and fixes already present

1. **Unit-test dependency was missing.** Added `junit:junit:4.13.2`.
2. **Profile extension handling was case-sensitive.** `.OVPN` files are now displayed without the extension after a case-insensitive extension check.
3. **Raw profile URLs did not encode path characters.** UTF-8 path-segment encoding is applied.
4. **Unbounded profile downloads.** Downloads are limited to 2 MiB and requests have a 20-second call timeout.
5. **Server probes were sequential.** TCP reachability probes use bounded concurrency (six profiles at a time).
6. **Suspend call in a non-suspending sequence transform.** Replaced with an explicit suspend-safe loop.
7. **UDP profiles could be misrepresented by TCP reachability tests.** The fastest endpoint feature probes TCP endpoints only and labels the result as TCP socket reachability, not VPN latency.
8. **Latest CI bootstrap failure.** Run `46634619918` failed before Gradle started because `android-actions/setup-android@v3` attempted to install the obsolete SDK package named `tools`. The workflow now supplies explicit SDK packages (platform-tools, Android 35 platform and build-tools 35.0.0), then installs the pinned NDK and CMake versions. The next CI run must confirm this repair.

## Current verification

- Commit `ed008ffedd6e16e14510ad930f5096eb11c8d27d` pins official OpenVPN 3 Core at `cff0fa4205c2d88dcb59c695f41c89fea2f254c7` as `third_party/openvpn3`.
- CI run `46634619918` failed in Android SDK setup, not in Kotlin compilation or native compilation. Gradle tasks were skipped.
- No successful build of the current `ed008ff` tree has yet been verified.
- No physical Android device, VPN provider credentials, or controlled OpenVPN server is available in this session. No live tunnel, DNS leak, IPv6 leak, handover, or device notification test is claimed.

## Critical implementation status

The current Android app is still a Compose shell with profile discovery and parsing. `NativeEngineNotConfigured` deliberately fails closed. The current manifest does not declare an Android `VpnService`, and the app Gradle configuration does not configure CMake or package a JNI library. The OpenVPN 3 submodule is source-only at this point: it is **not compiled or linked into the APK**.

Android `VpnService` only provides a TUN interface. A real client must perform the OpenVPN protocol, TLS authentication and packet encryption, protect the transport socket using `VpnService.protect(fd)`, and exchange packets with the negotiated TUN descriptor. The UI must only report CONNECTED after the native engine confirms an authenticated tunnel.

## Remaining blockers before a real VPN APK

- Add a reproducible Android native build for OpenVPN 3 Core and its crypto/dependency stack, for each shipped ABI.
- Implement the JNI `OpenVPNClient` wrapper and Android `TunBuilderBase` adapter.
- Implement Android VPN consent, foreground service, notifications, revocation, and network-change lifecycle.
- Route socket-protection callbacks through `VpnService.protect(fd)`; correctly own and close TUN/socket descriptors.
- Surface actual native state/events, sanitized logs, byte counters, and monotonic session duration.
- Support and test the profile features required by the server fleet (inline/external certificates, auth prompts, UDP/TCP, IPv4/IPv6, DNS/routes and TLS errors).
- Run native build verification for arm64-v8a and x86_64, emulator/device connection tests, DNS/IPv6 leak tests, network handover tests, and release signing.

A debug APK from the current shell can be useful for UI testing, but it must not be represented as a working VPN client.
