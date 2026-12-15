# NoyaVPN UI/UX Audit

**Audited ref:** `main`  
**Audited commit:** `c117beac5789e0cfe96ed118dd15975ef96b5649`  
**Product mode:** Operate (native VPN utility)  
**Original audit:** source-level review, no code changes in Phase 1.\n**Implementation branch:** `redesign/complete-ui-ux`

## 1. Overall assessment

NoyaVPN already has a recognizable dark-first visual foundation: midnight navy surfaces, cyan accent, a custom connection dial, JetBrains Mono for prominent headings/labels, and a custom color palette with dark, AMOLED and light variants. The app is functional and has more than a single home screen.

The main opportunity is not to add decoration. It is to make the interface feel like one coherent premium product: clearer hierarchy, less repeated card framing, more deliberate typography, better server browsing, stronger status communication, and consistent accessibility/motion behavior.

The memorable visual element should remain the connection experience. The rest of the UI should be quiet, structured and exceptionally clear.

## 2. Current design foundation

### Existing palette

The audited `ui/Theme.kt` defines a `Palette` with background, surface, raised surface, line, primary text, secondary text, faint text, accent, on-accent, success, warning and alert roles.

| Token | Current dark navy | Current light |
|---|---|---|
| Background | #060B18 | #F3F6FC |
| Surface | #0C1424 | #FFFFFF |
| Raised | #131D36 | #E9EFFA |
| Border/line | #22304F | #D3DCEE |
| Main text | #E8F0FF | #0B1426 |
| Secondary text | #93A4C8 | #445271 |
| Faint text | #6C7EA3 | #6F7E9E |
| Cyan accent | #22D3EE | #0891B2 |
| Success | #34D399 | #059669 |
| Warning | #FBBF24 | #B45309 |
| Error | #FB7185 | #E11D48 |

AMOLED mode switches the background to pure black. Accent options also include blue, violet, pink, amber and lime.

### Existing typography

- JetBrains Mono is bundled and used for headline/title/label styles.
- Body text primarily uses the default sans-serif.
- Several label styles are 10sp or 11sp; bodySmall is 12sp.
- The visual voice is technical and distinctive, but using monospaced typography for many labels and titles can make scanning and long-form reading less comfortable.

### Existing component patterns

- Material 3 navigation bar, cards, buttons, chips, text fields, checkboxes, switches and progress indicators.
- Custom Canvas connect dial and speed graph.
- Reusable `Panel`, `SectionLabel`, `PageHeader`, `NavRow`, `ChoiceRow`, `SwitchRow`, `Hint`, `ProtocolBadge`, `PingLabel` and signal bars.
- Rounded card/panel treatment appears repeatedly across Home, Locations, Activity and Settings.

## 3. Findings by priority

### P0 — Functional truth and trust

| Finding | Evidence | Recommendation |
|---|---|---|
| Settings About copy named `NoyaVpnServer`, while the server source is `OneVpnServer`. | `ui/SettingsScreen.kt`, `data/ServerRepository.kt`, README. | **Addressed:** About page now identifies `UrRaihanX/OneVpnServer`. |
| Smart Fastest uses TCP reachability probes, and non-TCP servers may fall back to ports 443/80. This is not necessarily VPN handshake latency. | `data/ServerRepository.kt` ping implementation and `ui/MainViewModel.kt` Smart Fastest selection. | Describe this as measured reachability/latency unless a real tunnel handshake metric is implemented. Never present synthetic or assumed latency. |
| Custom DNS IPv6 validation is permissive. | `data/ConfigTools.kt` `isValidDns`. | Use a real IPv6 parser in a separate, tested correctness change. Do not make the UI claim an address is valid solely from the current character check. |

### P1 — Core interaction and accessibility

