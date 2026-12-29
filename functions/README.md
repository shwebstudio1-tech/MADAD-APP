# Trust Service — JazzCash Merchant Backend Setup

Project ID: **`gen-lang-client-0285737719`**  
Functions Base URL (after deploy): **`https://asia-south1-gen-lang-client-0285737719.cloudfunctions.net`**

## Easy 1-Command Setup
Once JazzCash sends you your **Merchant ID**, **Password**, and **Integrity Salt**, run:

```bash
bash functions/setup.sh
```

That script will automatically:
1. Sign you in to Firebase (`firebase login`).
2. Securely save all 3 JazzCash credentials in **Firebase Secret Manager** (never inside the APK or source code).
3. Install backend dependencies and deploy Cloud Functions + Firestore Security Rules.

## After running `setup.sh`
1. Paste this public URL into `EscrowConfig.PAYMENT_BACKEND_BASE_URL` in `app/src/main/java/com/example/data/model/MadadModels.kt`:
   ```
   https://asia-south1-gen-lang-client-0285737719.cloudfunctions.net
   ```
2. Inside the **JazzCash Merchant Portal**, set your IPN URL to:
   ```
   https://asia-south1-gen-lang-client-0285737719.cloudfunctions.net/jazzCashIpn
   ```
3. Keep `JAZZCASH_ENV=sandbox` while testing; switch to `production` in `functions/.env` when going live.
