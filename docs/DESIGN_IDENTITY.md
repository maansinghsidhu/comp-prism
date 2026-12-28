# CompPrism — Bespoke Design Identity (`com.northfield.compprism`)

## 1. Visual Archetype
**Executive Compensation Terminal** — blending *Swiss Utility* 8dp structural precision with *Tactile Instrument* tabular discipline. Crisp indigo-and-mint stacked equity bars over clean slate surfaces create an authoritative, distraction-free workspace for evaluating multi-year job offers.

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG Contrast)
- **Light Mode (Slate Daylight):**
  - `background` / `surface`: `#F8FAFC` (Cool Slate 50)
  - `surfaceContainerLowest`: `#FFFFFF`
  - `surfaceContainer`: `#F1F5F9`
  - `surfaceContainerHigh`: `#E2E8F0`
  - `onSurface`: `#0F172A` (`> 16:1` contrast)
  - `onSurfaceVariant`: `#475569` (`> 7.0:1` contrast)
  - `primary`: `#4338CA` (Executive Indigo, `onPrimary = #FFFFFF` -> `8.97:1`)
  - `secondary`: `#047857` / `#059669` (Compensation Mint, `onSecondary = #FFFFFF`)
  - `tertiary`: `#B45309` (Tax & Clawback Amber)
  - `error`: `#DC2626` (Marginal Drag Rose)
- **Dark Mode (Obsidian Terminal):**
  - `background` / `surface`: `#0B0F19` (Obsidian Slate)
  - `surfaceContainerLowest`: `#070A12`
  - `surfaceContainer`: `#111827`
  - `surfaceContainerHigh`: `#1E293B`
  - `onSurface`: `#F8FAFC` (`> 16:1` contrast)
  - `onSurfaceVariant`: `#94A3B8` (`> 6.5:1` contrast)
  - `primary`: `#818CF8` (`onPrimary = #0F172A` -> `> 6.5:1`)
  - `secondary`: `#34D399` (`onSecondary = #06281E` -> `> 9.0:1`)
  - `tertiary`: `#FBBF24` (`onTertiary = #271602`)
  - `error`: `#F87171` (`onError = #3B0A0A`)
- **Material You Dynamic Color:** Supported via an explicit toggle in Settings (default `false` so the CompPrism brand terminal palette anchors first impression and store screenshots).

## 3. Typography & Tabular Numerals
- **UI & Headers:** Clean high-legibility Sans-Serif hierarchy with tight display tracking (`-0.02em`) on executive compensation totals and clear weight contrast (`SemiBold` / `Bold` headers vs `Medium` matrix labels).
- **Vesting Matrices & Numeric Readouts:** `FontFamily.Monospace` with `fontFeatureSettings = "tnum"` applied to every dollar figure, percentage, multiplier, and year-by-year table cell so vertical columns align pixel-for-pixel across offers and survive `150%` system `fontScale`.

## 4. Bespoke UX Navigation Paradigm & Signature Interaction
- **Side-by-Side Matrix Grid Workbench with Expandable Year-by-Year Vesting Drawer:**
  - Single-workbench architecture with instant cold start and zero login wall.
  - Top Executive Summary Bar + Offer Selector Strip -> Side-by-Side Matrix Grid -> Signature Interactive `Canvas` (`RsuSensitivityCanvas`) -> Expandable Year-by-Year Vesting Drawer (`ModalBottomSheet` / inline drawer).
- **Signature `Canvas` Control:** 4-Year Stacked RSU Vesting Cliff & Stock-Price Sensitivity Matrix with interactive Stock Multiplier (`-50%` to `+200%`) and COLA / Marginal Tax Waterfall bars with spring haptic ticks (`HapticFeedbackType.TextHandleMove`).

## 5. Native Android Superpowers
1. **Android Share Target (`ACTION_SEND`):** Receives offer letter text, PDFs, or screenshots directly from Gmail, Files, or Drive and feeds them into the Offer Extractor.
2. **Comparison PNG & Executive PDF Export:** Renders a high-DPI 4-year comparison scorecard image (Free) or multi-year executive PDF briefing (Pro) via Android `Canvas`/`PdfDocument` and shares via `FileProvider`.
3. **Jetpack Glance Home Screen Widget & App Shortcuts:** Displays the top-ranked offer's 4-year net COLA comp and next cliff milestone right on the home screen, plus quick-launch App Shortcuts for New Offer and Paste/Scan Offer.
