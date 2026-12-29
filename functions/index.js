/**
 * Trust Service (MADAD) — JazzCash Merchant Gateway, Escrow & Provider Wallet Backend
 *
 * Security invariants:
 * - Merchant credentials (JAZZCASH_MERCHANT_ID, JAZZCASH_PASSWORD, JAZZCASH_INTEGRITY_SALT)
 *   live ONLY in Google Cloud / Firebase Secret Manager. They are NEVER returned to the client
 *   and NEVER compiled into the Android APK.
 * - Buyers never see any personal phone number; checkout posts server-signed parameters
 *   directly from an ephemeral HTML auto-submit form to JazzCash's official HTTPS gateway.
 * - Every callback/IPN signature is verified with HMAC-SHA256 + crypto.timingSafeEqual,
 *   and pp_Amount must exactly match the server-stored amount in paisa.
 * - Escrow release (10% commission deducted once) and provider withdrawals run strictly in
 *   server-side Firestore transactions; availableBalancePkr can NEVER go negative.
 */

const crypto = require("crypto");
const { onRequest } = require("firebase-functions/v2/https");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { defineSecret, defineString } = require("firebase-functions/params");
const admin = require("firebase-admin");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

admin.initializeApp();

const DATABASE_ID = "ai-studio-android-madad-a410fa99-4a56-44b2-8c63-a160f2d2530b";
const db = getFirestore(DATABASE_ID);

// Secrets stored securely in Firebase Secret Manager (set via `firebase functions:secrets:set`)
const jcMerchantId = defineSecret("JAZZCASH_MERCHANT_ID");
const jcPassword = defineSecret("JAZZCASH_PASSWORD");
const jcIntegritySalt = defineSecret("JAZZCASH_INTEGRITY_SALT");

// Non-secret runtime configuration
const jcEnv = defineString("JAZZCASH_ENV", { default: "sandbox" });
const jcReturnUrl = defineString("JAZZCASH_RETURN_URL", { default: "" });
const commissionPercentParam = defineString("PLATFORM_COMMISSION_PERCENT", { default: "10" });

const MIN_WITHDRAWAL_PKR = 500;
const MAX_AMOUNT_PKR = 5000000;
const INTENT_TTL_MS = 15 * 60 * 1000;

function getCommissionPercent() {
  const parsed = Number.parseInt(commissionPercentParam.value() || "10", 10);
  if (!Number.isFinite(parsed) || parsed < 0 || parsed > 50) return 10;
  return parsed;
}

function calcCommission(amountPkr, pct) {
  return Math.floor((amountPkr * pct) / 100);
}

function getJazzCashPostUrl() {
  const env = (jcEnv.value() || "sandbox").trim().toLowerCase();
  return env === "production"
    ? "https://payments.jazzcash.com.pk/CustomerPortal/transactionmanagement/merchantform"
    : "https://sandbox.jazzcash.com.pk/CustomerPortal/transactionmanagement/merchantform";
}

const REGION = "asia-south1";
const DEFAULT_PROJECT_ID = "gen-lang-client-0285737719";

function getFunctionsBaseUrl() {
  const projectId =
    process.env.GCLOUD_PROJECT || process.env.GCP_PROJECT || DEFAULT_PROJECT_ID;
  return `https://${REGION}-${projectId}.cloudfunctions.net`;
}

function getCallbackUrl(req) {
  const configured = (jcReturnUrl.value() || "").trim();
  if (configured.startsWith("https://")) return configured;
  return `${getFunctionsBaseUrl()}/jazzCashCallback`;
}

function formatPktDateTime(dateObj) {
  // Asia/Karachi is UTC+5 year-round (no DST)
  const pkt = new Date(dateObj.getTime() + 5 * 60 * 60 * 1000);
  const pad = (n) => String(n).padStart(2, "0");
  return (
    String(pkt.getUTCFullYear()) +
    pad(pkt.getUTCMonth() + 1) +
    pad(pkt.getUTCDate()) +
    pad(pkt.getUTCHours()) +
    pad(pkt.getUTCMinutes()) +
    pad(pkt.getUTCSeconds())
  );
}

