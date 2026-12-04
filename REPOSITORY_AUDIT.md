# NoyaVPN Repository Audit

**Audit phase:** Phase 1, read-only source audit  
**Audited ref:** `main`  
**Audited commit:** `c117beac5789e0cfe96ed118dd15975ef96b5649`  
**Commit timestamp:** 2026-12-03 05:55:22 UTC  
**Audit date:** 2026-12-04  
**Code changes:** None

## 1. Executive summary

NoyaVPN is already a native Android application built with Kotlin, Jetpack Compose and Material 3. It is not a Flutter application and does not need a framework migration for the requested redesign. The current application includes functional OpenVPN and WireGuard backends, a shared connection controller, server discovery and caching, profile import, DNS configuration, per-app split tunneling, connection history, traffic statistics, and appearance preferences.

The safest redesign strategy is to preserve the existing application architecture and replace/refine the presentation layer incrementally. VPN engines, service declarations, permission handling, server/profile parsing, persistence and connection orchestration must remain outside the visual redesign scope unless a separately verified defect requires a narrowly scoped fix.

## 2. Repository and branch state

Remote branch names returned by GitHub:
- `main`
- `proprietary-migration`
- `ui/premium-home-redesign`

This audit uses `main`. The four inspected UI files on `ui/premium-home-redesign` (README, HomeScreen, AppRoot and Theme) returned the same blob contents as `main`; no distinct UI changes were identified in those files.

The current `main` head is commit `c117beac5789e0cfe96ed118dd15975ef96b5649` ("Include JetBrains Mono font license"). A local Git clone could not be completed in the available execution environment because outbound DNS resolution for github.com failed. Therefore a local working-tree status and uncommitted local user changes could not be inspected. The remote source files were inspected read-only through the connected GitHub repository integration. No source files were written or changed during the audit.

## 3. Technology stack

| Area | Current implementation |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Design framework | Material 3 |
| Android Gradle Plugin | 8.7.3 |
| Kotlin | 2.0.21 |
| Compose compiler plugin | Kotlin Compose plugin 2.0.21 |
| Compose BOM | 2024.12.01 |
| Gradle wrapper | 8.10.2 |
| JDK / bytecode | Java 17 |
| compileSdk / targetSdk | 35 / 35 |
| minSdk | 24 |
| App version | 2.0.0 (versionCode 3) |
| Application ID | com.urraihanx.noyavpn |
| Native ABIs | arm64-v8a, armeabi-v7a |
| Networking | OkHttp 4.12.0 |
| Async/state | Kotlin coroutines and StateFlow |
| Serialization | kotlinx.serialization JSON |
| Persistence | SharedPreferences and app-private files |

There is no Gradle version catalog at `gradle/libs.versions.toml` on the audited ref. Dependencies are declared directly in `app/build.gradle.kts`.

## 4. Application architecture

The application uses a small, direct architecture:

- `NoyaVpnApp.kt`: process-wide initialization and ownership of settings, history, server repository and VPN controller.
- `MainActivity.kt`: Compose host, theme selection, system-bar styling, Android VPN permission result handling, notification permission request and profile document picker.
- `ui/AppRoot.kt`: four-tab navigation and settings subpage routing.
- `ui/MainViewModel.kt`: observable screen/list state, server filters, sync and latency jobs, profile import and preference updates.
- `data/Models.kt`: server and VPN type models.
- `data/ServerRepository.kt`: server sync, cache, profile download/import, profile sanitization and latency probes.
- `data/Settings.kt`: user preferences and appearance/protocol/DNS/split-tunnel state.
- `data/HistoryStore.kt`: recent session history.
- `data/ConfigTools.kt`: OpenVPN and WireGuard profile parsing/sanitization helpers.
- `vpn/VpnEngine.kt`: shared protocol-neutral engine contract and connection-state/event types.
- `vpn/VpnController.kt`: shared connection lifecycle, permission hand-off, timeout, retry, statistics and history.
- `vpn/OpenVpnEngine.kt`: OpenVPN adapter.
- `vpn/WireGuardEngine.kt`: WireGuard GoBackend adapter.
- `vpn/StatusService.kt`: foreground notification for WireGuard sessions.

The current architecture already separates the UI, state orchestration, data access and protocol backends sufficiently for a UI-focused redesign.

## 5. VPN engines and connection flow

### OpenVPN

The app depends on:

`com.github.nizwar:openvpn_library:ccd61bc39b`

The dependency is documented in the repository as an ics-openvpn-based engine (OpenVPN 2.7 / OpenSSL 3.5). `OpenVpnEngine.kt` parses .ovpn profiles with the engine's `ConfigParser`, creates a temporary `VpnProfile`, applies custom DNS and split-tunneling settings, starts the engine through `VPNLaunchHelper`, and listens to `VpnStatus` for state, byte-count and log events.

This is not an OpenVPN 3 Core integration. The UI redesign must not replace this backend with a mock or a new protocol adapter.

### WireGuard

The app depends on:

`com.wireguard.android:tunnel:1.0.20251231`

