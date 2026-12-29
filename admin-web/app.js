import { getApps, deleteApp, initializeApp } from "https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js";
import {
  GoogleAuthProvider,
  getAuth,
  onAuthStateChanged,
  signInWithPopup,
  signOut
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js";
import {
  collection,
  doc,
  getDoc,
  getDocs,
  getFirestore,
  limit,
  onSnapshot,
  orderBy,
  query,
  runTransaction,
  serverTimestamp,
  writeBatch
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-firestore.js";
import { parseKycDocRef } from "./kyc-parser.mjs";

const PRIMARY_ADMIN_EMAIL = "shwebstudio1@gmail.com";
const CONFIG_STORAGE_KEY = "trust_service_admin_firebase_cfg_v1";
const LEGACY_CONFIG_KEY = "madad_admin_firebase_cfg_v1";
const THEME_STORAGE_KEY = "trust_service_admin_theme_v1";
const DEFAULT_DB_ID = "ai-studio-android-madad-a410fa99-4a56-44b2-8c63-a160f2d2530b";
const ALLOWED_MIME_TYPES = new Set(["image/jpeg", "image/png", "image/webp"]);
const QUERY_LIMIT = 50;

const state = {
  tab: "kyc",
  filter: "pending",
  query: "",
  providers: [],
  complaints: [],
  payments: [],
  withdrawals: [],
  directChats: [],
  bookings: [],
  auditLogs: [],
  areasMap: new Map(),
  categoriesMap: new Map(),
  noteDrafts: new Map(),
  resolutionDrafts: new Map(),
  paymentNoteDrafts: new Map(),
  withdrawalNoteDrafts: new Map(),
  user: null,
  unsubs: [],
  busyKey: null,
  app: null
};

let auth = null;
let db = null;

function el(tag, attrs = {}, children = []) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (k === "className") node.className = v;
    else if (k === "text") node.textContent = v;
    else if (k === "checked") node.checked = Boolean(v);
    else if (k === "disabled") node.disabled = Boolean(v);
    else if (k === "value") node.value = v;
    else if (k.startsWith("on") && typeof v === "function") {
      node.addEventListener(k.slice(2).toLowerCase(), v);
    } else if (v !== null && v !== undefined) {
      node.setAttribute(k, String(v));
    }
  }
  for (const child of Array.isArray(children) ? children : [children]) {
    if (child === null || child === undefined) continue;
    node.appendChild(typeof child === "string" ? document.createTextNode(child) : child);
  }
  return node;
}

function showToast(message, type = "info") {
  const container = document.getElementById("toast-container");
  const toast = el("div", { className: `toast ${type}`, text: message });
  container.appendChild(toast);
  setTimeout(() => toast.remove(), 3600);
}

function formatTime(ts) {
  if (!ts) return "—";
  try {
    const d = typeof ts.toDate === "function" ? ts.toDate() : new Date(ts);
    return new Intl.DateTimeFormat("en-PK", {
      dateStyle: "medium",
      timeStyle: "short",
      timeZone: "Asia/Karachi"
    }).format(d);
  } catch {
    return "—";
  }
}

function formatPkr(amount) {
  const num = Number(amount || 0);
  if (!Number.isFinite(num)) return "Rs. 0";
  return `Rs. ${Math.round(num).toLocaleString("en-PK")}`;
}

function pillClassForStatus(status) {
  const s = String(status || "").toUpperCase();
  if (["VERIFIED", "ACTIVE", "RESOLVED", "RELEASED", "PAID"].includes(s)) return "pill pill-success";
  if (["PENDING", "MORE_INFO_NEEDED", "IN_REVIEW", "INITIATED", "HELD", "APPROVED"].includes(s)) return "pill pill-warning";
  if (["REJECTED", "SUSPENDED", "OPEN", "DISMISSED", "FAILED", "REFUNDED", "DISPUTED"].includes(s)) return "pill pill-danger";
  return "pill pill-primary";
}

function setTheme(theme) {
  const next = theme === "dark" ? "dark" : "light";
  document.documentElement.setAttribute("data-theme", next);
  localStorage.setItem(THEME_STORAGE_KEY, next);
}

function toggleTheme() {
  const current = document.documentElement.getAttribute("data-theme") || "light";
  setTheme(current === "dark" ? "light" : "dark");
}

function showView(viewId) {
  for (const id of ["config-view", "login-view", "unauthorized-view", "dashboard-view"]) {
    document.getElementById(id).classList.toggle("hidden", id !== viewId);
  }
}

function closeMediaModal() {
  const modal = document.getElementById("media-modal");
  const body = document.getElementById("media-modal-body");
  modal.classList.add("hidden");
  body.innerHTML = "";
}

function clearDashboardData() {
  stopListeners();
  state.providers = [];
  state.complaints = [];
  state.payments = [];
  state.withdrawals = [];
  state.directChats = [];
  state.bookings = [];
  state.auditLogs = [];
  state.areasMap.clear();
  state.categoriesMap.clear();
  state.noteDrafts.clear();
  state.resolutionDrafts.clear();
  state.paymentNoteDrafts.clear();
  state.withdrawalNoteDrafts.clear();
  state.busyKey = null;
  document.getElementById("content-area").innerHTML = "";
  closeMediaModal();
  updateStats();
}

