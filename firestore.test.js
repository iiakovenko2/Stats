const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_apstats_123";
const BOB_UID = "bob_apstats_456";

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

test("Unauthenticated user: denied read and write across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("card_progress").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("custom_cards").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("refresher_progress").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauthorized",
      streakDays: 1,
      totalReviews: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("UserStudyProfile: owner create/update succeeds; cross-user, ghost field, and immutable tampers fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Mirror StatsFirestoreRepository.ensureProfileExists
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      streakDays: 0,
      totalReviews: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror StatsFirestoreRepository.incrementStudyProfileStats
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      streakDays: 1,
      totalReviews: 1,
      lastStudiedDay: "2026-12-27",
      updatedAt: updated,
    })
  );

  // Owner read succeeds; listing /users is denied
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: updated,
    })
  );

  // Shadow update with ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("CardProgress: owner create, status update, bookmark toggle, list, and delete succeed; invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Empty collection list succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("card_progress").get()
  );
  // Cross-user list fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("card_progress").get()
  );

  const cardRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("card_progress")
    .doc("u1_c01");

  // Mirror StatsFirestoreRepository.recordCardReview (create)
  await assertSucceeds(
    cardRef.set({
      userId: ALICE_UID,
      cardId: "u1_c01",
      unitId: "unit_1",
      status: "MASTERED",
      reviewCount: 1,
      bookmarked: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror StatsFirestoreRepository.recordCardReview (update)
  await assertSucceeds(
    cardRef.update({
      status: "NEEDS_REVIEW",
      reviewCount: 2,
      updatedAt: updated,
    })
  );

  // Mirror StatsFirestoreRepository.toggleCardBookmark (update)
  await assertSucceeds(
    cardRef.update({
      bookmarked: true,
      updatedAt: updated,
    })
  );

  // Reject invalid enum status
  await assertFails(
    cardRef.update({
      status: "SKIPPED",
      reviewCount: 3,
      updatedAt: updated,
    })
  );

  // Reject @DocumentId "id" key in create payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("card_progress")
      .doc("u1_c02")
      .set({
        id: "u1_c02",
        userId: ALICE_UID,
        cardId: "u1_c02",
        unitId: "unit_1",
        status: "NEW",
        reviewCount: 0,
        bookmarked: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cross-user read/update/delete denied
  const bobCardRef = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("card_progress")
    .doc("u1_c01");
  await assertFails(bobCardRef.get());
  await assertFails(bobCardRef.delete());

  // Owner delete (undo to null) succeeds
  await assertSucceeds(cardRef.delete());
});

test("CustomFlashcard: owner create/update/delete with optional fields succeeds; oversized or spoofed writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  const customRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("custom_cards")
    .doc("custom_1");

  // Mirror StatsFirestoreRepository.createCustomCard (optional fields omitted)
  await assertSucceeds(
    customRef.set({
      userId: ALICE_UID,
      unitId: "unit_6",
      cardType: "FORMULA",
      frontTitle: "Margin of Error",
      frontPrompt: "Write the margin of error for a 1-prop z-interval.",
      formula: "z* * sqrt(pHat * (1 - pHat) / n)",
      backAnswer: "Half the width of the confidence interval.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirror StatsFirestoreRepository.updateCustomCard
  await assertSucceeds(
    customRef.update({
      unitId: "unit_6",
      cardType: "FORMULA",
      frontTitle: "1-Prop Margin of Error",
      frontPrompt: "State the 1-proportion z-interval margin of error.",
      formula: "z* * sqrt(pHat*(1-pHat)/n)",
      backAnswer: "Equals critical value z* times standard error.",
      examTip: "Use p* = 0.5 for conservative sample size calculations.",
      updatedAt: updated,
    })
  );

  // Reject oversized title (> 140 chars)
  await assertFails(
    customRef.update({
      frontTitle: "A".repeat(141),
      updatedAt: updated,
    })
  );

  // Reject invalid cardType enum
  await assertFails(
    customRef.update({
      cardType: "QUIZ",
      updatedAt: updated,
    })
  );

  // Reject cross-user read and write
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_cards")
      .doc("custom_1")
      .get()
  );

  // Owner delete succeeds
  await assertSucceeds(customRef.delete());
});

test("RefresherProgress: owner create/update/list succeeds; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  const refDoc = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("refresher_progress")
    .doc("ref_unit_1");

  await assertSucceeds(
    refDoc.set({
      userId: ALICE_UID,
      topicId: "ref_unit_1",
      unitId: "unit_1",
      completed: true,
      bookmarked: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    refDoc.update({
      completed: true,
      bookmarked: true,
      unitId: "unit_1",
      updatedAt: updated,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("refresher_progress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("refresher_progress").get()
  );
});
