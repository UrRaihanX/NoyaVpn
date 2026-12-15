# NoyaVPN Design System

**Platform:** Android native, Jetpack Compose + Material 3  
**Product mode:** Operate  
**Direction:** Quiet premium utility, dark-first, high clarity, one memorable connection control.

## Design principles

1. The VPN state is the primary information. Never make a disconnected or connecting state look protected.
2. The connection dial is the signature visual. Keep other surfaces restrained.
3. Use typography and spacing before adding another card or border.
4. Cyan means action/focus, emerald means a confirmed connected state, amber means attention/retry, and rose means an error.
5. Never invent latency, traffic, server location, security status or protocol details.
6. Respect Android conventions, touch targets, font scaling, screen readers and reduced motion.

## Color tokens

The palette is defined in `ui/Theme.kt` and exposed through `Ov`. Components must consume semantic tokens rather than hardcoded hex values.

| Token | Dark | Light | Purpose |
|---|---|---|---|
| background | #060B18 | #F3F6FC | App canvas |
| surface | #0C1424 | #FFFFFF | Primary content surface |
| raised | #131D36 | #E9EFFA | Selected/raised surface |
| line | #22304F | #D3DCEE | Divider and outline |
| text | #E8F0FF | #0B1426 | Primary text |
| dim | #93A4C8 | #445271 | Secondary text |
| faint | #6C7EA3 | #6F7E9E | Tertiary metadata |
| accent | #22D3EE | #0891B2 | Primary action, focus, selection |
| onAccent | #04101C | #FFFFFF | Text/icon on accent |
| emerald | #34D399 | #059669 | Confirmed connected/success |
| amber | #FBBF24 | #B45309 | Warning/reconnecting |
| alert | #FB7185 | #E11D48 | Error/destructive |

AMOLED: background #000000, surface #0B0B0D, raised #16161A, line #26262C. Accent variants are Cyan, Blue, Violet, Pink, Amber and Lime. Keep semantic success/warning/error colors independent of the user-selected accent.

## Typography

- Primary interface: Android default sans-serif. It is optimized for scanning and variable font scaling.
- JetBrains Mono: reserved for protocol/technical values, endpoint-like strings and selected telemetry where fixed-width alignment helps.
- Headline: 26sp / 32sp, semibold.
- Title: 17sp / 23sp, semibold.
- Small title: 15sp / 21sp, semibold.
- Body large: 16sp / 24sp.
- Body: 14sp / 21sp.
- Supporting body: 13sp / 19sp.
- Labels: 12sp / 16sp; compact metadata 11sp / 15sp.
- Sentence case is the default. Avoid long all-caps strings and excessive tracking.

## Spacing

Use a 4dp base grid:
- 4dp: icon/text micro-gap
- 8dp: related controls
- 12dp: compact group spacing
- 16dp: standard content inset and panel padding
- 20dp: primary screen inset
- 24dp: section spacing
- 32dp: major section separation

Use consistent horizontal screen insets. Respect system bars and IME insets.

## Shapes and elevation

- Small controls/chips: 10–12dp.
- Standard panels/cards: 14–16dp.
- Signature connection surface: 24dp or circular.
- Bottom sheets/dialogs: Material 3 defaults, with clear hierarchy.
- Avoid placing every item in a card. Use simple rows and spacing for related settings.
- Prefer tonal surface separation and one-pixel outlines to generic drop shadows.

## Icons

Use Material Icons Extended/vector icons with consistent stroke/weight. Every icon-only action needs a descriptive contentDescription. Country flag emoji may remain as server metadata for now, but must not be the only accessible country identifier.

## Buttons and touch

- Primary action: accent fill, high contrast, minimum 48dp height.
- Secondary action: transparent/tonal or outlined, not visually equal to the primary action.
- Destructive actions: alert semantic color and explicit confirmation.
- Interactive targets: 48dp preferred, never below 44dp where practical.
- Provide pressed/selected/disabled/loading feedback. Don't disable actions without explaining why.

## Cards and rows

- Use cards for independent information groups, not as a default wrapper for every row.
- Server rows prioritize country/server name, protocol/transport and measured latency.
- Distinguish selected and connected servers through state text/semantics, not color alone.
- Loading and empty states must explain what is happening and what the user can do.

## Navigation

- Four stable top-level destinations: Home, Locations, Activity, Settings.
- Settings subpages retain an explicit Back affordance and Android Back behavior.
- Preserve selected tab state across recomposition.
- Page transitions are short and disabled when ambient animations are off.

## Reusable components

Existing shared components:
- `Panel`, `SectionLabel`, `PageHeader`
- `NavRow`, `ChoiceRow`, `SwitchRow`
- `Hint`, `ReconnectBanner`, `ProtocolBadge`, `PingLabel`
- `ConnectDial`, `SpeedGraph`, `SignalBars`

Add new shared components only when at least two screens need the same interaction and visual behavior. Avoid duplicated bespoke versions.

## Themes

- System: follow the OS theme.
- Dark: midnight navy.
- AMOLED: black canvas with separated dark surfaces.
- Light: pale blue-grey canvas and white surfaces.
- Validate all semantic colors in every theme. Do not assume a dark-mode color is legible on light surfaces.
- Persist theme/accent using the existing Settings model. Do not change preference keys.

## Content and data truth

- “Protected” is shown only for `Stage.CONNECTED`.
- Server latency is a reachability measurement from the existing probe, not a guaranteed VPN handshake time.
- Speed and totals come only from engine traffic events.
- DNS and split tunneling copy must describe their real apply-on-next-connect behavior.
- Do not claim kill switch, audited no-logs, encryption guarantees or leak protection unless those features are implemented and verified.
