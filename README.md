# Trade Profit

Trade Profit is a private Dofus trading journal for Android and Windows. It
replaces a personal spreadsheet: you enter the prices you observe, move items
through the trading stages, and keep an accurate history of profit and ROI.

It does **not** claim to provide live marketplace prices or Ankama account
history. Dofus item names, types, levels, and icons are reference metadata;
trade prices always come from the user.

## What it tracks

- Watchlist, Bought, Listed, and Sold stages
- Buy, target, listing, and final sale prices
- Quantity, marketplace fees, and other costs
- Expected and realized profit and ROI
- Listing-price changes and item price history
- Time to sell and grouped item performance
- Search, stage filters, and most-profitable sorting
- Local-first storage with optional Google sign-in and Supabase sync
- Verified in-app updates from published GitHub releases

The bundled French catalog contains more than 17,000 items from the Dofusdude
API. Icons are downloaded only when needed and cached by the apps.

## Project layout

- `app` — Android app built with Jetpack Compose
- `desktopApp` — Windows app built with Compose Desktop
- `core` — shared trade calculations, price history, and cloud merge logic
- `tools/sync_dofus_catalog.ps1` — refreshes the bundled item catalog

## Requirements

- JDK 17
- Android SDK 35 for Android builds
- A full JDK containing `jpackage` only if an `.exe` or `.msi` is required

## Build and test

```powershell
.\gradlew.bat :core:test :app:assembleDebug :desktopApp:compileKotlin
.\gradlew.bat :desktopApp:run
```

Useful packages:

```powershell
.\gradlew.bat :app:assembleOptimized
.\gradlew.bat :desktopApp:packageUberJarForCurrentOS
```

The Android Studio JBR may compile and run the project but lacks `jpackage`.
Point `JAVA_HOME` to a full JDK before building the native Windows installer:

```powershell
.\gradlew.bat :desktopApp:packageDistributionForCurrentOS
```

## Data and privacy

Both apps work offline. Android stores an atomic JSON journal in app-private
storage. Windows stores its local journal at:

```text
%APPDATA%\TradeProfit\trade_records.json
```

Google sign-in is optional. When enabled, records are synchronized through a
private Supabase table protected by Row Level Security. The client uses only a
Supabase publishable key; database passwords, Google client secrets, and
service-role keys must never be committed.

## Optional cloud sync setup

1. Copy `.env.example` to `.env` and set `SUPABASE_PUBLISHABLE_KEY`.
2. In Google Cloud, create a Web OAuth client for Trade Profit.
3. Add this Google authorized redirect URI:

   ```text
   https://vffuwkorbgipwftjtcst.supabase.co/auth/v1/callback
   ```

4. Enable Google in the Supabase Auth providers page and enter the OAuth client
   ID and secret there.
5. In Supabase Auth URL configuration, allow:

   ```text
   tradeprofit://auth
   http://localhost:*
   ```

The Google secret belongs only in the Supabase dashboard.

## Releases and updates

Android and Windows check the repository's latest published GitHub release.
When a newer version is available, the app downloads the platform-specific
asset, verifies its size and GitHub-provided SHA-256 digest when available, and
hands installation to the operating system for user approval.

Android updates require the same signing key for every release. Configure these
GitHub Actions repository secrets before pushing the first version tag:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`
- `SUPABASE_URL`
- `SUPABASE_PUBLISHABLE_KEY`

`ANDROID_KEYSTORE_BASE64` is the release JKS file encoded as Base64. Back up the
original keystore securely; losing it prevents installed Android copies from
accepting future updates.

After merging a version bump, publish both platforms by pushing a matching tag:

```powershell
git tag v3.6.3
git push origin v3.6.3
```

The release workflow builds a signed `trade-profit-android.apk`, a Windows
installer named `trade-profit-windows-x64.msi`, and a one-file portable build
named `trade-profit-windows-portable.exe`. The portable build needs no installer,
manual extraction, or separate Java runtime: download it and open it. On first
launch it verifies and prepares its private runtime in the current user's local
app cache, then reuses that cache on later launches. These stable filenames are
part of the updater contract and should not be changed without updating the
clients.

## Refresh the item catalog

```powershell
.\tools\sync_dofus_catalog.ps1
```

The refresh script validates category counts and icon URL hosts before
replacing the asset. The app can still accept manual item names if the catalog
is unavailable.
