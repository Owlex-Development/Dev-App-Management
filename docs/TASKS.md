# Tasks

## Foundation (done)
- [x] Documentation files
- [x] Design system + base components
- [x] Android project + CI to build and publish the APK
- [x] Font: Comic Neue + Iconsax icons
- [x] Navigation Compose + Hilt
- [x] App icon (white tie on black)
- [x] 6 palettes (Sky default, persisted in SharedPreferences)
- [x] Design system gallery + Paparazzi snapshots (42)
- [x] Fading edges + `LocalBottomBarInset`
- [x] CI verified at v20 / v21 / v22

## English-only conversion (done)
- [x] Delete `app/src/main/res/values-ar/`
- [x] Translate every comment and docstring in `app/src/**` to English
- [x] Translate `scripts/*.py` docstrings, README, CLAUDE.md and docs
- [x] Verify with a code-point scan: zero Arabic characters left

## Store app (this branch)
- [x] Rename the app to **Owlex Manager**
- [x] Room database (`owlex-manager.db`): products, suppliers, investors, account, dock slots
- [x] Domain models + repository contracts + data implementations + Hilt modules
- [x] 5-slot dock: long-press wiggle, drag from Home, reorder, drag out to remove, persisted
- [x] Home grid page with draggable icons
- [x] Inventory list with images, money formatting, empty state and circular blue add FAB
- [x] Product form: name, image, cost, sale price, supplier, barcode, quantity, investor,
      investor profit (disabled until an investor is picked)
- [x] Current page name in the top bar (menu on root pages, back on sub pages)
- [x] Account bar on top of the drawer with an editable name and a picked photo
- [x] Update dialog shows the release "What's new" notes
- [x] Update docs (README, PROGRESS, TASKS, DECISIONS, DESIGN_SYSTEM, ICONS)
- [x] CI green (compile + snapshots), merged, release **v23** published with notes

## Shell revision (this branch, user request)
- [x] Bottom bar back to the flat 52dp capsule, no circles inside
- [x] Delete the home page with the app grid (`AppsScreen`, `ix_linear_home_2`), start on Inventory
- [x] Drag icons into the bar from the drawer, hide them from the drawer once docked
- [x] Bar visible on main pages only (hidden on the product form and the gallery)
- [x] Product form rebuilt with full-width design-system bars, dropdowns included
- [x] CI green, merged, release **v24** published with notes

## Later
- [ ] Replace the signing key with a secret (GitHub Secrets)
- [ ] Product editing / deletion from the list beyond the current swipe-free delete action
- [ ] Reports (profit per product / per investor) once the user asks for them

## Design system only (user request)
- [x] Delete every feature outside the design system page (inventory, dock, drawer, account, settings, Room)
- [x] Name every gallery element (`N.M ComponentName` captions)
- [x] Shrink checkbox, switch, radio and slider
- [x] Center banner text, remove the extra gap in action banners
- [ ] Re-record Paparazzi snapshots (`selection`, `feedback`)

## Home shell (user request)
- [x] Empty home page (Dashboard) and empty tab pages
- [x] Bottom bar like the reference: Dashboard, Inventory, Suppliers, POS, Reports (design-system colors)
- [x] Side drawer opened by swipe, square corners: Buyers, Settings
- [x] Settings page containing the design system page
- [x] Animations (drawer, pages, pill) and fog under the bar
- [ ] Build real screens for each page

## Local database (user request)
- [x] Room entities, DAOs, database and Hilt module for the store
- [x] Bottom bar and drawer recolored to the light reference
- [ ] Domain models + repositories on top of the DAOs, then connect the screens

## Customizable bar (user request)
- [x] Bar color = card surface color
- [x] Long-press a bar icon to swap it with a drawer page, persisted

## Inventory (user request)
- [x] Chart intensity grows with the value (design system)
- [x] Inventory list + corner add button
- [x] Add-product page with all requested fields, scan, supplier / investor selectors, unit, low-stock alert
- [ ] Investors page (needed to unlock the investor fields), edit/delete product, system notifications for low stock

## Sheet, splash, photos (user request)
- [x] Add product as a bottom sheet with fields grouped by type
- [x] Welcome animation from the app icon pieces
- [x] Bigger photos in the list, cover-style photo in the sheet

## Inventory cards (user request)
- [x] Product cards like the reference with an accent edit (pencil) button
- [x] Edit product through the same bottom sheet
- [ ] Delete product, investors page

## Categories and cards (user request)
- [x] Splash icon centered
- [x] Card: colored expiry date, cost price, total stock cost
- [x] Sheet stops below the top; Alert level label no longer wraps
- [x] Category strip with long-press edit mode (delete / add)