| Finding | Evidence | Recommendation |
|---|---|---|
| The custom connect dial lacked an explicit semantic label/role. | `ui/Widgets.kt` `ConnectDial`. | **Addressed:** state description, action label and button role added; actual click still calls the existing ViewModel/controller action. |
| Transport tabs were custom 40dp-high clickable boxes without selected semantics. | `ui/LocationsScreen.kt` `TransportTabs`. | **Addressed:** target height raised to 48dp and selected state/action label semantics added. |
| Accent swatches are clickable columns; selection is primarily visual. | `ui/SettingsScreen.kt` AppearancePage. | Give each swatch an accessible name and selected state, and ensure the whole target is comfortably tappable. |
| Some labels are 10sp/11sp and faint text relies on subdued colors. | `ui/Theme.kt`. | Recheck contrast in dark, AMOLED and light modes. Keep secondary metadata readable and allow font scaling without clipping. |
| Home status detail was constrained to a fixed 18dp height. | `ui/HomeScreen.kt` StatusHeader. | **Addressed:** flexible height, two-line maximum and ellipsis replace the fixed-height clipping behavior. |
| History clear action was immediate when sessions exist. | `ui/ActivityScreen.kt`. | **Addressed:** confirmation dialog now explains that active VPN is unaffected. |

### P2 — Visual hierarchy and product completeness

| Finding | Evidence | Recommendation |
|---|---|---|
| Home is centered around the connect dial, but the header, server card, Smart Fastest button and traffic card compete for attention. | `ui/HomeScreen.kt`. | Establish one clear connection action, one concise server selector and secondary telemetry. Keep the connection dial as the signature element. |
| Locations combines a header, search, transport tabs, horizontally scrolling chips and nested expandable country cards. | `ui/LocationsScreen.kt`. | Simplify filter hierarchy, clarify active filters, improve server-row scanning and preserve efficient one-hand browsing. |
| Country flags are rendered as text emoji. | `ui/LocationsScreen.kt`, `data/ServerRepository.kt`. | Consider consistent vector flag assets or neutral country marks; provide country names to assistive technology. |
| Repeated bordered cards/panels create a uniform visual rhythm. | All inspected screen files. | Use surfaces only when they communicate grouping or elevation. Let spacing, alignment and typography structure simpler sections. |
| Activity history has no individual session detail or grouping. | `ui/ActivityScreen.kt`. | Improve date/time hierarchy and totals first; only add details if the underlying data supports them. |
| About is a small Settings section; there is no separate onboarding or server-detail screen. | `ui/SettingsScreen.kt`, `ui/AppRoot.kt`. | Add these as deliberate product surfaces only when they have useful real content. |

### P3 — Motion consistency

| Finding | Evidence | Recommendation |
|---|---|---|
| Connect dial has color/halo/pulse animation and infinite loops. | `ui/Widgets.kt`. | Keep motion tied to actual connection state and ensure no false connected/protected impression. |
| Home status and error banner, tab transitions and country expansion animate separately. | `ui/HomeScreen.kt`, `ui/AppRoot.kt`, `ui/LocationsScreen.kt`. | Define a small native Compose motion language with consistent enter/exit timing and easing. |
| The animation preference gates selected dial/graph loops but not all screen/list transitions. | `ui/Theme.kt`, `ui/Widgets.kt`, screen composables. | Decide whether the setting means "ambient animations" or "reduce motion across the app"; label it accurately and respect Android animator/reduced-motion settings. |
| No spring-based motion system or motion specification is documented. | Inspected UI source. | Add purposeful Compose spring/tween guidance; prioritize transform/alpha and avoid animating expensive layout properties unnecessarily. |

## 4. Screen-by-screen critique

### Home

**Strengths**
- Connection status is prominent.
- The dial is a recognizable product-specific visual anchor.
- Server selection and Smart Fastest are both accessible.
- Traffic values are driven by controller events, not hardcoded demo values.
- Error recovery offers retry and dismiss actions.

**Weaknesses**
- Several stacked blocks and cards create a long vertical page.
- The connect dial's action is visually implied but should be more explicit to screen readers.
- Status detail may clip at larger font sizes or with longer messages.
- Live telemetry should remain secondary to connection state and selected server.

**Direction**
A calm, premium connection cockpit. Show protection state, one primary action, selected location/protocol and concise live metrics. Use a strong visual treatment only around the connection action.

### Locations

**Strengths**
- Search supports country, city, name and host.
- Protocol, transport and favorites filters exist.
- Countries are grouped and can be expanded.
- Server rows show protocol, transport, ping and favorites.

