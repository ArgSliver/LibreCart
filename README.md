<p align="center">
  <img src="app/src/main/res/drawable-nodpi/ic_librecart_logo.png" alt="LibreCart Logo" width="128" />
</p>

<h1 align="center">LibreCart</h1>

<p align="center">
  <strong>Offline FOSS Grocery List &amp; Multi-Store Shopping Run Manager for Android</strong>
</p>

<p align="center">
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.librecart.app%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FArgSliver%2FLibreCart%22%2C%22author%22%3A%22ArgSliver%22%2C%22name%22%3A%22LibreCart%22%7D">
    <img src="https://github.com/ImranR98/Obtainium/blob/main/assets/graphics/badge_obtainium.png?raw=true" alt="Get it on Obtainium" height="54" />
  </a>
</p>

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
- **Home-Screen Widgets (Zero Battery Polling)**: 4 adaptive light/dark widgets — **New Item** (1-tap straight to adding an item), **Quick Actions & Run** (New Item, Start Run, Lists, All Items + live multi-store status), **Grocery List** (switch lists right on the home screen & tap items to add to Run), and **Grocery Run (Cart)** (live store summary & tap to check off items).
- **Undo on Delete**: Deleting an item, list, category, store, or clearing your Grocery Run shows an **Undo** button right in the bottom bar (restoring photos and list/category/store assignments too).
- **Full Theme Customization**: Device Theme (Material You), Light, Dark, AMOLED Black, Catppuccin (Latte, Frappé, Macchiato, Mocha), Linux themes (Nord, Gruvbox Dark, Dracula, Tokyo Night), an interactive **HSV Color Wheel** custom accent picker, and Light/Dark switch confirmation dialog.
- **Offline JSON Backup & Restore**: Export/import all lists, categories, stores, items, active Grocery Run, and embedded photos locally.

## Release & Obtainium Auto-Updates
Tap the **Get it on Obtainium** badge above to add LibreCart directly to Obtainium for automatic signed updates, or download the latest APK from [Releases](https://github.com/ArgSliver/LibreCart/releases).

See [RELEASE_AND_OBTAINIUM.md](RELEASE_AND_OBTAINIUM.md) for the full walkthrough on setting up your permanent Android signing keystore in GitHub Actions Secrets so Obtainium auto-updates work cleanly on every `v*` tag push.

## Building Locally
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Credits & Icon Attribution
- **App Logo**: Groceries icon from [Flaticon](https://www.flaticon.com/free-icons/groceries), used under the Flaticon License (commercial and personal use, digital or printed media, unlimited/perpetual/worldwide, modifications and derived works permitted with attribution). See [NOTICE.md](NOTICE.md) for full notices.
- **License**: LibreCart source code is licensed under [GNU GPL v3.0](LICENSE).
