# Ehviewer Pro Max — DESIGN.md

> Flexible visual reference for the personal HONOR GT Pro / Android 17 build. Use it to keep the app coherent, but adapt or change any rule when a better-looking, clearer, smoother design serves the first release.

## Product feeling

**Porcelain Petal / 瓷白花笺**: a polished, gentle, storybook-like interface with a grown-up sense of restraint. It should feel like a beautifully made reading journal: warm, calm, tactile, and easy to use. Cute details are welcome; childish decoration is not.

## Visual hierarchy

1. Content first: gallery covers, titles, reader pages, and download progress remain the visual focus.
2. Clear actions: one primary action per context; secondary actions stay quieter and never compete with it.
3. Consistent surfaces: porcelain/cream background, white or warm raised cards, quiet dividers, and a restrained petal accent.
4. Details last: lilac for secondary state, champagne gold only for tiny highlights, and no decorative sparkle behind functional text.

## Color tokens

| Token | Value | Use |
|---|---|---|
| Petal rose | `#B44978` | Main action, selected state, focus |
| Deep petal | `#87365D` | Strong emphasis |
| Rose on dark | `#D47AA2` | Dark/AMOLED active state |
| Mist lilac | `#B99AD9` | Secondary state and gentle highlights |
| Champagne | `#D6AD62` | Tiny ornamental accent only |
| Porcelain | `#FFF9F6` | Light page background |
| Blush | `#FFF1F6` | Selected/soft section surface |
| Main ink | `#342B31` | Primary text |
| Muted ink | `#776A73` | Secondary text |

Use Android resource tokens when they help consistency, but adjust individual screens when a stronger visual result calls for it. Keep Simplified Chinese comfortable to read.

## Shape, spacing, and typography

- Use a 4dp spacing rhythm. Common gaps are 8, 12, 16, and 24dp.
- Main cards use roughly 14–20dp corners; controls use 14–18dp; chips are pill-shaped. Avoid nested cards.
- Prefer a quiet hairline or a soft shadow; do not stack heavy borders and heavy shadows.
- Keep touch targets at least 48dp and preserve dense metadata where it helps browsing.
- Use the device's stable Chinese sans-serif. Screen title 22–24sp, section title 16–18sp, body 14–16sp, metadata 12–13sp.

## Frosted glass

- Use only for small floating surfaces such as the gallery search dock or a compact filter surface.
- The current implementation is **glass-inspired**, using a translucent theme-matched tint, a thin edge highlight, and soft elevation. It is not true live backdrop blur; do not describe it as such.
- Keep the surface about 86–92% opaque so text stays readable over changing content. Keep the edge brighter than the fill, but barely visible.
- Light: porcelain-white tint. Dark: warm plum-charcoal tint. AMOLED: near-black tint.
- Real-time blur is a later, optional enhancement. It must have a graceful solid-tint fallback and pass scroll, battery, heat, and memory checks on the HONOR GT Pro before use.
- Never blur the reader page, gallery covers, or long scrolling lists. Do not use always-running WebGL shaders or snapshot-blur tricks in the gallery.

## Motion and tactile feedback

- Normal transitions: 160–220ms; interruptible, quiet, and consistent.
- Use fade/slide/scale only when they explain a state change. Keep touch feedback immediate.
- No long intro sequence, constant floating particles, bounce on every tap, shimmer overload, or animation that blocks image scrolling.

## Screen rules

- **Home/navigation:** preserve every existing destination, menu ID, avatar/background editing action, and navigation state. The drawer may use a quiet tinted overlay and one clear active state.
- **Gallery/search:** the cover is the hero. Keep title, uploader, category, rating, date, page count, download, and favorite states legible and compact. Preserve list/grid choices, pagination, sorting, filters, saved searches, tag selector, and image loading.
- **Detail:** make title, uploader, rating, tags, previews, comments, favorite, and download actions easy to scan; do not hide existing actions for visual simplicity.
- **Reader:** near-black immersive canvas, fast gestures, accurate progress restore, and minimal chrome. No decorative glass above page images.
- **Downloads/history/favorites:** show status and progress clearly; preserve queue, cancel/resume, batch actions, sorting, and labels.
- **Sign-in/settings:** make inputs and account status unambiguous; preserve cookie/WebView login paths, preference keys, and network controls.

## Engineering guardrails

- This is a personal-use build for HONOR GT Pro / Android 17 / Simplified Chinese, not a multi-device commercial redesign.
- Make presentation changes in useful slices, and adapt the visual rules whenever the screen needs a better solution. Do not rewrite navigation, request logic, database, authentication, download, parser, DNS, Hosts, proxy, or TLS behavior for visual reasons.
- Existing Java and View-based screens may be restyled incrementally. Kotlin/Compose may be introduced only where it does not break lifecycle, state restoration, gestures, or existing domain logic.
- Do not replace a real action with a demo screen, sample data, or a decorative placeholder.

## Design reference library

These are inspiration and evaluation sources, not code or asset dependencies:

- [Refero Styles](https://styles.refero.design/) — compare real product design systems across color, typography, spacing, and components. Borrow the discipline of a coherent system, not a site's identity.
- [Scrolltide](https://scrolltide.co/) — study cinematic pacing, component transitions, and motion references. Translate them into short native transitions; do not port web scroll choreography wholesale.
- [Scroll Shaders](https://scrollshaders.com/) — study light, grain, mesh, waves, and glass material references. Prefer static Android gradients and subtle edge treatments over always-running WebGL.
- [CTA Gallery](https://cta.gallery/) — study button and call-to-action hierarchy. Map the principle to search, download, favorite, and confirmation actions.
- [Footer Design](https://footer.design/) — study typographic, grid, card, and compact information layouts. Translate those principles into settings groups, detail metadata, and screen-end states rather than a literal web footer.

## Quality bar

A screen is not done because it is pink. It is done when hierarchy is obvious, Chinese is comfortable to read, spacing is deliberate, touch targets feel right, dark/AMOLED themes still belong to the same system, and every original action still works. Visual polish must never be paid for with broken behavior or sluggish scrolling.
