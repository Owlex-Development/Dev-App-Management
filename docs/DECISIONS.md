# Architecture decisions

| Date | Decision | Reason |
|---|---|---|
| 2026-11-23 | Kotlin + Jetpack Compose | Google's official option with native performance |
| 2026-11-23 | MVVM + Clean, Hilt, Room | Layer separation and easy testing |
| 2026-11-23 | Light gray floating bottom bar with a white capsule for the selected item | Design reference from the user |
| 2026-11-23 | In-app update through GitHub Releases + HttpURLConnection | No libraries needed; tag `v<versionCode>` |
| 2026-11-23 | Shared fixed signing key (`debug.keystore`) | Required to install an update over the previous build |
| 2026-11-23 | CI on gradle 8.9 without a wrapper | The wrapper cannot be generated here |
| 2026-11-23 | Navigation Compose 2.8.5 with string routes | Standard navigation with per-destination state |
| 2026-11-23 | Hilt 2.52 + KSP 2.0.21-1.0.28 + hilt-navigation-compose 1.2.0 | DI; KSP instead of kapt (faster, Kotlin 2.0 compatible) |
| 2026-11-23 | Drop `material-icons-core` | Unused; icons come from Iconsax only |
| 2026-11-23 | Comic Neue is final | Applied in `res/font`; Cairo/Inter dropped |
| 2026-11-23 | Charts hand-drawn with Canvas, no library | Full control of the flat style and no extra dependencies |
| 2026-11-23 | Sky is the default palette | User's choice |
| 2026-11-23 | Delete dead code (`Staggered`, `focusRing`, unused icons and strings) | Anything without a reference in code is removed instead of piling up |
| 2026-11-23 | Keep `TrendCard`/`RangeChips`/`EmptyState` wired into the gallery instead of deleting them | A live reference for components and zero dead resources |
| 2026-11-23 | `AppAccordion` announces its state through `stateDescription` (expanded/collapsed) | Screen-reader accessibility without a visual change |
| 2026-11-23 | Feature code lives in `ui/screens/<feature>` (Composable + ViewModel + UiState) | Clear grouping and easy growth |
| 2026-11-23 | Tasks feature and the whole `domain`/`data` layer removed | User request: no functional pages for now; layers without a consumer are dead code |
| 2026-11-23 | `FloatingNavBar` replaced with an empty 52dp capsule in `AppRoot` | User request: an empty bottom bar |
| 2026-11-23 | English only: `values-ar/` deleted, all comments and docs translated | User request: no Arabic characters anywhere in the project |
| 2026-11-23 | App name is **Owlex Manager** (`app_name`), package id stays `com.owlex.devmanager` | User request; changing the package id would break update installation |
| 2026-11-23 | Room 2.6.1 (runtime + ktx + KSP compiler) is back, database `owlex-manager.db`, `exportSchema = false` | The store feature needs real storage; schema export can come with migrations |
| 2026-11-23 | Domain models `Product`/`Supplier`/`Investor`/`Account` + repository interfaces in `domain/`, Room in `data/local`, implementations in `data/repository`, Hilt in `di/` | The UI never touches Room, so screens stay testable and the storage can be swapped |
| 2026-11-23 | Dock has exactly **5 slots**; `DockSlotCount = 5` is the single source of truth | User request |
| 2026-11-23 | Dock layout is stored as `dock_slots(position, route)` and rewritten on every change (`setDock` dedupes, trims and caps at 5) | Simple, order-preserving persistence with no schema gymnastics |
| 2026-11-23 | Icon drag uses `detectDragGesturesAfterLongPress`; the gesture reports **root coordinates** through `localToRoot`, so the grid, the dock and the drag overlay share one coordinate space | Needed to hit-test the dock bounds with `boundsInRoot()` |
| 2026-11-23 | Wiggle is a ±5 degree infinite reverse tween in `rememberWiggle(active)`, shared by grid and dock icons | One implementation, so every icon jiggles in sync and stops together |
| 2026-11-23 | Dropping an icon inside the dock adds/moves it; dragging a docked icon out removes it | iPhone-like behaviour the user asked for |
| 2026-11-23 | Images are copied into app storage (`filesDir/product-images`, `filesDir/account`) and the path is stored, not the content URI | Content URIs expire; persisted permissions add complexity, and the app already owns the files |
| 2026-11-23 | Photos are picked with the Photo Picker (`ActivityResultContracts.PickVisualMedia`) | No storage permission on any supported Android version |
| 2026-11-23 | `Account` is a singleton row (`id = 1`) inserted with `INSERT OR IGNORE` | One owner profile per install; no user accounts yet |
| 2026-11-23 | The top bar shows the current page name, derived from the nav route (`pageFor(route)`) | User request; the action also switches between menu and back |
| 2026-11-23 | The update dialog renders the release `body` as "What's new" | User request: always show what changed with every update |
| 2026-11-23 | The pipeline keeps auto-merging the update PR after CI and publishes a release with generated notes | Standing user instruction: every update must reach the app |
| 2026-11-23 | `AppTopBar` removed; the shell owns the title bar | It was only used by the gallery and duplicated the new page title |
| 2026-11-23 | Bottom bar back to the original flat capsule (52dp, panel brush, one border) with no circles inside; icons are plain glyphs and the current page is tinted with the ink color | User request: same style and dimensions as the previous bar, no circular bubbles |
| 2026-11-23 | The home grid page is deleted; `AppDestination` now only holds Inventory and Settings | User request: drop the icon page |
| 2026-11-23 | Icons are dragged into the dock from the drawer rows (`dragAfterLongPress` on each row) | User request: the drawer, not the home page, is the source |
| 2026-11-23 | A destination already in the dock is removed from the drawer list, and reappears when it is dragged back out | User request: no duplicates between drawer and bar |
| 2026-11-23 | The dock renders only on main pages (`isRoot`), never on the product form or the gallery | User request |
| 2026-11-23 | The shell uses a custom always-composed drawer (offset panel + scrim) instead of `ModalNavigationDrawer` | A modal drawer disposes its rows while closing, which cancels the drag; keeping the panel composed lets the drawer slide away mid-drag so the bar becomes the visible drop target |
| 2026-11-23 | Start destination is `inventory` | The icon page is gone and the store's main page is the inventory |
| 2026-11-23 | Every bar on the product form is a full-width design-system control (`AppField`, `AppDropdown`, `AppButton`) instead of split rows | User request: same dimensions as the design-system page, including the dropdown |
| 2026-11-23 | `ix_linear_home_2` deleted with the home page | Zero dead resources |
| 2026-11-23 | Removed Room (runtime, ktx, compiler) and the whole store feature set | The app is now the design system page only; the design system becomes the base for the next screens |
| 2026-11-23 | Room 2.6.1 (runtime + ktx + KSP compiler) is back, database `owlex-store.db`, `exportSchema = false` | Shop management needs local storage: suppliers, buyers, products, sales and sale lines; money stored as Long cents; sale lines copy name and prices so reports stay correct; `recordSale` is one transaction that also lowers stock |
| 2026-11-23 | Bottom bar and drawer use the palette `panel` color with an `ink` selected pill | Matches the user reference: light surface, dark selected item |
| 2026-11-24 | `com.journeyapps:zxing-android-embedded:4.3.0` | Barcode scanning that works on devices without Google Play services (the user phone looks like a Huawei); ships its own scan activity and handles the camera permission |
| 2026-11-24 | Room schema v2 with `fallbackToDestructiveMigration()` | Pre-release: v1 never stored any data. Adds investors, product expiry/unit/alert/investor fields, decimal quantities. Switch to explicit migrations before real data exists |
| 2026-11-24 | Room schema v3 with explicit `MIGRATION_2_3` (categories table, `products.categoryId`); destructive fallback only from v1 | Real products now exist on devices, so data must survive upgrades. Category deletion clears `categoryId` in one transaction instead of a foreign key |
| 2026-11-24 | Room schema v4 with `MIGRATION_3_4` (`products.packSize`); no new library | Pack size feeds the automatic pack cost and pack price. Scanner portrait fix is a `CaptureActivity` subclass pinned to portrait in the manifest |
| 2026-11-24 | Room schema v5 with `MIGRATION_4_5` (`purchases`, `supplier_payments`); no new library | Supplier debt = purchases total minus paid at purchase minus later payments. Supplier sales are computed from sale lines of the supplier products. Contact picking uses the system picker (`ACTION_PICK` on phone data), so no contacts permission is needed |
| 2026-11-24 | `LocalContentColor` provided from the palette in `DevManagerTheme`; color overrides stored in SharedPreferences (`ov_<palette>_<role>`) | Compose defaults content color to black outside a Surface, which broke dark mode. Overrides need no library or DB change |
| 2026-11-24 | `Palette.bar` color; statement printing through `PrintManager` + `WebView` (no library) | The bottom bar needs its own color. Printing a simple HTML page avoids a PDF library |
| 2026-11-25 | Room schema v6 with `MIGRATION_5_6` (`purchase_items`); no new library | The statement lists what was bought; names are copied into the purchase so later product edits do not change history || 2026-11-29 | Room schema v8 with explicit `MIGRATION_7_8`: new `investor_payments` table | Tracks what was paid to each investor out of their profit share. Profit share is computed from sale items of the investor's products (price minus cost at sale time, times the product's rate), so no stored totals can drift. No new library |
| 2026-11-29 | Room schema v9 with explicit `MIGRATION_8_9`: new `investor_entries` table, and the product rate flips from "investor share" to "shop commission" (`100 - rate` for products with an investor) | Investors now own the stock they fund. The shop keeps only a commission on profit and carries no loss (a product sold at a loss earns it 0). Sales money not taken as commission belongs to the investor. Purchases of investor stock create a debt on the investor (the shop pays the supplier first); payouts and repayments are separate ledgers. No new library |
| 2026-12-01 | Room schema v10 with explicit `MIGRATION_9_10`: new `stock_writeoffs` table | Stock write-offs (expired, damaged, lost) copy the cost and the owner at that moment. Investor-owned stock is the investor's loss (no change to what the shop owes or is owed: unsold stock earns nothing and the purchase debt stays); the shop's own stock is the shop's loss. No new library |
| 2026-12-01 | Tajawal (OFL) bundled in `res/font` for Arabic only | Comic Neue has no Arabic letters, so Arabic fell back to the system font. Tajawal (Regular, Medium, Bold) is used when the app language is Arabic; other languages keep Comic Neue. A font file, not a library |

## Logs in a file, not Room (schema v12)
- The in-app log is a capped text file (like the ApkInstall app) so it can be shown and copied as one report and survives crashes; v11's `app_logs` table is dropped by migration 11→12. No new library.
| 2026-12-05 | Archivo + Source Serif 4 (OFL) bundled in `res/font` for the Claude palettes | Applies the Claude design tokens' type pairing (serif headings, sans interface) to the `claude` / `claude_dark` palettes in Latin languages only; Arabic keeps Tajawal and every other palette keeps Comic Neue. Font files, not libraries. Radii and shadows are not applied because `AppShape` is global and the app rules are flat/no shadow |
