# WareBah — iOS-Inspired (Cupertino) Visual Polish Plan

Refine the entire WareBah mobile POS and inventory interface into a sleek, modern iOS-inspired (Cupertino) aesthetic built on grouped soft-gray canvases, crisp white inset cards, ultra-subtle hairline dividers, and spring-animated controls—while keeping the Splash Screen, Room database, CameraX/ML Kit scanning, 5-slot bottom bar, Buku 555, Audit calendar, Owner PIN actions, and Free/Pro toggle 100% intact.

## User Review & Critical Decisions

> [!IMPORTANT]
> All three visual direction choices below were confirmed and will be applied consistently across every screen and modal sheet in the app.

- **Toggle Switch Active Color (Confirmed)**: Classic iOS green (`#34C759`) with spring-animated circular white thumb on Owner PIN Lock, Expiry Date Alert, and 14-Day Free Beta Pilot switches.
- **Bottom Sheet Surface Style (Confirmed)**: Soft iOS grouped gray (`#F2F2F7`) sheet canvas with large `24.dp` rounded top corners, a centered subtle gray drag-handle pill (`#C7C7CC`), and pure white (`#FFFFFF`) inset grouped cards/rows.
- **Active Category Filter Pills (Confirmed)**: Solid Deep Navy (`#0F3561`) rounded pill buttons with crisp white bold text on both Home and Stock screens, paired with pure white unselected pills outlined by `0.5.dp` `#E5E5EA` hairlines.
- **Feature & Splash Continuity**: Keep the existing Splash Screen (already updated with the pure-white square logo), Room persistence, CameraX/ML Kit barcode scanner, 5-slot bottom navigation bar with raised circular orange Scan button, Buku 555 ledger, Audit calendar & Owner PIN receipt corrections, and Free/Pro Beta Pilot untouched in behavior.

---

## 1. Overview & Core Concept

- **What It Does**: Elevates WareBah's visual polish across all four main tabs (Home, Stock, Buku 555, Audit), the Subscription & Plan screen, and every modal bottom sheet so the entire POS feels calm, legible, and unmistakably crafted like a flagship Cupertino retail app.
- **Target Audience / Persona**: Non-technical Malaysian *kedai runcit* owners and counter staff (1–5 people) who scan items quickly at peak hours and benefit from quiet surfaces, strong contrast, and unmistakable primary actions.
- **Key Value**: Removes visual noise (heavy drop shadows, dark input borders, inconsistent chip boxes) so RM prices, low-stock alerts, the raised orange Scan button, and flat primary Pay/Save buttons stand out effortlessly at a glance.

---

## 2. User Experience & Visual Design

- **Key User Flows**:
  1. **App Launch & Home POS**: Seamless pure-white Splash Screen transitions smoothly into the Home tab on a soft `#F2F2F7` canvas. The frosted white Top App Bar (`0.5.dp` `#D1D1D6` bottom hairline) frames the bold Deep Navy-to-Blue Today's Total Sales hero card, followed immediately by a soft-filled iOS search bar (`#EFEFF4`), flat Manual Price button, solid-navy/white category pills, and pure-white inset product cards with `0.5.dp` hairlines.
  2. **Global Scan & Checkout Flow**: Tapping the sleek raised `70.dp` WareBah Orange Scan button (with `4.dp` white outer ring and soft shadow) from any tab launches the scanner modal, adds scanned items to the cart, and reveals the sticky cart bar cleanly above the scan button. Tapping Pay opens the `#F2F2F7` Checkout sheet (`24.dp` rounded top corners + gray drag handle) featuring an authentic iOS segmented control for Cash / DuitNow QR / Hutang, white inset cards for tender/QR/customer selection, and a flat `14.dp` full-width Confirm button.
  3. **Stock & Edit Product**: The Stock tab uses the same soft-filled `#EFEFF4` search bar and solid-navy/white category pills above pure-white `18.dp` inset inventory cards and a collapsible Low Stock Alerts card. Opening Edit Product or Quick Restock presents grouped white form cards on a `#F2F2F7` sheet, pill category selectors, classic iOS green Expiry Date Alert toggle, clickable Carton-to-Loose restock button, and a flat `14.dp` Save button.
  4. **Buku 555, Audit & Plan**: Buku 555 customer cards, Audit date selector, payment breakdown tiles, Owner PIN Lock card (with classic iOS green switch), Receipt Details (with inset line-item & Owner Actions cards), Change Payment Method (with iOS segmented control), Void Receipt, and the Subscription Plan screen all adopt the unified `#F2F2F7` + `#FFFFFF` inset card + `0.5.dp` hairline visual grammar.