function loadSavedConfig() {
  if (window.MADAD_FIREBASE_CONFIG && window.MADAD_FIREBASE_CONFIG.apiKey &&
      !String(window.MADAD_FIREBASE_CONFIG.apiKey).startsWith("YOUR_")) {
    return window.MADAD_FIREBASE_CONFIG;
  }
  try {
    const raw = localStorage.getItem(CONFIG_STORAGE_KEY) || localStorage.getItem(LEGACY_CONFIG_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (parsed && parsed.apiKey && parsed.projectId && parsed.authDomain && parsed.appId) {
      return parsed;
    }
  } catch {
    return null;
  }
  return null;
}

async function initFirebase(cfg) {
  stopListeners();
  if (getApps().length > 0) {
    for (const existingApp of getApps()) {
      try { await deleteApp(existingApp); } catch {}
    }
  }
  const app = initializeApp({
    apiKey: cfg.apiKey,
    authDomain: cfg.authDomain,
    projectId: cfg.projectId,
    appId: cfg.appId
  });
  state.app = app;
  auth = getAuth(app);
  const dbId = (cfg.databaseId || DEFAULT_DB_ID).trim();
  db = dbId && dbId !== "(default)" ? getFirestore(app, dbId) : getFirestore(app);

  onAuthStateChanged(auth, async (user) => {
    clearDashboardData();
    state.user = user;
    if (!user) {
      showView("login-view");
      return;
    }

    const emailOk =
      user.emailVerified === true &&
      String(user.email || "").toLowerCase() === PRIMARY_ADMIN_EMAIL;

    let activeAdminDoc = false;
    if (!emailOk && user.emailVerified === true) {
      try {
        const snap = await getDoc(doc(db, "admins", user.uid));
        const data = snap.exists() ? snap.data() : null;
        activeAdminDoc = Boolean(data && data.active === true && data.role === "admin");
      } catch {
        activeAdminDoc = false;
      }
    }

    if (!emailOk && !activeAdminDoc) {
      document.getElementById("unauth-email").textContent = user.email || user.uid;
      showView("unauthorized-view");
      return;
    }

    document.getElementById("admin-name").textContent = user.displayName || "Trust Service Admin";
    document.getElementById("admin-email").textContent = user.email || user.uid;
    showView("dashboard-view");
    startListeners();
  });
}

function stopListeners() {
  for (const unsub of state.unsubs) {
    try { unsub(); } catch {}
  }
  state.unsubs = [];
}

function startListeners() {
  const handleErr = (label) => (err) => {
    showToast(`${label}: ${err.message || "Permission denied"}`, "error");
  };

  state.unsubs.push(
    onSnapshot(
      collection(db, "areas"),
      (snap) => {
        const next = new Map();
        snap.docs.forEach((d) => {
          const data = d.data();
          const label = data.nameEn ? `${data.nameEn}${data.city ? ` (${data.city})` : ""}` : d.id;
          next.set(d.id, label);
        });
        state.areasMap = next;
        if (state.tab === "kyc") renderContent();
      },
      () => {}
    )
  );

  state.unsubs.push(
    onSnapshot(
      collection(db, "categories"),
      (snap) => {
        const next = new Map();
        snap.docs.forEach((d) => {
          const data = d.data();
          next.set(d.id, data.nameEn || data.slug || d.id);
        });
        state.categoriesMap = next;
        if (state.tab === "kyc") renderContent();
      },
      () => {}
    )
  );

  state.unsubs.push(
    onSnapshot(
      query(collection(db, "providers"), limit(QUERY_LIMIT)),
      (snap) => {
        const rank = { PENDING: 0, MORE_INFO_NEEDED: 1, UNVERIFIED: 2, REJECTED: 3, VERIFIED: 4 };
        state.providers = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => {
            const r = (rank[a.verificationStatus] ?? 9) - (rank[b.verificationStatus] ?? 9);
            if (r !== 0) return r;
            return (b.updatedAt?.seconds || 0) - (a.updatedAt?.seconds || 0);
          });
        updateStats();
        if (state.tab === "kyc") renderContent();
      },
      handleErr("Providers")
    )
  );

  state.unsubs.push(
    onSnapshot(
      query(collection(db, "complaints"), orderBy("createdAt", "desc"), limit(QUERY_LIMIT)),
      (snap) => {
        const rank = { OPEN: 0, IN_REVIEW: 1, RESOLVED: 2, DISMISSED: 3 };
        state.complaints = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => {
            const r = (rank[a.status] ?? 9) - (rank[b.status] ?? 9);
            if (r !== 0) return r;
            return (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0);
          });
        updateStats();
        if (state.tab === "complaints") renderContent();
      },
      handleErr("Tickets")
    )
  );

  state.unsubs.push(
    onSnapshot(
      query(collection(db, "payment_records"), orderBy("createdAt", "desc"), limit(QUERY_LIMIT)),
      (snap) => {
        state.payments = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        updateStats();
        if (state.tab === "payments") renderContent();
      },
      handleErr("Payments")
    )
  );

  state.unsubs.push(
    onSnapshot(
      query(collection(db, "withdrawals"), orderBy("createdAt", "desc"), limit(QUERY_LIMIT)),
      (snap) => {
        const rank = { PENDING: 0, APPROVED: 1, PAID: 2, REJECTED: 3 };
        state.withdrawals = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => {
            const r = (rank[a.status] ?? 9) - (rank[b.status] ?? 9);
            if (r !== 0) return r;
            return (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0);
          });
        updateStats();
        if (state.tab === "withdrawals") renderContent();
      },
      handleErr("Withdrawals")
    )
  );

  state.unsubs.push(
    onSnapshot(
      query(collection(db, "direct_chats"), orderBy("lastMessageAt", "desc"), limit(QUERY_LIMIT)),
      (snap) => {
        state.directChats = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        if (state.tab === "chats") renderContent();
      },
      handleErr("Direct Chats")
    )
  );

  state.unsubs.push(
    onSnapshot(
      query(collection(db, "bookings"), orderBy("updatedAt", "desc"), limit(QUERY_LIMIT)),
      (snap) => {
        state.bookings = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        if (state.tab === "chats") renderContent();
      },
      handleErr("Bookings")
    )
  );

  state.unsubs.push(
    onSnapshot(
      query(collection(db, "audit_logs"), orderBy("createdAt", "desc"), limit(QUERY_LIMIT)),
      (snap) => {
        state.auditLogs = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        updateStats();
        if (state.tab === "audit") renderContent();
      },
      handleErr("Audit Logs")
    )
  );
}

function updateStats() {
  const kycPending = state.providers.filter((p) =>
    ["PENDING", "MORE_INFO_NEEDED"].includes(p.verificationStatus)
  ).length;
  const activeProviders = state.providers.filter((p) => p.status === "ACTIVE").length;
  const cmpOpen = state.complaints.filter((c) =>
    ["OPEN", "IN_REVIEW"].includes(c.status)
  ).length;
  const activeEscrow = state.payments.filter((p) =>
    ["HELD", "DISPUTED"].includes(p.escrowStatus)
  );
  const heldEscrowPkr = activeEscrow.reduce((sum, p) => sum + (Number(p.amountPkr) || 0), 0);
  const pendingPayouts = state.withdrawals.filter((w) =>
    ["PENDING", "APPROVED"].includes(w.status)
  ).length;

  document.getElementById("stat-kyc").textContent = String(kycPending);
  document.getElementById("stat-complaints").textContent = String(cmpOpen);
  const heldStat = document.getElementById("stat-held-escrow");
  if (heldStat) heldStat.textContent = formatPkr(heldEscrowPkr);
  const payoutStat = document.getElementById("stat-payouts");
  if (payoutStat) payoutStat.textContent = String(pendingPayouts);
  const activeStat = document.getElementById("stat-active-providers");
  if (activeStat) activeStat.textContent = String(activeProviders);
  document.getElementById("stat-audit").textContent = String(state.auditLogs.length);

  setBadge("badge-kyc", kycPending);
  setBadge("badge-complaints", cmpOpen);
  setBadge("badge-payments", activeEscrow.length);
  setBadge("badge-withdrawals", pendingPayouts);
}

function setBadge(id, count) {
  const node = document.getElementById(id);
  if (!node) return;
  node.textContent = String(count);
  node.classList.toggle("hidden", count <= 0);
}

