# Trust Service Separate Web Admin Dashboard

Yeh standalone Admin Panel hai jo **Trust Service Android app** se alag hai (Play Store par publish karne ki zaroorat nahi).

## Features
- **Google Sign-In** (sirf verified `shwebstudio1@gmail.com` ya active `admins` collection docs allowed)
- **KYC Review** — provider ka naam, business type, private/public phone, categories, coverage areas, rates, working hours, `PUBLIC`/`HIDDEN` visibility badge, aur CNIC/selfie/work proof photos inspect karke **Approve / More Info / Reject / Suspend / Activate** karein (verified badge sirf admin approval ke baad milta hai)
- **Support Tickets / Complaints** — filter, search, reply, In Review / Resolve / Dismiss
- **Payments / Escrow** — server-verified JazzCash Merchant ledger (`payment_records`): har payment mein buyer, provider, booking ID, service, gross PKR, 10% commission, net PKR, merchant txn ref / RRN, aur **Release / Mark Disputed / Refund** actions (atomic transactions)
- **Withdrawals / Payouts** — JazzCash/EasyPaisa requests (`withdrawals`): **Approve / Mark Paid / Reject & Refund Wallet** with server-backed wallet checks
- **Chats (Read-Only)** — buyer aur provider ke `direct_chats` (Direct Msg) aur `bookings` messages safe modal mein dekhein (sirf read-only moderation/dispute review ke liye)
- **Audit Logs** — har admin action ka immutable record
- **Light & Dark Mode**, responsive 3x2 desktop / 2x3 mobile stats grid

## Setup (Sirf 1 dafa)
1. **Firebase Console** -> Project `gen-lang-client-0285737719` -> **Project Settings** -> **Your apps** -> **Web (`</>`)** app config copy karein (`apiKey`, `authDomain`, `projectId`, `appId`).
2. **Authentication** -> **Settings** -> **Authorized domains** mein apna domain (`localhost`, `127.0.0.1`, ya Firebase Hosting domain) add karein.
3. Local chalane ke liye `admin-web` folder mein:
   ```bash
   npx serve .
   ```
4. Browser mein khol kar config paste karein aur `shwebstudio1@gmail.com` se sign in karein.

> Note: Tamam security rules (`firestore.rules`) server-side par enforced hain; client directly balances ya payment records write nahi kar sakta.
