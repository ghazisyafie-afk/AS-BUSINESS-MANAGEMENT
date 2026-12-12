const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user: denied across bm_sales, bm_purchases, and legacy collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bm_sales").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bm_purchases").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_sales")
      .doc("2026-12-12")
      .set({
        userId: ALICE_UID,
        date: "2026-12-12",
        amount: 120.0,
        createdAt: past,
        updatedAt: past,
      })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sales").get()
  );
});

test("Authenticated owner: valid bm_sales and bm_purchases CRUD with docId == date succeeds", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const nowish = new Date(Date.now() - 1000);

  // Create sale for 2026-12-12
  await assertSucceeds(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_sales")
      .doc("2026-12-12")
      .set({
        userId: ALICE_UID,
        date: "2026-12-12",
        amount: 250.5,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Update amount on same date (createdAt and date preserved)
  await assertSucceeds(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_sales")
      .doc("2026-12-12")
      .update({
        amount: 300.0,
        updatedAt: nowish,
      })
  );

  // Create purchase for leap day 2024-02-29 (backdated valid leap year)
  await assertSucceeds(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_purchases")
      .doc("2024-02-29")
      .set({
        userId: ALICE_UID,
        date: "2024-02-29",
        amount: 95.0,
        createdAt: past,
        updatedAt: past,
      })
  );

  // List queries succeed for owner
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("bm_sales").get()
  );
  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("bm_purchases").get()
  );

  // Delete succeeds for owner
  await assertSucceeds(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_purchases")
      .doc("2024-02-29")
      .delete()
  );
});

test("Calendar date validation and one-record-per-day invariants are enforced", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Invalid calendar dates (right format, impossible calendar day)
  const invalidDates = [
    "2026-02-30",
    "2025-02-29", // non-leap year
    "1900-02-29", // century non-leap year
    "2026-04-31", // April has 30 days
    "2026-13-01",
    "2026-01-00",
    "2026-12-3", // wrong padding
  ];

  for (const badDate of invalidDates) {
    await assertFails(
      db
        .collection("users")
        .doc(ALICE_UID)
        .collection("bm_sales")
        .doc(badDate)
        .set({
          userId: ALICE_UID,
          date: badDate,
          amount: 50.0,
          createdAt: past,
          updatedAt: past,
        })
    );
  }

  // docId mismatch with date field rejected
  await assertFails(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_sales")
      .doc("2026-12-10")
      .set({
        userId: ALICE_UID,
        date: "2026-12-11",
        amount: 50.0,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Non-positive amount rejected
  await assertFails(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_purchases")
      .doc("2026-12-10")
      .set({
        userId: ALICE_UID,
        date: "2026-12-10",
        amount: 0.0,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Ghost `id` field rejected
  await assertFails(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_sales")
      .doc("2026-12-10")
      .set({
        id: "2026-12-10",
        userId: ALICE_UID,
        date: "2026-12-10",
        amount: 50.0,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Attempt to overwrite existing record via create-like set() changing createdAt is rejected
  await assertSucceeds(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_sales")
      .doc("2026-12-09")
      .set({
        userId: ALICE_UID,
        date: "2026-12-09",
        amount: 100.0,
        createdAt: past,
        updatedAt: past,
      })
  );
  await assertFails(
    db
      .collection("users")
      .doc(ALICE_UID)
      .collection("bm_sales")
      .doc("2026-12-09")
      .set({
        userId: ALICE_UID,
        date: "2026-12-09",
        amount: 200.0,
        createdAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );
});

test("Cross-user access on bm_sales and bm_purchases is rejected", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const bobDb = ctx.firestore();
    const past = new Date(Date.now() - 5000);
    await bobDb
      .collection("users")
      .doc(BOB_UID)
      .collection("bm_sales")
      .doc("2026-12-12")
      .set({
        userId: BOB_UID,
        date: "2026-12-12",
        amount: 180.0,
        createdAt: past,
        updatedAt: past,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("bm_sales").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("bm_sales")
      .doc("2026-12-12")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("bm_sales")
      .doc("2026-12-12")
      .update({ amount: 999.0, updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("bm_sales")
      .doc("2026-12-12")
      .delete()
  );
});
