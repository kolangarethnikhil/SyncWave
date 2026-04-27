# Design System Specification: Cinematic High-Contrast

## 1. Overview & Creative North Star
**Creative North Star: "The Neon Noir Editorial"**

This design system is built to break the "standard app" mold by merging the high-energy aesthetics of social entertainment with the prestige of a luxury fashion editorial. We move away from the "boxy" nature of traditional UI by embracing **Cinematic Asymmetry** and **Aggressive Contrast**.

The experience should feel like a high-end film credit sequence: bold, rhythmic, and intentional. We reject the generic grid in favor of a layout that breathes through massive negative space and "heroic" typography. Every screen should feel like a curated frame, where the OLED black provides an infinite void for the energetic yellow and crisp white to dance upon. The default spacing is `3` for a spacious, editorial feel, aligning with the negative space philosophy.

---

## 2. Colors & Surface Architecture

### The Palette
We utilize a concentrated palette to maintain a "premium-active" vibe.
- **Background (`#000000`)**: Our canvas. A deep, pure black that preserves OLED battery life and provides the starkest contrast.
- **Primary Yellow (`#dea327`)**: The "Pulse." Used exclusively for moments of high intent, CTAs, and active states. This is updated from the previous `#ffdd73` / `#fccd16` to reflect the new `secondary_color_hex`.
- **Crisp Neutrals**: Using `surface-container` tiers to create depth without lines.

### The "No-Line" Rule
**Explicit Instruction:** 1px solid borders for sectioning are strictly prohibited. Boundaries must be defined solely through:
1. **Background Shifts:** Placing a `surface-container-high` card against a `surface-container-low` background.
2. **Vertical Rhythm:** Using extreme white space to denote the end of a content block.
3. **Tonal Transitions:** Subtle gradients that guide the eye rather than trapping it in a box.

### Surface Hierarchy & Nesting
Treat the UI as a series of physical, floating layers.
*   **Base Layer:** `surface` (`#000000`) — The infinite void, sourced from `primary_color_hex`.
*   **Section Layer:** `surface-container-low` (`#131313`) — For grouping related content.
*   **Object Layer:** `surface-container-high` (`#1f1f1f`) — For interactive cards and secondary modules.
*   **Feature Layer:** `surface-container-highest` (`#262626`) — For elements that require immediate tactile focus.

### The "Glass & Gradient" Rule
To elevate beyond flat design, use **Glassmorphism** for floating navigation bars or overlays. Use a `surface` color at 60% opacity with a `40px` backdrop-blur.
**Signature Texture:** Primary CTAs should not be flat. Apply a subtle linear gradient from `primary` (#dea327) at the top-left to `primary-container` (#dea327 with suitable opacity/lightness adjustment) at the bottom-right for a "liquid gold" finish.

---

## 3. Typography: Bold Precision
We use **Inter** exclusively, but with an editorial lens. The hierarchy is designed to be "Top-Heavy."
The `headline_font`, `body_font`, and `label_font` are all set to `inter` as specified in the theme.

*   **Display (lg/md/sm):** 3.5rem to 2.25rem. *Rules:* Bold weight, -0.04em tracking. Used for hero moments and big social numbers.
*   **Headline (lg/md/sm):** 2rem to 1.5rem. *Rules:* Semi-bold, -0.02em tracking. These act as the "anchors" for every page.
*   **Title & Body:** Inter Regular/Medium. *Rules:* 1rem to 1.125rem. Use `on-surface-variant` (`#ababab`) for body text to keep the visual focus on the primary headlines.
*   **Label (md/sm):** 0.75rem. All-caps for "Category" labels with +0.05em tracking to ensure legibility against the dark background.

---

## 4. Elevation & Depth: Tonal Layering
Traditional shadows are a fallback, not a standard. We communicate elevation through light, not darkness.

*   **The Layering Principle:** Instead of a shadow, place a `surface-container-lowest` (#000000) card on top of a `surface-container-low` (#131313) background to create a "recessed" look.
*   **Ambient Shadows:** For floating elements (like FABs), use a shadow color derived from the primary yellow (`#dea327`) at 8% opacity with a 32px blur. This creates a "glow" rather than a shadow, reinforcing the energetic atmosphere.
*   **The "Ghost Border":** If a border is required for accessibility, use `outline-variant` at **15% opacity**. It should be felt, not seen.

---

## 5. Components

### Buttons
*   **Primary:** High-energy Yellow gradient. The roundedness is set to `3` (maximum, pill-shaped) in the theme, which is reflected in the `20dp (xl) corner radius`. Typography: `label-md` bold, all-caps.
*   **Secondary:** Glass-style. `surface-container-highest` at 40% opacity with a subtle white "Ghost Border."
*   **Tertiary:** Pure text in `primary` yellow (`#dea327`), no container, used for low-priority actions.

### Cards & Lists
*   **Structure:** No dividers. Use `24px` of vertical padding between items, aligning with the spacious `spacing: 3` value.
*   **Radius:** Always `1.5rem` (xl / 20dp-24dp) for cards to maintain the premium, friendly-yet-structured feel, which aligns with the `roundedness: 3` value.
*   **Interaction:** On tap, cards should subtly scale (0.98x) rather than changing color.

### Input Fields
*   **Style:** Minimalist underlines or "Soft Wells." Use `surface-container-low` as the base.
*   **Active State:** The bottom border transforms into a `2px` `primary` yellow (`#dea327`) line.
*   **Error State:** Use `error` (#ff7351) text only; do not turn the entire box red to avoid breaking the "Noir" aesthetic.

### Additional Signature Component: The "Cinematic Scroller"
Horizontal carousels where the center item is `surface-bright` and the side items are `surface-dim` at 50% scale, creating a focus-lens effect common in high-end streaming apps.

---

## 6. Do's and Don'ts

### Do:
*   **Do** use extreme scale. A headline can be massive if the body text below it is small and clean.
*   **Do** use "True Black" (`#000000`) for the deepest background layers to let the Yellow pop, matching the `primary_color_hex`.
*   **Do** lean into asymmetry. Align text to the left while keeping action buttons floated to the right to create visual tension.

### Don't:
*   **Don't** use grey dividers. They clutter the UI and look "cheap."
*   **Don't** use pure White (`#FFFFFF`) for long-form body text; use `on-surface-variant` to reduce eye strain.
*   **Don't** use traditional "Material" drop shadows. Stick to tonal layering and soft ambient glows.
*   **Don't** crowd the edges. Respect a minimum `24px` screen margin to maintain the "Cinematic" feel, reinforcing the `spacing: 3` value.