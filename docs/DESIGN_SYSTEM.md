# Design System — Owlex Manager

**Character:** flat colors with no shadows or gradients, black ink, Comic Neue font, thin borders for
separation. RTL ready, 6 palettes, 44dp minimum touch target.

## Tokens
| Token | File | Values |
|---|---|---|
| Corners | `ui/theme/Tokens.kt` → `AppRadius` | card 24, bar 28, field 28, sheet 28, dialog 24, tile 14 |
| Shapes | `AppShape` | card, bar, field, dialog, tile, sheetTop — no hand-written corners outside the file |
| Spacing | `ui/theme/Spacing.kt` → `AppTheme.spacing` | 2/4/8/12/16/24/32/48; screens use md = 12 |
| Icons | `IconSize` | xs 16, sm 20, md 22, lg 24, xl 32 |
| Touch | `MinTouch` | 44dp (mandatory for every interactive element) |
| Transparency | `StateAlpha` | disabled 0.38, pressed 0.12, focus 0.16 (`disabledAlpha()`) |
| Elevation | — | `elevation = 0` always |

## Palettes (`Palette` in `ui/theme/Theme.kt`)
| Palette | id | Description |
|---|---|---|
| White | white | Pure white |
| Gray | gray | Calm gray (original reference palette) |
| Sand | sand | Sandy |
| Sage | sage | Calm green |
| **Sky** | sky | **Default** |
| Dark | dark | Dark |

Every palette defines `bg, panel, panelBorder, pill, ink, onInk, muted, line, stroke, inactive,
accent, extra`. The whole UI reads `AppTheme.palette` — no hard-coded colors in screens. Adding a
palette means adding it to `Palettes` + `all` + a name in `strings.xml` (English only).
`accent` is the blue-ish action color (used by the inventory add button). `ExtraColors`
(success/warning/info) follow light/dark. Contrast is checked with
`python3 scripts/check_contrast.py` (currently: 0 failures).

## Components (`ui/components`)
**Buttons and states:** `AppButton`, `AppOutlinedButton` (capsule, height ≥ 44dp), `StatusChip`,
`AppBadge`, `AppDivider`
**Fields:** `AppField` (48dp capsule, border turns to ink on focus, multiline and leading/trailing icon
support), `AppTextField`, `AppSearchField`, `AppPasswordField` (show/hide), `AppTextArea`,
`FieldIconButton`
**Selection:** `AppSwitch`, `AppCheckbox` (indeterminate supported), `AppRadio`, `AppRadioGroup`,
`AppSlider`, `AppSegmented`, `AppDropdown` (no shadow)
**Display:** `AppCard`, `AppListItem`, `AppAvatar` (initials or icon), `LocalImage` (file-backed image
with a fallback icon), `AppTabs`, `AppAccordion`, `EmptyState`, `ErrorState`
**Progress:** `AppLinearProgress`, `AppCircularProgress`, `AppSkeleton`, `SkeletonListItem`
**Feedback:** `AppSnackbarHost` + `AppSnackbarVisuals` (semantic kind), `AppBottomSheet` (28 top
corners), `AppDialog` (flat), `AppBanner`, `AppTooltip`
**Dock (`ui/dock`):** `DockBar` (52dp flat capsule, 5 slots, no circles inside), `DockIcon` (plain
glyph, ink tint when active), `DragGhost`, `rememberWiggle(active)`,
`Modifier.dragAfterLongPress(onStart, onMove, onEnd)`, `DockDrag`
**Charts (Canvas, no library):** `SmoothLineChart` (progressive reveal + translucent fill),
`InteractiveLineChart` (touch/drag + value bubble), `BarChart`, `DonutChart`, `Sparkline`, `StatCard`,
`TrendCard`, `RangeChips`, `ChartLegend`, `chartColors()`
**Motion:** `Modifier.pressScale` (spring shrink on press), `Modifier.mirrorInRtl`
**Text:** `strings.xml` only (English), no hard-coded strings in code.

