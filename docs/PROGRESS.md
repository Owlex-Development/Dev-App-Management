# Progress

## Status: empty home shell + design system inside Settings
> No local build (no Android SDK here) — validation is through CI only.

## Done
- **Shell:** `MainActivity` -> `DevManagerTheme` -> `AppRoot`; all pages are empty except Settings
  and the design system page
- **Bottom bar:** flat floating capsule on the palette `panel` color with a 1dp border; the
  selected tab grows into a dark (`ink`) pill with its label (animated). Tabs: Dashboard, Inventory, Suppliers, POS, Reports
- **Side drawer:** opens with a horizontal swipe, square corners, no shadow; same light panel color, selected row filled with `ink`; rows: Buyers, Settings
- **Settings:** opens the design system page (palette picker inside) and a manual update check
- **Fog:** scrolling content fades out under the bottom bar (`fadingEdges` + `LocalBottomBarInset`)
- **Animations:** drawer follows the finger, page transitions (fade between tabs, slide for sub pages),
  pill expansion, press scale, bar slide in/out
- No shadows anywhere (elevations are 0)
- Design system page: captions `N.M ComponentName` on every element
- **Customizable bar:** long-press a bar icon -> sheet listing the drawer pages; picking one swaps it in and
  the replaced page moves to the drawer. All 7 root pages (5 tabs + Buyers + Settings) can live in either place;
  the layout is persisted in SharedPreferences (`bar_pages`). Bar and drawer use `colorScheme.surface`, the
  same color as the Settings card
- **Local database (Room, `owlex-store.db`):** suppliers, buyers, products (barcode unique, stock, supplier),
  sales + sale lines; DAOs with search, low stock, sale totals (revenue/profit) and a transactional `recordSale`.
  No screens use it yet
- **Welcome animation:** on launch the four white pieces of the app icon (bow-tie wings, knot, tie) fly in from
  different sides and meet in the center, then a ring pulses and the name fades in (about 2.4s, tap to skip);
  Compose-drawn from the launcher icon paths, dark launch theme + Android 12 splash made empty so it is seamless
- **System bars:** the phone status bar and the system navigation bar (back / home / recents) are white
  (palette `pill`); the app bottom bar keeps the palette `surface` color
- **Fog instead of shadow:** opening the drawer or a sheet blurs the page behind it strongly (30dp, Android 12+) and adds a
  dense light fog; no black dimming
- **Search:** a search icon on the Inventory top bar opens a search field (name or barcode) with a camera scan
  icon; searching looks through all categories. **Delete product** (trash button, confirmation, image file
  removed). Expired cards use the error container colors; cards also show total profit of the whole stock.
  The barcode scanner opens in landscape
- **Categories:** a filter strip above the product list (All + user categories). Long-press any chip to enter
  edit mode: each category shows a delete button and an add button appears (check button or picking a chip
  leaves it). Deleting asks for confirmation and keeps the products. The product sheet has a Category dropdown
- **Product cards:** expiry date is muted normally, orange within 30 days, red once expired (with an Expired
  chip); cost price and total stock cost (quantity x cost) are shown; the sheet stops below the top of the screen
- **Welcome animation fix:** the icon was drawn off-center (transform order); now centered
- **Inventory page:** product cards like the reference: wide rounded photo on the left, name + stock chip
  (green In stock / amber Low stock / red Expired) on top, expiry or barcode line, big price in the accent color
  and a round accent pencil button that opens the same bottom sheet in edit mode; corner + button adds. Add product is a bottom sheet grouped by type (Product, Pricing, Stock, Supply and
  investment) with a wide Facebook-style cover photo: photo from the phone, name, cost, selling price, automatic profit (amount and % of cost),
  optional expiry date, barcode with a camera scan icon (zxing), supplier dropdown (with inline "new supplier"),
  investor dropdown (locked until an investor exists) and investor profit rate (locked until an investor is
  chosen), sold-by unit (unit / kilogram / liter), quantity and a low-stock alert threshold
- **Charts:** value-driven intensity: bars get darker as the value grows; the line chart fills fade from a dark
  tone at the line to transparent with thin column guides (palette colors)
- **Updates:** in-app update dialog (release notes included)
- Flat design system: 6 palettes, ~35 components, Canvas charts, fading edges, RTL support, 44dp min touch
- Comic Neue (OFL) font and Iconsax icons converted by script

## In progress
- -

## Next
- Re-record Paparazzi snapshots, then start building real screens from the design system
- Replace the signing key with a secret (see technical debt)

## Suppliers, settings, pack size
- Scanner opens in portrait everywhere; inventory first card sits lower.
- Settings is a sub-page (back arrow to Dashboard, no bottom bar); still reachable from the drawer.
- Suppliers page with Purchase / Suppliers tabs; dial button opens the phone app.
- Product pack size (DB v4) with automatic pack cost and price.

## Purchases and accounts
- Purchase tab: product info with green pack profit, black cart bar, cart sheet, buy adds stock.
- Accounts tab: per-supplier purchases, paid, sales and debt (red badge), pay-debt dialog (DB v5).
- Supplier phone can be picked from contacts; add-supplier removed from the product form.