async function submitKycDecision(provider, newStatus, idChecked, qualChecked, note) {
  const cleanNote = String(note || "").trim().slice(0, 300);
  if (newStatus === "VERIFIED" && (!idChecked || !qualChecked)) {
    throw new Error("Check both Identity and Skill verification boxes before approving.");
  }
  if (["REJECTED", "MORE_INFO_NEEDED"].includes(newStatus) && cleanNote.length < 3) {
    throw new Error("Please write a clear reason note before rejecting or requesting more info.");
  }

  const batch = writeBatch(db);
  batch.update(doc(db, "providers", provider.id), {
    verificationStatus: newStatus,
    identityChecked: Boolean(idChecked),
    qualificationChecked: Boolean(qualChecked),
    verificationNote: cleanNote,
    updatedAt: serverTimestamp()
  });
  batch.set(doc(collection(db, "audit_logs")), {
    actorId: state.user.uid,
    actorEmail: String(state.user.email || "admin").slice(0, 120),
    action: `VERIFY_PROVIDER_${newStatus}`,
    entityType: "provider",
    entityId: provider.id,
    note: cleanNote || `KYC set to ${newStatus}`,
    createdAt: serverTimestamp()
  });
  batch.set(doc(collection(db, "notifications")), {
    userId: provider.id,
    actorId: state.user.uid,
    type: "VERIFICATION_RESULT",
    title: `Verification ${newStatus}`.slice(0, 80),
    body: (cleanNote || "Your verification review has been updated.").slice(0, 200),
    relatedId: provider.id,
    readFlag: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
  await batch.commit();
  state.noteDrafts.delete(provider.id);
  showToast(`Provider KYC updated to ${newStatus}`, "success");
}

async function submitProviderStatus(provider, newStatus, reason) {
  const cleanReason = String(reason || "").trim().slice(0, 300);
  if (newStatus === "SUSPENDED" && cleanReason.length < 3) {
    throw new Error("Please enter a suspension reason first.");
  }
  const batch = writeBatch(db);
  batch.update(doc(db, "providers", provider.id), {
    status: newStatus,
    suspensionReason: newStatus === "SUSPENDED" ? cleanReason : "",
    updatedAt: serverTimestamp()
  });
  batch.set(doc(collection(db, "audit_logs")), {
    actorId: state.user.uid,
    actorEmail: String(state.user.email || "admin").slice(0, 120),
    action: `PROVIDER_${newStatus}`,
    entityType: "provider",
    entityId: provider.id,
    note: cleanReason || `Status updated to ${newStatus}`,
    createdAt: serverTimestamp()
  });
  batch.set(doc(collection(db, "notifications")), {
    userId: provider.id,
    actorId: state.user.uid,
    type: "VERIFICATION_RESULT",
    title: newStatus === "SUSPENDED" ? "Provider Account Suspended" : "Provider Account Activated",
    body: (cleanReason || `Your provider account status is now ${newStatus}.`).slice(0, 200),
    relatedId: provider.id,
    readFlag: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
  await batch.commit();
  state.noteDrafts.delete(provider.id);
  showToast(`Provider status set to ${newStatus}`, "success");
}

async function submitComplaintDecision(complaint, newStatus, resolution) {
  const cleanRes = String(resolution || "").trim().slice(0, 500);
  if (newStatus === "RESOLVED" && cleanRes.length < 3) {
    throw new Error("Please write a resolution reply before marking Resolved.");
  }
  const batch = writeBatch(db);
  batch.update(doc(db, "complaints", complaint.id), {
    status: newStatus,
    resolution: cleanRes,
    updatedAt: serverTimestamp()
  });
  batch.set(doc(collection(db, "audit_logs")), {
    actorId: state.user.uid,
    actorEmail: String(state.user.email || "admin").slice(0, 120),
    action: `COMPLAINT_${newStatus}`,
    entityType: "complaint",
    entityId: complaint.id,
    note: cleanRes || String(complaint.reason || "Ticket updated").slice(0, 400),
    createdAt: serverTimestamp()
  });
  batch.set(doc(collection(db, "notifications")), {
    userId: complaint.reporterId,
    actorId: state.user.uid,
    type: "COMPLAINT_UPDATED",
    title: `Support Ticket ${newStatus.replaceAll("_", " ")}`.slice(0, 80),
    body: (cleanRes || `Your support ticket (${complaint.reason}) was updated to ${newStatus}.`).slice(0, 200),
    relatedId: complaint.id,
    readFlag: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
  await batch.commit();
  state.resolutionDrafts.delete(complaint.id);
  showToast(`Ticket updated to ${newStatus}`, "success");
}

async function submitPaymentDecision(payment, newStatus, note) {
  const cleanNote = String(note || "").trim().slice(0, 300);
  if (["REFUNDED", "DISPUTED"].includes(newStatus) && cleanNote.length < 3) {
    throw new Error("Please enter a clear admin note before marking Disputed or Refunded.");
  }

  const actorEmail = String(state.user.email || "");
  if (!actorEmail) throw new Error("Verified admin email is required.");

  await runTransaction(db, async (tx) => {
    const payRef = doc(db, "payment_records", payment.id);
    const paySnap = await tx.get(payRef);
    if (!paySnap.exists()) throw new Error("Payment record not found.");
    const pay = paySnap.data();

    if (!["HELD", "DISPUTED"].includes(pay.escrowStatus)) {
      throw new Error(`Payment cannot be changed from ${pay.escrowStatus}.`);
    }
    if (pay.escrowStatus === newStatus) {
      throw new Error(`Payment is already ${newStatus}.`);
    }

    const bookingRef = doc(db, "bookings", pay.bookingId);
    const bookingSnap = await tx.get(bookingRef);
    const walletRef = doc(db, "provider_wallets", pay.providerId);
    const walletSnap = await tx.get(walletRef);

    const amountPkr = Number(pay.amountPkr || 0);
    const commissionPkr = Number(pay.commissionPkr || 0);
    const providerNetPkr = Number(pay.providerNetPkr || 0);

    const payUpdate = {
      escrowStatus: newStatus,
      adminNote: cleanNote,
      verifiedBy: state.user.uid,
      updatedAt: serverTimestamp()
    };
    if (newStatus === "RELEASED") {
      payUpdate.releasedAt = serverTimestamp();
    }
    tx.update(payRef, payUpdate);

    if (bookingSnap.exists()) {
      const bookingUpdate = {
        escrowStatus: newStatus,
        updatedAt: serverTimestamp()
      };
      if (newStatus === "DISPUTED") {
        bookingUpdate.status = "DISPUTED";
      }
      tx.update(bookingRef, bookingUpdate);
    }

    if (newStatus === "RELEASED" || newStatus === "REFUNDED") {
      if (!walletSnap.exists()) {
        throw new Error("Provider wallet not found — cannot adjust held balance.");
      }
      const w = walletSnap.data();
      const heldNow = Number(w.heldBalancePkr || 0);
      if (heldNow < amountPkr) {
        throw new Error(`Insufficient held balance (${formatPkr(heldNow)} < ${formatPkr(amountPkr)}).`);
      }

      if (newStatus === "RELEASED") {
        tx.update(walletRef, {
          heldBalancePkr: heldNow - amountPkr,
          availableBalancePkr: Number(w.availableBalancePkr || 0) + providerNetPkr,
          totalEarnedPkr: Number(w.totalEarnedPkr || 0) + providerNetPkr,
          totalCommissionPkr: Number(w.totalCommissionPkr || 0) + commissionPkr,
          lastPaymentBookingId: pay.bookingId,
          updatedAt: serverTimestamp()
        });
      } else {
        tx.update(walletRef, {
          heldBalancePkr: heldNow - amountPkr,
          lastPaymentBookingId: pay.bookingId,
          updatedAt: serverTimestamp()
        });
      }
    }

    tx.set(doc(collection(db, "audit_logs")), {
      actorId: state.user.uid,
      actorEmail: actorEmail.slice(0, 120),
      action: `ESCROW_${newStatus}`,
      entityType: "payment",
      entityId: payment.id,
      note: (cleanNote || `Escrow updated to ${newStatus} (${formatPkr(amountPkr)})`).slice(0, 400),
      createdAt: serverTimestamp()
    });

    if (newStatus === "REFUNDED") {
      tx.set(doc(collection(db, "notifications")), {
        userId: pay.customerId,
        actorId: state.user.uid,
        type: "PAYMENT_REFUNDED",
        title: "Escrow Payment Refunded",
        body: (cleanNote || `Booking payment of ${formatPkr(amountPkr)} has been refunded.`).slice(0, 200),
        relatedId: pay.bookingId,
        readFlag: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
    } else if (newStatus === "RELEASED") {
      tx.set(doc(collection(db, "notifications")), {
        userId: pay.providerId,
        actorId: state.user.uid,
        type: "PAYMENT_VERIFIED",
        title: "Escrow Released to Wallet",
        body: `${formatPkr(providerNetPkr)} added to your available balance after 10% fee.`.slice(0, 200),
        relatedId: pay.bookingId,
        readFlag: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
    } else if (newStatus === "DISPUTED") {
      tx.set(doc(collection(db, "notifications")), {
        userId: pay.providerId,
        actorId: state.user.uid,
        type: "PAYMENT_REJECTED",
        title: "Payment Marked Disputed",
        body: (cleanNote || `Payment for booking ${pay.bookingId} is under admin review.`).slice(0, 200),
        relatedId: pay.bookingId,
        readFlag: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      });
    }
  });

  state.paymentNoteDrafts.delete(payment.id);
  showToast(`Payment marked ${newStatus}`, "success");
}

async function submitWithdrawalDecision(withdrawal, newStatus, note) {
  const cleanNote = String(note || "").trim().slice(0, 300);
  if (newStatus === "REJECTED" && cleanNote.length < 3) {
    throw new Error("Please write a rejection reason before refunding back to wallet.");
  }

  const actorEmail = String(state.user.email || "");
  if (!actorEmail) throw new Error("Verified admin email is required.");

  await runTransaction(db, async (tx) => {
    const wRef = doc(db, "withdrawals", withdrawal.id);
    const wSnap = await tx.get(wRef);
    if (!wSnap.exists()) throw new Error("Withdrawal request not found.");
    const wd = wSnap.data();

    const allowedFromPending = ["APPROVED", "PAID", "REJECTED"];
    const allowedFromApproved = ["PAID", "REJECTED"];
    const allowed = wd.status === "PENDING"
      ? allowedFromPending.includes(newStatus)
      : wd.status === "APPROVED"
        ? allowedFromApproved.includes(newStatus)
        : false;
    if (!allowed) {
      throw new Error(`Invalid transition from ${wd.status} to ${newStatus}.`);
    }

    const amountPkr = Number(wd.amountPkr || 0);
    const walletRef = doc(db, "provider_wallets", wd.providerId);
    const walletSnap = await tx.get(walletRef);

    tx.update(wRef, {
      status: newStatus,
      adminNote: cleanNote,
      updatedAt: serverTimestamp()
    });

    if (newStatus === "PAID" || newStatus === "REJECTED") {
      if (!walletSnap.exists()) {
        throw new Error("Provider wallet not found.");
      }
      const wallet = walletSnap.data();
      const pendingNow = Number(wallet.pendingWithdrawalPkr || 0);
      if (pendingNow < amountPkr) {
        throw new Error(`Pending withdrawal balance mismatch (${formatPkr(pendingNow)} < ${formatPkr(amountPkr)}).`);
      }

      if (newStatus === "PAID") {
        tx.update(walletRef, {
          pendingWithdrawalPkr: pendingNow - amountPkr,
          totalWithdrawnPkr: Number(wallet.totalWithdrawnPkr || 0) + amountPkr,
          lastWithdrawalId: withdrawal.id,
          updatedAt: serverTimestamp()
        });
      } else {
        tx.update(walletRef, {
          pendingWithdrawalPkr: pendingNow - amountPkr,
          availableBalancePkr: Number(wallet.availableBalancePkr || 0) + amountPkr,
          lastWithdrawalId: withdrawal.id,
          updatedAt: serverTimestamp()
        });
      }
    }

    tx.set(doc(collection(db, "audit_logs")), {
      actorId: state.user.uid,
      actorEmail: actorEmail.slice(0, 120),
      action: `WITHDRAWAL_${newStatus}`,
      entityType: "withdrawal",
      entityId: withdrawal.id,
      note: (cleanNote || `${wd.method} payout ${formatPkr(amountPkr)} -> ${newStatus}`).slice(0, 400),
      createdAt: serverTimestamp()
    });

    const titleMap = {
      APPROVED: "Withdrawal Approved",
      PAID: "Withdrawal Paid",
      REJECTED: "Withdrawal Rejected"
    };
    const bodyMap = {
      APPROVED: `Your ${wd.method} payout of ${formatPkr(amountPkr)} is approved for transfer.`,
      PAID: `${formatPkr(amountPkr)} has been sent via ${wd.method}.`,
      REJECTED: cleanNote || `${formatPkr(amountPkr)} returned to your available wallet balance.`
    };

    tx.set(doc(collection(db, "notifications")), {
      userId: wd.providerId,
      actorId: state.user.uid,
      type: "WITHDRAWAL_UPDATED",
      title: titleMap[newStatus] || "Withdrawal Updated",
      body: String(bodyMap[newStatus] || "").slice(0, 200),
      relatedId: withdrawal.id,
      readFlag: false,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  });

  state.withdrawalNoteDrafts.delete(withdrawal.id);
  showToast(`Withdrawal marked ${newStatus}`, "success");
}

async function openKycMediaModal(provider) {
  const modal = document.getElementById("media-modal");
  const title = document.getElementById("media-modal-title");
  const body = document.getElementById("media-modal-body");
  title.textContent = `KYC Documents — ${provider.displayName || provider.id}`;
  body.textContent = "Loading documents...";
  modal.classList.remove("hidden");

  let refRaw = String(provider.kycDocRef || "").trim();
  if (!refRaw) {
    try {
      const privSnap = await getDoc(doc(db, "provider_private", provider.id));
      if (privSnap.exists()) {
        refRaw = String(privSnap.data().kycDocRef || "").trim();
      }
    } catch {}
  }

  const parsedDocs = parseKycDocRef(refRaw);
  if (parsedDocs.length === 0) {
    body.textContent = "No uploaded document IDs found on this provider profile.";
    return;
  }

  body.innerHTML = "";
  for (const item of parsedDocs.slice(0, 5)) {
    try {
      const snap = await getDoc(doc(db, "media_assets", item.mediaId));
      if (!snap.exists()) {
        body.appendChild(el("p", { className: "muted", text: `${item.label} (${item.mediaId}) not found.` }));
        continue;
      }
      const data = snap.data();
      const mime = String(data.mimeType || "image/jpeg").toLowerCase();
      const b64 = String(data.base64Data || "").trim();
      if (!ALLOWED_MIME_TYPES.has(mime) || !/^[A-Za-z0-9+/=]+$/.test(b64)) {
        body.appendChild(el("p", { className: "muted", text: `Unsupported document format for ${item.label}.` }));
        continue;
      }
      body.appendChild(
        el("div", { style: "margin-bottom:16px;" }, [
          el("div", { className: "item-title", style: "font-size:0.95rem;margin-bottom:4px;", text: item.label }),
          el("div", { className: "item-meta", style: "margin-bottom:8px;", text: `Asset ID: ${item.mediaId}` }),
          el("img", { src: `data:${mime};base64,${b64}`, alt: `${item.label} ${item.mediaId}` })
        ])
      );
    } catch (err) {
      body.appendChild(el("p", { className: "alert alert-error", text: err.message || "Failed to load media." }));
    }
  }
}

function matchesQuery(parts) {
  const q = state.query.trim().toLowerCase();
  if (!q) return true;
  return parts.some((p) => String(p || "").toLowerCase().includes(q));
}

function renderContent() {
  const container = document.getElementById("content-area");
  container.innerHTML = "";

  const meta = {
    kyc: ["KYC Review", "Inspect uploaded CNIC, selfie & proof documents, approve or suspend providers"],
    complaints: ["Support Tickets", "Review user complaints and post official resolutions"],
    payments: ["Payments / Escrow", "Server-verified JazzCash Merchant ledger — track buyer, provider, 10% commission & escrow state"],
    withdrawals: ["Withdrawals", "Verify provider balances and approve, pay out, or reject withdrawal requests"],
    chats: ["Chats (Read-Only)", "Review Direct Msg & Booking conversations for safety and dispute resolution"],
    audit: ["Audit Logs", "Immutable record of recent admin decisions (latest 50)"]
  }[state.tab] || ["KYC Review", ""];

  document.getElementById("page-title").textContent = meta[0];
  document.getElementById("page-subtitle").textContent = meta[1];

  if (state.tab === "kyc") renderKycList(container);
  else if (state.tab === "complaints") renderComplaintsList(container);
  else if (state.tab === "payments") renderPaymentsList(container);
  else if (state.tab === "withdrawals") renderWithdrawalsList(container);
  else if (state.tab === "chats") renderChatsList(container);
  else renderAuditList(container);
}

function renderKycList(container) {
  const rows = state.providers.filter((p) => {
    const isPending = ["PENDING", "MORE_INFO_NEEDED"].includes(p.verificationStatus);
    if (state.filter === "pending" && !isPending) return false;
    const areaLabels = (Array.isArray(p.coverageAreaIds) ? p.coverageAreaIds : [])
      .map((id) => state.areasMap.get(id) || id)
      .join(" ");
    const catLabels = (Array.isArray(p.categoryIds) ? p.categoryIds : [])
      .map((id) => state.categoriesMap.get(id) || id)
      .join(" ");
    return matchesQuery([
      p.displayName, p.phoneE164, p.businessPhonePublic, p.businessType,
      p.id, p.bio, p.verificationStatus, areaLabels, catLabels
    ]);
  });

  if (rows.length === 0) {
    container.appendChild(el("div", { className: "empty-state", text: state.query ? "No matching providers." : "No providers awaiting KYC review." }));
    return;
  }

  for (const p of rows) {
    const idChk = el("input", { type: "checkbox", checked: Boolean(p.identityChecked) });
    const qualChk = el("input", { type: "checkbox", checked: Boolean(p.qualificationChecked) });
    const initialNote = state.noteDrafts.has(p.id) ? state.noteDrafts.get(p.id) : (p.verificationNote || "");
    const noteInput = el("textarea", {
      placeholder: "Required note for Reject / More Info / Suspend...",
      value: initialNote
    });
    noteInput.addEventListener("input", () => state.noteDrafts.set(p.id, noteInput.value));

    const runAction = async (fn, btn) => {
      if (state.busyKey) return;
      state.busyKey = p.id;
      try {
        btn.disabled = true;
        await fn();
      } catch (err) {
        showToast(err.message || "Action failed", "error");
      } finally {
        state.busyKey = null;
        btn.disabled = false;
      }
    };

    const approveBtn = el("button", { className: "btn btn-success btn-sm", type: "button", text: "Approve" });
    approveBtn.addEventListener("click", () =>
      runAction(() => submitKycDecision(p, "VERIFIED", idChk.checked, qualChk.checked, noteInput.value), approveBtn)
    );
    const moreInfoBtn = el("button", { className: "btn btn-warning btn-sm", type: "button", text: "More Info" });
    moreInfoBtn.addEventListener("click", () =>
      runAction(() => submitKycDecision(p, "MORE_INFO_NEEDED", idChk.checked, qualChk.checked, noteInput.value), moreInfoBtn)
    );
    const rejectBtn = el("button", { className: "btn btn-danger btn-sm", type: "button", text: "Reject" });
    rejectBtn.addEventListener("click", () =>
      runAction(() => submitKycDecision(p, "REJECTED", idChk.checked, qualChk.checked, noteInput.value), rejectBtn)
    );

    const isSuspended = p.status === "SUSPENDED";
    const statusBtn = el("button", {
      className: isSuspended ? "btn btn-outline btn-sm" : "btn btn-danger-outline btn-sm",
      type: "button",
      text: isSuspended ? "Activate Account" : "Suspend Account"
    });
    statusBtn.addEventListener("click", () =>
      runAction(
        () => submitProviderStatus(p, isSuspended ? "ACTIVE" : "SUSPENDED", noteInput.value),
        statusBtn
      )
    );

    const viewDocsBtn = el("button", {
      className: "btn btn-ghost btn-sm",
      type: "button",
      text: "Inspect KYC Photos"
    });
    viewDocsBtn.addEventListener("click", () => openKycMediaModal(p));

    const areaNames = (Array.isArray(p.coverageAreaIds) ? p.coverageAreaIds : [])
      .map((id) => state.areasMap.get(id) || id);
    const categoryNames = (Array.isArray(p.categoryIds) ? p.categoryIds : [])
      .map((id) => state.categoriesMap.get(id) || id);
    const isPublicVisible = p.status === "ACTIVE" && p.verificationStatus === "VERIFIED";
    const rateLabel = (p.minRatePkr || p.maxRatePkr)
      ? `${formatPkr(p.minRatePkr || 0)} – ${formatPkr(p.maxRatePkr || p.minRatePkr || 0)}`
      : "Not set";

    container.appendChild(
      el("article", { className: "item-card" }, [
        el("div", { className: "item-header" }, [
          el("div", {}, [
            el("h3", { className: "item-title", text: p.displayName || "Unnamed Provider" }),
            el("div", {
              className: "item-meta",
              text: `${p.businessType || "INDIVIDUAL"} • ${p.phoneE164 || "No phone"}${p.businessPhonePublic ? ` (Public: ${p.businessPhonePublic})` : ""} • ${p.experienceYears || 0} yrs exp • ID: ${p.id}`
            })
          ]),
          el("div", { className: "pill-row" }, [
            el("span", { className: isPublicVisible ? "pill pill-success" : "pill pill-warning", text: isPublicVisible ? "PUBLIC" : "HIDDEN" }),
            el("span", { className: pillClassForStatus(p.verificationStatus), text: p.verificationStatus || "UNVERIFIED" }),
            el("span", { className: pillClassForStatus(p.status), text: p.status || "ACTIVE" })
          ])
        ]),
        el("div", {
          className: "item-meta",
          text: `Categories: ${categoryNames.length ? categoryNames.join(", ") : "None"} • Areas: ${areaNames.length ? areaNames.join(", ") : "None"}`
        }),
        el("div", {
          className: "item-meta",
          text: `Rates: ${rateLabel}${p.workingHoursLabel ? ` • Hours: ${p.workingHoursLabel}` : ""}`
        }),
        p.bio ? el("div", { className: "item-meta", text: p.bio }) : null,
        el("div", { className: "check-row" }, [
          el("label", {}, [idChk, "CNIC / Identity Checked"]),
          el("label", {}, [qualChk, "Skill / Certificate Checked"])
        ]),
        noteInput,
        el("div", { className: "actions-row" }, [approveBtn, moreInfoBtn, rejectBtn, statusBtn, viewDocsBtn])
      ])
    );
  }
}

function renderComplaintsList(container) {
  const rows = state.complaints.filter((c) => {
    const isPending = ["OPEN", "IN_REVIEW"].includes(c.status);
    if (state.filter === "pending" && !isPending) return false;
    return matchesQuery([c.reporterName, c.reason, c.description, c.bookingId, c.id]);
  });

  if (rows.length === 0) {
    container.appendChild(el("div", { className: "empty-state", text: state.query ? "No matching tickets." : "No support complaints right now." }));
    return;
  }

  for (const c of rows) {
    const initialRes = state.resolutionDrafts.has(c.id) ? state.resolutionDrafts.get(c.id) : (c.resolution || "");
    const resInput = el("textarea", {
      placeholder: "Write official resolution note / reply to user...",
      value: initialRes
    });
    resInput.addEventListener("input", () => state.resolutionDrafts.set(c.id, resInput.value));

    const runAction = async (status, btn) => {
      if (state.busyKey) return;
      state.busyKey = c.id;
      try {
        btn.disabled = true;
        await submitComplaintDecision(c, status, resInput.value);
      } catch (err) {
        showToast(err.message || "Update failed", "error");
      } finally {
        state.busyKey = null;
        btn.disabled = false;
      }
    };

    const inRevBtn = el("button", { className: "btn btn-warning btn-sm", type: "button", text: "In Review" });
    inRevBtn.addEventListener("click", () => runAction("IN_REVIEW", inRevBtn));
    const resolveBtn = el("button", { className: "btn btn-success btn-sm", type: "button", text: "Resolve" });
    resolveBtn.addEventListener("click", () => runAction("RESOLVED", resolveBtn));
    const dismissBtn = el("button", { className: "btn btn-danger-outline btn-sm", type: "button", text: "Dismiss" });
    dismissBtn.addEventListener("click", () => runAction("DISMISSED", dismissBtn));

    container.appendChild(
      el("article", { className: "item-card" }, [
        el("div", { className: "item-header" }, [
          el("div", {}, [
            el("h3", { className: "item-title", text: c.reason || "Support Ticket" }),
            el("div", {
              className: "item-meta",
              text: `${c.reporterName || "User"} • ${formatTime(c.createdAt)}${c.bookingId ? ` • Booking: ${c.bookingId}` : ""}`
            })
          ]),
          el("span", { className: pillClassForStatus(c.status), text: c.status || "OPEN" })
        ]),
        el("div", { text: c.description || "" }),
        resInput,
        el("div", { className: "actions-row" }, [inRevBtn, resolveBtn, dismissBtn])
      ])
    );
  }
}

function renderPaymentsList(container) {
  const rows = state.payments.filter((p) => {
    const isActionable = ["HELD", "DISPUTED", "INITIATED"].includes(p.escrowStatus);
    if (state.filter === "pending" && !isActionable) return false;
    return matchesQuery([
      p.customerName, p.providerName, p.bookingId, p.serviceTitle,
      p.merchantTxnRefNo, p.gatewayRrn, p.escrowStatus, p.gatewayResponseCode
    ]);
  });

  if (rows.length === 0) {
    container.appendChild(
      el("div", {
        className: "empty-state",
        text: state.query ? "No matching merchant payment records." : "No escrow payment records yet."
      })
    );
    return;
  }

  for (const p of rows) {
    const initialNote = state.paymentNoteDrafts.has(p.id)
      ? state.paymentNoteDrafts.get(p.id)
      : (p.adminNote || "");
    const noteInput = el("textarea", {
      placeholder: "Required note for Mark Disputed or Refund...",
      value: initialNote
    });
    noteInput.addEventListener("input", () => state.paymentNoteDrafts.set(p.id, noteInput.value));

    const canResolve = ["HELD", "DISPUTED"].includes(p.escrowStatus);
    const runAction = async (status, btn) => {
      if (state.busyKey) return;
      state.busyKey = p.id;
      try {
        btn.disabled = true;
        await submitPaymentDecision(p, status, noteInput.value);
      } catch (err) {
        showToast(err.message || "Payment update failed", "error");
      } finally {
        state.busyKey = null;
        btn.disabled = false;
      }
    };

    const actionButtons = [];
    if (canResolve) {
      const releaseBtn = el("button", { className: "btn btn-success btn-sm", type: "button", text: "Release to Provider" });
      releaseBtn.addEventListener("click", () => runAction("RELEASED", releaseBtn));
      actionButtons.push(releaseBtn);

      if (p.escrowStatus !== "DISPUTED") {
        const disputeBtn = el("button", { className: "btn btn-warning btn-sm", type: "button", text: "Mark Disputed" });
        disputeBtn.addEventListener("click", () => runAction("DISPUTED", disputeBtn));
        actionButtons.push(disputeBtn);
      }

      const refundBtn = el("button", { className: "btn btn-danger btn-sm", type: "button", text: "Refund Buyer" });
      refundBtn.addEventListener("click", () => runAction("REFUNDED", refundBtn));
      actionButtons.push(refundBtn);
    }

    container.appendChild(
      el("article", { className: "item-card" }, [
        el("div", { className: "item-header" }, [
          el("div", {}, [
            el("h3", { className: "item-title", text: `${p.serviceTitle || "Service"} — ${formatPkr(p.amountPkr)}` }),
            el("div", {
              className: "item-meta",
              text: `Buyer: ${p.customerName || p.customerId} → Provider: ${p.providerName || p.providerId}`
            }),
            el("div", {
              className: "item-meta",
              text: `Booking: ${p.bookingId} • Ref: ${p.merchantTxnRefNo || "—"}${p.gatewayRrn ? ` • RRN: ${p.gatewayRrn}` : ""}`
            })
          ]),
          el("span", { className: pillClassForStatus(p.escrowStatus), text: p.escrowStatus || "INITIATED" })
        ]),
        el("div", {
          className: "item-meta",
          text: `Gross: ${formatPkr(p.amountPkr)} • Commission (${p.commissionPercent ?? 10}%): ${formatPkr(p.commissionPkr)} • Provider Net: ${formatPkr(p.providerNetPkr)}`
        }),
        el("div", {
          className: "item-meta",
          text: `Gateway: ${p.paymentSource || "JAZZCASH_MERCHANT"}${p.gatewayResponseCode ? ` • Code ${p.gatewayResponseCode}` : ""}${p.gatewayResponseMessage ? ` — ${p.gatewayResponseMessage}` : ""} • ${formatTime(p.createdAt)}`
        }),
        canResolve ? noteInput : (p.adminNote ? el("div", { className: "item-meta", text: `Admin note: ${p.adminNote}` }) : null),
        actionButtons.length > 0 ? el("div", { className: "actions-row" }, actionButtons) : null
      ])
    );
  }
}

function renderWithdrawalsList(container) {
  const rows = state.withdrawals.filter((w) => {
    const isPending = ["PENDING", "APPROVED"].includes(w.status);
    if (state.filter === "pending" && !isPending) return false;
    return matchesQuery([w.providerName, w.providerId, w.method, w.accountLabel, w.status, w.id]);
  });

  if (rows.length === 0) {
    container.appendChild(
      el("div", {
        className: "empty-state",
        text: state.query ? "No matching withdrawal requests." : "No provider withdrawal requests right now."
      })
    );
    return;
  }

  for (const w of rows) {
    const initialNote = state.withdrawalNoteDrafts.has(w.id)
      ? state.withdrawalNoteDrafts.get(w.id)
      : (w.adminNote || "");
    const noteInput = el("textarea", {
      placeholder: "Payout reference note (or required reason for Reject)...",
      value: initialNote
    });
    noteInput.addEventListener("input", () => state.withdrawalNoteDrafts.set(w.id, noteInput.value));

    const canAct = ["PENDING", "APPROVED"].includes(w.status);
    const runAction = async (status, btn) => {
      if (state.busyKey) return;
      state.busyKey = w.id;
      try {
        btn.disabled = true;
        await submitWithdrawalDecision(w, status, noteInput.value);
      } catch (err) {
        showToast(err.message || "Withdrawal update failed", "error");
      } finally {
        state.busyKey = null;
        btn.disabled = false;
      }
    };

    const actionButtons = [];
    if (w.status === "PENDING") {
      const approveBtn = el("button", { className: "btn btn-warning btn-sm", type: "button", text: "Approve" });
      approveBtn.addEventListener("click", () => runAction("APPROVED", approveBtn));
      actionButtons.push(approveBtn);
    }
    if (canAct) {
      const paidBtn = el("button", { className: "btn btn-success btn-sm", type: "button", text: "Mark Paid" });
      paidBtn.addEventListener("click", () => runAction("PAID", paidBtn));
      actionButtons.push(paidBtn);

      const rejectBtn = el("button", { className: "btn btn-danger btn-sm", type: "button", text: "Reject & Refund Wallet" });
      rejectBtn.addEventListener("click", () => runAction("REJECTED", rejectBtn));
      actionButtons.push(rejectBtn);
    }

    container.appendChild(
      el("article", { className: "item-card" }, [
        el("div", { className: "item-header" }, [
          el("div", {}, [
            el("h3", { className: "item-title", text: `${w.providerName || w.providerId} — ${formatPkr(w.amountPkr)}` }),
            el("div", {
              className: "item-meta",
              text: `${w.method || "JAZZCASH"} • ${w.accountLabel || "—"} • ${formatTime(w.createdAt)}`
            }),
            el("div", {
              className: "item-meta",
              text: `Request ID: ${w.id} • Provider ID: ${w.providerId}`
            })
          ]),
          el("span", { className: pillClassForStatus(w.status), text: w.status || "PENDING" })
        ]),
        canAct ? noteInput : (w.adminNote ? el("div", { className: "item-meta", text: `Admin note: ${w.adminNote}` }) : null),
        actionButtons.length > 0 ? el("div", { className: "actions-row" }, actionButtons) : null
      ])
    );
  }
}

async function openChatMessagesModal(thread) {
  const modal = document.getElementById("media-modal");
  const title = document.getElementById("media-modal-title");
  const body = document.getElementById("media-modal-body");
  title.textContent = `${thread.kind === "DIRECT" ? "Direct Msg" : "Booking Chat"} — ${thread.customerName} ↔ ${thread.providerName}`;
  body.textContent = "Loading messages...";
  modal.classList.remove("hidden");

  try {
    const colPath = thread.kind === "DIRECT"
      ? collection(db, "direct_chats", thread.id, "messages")
      : collection(db, "bookings", thread.id, "messages");
    const snap = await getDocs(query(colPath, orderBy("createdAt", "asc"), limit(100)));
    body.innerHTML = "";

    body.appendChild(
      el("div", {
        className: "item-meta",
        style: "margin-bottom:12px;",
        text: `Read-only transcript • ${thread.serviceTitle || "Service"} • Thread ID: ${thread.id}`
      })
    );

    if (snap.empty) {
      body.appendChild(el("div", { className: "empty-state", text: "No messages recorded in this thread yet." }));
      return;
    }

    for (const d of snap.docs) {
      const m = d.data();
      const isCustomer = m.senderId === thread.customerId;
      body.appendChild(
        el("div", {
          style: "padding:10px 12px;border:1px solid var(--outline);border-radius:12px;margin-bottom:8px;background:var(--surface-alt);"
        }, [
          el("div", { className: "item-header", style: "margin-bottom:4px;" }, [
            el("div", { className: "pill-row" }, [
              el("strong", { text: m.senderName || (isCustomer ? thread.customerName : thread.providerName) || "User" }),
              el("span", {
                className: isCustomer ? "pill pill-primary" : "pill pill-success",
                text: isCustomer ? "Buyer" : "Provider"
              })
            ]),
            el("span", { className: "item-meta", text: formatTime(m.createdAt) })
          ]),
          el("div", {
            text: m.messageType === "LOCATION" && m.locationLabel
              ? `[Location] ${m.locationLabel}${m.text ? ` — ${m.text}` : ""}`
              : (m.text || "")
          })
        ])
      );
    }
  } catch (err) {
    body.innerHTML = "";
    body.appendChild(el("p", { className: "alert alert-error", text: err.message || "Unable to load messages." }));
  }
}

function renderChatsList(container) {
  const activeBookingStatuses = ["REQUESTED", "ACCEPTED", "TIME_PROPOSED", "IN_PROGRESS", "DISPUTED"];
  const directThreads = state.directChats.map((c) => ({
    kind: "DIRECT",
    id: c.id,
    customerId: c.customerId,
    customerName: c.customerName || "Buyer",
    providerId: c.providerId,
    providerName: c.providerName || "Provider",
    serviceTitle: c.serviceTitle || "Direct Inquiry",
    preview: c.lastMessageText || "",
    status: "DIRECT_MSG",
    sortTs: c.lastMessageAt?.seconds || c.updatedAt?.seconds || 0,
    isPriority: true
  }));

  const bookingThreads = state.bookings.map((b) => ({
    kind: "BOOKING",
    id: b.id,
    customerId: b.customerId,
    customerName: b.customerName || "Buyer",
    providerId: b.providerId,
    providerName: b.providerName || "Provider",
    serviceTitle: b.serviceTitle || "Service Booking",
    preview: b.issueDescription || "",
    status: b.status || "REQUESTED",
    sortTs: b.updatedAt?.seconds || b.createdAt?.seconds || 0,
    isPriority: activeBookingStatuses.includes(b.status)
  }));

  const rows = [...directThreads, ...bookingThreads]
    .filter((t) => {
      if (state.filter === "pending" && !t.isPriority) return false;
      return matchesQuery([t.customerName, t.providerName, t.serviceTitle, t.preview, t.id, t.status, t.kind]);
    })
    .sort((a, b) => b.sortTs - a.sortTs);

  if (rows.length === 0) {
    container.appendChild(
      el("div", {
        className: "empty-state",
        text: state.query ? "No matching chats." : "No conversations found yet."
      })
    );
    return;
  }

  for (const t of rows) {
    const viewBtn = el("button", { className: "btn btn-primary btn-sm", type: "button", text: "View Messages" });
    viewBtn.addEventListener("click", () => openChatMessagesModal(t));

    container.appendChild(
      el("article", { className: "item-card" }, [
        el("div", { className: "item-header" }, [
          el("div", {}, [
            el("h3", { className: "item-title", text: `${t.customerName} ↔ ${t.providerName}` }),
            el("div", {
              className: "item-meta",
              text: `${t.kind === "DIRECT" ? "Direct Msg" : "Booking"} • ${t.serviceTitle} • ID: ${t.id}`
            })
          ]),
          el("span", {
            className: t.kind === "DIRECT" ? "pill pill-primary" : pillClassForStatus(t.status),
            text: t.kind === "DIRECT" ? "DIRECT MSG" : t.status
          })
        ]),
        t.preview ? el("div", { className: "item-meta", text: t.preview }) : null,
        el("div", { className: "actions-row" }, [viewBtn])
      ])
    );
  }
}

function renderAuditList(container) {
  const rows = state.auditLogs.filter((l) =>
    matchesQuery([l.action, l.actorEmail, l.entityType, l.entityId, l.note])
  );

  if (rows.length === 0) {
    container.appendChild(el("div", { className: "empty-state", text: "No admin audit actions recorded yet." }));
    return;
  }

  for (const l of rows) {
    container.appendChild(
      el("article", { className: "item-card" }, [
        el("div", { className: "item-header" }, [
          el("div", {}, [
            el("h3", { className: "item-title", text: l.action || "ACTION" }),
            el("div", { className: "item-meta", text: `${l.actorEmail || "admin"} • ${l.entityType}:${l.entityId} • ${formatTime(l.createdAt)}` })
          ]),
          el("span", { className: "pill pill-primary", text: l.entityType || "log" })
        ]),
        l.note ? el("div", { text: l.note }) : null
      ])
    );
  }
}

function wireEvents() {
  document.getElementById("config-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const cfg = {
      apiKey: document.getElementById("cfg-apiKey").value.trim(),
      authDomain: document.getElementById("cfg-authDomain").value.trim(),
      projectId: document.getElementById("cfg-projectId").value.trim(),
      appId: document.getElementById("cfg-appId").value.trim(),
      databaseId: document.getElementById("cfg-databaseId").value.trim() || DEFAULT_DB_ID
    };
    localStorage.setItem(CONFIG_STORAGE_KEY, JSON.stringify(cfg));
    try {
      await initFirebase(cfg);
    } catch (err) {
      showToast(err.message || "Invalid config.", "error");
    }
  });

  document.getElementById("btn-edit-config").addEventListener("click", () => {
    const saved = loadSavedConfig();
    if (saved) {
      document.getElementById("cfg-apiKey").value = saved.apiKey || "";
      document.getElementById("cfg-authDomain").value = saved.authDomain || "";
      document.getElementById("cfg-projectId").value = saved.projectId || "";
      document.getElementById("cfg-appId").value = saved.appId || "";
      document.getElementById("cfg-databaseId").value = saved.databaseId || DEFAULT_DB_ID;
    }
    showView("config-view");
  });

  document.getElementById("btn-google-signin").addEventListener("click", async () => {
    const errBox = document.getElementById("login-error");
    errBox.classList.add("hidden");
    try {
      const provider = new GoogleAuthProvider();
      provider.setCustomParameters({ prompt: "select_account" });
      await signInWithPopup(auth, provider);
    } catch (err) {
      errBox.textContent = err.message || "Google Sign-In failed.";
      errBox.classList.remove("hidden");
    }
  });

  const doSignOut = async () => {
    clearDashboardData();
    if (auth) await signOut(auth);
  };
  document.getElementById("btn-signout").addEventListener("click", doSignOut);
  document.getElementById("btn-unauth-signout").addEventListener("click", doSignOut);

  document.getElementById("btn-theme").addEventListener("click", toggleTheme);
  document.getElementById("btn-theme-login").addEventListener("click", toggleTheme);

  document.querySelectorAll(".nav-item[data-tab]").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".nav-item[data-tab]").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      state.tab = btn.dataset.tab;
      renderContent();
    });
  });

  document.querySelectorAll(".seg-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".seg-btn").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      state.filter = btn.dataset.filter;
      renderContent();
    });
  });

  document.getElementById("search-input").addEventListener("input", (e) => {
    state.query = e.target.value;
    renderContent();
  });

  document.getElementById("btn-close-modal").addEventListener("click", closeMediaModal);
  document.getElementById("media-modal").addEventListener("click", (e) => {
    if (e.target.id === "media-modal") closeMediaModal();
  });
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") closeMediaModal();
  });
}

setTheme(localStorage.getItem(THEME_STORAGE_KEY) || "light");
wireEvents();

const savedConfig = loadSavedConfig();
if (savedConfig) {
  initFirebase(savedConfig).catch((err) => {
    showToast(err.message || "Invalid config.", "error");
    showView("config-view");
  });
} else {
  showView("config-view");
}
