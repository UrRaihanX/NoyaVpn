# NoyaVPN

NoyaVPN is an Android Kotlin/Jetpack Compose OpenVPN client project.

## OpenVPN 3 Core source

The official OpenVPN 3 Core source is pinned as a Git submodule at `third_party/openvpn3`. Clone with submodules or run `./scripts/bootstrap-openvpn3.sh`. See [the Core pin and integration status](docs/OPENVPN3_CORE_PIN.md).

**Important:** the upstream source dependency is now present and pinned, but the Android JNI/TUN adapter is not yet complete. The current app must not be considered a working VPN client until the native Core is linked and authenticated tunnel operation is verified on Android hardware.

## Current app functionality

- Discovers and downloads `.ovpn` profiles from `UrRaihanX/OneVpnServer`.
- Parses remote endpoints and performs TCP reachability checks (not OpenVPN handshake measurements).
- Includes the Android VPN permission and foreground-service scaffolding.
- The native bridge currently fails closed rather than pretending a tunnel is connected.

See `docs/PRODUCTION_OPENVPN_INTEGRATION.md` for the production acceptance checklist.