function computeJazzCashHash(params, integritySalt) {
  const sortedKeys = Object.keys(params)
    .filter((k) => (k.startsWith("pp_") || k.startsWith("ppmpf_")) && k !== "pp_SecureHash")
    .sort((a, b) => (a < b ? -1 : a > b ? 1 : 0));

  const values = [];
  for (const key of sortedKeys) {
    const val = params[key];
    if (val !== undefined && val !== null && String(val) !== "") {
      values.push(String(val));
    }
  }
  const hashString = `${integritySalt}&${values.join("&")}`;
  return crypto
    .createHmac("sha256", integritySalt)
    .update(hashString, "utf8")
    .digest("hex")
    .toUpperCase();
}

function verifyJazzCashHash(body, integritySalt) {
  const received = String(body.pp_SecureHash || "").trim().toUpperCase();
  if (!/^[A-F0-9]{64}$/.test(received)) return false;
  const expected = computeJazzCashHash(body, integritySalt);
  const a = Buffer.from(received, "utf8");
  const b = Buffer.from(expected, "utf8");
  return a.length === b.length && crypto.timingSafeEqual(a, b);
}

function escapeHtml(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function setCors(res) {
  res.set("Access-Control-Allow-Origin", "*");
  res.set("Access-Control-Allow-Headers", "Content-Type, Authorization");
  res.set("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
}

async function verifyBearerToken(req) {
  const authHeader = String(req.get("authorization") || "");
  if (!authHeader.startsWith("Bearer ")) {
    throw Object.assign(new Error("Missing Authorization Bearer token."), { status: 401 });
  }
  const idToken = authHeader.slice(7).trim();
  if (!idToken) {
    throw Object.assign(new Error("Empty ID token."), { status: 401 });
  }
  try {
    return await admin.auth().verifyIdToken(idToken);
  } catch {
    throw Object.assign(new Error("Invalid or expired authentication token."), { status: 401 });
  }
}

function hasMerchantSecrets() {
  const mid = (jcMerchantId.value() || "").trim();
  const pwd = (jcPassword.value() || "").trim();
  const salt = (jcIntegritySalt.value() || "").trim();
  return Boolean(mid && pwd && salt);
}

/**
 * 1) POST /initiateJazzCashPayment
 * Buyer sends { bookingId } after creating a REQUESTED booking with paymentMethod=JAZZCASH_ESCROW.
 * Returns { checkoutUrl, txnRefNo, amountPkr } — ZERO secrets or personal phone numbers exposed.
 */
exports.initiateJazzCashPayment = onRequest(
  {
    region: "asia-south1",
    secrets: [jcMerchantId, jcPassword, jcIntegritySalt]
  },
  async (req, res) => {
    setCors(res);
    if (req.method === "OPTIONS") return res.status(204).send("");
    if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });

    try {
      const decoded = await verifyBearerToken(req);
      const uid = decoded.uid;

      if (!hasMerchantSecrets()) {
        return res.status(503).json({
          code: "MERCHANT_NOT_CONFIGURED",
          error:
            "JazzCash Merchant Gateway credentials are not configured yet. Please set JAZZCASH_MERCHANT_ID, JAZZCASH_PASSWORD, and JAZZCASH_INTEGRITY_SALT in Firebase Secret Manager."
        });
      }

      const bookingId = String(req.body?.bookingId || "").trim();
      if (!bookingId || !/^[a-zA-Z0-9_-]{3,128}$/.test(bookingId)) {
        return res.status(400).json({ error: "Invalid bookingId." });
      }

      const bookingRef = db.collection("bookings").document(bookingId);
      const bookingSnap = await bookingRef.get();
      if (!bookingSnap.exists) {
        return res.status(404).json({ error: "Booking not found." });
      }
      const booking = bookingSnap.data();
      if (booking.customerId !== uid) {
        return res.status(403).json({ error: "Only the booking buyer can initiate payment." });
      }
      if (booking.paymentMethod !== "JAZZCASH_ESCROW") {
        return res.status(400).json({ error: "Booking is not a JazzCash Merchant payment." });
      }
      if (["HELD", "RELEASED"].includes(booking.escrowStatus)) {
        return res.status(409).json({ error: "This booking has already been paid." });
      }

      const amountPkr = Number(booking.estimatedPricePkr || 0);
      if (!Number.isInteger(amountPkr) || amountPkr <= 0 || amountPkr > MAX_AMOUNT_PKR) {
        return res.status(400).json({ error: "Booking amount must be a valid positive PKR integer." });
      }

      // Ensure provider exists, is active & admin-verified
      const providerSnap = await db.collection("providers").document(booking.providerId).get();
      if (!providerSnap.exists) {
        return res.status(404).json({ error: "Provider not found." });
      }
      const prov = providerSnap.data();
      if (prov.status !== "ACTIVE" || prov.verificationStatus !== "VERIFIED") {
        return res.status(403).json({ error: "Provider is not currently verified to receive escrow bookings." });
      }

      const pct = getCommissionPercent();
      const commissionPkr = calcCommission(amountPkr, pct);
      const providerNetPkr = amountPkr - commissionPkr;

      const now = new Date();
      const expiry = new Date(now.getTime() + 60 * 60 * 1000);
      const randSuffix = crypto.randomBytes(3).toString("hex").toUpperCase();
      const txnRefNo = `T${formatPktDateTime(now)}${randSuffix}`.slice(0, 20);
      const intentToken = crypto.randomBytes(24).toString("base64url");
      const returnUrl = getCallbackUrl(req);
      if (!returnUrl) {
        return res.status(500).json({ error: "Could not resolve HTTPS callback URL." });
      }

      const intentRef = db.collection("payment_intents").document(intentToken);
      const paymentRef = db.collection("payment_records").document(bookingId);

      const batch = db.batch();
      batch.set(intentRef, {
        token: intentToken,
        txnRefNo,
        bookingId,
        customerId: uid,
        providerId: booking.providerId,
        amountPkr,
        amountPaisa: amountPkr * 100,
        commissionPercent: pct,
        commissionPkr,
        providerNetPkr,
        serviceTitle: String(booking.serviceTitle || "Service Booking").slice(0, 80),
        returnUrl,
        used: false,
        expiresAt: new Date(now.getTime() + INTENT_TTL_MS),
        createdAt: FieldValue.serverTimestamp()
      });
      batch.set(paymentRef, {
        bookingId,
        customerId: uid,
        customerName: String(booking.customerName || "Customer").slice(0, 60),
        providerId: booking.providerId,
        providerName: String(booking.providerName || "Provider").slice(0, 60),
        serviceTitle: String(booking.serviceTitle || "Service Visit").slice(0, 80),
        method: "JAZZCASH_ESCROW",
        paymentSource: "JAZZCASH_MERCHANT",
        merchantTxnRefNo: txnRefNo,
        gatewayRrn: "",
        gatewayResponseCode: "",
        gatewayResponseMessage: "Awaiting buyer payment in JazzCash checkout",
        amountPkr,
        commissionPercent: pct,
        commissionPkr,
        providerNetPkr,
        escrowStatus: "INITIATED",
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp()
      });
      batch.update(bookingRef, {
        escrowStatus: "INITIATED",
        paymentReference: txnRefNo,
        updatedAt: FieldValue.serverTimestamp()
      });
      await batch.commit();

      const baseOrigin = getFunctionsBaseUrl();
      const checkoutUrl = `${baseOrigin}/jazzCashCheckout?token=${encodeURIComponent(intentToken)}`;

      return res.status(200).json({
        checkoutUrl,
        txnRefNo,
        amountPkr,
        commissionPercent: pct,
        expiresInSeconds: Math.floor(INTENT_TTL_MS / 1000)
      });
    } catch (err) {
      const status = err.status || 500;
      console.error("initiateJazzCashPayment error:", err.message);
      return res.status(status).json({ error: err.message || "Internal server error" });
    }
  }
);

