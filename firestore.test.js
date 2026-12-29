const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "customer_mardan_1";
const PROVIDER_UID = "provider_mardan_1";
const OTHER_UID = "other_user_99";
const ADMIN_UID = "admin_mardan_1";
const ADMIN_EMAIL = "shwebstudio1@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = (offsetMs = 5000) => new Date(Date.now() - offsetMs);
const futureDate = () => new Date(Date.now() + 60000);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function verifiedContext(uid, email = `${uid}@example.com`) {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: true,
  });
}

function unverifiedContext(uid) {
  return testEnv.authenticatedContext(uid, {
    email: `${uid}@example.com`,
    email_verified: false,
  });
}

function phoneVerifiedContext(uid, phone = "+923001234567") {
  return testEnv.authenticatedContext(uid, {
    phone_number: phone,
    firebase: {
      sign_in_provider: "phone",
    },
  });
}

function adminContext(verified = true) {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: verified,
  });
}

function validUserPayload(uid, overrides = {}) {
  const now = pastDate();
  return {
    uid,
    displayName: "Atif Khan",
    email: "atif@example.com",
    phoneE164: "+923001234567",
    preferredLang: "en",
    selectedAreaId: "sheikh_maltoon",
    activeRole: "customer",
    providerEnabled: false,
    status: "ACTIVE",
    deletionRequested: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validProviderPayload(uid, overrides = {}) {
  const now = pastDate();
  return {
    userId: uid,
    displayName: "Ali Raza",
    businessType: "INDIVIDUAL",
    phoneE164: "+923019876543",
    bio: "Licensed electrician serving Mardan.",
    experienceYears: 6,
    categoryIds: ["electrician"],
    coverageAreaIds: ["sheikh_maltoon", "par_hoti"],
    available: true,
    workingDays: ["MON", "TUE", "WED", "THU", "FRI", "SAT"],
    workingHoursLabel: "9:00 AM - 9:00 PM",
    verificationStatus: "UNVERIFIED",
    phoneVerified: false,
    identityChecked: false,
    qualificationChecked: false,
    ratingAvg: 0,
    reviewCount: 0,
    completedCount: 0,
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validBookingPayload(overrides = {}) {
  const now = pastDate();
  return {
    customerId: CUSTOMER_UID,
    customerName: "Atif Khan",
    customerPhone: "+923001234567",
    providerId: PROVIDER_UID,
    providerName: "Ali Raza",
    serviceId: "svc_wiring",
    serviceTitle: "Home Wiring Fix",
    areaId: "sheikh_maltoon",
    areaLabel: "Sheikh Maltoon Town",
    addressInstructions: "Street 4 near main mosque",
    issueDescription: "Kitchen breaker keeps tripping.",
    paymentMethod: "CASH_ON_DELIVERY",
    estimatedPricePkr: 1500,
    preferredAtText: "2026-12-15 10:00 AM PKT",
    status: "REQUESTED",
    idempotencyKey: "idem_12345",
    reviewed: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("categories").get());
  await assertFails(unauth.collection("areas").get());
  await assertFails(unauth.collection("providers").where("status", "==", "ACTIVE").get());
  await assertFails(unauth.collection("users").doc(CUSTOMER_UID).set(validUserPayload(CUSTOMER_UID)));
  await assertFails(unauth.collection("bookings").where("customerId", "==", CUSTOMER_UID).get());

  // Unverified email auth tokens must also be denied across Firestore
  const unverifiedDb = unverifiedContext("unverified_user_1").firestore();
  await assertFails(unverifiedDb.collection("categories").get());
  await assertFails(unverifiedDb.collection("providers").where("status", "==", "ACTIVE").get());
  await assertFails(unverifiedDb.collection("users").doc("unverified_user_1").set(validUserPayload("unverified_user_1")));
});

test("User profile: owner create/update succeeds; cross-user & escalation fail", async () => {
  const customerDb = verifiedContext(CUSTOMER_UID).firestore();
  const otherDb = verifiedContext(OTHER_UID).firestore();

  // Reject self-assigning admin role or future timestamp
  await assertFails(
    customerDb.collection("users").doc(CUSTOMER_UID).set(
      validUserPayload(CUSTOMER_UID, { activeRole: "admin" })
    )
  );
  await assertFails(
    customerDb.collection("users").doc(CUSTOMER_UID).set(
      validUserPayload(CUSTOMER_UID, { createdAt: futureDate(), updatedAt: futureDate() })
    )
  );

  // Valid create (no @DocumentId `id` field)
  await assertSucceeds(
    customerDb.collection("users").doc(CUSTOMER_UID).set(validUserPayload(CUSTOMER_UID))
  );

  // Partial update of allowed fields succeeds
  await assertSucceeds(
    customerDb.collection("users").doc(CUSTOMER_UID).update({
      preferredLang: "ur",
      updatedAt: pastDate(1000),
    })
  );

  // Reject mutating status or createdAt
  await assertFails(
    customerDb.collection("users").doc(CUSTOMER_UID).update({
      status: "SUSPENDED",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    customerDb.collection("users").doc(CUSTOMER_UID).update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Cross-user read/write denied
  await assertFails(otherDb.collection("users").doc(CUSTOMER_UID).get());
  await assertFails(otherDb.collection("users").doc(CUSTOMER_UID).update({ displayName: "Hack", updatedAt: pastDate(100) }));
});

test("Admin security: verified admin email succeeds; unverified email spoof fails", async () => {
  const spoofAdminDb = adminContext(false).firestore();
  const realAdminDb = adminContext(true).firestore();

  const catPayload = {
    slug: "electrician",
    nameEn: "Electrician",
    nameUr: "الیکٹریشن",
    iconKey: "bolt",
    sortOrder: 1,
    active: true,
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };

  await assertFails(spoofAdminDb.collection("categories").doc("electrician").set(catPayload));
  await assertSucceeds(realAdminDb.collection("categories").doc("electrician").set(catPayload));

  // Verified user/provider can create a new active category, but cannot overwrite, deactivate, or delete existing categories
  const providerDb = verifiedContext(PROVIDER_UID).firestore();
  await assertSucceeds(
    providerDb.collection("categories").doc("cat_solar_tech").set({
      slug: "cat-solar-tech",
      nameEn: "Solar Technician",
      nameUr: "سولر ٹیکنیشن",
      iconKey: "solar_power",
      sortOrder: 12,
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    providerDb.collection("categories").doc("cat_inactive").set({
      ...catPayload,
      slug: "cat-inactive",
      active: false,
    })
  );
  await assertFails(
    providerDb.collection("categories").doc("electrician").update({
      nameEn: "Hijacked",
      updatedAt: pastDate(),
    })
  );
  await assertFails(providerDb.collection("categories").doc("electrician").delete());
});

test("Provider & services: self-verification blocked; admin approval & active query succeed", async () => {
  const providerDb = verifiedContext(PROVIDER_UID).firestore();
  const customerDb = verifiedContext(CUSTOMER_UID).firestore();
  const realAdminDb = adminContext(true).firestore();

  // Reject self-verified or non-zero rating creation
  await assertFails(
    providerDb.collection("providers").doc(PROVIDER_UID).set(
      validProviderPayload(PROVIDER_UID, { identityChecked: true })
    )
  );
  await assertFails(
    providerDb.collection("providers").doc(PROVIDER_UID).set(
      validProviderPayload(PROVIDER_UID, { ratingAvg: 5 })
    )
  );

  // Valid provider creation
  await assertSucceeds(
    providerDb.collection("providers").doc(PROVIDER_UID).set(validProviderPayload(PROVIDER_UID))
  );

  // Provider can submit KYC for PENDING review
  await assertSucceeds(
    providerDb.collection("providers").doc(PROVIDER_UID).update({
      verificationStatus: "PENDING",
      kycDocType: "CNIC",
      kycDocRef: "picker://media/doc_1",
      updatedAt: pastDate(1000),
    })
  );

  // Provider cannot mark own identityChecked = true
  await assertFails(
    providerDb.collection("providers").doc(PROVIDER_UID).update({
      identityChecked: true,
      verificationStatus: "VERIFIED",
      updatedAt: pastDate(900),
    })
  );

  // Verified Admin approves KYC + badges
  await assertSucceeds(
    realAdminDb.collection("providers").doc(PROVIDER_UID).update({
      verificationStatus: "VERIFIED",
      identityChecked: true,
      verificationNote: "CNIC matched",
      updatedAt: pastDate(800),
    })
  );

  // Provider adds active service
  const now = pastDate(700);
  await assertSucceeds(
    providerDb.collection("providers").doc(PROVIDER_UID).collection("services").doc("svc_wiring").set({
      providerId: PROVIDER_UID,
      categoryId: "electrician",
      title: "Home Wiring Fix",
      titleUr: "گھریلو وائرنگ مرمت",
      description: "Breaker & socket repairs.",
      priceType: "STARTING_FROM",
      priceMinPkr: 1000,
      priceMaxPkr: 3000,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customer discovery query aligned with active status succeeds
  await assertSucceeds(
    customerDb.collection("providers").where("status", "==", "ACTIVE").get()
  );
  await assertSucceeds(
    customerDb.collection("providers").doc(PROVIDER_UID).collection("services").where("active", "==", true).get()
  );
});

test("Booking state machine & review enforcement", async () => {
  const customerDb = verifiedContext(CUSTOMER_UID).firestore();
  const providerDb = verifiedContext(PROVIDER_UID).firestore();
  const otherDb = verifiedContext(OTHER_UID).firestore();
  const realAdminDb = adminContext(true).firestore();

  // Seed active provider
  await providerDb.collection("providers").doc(PROVIDER_UID).set(validProviderPayload(PROVIDER_UID));

  // Self-booking fails
  await assertFails(
    providerDb.collection("bookings").doc("bk_self").set(validBookingPayload({ customerId: PROVIDER_UID }))
  );

  // Customer creates booking + initial event atomically
  const batch = customerDb.batch();
  const bookingRef = customerDb.collection("bookings").doc("bk_1");
  const eventRef = bookingRef.collection("events").doc("evt_1");
  batch.set(bookingRef, validBookingPayload());
  batch.set(eventRef, {
    bookingId: "bk_1",
    customerId: CUSTOMER_UID,
    providerId: PROVIDER_UID,
    oldStatus: "NONE",
    newStatus: "REQUESTED",
    actorId: CUSTOMER_UID,
    note: "Booking requested",
    createdAt: pastDate(4000),
  });
  await assertSucceeds(batch.commit());

  // Other user cannot read or list someone else's booking
  await assertFails(otherDb.collection("bookings").doc("bk_1").get());
  await assertFails(otherDb.collection("bookings").get());

  // Customer query aligned with customerId succeeds
  await assertSucceeds(customerDb.collection("bookings").where("customerId", "==", CUSTOMER_UID).get());

  // Provider cannot skip REQUESTED -> COMPLETED
  await assertFails(
    providerDb.collection("bookings").doc("bk_1").update({
      status: "COMPLETED",
      updatedAt: pastDate(3000),
    })
  );

  // Review fails before COMPLETED
  await assertFails(
    customerDb.collection("reviews").doc("bk_1").set({
      bookingId: "bk_1",
      customerId: CUSTOMER_UID,
      customerName: "Atif Khan",
      providerId: PROVIDER_UID,
      rating: 5,
      comment: "Great",
      moderationStatus: "VISIBLE",
      createdAt: pastDate(2500),
      updatedAt: pastDate(2500),
    })
  );

  // Valid transitions: REQUESTED -> ACCEPTED -> IN_PROGRESS -> COMPLETED
  await assertSucceeds(
    providerDb.collection("bookings").doc("bk_1").update({
      status: "ACCEPTED",
      updatedAt: pastDate(2000),
    })
  );
  await assertSucceeds(
    providerDb.collection("bookings").doc("bk_1").update({
      status: "IN_PROGRESS",
      updatedAt: pastDate(1500),
    })
  );
  await assertSucceeds(
    providerDb.collection("bookings").doc("bk_1").update({
      status: "COMPLETED",
      updatedAt: pastDate(1000),
    })
  );

  // Terminal state lock: provider cannot revert COMPLETED to CANCELLED
  await assertFails(
    providerDb.collection("bookings").doc("bk_1").update({
      status: "CANCELLED",
      updatedAt: pastDate(900),
    })
  );

  // Customer submits review after COMPLETED
  await assertSucceeds(
    customerDb.collection("reviews").doc("bk_1").set({
      bookingId: "bk_1",
      customerId: CUSTOMER_UID,
      customerName: "Atif Khan",
      providerId: PROVIDER_UID,
      rating: 5,
      comment: "Prompt work in Sheikh Maltoon.",
      moderationStatus: "VISIBLE",
      createdAt: pastDate(800),
      updatedAt: pastDate(800),
    })
  );

  // Customer marks booking reviewed = true
  await assertSucceeds(
    customerDb.collection("bookings").doc("bk_1").update({
      reviewed: true,
      updatedAt: pastDate(700),
    })
  );

  // Suspended provider cannot receive new bookings
  await assertSucceeds(
    realAdminDb.collection("providers").doc(PROVIDER_UID).update({
      status: "SUSPENDED",
      suspensionReason: "Repeated no-shows",
      updatedAt: pastDate(600),
    })
  );
  await assertFails(
    customerDb.collection("bookings").doc("bk_2").set(validBookingPayload({ idempotencyKey: "idem_999" }))
  );
});

test("Complaints, notifications & audit_logs permissions", async () => {
  const customerDb = verifiedContext(CUSTOMER_UID).firestore();
  const providerDb = verifiedContext(PROVIDER_UID).firestore();
  const otherDb = verifiedContext(OTHER_UID).firestore();
  const realAdminDb = adminContext(true).firestore();

  await providerDb.collection("providers").doc(PROVIDER_UID).set(validProviderPayload(PROVIDER_UID));
  await customerDb.collection("bookings").doc("bk_1").set(validBookingPayload());

  // Customer creates complaint
  await assertSucceeds(
    customerDb.collection("complaints").doc("cmp_1").set({
      reporterId: CUSTOMER_UID,
      reporterName: "Atif Khan",
      bookingId: "bk_1",
      providerId: PROVIDER_UID,
      reason: "Overcharging",
      description: "Charged above agreed starting price.",
      status: "OPEN",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );
  await assertFails(otherDb.collection("complaints").doc("cmp_1").get());

  // Admin resolves complaint and logs audit event
  await assertSucceeds(
    realAdminDb.collection("complaints").doc("cmp_1").update({
      status: "RESOLVED",
      resolution: "Issued warning to provider.",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    realAdminDb.collection("audit_logs").doc("log_1").set({
      actorId: ADMIN_UID,
      actorEmail: ADMIN_EMAIL,
      action: "RESOLVE_COMPLAINT",
      entityType: "complaint",
      entityId: "cmp_1",
      note: "Resolved complaint cmp_1",
      createdAt: pastDate(900),
    })
  );
  await assertFails(customerDb.collection("audit_logs").get());

  // Outsider cannot spoof a booking or admin verification notification
  await assertFails(
    otherDb.collection("notifications").doc("ntf_spoof_1").set({
      userId: PROVIDER_UID,
      actorId: OTHER_UID,
      type: "VERIFICATION_RESULT",
      title: "Fake Approval",
      body: "Spoofed notification.",
      relatedId: PROVIDER_UID,
      readFlag: false,
      createdAt: pastDate(800),
      updatedAt: pastDate(800),
    })
  );
  await assertFails(
    otherDb.collection("notifications").doc("ntf_spoof_2").set({
      userId: PROVIDER_UID,
      actorId: OTHER_UID,
      type: "BOOKING_REQUESTED",
      title: "Fake Booking",
      body: "Outsider notification attempt.",
      relatedId: "bk_1",
      readFlag: false,
      createdAt: pastDate(800),
      updatedAt: pastDate(800),
    })
  );

  // Notification readFlag update by recipient only
  await assertSucceeds(
    customerDb.collection("notifications").doc("ntf_1").set({
      userId: PROVIDER_UID,
      actorId: CUSTOMER_UID,
      type: "BOOKING_REQUESTED",
      title: "New Booking",
      body: "New plumbing request in Sheikh Maltoon.",
      relatedId: "bk_1",
      readFlag: false,
      createdAt: pastDate(800),
      updatedAt: pastDate(800),
    })
  );
  await assertSucceeds(
    providerDb.collection("notifications").doc("ntf_1").update({
      readFlag: true,
      updatedAt: pastDate(700),
    })
  );
});

test("Booking chat messages: participants can send & read; outsiders denied", async () => {
  const customerDb = verifiedContext(CUSTOMER_UID).firestore();
  const providerDb = verifiedContext(PROVIDER_UID).firestore();
  const otherDb = verifiedContext(OTHER_UID).firestore();

  await providerDb.collection("providers").doc(PROVIDER_UID).set(validProviderPayload(PROVIDER_UID));
  await customerDb.collection("bookings").doc("bk_chat").set(validBookingPayload());

  await assertSucceeds(
    customerDb.collection("bookings").doc("bk_chat").collection("messages").doc("msg_1").set({
      bookingId: "bk_chat",
      customerId: CUSTOMER_UID,
      providerId: PROVIDER_UID,
      senderId: CUSTOMER_UID,
      senderName: "Atif Khan",
      text: "Hello, when will you arrive?",
      messageType: "TEXT",
      createdAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    providerDb.collection("bookings").doc("bk_chat").collection("messages").doc("msg_2").set({
      bookingId: "bk_chat",
      customerId: CUSTOMER_UID,
      providerId: PROVIDER_UID,
      senderId: PROVIDER_UID,
      senderName: "Ali Raza",
      text: "On my way to Sheikh Maltoon Town.",
      messageType: "LOCATION",
      locationLabel: "Sheikh Maltoon Town, Mardan",
      createdAt: pastDate(500),
    })
  );

  await assertSucceeds(
    customerDb
      .collection("bookings")
      .doc("bk_chat")
      .collection("messages")
      .where("customerId", "==", CUSTOMER_UID)
      .get()
  );

  // Outsider cannot read or write chat messages
  await assertFails(
    otherDb.collection("bookings").doc("bk_chat").collection("messages").doc("msg_1").get()
  );
  await assertFails(
    otherDb.collection("bookings").doc("bk_chat").collection("messages").doc("msg_3").set({
      bookingId: "bk_chat",
      customerId: CUSTOMER_UID,
      providerId: PROVIDER_UID,
      senderId: OTHER_UID,
      senderName: "Intruder",
      text: "Spoof",
      messageType: "TEXT",
      createdAt: pastDate(300),
    })
  );
});

test("Phone-authenticated users can create profile, read catalog, and create bookings; unverified or incomplete phone tokens fail", async () => {
  const phoneUid = "phone_user_mardan_1";
  const phoneDb = phoneVerifiedContext(phoneUid, "+923005551122").firestore();
  const providerDb = verifiedContext(PROVIDER_UID).firestore();
  const spoofPhoneDb = testEnv.authenticatedContext("spoof_phone_1", {
    firebase: { sign_in_provider: "phone" },
  }).firestore();

  await providerDb.collection("providers").doc(PROVIDER_UID).set(validProviderPayload(PROVIDER_UID));

  // Incomplete phone token without phone_number must be rejected
  await assertFails(
    spoofPhoneDb.collection("users").doc("spoof_phone_1").set(
      validUserPayload("spoof_phone_1", { email: "", phoneE164: "+923005551122" })
    )
  );

  // Phone-only user (empty email) can create own profile and browse providers
  await assertSucceeds(
    phoneDb.collection("users").doc(phoneUid).set(
      validUserPayload(phoneUid, {
        displayName: "Hamza Mardan",
        email: "",
        phoneE164: "+923005551122",
      })
    )
  );
  await assertSucceeds(
    phoneDb.collection("providers").where("status", "==", "ACTIVE").get()
  );

  // Phone-only user can place a booking
  await assertSucceeds(
    phoneDb.collection("bookings").doc("bk_phone_1").set(
      validBookingPayload({
        customerId: phoneUid,
        customerName: "Hamza Mardan",
        customerPhone: "+923005551122",
        idempotencyKey: "idem_phone_1",
      })
    )
  );
});

test("Mobile session management & audit logs: mobile-only devices, qr_link_sessions disabled, append-only audit trail, and remote revocation", async () => {
  const customerDb = phoneVerifiedContext(CUSTOMER_UID, "+923001234567").firestore();
  const otherDb = verifiedContext(OTHER_UID).firestore();

  // Removed qr_link_sessions collection is denied by default-deny rule
  await assertFails(
    customerDb.collection("qr_link_sessions").doc("qr_legacy_1").set({
      qrSessionId: "qr_legacy_1",
      status: "PENDING",
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Web deviceType is rejected now that linking is mobile-only
  await assertFails(
    customerDb.collection("linked_devices").doc("web_dev_rejected").set({
      userId: CUSTOMER_UID,
      deviceName: "Chrome on Windows",
      deviceType: "web",
      userAgent: "Chrome 132",
      location: "Mardan, PK",
      ipAddress: "103.255.4.xxx",
      tokenFamilyId: "fam_12345678",
      revoked: false,
      lastActiveAt: pastDate(100),
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Mobile session registration succeeds
  await assertSucceeds(
    customerDb.collection("linked_devices").doc("mob_dev_1").set({
      userId: CUSTOMER_UID,
      deviceName: "Pixel 8 Pro",
      deviceType: "mobile",
      userAgent: "MADAD Android 15",
      location: "Mardan, KPK, PK",
      ipAddress: "Primary Device",
      tokenFamilyId: "fam_mobile_123456",
      revoked: false,
      lastActiveAt: pastDate(100),
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Security audit log for Phone OTP login succeeds
  await assertSucceeds(
    customerDb.collection("security_audit_logs").doc("sec_phone_1").set({
      userId: CUSTOMER_UID,
      eventType: "LOGIN_SUCCESS",
      deviceId: "mob_dev_1",
      ipAddress: "Primary Device",
      metadata: "Signed in with Phone OTP (+9230••••4567)",
      createdAt: pastDate(100),
    })
  );

  // Security audit logs are append-only (update denied) & cross-user read is denied
  await assertFails(
    customerDb.collection("security_audit_logs").doc("sec_phone_1").update({ metadata: "Tampered" })
  );
  await assertFails(otherDb.collection("linked_devices").doc("mob_dev_1").get());
  await assertFails(otherDb.collection("security_audit_logs").doc("sec_phone_1").get());

  // Owner can revoke another mobile session remotely
  await assertSucceeds(
    customerDb.collection("linked_devices").doc("mob_dev_1").update({
      revoked: true,
      updatedAt: pastDate(50),
    })
  );
});

test("Cloud media_assets, fcm_tokens, User.avatarMediaId, and Booking TID/receipt rules", async () => {
  const customerDb = verifiedContext(CUSTOMER_UID).firestore();
  const providerDb = verifiedContext(PROVIDER_UID).firestore();
  const otherDb = verifiedContext(OTHER_UID).firestore();
  const realAdminDb = adminContext(true).firestore();

  // Setup user + active provider + booking with TID & receipt reference
  await assertSucceeds(
    customerDb.collection("users").doc(CUSTOMER_UID).set(
      validUserPayload(CUSTOMER_UID, { avatarMediaId: "media_avatar_1" })
    )
  );
  await assertSucceeds(
    customerDb.collection("users").doc(CUSTOMER_UID).update({
      avatarMediaId: "media_avatar_2",
      updatedAt: pastDate(500),
    })
  );
  await providerDb.collection("providers").doc(PROVIDER_UID).set(validProviderPayload(PROVIDER_UID));

  await assertSucceeds(
    customerDb.collection("bookings").doc("bk_paid_1").set(
      validBookingPayload({
        paymentMethod: "DIRECT_TRANSFER_AGREED",
        paymentChannel: "JAZZCASH",
        paymentReference: "TID-84920144",
        paymentReceiptMediaId: "media_receipt_1",
        idempotencyKey: "idem_paid_1",
      })
    )
  );

  // AVATAR: owner creates, signed-in user can read, cannot update
  await assertSucceeds(
    customerDb.collection("media_assets").doc("media_avatar_2").set({
      ownerId: CUSTOMER_UID,
      purpose: "AVATAR",
      mimeType: "image/jpeg",
      base64Data: "/9j/4AAQSkZJRgABAQAAAQABAAD/",
      byteSize: 1024,
      createdAt: pastDate(400),
    })
  );
  await assertSucceeds(providerDb.collection("media_assets").doc("media_avatar_2").get());
  await assertFails(
    customerDb.collection("media_assets").doc("media_avatar_2").update({ byteSize: 512 })
  );

  // KYC: only owner and admin can read; outsider and customer cannot read provider KYC
  await assertSucceeds(
    providerDb.collection("media_assets").doc("media_kyc_1").set({
      ownerId: PROVIDER_UID,
      purpose: "KYC",
      relatedId: "kyc_cnic",
      mimeType: "image/jpeg",
      base64Data: "/9j/4AAQSkZJRgABAQAAAQABAAD/",
      byteSize: 4096,
      createdAt: pastDate(300),
    })
  );
  await assertSucceeds(providerDb.collection("media_assets").doc("media_kyc_1").get());
  await assertSucceeds(realAdminDb.collection("media_assets").doc("media_kyc_1").get());
  await assertFails(customerDb.collection("media_assets").doc("media_kyc_1").get());
  await assertFails(otherDb.collection("media_assets").doc("media_kyc_1").get());

  // RECEIPT: owner + designated recipient provider can read; outsider denied
  await assertSucceeds(
    customerDb.collection("media_assets").doc("media_receipt_1").set({
      ownerId: CUSTOMER_UID,
      recipientId: PROVIDER_UID,
      purpose: "RECEIPT",
      mimeType: "image/jpeg",
      base64Data: "/9j/4AAQSkZJRgABAQAAAQABAAD/",
      byteSize: 8192,
      createdAt: pastDate(200),
    })
  );
  await assertSucceeds(providerDb.collection("media_assets").doc("media_receipt_1").get());
  await assertFails(otherDb.collection("media_assets").doc("media_receipt_1").get());

  // Media size limit enforcement (> 250000 bytes rejected)
  await assertFails(
    customerDb.collection("media_assets").doc("media_too_big").set({
      ownerId: CUSTOMER_UID,
      purpose: "AVATAR",
      mimeType: "image/jpeg",
      base64Data: "/9j/4AAQSkZJRg==",
      byteSize: 260000,
      createdAt: pastDate(100),
    })
  );

  // FCM tokens subcollection: owner only
  await assertSucceeds(
    customerDb.collection("users").doc(CUSTOMER_UID).collection("fcm_tokens").doc("tok_1").set({
      token: "fcm_sample_token_1234567890",
      platform: "android",
      deviceName: "Pixel 8 Pro",
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    otherDb.collection("users").doc(CUSTOMER_UID).collection("fcm_tokens").doc("tok_2").set({
      token: "fcm_spoof_token_1234567890",
      platform: "android",
      deviceName: "Evil Device",
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    otherDb.collection("users").doc(CUSTOMER_UID).collection("fcm_tokens").doc("tok_1").get()
  );
});

test("Admin Panel: complaints resolution, withdrawal payouts, and admin notifications", async () => {
  const customerDb = verifiedContext(CUSTOMER_UID).firestore();
  const providerDb = verifiedContext(PROVIDER_UID).firestore();
  const realAdminDb = adminContext(true).firestore();

  // Customer creates a support complaint
  await assertSucceeds(
    customerDb.collection("complaints").doc("cmp_admin_1").set({
      reporterId: CUSTOMER_UID,
      reporterName: "Atif Khan",
      reason: "Service Quality",
      description: "Need follow up on technician timing.",
      status: "OPEN",
      createdAt: pastDate(600),
      updatedAt: pastDate(600),
    })
  );

  // Provider creates a withdrawal request
  await assertSucceeds(
    providerDb.collection("withdrawals").doc("wd_admin_1").set({
      providerId: PROVIDER_UID,
      amountPkr: 2000,
      feePkr: 50,
      netAmountPkr: 1950,
      method: "JAZZCASH",
      accountLabel: "03001234567 • Bilal",
      status: "PENDING",
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Customer cannot self-notify with COMPLAINT_UPDATED
  await assertFails(
    customerDb.collection("notifications").doc("notif_spoof_cmp").set({
      userId: CUSTOMER_UID,
      actorId: CUSTOMER_UID,
      type: "COMPLAINT_UPDATED",
      title: "Fake Resolved",
      body: "Spoof attempt",
      relatedId: "cmp_admin_1",
      readFlag: false,
      createdAt: pastDate(400),
      updatedAt: pastDate(400),
    })
  );

  // Admin resolves complaint + writes audit_log + notifies reporter
  const cmpBatch = realAdminDb.batch();
  cmpBatch.update(realAdminDb.collection("complaints").doc("cmp_admin_1"), {
    status: "RESOLVED",
    resolution: "Refund credit approved and provider warned.",
    updatedAt: pastDate(300),
  });
  cmpBatch.set(realAdminDb.collection("audit_logs").doc("aud_cmp_1"), {
    actorId: ADMIN_UID,
    actorEmail: ADMIN_EMAIL,
    action: "COMPLAINT_RESOLVED",
    entityType: "complaint",
    entityId: "cmp_admin_1",
    note: "Refund credit approved",
    createdAt: pastDate(300),
  });
  cmpBatch.set(realAdminDb.collection("notifications").doc("notif_cmp_1"), {
    userId: CUSTOMER_UID,
    actorId: ADMIN_UID,
    type: "COMPLAINT_UPDATED",
    title: "Support Ticket RESOLVED",
    body: "Refund credit approved and provider warned.",
    relatedId: "cmp_admin_1",
    readFlag: false,
    createdAt: pastDate(300),
    updatedAt: pastDate(300),
  });
  await assertSucceeds(cmpBatch.commit());

  // Admin approves & marks withdrawal PAID + writes audit_log + notifies provider
  const wdBatch = realAdminDb.batch();
  wdBatch.update(realAdminDb.collection("withdrawals").doc("wd_admin_1"), {
    status: "PAID",
    updatedAt: pastDate(200),
  });
  wdBatch.set(realAdminDb.collection("audit_logs").doc("aud_wd_1"), {
    actorId: ADMIN_UID,
    actorEmail: ADMIN_EMAIL,
    action: "WITHDRAWAL_PAID",
    entityType: "withdrawal",
    entityId: "wd_admin_1",
    note: "Sent via JazzCash",
    createdAt: pastDate(200),
  });
  wdBatch.set(realAdminDb.collection("notifications").doc("notif_wd_1"), {
    userId: PROVIDER_UID,
    actorId: ADMIN_UID,
    type: "WITHDRAWAL_UPDATED",
    title: "Payout PAID",
    body: "PKR 1,950 payout status updated to PAID.",
    relatedId: "wd_admin_1",
    readFlag: false,
    createdAt: pastDate(200),
    updatedAt: pastDate(200),
  });
  await assertSucceeds(wdBatch.commit());

  // Admin can list all complaints, withdrawals, providers, and audit logs
  await assertSucceeds(realAdminDb.collection("complaints").get());
  await assertSucceeds(realAdminDb.collection("withdrawals").get());
  await assertSucceeds(realAdminDb.collection("audit_logs").get());
});

