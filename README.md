# Trust Service (`pk.trustservice.app`)

Local service marketplace connecting customers and verified service providers across Pakistan with **direct Cash on Visit** settlement (no in-app bank accounts or withdrawal payouts).

## App Configuration
- **App Name**: Trust Service
- **Application ID**: `pk.trustservice.app`
- **Firestore Database**: `ai-studio-android-madad-a410fa99-4a56-44b2-8c63-a160f2d2530b`
- **Support Email**: `shwebstudio1@gmail.com`
- **Privacy Policy URL**: `https://trustservice.pk/privacy-policy`

## Local Tests
```bash
node --test admin-web/kyc-parser.test.mjs
./gradlew :app:testDebugUnitTest
```

## Release Signing (Signed AAB for Google Play)
Do **not** commit keystores to the repo. Configure these GitHub Repository Secrets (**Settings -> Secrets and variables -> Actions**):

| Secret | Description |
| :--- | :--- |
| `UPLOAD_KEYSTORE_BASE64` | Base64-encoded `.jks` upload keystore |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Private key password |
| `KEY_ALIAS` | Upload key alias |
| `GOOGLE_SERVICES_JSON` | Contents of `app/google-services.json` (if omitted from git) |

Generate an upload keystore locally once:
```bash
keytool -genkeypair -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias trustservice-upload
base64 -w 0 upload-keystore.jks
```
Then add the upload key's **SHA-1** and **SHA-256** fingerprints to your project settings for Google Sign-In.

## Hosting the Privacy Policy
Upload `/admin-web/privacy-policy.html` to a public HTTPS page matching `https://trustservice.pk/privacy-policy`, and enter that exact URL in **Google Play Console -> App content -> Privacy Policy**.

## Google Play Console Closed Testing Checklist (Mandatory Before Production)
For new personal Play Console accounts, Google requires Closed Testing before Production access:
1. Upload the signed `TrustService-release.aab` to the **Closed testing** track.
2. Add **at least 12 real testers** (unique Gmail accounts) and share the opt-in link.
3. Keep all 12+ testers **opted in continuously for at least 14 days**.
4. Have testers actively browse services, test bookings, call/WhatsApp buttons, account deletion, and provider registration.
5. Note: If you previously installed an older debug-signed APK, **uninstall it first** before installing the Play/release build (different signing key).

## Onboarding Real Service Providers (Karigars)
No fake or sample providers are preloaded. Real karigars must:
1. Install Trust Service and create/sign in to their account (Google or Email).
2. Switch to **Become a Service Provider** (or choose Provider during sign-up).
3. Enter business phone, categories (including custom categories), service areas, and estimated PKR rate range.
4. Submit CNIC photo, selfie, and optional trade certificate for manual admin review in `/admin-web`.
