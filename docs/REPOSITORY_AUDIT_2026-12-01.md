# NoyaVPN repository audit

Date: 2026-12-01

## Scope reviewed

- Gradle root and app configuration
- Android manifest and application entry point
- Compose dashboard and VPN engine adapter
- GitHub server/profile repository and OpenVPN profile parser
- Unit tests and GitHub Actions Android build workflow
- Production integration notes

## Findings and fixes

1. **Unit-test dependency was missing.** The first CI run failed compiling the JUnit tests. Added `junit:junit:4.13.2`; a later CI run passed the unit-test and debug APK tasks.
2. **Profile extension handling was case-sensitive.** `.OVPN` filenames were recognized by discovery but the extension was not removed from the display name. Changed the suffix removal after the case-insensitive extension check.
3. **Raw profile URLs did not encode path characters.** Paths containing spaces or reserved characters could fail download. Added UTF-8 path-segment encoding.
4. **Unbounded profile downloads.** Added a 2 MiB profile size cap and a request timeout.
5. **Server probes were sequential.** Added bounded concurrency (six profiles at a time).
6. **A suspend call was made inside a non-suspending sequence transform.** CI caught the compile error in the parallel probe implementation. Replaced it with an explicit suspend-safe loop.
7. **UDP profiles could be misrepresented by TCP reachability tests.** Fastest selection now tests TCP endpoints only and clearly documents that it measures socket reachability, not OpenVPN handshake latency. UDP requires a real OpenVPN handshake measurement.

## Current verification

- The earlier CI run at commit `05e8cfeb10bb8c59ccec2db29b62281c077f56cf` completed successfully for `:app:testDebugUnitTest` and `:app:assembleDebug`.
- A subsequent probe-concurrency change exposed a Kotlin suspend-context error. That compile error was fixed in commit `667fc5429bb46a4c96f3dee0caff434b3a52985a`; its CI run must be green before considering the latest repository state verified.
- No physical Android device, VPN provider credentials, or controlled OpenVPN server is available in this repository session. No live tunnel, DNS leak, IPv6 leak, handover, or device notification test is claimed.

## VPN engine security decision

The current app is still a Compose shell with profile discovery and parsing. `NativeEngineNotConfigured` deliberately fails closed. It does not contain a real OpenVPN engine or `VpnService`.

Android `VpnService` only provides the TUN interface. A real client must pass packets through an authenticated, encrypted OpenVPN transport, protect that transport socket from routing into its own TUN, and only report CONNECTED after the engine confirms the handshake. Creating a TUN without the engine would black-hole traffic and would not be a VPN.

The OpenVPN 3 integration example inspected during this audit pins OpenVPN Core 3.9. OpenVPN 3 Linux 27.2 (2026-11-16) updates Core to 3.11.8 to fix CVE-2026-106017. Therefore that 3.9 integration is not adopted as-is. The engine integration must pin a reviewed, patched Core release, rebuild native dependencies for the supported Android ABIs, and pass device-level tunnel/leak tests. OpenVPN 3 Android integration also requires a native TUN builder and `VpnService.protect()` socket callback.

## Remaining production blockers

- Integrate a current, reviewed OpenVPN 3 Core revision and its JNI/TUN builder.
- Implement Android VPN consent, foreground service, notifications, revocation, and network-change lifecycle around the real engine.
- Surface actual engine events, sanitized native logs, TUN byte counters, and monotonic session duration.
- Implement fastest-server selection using real OpenVPN handshakes for both UDP and TCP profiles.
- Run native build verification for arm64-v8a and x86_64, emulator/device connection tests, DNS/IPv6 leak tests, network handover tests, and release signing.