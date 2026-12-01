# Dev-Manager-Mobile (Owlex Manager)

Android app built with Kotlin + Jetpack Compose. It is a store/business manager: inventory,
suppliers, investors, owner profile.

## Tech
- Kotlin, Jetpack Compose (Material 3)
- Architecture: MVVM + Clean (ui / domain / data)
- Hilt for DI, Room for storage, Coroutines + Flow
- Navigation Compose, Retrofit when needed
- minSdk 26, targetSdk latest

## Commands
- Build: gradle assembleDebug
- Test: gradle test
- Lint: gradle lint

## Rules
- One screen = Composable + ViewModel + a single UiState
- No business logic inside Composables
- UI text only in string resources. English is the source language (`res/values/strings.xml`); the Arabic translation lives only in `res/values-ar/strings.xml`. Every new string needs both. No Arabic anywhere else (code, docs, comments), except the language's own name `language_ar`
- Never add a library without recording it in `docs/DECISIONS.md`

## Icons (mandatory)
- Single source: https://github.com/rendinjast/iconsax-react (Iconsax, MIT). No Material Icons.
- Convert with `scripts/iconsax_to_vd.py` to VectorDrawables and use `painterResource`. Details: docs/ICONS.md
- Linear for unselected, Bold for selected.

## UI
- Flat colors, no gradients or shadows, Comic Neue font; the system is documented in docs/DESIGN_SYSTEM.md
- Build and release run through GitHub Actions (APK published to Releases automatically). Check the
  build after every push: `gh run list -R Owlex-dev/Dev-Manager-Mobile`

## Workflow (mandatory)
1. Before starting, read docs/PROGRESS.md and docs/TASKS.md
2. After every task: update both files and make a small commit
3. When blocked: record it in docs/BUGS.md (error, files, what was tried)