`WireGuardEngine.kt` uses the official userspace `GoBackend`, parses the profile using WireGuard's `Config`, applies DNS and included/excluded application settings, starts/stops the tunnel through `backend.setState`, and polls backend statistics.

### Shared controller

`VpnController.kt` owns both engines and exposes a single `StateFlow<VpnUiState>`. It handles:
- server profile retrieval before connection;
- Android VPN permission request and result;
- protocol backend selection;
- 25-second connection timeout;
- disconnect/reconnect;
- up to three automatic retries when enabled and the app is foregrounded;
- live traffic counters and speed history;
- completed session recording.

### Permission and service declarations

`MainActivity.kt` uses `VpnService.prepare(app)` through the controller's permission request flow and returns the result to `controller.onPermissionResult`.

The manifest declares internet, network-state, foreground-service and notification permissions, the WireGuard status foreground service, and the OpenVPN service declaration merged with the engine library. The OpenVPN service declaration includes `BIND_VPN_SERVICE` and a foreground-service type.

**Preservation requirement:** keep `VpnController`, both `VpnEngine` implementations, service declarations, permission launchers and their state/event contracts intact during UI-only changes.

## 6. Server and profile data

`ServerRepository.kt` reads server metadata and profile files from:

- Repository: `UrRaihanX/OneVpnServer`
- Branch: `data`
- Metadata files: `servers_meta.json`, then `servers.json`
- Fallback: recursive Git Trees API scan for supported .ovpn and .conf files.

It caches the server list and downloaded profiles in app-private storage, retains imported profiles, sanitizes imported/downloaded configurations, and probes endpoint reachability. `MainViewModel` exposes country/city/name/host search, protocol and transport filters, favorites, country grouping, refresh and Smart Fastest selection.

The server source is a separate repository. Do not change its schema, paths, URLs or branch as part of the UI redesign.

## 7. Persistence and user preferences

Settings are persisted in SharedPreferences and exposed as a `StateFlow<Prefs>`. Current preference groups include:
- selected server and favorites;
- auto reconnect;
- VPN protocol and transport preferences;
- DNS mode, preset and custom resolvers;
- theme, accent and animation preference;
- split-tunnel mode and selected app package names.

Session history is stored as JSON in SharedPreferences and capped at 50 finished sessions.

## 8. Build and CI status

The release workflow is `.github/workflows/build-apk.yml`. It checks out the repository, configures JDK 17 and Gradle, runs `./gradlew assembleRelease`, locates the APK and uploads it as a GitHub Actions artifact.

For audited commit `c117beac5789e0cfe96ed118dd15975ef96b5649`, GitHub Actions run **47046137189** ("Build APK", run number 7) completed with **success**. The job's release APK build, APK location, size reporting and artifact upload steps all completed successfully.

This confirms a successful CI release build for that commit. It does not replace device-level connection testing, UI screenshot review, or protocol interoperability testing. No local build or physical-device test was run during this audit.

Release configuration currently enables minification/resource shrinking and signs with the debug signing config. That is installable for development/testing, but a production store release needs an appropriately managed release signing configuration.

## 9. Licensing note

The repository README and third-party notices identify the OpenVPN dependency as GPL-2.0 and explicitly state that the combined distributed application must be treated as GPL-2.0-compatible while that dependency is included. The repository includes `LICENSE`, `LICENSE-OPENVPN-GPL-2.0` and `THIRD_PARTY_NOTICES.md`.

The redesign must not alter or remove license notices. Any future change to the OpenVPN dependency or distribution model requires a separate license review.

## 10. Audit risks and items requiring verification

| Priority | Finding | Impact / next verification |
|---|---|---|
| High | Local working tree could not be inspected because the clone failed at DNS resolution. | Before implementation, attach/clone the exact working copy and preserve any local changes. |
| High | VPN engines and service lifecycle have not been tested on a physical device in this audit. | Verify permission, connect, reconnect, disconnect, notification action and process/background behavior for both protocols. |
| Medium | `ConfigTools.isValidDns` uses a permissive IPv6 character/colon-count check rather than a full IPv6 parser. | Validate malformed IPv6 examples and replace only in a separately scoped correctness fix. |
| Medium | Server latency can fall back to TCP probes on ports 443/80 for non-TCP servers. | Treat this as reachability latency, not guaranteed VPN handshake latency; make the UI label and Smart Fastest explanation precise. |
| Medium | Release build uses debug signing configuration. | Keep unchanged for the UI audit; resolve before production distribution. |
| Medium | The Settings About copy names `NoyaVpnServer`, while the repository and server repository implementation use `OneVpnServer`. | Correct the user-facing source label in a future UI/content pass. |
| Low | Current visual motion preference only gates selected canvas animations; navigation/status/list transitions still animate. | Decide whether the setting remains scoped or becomes a consistent reduced-motion preference. |

## 11. Phase 1 conclusion

The current project is a working native Kotlin/Compose application with both protocol integrations present and a successful CI release build on the audited commit. The redesign should be implemented in the existing `ui` package using reusable Compose components and a documented token system. No VPN backend rewrite is justified by this UI audit.

**Phase 1 status:** source-level audit completed; no application code changed. Physical-device testing and local working-tree verification remain outstanding.