- **Visual Identity & Theme**:
  - *Aesthetic Direction*: Crisp Cupertino Retail Minimalism — quiet grouped light-gray backdrop letting white cards, tabular RM figures, and WareBah's brand colors do the talking.
  - *Color Palette & Mood*:
    - Brand Primary: Deep Navy (`#0F3561`) & Brand Blue (`#1572B6`) for hero gradients, active pills, and primary actions.
    - Brand Accent: Vibrant Retail Orange (`#F57C1F`) for the raised center Scan button, Pay CTA, and Pro accents.
    - Cupertino Surfaces: Grouped Background (`#F2F2F7`), Inset Card White (`#FFFFFF`), Frosted Translucent Bars (`#F7FFFFFF`), Soft Filled Search/Input (`#EFEFF4`), Segmented Track (`#E5E5EA`).
    - Hairlines & Neutrals: Card/Row Hairline (`#E5E5EA` at `0.5.dp`), Bar Separator (`#D1D1D6` at `0.5.dp`), Drag Handle (`#C7C7CC`), Muted Secondary Text (`#8E8E93`), Classic iOS Switch Green (`#34C759`).
    - Semantic Accents preserved: Emerald Cash (`#15803D`), DuitNow Magenta (`#ED2B6C`), Amber Hutang/Warning (`#D97706`), Crimson Void/Alert (`#DC2626`), WhatsApp Green (`#16A34A`).
  - *Typography & Hierarchy*: Crisp `Plus Jakarta Sans` with tightened tracking (`-0.25sp` to `-0.45sp`) on bold section headers, `JetBrains Mono` with tabular numerals (`tnum`) for every RM price and count, and muted `#8E8E93` for timestamps, stock badges, and helper captions.
  - *Component Styling & Layout*:
    - Cards: `16.dp–20.dp` corner radius, pure `#FFFFFF` fill, zero heavy Material elevation, ultra-subtle `0.5.dp` `#E5E5EA` hairline border, generous `14.dp–16.dp` internal padding.
    - Search Bars: Borderless soft-filled `#EFEFF4` rounded `12.dp` fields with muted search icon and circular clear button.
    - Primary Action Buttons: Full-width, `14.dp` rounded corners, completely flat (`0.dp` elevation), high-contrast brand/semantic fill, minimum `50.dp–54.dp` touch height.

- **Interactive Feedback & Motion**:
  - Spring-animated Cupertino switches (`dampingRatio = 0.72`, smooth thumb slide & track color crossfade).
  - Smooth color transitions on category pills and iOS segmented controls.
  - Preserved subtle fade-in & scale animation on the pure-white Splash Screen and animated sticky Cart bar entry/exit.

---

## 3. Key Product Decisions & Trade-Offs

- **Unified Shared Cupertino Control Primitives**:
  - *Chosen Approach*: Centralize the iOS search bar, spring-animated green toggle switch, segmented control, pill category strip, modal drag handle, inset form container, and flat button elevation into one reusable UI component layer shared across every screen and modal.
  - *Why*: Guarantees identical corner radii, `0.5.dp` hairline borders, `#8E8E93` muted typography, and spring physics across all 4 tabs and 10+ modal sheets without visual drift.
  - *Alternatives Considered*: Styling Material 3 `OutlinedTextField`, `FilterChip`, and `Switch` ad-hoc per screen, which leaves uneven outlines, tick icons inside chips, and clunky Material switch tracks.
