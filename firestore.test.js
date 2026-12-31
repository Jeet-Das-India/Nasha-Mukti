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

function sampleProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Aarav Sharma",
    email: "aarav@example.com",
    contactPhone: "+919876543210",
    recoveryEmail: "backup@example.com",
    buddyName: "Priya Sharma",
    buddyPhone: "+919811122233",
    stateCode: "Maharashtra",
    languageCode: "hi",
    onboardingCompleted: true,
    tobaccoTypes: ["CIGARETTE", "GUTKA"],
    dailyUnits: 10,
    dailySpendInr: 180,
    yearsUsed: 5,
    triggers: ["CHAI_BREAK", "STRESS"],
    motivation: "For my family and health",
    quitStartMillis: Date.now() - 86400000 * 3,
    longestStreakDays: 3,
    totalResets: 0,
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

test("Unauthenticated user cannot read or write any user profile or subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(sampleProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cravings").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("goals").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("checkins").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("plans").get());
});

test("Owner can create, read, and partially update profile including buddy fields; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(sampleProfile(ALICE_UID, ts)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Partial update buddy info
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      buddyName: "Rohan",
      buddyPhone: "+919900112233",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can CRUD cravings (including edit), goals, checkins (with trigger/note), and trigger plans", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Empty list queries succeed
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("plans").get());

  // Craving create + edit
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cravings").doc("crav_1").set({
      userId: ALICE_UID,
      intensity: 7,
      tobaccoType: "CIGARETTE",
      trigger: "CHAI_BREAK",
      copingAction: "ANULOM_VILOM",
      resisted: true,
      note: "Drank warm water.",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cravings").doc("crav_1").update({
      intensity: 5,
      tobaccoType: "GUTKA",
      trigger: "AFTER_MEAL",
      copingAction: "SAUNF_CHEW",
      resisted: true,
      note: "Updated after chewing saunf.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Daily check-in with optional peakTrigger and note
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checkins").doc("2026-12-30").set({
      userId: ALICE_UID,
      dateKey: "2026-12-30",
      tobaccoFree: true,
      mood: 4,
      energy: 5,
      pranayamaDone: true,
      peakTrigger: "CHAI_BREAK",
      note: "Felt proud today!",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checkins").doc("2026-12-30").update({
      mood: 5,
      peakTrigger: "STRESS",
      note: "Evening walk helped.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // TriggerPlan create, update, cross-user deny, delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_1").set({
      userId: ALICE_UID,
      trigger: "CHAI_BREAK",
      copingAction: "SAUNF_CHEW",
      thenPlan: "Chew roasted saunf & drink warm ginger water.",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_1").update({
      thenPlan: "Sip tulsi kadha and take 5 deep breaths.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_bad").set({
      id: "plan_bad",
      userId: ALICE_UID,
      trigger: "STRESS",
      copingAction: "WALK",
      thenPlan: "Walk outside.",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("plans").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("plans").doc("plan_1").delete());
});
