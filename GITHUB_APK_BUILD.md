# StudyXTasleem — GitHub se APK Build Setup

Is project mein `.github/workflows/build-apk.yml` add kar diya gaya hai taaki aap **GitHub** se seedha `.apk` file build aur download kar sakein.

## Configured GitHub Android SDK & Toolchain
- **Android SDK Platforms:** `platforms;android-36.1` & `platforms;android-36` (`compileSdk 36.1`, `targetSdk 36`, `minSdk 24`)
- **Android Build-Tools:** `build-tools;36.0.0` & `platform-tools`
- **Auto License Acceptance:** `accept-android-sdk-licenses: true` + `sdkmanager --licenses`
- **JDK & Gradle:** Temurin JDK `21` + Gradle `9.3.1`

## Step 1: Project ko GitHub par Push karein
1. AI Studio ke **Settings / GitHub** menu se **Push to GitHub** karein (ya **Export ZIP** download karke apne GitHub repo mein upload karein).
2. Dhyaan rakhein ki `.github/workflows/build-apk.yml`, `debug.keystore.base64`, aur `app/google-services.json` repo mein push hon.

## Step 2: GitHub par Automatic APK Build dekhein
- Jaise hi code `main` ya `master` branch par push hoga, GitHub **Actions** tab mein **"Build StudyXTasleem APK"** workflow apne aap start ho jayega.
- Aap manually bhi **GitHub Repo → Actions → Build StudyXTasleem APK → Run workflow** par click karke APK bana sakte hain.

## Step 3: APK Download & Phone mein Install karein
1. Workflow green tick (`✔`) ke saath complete hone par us build par click karein.
2. Neeche **Artifacts** section mein **`StudyXTasleem-Debug-APK`** par click karke `.zip` download karein.
3. ZIP extract karein — uske andar **`StudyXTasleem-debug.apk`** milega.
4. Phone mein transfer karke install karein (`Allow from this source` enable karke).

## Step 4 (Optional): GitHub Releases ya Signed Release APK/AAB ke liye
- **Direct Release page par APK chahiye:** Repo mein ek tag push karein (jaise `v1.0.0`), GitHub **Releases** tab mein APK attach ho jayega.
- **Play Store Signed Release APK/AAB ke liye:** GitHub Repo **Settings → Secrets and variables → Actions** mein yeh 3 secrets add karein:
  - `KEYSTORE_BASE64` (aapke `.jks` keystore ka base64, alias `upload`)
  - `STORE_PASSWORD`
  - `KEY_PASSWORD`
