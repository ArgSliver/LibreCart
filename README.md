# LibreCart — Offline FOSS Grocery List & Shopping Run Manager

LibreCart is a 100% offline, battery-optimized, open-source (GPL-3.0) Android grocery app built with Kotlin, Jetpack Compose, and Room SQLite.

## Why LibreCart?
- **Zero Internet Permission**: Provably offline (`AndroidManifest.xml` does not request `INTERNET` or `ACCESS_NETWORK_STATE`).
- **Battery Optimized**: Zero background services, zero wake locks, zero telemetry/analytics, downscaled local image storage, and an **AMOLED True Black** theme.
- **Pocket Sense-Style Categories**: Ships with 12 built-in grocery categories (editable) plus unlimited custom categories. Set each category to show **custom colors + icons** OR a **custom photo** (from camera or gallery).
- **Item Photos**: Snap or attach a photo of any item so you always recognize the exact brand/package at the shelf — tap any thumbnail for a full-screen view.
- **Multiple Lists with Changeable Icons**: Organize Home Groceries, Travel & Road Trip, Bulk & Pantry, or any custom list, each with its own icon and color.
- **Customizable Stores & Logos**: Pre-loaded with Walmart, Costco, Aldi, Casey's, Target, Kroger, Trader Joe's, and Sam's Club — rename any store, add local hometown stores, pick brand colors, or attach custom store logo images.
- **All Saved Items Catalog**: Browse every saved item across all lists in one place and sort by **Name (A–Z / Z–A)**, **Grocery List**, **Category**, **Store**, **Newest**, or **Oldest**, plus quick filters.
- **Grocery Run (Cart) with Multi-Store Auto-Filtering**:
  - Add only the items you need for today's trip into your **Grocery Run**.
  - Automatically detects which stores you need to visit (e.g., *Walmart + Aldi*) and summarizes remaining items per store.
  - Switch the **per-store dropdown** when you walk into a store so you only see that store's items, grouped by category, with a live progress bar.
- **Full Theme Customization**: Device Theme (Material You), Light, Dark, AMOLED Black, Catppuccin (Latte, Frappé, Macchiato, Mocha), Linux themes (Nord, Gruvbox Dark, Dracula, Tokyo Night), an interactive **HSV Color Wheel** custom accent picker, and Light/Dark switch confirmation dialog.
- **Offline JSON Backup & Restore**: Export/import all lists, categories, stores, items, active Grocery Run, and embedded photos locally.

## Release & Obtainium Auto-Updates
See [RELEASE_AND_OBTAINIUM.md](RELEASE_AND_OBTAINIUM.md) for the full walkthrough on setting up your permanent Android signing keystore in GitHub Actions Secrets so Obtainium auto-updates work cleanly on every `v*` tag push.

## Building Locally
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Credits & Icon Attribution
- **App Logo**: Groceries icon from [Flaticon](https://www.flaticon.com/free-icons/groceries), used under the Flaticon License (commercial and personal use, digital or printed media, unlimited/perpetual/worldwide, modifications and derived works permitted with attribution). See [NOTICE.md](NOTICE.md) for full notices.
- **License**: LibreCart source code is licensed under [GNU GPL v3.0](LICENSE).