## White bars, search, delete (user request)
- [x] White header + bottom bar, fog behind drawer and sheet
- [x] Delete product, total stock profit, red card for expired products
- [x] Inventory search with barcode scan, portrait scanner

## System bars, fog, scanner (user request)
- [x] White status bar and system navigation bar; app bottom bar back to the surface color
- [x] Stronger fog behind the drawer and sheets
- [x] Scanner in landscape (superseded below)

## Suppliers, settings, pack size (user request)
- [x] Scanner always portrait (`PortraitCaptureActivity`), no phone rotation
- [x] First inventory card lower so the top fog no longer covers it
- [x] Settings is a sub-page: back arrow returns to Dashboard, bottom bar hidden
- [x] Suppliers page: Purchase / Suppliers tabs, add supplier (name + phone), green dial button, supplier products list
- [x] Quantity per pack with automatic pack cost and pack price
- [ ] Next: Investors page, low stock notifications

## Purchases and supplier accounts (user request)
- [x] Removed "add supplier" from the add-product form (suppliers are managed on the Suppliers page)
- [x] Black cart bar on the Purchase tab; cart sheet with quantities, costs, profit and paid amount
- [x] Buying adds the quantities to stock automatically (one transaction)
- [x] Pick a supplier phone number from the phone contacts
- [x] Pack profit (green) on the product bar in the Purchase tab
- [x] Accounts tab: accordion per supplier with purchases, paid, sales, debt (red badge) and pay-debt action

## Cart, search, colors, dark mode (user request)
- [x] Cart shows previous supplier debt and the amount owed after the purchase
- [x] Search (with barcode scan) in the top bar of Suppliers, same as Inventory
- [x] Quantity between the + and - buttons in the cart; clear-cart action
- [x] Back arrow in Settings returns to the page it was opened from
- [x] Inventory card shorter, title lower and bold; product images and bold titles on the Suppliers page
- [x] Base colors (background, panel, primary, accent) editable per palette in the design system page
- [x] Dark mode: text and icons without an explicit color now follow the palette instead of defaulting to black

## Bar color, mandatory updates, filters (user request)
- [x] New `bar` palette color for the bottom bar and drawer (editable in the design system page)
- [x] Updates are mandatory: no skip button, dialog cannot be dismissed
- [x] Shorter inventory card; first-card gap reduced on Inventory and Suppliers
- [x] Print statement (last purchases and payments) next to Pay debt
- [x] Long press a Suppliers tab to swap its place; order is saved
- [x] Settings shows the version; tap shows the latest release notes
- [x] Cart sheet opens full and scrolls like the add-product sheet; page title in the top bar is bold
- [x] Inventory filters: All, Low stock, Out of stock, Expiring soon, Expired

## Filter popup, invoice items, cart sheet (user request)
- [x] Filter icon before the "All" category chip opens a popup with the stock filters (filter strip removed)
- [x] Purchases keep product names, quantities and unit costs; the printed statement lists them
- [x] Smaller gap above the cart bar; add buttons of Inventory and Suppliers share the same position
- [x] Sheets draw a white surface under the system navigation bar; cart sheet scrolls only its product list
- [x] Suppliers page always opens on the first tab of the saved order
- [x] Supplier pickers: list as wide as the field, with the supplier name and product count (also in add product)

## Debt in cart, extra payment, drawer (user request)
- [x] Removed "Total cost" from the product card
- [x] Cart sheet always shows the previous balance and the balance after the purchase; paying more than the total makes the supplier owe the shop (shown in green, also in Accounts and the statement)
- [x] Cart bar hidden while the cart sheet is open
- [x] Sub-pages (Settings, Design system) no longer open the drawer by swiping

## Supplier tools (user request)
- [x] Reorder button beside the supplier picker: adds the supplier's low stock products to the cart
- [x] Edit and delete supplier (delete also removes its purchases and payments; products stay)
- [x] Purchase and payment history per supplier in a sheet, with details
- [x] Share the statement as a PDF through WhatsApp
- [x] WhatsApp chat button before the call button; country code set in Settings for numbers starting with 0

