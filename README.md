# Tally — Expressive Financial Tracker (Phase 1, Offline-First)

Native Android personal finance tracker built with **Kotlin**, **Jetpack Compose**, **Material 3 Expressive**, **Room**, and **DataStore**, matching the **Tally** Stitch design (`projects/8570304668571239129`).

## Included in Phase 1
- **Offline-first local storage:** Room SQLite database (`categories`, `wallets`, `transactions`) + DataStore user preferences. No backend or account required.
- **Bilingual UI (EN / ID):** Runtime language switcher in **Settings / Setelan** backed by `values/strings.xml` (English) and `values-in/strings.xml` (Bahasa Indonesia).
- **Light & Dark Themes:** Full Material 3 Expressive tonal palette from Stitch `DESIGN.md` with System / Light / Dark toggle.
- **6 Milestones Completed:**
  1. Project scaffold, Material 3 Expressive theme, bottom navigation, and GitHub Actions cloud build.
  2. Room schema, seeded default categories (`8` expense, `3` income) and wallets (`Tunai`, `Bank`, `E-Wallet`), and reactive queries.
  3. Today's Overview (`Utama`), `Catat cepat` presets, card/list view toggle, and Add/Edit/Delete Transaction screen with quick-amount chips.
  4. Full Transaction History views (`Tampilkan semua` grouped by day and `Tampilkan semua (per transaksi)` flat list) with search & type filters.
  5. Reports & Breakdown (`Laporan`) with period selector, net balance & savings rate, stacked distribution bar, chart mode, and Weekly/Monthly drill-down dialogs.
  6. Settings (`Setelan`), Manage Categories (`Kelola kategori`), offline JSON/CSV export & JSON restore, daily 20:00 reminder notification, and isolated delete-all confirmation.

## Cloud Build (No Local Android Studio Required)
Push this folder to a GitHub repository:

```bash
cd "c:\Users\hp\Documents\Android Projects\Tally"
git init
git add .
git commit -m "Initial Tally Phase 1 offline-first app"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

GitHub Actions (`.github/workflows/build.yml`) will automatically:
1. Run unit tests (`gradle testDebugUnitTest`)
2. Build the APK (`gradle assembleDebug`)
3. Upload `tally-debug-apk` under the **Actions** tab (retained for 30 days) for direct download and install on your Android phone.

## Optional: Exact Web Fonts
For exact Stitch web-font parity, drop `Plus Jakarta Sans`, `Instrument Sans`, and `Red Hat Mono` `.ttf` files into `app/src/main/res/font/` and wire them in `ui/theme/Type.kt`.