/**
 * 2) GET /jazzCashCheckout?token=<opaqueToken>
 * Serves an ephemeral auto-submitting HTML POST form directly to JazzCash's official HTTPS gateway.
 * The client never sees Merchant ID, Password, or Integrity Salt in JSON or APK code.
 */
exports.jazzCashCheckout = onRequest(
  {
    region: "asia-south1",
    secrets: [jcMerchantId, jcPassword, jcIntegritySalt]
  },
  async (req, res) => {
    try {
      const token = String(req.query.token || "").trim();
      if (!token || token.length < 20 || token.length > 100) {
        return res.status(400).send("Invalid payment session.");
      }
      if (!hasMerchantSecrets()) {
        return res.status(503).send("JazzCash Merchant Gateway is not configured yet.");
      }

      const intentRef = db.collection("payment_intents").document(token);
      const intentSnap = await intentRef.get();
      if (!intentSnap.exists) {
        return res.status(404).send("Payment session not found.");
      }
      const intent = intentSnap.data();
      if (intent.used === true) {
        return res.status(410).send("This payment session has already been used.");
      }
      const exp = intent.expiresAt?.toDate ? intent.expiresAt.toDate() : new Date(0);
      if (Date.now() > exp.getTime()) {
        return res.status(410).send("Payment session expired. Please try again from the app.");
      }

      await intentRef.update({ used: true, openedAt: FieldValue.serverTimestamp() });

      const now = new Date();
      const expiry = new Date(now.getTime() + 60 * 60 * 1000);
      const fields = {
        pp_Version: "1.1",
        pp_TxnType: "",
        pp_Language: "EN",
        pp_MerchantID: jcMerchantId.value().trim(),
        pp_SubMerchantID: "",
        pp_Password: jcPassword.value().trim(),
        pp_BankID: "",
        pp_ProductID: "RETL",
        pp_TxnRefNo: intent.txnRefNo,
        pp_Amount: String(intent.amountPaisa),
        pp_TxnCurrency: "PKR",
        pp_TxnDateTime: formatPktDateTime(now),
        pp_BillReference: intent.bookingId.slice(0, 20),
        pp_Description: `Trust Service Booking ${intent.bookingId.slice(0, 12)}`,
        pp_TxnExpiryDateTime: formatPktDateTime(expiry),
        pp_ReturnURL: intent.returnUrl,
        ppmpf_1: intent.bookingId.slice(0, 80)
      };
      fields.pp_SecureHash = computeJazzCashHash(fields, jcIntegritySalt.value().trim());

      const actionUrl = getJazzCashPostUrl();
      const hiddenInputs = Object.entries(fields)
        .filter(([, v]) => v !== "")
        .map(([k, v]) => `<input type="hidden" name="${escapeHtml(k)}" value="${escapeHtml(v)}" />`)
        .join("\n");

      res.set("Cache-Control", "no-store, max-age=0");
      res.set("Content-Type", "text/html; charset=utf-8");
      return res.status(200).send(`<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Redirecting to JazzCash</title>
  <style>
    body { font-family: system-ui, -apple-system, sans-serif; display: flex; min-height: 100vh; align-items: center; justify-content: center; margin: 0; background: #f8fafc; color: #0f172a; }
    .box { text-align: center; padding: 28px; background: #fff; border-radius: 16px; box-shadow: 0 8px 24px rgba(15,23,42,0.08); max-width: 340px; }
    .btn { margin-top: 16px; padding: 12px 20px; border: 0; border-radius: 999px; background: #dc2626; color: #fff; font-weight: 700; cursor: pointer; }
  </style>
</head>
<body onload="document.getElementById('jcForm').submit()">
  <div class="box">
    <h3>Secure JazzCash Checkout</h3>
    <p>Redirecting you to JazzCash to complete your protected escrow payment of <strong>PKR ${escapeHtml(intent.amountPkr)}</strong>.</p>
    <form id="jcForm" method="POST" action="${escapeHtml(actionUrl)}">
      ${hiddenInputs}
      <button class="btn" type="submit">Continue to JazzCash</button>
    </form>
  </div>
</body>
</html>`);
    } catch (err) {
      console.error("jazzCashCheckout error:", err.message);
      return res.status(500).send("Unable to initialize JazzCash checkout.");
    }
  }
);

