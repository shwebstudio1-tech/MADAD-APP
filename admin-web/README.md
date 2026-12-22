# MADAD Separate Web Admin Dashboard

Yeh alag (standalone) Admin Panel hai jo **MADAD public Android app** se bilkul juda hai. Isay **Play Store par publish karne ki zaroorat nahi hai**.

## Features
- **Google Sign-In** (sirf verified `shwebstudio1@gmail.com` allowed)
- **KYC Review** — CNIC / Selfie / Work Proof photos inspect karein, Approve / More Info / Reject / Suspend / Activate
- **Support Tickets / Complaints** — filter, search, reply, In Review / Resolve / Dismiss
- **Withdrawals / Payouts** — JazzCash, EasyPaisa, Bank IBAN Approve / Mark Paid / Reject
- **Audit Logs** — har admin action ka mehfooz record
- **Light & Dark Mode**, responsive desktop + mobile layout

## Setup (Sirf 1 dafa)
1. **Firebase Console** kholein -> apna project -> **Project Settings** -> **Your apps** -> **Web (`</>`)** app add karein aur config values copy karein (`apiKey`, `authDomain`, `projectId`, `appId`).
2. **Firebase Console** -> **Authentication** -> **Settings** -> **Authorized domains** mein apna local/hosting domain (`localhost`, `127.0.0.1`, ya aap ka private Firebase Hosting domain) add karein.
3. Local test ke liye is folder mein simple web server chalayein:
   ```bash
   npx serve .
   ```
   ya private **Firebase Hosting** par deploy karein (`firebase deploy --only hosting`).
4. Browser mein URL kholein, pehli bar Firebase Web config paste karein (ya `firebase-config.example.js` ko `firebase-config.js` copy kar ke script tag add karein), aur `shwebstudio1@gmail.com` se sign in karein.

> Note: Public Android app (`:app`) se Admin Panel UI hata diya gaya hai. Tamam security rules (`firestore.rules`) server-side par abhi bhi bilkul active hain.
