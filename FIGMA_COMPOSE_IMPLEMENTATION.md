# Figma-to-Compose implementation

**Source design:** [NoyaVPN Figma](https://www.figma.com/design/1zvMFoTdIXTfTeXvWQyYmL)  
**Implementation:** Kotlin, Jetpack Compose, Material 3  
**Base:** `redesign/complete-ui-ux`

## Design mapping

| Figma screen | Compose destination | Implementation |
|---|---|---|
| Home / Disconnected | Home | State-driven headline, disconnected pill, power-style connect action, selected server and real traffic metrics |
| Home / Connected | Home | Connected state, elapsed session timer, connected server and engine-backed traffic metrics |
| Server Selection | Servers | Existing server search, country grouping, filters, favorites, measured reachability and selection are retained |
| Settings | Settings | Existing protocol, transport, DNS, split-tunnel, appearance, import, About and privacy controls are retained |

## Visual tokens

The dark palette now follows the Figma values:
- Canvas: `#080F1B`
- Surface: `#101B2B`
- Raised surface: `#15243A`
- Border: `#25374E`
- Primary text: `#F4F8FC`
- Secondary text: `#9AABC0`
- Muted text: `#657991`
- Cyan: `#43D7F2`
- Blue: `#4B7BFA`
- Connected: `#43D6A0`

## Functional integrity

- Home state is read from the existing `VpnUiState`.
- Connect, cancel/disconnect and Smart Fastest continue to use the existing `MainViewModel` and `VpnController`.
- Server names, countries, protocol, ping, speed and byte totals come from the current app data and engine events.
- No placeholder speed, fake ping, fake connected state or new VPN engine was introduced.
- Existing OpenVPN and WireGuard backends, Android VPN permission handling, foreground services, persistence and profile parsing are unchanged.

## Deliberate differences from the static Figma mockup

The Figma screens are visual references, not a complete product specification. The app retains useful real functionality not represented in the mockup, including server filters, favorites, server details, Activity history, DNS and split-tunneling settings, profile import and privacy information. The mockup's sample connection metrics are never copied into the running app.

## Verification

GitHub Actions runs unit tests and a release APK build for this `figma/**` branch. CI results and device-level VPN smoke tests must be checked before calling the implementation fully verified.
