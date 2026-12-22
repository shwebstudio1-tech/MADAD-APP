# Security Summary

**Reviewed Files**: 17
**Issues Resolved**: 7

### Issues Resolved
| Area | File | Line | What Was Happening | Impact | Status | How It Was Fixed |
|---|---|---|---|---|---|---|
| Cloud Backup & Cleartext Traffic | `app/src/main/AndroidManifest.xml` | 8 | Android Auto Backup was enabled without exclusion rules and cleartext HTTP traffic was not blocked. | Medium | Fixed | Set `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, and excluded `sharedpref`, `datastore`, `database`, and `file` in `data_extraction_rules.xml` and `backup_rules.xml`. |
| PII & Path Exposure in Logs | `app/src/main/java/com/example/data/firebase/FirestoreErrorHandler.kt` | 26 | Error handling serialized user UIDs, emails, and Firestore paths into logcat and returned the raw JSON string. | High | Fixed | Removed all user emails and UIDs from error output, gated redacted diagnostic logs behind `BuildConfig.DEBUG`, and returned a safe user-facing message. |
| Auth & ViewModel Error Leakage | `app/src/main/java/com/example/data/firebase/GoogleAuthManager.kt` | 96 | Auth and Firestore error handlers logged stack traces in release builds and surfaced raw exception strings to UI. | Medium | Fixed | Gated logs behind `BuildConfig.DEBUG` across `EmailAuthManager`, `GoogleAuthManager`, and `FoundationViewModel`, and returned sanitized messages to the UI. |
| Unsanitized Dialer & URI Intents | `app/src/main/java/com/example/core/MadadStrings.kt` | 516 | Phone URIs (`tel:`) were built directly from database strings without character sanitization or `ActivityNotFound` guards, and photo decoders did not verify URI schemes. | Medium | Fixed | Added `sanitizePhoneForDialer`, `launchSafeDialer`, and `isSafeContentUri` (`content://` only) across booking, tracking, chat, profile, and KYC screens. |
| Unverified Token Database Access | `firestore.rules` | 11 | Firestore `isSignedIn()` accepted any `request.auth != null`, allowing newly signed-up unverified accounts to query Firestore directly outside the verification gate. | High | Fixed | Required `request.auth.token.email_verified == true` in `isSignedIn()` so unverified accounts are rejected by security rules as well as the UI. |
| Cross-User Notification Spoofing | `firestore.rules` | 254 | Any signed-in user could write arbitrary notification types targeting any recipient user ID. | High | Fixed | Added `isAllowedNotificationCreate()` restricting notification types and verifying booking participant ownership via `existsAfter` / `getAfter` (or admin status for KYC notifications). |
| Weak Sign-Up Password & Release Stripping | `app/build.gradle.kts` | 46 | Release builds did not enable code obfuscation/log stripping, and email sign-up allowed 6-character passwords. | Medium | Fixed | Enabled `isMinifyEnabled = true` and `isShrinkResources = true` with R8 log stripping and `@Keep` DTO preservation, and enforced 8+ alphanumeric passwords on Sign-Up. |

### Safeguards Verified
| Area | File | How It's Protected |
|---|---|---|
| Secrets & API Credentials | `.env.example`, `app/build.gradle.kts` | Zero hardcoded API secrets or service keys in source code; release credentials read strictly from environment variables. |
| Authentication & Role Control | `app/src/main/java/com/example/data/firebase/GoogleAuthManager.kt`, `firestore.rules` | Uses Google Credential Manager and Firebase Auth; Firestore forbids client self-promotion to `admin` or self-verification of provider KYC badges. |
| Booking & Financial Integrity | `firestore.rules`, `app/src/main/java/com/example/data/repository/MarketplaceRepository.kt` | Booking state transitions enforce participant checks and valid state machines; withdrawal requests enforce positive bounds and immutable status until admin review. |
| Least-Privilege Permissions & Media | `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/example/ui/home/ProfileAndEditScreens.kt` | Declares only `INTERNET` permission; uses zero-permission Android Photo Picker (`PickVisualMedia`) instead of broad storage permissions. |

