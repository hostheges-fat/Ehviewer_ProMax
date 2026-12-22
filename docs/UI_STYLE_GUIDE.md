# Ehviewer Pro Max — Porcelain Petal Design Guide

> This is a single visual system for the personal HONOR GT Pro build. The launcher icon, home, gallery/search, detail, downloads, settings and reader must look like parts of one app—not separate screens with unrelated pink accents.

## 1. Art direction

**Name:** Porcelain Petal / 瓷白花笺  
**Mood:** soft, polished, warm, storybook-like, calm and feminine without becoming childish.  
**Visual signature:** porcelain-cream surfaces, berry-rose actions, mist-lilac secondary accents, tiny champagne-gold highlights, restrained sparkle motifs.

The interface must feel deliberately designed. Avoid default Material teal/purple, random gradients, generic dashboard cards, excessive outlines, noisy decorations, emoji icons, and mixing unrelated corner radii.

## 2. Color tokens

Use named Android color resources or theme attributes; do not sprinkle raw hex values across layouts.

| Token | Light | Use |
|---|---|---|
| Petal primary | `#B44978` | Primary action, selected navigation, active tab, focus state |
| Petal dark | `#87365D` | Pressed/strong emphasis, dark-theme primary |
| Mist lilac | `#B99AD9` | Secondary action, filter state, subtle highlights |
| Champagne | `#D6AD62` | Tiny decorative details only; never body text |
| Porcelain | `#FFF9F6` | Main light background |
| Blush surface | `#FFF1F6` | Soft section background |
| Card surface | `#FFFFFF` | Cards and dialogs |
| Main ink | `#342B31` | Primary text |
| Muted ink | `#776A73` | Secondary text |
| Soft divider | `#EADFE5` | Hairline separators |
| Error | existing semantic error red | Errors only |

Rules:
- Rose is the signature, not a blanket fill. Most of the screen stays porcelain/white.
- Keep text contrast strong. Never use gold or pale lilac for small text.
- Reserve gradients for a few large, quiet surfaces; do not put gradients behind every card.
- Keep tag/category colors semantically distinct where the existing product relies on them.

## 3. Dark and AMOLED themes

Preserve the existing Light / Dark / Black theme choices and user preference behavior.

| Token | Dark / AMOLED direction |
|---|---|
| Background | warm plum-charcoal `#211A21` / true black for AMOLED |
| Surface | `#2D242D` / `#080808` |
| Raised surface | `#382B37` / `#111111` |
| Primary | softened rose `#D47AA2` |
| Secondary | lilac `#B99AD9` |
| Main text | `#F7EFF4` |
| Muted text | `#B8AAB4` |
| Divider | low-contrast warm gray/plum |

Do not invert the light palette mechanically. Keep the same petal/lilac identity while reducing glare. The reader should remain near-black and immersive.

## 4. Shape, spacing and elevation

- Use a 4dp spacing rhythm.
- Screen side inset: normally 20dp; compact list rows may use 16dp.
- Common gaps: 8 / 12 / 16 / 24dp.
- Main cards: 20dp radius; input and action surfaces: 14–16dp; chips: pill.
- Avoid nested cards inside cards.
- Prefer a subtle border or very soft elevation, not both at full strength.
- Minimum interactive target: 48dp.
- Align icons, baselines and control heights precisely.
- Preserve dense gallery information where it helps browsing; do not enlarge every row just to look airy.

## 5. Typography

- Simplified Chinese first. Use the device's stable system sans-serif fallback; do not bundle a decorative font for the first version.
- Screen title: 22–24sp, semibold.
- Section title: 16–18sp, semibold.
- Main body: 14–16sp.
- Secondary metadata: 12–13sp, muted ink.
- Numeric counters and download progress should use tabular alignment when practical.
- Keep line-height comfortable and avoid tiny gray labels.
- Use one icon family with consistent stroke weight; do not mix filled and outlined icon styles arbitrarily.

## 6. Shared component language