/**
 * Shared atomic callback processor for both browser returnURL and server-to-server IPN.
 */
async function processJazzCashResponse(payload) {
  const salt = jcIntegritySalt.value().trim();
  if (!verifyJazzCashHash(payload, salt)) {
    throw Object.assign(new Error("Invalid JazzCash signature (pp_SecureHash mismatch)."), { status: 403 });
  }

  const txnRefNo = String(payload.pp_TxnRefNo || "").trim();
  const responseCode = String(payload.pp_ResponseCode || "").trim();
  const responseMessage = String(payload.pp_ResponseMessage || "").trim().slice(0, 200);
  const rrn = String(payload.pp_RetreivalReferenceNo || "").trim().slice(0, 64);
  const receivedAmount = String(payload.pp_Amount || "").trim();

  if (!txnRefNo) {
    throw Object.assign(new Error("Missing pp_TxnRefNo."), { status: 400 });
  }

  const intentsSnap = await db
    .collection("payment_intents")
    .where("txnRefNo", "==", txnRefNo)
    .limit(1)
    .get();
  if (intentsSnap.empty) {
    throw Object.assign(new Error("Unknown transaction reference."), { status: 404 });
  }
  const intent = intentsSnap.docs[0].data();
  if (receivedAmount !== String(intent.amountPaisa)) {
    throw Object.assign(new Error("Transaction amount mismatch."), { status: 400 });
  }

  const bookingId = intent.bookingId;
  const bookingRef = db.collection("bookings").document(bookingId);
  const paymentRef = db.collection("payment_records").document(bookingId);
  const walletRef = db.collection("provider_wallets").document(intent.providerId);

  const succeeded = responseCode === "000";
  let finalStatus = succeeded ? "HELD" : "FAILED";

  await db.runTransaction(async (tx) => {
    const [bSnap, pSnap, wSnap] = await Promise.all([
      tx.get(bookingRef),
      tx.get(paymentRef),
      tx.get(walletRef)
    ]);
    if (!bSnap.exists || !pSnap.exists) {
      throw Object.assign(new Error("Booking or payment record missing."), { status: 404 });
    }
    const existingPay = pSnap.data();
    // Idempotency guard: never double-credit wallet
    if (["HELD", "RELEASED", "REFUNDED"].includes(existingPay.escrowStatus)) {
      finalStatus = existingPay.escrowStatus;
      return;
    }

    if (succeeded) {
      const booking = bSnap.data();
      const amountPkr = intent.amountPkr;
      if (wSnap.exists) {
        const w = wSnap.data();
        tx.update(walletRef, {
          heldBalancePkr: Number(w.heldBalancePkr || 0) + amountPkr,
          lastPaymentBookingId: bookingId,
          updatedAt: FieldValue.serverTimestamp()
        });
      } else {
        tx.set(walletRef, {
          providerId: intent.providerId,
          heldBalancePkr: amountPkr,
          availableBalancePkr: 0,
          pendingWithdrawalPkr: 0,
          totalEarnedPkr: 0,
          totalCommissionPkr: 0,
          totalWithdrawnPkr: 0,
          lastPaymentBookingId: bookingId,
          updatedAt: FieldValue.serverTimestamp()
        });
      }
      tx.update(paymentRef, {
        escrowStatus: "HELD",
        gatewayRrn: rrn,
        gatewayResponseCode: responseCode,
        gatewayResponseMessage: responseMessage || "Payment received & held in escrow",
        verifiedAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp()
      });
      tx.update(bookingRef, {
        escrowStatus: "HELD",
        paymentReference: txnRefNo,
        updatedAt: FieldValue.serverTimestamp()
      });
      tx.set(bookingRef.collection("events").document(), {
        bookingId,
        customerId: booking.customerId,
        providerId: booking.providerId,
        oldStatus: booking.status,
        newStatus: booking.status,
        actorId: "system_jazzcash",
        note: `JazzCash merchant payment PKR ${amountPkr} received & held safely in escrow (Ref: ${txnRefNo}).`,
        createdAt: FieldValue.serverTimestamp()
      });
      tx.set(db.collection("notifications").document(), {
        userId: booking.providerId,
        actorId: "system_jazzcash",
        type: "PAYMENT_VERIFIED",
        title: "Escrow Payment Secured",
        body: `PKR ${amountPkr} is safely held in escrow for ${booking.serviceTitle}. Complete the job so buyer can release payout.`,
        relatedId: bookingId,
        readFlag: false,
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp()
      });
      tx.set(db.collection("notifications").document(), {
        userId: booking.customerId,
        actorId: "system_jazzcash",
        type: "PAYMENT_VERIFIED",
        title: "Payment Held in Escrow",
        body: `Your JazzCash payment of PKR ${amountPkr} is confirmed and held until you confirm work is done.`,
        relatedId: bookingId,
        readFlag: false,
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp()
      });
    } else {
      tx.update(paymentRef, {
        escrowStatus: "FAILED",
        gatewayRrn: rrn,
        gatewayResponseCode: responseCode,
        gatewayResponseMessage: responseMessage || "Payment failed or cancelled",
        updatedAt: FieldValue.serverTimestamp()
      });
      tx.update(bookingRef, {
        escrowStatus: "FAILED",
        updatedAt: FieldValue.serverTimestamp()
      });
    }
  });

  return { bookingId, txnRefNo, status: finalStatus, responseCode, responseMessage };
}