**Weaknesses**
- Multiple filter layers compete vertically.
- Expandable country cards can become long nested lists.
- Flag emoji rendering is not fully consistent across Android fonts.
- No dedicated server detail experience.

**Direction**
A fast server browser with a clear search-first hierarchy, visible active filters, concise country groups and server rows that expose the most useful facts without clutter.

### Activity

**Strengths**
- Live session duration and real traffic totals are available.
- Session history is persisted and capped.
- Aggregate session/time/data metrics are shown.

**Weaknesses**
- The clear action is destructive without a confirmation step.
- Summary metrics and history rows could have clearer typographic hierarchy.
- No empty/loading/error component system is documented across this screen.

**Direction**
A readable activity timeline with a compact live-session summary and useful historical grouping. Keep data grounded in the existing session model.

### Settings

**Strengths**
- Protocol, transport, DNS, split tunneling and appearance settings are already implemented.
- Explanatory copy describes many settings.
- Pending reconnect state is communicated.
- Profile import is available.

**Weaknesses**
- The Settings hub mixes connection behavior, appearance, profile management and About in a single long page.
- About source repository label is inconsistent with the actual source.
- No dedicated privacy/security information page.
- DNS custom input needs stronger validation feedback and applied/pending clarity.

**Direction**
Organize around Connection, Network, App behavior, Appearance and About. Use progressive disclosure for advanced settings and preserve plain-language explanations.

## 5. Proposed visual direction for the redesign

- **Mode:** Operate. Clarity and trust outrank decorative expression.
- **Base:** retain a midnight navy / near-black foundation, but rationalize surface levels and border contrast.
- **Accent:** electric cyan for primary actions and focus; green only for a verified connected state; amber for reconnect/warning; red for errors.
- **Typography:** use a highly legible sans-serif for most interface text; reserve JetBrains Mono for technical values, endpoint/latency metadata and selected numerical readouts.
- **Spacing:** use a consistent 4dp base scale with deliberate 8/12/16/24/32dp group rhythm.
- **Shapes:** reserve larger radii for the main connection surface and sheets; use simpler row/group treatments elsewhere.
- **Icons:** consistent Material Symbols/vector icon style with content descriptions; avoid emoji as interface icons.
- **Motion:** short state feedback, coherent page transitions, interruptible list/selection changes and reduced-motion support.
- **Content:** sentence case, plain language, no fake server facts, no fabricated security claims and no mock connection state.

## 6. Quality checklist for implementation

- [ ] Every existing screen and Settings subpage uses the shared design tokens.
- [ ] Home states are driven only by `VpnUiState`.
- [ ] Connect/disconnect continues to call the existing controller.
- [ ] Server data, latency and traffic remain real values.
- [ ] Search, filters, favorites, imports and selection continue to work.
- [ ] DNS, protocol, transport and split tunneling preferences remain persisted.
- [ ] Dark, AMOLED and light themes are reviewed.
- [ ] Touch targets are at least 44dp where practical.
- [ ] Contrast and large-font behavior are checked.
- [ ] Screen-reader labels and selected states are present.
- [ ] Destructive actions have confirmation or undo.
- [ ] Reduced-motion behavior is consistent.
- [ ] Empty, loading, offline, timeout and error states are reviewed.
- [ ] No VPN engine, service, permission or backend logic is removed or mocked.
- [ ] CI release build and physical-device smoke tests pass.

## 7. Audit limitations

This is a source-level review of the remote `main` branch. A local clone was blocked by outbound DNS failure, so the local working tree could not be inspected. The GitHub Actions release build passed on the audited commit, but no emulator/physical-device visual inspection, accessibility scanner run, network-condition test or live OpenVPN/WireGuard connection test was performed in this phase. UI judgments are therefore based on the Compose source, not screenshots from a running device.

**Implementation update:** the redesign branch now includes the documented design and motion systems, a server-detail sheet, About and Privacy & data pages, clearer typography, connection-control semantics, larger server filters, history-clear confirmation, reduced-motion-aware tab transitions, and stricter literal IPv6 DNS validation with unit tests. CI build and device-level behavior remain subject to the final verification results.
