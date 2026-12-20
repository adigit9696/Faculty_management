# Design System Specification — Faculty Workload Management System

> **Source:** Generated using `ui-ux-pro-max-skill` (`Minimalism & Swiss Style` + `App Shell` + `Dashboard Data / Friendly SaaS`) and dual-mode theme architecture (`Light Mode` default + `Dark Mode` toggle).
> **Target Implementation Stack:** JSP + JSTL + Bootstrap 5.3 (served locally) + single `theme.css` + minimal vanilla JS. No Tailwind CSS.

---

## 1. Visual Direction & Theme Philosophy
- **Light Mode ("Swiss Academic Precision", Default):** High-clarity institutional surface hierarchy inspired by Swiss editorial dashboards. Crisp `#FFFFFF` elevated cards on a `#F8FAFC` slate canvas, 1px hairline borders, deep institutional navy (`#1E3A5F`) brand anchor, cobalt blue (`#2563EB`) interactive focus/accent, and zero heavy shadows or glass blurs. Built for sunlit offices, classroom projectors, and clean print reports.
- **Dark Mode ("Midnight Academic Console", Toggle):** Eye-friendly OLED-inspired slate surface hierarchy (`#0F172A` canvas, `#1B2336` elevated cards, `#272F42` muted headers/inputs, `#334155` crisp borders) with luminous accessible semantic accents (`#3B82F6` primary, `#22C55E` emerald optimal, `#38BDF8` sky under-loaded, `#F87171` crimson overloaded) calibrated for `>= 4.5:1` contrast.
- **Theme Switch Behavior:** Top-bar toggle button switches `data-theme="light" | "dark"` and `data-bs-theme="light" | "dark"` on `<html>`, persists choice in `localStorage` (`fwms-theme`), applies pre-render via inline `<head>` script to eliminate flash-of-wrong-theme (FOUC), updates Chart.js colors via `fwms:themechange`, and `@media print` forces light mode tokens cleanly.

---

## 2. Color Tokens

### 2.1 Light Mode (`[data-theme="light"]`)
| Token | Hex / Value | Role |
|---|---|---|
| `--color-bg` | `#F8FAFC` | Application canvas |
| `--color-surface` | `#FFFFFF` | Cards, tables, modals, topbar |
| `--color-surface-muted` | `#F1F5F9` | Table header cells, subtle callout strips, input backgrounds |
| `--color-sidebar-bg` | `#0F243E` | Institutional navy left navigation rail |
| `--color-sidebar-text` | `#E2E8F0` | Sidebar nav links |
| `--color-sidebar-active` | `rgba(255, 255, 255, 0.14)` | Active sidebar item pill |
| `--color-border` | `#CBD5E1` | Input & strong dividers |
| `--color-border-subtle` | `#E2E8F0` | Card & table hairline dividers |
| `--color-primary` | `#1E3A5F` | Primary CTA buttons, brand header |
| `--color-primary-hover` | `#162C49` | Primary hover state |
| `--color-on-primary` | `#FFFFFF` | Text on primary button (`>= 10:1` contrast) |
| `--color-accent` | `#2563EB` | Interactive links, focus rings, active tabs |
| `--color-text` | `#0F172A` | Primary headings and body text (`>= 15:1` on surface) |
| `--color-text-muted` | `#475569` | Secondary labels, helper text, metadata (`>= 7:1` on surface) |

### 2.2 Dark Mode (`[data-theme="dark"]`)
| Token | Hex / Value | Role |
|---|---|---|
| `--color-bg` | `#0F172A` | Application canvas |
| `--color-surface` | `#1B2336` | Cards, tables, modals, topbar |
| `--color-surface-muted` | `#242E44` | Table header cells, subtle callouts, input backgrounds |
| `--color-sidebar-bg` | `#0B1221` | Deep slate navigation rail |
| `--color-sidebar-text` | `#CBD5E1` | Sidebar nav links |
| `--color-sidebar-active` | `rgba(59, 130, 246, 0.18)` | Active sidebar item pill |
| `--color-border` | `#475569` | Input & strong dividers |
| `--color-border-subtle` | `#2E3A52` | Card & table hairline dividers |
| `--color-primary` | `#2563EB` | Primary CTA buttons |
| `--color-primary-hover` | `#3B82F6` | Primary hover state |
| `--color-on-primary` | `#FFFFFF` | Text on primary button |
| `--color-accent` | `#60A5FA` | Interactive links, focus rings, active tabs |
| `--color-text` | `#F8FAFC` | Primary headings and body text (`>= 14:1` on surface) |
| `--color-text-muted` | `#94A3B8` | Secondary labels, helper text, metadata (`>= 5.2:1` on surface) |

### 2.3 Semantic Workload & Feedback Tokens
Status is **never** communicated by color alone — every badge and progress bar pairs semantic hue + icon/text label + numeric percentage.

| Semantic State | Threshold / Meaning | Light (Text / Bg / Border) | Dark (Text / Bg / Border) |
|---|---|---|---|
| **Under-loaded** | Utilization `< 70%` | `#0369A1` / `#E0F2FE` / `#7DD3FC` | `#38BDF8` / `rgba(56, 189, 248, 0.15)` / `rgba(56, 189, 248, 0.40)` |
| **Optimal** | Utilization `70% – 100%` | `#15803D` / `#DCFCE7` / `#86EFAC` | `#4ADE80` / `rgba(34, 197, 94, 0.15)` / `rgba(34, 197, 94, 0.40)` |
| **Overloaded** | Utilization `> 100%` | `#B91C1C` / `#FEE2E2` / `#FCA5A5` | `#F87171` / `rgba(239, 68, 68, 0.16)` / `rgba(239, 68, 68, 0.42)` |
| **Warning** | Caution (`90–100%` / notice) | `#B45309` / `#FEF3C7` / `#FCD34D` | `#FBBF24` / `rgba(245, 158, 11, 0.15)` / `rgba(245, 158, 11, 0.40)` |
| **Neutral / Inactive** | `INACTIVE` / `Unallocated` | `#475569` / `#F1F5F9` / `#CBD5E1` | `#CBD5E1` / `rgba(148, 163, 184, 0.14)` / `rgba(148, 163, 184, 0.35)` |