/**
 * 3) POST /jazzCashCallback (Return URL for in-app WebView)
 */
exports.jazzCashCallback = onRequest(
  {
    region: "asia-south1",
    secrets: [jcIntegritySalt]
  },
  async (req, res) => {
    try {
      const payload = req.method === "POST" ? req.body : req.query;
      const result = await processJazzCashResponse(payload || {});
      const isOk = result.status === "HELD" || result.status === "RELEASED";
      const deepLink = `trustservice://payment-result?status=${encodeURIComponent(result.status)}&bookingId=${encodeURIComponent(result.bookingId)}&ref=${encodeURIComponent(result.txnRefNo)}`;

      res.set("Content-Type", "text/html; charset=utf-8");
      return res.status(200).send(`<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${isOk ? "Payment Held Safely" : "Payment Incomplete"}</title>
  <style>
    body { font-family: system-ui, -apple-system, sans-serif; display: flex; min-height: 100vh; align-items: center; justify-content: center; margin: 0; background: #f8fafc; color: #0f172a; }
    .card { text-align: center; padding: 28px; background: #fff; border-radius: 18px; box-shadow: 0 10px 26px rgba(15,23,42,0.08); max-width: 340px; }
    .pill { display: inline-block; padding: 6px 14px; border-radius: 999px; font-weight: 700; font-size: 13px; background: ${isOk ? "#dcfce7" : "#fee2e2"}; color: ${isOk ? "#166534" : "#991b1b"}; }
    .btn { display: inline-block; margin-top: 18px; padding: 12px 22px; border-radius: 999px; background: #2563eb; color: #fff; text-decoration: none; font-weight: 700; }
  </style>
</head>
<body>
  <div class="card">
    <div class="pill">${isOk ? "Escrow Protected" : "Payment Not Completed"}</div>
    <h2>${isOk ? "Payment Received!" : "Payment Failed"}</h2>
    <p>${isOk ? "Your payment is held safely in Trust Service escrow until the provider completes the work and you confirm." : escapeHtml(result.responseMessage || "Please try again from your booking.")}</p>
    <p style="font-size:12px;color:#64748b;">Ref: ${escapeHtml(result.txnRefNo)}</p>
    <a class="btn" href="${escapeHtml(deepLink)}">Return to Trust Service</a>
  </div>
  <script>setTimeout(function(){ window.location.href = ${JSON.stringify(deepLink)}; }, 900);</script>
</body>
</html>`);
    } catch (err) {
      console.error("jazzCashCallback error:", err.message);
      return res.status(err.status || 500).send(escapeHtml(err.message || "Verification failed"));
    }
  }
);

