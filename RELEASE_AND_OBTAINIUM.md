# Release Signing, GitHub Actions Secrets & Obtainium Setup Guide

Android requires every update to an installed APK to be signed with the **exact same cryptographic key**. If a CI workflow generates a brand-new keystore on each run, Android rejects the update ("App not installed as package conflicts with an existing package") and Obtainium auto-updates break.

LibreCart's `.github/workflows/release.yml` is built to **refuse** to build without your permanent keystore secrets so your signing key never changes.

---

## Step 1: Generate Your Permanent Release Keystore (Once Only!)

Run this command on your computer (keep the generated `.jks` file in a safe backup like a password manager — **never commit it to git**, `.gitignore` already blocks `*.jks`):

```bash
keytool -genkeypair -v \
  -keystore librecart-release.jks \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias librecart
```

You will be prompted to pick:
- A **keystore password** (save this — you'll enter it as `KEYSTORE_PASSWORD`)
- A **key password** (press Enter to reuse the same password, or pick a separate one — you'll enter it as `KEY_PASSWORD`)
- Your name/organization details (anything you like)

---

## Step 2: Base64-Encode the Keystore File

Convert `librecart-release.jks` into a single-line base64 string so it can be stored in GitHub Actions Secrets:

- **Linux:**
  ```bash
  base64 -w 0 librecart-release.jks > librecart-release.b64
  cat librecart-release.b64
  ```
- **macOS:**
  ```bash
  base64 -i librecart-release.jks | tr -d '\n' > librecart-release.b64
  cat librecart-release.b64
  ```
- **Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("librecart-release.jks")) | Set-Content -NoNewline librecart-release.b64
  Get-Content librecart-release.b64
  ```

Copy the entire base64 string, then delete the temporary `librecart-release.b64` file (keep `librecart-release.jks` safely backed up offline!).

---

## Step 3: Add the 4 GitHub Actions Repository Secrets

1. Open your GitHub repository in a browser.
2. Go to **Settings** → **Secrets and variables** → **Actions**.
3. Click **New repository secret** and add these **4 exact secrets**:

| Secret Name | Value |
|---|---|
| `KEYSTORE_BASE64` | The entire single-line base64 output from Step 2 |
| `KEYSTORE_PASSWORD` | The keystore password you chose in Step 1 |
| `KEY_ALIAS` | `librecart` (or whatever `-alias` you used in Step 1) |
| `KEY_PASSWORD` | The key password you chose in Step 1 |

4. Also confirm GitHub Actions has write permission to publish Releases:
   - Go to **Settings** → **Actions** → **General** → **Workflow permissions**
   - Ensure **Read and write permissions** is selected (our workflow also declares `permissions: contents: write`).

---

## Step 4: Push Code & Trigger a Signed Release

From inside the project directory, connect your GitHub repo once:

```bash
git remote add origin https://github.com/<YOUR_USERNAME>/<YOUR_REPO>.git
```

Then for every release (including updating an existing tag cleanly):

```bash
git add -A
git commit -m "v1.0.0: Initial release of LibreCart"
git push origin main
git tag -f v1.0.0
git push -f origin v1.0.0
```

When GitHub receives the `v*` tag:
1. `.github/workflows/release.yml` automatically sets `versionName` (`1.0.0`) and monotonic `versionCode` (`10000`) from the tag.
2. Decodes your permanent `KEYSTORE_BASE64` into runner temp storage, signs the release APK, verifies the certificate with `apksigner`, and deletes the temp keystore.
3. Publishes a GitHub Release with `LibreCart-v1.0.0.apk` and `SHA256SUMS.txt`.

> **Tip for future updates**: Bump the tag (e.g. `v1.0.1`, `v1.1.0`, `v1.2.1`) so `versionCode` increases (`10001`, `10100`, `10201`). Android requires `versionCode` to be >= the currently installed version for Obtainium to install an update in place.

---

## Step 5: Add to Obtainium for Auto-Updates

1. Open **Obtainium** on your Android phone.
2. Tap **Add App**.
3. Paste your GitHub repository URL: `https://github.com/<YOUR_USERNAME>/<YOUR_REPO>`
4. Leave source as **GitHub** (auto-detected).
5. Tap **Add** → **Install**!
6. From now on, every time you push a new `vX.Y.Z` tag, Obtainium will automatically detect the new release and update LibreCart seamlessly in place with your data preserved!
