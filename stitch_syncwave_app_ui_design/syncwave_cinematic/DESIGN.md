# Design System Specification v1.0

## 1. Overview & Creative North Star: "The Cinematic Social"
This design system is engineered to move away from the sterile, modular feel of traditional SaaS platforms. Our North Star is **The Cinematic Social**—an aesthetic that treats the interface as a dark theater where content is the protagonist and the UI is the atmosphere.

By leaning into OLED blacks (`#0A0A0F`) and high-contrast typography, we create an editorial experience that feels premium and immersive. We break the "template" look through intentional asymmetry: using wide margins, varied text alignments, and overlapping elements that suggest depth rather than a flat grid. This system is about what you *don't* see—the lines you don't draw and the shadows that feel like light, not soot.

---

## 2. Colors & Tonal Architecture
The palette is rooted in deep charcoal and OLED blacks to preserve battery and visual focus, accented by vibrant, functional gradients that denote user roles.

### Functional Accents
*   **Host (Authority):** Blue Gradient (`#3B82F6` → `#6366F1`)
*   **Join (Action):** Teal Gradient (`#14B8A6` → `#06B6D4`)
*   **Disco (Energy):** Purple Gradient (`#8B5CF6` → `#EC4899`)

### The "No-Line" Rule
**Explicit Instruction:** Designers are prohibited from using 1px solid borders for sectioning or containment. 
*   **Boundary Definition:** Define edges through background color shifts. A `surface-container-low` card sitting on a `surface` background provides enough contrast to be perceived without a structural "stroke."
*   **Surface Hierarchy:** Use the `surface-container` tiers to create a "nested" depth. 
    *   *Recessed:* `surface_container_lowest` (#0e0e13)
    *   *Base:* `surface` (#131318)
    *   *Elevated:* `surface_container_high` (#2a292f)

### The Glass & Gradient Rule
For floating elements or high-priority CTAs, use **Glassmorphism**. Apply a semi-transparent `surface_variant` with a 20px-40px backdrop blur. This ensures the UI feels integrated into the environment. CTAs should never be flat; use subtle linear gradients to provide a "soul" and professional polish.

---

## 3. Typography: Editorial Authority
We use **Inter** exclusively, but we treat it with editorial intent. The goal is high-contrast hierarchy.

*   **Display (lg/md/sm):** Used for "Hero" moments. Use `display-lg` (3.5rem) with tight letter-spacing (-0.02em) to create a bold, cinematic impact.
*   **Headlines & Titles:** Used for section headers. Ensure there is significant breathing room above a `headline-lg` to let the content "own" the space.
*   **Body (lg/md/sm):** Standardized for readability. Use `body-md` (0.875rem) for most secondary content to keep the UI feeling "light."
*   **Labels:** Use `label-sm` (0.6875rem) in uppercase with +0.05em tracking for metadata. This provides a "technical" contrast to the fluid display type.

---

## 4. Elevation & Depth: Tonal Layering
Traditional drop shadows are replaced by **Ambient Glows** and **Tonal Stacking**.

*   **The Layering Principle:** Depth is achieved by stacking containers. Place a `surface_container_high` card on a `surface_dim` background to create a soft, natural lift.
*   **Ambient Shadows:** For floating modals or menus, shadows must be extra-diffused. 
    *   *Spec:* Blur: 32px-48px | Opacity: 12-18% | Color: Use the accent color of the context (e.g., a Blue glow for Host-related actions) rather than black.
*   **The "Ghost Border" Fallback:** If a border is required for accessibility, use the `outline_variant` at 15% opacity. It should feel like a suggestion of an edge, not a cage.

---

## 5. Components

### Buttons
*   **Primary:** 14dp corner radius. Use the role-based gradients (Host/Join/Disco). 
*   **Secondary:** Ghost-style. No background, `outline` variant at low opacity, or `surface_container_highest` for a subtle pill look.
*   **States:** On hover, increase the "Ambient Glow" opacity from 12% to 20% to simulate the button "lighting up."

### Cards & Lists
*   **Radii:** All cards must use `xl` (20dp/1.5rem) corners.
*   **No Dividers:** Forbid the use of line dividers between list items. Use 16dp of vertical white space or a subtle background toggle (`surface_container_low` vs `surface_container_lowest`) to separate content.

### Input Fields
*   **Styling:** Inputs should be "Flushed." Use `surface_container_lowest` as the fill. 
*   **Focus State:** Instead of a thick border, use a subtle 1px `ghost border` of the `primary` color and a soft 4px outer glow.

### Signature Component: The "Active Wave"
For social/sync states, use a semi-transparent gradient blur that sits *behind* the typography, rather than inside a box. This reinforces the "Cinematic" feel of the brand.

---

## 6. Do’s and Don’ts

### Do:
*   **Do** use asymmetrical padding (e.g., more padding at the top of a card than the bottom) to create an editorial look.
*   **Do** allow background blurs to overlap. Layering transparency creates a sophisticated, high-end "glass" stack.
*   **Do** use `display-lg` for empty states. Make the typography the art.

### Don't:
*   **Don't** use pure white (#FFFFFF) for body text. Use `on_surface_variant` (#c2c6d6) to reduce eye strain and maintain the dark-first mood.
*   **Don't** use 1px solid dividers. Ever. Use space or tonal shifts.
*   **Don't** use standard "drop shadows." If it doesn't look like an ambient light source, it doesn't belong in this system.