/**
 * 4) POST /jazzCashIpn (Server-to-Server Instant Payment Notification)
 */
exports.jazzCashIpn = onRequest(
  {
    region: "asia-south1",
    secrets: [jcIntegritySalt]
  },
  async (req, res) => {
    if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
    try {
      const result = await processJazzCashResponse(req.body || {});
      return res.status(200).json({ ok: true, ...result });
    } catch (err) {
      console.error("jazzCashIpn error:", err.message);
      return res.status(err.status || 500).json({ ok: false, error: err.message });
    }
  }
);

/**
 * 5) POST /releaseEscrowPayment
 * Buyer confirms work completion. Server atomically moves funds from heldBalancePkr ->
 * availableBalancePkr (net of 10% platform commission deducted once).
 */
exports.releaseEscrowPayment = onRequest({ region: "asia-south1" }, async (req, res) => {
  setCors(res);
  if (req.method === "OPTIONS") return res.status(204).send("");
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });

  try {
    const decoded = await verifyBearerToken(req);
    const uid = decoded.uid;
    const bookingId = String(req.body?.bookingId || "").trim();
    if (!bookingId || !/^[a-zA-Z0-9_-]{3,128}$/.test(bookingId)) {
      return res.status(400).json({ error: "Invalid bookingId." });
    }

    const bookingRef = db.collection("bookings").document(bookingId);
    const paymentRef = db.collection("payment_records").document(bookingId);

    const summary = await db.runTransaction(async (tx) => {
      const [bSnap, pSnap] = await Promise.all([tx.get(bookingRef), tx.get(paymentRef)]);
      if (!bSnap.exists || !pSnap.exists) {
        throw Object.assign(new Error("Booking or payment record not found."), { status: 404 });
      }
      const booking = bSnap.data();
      const payment = pSnap.data();
      if (booking.customerId !== uid) {
        throw Object.assign(new Error("Only the buyer can release escrow payment."), { status: 403 });
      }
      if (booking.status !== "COMPLETED") {
        throw Object.assign(new Error("Provider must mark the job as completed first."), { status: 400 });
      }
      if (payment.escrowStatus !== "HELD" || booking.escrowStatus !== "HELD") {
        throw Object.assign(new Error(`Escrow is not held (status: ${payment.escrowStatus}).`), { status: 409 });
      }

      const walletRef = db.collection("provider_wallets").document(payment.providerId);
      const wSnap = await tx.get(walletRef);
      if (!wSnap.exists) {
        throw Object.assign(new Error("Provider wallet record not found."), { status: 500 });
      }
      const w = wSnap.data();
      const amountPkr = Number(payment.amountPkr || 0);
      const commissionPkr = Number(payment.commissionPkr ?? calcCommission(amountPkr, getCommissionPercent()));
      const netPkr = amountPkr - commissionPkr;
      const curHeld = Number(w.heldBalancePkr || 0);
      if (curHeld < amountPkr || netPkr < 0) {
        throw Object.assign(new Error("Escrow balance mismatch. Contact admin."), { status: 409 });
      }

      tx.update(bookingRef, {
        escrowStatus: "RELEASED",
        buyerConfirmedCompletion: true,
        buyerConfirmedAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp()
      });
      tx.update(paymentRef, {
        escrowStatus: "RELEASED",
        releasedAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp()
      });
      tx.update(walletRef, {
        heldBalancePkr: curHeld - amountPkr,
        availableBalancePkr: Number(w.availableBalancePkr || 0) + netPkr,
        totalEarnedPkr: Number(w.totalEarnedPkr || 0) + netPkr,
        totalCommissionPkr: Number(w.totalCommissionPkr || 0) + commissionPkr,
        lastPaymentBookingId: bookingId,
        updatedAt: FieldValue.serverTimestamp()
      });
      tx.set(bookingRef.collection("events").document(), {
        bookingId,
        customerId: booking.customerId,
        providerId: booking.providerId,
        oldStatus: "COMPLETED",
        newStatus: "COMPLETED",
        actorId: uid,
        note: `Buyer confirmed completion. PKR ${netPkr} released to provider wallet (commission PKR ${commissionPkr}).`,
        createdAt: FieldValue.serverTimestamp()
      });
      tx.set(db.collection("notifications").document(), {
        userId: booking.providerId,
        actorId: uid,
        type: "ESCROW_RELEASED",
        title: "Payment Released to Wallet!",
        body: `PKR ${netPkr} added to your available balance for ${booking.serviceTitle}.`,
        relatedId: bookingId,
        readFlag: false,
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp()
      });
      return { amountPkr, commissionPkr, providerNetPkr: netPkr };
    });

    return res.status(200).json({ ok: true, ...summary });
  } catch (err) {
    console.error("releaseEscrowPayment error:", err.message);
    return res.status(err.status || 500).json({ error: err.message || "Failed to release escrow" });
  }
});