## Drawer, notifications, supplier card (user request)
- [x] Side drawer redesigned: the page slides aside like a card (rounded, scaled) and the page names arrive one by one; uses `ink` / `onInk`
- [x] Notifications: bell with count in the top bar and a Notifications page (low stock, out of stock, expiring, expired, supplier debts), derived from the data
- [x] Edit and delete of a supplier are hidden until the card is tapped (labeled buttons)
- [x] Cart bar stays visible when the cart sheet is open
- [x] Overpaid purchases show "Supplier owes you" in green in the history
- [x] Shared PDF uses the same layout as the printed statement
- [x] System notification when a new update is released (once per version; Android 13+ permission requested)
- [x] Drawer lists only pages not pinned in the bottom bar (plus Notifications, Settings)
- [x] Drawer open/close distortion: page card composited offscreen, blur only while a sheet is open
- [x] Replacing the current page's bar slot switches to the new page
- [x] Notifications: Important / Alerts tabs, tap opens the item in its page
- [ ] Next: system notifications for low stock, expiry and debts

- [x] Clients page (was Buyers): Clients tab (add with phone/contact, tap card for Edit/Delete, WhatsApp and call) and Accounts tab (total, paid, remaining; red debt, green credit; receive payment, add debt)
- [x] Supplier accounts show a green "Owes you" badge when the supplier owes the shop
- [x] Drawer closing: page background no longer shows a dark/gray edge before it finishes closing
- [x] Bars keep one line; long text scrolls (marquee)
- [x] Profile icon on every client bar, shop icon on every supplier bar
- [x] Inventory cards: red for expired or sold out, yellow for low stock or expiring soon; notification cards tinted the same way
- [x] Drawer closing: eased motion so no gap (gray or white) shows
- [x] Notifications removed from the side drawer (still reachable from the bell)
- [x] POS page (normal page colors; the black-to-dark entrance was dropped), no top bar, search bar with scanner, categories, product cards (price, stock), swipe-up cart handle, full-page cart with quantities, discount (percent or amount), optional client with partial payment (rest becomes client debt), sale saved and stock reduced
- [ ] Next: Reports page, sale receipts, returns
- [x] POS cart page redone like the Suppliers cart sheet but full screen; black cart handle bar; crash on opening the cart fixed (spring overshoot made the corner size negative)
- [x] POS cart rebuilt exactly like the purchase cart: black cart bar plus modal cart sheet (lines, discount, client, totals, sell button); drag-up cart page removed
- [x] POS: fog under the category strip like other pages; weighed products (kg/liter) open a price dialog, the quantity is price / unit price and is taken from stock
- [x] POS cart: discount is a collapsed AppAccordion with a green badge when applied
- [x] POS: hold a cart (Hold button in the cart sheet, "Held (n)" chip restores or deletes; held carts live in memory only)
- [x] POS: quick add inside the cart sheet (name search, typed or scanned barcode)
- [x] Clients: PDF statement shared on WhatsApp, and a history sheet with sales, payments and debts (Accounts tab)

## Round: suppliers order, held button, demo data, animation
- [x] Suppliers tab first on the Suppliers page
- [x] POS held carts as a floating button instead of a category chip
- [x] Demo data loader in Settings
- [x] Shared page entrance animation (`Reveal`) on all main pages
- [ ] Verify on a device and tune animation delays

## Round: investors page
- [x] Investors page with Investors / Investments tabs
- [x] Investor-product link shown per investor with profit share
- [x] Payouts and history (schema v8)
- [x] Demo data with investors and linked products
- [ ] Verify on a device

## Round: investor ownership model
- [x] Shop commission instead of investor share, schema v9 migration
- [x] "Owned by" label in inventory
- [x] Purchase of investor stock becomes investor debt; repayment and payout ledgers
- [ ] Verify on a device; decide how to record stock losses (expired or damaged) against the investor

## Round: investor detail page, settings sections
- [x] Investor detail page with tabs (Summary, Products, Sales money, Purchases)
- [x] Settings in titled sections
- [x] Delete demo data
- [ ] Verify on a device

## Round: write-offs and old stock
- [x] Write-off feature, loss on the owner (investor or shop)
- [x] Existing stock charged to the investor when linked
- [ ] Show the shop loss total in Reports once that page exists
- [ ] Verify on a device

## Round: Arabic
- [x] Arabic strings, language switch, right-to-left fixes
- [ ] Review the Arabic wording on a device

## Dashboard
- [x] Professional home page (KPIs with deltas, chart, attention, finance, stock value, top products, quick actions)
- [ ] Verify on a real device

## Logs
- [x] Log page with copy (one / all) and delete (one / all), crash capture
- [ ] Verify on a real device

## Claude design system
- [x] Claude / Claude Dark palettes
- [x] Claude fonts applied to the Claude palettes
- [ ] Radii and shadows of the Claude tokens (conflict with flat style; not applied)