---

## 3. Typography Scale
- **Primary UI & Headings Font:** `'Plus Jakarta Sans', 'Segoe UI', system-ui, -apple-system, sans-serif`
- **Monospace / Numeric Code Font:** `'Fira Code', ui-monospace, SFMono-Regular, Menlo, monospace`
  - Used for `employee_code`, `subject_code`, L/T/P hour breakdowns (`3-1-0`), weekly hours, and percentages with `font-variant-numeric: tabular-nums`.
- **Scale & Line Heights:**
  - Page Title (`h1`): `1.5rem` (`24px`), weight `700`, line-height `1.25`, letter-spacing `-0.02em`
  - Section Title (`h2`): `1.125rem` (`18px`), weight `600`, line-height `1.35`
  - Card Title (`h3`): `0.9375rem` (`15px`), weight `600`, line-height `1.4`
  - KPI Value: `1.75rem` (`28px`), weight `700`, `tabular-nums`, line-height `1.15`
  - Body / Table Cell: `0.875rem` (`14px`), weight `400`, line-height `1.5`
  - Table Header / Micro Label: `0.75rem` (`12px`), weight `600`, uppercase `0.04em` tracking
  - Helper / Caption: `0.8125rem` (`13px`), `--color-text-muted`

---

## 4. Layout, Spacing, Radius & Elevation
- **Spacing Scale (4px / 8px rhythm):**
  - `--space-1`: `4px`, `--space-2`: `8px`, `--space-3`: `12px`, `--space-4`: `16px`, `--space-5`: `20px`, `--space-6`: `24px`, `--space-8`: `32px`
- **App Shell Geometry:**
  - Fixed desktop left sidebar: `240px` width (`offcanvas` drawer below `992px` LG breakpoint), containing strictly brand header and primary navigation links without bottom widget boxes.
  - Sticky top bar: `56px` height containing mobile drawer trigger, breadcrumbs, academic year pill (`AY 2025-2026`), Light/Dark theme toggle switch, and admin user + sign-out button.
  - Page Header row (`title` + view tabs or primary action CTA) -> Main fluid container (`max-width: 1440px`, `24px` padding desktop / `16px` mobile) without unnecessary footer chrome.
- **Border Radius:**
  - `--radius-sm`: `6px` (inputs, badges, small buttons)
  - `--radius-md`: `8px` (buttons, alerts, nav links)
  - `--radius-lg`: `12px` (cards, tables container, modals)
  - `--radius-pill`: `9999px` (status pills, progress tracks)
- **Elevation / Shadows:**
  - Light mode cards: `border: 1px solid var(--color-border-subtle); box-shadow: 0 1px 2px rgba(15, 23, 42, 0.05);`
  - Modals / Popovers: `box-shadow: 0 12px 32px rgba(15, 23, 42, 0.16);`
  - Dark mode: crisp `1px solid var(--color-border-subtle)` borders without muddy drop shadows.

---

## 5. Component & UX Rules (Enforced by `ui-ux-pro-max-skill`)
1. **Icons:** Vector SVG icons only (consistent `1.75px` stroke outline style via reusable `<fwms:icon>` JSP tag). **Never use emojis as UI icons.** Decorative icons beside labels get `aria-hidden="true"`; icon-only buttons require explicit `aria-label` and `min-width/height: 36px` (44px on touch targets).
2. **Data Tables:**
   - Wrapped in `.table-responsive` so tables never break `375px`–`768px` mobile viewports.
   - Sticky/distinct muted header row (`--color-surface-muted`), right-aligned numeric columns (`tabular-nums`), clear sortable column indicators (`aria-sort`), single-line non-wrapping status pills (`white-space: nowrap`), and clean row action buttons.
3. **Forms & Validation:**
   - Top validation error summary (`role="alert" tabindex="-1"`) linking to invalid fields when multiple errors exist, **plus** inline `invalid-feedback` per field tied via `aria-describedby`.
   - Always preserve all user-entered form values on failed submit.
   - Disable submit button + show spinner/label `"Saving..."` on submit to block duplicate POSTs.
4. **Workload Progress Bars:**
   - Height `8px` (`--radius-pill`), colored fill clamped cleanly at `100%` width while displaying exact numeric `%` label (`e.g., 20 / 18 hrs (111.1%)`) beside a semantic status pill (`Under-loaded`, `Optimal`, `Overloaded`).
5. **Confirmation Modals & Toasts:**
   - Destructive deletes/removals open a Bootstrap modal naming the exact entity/code, trap keyboard focus, support `Escape`, and return focus to the trigger button on close.
   - Flash messages from PRG redirects render as dismissible accessible toasts (`role="status"` / `aria-live="polite"`).
6. **Motion & Focus:**
   - Visible focus indicator on every interactive element: `outline: 2px solid var(--color-accent); outline-offset: 2px;`.
   - Hover transitions `150ms ease`; `@media (prefers-reduced-motion: reduce)` disables non-essential transitions.