## Cart, search, colors
- Cart shows previous debt; clear-cart; quantity between +/-; supplier search; Settings back goes to origin page.
- Design system page edits base colors; dark mode content color fixed.

## Bar color, filters, statement
- Bottom bar color, mandatory updates, inventory filters, tab reorder, print statement, version row.

## Filter popup and invoice items
- Filters moved into a popup; purchases store their lines (DB v6); cart sheet layout; supplier pickers show product counts.

## Balance with suppliers
- Overpaying creates a credit (supplier owes the shop); cart always shows balances; drawer swipe disabled on sub-pages.

## Supplier tools
- Reorder low stock, edit/delete supplier, history sheet, PDF statement shared through WhatsApp, WhatsApp chat button.

## Drawer and notifications
- New card-slide drawer with staggered entries, in-app notifications page, tap-to-expand supplier actions, styled PDF statement.

## Notes
- Signing uses a fixed `debug.keystore` in the repository (required to install an update over the old
  build). **Technical debt**: move it to GitHub Secrets before real publishing.
- Android does not allow silent updates: the system installer appears and the user taps install.
- No Gradle wrapper; CI uses gradle 8.9.
- Room `exportSchema = false` for now; a schema export can be added when migrations matter.

## Drawer fix, notification tabs, system notifications
- Drawer shows non-pinned pages only; page card uses offscreen compositing; blur applied only when needed.
- Notifications page has Important (expired, out of stock, debt) and Alerts (low stock, expiring) tabs; tapping opens the item with its name in the page search.
- `SystemNotifier` posts a status bar notification for a new release; no new library (androidx.core already used).

## Clients page
- Room DB v7: `buyer_payments` (signed amounts: positive = client paid, negative = debt added by hand), cascade on client delete.
- Client balance = sales total + added debts - sale payments - received payments. No new library.
- Root background now blends from the page color to the drawer color while the drawer opens.

## Open issues: none

## POS page
- Always-dark page (PosColors); the shell animates black to dark and tints the status and navigation strips.
- `SaleRepository.sell` uses `SaleDao.recordSale` (stock decreases in one transaction); discount is folded into the sale total. No new library, no schema change.

## POS fix
- Cart progress is bounded to 0..1 (Animatable bounds) so the spring overshoot cannot produce a negative corner radius, which closed the app.
- POS uses theme colors; the cart handle is the black bar like the Suppliers cart bar.

## POS cart
- Reuses the Suppliers CartBar and the same AppBottomSheet layout; no custom animated page anymore.

## Hold cart, quick add, client statement
- Held carts are kept in the POS ViewModel (lost if the app process is killed). Client statement reads sales and buyer_payments through BuyerDao. No schema change, no new library.

## Suppliers order, held carts button, demo data, page animation
- Suppliers page opens on the Suppliers tab (default order Suppliers, Purchase, Accounts; saved under the new key `suppliers_tab_order_v2`, so older saved orders reset once).
- POS: the held-carts chip is gone from the category row; a round floating button (with a count badge) sits at the bottom end and opens the held carts sheet. It lifts above the cart bar when the cart is open.
- Settings has a "Load demo data" item (`DemoViewModel`): categories, suppliers, an investor, 13 products (low stock, out of stock, expired, expiring soon, kilogram/liter, packs, investor profit), purchases with debt, full payment and credit, clients with debt, credit and no activity, and sales. Safe to press twice. No schema change, no new library.
- `Reveal` moved to `ui/components/Motion.kt` and is used by Inventory, Suppliers, Clients, Notifications and Settings, same fade and slide-up entrance as the POS page (inventory cards are staggered).

## Investors page
- New root page Investors (drawer, searchable) with two tabs. Investors: list with phone, WhatsApp/call, product count, edit and delete (same pattern as Clients). Investments: one accordion per investor with stock value (cost of their stock), profit share earned, paid out, and what is owed (or paid in advance), the linked products with share %, stock value, sold quantity and profit, a "Pay investor" dialog and a payments history sheet.
- Linking: the product form already picks the investor and rate; the page reads those links. Deleting an investor removes their payments and leaves their products without an investor.
- Data: table `investor_payments` (schema v8 with explicit migration), `InvestorRepository`, `InvestorsViewModel`. Icon trend-up (Linear/Bold) converted from Iconsax.
- Demo data adds Partner B, Partner C and a partner with no products, links five products to investors, adds two investor products and a sale, and records payouts. Pressing the button on an older demo only adds the investor part.

## Investor ownership model
- A product linked to an investor is owned by them: the inventory card shows "Owned by <name>" and the profit line shows only the shop's commission. The product form rate is now "Shop commission (% of profit)".
- Investments tab, two separate ledgers per investor. Sales money: stock value, sold, shop commission, paid out, owed to the investor (or paid in advance). Purchases: bought for the investor (paid by the shop), repaid to the shop, owes the shop. Buttons: "Pay investor" (payout), "Receive repayment", history sheet with payouts, purchase debts and repayments.
- Buying an investor-owned product in a purchase creates the debt automatically (`PurchaseRepositoryImpl.buy`). Losses never reach the shop: commission is never negative.
- Demo data adds investor purchases (debts), repayments and payouts.