/**
 * 6) POST /requestProviderWithdrawal
 * Strictly server-side balance verification inside an atomic Firestore transaction.
 * A provider can NEVER withdraw more than provider_wallets/{uid}.availableBalancePkr.
 */
exports.requestProviderWithdrawal = onRequest({ region: "asia-south1" }, async (req, res) => {
  setCors(res);
  if (req.method === "OPTIONS") return res.status(204).send("");
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });

  try {
    const decoded = await verifyBearerToken(req);
    const uid = decoded.uid;

    const amountPkr = Number(req.body?.amountPkr);
    const method = String(req.body?.method || "").trim().toUpperCase();
    const accountLabel = String(req.body?.accountLabel || "").trim().slice(0, 80);
    const providerName = String(req.body?.providerName || "Provider").trim().slice(0, 60);

    if (!Number.isInteger(amountPkr) || amountPkr < MIN_WITHDRAWAL_PKR || amountPkr > MAX_AMOUNT_PKR) {
      return res.status(400).json({ error: `Minimum withdrawal is PKR ${MIN_WITHDRAWAL_PKR}.` });
    }
    if (method !== "JAZZCASH" && method !== "EASYPAISA") {
      return res.status(400).json({ error: "Select JazzCash or EasyPaisa as payout method." });
    }
    if (accountLabel.length < 5) {
      return res.status(400).json({ error: "Enter a valid payout account number and title." });
    }

    const walletRef = db.collection("provider_wallets").document(uid);
    const withdrawalRef = db.collection("withdrawals").document();

    const result = await db.runTransaction(async (tx) => {
      const wSnap = await tx.get(walletRef);
      if (!wSnap.exists) {
        throw Object.assign(new Error("No available wallet balance yet."), { status: 400 });
      }
      const w = wSnap.data();
      const available = Number(w.availableBalancePkr || 0);
      if (amountPkr > available) {
        throw Object.assign(
          new Error(`Insufficient balance. Available on server: PKR ${available}.`),
          { status: 400 }
        );
      }

      tx.update(walletRef, {
        availableBalancePkr: available - amountPkr,
        pendingWithdrawalPkr: Number(w.pendingWithdrawalPkr || 0) + amountPkr,
        lastWithdrawalId: withdrawalRef.id,
        updatedAt: FieldValue.serverTimestamp()
      });
      tx.set(withdrawalRef, {
        providerId: uid,
        providerName,
        amountPkr,
        feePkr: 0,
        netAmountPkr: amountPkr,
        method,
        accountLabel,
        status: "PENDING",
        createdAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp()
      });

      return { withdrawalId: withdrawalRef.id, remainingAvailablePkr: available - amountPkr };
    });

    return res.status(200).json({ ok: true, ...result });
  } catch (err) {
    console.error("requestProviderWithdrawal error:", err.message);
    return res.status(err.status || 500).json({ error: err.message || "Withdrawal failed" });
  }
});

