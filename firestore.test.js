const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_A_UID = "customer_alice_01";
const CUSTOMER_B_UID = "customer_bob_02";
const ADMIN_UID = "owner_shanim_03";
const ADMIN_EMAIL = "muhammedashrafkc982@gmail.com";
const ADMIN_EMAIL_2 = "muhammedashrafkc515@gmail.com";
const ADMIN_EMAIL_3 = "muhammedshanim60@gmail.com";
const OLD_EMAIL = "muhammedshanimkc10@gmail.com";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminDb() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied across all shared collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("services").get());
  await assertFails(unauthDb.collection("banners").get());
  await assertFails(unauthDb.collection("bookings").get());
  await assertFails(unauthDb.collection("reviews").get());
  await assertFails(
    unauthDb.collection("services").doc("svc_1").set({
      ownerUid: "x",
      title: "Gas Repair",
      category: "GAS",
      duration: "45 min",
      details: "Full burner nozzle cleaning.",
      photoPreset: "gas_stove",
      active: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Shared services and banners: Admin writes, all signed-in devices read live", async () => {
  const adm = adminDb();
  const custA = testEnv.authenticatedContext(CUSTOMER_A_UID).firestore();
  const custB = testEnv.authenticatedContext(CUSTOMER_B_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    adm.collection("services").doc("svc_gas").set({
      ownerUid: ADMIN_UID,
      title: "Gas Stove Repair",
      category: "GAS",
      duration: "45 min",
      details: "Burner cleaning and leak check.",
      photoPreset: "gas_stove",
      photoPresets: ["gas_stove", "appliance"],
      photoUris: [],
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Max 6 photos enforced
  await assertFails(
    adm.collection("services").doc("svc_gas").update({
      photoPresets: ["a", "b", "c", "d", "e", "f", "g"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    adm.collection("banners").doc("bn_1").set({
      ownerUid: ADMIN_UID,
      title: "Fast Repair",
      imagePreset: "gas_stove",
      sortOrder: 0,
      active: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Both phones see the exact same live catalog and banners
  await assertSucceeds(custA.collection("services").get());
  await assertSucceeds(custB.collection("services").get());
  await assertSucceeds(custA.collection("banners").get());
  await assertSucceeds(custB.collection("banners").get());

  // Customers cannot edit or delete services or banners
  await assertFails(
    custA.collection("services").doc("svc_gas").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(custB.collection("banners").doc("bn_1").delete());

  // All 3 allowed verified admin emails can manage shared catalog
  for (const [idx, email] of [ADMIN_EMAIL, ADMIN_EMAIL_2, ADMIN_EMAIL_3].entries()) {
    const db = testEnv.authenticatedContext(`admin_${idx}`, { email, email_verified: true }).firestore();
    await assertSucceeds(db.collection("services").doc("svc_gas").update({
      title: `Gas Repair ${idx}`,
      updatedAt: new Date(Date.now() - 500),
    }));
  }

  // Unlisted email (including old removed admin email) is blocked
  const oldDb = testEnv.authenticatedContext("old_admin", {
    email: OLD_EMAIL,
    email_verified: true,
  }).firestore();
  await assertFails(oldDb.collection("services").doc("svc_gas").delete());

  // Unverified spoof email cannot write services
  const spoofDb = testEnv.authenticatedContext("spoof", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofDb.collection("services").doc("svc_gas").delete());
});

test("Shared bookings: customers create and read own only; Admin sees and manages all", async () => {
  const adm = adminDb();
  const custA = testEnv.authenticatedContext(CUSTOMER_A_UID).firestore();
  const custB = testEnv.authenticatedContext(CUSTOMER_B_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Customer cannot create pre-completed booking
  await assertFails(
    custA.collection("bookings").doc("bk_bad").set({
      ownerUid: CUSTOMER_A_UID,
      customerName: "Alice",
      customerPhone: "9847000001",
      address: "Main Road, Areekode",
      serviceTitle: "Gas Repair",
      preferredSlot: "Today",
      status: "COMPLETED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Customer A creates a PENDING booking
  await assertSucceeds(
    custA.collection("bookings").doc("bk_a1").set({
      ownerUid: CUSTOMER_A_UID,
      customerName: "Alice",
      customerPhone: "9847000001",
      address: "Main Road, Areekode",
      serviceTitle: "Gas Repair",
      preferredSlot: "Today",
      status: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Customer A queries own bookings -> allowed
  await assertSucceeds(custA.collection("bookings").where("ownerUid", "==", CUSTOMER_A_UID).get());
  // Customer B cannot read Customer A's booking or list all bookings
  await assertFails(custB.collection("bookings").doc("bk_a1").get());
  await assertFails(custB.collection("bookings").get());

  // Admin can list all bookings and update status to IN_PROGRESS / COMPLETED
  await assertSucceeds(adm.collection("bookings").get());
  await assertSucceeds(
    adm.collection("bookings").doc("bk_a1").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Customer A cannot reopen a completed booking
  await assertFails(
    custA.collection("bookings").doc("bk_a1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Shared reviews: customers submit PENDING and read APPROVED; Admin moderates all", async () => {
  const adm = adminDb();
  const custA = testEnv.authenticatedContext(CUSTOMER_A_UID).firestore();
  const custB = testEnv.authenticatedContext(CUSTOMER_B_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Cannot self-approve on create
  await assertFails(
    custA.collection("reviews").doc("rv_spoof").set({
      ownerUid: CUSTOMER_A_UID,
      serviceTitle: "Gas Repair",
      customerName: "Alice",
      rating: 5,
      comment: "Self approved fake review",
      moderationStatus: "APPROVED",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    custA.collection("reviews").doc("rv_1").set({
      ownerUid: CUSTOMER_A_UID,
      serviceTitle: "Gas Repair",
      customerName: "Alice",
      rating: 5,
      comment: "Fast and neat service!",
      moderationStatus: "PENDING",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Customer B cannot read PENDING review directly
  await assertFails(custB.collection("reviews").doc("rv_1").get());
  // Customer B queries APPROVED reviews -> allowed
  await assertSucceeds(custB.collection("reviews").where("moderationStatus", "==", "APPROVED").get());

  // Customer cannot approve own review
  await assertFails(
    custA.collection("reviews").doc("rv_1").update({
      moderationStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin approves review -> Customer B can now read it live
  await assertSucceeds(
    adm.collection("reviews").doc("rv_1").update({
      moderationStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(custB.collection("reviews").doc("rv_1").get());
});

test("Clients cannot self-escalate into /admins collection", async () => {
  const custA = testEnv.authenticatedContext(CUSTOMER_A_UID).firestore();
  await assertFails(custA.collection("admins").doc(CUSTOMER_A_UID).set({ role: "admin" }));
});

test("FCM tokens remain isolated per owner", async () => {
  const custA = testEnv.authenticatedContext(CUSTOMER_A_UID).firestore();
  const custB = testEnv.authenticatedContext(CUSTOMER_B_UID).firestore();
  const nowPast = new Date(Date.now() - 2000);
  const tokRef = custA.collection("users").doc(CUSTOMER_A_UID).collection("fcmTokens").doc("tok_abc123");

  await assertSucceeds(
    tokRef.set({
      ownerUid: CUSTOMER_A_UID,
      token: "sample_fcm_token_value_1234567890",
      platform: "android",
      updatedAt: nowPast,
    })
  );
  await assertFails(custB.collection("users").doc(CUSTOMER_A_UID).collection("fcmTokens").get());
});