## PoC Verification

### 1. Unverified Token Bypass on Firestore
#### Summary
| Field | Value |
|---|---|
| Issue Type | Missing Email Verification Enforcement at Database Boundary |
| Impact | High |
| Affected File | `firestore.rules:11` |
| Test Scenario | Authenticated Firebase REST user with `email_verified: false` attempts to list `providers` or create a document in `users`. |

#### How It Was Fixed
Updated `isSignedIn()` in `firestore.rules` to verify both `request.auth != null` and `request.auth.token.email_verified == true`.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Unverified user token (`email_verified: false`) sends a Firestore read/write request to `/providers` or `/users/{uid}`. | Request enters security rules evaluation |
| 2 | `match /providers/{providerId}` and `match /users/{userId}` evaluate `isSignedIn()` at `firestore.rules:11`. | `request.auth.token.email_verified == true` evaluates to `false` |
| 3 | Default-deny rule and collection rules reject the operation. | **Handled Safely (Permission Denied)** |

#### Conclusion
**Fix Verified** - Unverified email accounts cannot read or write any Firestore collection even if the client UI gate is bypassed.

---

### 2. Cross-User Notification Spoofing
#### Summary
| Field | Value |
|---|---|
| Issue Type | Unauthorized Cross-User Write |
| Impact | High |
| Affected File | `firestore.rules:254` |
| Test Scenario | `other_user_99` attempts to create a `VERIFICATION_RESULT` or `BOOKING_REQUESTED` notification targeting `provider_mardan_1` without being an admin or booking participant. |

#### How It Was Fixed
Added `isValidNotification()` type allowlisting and `isAllowedNotificationCreate()` ownership verification against `bookings/$(data.relatedId)` (or `isAdmin()` for verification results).

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | Signed-in outsider writes to `/notifications/ntf_spoof_1` with `actorId == request.auth.uid` and `type == 'VERIFICATION_RESULT'`. | Write enters `match /notifications/{notificationId}` |
| 2 | `isValidNotification()` checks allowed enum types (`firestore.rules:246`), then `isAllowedNotificationCreate()` checks `isAdmin()` (`firestore.rules:259`). | `isAdmin()` returns `false` and booking participant check fails |
| 3 | Firestore rejects the document creation before committing. | **Handled Safely (Permission Denied)** |

#### Conclusion
**Fix Verified** - Attackers can no longer spam or phish arbitrary MADAD users through fabricated notifications.

---

### 3. Dialer URI / USSD Injection via Tampered Phone Field
#### Summary
| Field | Value |
|---|---|
| Issue Type | Unsanitized External Intent URI |
| Impact | Medium |
| Affected File | `app/src/main/java/com/example/core/MadadStrings.kt:516` |
| Test Scenario | A tampered phone payload such as `*21*123456789#` or `+923001234567;123` is passed to the Call Provider button. |

#### How It Was Fixed
Added `MadadStrings.sanitizePhoneForDialer()` and `MadadStrings.launchSafeDialer()`, plus `isValidPhone()` (`^\\+?[0-9]{7,15}$`) in `firestore.rules`.

#### Step-by-Step Trace
| Step | What Happens in the Code | Outcome |
|---|---|---|
| 1 | User taps the call action in `BookingDetailsScreen`, `BookingTrackingScreen`, or `BookingChatScreen`. | Invokes `MadadStrings.launchSafeDialer()` (`MadadStrings.kt:528`) |
| 2 | `sanitizePhoneForDialer()` scans for `*`, `#`, `,`, `;`, `?`, `&` (`MadadStrings.kt:519`) and enforces 7–15 digits. | Returns `null` on `*21*...#` or DTMF sequences |
| 3 | Dialer `Intent.ACTION_DIAL` is aborted and a localized `Toast` is shown instead; Firestore `isValidPhone()` (`firestore.rules:16`) also blocks malformed strings at write time. | **Handled Safely** |

#### Conclusion
**Fix Verified** - Crafted USSD/DTMF strings are blocked at both the database schema layer and the Android Intent launcher.
