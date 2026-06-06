---
name: MarKmpDown
description: A serene, distraction-free Markdown writing environment for desktop and Android
colors:
  ink-blue: "#1D4ED8"
  ink-blue-dark: "#60A5FA"
  margin-teal: "#0D9488"
  margin-teal-dark: "#2DD4BF"
  highlighter-amber: "#D97706"
  highlighter-amber-dark: "#FBBF24"
  page-bg: "#F8FAFC"
  page-bg-dark: "#0F172A"
  card-bg: "#FFFFFF"
  card-bg-dark: "#1E293B"
  sidebar-bg: "#EDF2F7"
  sidebar-bg-dark: "#111827"
  ink: "#0F172A"
  ink-dark: "#F1F5F9"
typography:
  body:
    fontFamily: "system-ui, -apple-system, sans-serif"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "24sp"
    letterSpacing: "0.5sp"
rounded:
  sm: "4dp"
  md: "8dp"
  lg: "16dp"
spacing:
  xs: "4dp"
  sm: "8dp"
  md: "16dp"
  lg: "24dp"
components:
  button-primary:
    backgroundColor: "{colors.ink-blue}"
    textColor: "#FFFFFF"
    rounded: "{rounded.md}"
    padding: "12dp 24dp"
  button-secondary:
    backgroundColor: "transparent"
    textColor: "{colors.ink-blue}"
    rounded: "{rounded.md}"
    padding: "12dp 24dp"
  sidebar-item:
    backgroundColor: "transparent"
    textColor: "{colors.ink}"
    rounded: "{rounded.sm}"
    padding: "8dp 12dp"
  sidebar-item-active:
    backgroundColor: "{colors.ink-blue}15"
    textColor: "{colors.ink-blue}"
    rounded: "{rounded.sm}"
    padding: "8dp 12dp"
---

# Design System: MarKmpDown

## 1. Overview

**Creative North Star: "The Quiet Study"**

MarKmpDown is a room with good light, a wooden desk, and nothing on the walls. It exists to disappear — the moment a writer starts typing, the interface recedes to periphery. Every design decision is measured against one question: does this help the writer focus, or does it compete?

The system is minimal without being spartan, serene without being cold. Generous whitespace gives the text room to breathe. Color is used atmospherically rather than informatively — the palette tints the environment without demanding attention. The app explicitly rejects the chrome of Google Docs, the complexity of Notion, and any UI that makes the writer feel like they walked into a control room.

**Key Characteristics:**
- Generous, rhythmic whitespace — breathing room is a feature, not waste
- Low-chrome interface — toolbars and panels use muted, low-contrast fills
- One accent color used sparingly — its rarity is the point
- Consistent across desktop and Android — the same quiet room at any scale
- Motion only where it serves the task — file opening, pane transition, nothing decorative

## 2. Colors: The Writing Studio Palette

The palette is drawn from a writer's studio — ink, paper, margin notes, and the warm glow of a desk lamp. Neutrals are tinted warm-grey rather than pure grey, giving the environment a paper-like softness. The accent colors are used sparingly: primary for active states and navigation signals, secondary for subtle highlights, tertiary for rare emphasis.

### Primary
- **Ink Blue** (`#1D4ED8` light / `#60A5FA` dark): The only assertive color in the system. Used for primary buttons, selected navigation items, and the active cursor. Never used decoratively — if Ink Blue appears, it signals something active.

### Secondary
- **Margin Teal** (`#0D9488` light / `#2DD4BF` dark): A quiet complementary accent used for secondary actions, links in the editor, and subtle brand moments in the sidebar. It sits beside Ink Blue without competing.

### Tertiary
- **Highlighter Amber** (`#D97706` light / `#FBBF24` dark): Reserved for temporary states — loading indicators, search matches, sync status. Its warmth is intentional against the cool blue/teal palette.

### Neutral
- **Page** (`#F8FAFC` light / `#0F172A` dark): The primary background. In light mode, a warm off-white that reads as paper. In dark mode, a deep navy-tinged charcoal — never pure black.
- **Card Surface** (`#FFFFFF` light / `#1E293B` dark): Elevated surfaces — the editor pane, preview pane, dialog cards.
- **Sidebar** (`#EDF2F7` light / `#111827` dark): A step below the page background in the layering hierarchy. Slightly cooler tint to differentiate the navigation zone from the content zone.
- **Ink** (`#0F172A` light / `#F1F5F9` dark): Primary text color. High contrast but not pure black/white — a softened extreme that avoids eye strain.

### Named Rules

**The Ink Blue Rule.** Ink Blue occupies no more than 10% of any given screen. Its scarcity is intentional — when a writer sees Ink Blue, it means something specific: an active file, a clickable action, a state that demands attention. If the interface relies on it for decoration, the design is wrong.

## 3. Typography

