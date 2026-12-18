# চাকরি বার্তা (Chakri Barta) — Phase 1

A Bengali Android news feed for Indian government job notices (Kotlin + Jetpack Compose) paired with a private, mobile-friendly Firebase Hosting web admin console and owner-locked Cloud Firestore rules.

> **Disclaimer:** Independent project — not a government service or official government app.

---

## Repository Structure

- `android/` — Kotlin + Jetpack Compose Android app (`com.chakribarta.app`), guest read-only feed, vertical swipe cards, pull-to-refresh, unit tests.
- `web/` — Minimal mobile-friendly owner admin page (`web/public/`) and pure logic unit tests (`web/tests/`). No public signup UI.
- `firebase/` — `firestore.rules` (default-deny, separate `draft_notices` and `published_notices`, approved owner UID enforcement), `firestore.indexes.json`, `firebase.json`, and emulator security rules tests (`firebase/tests/firestore.rules.test.mjs`).
- `.github/workflows/ci.yml` — Runs web tests, Firestore emulator rules tests, Android unit tests, and builds an installable debug APK artifact.

---

## Exact Setup Steps (One-Time)

### 1. Create the Firebase Project (Free Spark Plan)
1. Open [Firebase Console](https://console.firebase.google.com/) and click **Add project**.
2. Name it (for example, `chakri-barta`) and disable Google Analytics if you want a faster setup.
3. Go to **Build → Firestore Database → Create database**, select a region close to India (e.g., `asia-south1` Mumbai), and start in **Production mode** (we will deploy our own strict rules in Step 5).

### 2. Enable Owner-Only Email/Password Sign-In & Get Your Approved UID
1. Go to **Build → Authentication → Get started → Sign-in method**.
2. Enable **Email/Password** (leave "Email link" off) and click **Save**.
3. Go to the **Users** tab and click **Add user**.
4. Enter your private owner email and a strong password, then click **Add user**.
5. Copy the generated **User UID** from the table (you will paste it into `firebase/firestore.rules`).
   - *Security note:* Do not add a signup page or share this password. Even if someone finds your Hosting URL or creates an account via REST API, Firestore rules deny all writes and draft reads unless `request.auth.uid` matches this exact UID.

### 3. Add the Android App to Firebase
1. In Firebase Console → **Project settings → General → Your apps**, click the **Android** icon.
2. Enter Android package name: `com.chakribarta.app` (must match `android/app/build.gradle.kts`).
3. Download `google-services.json` and save it locally as `android/app/google-services.json` (this file is gitignored; do not commit real credentials).

### 4. Add the Web App to Firebase (for the Admin Console)
1. In Firebase Console → **Project settings → General → Your apps**, click the **Web (`</>`)** icon.
2. Register the app (e.g., `chakri-barta-admin`) and copy the `firebaseConfig` object (`apiKey`, `authDomain`, `projectId`, `appId`).
3. Copy `web/public/firebase-config.example.js` to `web/public/firebase-config.js` (gitignored) and paste your real `firebaseConfig` values.

### 5. Set Your Approved Owner UID & Deploy Rules + Hosting
1. Open `firebase/firestore.rules` and replace `__REPLACE_WITH_APPROVED_OWNER_UID__` with the exact **User UID** from Step 2.
2. Copy `firebase/.firebaserc.example` to `firebase/.firebaserc` and replace `YOUR_FIREBASE_PROJECT_ID` with your Firebase Project ID.
3. Install Firebase CLI (if not installed) and deploy from the `firebase/` directory:
   ```bash
   npm install -g firebase-tools
   firebase login
   cd firebase
   firebase deploy --only firestore:rules,firestore:indexes,hosting
   ```
4. Note the **Hosting URL** printed at the end (for example, `https://<your-project-id>.web.app`). Open it in Chrome on your phone and bookmark it.

### 6. Push to GitHub & Get the Installable Debug APK
1. Create a new private (recommended) GitHub repository and push this project:
   ```bash
   git init
   git add .
   git commit -m "Phase 1: Chakri Barta Android feed, web admin, and Firestore rules"
   git branch -M main
   git remote add origin https://github.com/<your-username>/<your-repo>.git
   git push -u origin main
   ```
2. Base64-encode your downloaded `android/app/google-services.json`:
   - **Windows PowerShell:**
     ```powershell
     [Convert]::ToBase64String([IO.File]::ReadAllBytes("android\app\google-services.json")) | Set-Clipboard
     ```
   - **macOS / Linux:**
     ```bash
     base64 -w 0 android/app/google-services.json
     ```
3. In your GitHub repo, go to **Settings → Secrets and variables → Actions → New repository secret**:
   - Name: `GOOGLE_SERVICES_JSON_BASE64`
   - Value: paste the base64 string.
4. Go to the **Actions** tab → **Phase 1 CI & Debug APK** → click **Run workflow** (or push a commit).
5. Verify all three jobs pass:
   - `Web Admin Unit Tests`
   - `Firestore Security Rules Tests` (tests unauthenticated, signed-in non-owner, and approved owner permissions)
   - `Android Unit Tests & Debug APK`
6. Download the `chakri-barta-debug-apk` artifact, unzip `app-debug.apk`, transfer it to your Android phone, and install it.

---

## Phase 1 Launch Test (Admin-to-Phone Demo)

1. Open the installed **চাকরি বার্তা** app on your Android phone. It opens directly (no login) and shows the empty state (or existing published cards) plus the independent non-government disclaimer at the bottom.
2. Open Chrome on your phone and go to your Firebase Hosting URL (`https://<your-project-id>.web.app`).
3. Sign in with your owner email and password.
4. Fill in a demo notice:
   - **Bengali Headline:** e.g., `পশ্চিমবঙ্গ পুলিশ কনস্টেবল নিয়োগ ২০২৬ (ডেমো)`
   - **Two-Line Bengali Summary:** 1–2 concise lines in Bengali
   - **Agency:** e.g., `WBPRB`
   - **Type:** `Recruitment`
   - **Deadline:** leave blank (to verify it is never guessed) or pick a real date
   - **Official Notice URL:** e.g., `https://prb.wb.gov.in/`
   - Check **Mark as Demo Notice**
5. Tap **Preview** to inspect the card, then tap **Publish Notice**. Wait until the green confirmation banner appears after Firestore returns.
6. Switch back to the already-installed **চাকরি বার্তা** Android app (do **not** reinstall).
7. **Pull down to refresh** (or tap the top-right refresh icon).
8. Confirm the new Bengali card appears at the top with the **ডেমো বিজ্ঞপ্তি • DEMO** badge and working **অফিশিয়াল বিজ্ঞপ্তি দেখুন** button.
9. Optional verification of edit & unpublish without duplicates:
   - In Chrome Admin → **Published & Drafts**, tap **Edit** on the demo notice, change the headline, and tap **Update Published**. Pull to refresh in Android — the same card updates in place (no duplicate).
   - Tap **Unpublish** in Chrome Admin, then pull to refresh in Android — the card disappears from the guest feed and moves back to **Drafts** in Admin.

---

## Running Tests Locally (Optional)

- **Web Admin unit tests:**
  ```bash
  cd web && npm test
  ```
- **Firestore rules tests** (requires Java 17+ and `firebase-tools`):
  ```bash
  cd firebase && npm install
  firebase emulators:exec --project chakri-barta-rules-test --only firestore "npm test"
  ```
- **Android unit tests** (requires JDK 17 + Android SDK):
  ```bash
  cd android && gradle testDebugUnitTest
  ```
