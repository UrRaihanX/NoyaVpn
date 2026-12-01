# OpenVPN 3 Core dependency pin

NoyaVPN now tracks the official OpenVPN 3 Core repository as a Git submodule:

- Upstream: https://github.com/OpenVPN/openvpn3
- Path: `third_party/openvpn3`
- Pinned commit: `cff0fa4205c2d88dcb59c695f41c89fea2f254c7`
- Upstream commit date: 2026-11-26
- License expression in the upstream Core headers: `MPL-2.0 OR AGPL-3.0-only WITH openvpn3-openssl-exception`

The project selects the MPL-2.0 licensing route. Preserve the upstream license and copyright notices when compiling or distributing Core files. Do not copy code from AGPL-only third-party Android client projects.

## Initialize the dependency

Clone the NoyaVPN repository including submodules:

```sh
git clone --recurse-submodules https://github.com/UrRaihanX/NoyaVpn.git
```

Or, from an existing checkout:

```sh
./scripts/bootstrap-openvpn3.sh
```

The script verifies the exact upstream commit after initialization.

## Important integration status

This change adds and pins the **actual upstream Core source tree** to the repository. It does not yet mean that the Android APK links a working OpenVPN engine.

The Core API is a C++20 class library. An Android client must implement the `ClientAPI::OpenVPNClient` callbacks and `TunBuilderBase` methods, establish the Android TUN descriptor using negotiated addresses/routes/DNS/MTU, and route the core's socket-protection callback through `VpnService.protect(fd)`. The current NoyaVPN JNI bridge remains a fail-closed placeholder until that Android adapter is implemented and tested.

Core API reference: https://openvpn.github.io/openvpn3/
