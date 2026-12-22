import { initializeApp } from "https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js";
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
  getFirestore,
  onSnapshot,
  serverTimestamp,
  writeBatch
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-firestore.js";

const ADMIN_EMAIL = "shwebstudio1@gmail.com";
const CONFIG_STORAGE_KEY = "madad_admin_firebase_cfg_v1";
const THEME_STORAGE_KEY = "madad_admin_theme_v1";
const DEFAULT_DB_ID = "ai-studio-android-madad-a410fa99-4a56-44b2-8c63-a160f2d2530b";
const ALLOWED_MIME_TYPES = new Set(["image/jpeg", "image/png", "image/webp"]);

const state = {
  tab: "kyc",
  filter: "pending",
  query: "",
  providers: [],
  complaints: [],
  withdrawals: [],
  auditLogs: [],
  user: null,
  unsubs: [],
  busyKey: null
};

let auth = null;
let db = null;

// --- Safe DOM Helper (prevents XSS / raw HTML injection) ---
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
  return `PKR ${num.toLocaleString("en-US")}`;
}

function pillClassForStatus(status) {
  const s = String(status || "").toUpperCase();
  if (["VERIFIED", "ACTIVE", "RESOLVED", "PAID"].includes(s)) return "pill pill-success";
  if (["PENDING", "MORE_INFO_NEEDED", "IN_REVIEW", "APPROVED"].includes(s)) return "pill pill-warning";
  if (["REJECTED", "SUSPENDED", "OPEN", "DISMISSED"].includes(s)) return "pill pill-danger";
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

function loadSavedConfig() {
  if (window.MADAD_FIREBASE_CONFIG && window.MADAD_FIREBASE_CONFIG.apiKey &&
      !String(window.MADAD_FIREBASE_CONFIG.apiKey).startsWith("YOUR_")) {
    return window.MADAD_FIREBASE_CONFIG;
  }
  try {
    const raw = localStorage.getItem(CONFIG_STORAGE_KEY);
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

function initFirebase(cfg) {
  const app = initializeApp({
    apiKey: cfg.apiKey,
    authDomain: cfg.authDomain,
    projectId: cfg.projectId,
    appId: cfg.appId
  });
  auth = getAuth(app);
  const dbId = (cfg.databaseId || DEFAULT_DB_ID).trim();
  db = dbId && dbId !== "(default)" ? getFirestore(app, dbId) : getFirestore(app);

  onAuthStateChanged(auth, async (user) => {
    stopListeners();
    state.user = user;
    if (!user) {
      showView("login-view");
      return;
    }

    const emailOk =
      String(user.email || "").toLowerCase() === ADMIN_EMAIL &&
      user.emailVerified === true;

    let inAdminsCollection = false;
    if (!emailOk) {
      try {
        const snap = await getDoc(doc(db, "admins", user.uid));
        inAdminsCollection = snap.exists();
      } catch {
        inAdminsCollection = false;
      }
    }

    if (!emailOk && !inAdminsCollection) {
      document.getElementById("unauth-email").textContent = user.email || user.uid;
      showView("unauthorized-view");
      return;
    }

    document.getElementById("admin-name").textContent = user.displayName || "MADAD Admin";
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
      collection(db, "providers"),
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
      collection(db, "complaints"),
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
      collection(db, "withdrawals"),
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
      handleErr("Payouts")
    )
  );

  state.unsubs.push(
    onSnapshot(
      collection(db, "audit_logs"),
      (snap) => {
        state.auditLogs = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0))
          .slice(0, 80);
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
  const cmpOpen = state.complaints.filter((c) =>
    ["OPEN", "IN_REVIEW"].includes(c.status)
  ).length;
  const wdPending = state.withdrawals.filter((w) =>
    ["PENDING", "APPROVED"].includes(w.status)
  ).length;

  document.getElementById("stat-kyc").textContent = String(kycPending);
  document.getElementById("stat-complaints").textContent = String(cmpOpen);
  document.getElementById("stat-withdrawals").textContent = String(wdPending);
  document.getElementById("stat-audit").textContent = String(state.auditLogs.length);

  setBadge("badge-kyc", kycPending);
  setBadge("badge-complaints", cmpOpen);
  setBadge("badge-withdrawals", wdPending);
}

function setBadge(id, count) {
  const node = document.getElementById(id);
  node.textContent = String(count);
  node.classList.toggle("hidden", count <= 0);
}

// --- Admin Firestore Actions (strictly matching firestore.rules) ---
async function submitKycDecision(provider, newStatus, idChecked, qualChecked, note) {
  const cleanNote = String(note || "").trim().slice(0, 300);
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
  showToast(`Provider KYC updated to ${newStatus}`, "success");
}

async function submitProviderStatus(provider, newStatus, reason) {
  const cleanReason = String(reason || "").trim().slice(0, 300);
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
  showToast(`Provider status set to ${newStatus}`, "success");
}

async function submitComplaintDecision(complaint, newStatus, resolution) {
  const cleanRes = String(resolution || "").trim().slice(0, 500);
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
  showToast(`Ticket updated to ${newStatus}`, "success");
}

async function submitWithdrawalDecision(wd, newStatus, note) {
  const cleanNote = String(note || "").trim().slice(0, 300);
  const batch = writeBatch(db);
  batch.update(doc(db, "withdrawals", wd.id), {
    status: newStatus,
    updatedAt: serverTimestamp()
  });
  batch.set(doc(collection(db, "audit_logs")), {
    actorId: state.user.uid,
    actorEmail: String(state.user.email || "admin").slice(0, 120),
    action: `WITHDRAWAL_${newStatus}`,
    entityType: "withdrawal",
    entityId: wd.id,
    note: cleanNote || `${formatPkr(wd.netAmountPkr)} via ${wd.method}`,
    createdAt: serverTimestamp()
  });
  batch.set(doc(collection(db, "notifications")), {
    userId: wd.providerId,
    actorId: state.user.uid,
    type: "WITHDRAWAL_UPDATED",
    title: `Payout ${newStatus}`.slice(0, 80),
    body: `${formatPkr(wd.netAmountPkr)} (${String(wd.method || "").toLowerCase().replaceAll("_", " ")}) is now ${newStatus}. ${cleanNote}`
      .trim()
      .slice(0, 200),
    relatedId: wd.id,
    readFlag: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
  await batch.commit();
  showToast(`Payout marked ${newStatus}`, "success");
}

// --- KYC Media Viewer ---
async function openKycMediaModal(provider) {
  const modal = document.getElementById("media-modal");
  const title = document.getElementById("media-modal-title");
  const body = document.getElementById("media-modal-body");
  title.textContent = `KYC Documents — ${provider.displayName || provider.id}`;
  body.textContent = "Loading documents...";
  modal.classList.remove("hidden");

  const refRaw = String(provider.kycDocRef || "").trim();
  const ids = refRaw
    .split(/[|,]/)
    .map((s) => s.trim())
    .filter((s) => s.length >= 1 && s.length <= 128 && /^[a-zA-Z0-9._-]+$/.test(s));

  if (ids.length === 0) {
    body.textContent = "No uploaded document IDs found on this provider profile.";
    return;
  }

  body.innerHTML = "";
  for (const mediaId of ids.slice(0, 4)) {
    try {
      const snap = await getDoc(doc(db, "media_assets", mediaId));
      if (!snap.exists()) {
        body.appendChild(el("p", { className: "muted", text: `Document ${mediaId} not found.` }));
        continue;
      }
      const data = snap.data();
      const mime = String(data.mimeType || "image/jpeg").toLowerCase();
      const b64 = String(data.base64Data || "").trim();
      if (!ALLOWED_MIME_TYPES.has(mime) || !/^[A-Za-z0-9+/=]+$/.test(b64)) {
        body.appendChild(el("p", { className: "muted", text: `Unsupported document format for ${mediaId}.` }));
        continue;
      }
      body.appendChild(
        el("div", {}, [
          el("div", { className: "item-meta", text: `Asset ID: ${mediaId}` }),
          el("img", { src: `data:${mime};base64,${b64}`, alt: `KYC document ${mediaId}` })
        ])
      );
    } catch (err) {
      body.appendChild(el("p", { className: "alert alert-error", text: err.message || "Failed to load media." }));
    }
  }
}

// --- Rendering ---
function matchesQuery(parts) {
  const q = state.query.trim().toLowerCase();
  if (!q) return true;
  return parts.some((p) => String(p || "").toLowerCase().includes(q));
}

function renderContent() {
  const container = document.getElementById("content-area");
  container.innerHTML = "";

  const meta = {
    kyc: ["KYC Review", "Inspect uploaded documents, approve or suspend providers"],
    complaints: ["Support Tickets", "Review user complaints and post official resolutions"],
    withdrawals: ["Payouts", "Approve or mark provider JazzCash / EasyPaisa / Bank withdrawals paid"],
    audit: ["Audit Logs", "Immutable record of every admin decision"]
  }[state.tab];

  document.getElementById("page-title").textContent = meta[0];
  document.getElementById("page-subtitle").textContent = meta[1];

  if (state.tab === "kyc") renderKycList(container);
  else if (state.tab === "complaints") renderComplaintsList(container);
  else if (state.tab === "withdrawals") renderWithdrawalsList(container);
  else renderAuditList(container);
}

function renderKycList(container) {
  const rows = state.providers.filter((p) => {
    const isPending = ["PENDING", "MORE_INFO_NEEDED"].includes(p.verificationStatus);
    if (state.filter === "pending" && !isPending) return false;
    return matchesQuery([p.displayName, p.phoneE164, p.id, p.bio, p.verificationStatus]);
  });

  if (rows.length === 0) {
    container.appendChild(el("div", { className: "empty-state", text: "No providers awaiting KYC review." }));
    return;
  }

  for (const p of rows) {
    const idChk = el("input", { type: "checkbox", checked: Boolean(p.identityChecked) });
    const qualChk = el("input", { type: "checkbox", checked: Boolean(p.qualificationChecked) });
    const noteInput = el("textarea", {
      placeholder: "Admin review note / suspension reason...",
      value: p.verificationNote || ""
    });

    const runAction = async (fn, btn) => {
      try {
        btn.disabled = true;
        await fn();
      } catch (err) {
        showToast(err.message || "Action failed", "error");
      } finally {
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

    container.appendChild(
      el("article", { className: "item-card" }, [
        el("div", { className: "item-header" }, [
          el("div", {}, [
            el("h3", { className: "item-title", text: p.displayName || "Unnamed Provider" }),
            el("div", { className: "item-meta", text: `${p.phoneE164 || "No phone"} • ${p.experienceYears || 0} yrs exp • ID: ${p.id}` })
          ]),
          el("div", { className: "pill-row" }, [
            el("span", { className: pillClassForStatus(p.verificationStatus), text: p.verificationStatus || "UNVERIFIED" }),
            el("span", { className: pillClassForStatus(p.status), text: p.status || "ACTIVE" })
          ])
        ]),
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
    container.appendChild(el("div", { className: "empty-state", text: "No support complaints right now." }));
    return;
  }

  for (const c of rows) {
    const resInput = el("textarea", {
      placeholder: "Write official resolution note / reply to user...",
      value: c.resolution || ""
    });

    const runAction = async (status, btn) => {
      try {
        btn.disabled = true;
        await submitComplaintDecision(c, status, resInput.value);
      } catch (err) {
        showToast(err.message || "Update failed", "error");
      } finally {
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

function renderWithdrawalsList(container) {
  const rows = state.withdrawals.filter((w) => {
    const isPending = ["PENDING", "APPROVED"].includes(w.status);
    if (state.filter === "pending" && !isPending) return false;
    return matchesQuery([w.providerId, w.method, w.accountLabel, w.id]);
  });

  if (rows.length === 0) {
    container.appendChild(el("div", { className: "empty-state", text: "No withdrawal requests in queue." }));
    return;
  }

  for (const w of rows) {
    const noteInput = el("input", {
      type: "text",
      placeholder: "Optional transfer reference / admin note..."
    });

    const runAction = async (status, btn) => {
      try {
        btn.disabled = true;
        await submitWithdrawalDecision(w, status, noteInput.value);
      } catch (err) {
        showToast(err.message || "Update failed", "error");
      } finally {
        btn.disabled = false;
      }
    };

    const approveBtn = el("button", { className: "btn btn-warning btn-sm", type: "button", text: "Approve" });
    approveBtn.addEventListener("click", () => runAction("APPROVED", approveBtn));
    const paidBtn = el("button", { className: "btn btn-success btn-sm", type: "button", text: "Mark Paid" });
    paidBtn.addEventListener("click", () => runAction("PAID", paidBtn));
    const rejectBtn = el("button", { className: "btn btn-danger btn-sm", type: "button", text: "Reject" });
    rejectBtn.addEventListener("click", () => runAction("REJECTED", rejectBtn));

    container.appendChild(
      el("article", { className: "item-card" }, [
        el("div", { className: "item-header" }, [
          el("div", {}, [
            el("h3", { className: "item-title", text: `${formatPkr(w.netAmountPkr)} • ${w.method}` }),
            el("div", {
              className: "item-meta",
              text: `${w.accountLabel || "—"} • Requested ${formatPkr(w.amountPkr)} (Fee ${formatPkr(w.feePkr)}) • ${formatTime(w.createdAt)}`
            })
          ]),
          el("span", { className: pillClassForStatus(w.status), text: w.status || "PENDING" })
        ]),
        noteInput,
        el("div", { className: "actions-row" }, [approveBtn, paidBtn, rejectBtn])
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

// --- Bootstrapping ---
function wireEvents() {
  document.getElementById("config-form").addEventListener("submit", (e) => {
    e.preventDefault();
    const cfg = {
      apiKey: document.getElementById("cfg-apiKey").value.trim(),
      authDomain: document.getElementById("cfg-authDomain").value.trim(),
      projectId: document.getElementById("cfg-projectId").value.trim(),
      appId: document.getElementById("cfg-appId").value.trim(),
      databaseId: document.getElementById("cfg-databaseId").value.trim() || DEFAULT_DB_ID
    };
    localStorage.setItem(CONFIG_STORAGE_KEY, JSON.stringify(cfg));
    initFirebase(cfg);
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
    stopListeners();
    if (auth) await signOut(auth);
  };
  document.getElementById("btn-signout").addEventListener("click", doSignOut);
  document.getElementById("btn-unauth-signout").addEventListener("click", doSignOut);

  document.getElementById("btn-theme").addEventListener("click", toggleTheme);
  document.getElementById("btn-theme-login").addEventListener("click", toggleTheme);

  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".nav-item").forEach((b) => b.classList.remove("active"));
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

  document.getElementById("btn-close-modal").addEventListener("click", () => {
    document.getElementById("media-modal").classList.add("hidden");
  });
  document.getElementById("media-modal").addEventListener("click", (e) => {
    if (e.target.id === "media-modal") {
      document.getElementById("media-modal").classList.add("hidden");
    }
  });
}

setTheme(localStorage.getItem(THEME_STORAGE_KEY) || "light");
wireEvents();

const savedConfig = loadSavedConfig();
if (savedConfig) {
  try {
    initFirebase(savedConfig);
  } catch (err) {
    showToast(err.message || "Invalid Firebase config.", "error");
    showView("config-view");
  }
} else {
  showView("config-view");
}
