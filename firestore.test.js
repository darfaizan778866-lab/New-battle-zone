const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_gamer_01";
const BOB_UID = "bob_gamer_02";
const ADMIN_UID = "owner_admin_01";
const ADMIN_EMAIL = "darfaizan778866@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validCafeConfig(ts = pastDate()) {
  return {
    cafeName: "Battlezone9t",
    ps5HourlyRate: 120,
    pcHourlyRate: 100,
    g29HourlyRate: 150,
    vrHourlyRate: 200,
    tekkenPackPrice: 10,
    tekkenCoinsPerPack: 4,
    boardGamePrice: 20,
    upiId: "battlezone9t@okaxis",
    upiPayeeName: "Battlezone9t Gaming Cafe",
    googleMapsReviewUrl: "https://g.page/r/battlezone9t/review",
    cafeMenuEnabled: false,
    ownerPin: "9009",
    updatedAt: ts,
  };
}

function validStation(ts = pastDate()) {
  return {
    stationCode: "PS5-1",
    name: "PlayStation 5 • Bay 1",
    category: "PS5",
    status: "AVAILABLE",
    activeListing: true,
    currentBookingId: "",
    currentPlayerAlias: "",
    sessionEndEpochMs: 0,
    sortOrder: 1,
    updatedAt: ts,
  };
}

function validBooking(uid, ts = pastDate()) {
  return {
    userId: uid,
    customerName: "Alice Gamer",
    customerEmail: "alice@gmail.com",
    stationId: "ps5_1",
    stationLabel: "PS5-1 (PS5)",
    category: "PS5",
    slotDate: "2026-12-07",
    slotTimeLabel: "05:00 PM • 1h",
    durationHours: 1,
    quantity: 1,
    totalAmountInr: 120,
    paymentMethod: "GPAY",
    paymentStatus: "PENDING_PAYMENT",
    utrReference: "",
    bookingStatus: "PENDING",
    sessionStartEpochMs: 0,
    sessionEndEpochMs: 0,
    notes: "2 controllers",
    reviewPromptShown: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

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

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("cafe_config").doc("main").get());
  await assertFails(unauth.collection("stations").where("activeListing", "==", true).get());
  await assertFails(unauth.collection("bookings").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("activity_logs").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
});

test("User profiles enforce owner PII isolation and immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@gmail.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Update displayName allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      updatedAt: pastDate(1000),
    })
  );

  // Ghost field / role escalation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user PII read rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("CafeConfig & Stations: Admin write, verified email spoofing guard, customer filtered query", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Spoofed unverified email cannot write config
  await assertFails(
    spoofedAdminDb.collection("cafe_config").doc("main").set(validCafeConfig())
  );

  // Verified admin creates cafe_config/main & ps5_1 station
  await assertSucceeds(
    adminDb.collection("cafe_config").doc("main").set(validCafeConfig())
  );
  await assertSucceeds(
    adminDb.collection("stations").doc("ps5_1").set(validStation())
  );

  // Customer can get cafe_config/main, cannot list cafe_config, cannot modify
  await assertSucceeds(aliceDb.collection("cafe_config").doc("main").get());
  await assertFails(aliceDb.collection("cafe_config").get());
  await assertFails(
    aliceDb.collection("cafe_config").doc("main").update({ ps5HourlyRate: 10, updatedAt: pastDate(1000) })
  );

  // Customer matches Kotlin query .whereEqualTo("activeListing", true)
  await assertSucceeds(
    aliceDb.collection("stations").where("activeListing", "==", true).get()
  );
  // Customer unfiltered list query fails
  await assertFails(aliceDb.collection("stations").get());
  // Customer cannot mutate station
  await assertFails(
    aliceDb.collection("stations").doc("ps5_1").update({ status: "OCCUPIED", updatedAt: pastDate(1000) })
  );
});

test("Bookings: Customer Kotlin create, UTR submit, PII isolation, Admin approval, Terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const createdTs = pastDate(15000);
  // 1. Valid customer create
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_001").set(validBooking(ALICE_UID, createdTs))
  );

  // 2. Rejects @DocumentId 'id' in payload & self-approval & future timestamp
  await assertFails(
    aliceDb.collection("bookings").doc("bk_bad_id").set({
      ...validBooking(ALICE_UID, createdTs),
      id: "bk_bad_id",
    })
  );
  await assertFails(
    aliceDb.collection("bookings").doc("bk_self_approve").set({
      ...validBooking(ALICE_UID, createdTs),
      paymentStatus: "APPROVED",
    })
  );
  await assertFails(
    aliceDb.collection("bookings").doc("bk_future").set(
      validBooking(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // 3. Customer submits UTR reference (matches submitUtrPayment)
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_001").update({
      paymentMethod: "GPAY",
      utrReference: "434198765432",
      paymentStatus: "PENDING_VERIFICATION",
      updatedAt: pastDate(4000),
    })
  );

  // 4. Customer query alignment & cross-user isolation
  await assertSucceeds(
    aliceDb.collection("bookings").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("bookings").get());
  await assertFails(bobDb.collection("bookings").doc("bk_001").get());

  // 5. Admin lists all bookings, approves, and completes session
  await assertSucceeds(adminDb.collection("bookings").get());
  await assertSucceeds(
    adminDb.collection("bookings").doc("bk_001").update({
      paymentStatus: "APPROVED",
      bookingStatus: "ACTIVE",
      sessionStartEpochMs: Date.now() - 3000,
      sessionEndEpochMs: Date.now() + 3600000,
      updatedAt: pastDate(2000),
    })
  );
  await assertSucceeds(
    adminDb.collection("bookings").doc("bk_001").update({
      paymentStatus: "APPROVED",
      bookingStatus: "COMPLETED",
      sessionEndEpochMs: Date.now(),
      updatedAt: pastDate(1000),
    })
  );

  // 6. Terminal state lock: customer cannot mutate bookingStatus or utr after COMPLETED
  await assertFails(
    aliceDb.collection("bookings").doc("bk_001").update({
      bookingStatus: "CANCELLED",
      updatedAt: pastDate(500),
    })
  );
  // Customer CAN acknowledge Google review prompt once
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_001").update({
      reviewPromptShown: true,
      updatedAt: pastDate(500),
    })
  );
});

test("ActivityLogs: Admin-only walk-in Tekken 3 & Board Game ledger", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const logPayload = {
    loggedByUid: ADMIN_UID,
    category: "ARCADE",
    itemTitle: "Tekken 3 (4 Coins)",
    units: 4,
    amountInr: 10,
    paymentMethod: "CASH",
    note: "1 pack sold at counter",
    createdAt: pastDate(2000),
  };

  await assertFails(aliceDb.collection("activity_logs").doc("log_1").set({ ...logPayload, loggedByUid: ALICE_UID }));
  await assertFails(aliceDb.collection("activity_logs").get());

  await assertSucceeds(adminDb.collection("activity_logs").doc("log_1").set(logPayload));
  await assertSucceeds(adminDb.collection("activity_logs").get());
  await assertSucceeds(adminDb.collection("activity_logs").doc("log_1").delete());
});
