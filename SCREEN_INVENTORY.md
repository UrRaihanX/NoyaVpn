# NoyaVPN Screen Inventory

**Audited ref:** `main`  
**Audited commit:** `c117beac5789e0cfe96ed118dd15975ef96b5649`  
**Scope:** current Compose navigation, screen composables and Settings subpages  
**Code changes:** None

## 1. Navigation map

```text
AppRoot
├── Home
├── Locations
├── Activity
└── Settings
    ├── Settings hub
    ├── Protocol
    ├── Custom DNS
    ├── Split tunneling
    └── Appearance
```

The app uses a four-item Material 3 bottom navigation bar. Settings subpages are managed by a `SettingsPage` enum and Android Back handling returns to the Settings hub before leaving the tab.

## 2. Existing screens

| Screen | Source | Current contents / behavior | Redesign scope |
|---|---|---|---|
| Home | `ui/HomeScreen.kt` | NoyaVPN brand row, connection status, large custom connect dial, session timer, selected server card, Smart Fastest action, traffic totals/speed graph and error banner. | Full visual redesign; preserve all state-driven connection actions and live values. |
| Locations | `ui/LocationsScreen.kt` | Server/country counts, latency test and refresh actions, server search, transport tabs, protocol/favorites filters, expandable country groups, server rows, latency indicator, favorite/import removal actions. | Full information hierarchy and list redesign; preserve filters, selection, favorites, refresh and latency behavior. |
| Activity | `ui/ActivityScreen.kt` | Live session summary when connected, total sessions/time/data, session history and clear-history action. | Redesign statistics and history; add clear confirmation before destructive action. |
| Settings hub | `ui/SettingsScreen.kt` | Connection settings summary, pending reconnect banner, protocol/DNS/split-tunnel navigation, auto reconnect, appearance, profile import and About information. | Reorganize groups and visual hierarchy; keep current settings and import behavior. |
| Protocol | `ui/SettingsScreen.kt` | Automatic/OpenVPN/WireGuard selection and Automatic/UDP/TCP transport selection, with server counts and explanatory copy. | Clarify the effect of each preference and unavailable protocol states. |
| Custom DNS | `ui/SettingsScreen.kt` | DNS off, Cloudflare, Google, Quad9, AdGuard and custom IPv4/IPv6 fields; active resolver summary and reconnect hint. | Improve field validation, helper/error feedback and applied/pending state. |
| Split tunneling | `ui/SettingsScreen.kt` | Off, bypass selected apps, or only selected apps; app search, installed-app list and selection checkboxes. | Improve mode explanation, selected-app count, empty/loading states and touch targets. |
| Appearance | `ui/SettingsScreen.kt` | System/Dark/Light/AMOLED theme, six accent colors and animation toggle. | Redesign theme previews and explain motion preference scope. |

## 3. Existing connection states

These are states within Home, not separate navigation destinations.

| State | Source behavior | Required visual treatment |
|---|---|---|
| Disconnected / IDLE | "NOT PROTECTED", idle dial, connect action, selected server or no-server prompt. | Clear primary action and server choice; do not imply protection. |
| Preparing | Profile retrieval and preparation; detail text from controller. | Progress indication and clear step/status copy. |
| Connecting | Protocol engine starting; connect dial animates. | Distinct progress state and safe disconnect action. |
| Authenticating | Engine authentication state. | Explain what is happening without exposing credentials. |
| Reconnecting | Automatic retry state. | Show retry state and actionable error context. |
| Connected | "PROTECTED", session timer, selected server, live download/upload and graph. | Strong but restrained protected state with truthful live metrics. |
| Disconnecting | "DISCONNECTING", stop request in progress. | Prevent duplicate actions where appropriate and show real stop progress. |
| Error | Error banner with dismiss and retry where permitted. | Inline recovery guidance, error-specific actions and readable long messages. |

## 4. Existing dialogs, sheets and system flows

- VPN authorization is a system-owned Android activity launched through `VpnService.prepare()`.
- Profile import uses Android's document picker via `OpenDocument`.
- Notification permission is requested on Android 13+.
- No dedicated app-owned server-details destination or onboarding flow was identified in the inspected screen/navigation sources.
- No dedicated server-details bottom sheet or full-screen server-detail page was identified.
- The current About content is a small section in the Settings hub, not a separate About screen.

## 5. Requested screens/features not present as distinct current screens

| Requested experience | Current status | Recommendation |
|---|---|---|
| Splash screen | No custom Compose splash screen identified. Android launch theme exists. | Use Android SplashScreen API/native launch theme; avoid adding a fake delay. |
| Onboarding | Not present. | Add only if it explains permission, server selection and connection in a short, skippable flow. |
| Server details | Added as a real-data bottom sheet from server rows. | Shows country/city, server name, protocol, transport, host, port, measured reachability and source; Connect/Switch calls the existing controller. |
| Country and city detail pages | Country groups exist inline; no separate country/city pages. | Keep browsing fast; use expandable groups or drill-in only if the dataset justifies it. |
| Connection statistics page | Activity tab shows live session and history, but not a dedicated detailed session view. | Improve Activity and optionally add session detail if the data model supports it. |
| Privacy & data | Added as a dedicated information page. | Describes Android VPN authorization, local preferences/history/profile storage and next-connect behavior. It explicitly avoids no-logs/anonymity claims. |
| About page | Added as a dedicated Settings page. | Shows app version, actual OpenVPN/WireGuard engine descriptions and the OneVpnServer data source. |
| Dedicated error/loading pages | Inline banners, progress indicators, empty states and snackbars exist. | Standardize component treatment and copy; do not replace with fake states. |

## 6. Important interactions to preserve

- Connect selected server, connect Smart Fastest and disconnect from the home dial.
- Open Locations from the Home server card.
- Select a server and return to Home after selection.
- Search by country, city, server name and host.
- Filter by UDP/TCP, OpenVPN/WireGuard and favorites.
- Expand/collapse country groups.
- Add/remove favorites and remove imported profiles.
- Run server sync and latency probes.
- Import .ovpn and .conf profiles through Android document picker.
- Choose VPN protocol and transport preferences.
- Choose DNS preset/custom DNS and apply on next connection.
- Configure split tunneling in bypass or allow-only mode.
- Change theme, accent and animation preference.
- View live session values and completed session history.
- Clear history and show sync/error feedback.
- Android Back behavior from Settings subpages and non-home tabs.

## 7. Suggested implementation order after Phase 1 approval

1. Shared design tokens, typography, spacing, shapes and reusable controls.
2. App shell, bottom navigation, page headers and system-bar behavior.
3. Home screen across all real connection states.
4. Locations, server search, grouping and server detail experience.
5. Activity and history.
6. Settings hub and all existing settings subpages.
7. Missing About/onboarding/server-detail surfaces only where approved and supported by real app data.
8. Dialogs, empty/loading/error states, accessibility and reduced-motion pass.

**Inventory conclusion:** the redesign branch now includes the four core tabs, existing settings pages, a dedicated About page, a privacy/data page and a server-details bottom sheet. Splash remains Android's native launch experience; no artificial splash delay or compulsory onboarding screen was added.