**Body Font:** System UI stack (`system-ui, -apple-system, sans-serif`)

**Character:** Comfortable, unassuming, highly readable. The system font stack ensures native rendering on every platform — no custom font to load, no layout shift, perfect kerning on every OS. This is a tool for writing, not a type specimen.

### Hierarchy

- **Body** (Regular 400, 16sp, 24sp line-height): Primary text — editor content, file listings, document preview. The default type, used at 65–75ch max line length in the editor.
- **Title** (Medium 500, 14sp, 20sp line-height): Secondary navigation, dialog headings, tab labels.
- **Headline** (Semi-Bold 600, 20sp, 28sp line-height): File names in the title bar, section headers in the outline panel, Welcome screen titles.
- **Label** (Medium 500, 12sp, 16sp line-height, 0.5sp letter-spacing): Metadata — file counts, word counts, timestamps. Smaller and slightly tracked out for differentiation.

### Named Rules

**The No-Font Rule.** MarKmpDown uses the system font stack exclusively. No custom typefaces, no web fonts, no variable font experimentation. The writing is the medium, not the typeface. This also eliminates font-loading jank and ensures consistent rendering regardless of the user's installed fonts.

## 4. Elevation

The system uses Material 3 tonal surface layering rather than CSS-style box shadows. Depth is communicated through background color shifts, not through drop shadows. Each elevation step is a distinct tonal surface color, creating a quiet, flat hierarchy without casting shadows.

The layering order from deepest to highest:
1. **Sidebar** (`sidebar-bg`) — the navigation zone sits visually behind the content
2. **Page** (`page-bg`) — the foundation of the content area
3. **Card Surface** (`card-bg`) — elevated containers: the editor pane, preview pane
4. **Dialog/Modal** surfaces — the highest layer, differentiated by tonal contrast and a subtle outline (1dp stroke) rather than a shadow

This approach keeps the interface serene and flat — no cast shadows competing with the text — while still providing clear visual hierarchy.

## 5. Components

### Buttons
- **Shape:** Rounded rectangle, 8dp radius.
- **Primary (Ink Blue):** Ink Blue fill, white text, 12dp horizontal / 8dp vertical internal padding. Hover subtly darkens the fill (approx 10%). Focus shows a 2dp Ink Blue ring at 40% opacity.
- **Secondary (Ghost):** Transparent background with Ink Blue text. Hover adds a subtle tint (`Ink Blue` at 8% opacity). Used for Cancel, secondary actions in dialogs.

### Navigation / Sidebar
- **Style:** Flat list items occupying full width. 8dp horizontal / 4dp vertical padding within each row.
- **Default:** Transparent background, Ink text at reduced opacity (70%).
- **Active file:** Tinted background (`Ink Blue` at 8–12% opacity), Ink Blue text at full opacity. Left-aligned 3dp accent bar (Ink Blue) for clear active indication.
- **Directory headers:** Small caps Label typography, 80% opacity, 8dp horizontal / 8dp vertical padding with 4dp top offset for section spacing.

### Dialogs
- **Container:** Full card surface background, 16dp radius, 24dp internal padding.
- **Title:** Headline typography, 16dp bottom margin before content.
- **Actions:** Right-aligned button row at the bottom, 16dp top margin. Primary action rightmost.

### Inputs (Inline rename / filename dialogs)
- **Field:** 1dp bottom border in neutral at 30% opacity. No border-radius, no background fill — the text floats on the surface.
- **Focus:** Bottom border shifts to Ink Blue full opacity. Cursor color matches Ink Blue.
- **Error state:** Bottom border shifts to a warm red (approx `#DC2626`). Error text in same red, label typography, placed below the field.

## 6. Do's and Don'ts

### Do:
- **Do** let whitespace do the work. If a layout feels crowded, add space before adding chrome.
- **Do** use Ink Blue sparingly — as a signal, not as decoration. If Ink Blue appears, it should mean something.
- **Do** use the system font stack. Custom fonts introduce friction without proportionate benefit.
- **Do** prefer tonal layering (surface container colors) over shadows for depth. Shadows compete with content.
- **Do** keep the sidebar muted — it's navigation furniture, not content.

### Don't:
- **Don't** add Notion-style complexity: no block pickers, database views, or property panels. The app is a writer's room, not a control room.
- **Don't** build Google Docs-style toolbars with dropdown font pickers, alignment buttons, or ribbon chrome. Toolbar actions are minimal and icon-only.
- **Don't** use gradient text or glassmorphism effects — they're decorative and compete with the content.
- **Don't** use side-stripe borders (colored `border-left` greater than 1px on cards or list items). Use full tonal backgrounds or nothing.
- **Don't** use em dashes in UI copy. Use colons, commas, or periods instead.
- **Don't** animate layout properties. Transitions should be opacity or transform only, using ease-out curves, always under 300ms.
