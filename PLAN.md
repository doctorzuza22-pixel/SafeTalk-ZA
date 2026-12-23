# SafeTalk ZA — Build & Product Plan

## Release target: 0.3.1
- Use the supplied purple shield + chat bubble + rainbow-heart artwork without redesign.
- Launcher icon: symbol only, centered with safe padding; adaptive and legacy Android launcher resources.
- Splash: full supplied SafeTalk ZA logo on white.
- Home: purple theme, five bottom destinations only (Home, Talk, Safety, Locker, Help); Community is reached inside Talk.
- Replace placeholder glyphs in navigation and key actions with Material icons.
- Keep home content vertically scrollable on compact devices; emphasize Panic / I Need Help and explain its action.
- Add a global Quick Exit control that immediately switches to a neutral weather-style screen.

## Acceptance checks
- Confirm launcher icon resource references and Android adaptive icon declarations.
- Confirm splash uses the full wordmark artwork on a white background.
- Confirm exactly five navigation destinations and no Community bottom tab.
- Confirm Talk provides an entry to Community.
- Confirm home uses a scrollable list and the panic CTA includes helper text.
- Confirm Quick Exit changes to a neutral screen without network or permission requests.
- Run the Android debug build; install and visually verify icon masking, splash and small-screen layout on physical Android devices before public release.

## Safety and release notes
- Quick Exit is a visual screen switch, not a guarantee that app history, notifications, recents thumbnails, network logs or device monitoring are hidden.
- Emergency actions continue to open the phone dialler; no automatic alert or location sharing is added.
- Services not connected to verified partners remain clearly marked as planned or unavailable.
