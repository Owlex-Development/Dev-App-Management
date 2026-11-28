# Icons — Iconsax

**Single icon source:** https://github.com/rendinjast/iconsax-react (MIT license,
docs/ICONSAX_LICENSE.txt)
Layout: `icons/<Style>/<Category>/<name>.svg` — styles: Linear, Bold, Bulk, Broken, Outline, TwoTone.

## Rules
- Never use Material Icons or icons from anywhere else. If an icon is missing, search the source first.
- Default: **Linear** for unselected, **Bold** for selected and for semantic states.
- Never copy an SVG by hand; convert it with the script (it produces a VectorDrawable named
  `ix_<style>_<name>.xml`, dashes become underscores):
  ```
  git clone --depth 1 https://github.com/rendinjast/iconsax-react /tmp/iconsax-react
  python3 scripts/iconsax_to_vd.py Linear home-2 heart
  python3 scripts/iconsax_to_vd.py Bold home-2 heart
  ```
- Usage: `Icon(painterResource(R.drawable.ix_linear_home_2), contentDescription, tint = ...)`
- Colors are converted to black inside the file; always color through `tint`.
- Find an icon name: `ls /tmp/iconsax-react/icons/Linear/*/ | grep <word>`

## Currently used (25 drawables, all referenced from code)
- **Linear:** box (inventory), setting-2 (settings), menu, color-swatch, star, add, edit-2,
  task-square, user, search-normal-1, arrow-left, arrow-right, arrow-right-2, arrow-down-2, arrow-up,
  close-circle, danger, eye, eye-slash
- **Bold:** star, close-circle, danger, info-circle, tick-circle (semantic states + drawer title)
- The two rules: Linear for unselected, Bold for selected/semantic states.
- `edit-2` was generated with the script for the account bar; `home-2` was deleted again with the home
  page: `python3 scripts/iconsax_to_vd.py Linear edit-2`

## Added for the home shell
- **Linear + Bold:** element-3 (dashboard), box (inventory), truck (suppliers), receipt-2 (POS), chart-2 (reports)
- **Linear:** profile-2user (buyers), setting-2, menu, arrow-left, color-swatch
- **Bold (added):** profile-2user, setting-2 (selected state when these pages sit in the bottom bar)
- **Linear (added):** call (supplier dial button)
- **Linear (added):** shopping-cart, minus, call-add (cart bar, quantity steppers, contact picker)
- **Linear (added):** printer (print statement), receipt-text (version / release notes)
- **Linear (added):** filter (inventory filters popup)
- **Linear (added):** message (WhatsApp chat), share, refresh-2
- **Linear/Bold (added):** notification (bell, notifications page)- **Bold (added):** profile-circle (client bars), shop (supplier bars); Linear shop converted too
- **Linear (added):** discount-shape (POS discount)
- **Linear/Bold (added):** trend-up (Investors page)