/**
 * 7) Firestore Trigger: sendPushNotificationOnCreate
 * Automatically sends high-priority FCM push notifications outside the app
 * (background, locked screen, or completely closed) whenever a new document is
 * created in `notifications/{notificationId}`.
 */
const INVALID_FCM_ERROR_CODES = new Set([
  "messaging/registration-token-not-registered",
  "messaging/invalid-registration-token",
  "messaging/mismatched-credential"
]);

exports.sendPushNotificationOnCreate = onDocumentCreated(
  {
    document: "notifications/{notificationId}",
    database: DATABASE_ID,
    region: REGION
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;

    const notificationId = event.params.notificationId;
    const data = snap.data() || {};
    const recipientId = String(data.userId || "").trim();
    const actorId = String(data.actorId || "").trim();
    const title = String(data.title || "Trust Service").trim().slice(0, 100);
    const body = String(data.body || "You have a new update.").trim().slice(0, 240);
    const type = String(data.type || "BOOKING_STATUS").trim().slice(0, 60);
    const relatedId = String(data.relatedId || "").trim().slice(0, 128);

    if (!recipientId || (actorId && recipientId === actorId)) {
      return;
    }

    const tokensSnap = await db
      .collection("users")
      .document(recipientId)
      .collection("fcm_tokens")
      .get();

    if (tokensSnap.empty) {
      console.log(`No FCM tokens registered for user ${recipientId}`);
      return;
    }

    const tokenEntries = [];
    const seen = new Set();
    for (const doc of tokensSnap.docs) {
      const token = String(doc.data()?.token || "").trim();
      if (token.length >= 20 && !seen.has(token)) {
        seen.add(token);
        tokenEntries.push({ ref: doc.ref, token });
      }
    }
    if (tokenEntries.length === 0) return;

    const isChat = /CHAT|MESSAGE/i.test(type);
    const channelId = isChat ? "madad_chat" : "madad_bookings";

    const payload = {
      tokens: tokenEntries.map((t) => t.token),
      notification: {
        title,
        body
      },
      data: {
        notifId: notificationId,
        type,
        relatedId,
        title,
        body,
        madad_extra_booking_id: relatedId,
        madad_extra_open_notifs: "true"
      },
      android: {
        priority: "high",
        notification: {
          channelId,
          icon: "ic_notification_bell",
          color: "#1D4ED8",
          sound: "default",
          defaultVibrateTimings: true,
          visibility: "public",
          priority: "high",
          tag: notificationId
        }
      }
    };

    const response = await admin.messaging().sendEachForMulticast(payload);
    console.log(
      `Push sent for notification ${notificationId} to ${recipientId}: success=${response.successCount}, failure=${response.failureCount}`
    );

    // Automatically prune stale / uninstalled device tokens
    const deletes = [];
    response.responses.forEach((resp, idx) => {
      if (!resp.success && resp.error && INVALID_FCM_ERROR_CODES.has(resp.error.code)) {
        deletes.push(tokenEntries[idx].ref.delete().catch(() => {}));
      }
    });
    if (deletes.length > 0) {
      await Promise.all(deletes);
      console.log(`Pruned ${deletes.length} stale FCM token(s) for user ${recipientId}`);
    }
  }
);

