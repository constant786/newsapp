# Chakri Barta — Push Notifications Setup (`README-FIRST.md`)

## Do This ONE Thing Immediately After Downloading

**Extract `Chakri-Barta-Notifications.zip` into a NEW, separate folder** (for example, `C:\Projects\Chakri-Barta-Notifications`).

**IMPORTANT — Do NOT overwrite your working local project folder or its private Firebase files:**
- Keep your existing `android/app/google-services.json`
- Keep your existing `firebase/.firebaserc`
- Keep your existing `web/public/firebase-config.js`
- Keep your existing `firebase/firestore.rules` (with your real approved Owner UID)

The new Cloud Functions deployment is completely isolated inside `firebase-functions/` so deploying Functions will **never** touch or overwrite your working Hosting setup or Firestore Rules.

---

## Billing Requirement (Read Before Step 4)

Deploying any Firebase Cloud Function requires upgrading your Firebase project from the free **Spark** plan to the **Blaze (pay-as-you-go)** plan:
- **No-cost monthly tier on Blaze**: 2,000,000 invocations/month, 400,000 GB-seconds, 200,000 CPU-seconds, 5 GB outbound networking/month, and 120 Cloud Build minutes/day.
- **Important caution**: Blaze applies to the whole Firebase project and has no default hard spend cap. Before deploying, set a Google Cloud **budget alert** (e.g., ₹100 / $1–$5) in **Firebase Console → Usage and billing → Details & settings**, and accept the **Artifact Registry cleanup policy** prompt when Firebase CLI deploys.
- Nothing has been upgraded, deployed, or pushed yet.

---

## Setup & Verification Steps (In Order)

### Step 1 — Copy Only the Updated Files Into Your Repo (Windows CMD / File Explorer)
From the extracted `Chakri-Barta-Notifications\` folder, copy **only** these added/updated items into your existing local git repo (do **not** overwrite `firebase/firestore.rules`, `firebase/.firebaserc`, `web/public/firebase-config.js`, or `android/app/google-services.json`):
- `firebase-functions\` (entire new folder)
- `android\app\build.gradle.kts`
- `android\app\src\main\AndroidManifest.xml`
- `android\app\src\main\res\drawable\ic_notification.xml`
- `android\app\src\main\res\values\strings.xml`
- `android\app\src\main\java\com\chakribarta\app\MainActivity.kt`
- `android\app\src\main\java\com\chakribarta\app\ui\FeedScreen.kt`
- `android\app\src\main\java\com\chakribarta\app\notifications\` (entire new folder)
- `android\app\src\test\java\com\chakribarta\app\NotificationConfigTest.kt`
- `.gitignore` and `.github\workflows\ci.yml`

### Step 2 — Run Local Unit Tests & Push to GitHub (Windows CMD)
In your existing local repo folder:
```cmd
cd firebase-functions\functions
npm test
cd ..\..
git status
git add .
git commit -m "Add FCM push notifications (Android + isolated Cloud Function)"
git push origin main
```
Verify `git status` shows **no** `.env`, `.firebaserc`, `google-services.json`, or `firebase-config.js` files staged.

### Step 3 — Build & Install the Debug APK on One Android Phone (GitHub)
1. Open your repository on **GitHub → Actions → Phase 1 CI & Debug APK**.
2. Confirm all 4 jobs pass (`Web Admin Unit Tests`, `Cloud Functions Push Notification Tests`, `Firestore Security Rules Tests`, `Android Unit Tests & Debug APK`).
3. Download the `chakri-barta-debug-apk` artifact, unzip `app-debug.apk`, and install it on **one** Android test phone.
4. Connect the phone over USB (or check Logcat) and copy the single-device test token printed by the debug build:
   ```cmd
   adb logcat -s ChakriBartaFCM
   ```
   Copy the value after `Test FCM token:`.

### Step 4 — Upgrade to Blaze & Set a Budget Alert (Firebase Console)
1. Open **Firebase Console → your Chakri Barta project → Upgrade (bottom-left)** and switch to **Blaze**.
2. Go to **Usage and billing → Details & settings → Budget alerts** and create a low monthly alert (e.g., ₹100 / $1–$5).
3. Verify your Firestore database region (e.g., `asia-south1`).

### Step 5 — Deploy Cloud Function in Single-Phone Test Mode (Windows CMD)
Run these commands inside the isolated `firebase-functions` folder (this does **not** touch Hosting or Firestore Rules):
```cmd
cd firebase-functions
copy .firebaserc.example .firebaserc
```
Edit `firebase-functions\.firebaserc` and replace `YOUR_FIREBASE_PROJECT_ID` with your real Firebase Project ID.

Next, create your local `.env` with your **one** test phone's token:
```cmd
cd functions
copy .env.example .env
```
Edit `firebase-functions\functions\.env` and set:
```env
TEST_FCM_TOKEN=PASTE_YOUR_SINGLE_PHONE_TOKEN_HERE
FUNCTIONS_REGION=asia-south1
```
Install dependencies and deploy **only** the function:
```cmd
npm install
cd ..
firebase login
firebase deploy --only functions:notifyOnPublishedNotice
```

### Step 6 — Verify All Test Cases on Your One Phone (Phone + Firebase Console)
1. **Permission denied (Android 13+)**: Toggle **Alerts** ON → tap **Don't allow** → verify switch stays OFF.
2. **Permission allowed**: Enable permission and toggle **Alerts** ON → verify **Job updates** channel exists in Android App Info → Notifications.
3. **New real test notice (background)**: Send app to background, publish a real notice (`isDemo` unchecked) from your Admin page, or use a separate test project for synthetic notices → verify **1** notification arrives with title **Chakri Barta** and the published headline; tap it → verify it opens the feed.
4. **New real test notice (foreground)**: Keep app open, publish another real notice (use a test project for synthetic notices) → verify **1** notification arrives (not 2).
5. **Duplicate / republish guard**: Unpublish that test notice and publish it again → verify **no** second notification is sent (check **Firebase Console → Functions → Logs** for `Duplicate or republished notice skipped` and Firestore `notification_deliveries/{noticeId}`).
6. **Draft & Demo**: Save a draft and publish a demo notice (`isDemo` checked) → verify **no** notification is sent.

### Step 7 — Switch From Test Token to Public Topic (Windows CMD, Only When Ready)
Once Step 6 passes:
1. Only after approval, clear `TEST_FCM_TOKEN` and explicitly set `ENABLE_PUBLIC_PUSH=true` in the local Functions `.env`. If both are unset, no notification is sent.
2. Redeploy only the function:
   ```cmd
   cd firebase-functions
   firebase deploy --only functions:notifyOnPublishedNotice
   ```
3. Verify **Alerts OFF**: Turn the **Alerts** switch OFF on your phone, publish a genuine notice or use a test project, and confirm your phone receives nothing. Turn **Alerts** back ON to receive future notices.