## Motion
- The bar enters from the bottom (spring) and fades in, on main pages only
- Long-press on a drawer row starts the wiggle (±5°), the drawer slides away and a plain glyph ghost
  follows the finger
- Dropping inside the bar docks the icon (and removes it from the drawer); dragging a docked icon out
  removes it and it comes back to the drawer
- Screen transitions: a short horizontal slide + fade
- Press: `pressScale` 0.90–0.94
- No long decorative animations; all durations are 150–400ms

## Bottom bar
`DockBar` keeps the original look: one floating capsule, 52dp tall, `panelBrush()` background with a
`panelBorder` border and `AppShape.bar` corners, 12dp horizontal and 8dp vertical margins, above the
navigation bar inset. Inside are exactly 5 equal slots with plain icons (no circles, no per-icon
background). It is hidden on sub pages, and `LocalBottomBarInset` collapses to 0 there.

## Fog
`Modifier.fadingEdges(top = 24dp, bottom = inset)` in `ui/components/Fog.kt`: an alpha mask (`DstIn`)
that fades the top/bottom of a scroll container. The dock is **floating**, and lists extend under it
through `LocalBottomBarInset` (fed as bottom content padding and as the bottom fog height).

## Accessibility
- Every interactive element ≥ 44dp, and icon-only buttons have a `contentDescription`
- Selected state is shared through `Role.Tab`/`Role.RadioButton` plus color
- Arrows are mirrored in RTL with `mirrorInRtl()`
- Never rely on color alone: semantic icons (check/warning/error) accompany the text
- Contrast is verified automatically (WCAG AA) for every palette

## Screens
Every screen = Composable + (ViewModel + `UiState` when it has state). The top bar shows the current
page name and switches between the drawer button (root pages) and a back arrow (sub pages). The bottom
bar exists on root pages only:
- **Inventory** (`inventory`, root, start page): product list (photo, name, stock, price, supplier,
  investor) with swipe-free delete, plus a circular blue add FAB at the bottom right.
- **New product** (`product/new`, sub page, no bar): every control is a full-width design-system bar —
  photo, name, cost, sale price, barcode, quantity, supplier dropdown, investor dropdown, and investor
  profit which stays disabled until an investor is selected.
- **Settings** (`settings`, root): `AppCard` + `AppListItem` to open the design system gallery and the
  update card.
- **Gallery** (`gallery`, sub page): every component with its own palette switcher, grouped into
  buttons/fields/selection/content/progress/feedback/states/charts.
- **Drawer:** account bar on top (avatar + editable name + photo), then the destinations that are not
  yet docked; every row can be long-pressed and dragged into the bar.

## Visual testing
`app/src/test/java/.../ComponentSnapshotTest.kt`: every component group × 6 palettes = 42 snapshots
(Paparazzi, Pixel 5, V_SCROLL). Any visual change fails `verifyPaparazziDebug`; re-record with
`gradle recordPaparazziDebug` or by running the "Screenshot tests" workflow with the `record` input.

## Gallery
`ui/screens/GalleryScreen.kt` (route `gallery`, opened from Settings) shows every component with a
palette switcher independent of the app palette — a live reference for any new screen.

## Claude palettes
Two palettes derived from the Claude design tokens (source: `Owlex-Development/Owlex-Data`, copies in
`docs/claude-design/`): **Claude** (`claude`, parchment `#F0EEE6`, ivory panel `#FAF9F5`, oat bar `#E3DACC`,
slate ink `#141413`) and **Claude Dark** (`claude_dark`, charcoal `#262620`, panel `#30302E`, bar `#1F1E1D`).
The accent is clay (`#C6613F` light, `#D97757` dark; the light one is deepened to pass the 3:1 contrast check).
In the two Claude palettes (Latin languages) headings use Source Serif 4 (weight 600 ceiling) and the interface uses Archivo, as in the tokens; Arabic keeps Tajawal. Shadows and radii are not applied: they conflict with the flat, no-shadow rules and `AppShape` is global.
