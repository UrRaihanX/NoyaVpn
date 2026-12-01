# Production OpenVPN integration checklist

This project is a Kotlin/Jetpack Compose UI shell. It is **not a functioning VPN client yet**.

## Why the native engine is a hard dependency

Android's `VpnService` creates and configures a TUN interface; it does not implement the OpenVPN protocol. A supported OpenVPN client core must consume the profile, perform TLS/authentication, encrypt/decrypt packets, keep the transport socket protected with `VpnService.protect()`, and write/read packets through the TUN descriptor.

Do not implement a fake TUN pump or mark the UI connected merely because `VpnService.Builder.establish()` returned a file descriptor.

## Engine choice

Preferred options to evaluate:

1. **OpenVPN 3 Core** (official C++ client core): build and pin a reviewed upstream revision, generate/use the JNI bridge, implement the Android packet/TUN adapter, and expose state, byte counters and log callbacks to Kotlin.
2. **OpenVPN for Android / ics-openvpn**: mature Android integration and native build scripts, but GPL-licensed. Review the complete license and distribution obligations before embedding or adapting its UI/core code. Do not copy it into a differently licensed app without resolving compatibility.

The Flutter `openvpn_flutter` package is not a Kotlin library and must not be added as if it were a native Android AAR.

## Required implementation contracts

### 1. Native engine
- Pin the upstream engine commit and all submodules.
- Build JNI libraries for every shipped ABI (at least arm64-v8a; add armeabi-v7a/x86_64 only if tested).
- Verify 16 KB page-size compatibility for current Android distribution requirements.
- Support inline and referenced CA/cert/key material, username/password prompts, UDP/TCP, IPv4/IPv6, compression policy and TLS errors.
- Never log secrets, private keys, auth tokens or full credential-bearing profiles.

### 2. Android VPN service and consent
- Declare a `VpnService` with `android.permission.BIND_VPN_SERVICE` and the `android.net.VpnService` intent filter.
- Call `VpnService.prepare(activity)` and launch the returned consent intent before starting.
- Start a foreground service with the required notification and current Android foreground-service type/permissions.
- Call `protect(socket)` on the OpenVPN transport socket before connecting.
- Establish routes, DNS, MTU and addresses from the negotiated tunnel configuration, not hard-coded placeholders.
- Close the TUN descriptor and stop foreground state on disconnect/error/revoke.

### 3. Real connection lifecycle
- Model states: idle, permission-required, preparing, connecting, connected, reconnecting, disconnecting, failed.
- Connected must come only from the native engine's authenticated tunnel event.
- Handle Android revoke, process death, network changes, timeout, auth failure and user disconnect.
- Fail closed. Never report connected on a service-start event alone.

### 4. Live traffic
- Read byte counters from the native engine or TUN/tunnel accounting.
- Calculate upload/download deltas over monotonic elapsed time; smooth display values without changing the raw counters.
- Distinguish tunnel bytes from total device network usage.
- Reset counters on each session and guard against counter rollover/reconnect.

### 5. Timer and logs
- Start the timer on the native connected event and stop it on terminal state.
- Use elapsed realtime, not wall-clock time.
- Stream structured engine log events to the UI; redact credentials, keys, tokens and sensitive profile lines.
- Bound the in-memory log buffer and expose export only after redaction.

### 6. Fastest server
- Download and parse every candidate profile.
- Probe the actual transport/protocol and port; a TCP connect test is not a valid latency test for UDP OpenVPN endpoints.
- Prefer a real OpenVPN handshake/connection measurement when possible. Otherwise label results as endpoint reachability, not VPN latency.
- Apply bounded concurrency, timeouts, retries and server cooldown.
- Select only endpoints that passed the relevant test, and preserve the user's manual selection.

## Release acceptance tests

- Successful connection to a known test OpenVPN server on physical Android devices.
- Verify public IP changes and DNS resolver changes.
- Verify no traffic escapes during connection/reconnect failure (kill-switch behavior only if explicitly implemented and tested).
- Verify traffic counters against a controlled transfer.
- Verify notification, background operation, screen-off, network handover and revoke/disconnect behavior.
- Test IPv4, IPv6, UDP, TCP, authentication failures, expired certificates and malformed profiles.
- Build and test all shipped ABIs; run lint, unit tests, instrumentation tests and packet-leak tests.
- Review OpenVPN core and app licensing before publishing.

## Current repository status

The existing repository currently contains the Compose shell, GitHub profile discovery/download, endpoint parsing, a TCP reachability helper and a fail-closed placeholder engine. It does not yet contain the native core/JNI binaries, a production TUN adapter, VPN foreground service, real engine event stream, traffic accounting or a verified release build. The six requested items therefore cannot honestly be marked complete yet.
