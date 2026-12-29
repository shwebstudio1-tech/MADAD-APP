#!/usr/bin/env bash
set -euo pipefail

PROJECT_ID="gen-lang-client-0285737719"
REGION="asia-south1"
BASE_URL="https://${REGION}-${PROJECT_ID}.cloudfunctions.net"

echo "=== Trust Service — JazzCash Merchant Backend Setup ==="
echo "Project: ${PROJECT_ID}"
echo ""

if ! command -v firebase >/dev/null 2>&1; then
  echo "Installing Firebase CLI..."
  npm install -g firebase-tools
fi

echo "Step 1/4: Sign in to Firebase (opens browser)..."
firebase login

echo ""
echo "Step 2/4: Enter your JazzCash Merchant credentials."
echo "(These go straight to Firebase Secret Manager — never into your APK or code.)"
firebase functions:secrets:set JAZZCASH_MERCHANT_ID --project "${PROJECT_ID}"
firebase functions:secrets:set JAZZCASH_PASSWORD --project "${PROJECT_ID}"
firebase functions:secrets:set JAZZCASH_INTEGRITY_SALT --project "${PROJECT_ID}"

echo ""
echo "Step 3/4: Installing backend packages..."
npm --prefix functions install

echo ""
echo "Step 4/4: Deploying Cloud Functions & Firestore Security Rules..."
firebase deploy --only functions,firestore:rules --project "${PROJECT_ID}"

echo ""
echo "=== DONE! ==="
echo "1. Copy this URL into EscrowConfig.PAYMENT_BACKEND_BASE_URL:"
echo "   ${BASE_URL}"
echo "2. In JazzCash Merchant Portal, set IPN URL to:"
echo "   ${BASE_URL}/jazzCashIpn"
