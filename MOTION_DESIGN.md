# NoyaVPN Motion Design

**Runtime:** Jetpack Compose Animation APIs and native Android interaction feedback  
**Character:** precise, calm, responsive. Motion explains a state change; it is not decoration.

## Motion principles

- State-driven: only animate from real `VpnUiState` and list/settings state.
- Interruptible: prefer Compose transitions/state animations over restart-on-every-frame keyframes.
- Fast feedback: the interface acknowledges taps immediately.
- Reduced motion: the Ambient animations preference disables looping dial/graph effects and page transitions. State text and color still update immediately.
- No motion may imply that a tunnel connected before the engine reports `Stage.CONNECTED`.

## Timing

| Interaction | Target |
|---|---:|
| Button press feedback | 100–160ms |
| Small color/state transition | 150–220ms |
| Filter/selection transition | 150–220ms |
| Tab fade enter | 220ms |
| Tab fade exit | 140ms |
| Dialog/sheet | Material 3 native default |
| Connection pulse cycle | 2.4s, only while connecting and ambient animations enabled |
| Connected halo breathe | 2.2s, only while connected and ambient animations enabled |

Use ease-out for entering feedback and ease-in-out for movement that settles into place. Avoid slow ease-in starts. Exit should generally be faster than entry.

## Connection dial

- Idle: static, calm outline.
- Preparing/connecting/authenticating: cyan progress/pulse, driven only by the actual stage.
- Reconnecting: warning/amber state.
- Connected: emerald ring and shield check, only after the engine reports connected.
- Disconnecting: amber state, no false success state.
- Error: visible error banner and explicit retry/dismiss actions.
- Screen-reader label announces action and current state.
- Press feedback scales the control to 0.97 with a low-bounce spring and returns smoothly on release.

## Navigation and lists

- Top-level tab changes use a short fade; disabled when Ambient animations is off.
- Country expansion animates content visibility/size to preserve spatial context.
- Do not stagger every row in large server lists. Keep scroll and tap response immediate.
- Avoid animating height repeatedly on high-frequency telemetry.
- Use `animateColorAsState` for small semantic color changes and `AnimatedContent` for discrete status text where it improves comprehension.

## Performance

- Keep Canvas drawing isolated from expensive composition work.
- Avoid per-second layout animation for traffic numbers.
- Keep infinite transitions scoped to the dial while connecting/connected.
- Do not add blur, large shadows or repeated animated gradients.
- Check on low-memory Android devices and during network activity.

## Accessibility

- Ambient animations can be disabled in Appearance.
- Disabled mode removes the dial's infinite pulse/rotation and tab transition.
- Never rely on animation or color alone to communicate connection state.
- Keep touch actions available while animations are running.
- Verify Android font scaling and TalkBack labels.

## Verification checklist

- [ ] Idle dial has no infinite animation.
- [ ] Connecting animation stops immediately when state changes.
- [ ] Connected treatment appears only on engine-confirmed connected state.
- [ ] Disconnecting/error states remain visually distinct.
- [ ] Page transition is absent when Ambient animations is off.
- [ ] Server selection and filters remain responsive during list updates.
- [ ] No animation blocks tap or back navigation.