- **Soft Gray Sheet Canvas with White Inset Grouped Cards**:
  - *Chosen Approach*: Render modal bottom sheets with `24.dp` top corners, `#F2F2F7` background, and pure `#FFFFFF` inset sections separated by `0.5.dp` `#E5E5EA` hairlines.
  - *Why*: Matches user preference and mirrors native iOS settings/checkout sheets, making dense forms like Edit Product and Receipt Details noticeably easier to scan at a retail counter.
  - *Alternatives Considered*: Flat white sheets with boxed outlines, which look heavier and less layered.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

- **Architecture & Component Diagram**:

```
┌──────────────────────────────────────────────────────────────────────┐
│                   WareBah Theme & Cupertino Design Kit               │
│  Palette (#F2F2F7 / #FFFFFF / #E5E5EA / #8E8E93 / #34C759 / Brand)   │
│  CupertinoSearchBar · CupertinoSwitch · CupertinoSegmentedControl    │
│  CupertinoCategoryPillRow · CupertinoDragHandle · InsetCardGroup     │
└──────────────────────────────────┬───────────────────────────────────┘
                                   │ Applied uniformly across
┌──────────────────────────────────▼───────────────────────────────────┐
│               WareBahApp Shell (Splash + Frosted Bars)               │
│  • Pure-white Splash Screen (preserved)                              │
│  • Frosted TopAppBar + 0.5dp #D1D1D6 hairline                        │
│  • 5-Slot Frosted Bottom Bar + Raised 70dp Orange Scan Button        │
│  • Global BarcodeScannerDialog (CameraX / ML Kit + Simulate Scan)    │
└───────┬──────────────────┬──────────────────┬──────────────────┬─────┘
        │                  │                  │                  │
┌───────▼────────┐ ┌───────▼────────┐ ┌───────▼────────┐ ┌───────▼────┐
│  Home / POS    │ │     Stock      │ │    Buku 555    │ │   Audit    │
│  • Navy Hero   │ │  • Collapsible │ │  • Credit Hero │ │ • Date Bar │
│  • iOS Search  │ │    Low-Stock   │ │  • White Inset │ │ • Sales &  │
│  • Navy Pills  │ │  • iOS Search  │ │    Ledger Cards│ │   3-Way    │
│  • White Grid  │ │  • Navy Pills  │ │  • Payment &   │ │ • iOS PIN  │
│  • Checkout &  │ │  • Edit/Restock│ │    Add Sheets  │ │   Switch   │
│    Cart Sheets │ │    Inset Sheets│ │                │ │ • Receipt  │
└───────┬────────┘ └───────┬────────┘ └───────┬────────┘ └─────┬──────┘
        └──────────────────┴──────────────────┴────────────────┘
                                   │ Unchanged MVVM + Room / DataStore
┌──────────────────────────────────▼───────────────────────────────────┐
│   WareBahViewModel ──► WareBahRepository ──► Room DB & DataStore     │
│   (Offline POS, Inventory, Buku 555, Audit History, Pro Beta Pilot)  │
└──────────────────────────────────────────────────────────────────────┘
```

- **Data Model & State**: Zero changes to Room entities, DAOs, migrations, or DataStore preferences—all existing offline sales, stock restocks, Buku 555 balances, yesterday seeded receipts, Owner PIN state, and Free/Pro Beta Pilot toggles remain completely preserved.
- **Interactive Component & State Mapping**:
  - `CupertinoSearchBar` binds directly to `checkoutSearchQuery` and `stockSearchQuery` with instant clear button reset.
  - `CupertinoCategoryPillRow` binds directly to `selectedCategory` (Home), `selectedStockCategory` (Stock), and local product category state (Edit Product).
  - `CupertinoSegmentedControl` binds directly to `PaymentMethod` (`CASH`, `DUITNOW_QR`, `HUTANG`) inside Checkout Payment and Change Payment Method sheets.
  - `CupertinoSwitch` binds directly to Owner PIN Lock (Audit), Expiry Date Alert (Edit Product), and 14-Day Free Beta Pilot (Plan Screen), preserving all Pro feature gating and PIN prompts.
  - All `ModalBottomSheet` containers adopt `24.dp` top corners, `CupertinoDragHandle`, `#F2F2F7` sheet background, white inset grouped cards, and flat `14.dp` primary action buttons.