- **App bar:** porcelain surface, clear title, restrained back/action icons, no heavy colored slab.
- **Search field:** softly tinted surface, pill/rounded rectangle, visible clear and search affordances, clear focus state.
- **Primary button:** petal fill, white high-contrast label, comfortable height, subtle pressed scale/ripple.
- **Secondary button:** pale blush/lilac fill or thin outline; not competing with primary.
- **Filter/tag chip:** consistent pill, selected state uses petal or lilac tint, clear text contrast.
- **Cards:** rounded 20dp, consistent inner padding, quiet separators, no random shadow presets.
- **Dialog/bottom sheet:** same surface, radius and type scale as the rest of the app.
- **Empty/loading/error states:** warm, simple, helpful; avoid oversized illustrations that push content off-screen.

## 7. Screen-by-screen application

1. **Home / navigation:** set the shared surface, toolbar, drawer header, selected menu and account summary style. Preserve all existing navigation IDs and actions.
2. **Gallery list / search:** unify toolbar/search/filter/chips and list spacing. Keep high information density, scrolling performance, sort/filter/search behavior and image load pipeline.
3. **Gallery detail:** same typography, actions and surfaces; make gallery title, uploader, tags, rating and download actions easy to scan.
4. **Reader:** near-black canvas, nearly invisible chrome until needed, fast swipe/page interactions, precise progress feedback. Do not add blur or decorative layers above image content.
5. **Downloads / favorites / history:** consistent rows, clear progress/cancel states and touch targets; do not hide batch operations or sorting.
6. **Settings / sign-in:** calm grouped sections, clear descriptions and obvious input focus; preserve all preference keys, sign-in modes and cookie behavior.

Every screen must share the same tokens and components. Do not finish one pink home screen while the rest of the app still looks unrelated.

## 8. Motion and touch

- Typical transition: 160–220ms; interruptible and consistent.
- Use subtle fade/slide/scale only where it clarifies state change.
- No long intro animation, bouncing everywhere, shimmer overload or blocking transitions.
- Support system back, swipe gestures, keyboard and edge-to-edge insets on Android 17.
- Keep image scrolling, reading gestures and download interaction responsive.
- Respect reduced animation / system animation scale where applicable.

## 9. HONOR GT Pro / Android 17 checks

- Test the exact device and Android 17 target; do not expand to unrelated OEM matrices unless a real shared bug appears.
- Verify status/navigation bar colors, edge-to-edge insets, gesture navigation, display cutouts, keyboard resize, font scaling and dark mode.
- Verify launcher adaptive icon mask on the actual HONOR launcher.
- Check heat, battery drain, scrolling jank, image decode memory and reader responsiveness.
- Use Simplified Chinese labels and natural Chinese wording throughout the main experience.

## 10. Acceptance rule

The first visual pass is accepted only when Home, Gallery/Search, Detail, Downloads, Settings, Sign-in and Reader visibly belong to the same Porcelain Petal system. A matching icon alone is not a visual redesign. Preserve original features and network behavior while changing presentation only.


## 11. Frosted glass — restrained use

- Use glass as a small foreground accent: the gallery search dock, compact filter panels, and short-lived floating controls. Do not turn every card into glass.
- The first Android implementation uses a theme-aware translucent surface, a fine edge highlight, rounded geometry, and a soft shadow. This is a glass-inspired material, not true real-time backdrop blur.
- Keep the surface sufficiently opaque for legible Chinese text and icons. Never put low-contrast text over moving gallery covers or rely on blur to make text readable.
- Light glass should blend with porcelain; Dark glass with warm plum-charcoal; AMOLED glass with near-black. The same edge treatment must remain subtle in all three modes.
- Do not add continuous GPU blur, shader animation, or bitmap snapshot blur to scrolling gallery content. Consider real backdrop blur only for a small, stationary surface, with a non-blurred fallback and a measured HONOR GT Pro performance check.
- The reader canvas, gallery thumbnails, and long content surfaces stay clear and opaque. Content and touch response take priority over decorative effects.
