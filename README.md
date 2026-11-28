# Owlex Manager (Android)

Store and small-business manager built with Kotlin + Jetpack Compose on a flat in-house design system
(6 palettes, Comic Neue, Iconsax icons), with in-app updates through GitHub Releases.

## Status
- CI green — latest release **v22** (`main`); the current branch adds the store features below.
- Navigation: drawer (Inventory / Settings) + a **5-slot dock** at the bottom; drag a drawer row into the
  bar to dock it (docked icons leave the drawer) and drag it out to get it back. The bar keeps the flat
  52dp style and shows on main pages only.
- Screens: **Inventory** (start page: product list + add FAB), **New product** form, **Settings**,
  **Design system gallery**.
- Local **Room** database stores products, suppliers, investors, the owner account and the dock layout.
- English only — no Arabic resources or text anywhere in the project.

## Tech
| | |
|---|---|
| Language | Kotlin 2.0.21, Java 17 |
| UI | Jetpack Compose (BOM 2024.12.01), Material 3 |
| Build | AGP 8.7.3, compileSdk/targetSdk 35, minSdk 26 |
| DI | Hilt 2.52 + KSP |
| Storage | Room 2.6.1 (KSP), database `owlex-manager.db` |
| Navigation | Navigation Compose 2.8.5 (routes: home / inventory / product/new / settings / gallery) |
| Tests | Paparazzi 1.3.5 (snapshots), JUnit4 |

## Build and test
```bash
gradle assembleDebug            # or assembleRelease
gradle test                     # snapshot tests (Paparazzi)
gradle verifyPaparazziDebug     # compare against goldens
gradle recordPaparazziDebug     # re-record goldens
```
> The repository has no Gradle wrapper (it cannot be generated in this environment); use gradle 8.9,
> exactly like CI does.

## Release
Every push to `main` touching `app/**` runs `.github/workflows/release.yml`: builds the APK, sets
`versionCode = github.run_number`, and publishes it as a release tagged `v<N>` with generated notes.
The app polls `releases/latest`, and the update dialog shows the release's **What's new** text.
> Signing currently uses the fixed `app/debug.keystore` in the repository (required so an update can be
> installed over the previous build). It **must** be replaced by a secret key through GitHub Secrets
> before any real publishing.

## Structure
```
app/src/main/java/com/owlex/devmanager/
├── MainActivity.kt        entry point + palette persistence (SharedPreferences)
├── ui/AppRoot.kt          drawer + scaffold + top bar (page name) + NavHost + drag overlay
├── ui/dock/               AppDestination, DockBar (5 slots), drag/wiggle modifiers, DockViewModel
├── ui/screens/            SettingsScreen, GalleryScreen
├── ui/screens/inventory/  InventoryScreen + ProductFormScreen (+ ViewModels)
├── ui/account/            AccountViewModel, drawer account bar, profile dialog
├── ui/components/         components, fields, display, feedback, charts, motion, RTL, fog, images
├── ui/theme/              palettes (Theme) + Tokens + Type + Spacing + Color + Shape
├── domain/                Store models (Product, Supplier, Investor, Account) + repository contracts
├── data/local/            Room entities, DAOs, database
├── data/repository/       repository implementations
├── di/                    Hilt modules for the database and repositories
└── update/                in-app updates through GitHub Releases
```

## Docs
- [Design system](docs/DESIGN_SYSTEM.md)
- [Architecture decisions](docs/DECISIONS.md)
- [Icons (Iconsax)](docs/ICONS.md)
- [Tasks](docs/TASKS.md) · [Progress](docs/PROGRESS.md) · [Bugs](docs/BUGS.md)

## License and assets
- **Comic Neue** font — OFL: [docs/COMIC_NEUE_LICENSE.txt](docs/COMIC_NEUE_LICENSE.txt)
- **Iconsax** icons — MIT: [docs/ICONSAX_LICENSE.txt](docs/ICONSAX_LICENSE.txt), converted with
  `scripts/iconsax_to_vd.py`