## Investor detail page, Settings sections, demo delete
- The Investments tab is now a list of investor cards (balance chips: due to investor, owes the shop, or settled). Tapping one opens the new page `InvestorDetail` (back goes to Investors, the tab is remembered) with four tabs: Summary (identity with WhatsApp/call, the two balances, overview, Pay and Receive repayment), Products (one card per owned product: stock, rate, sold, sales, commission), Sales money (sold, commission, due, paid, balance, payouts list) and Purchases (bought, repaid, owes the shop, debts and repayments list).
- Settings is split into titled sections: General (country code), Appearance (design system), Updates (check, version), Sample data (load and delete).
- "Delete demo data" (with a confirmation) removes only the sample items, found by their sample names, together with their sales, purchases and payments (`DemoDao`, no schema change). Anything the user created under other names stays.

## Write-offs and stock charged to investors
- Inventory cards have a Write off button (quantity, reason Expired, Damaged or Lost). The dialog says who bears the loss: the shop for its own stock, the investor for owned stock. Stored in `stock_writeoffs` (schema v10).
- Investor page: "Losses" in the Summary overview and per product in the Products tab (written-off quantity and value).
- Stock that becomes an investor's is charged to them at cost: when a product is created with an investor, or an existing product is linked to an investor later, `quantity x cost` is added to their purchase debt. Past purchases are therefore covered through the stock still on the shelf. Changing the investor from A to B charges B only; A's debt is not reversed (handle it with a repayment entry).
- The shop's own write-off total is stored (`WriteOffDao.observeShopLossCents`) for the Reports page, which is not built yet.

## Arabic
- Arabic translation of every string in `res/values-ar/strings.xml` (checked: same names and placeholders as English, all six Arabic plural forms for the product count). The language name is shown in its own script (`language_ar`).
- Settings > General > Language: Device language, English or Arabic (`LocaleHelper`, applied in `MainActivity` and `DevManagerApp`, then the screen restarts). Android 13+ also lists both languages in the system per-app language setting (`locales_config.xml`). No new library.
- Right-to-left: layouts mirror by themselves; the side drawer slide, the page transitions and the drawer entrance now follow the direction, the back and chevron arrows are auto-mirrored, and the printed supplier statement is right-to-left in Arabic. Arabic keeps Latin digits (0-9) so numbers match the money the app formats.
- Printed and shared statements (supplier and client PDF, print preview) always stay in English and left-to-right, whatever the app language (`LocaleHelper.english`).

## Arabic font
- When the app language is Arabic, the whole app uses Tajawal (Regular, Medium, Bold in `res/font`); other languages keep Comic Neue (`appTypography(arabic)` in `Type.kt`, chosen in `DevManagerTheme`).

## Dashboard (home page)
- Period selector (today / 7 days / 30 days / 1 year) drives the KPI cards (revenue, gross profit, sales, average basket) with the change versus the previous period of the same length.
- Sales trend line chart (daily, at least 7 days), quick actions (new sale, add product, purchase), "Needs attention" rows that open the related page (stock, expiry, client / supplier / investor balances), financial position (receivables, payables, investor dues, net), stock value (cost, retail, expected profit, investor-owned, write-off losses) and top 5 products.
- Data: aggregated queries in `SaleDao` (`observeDailyRevenue`, `observeTopProducts`) plus existing repositories; staggered `Reveal` entrance; EN + AR strings (`dash_*`).
- Dashboard interactive: the sales chart is touch-and-drag (shows the day and its revenue); each KPI card opens a detail sheet (this vs previous period, change, daily average, margin, best day, collected vs credit); finance, stock, attention, top-product and recent-sale rows open the related page.
- New dashboard cards: payments (collected vs on credit, progress bar) and the 5 most recent sales (`SaleDao.observePaidCents`, `observeRecent`).

## Logs
- Settings > Diagnostics > Logs, modelled on the ApkInstall app's log screen: one selectable monospace text (device summary, the app's own log, the system log lines of this app), buttons Copy all / Refresh / Clear, opens at the newest line, shows only the last 200k characters (copy takes everything, falls back to the last 400k if the clipboard refuses).
- `AppLogger` (singleton, file `app.log` in app files, capped 300 KB → newest 150 KB kept) records app start, uncaught crashes (written directly before the process dies), sales, purchases and stock write-offs. Log text is English only.
- Schema v12: the table `app_logs` of v11 is dropped (migration 11→12); the log lives in a file.
- Icons: `ix_linear_document_text`.

## Claude design system
- Added palettes Claude and Claude Dark (colors from the Owlex-Data tokens); token files stored in `docs/claude-design/`. Contrast script updated to treat any palette whose name ends with "Dark" as dark. Fonts, shadows and radii intentionally not adopted (see DESIGN_SYSTEM.md).
- Claude palettes now use the Claude type pairing (Source Serif 4 headings, Archivo interface; Latin languages only). Fonts in `res/font`: `archivo_*`, `source_serif_*`.
