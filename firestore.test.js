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

function validCreatePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Gemini Story Studio",
    url: "https://aistudio.google.com/apps/story-studio",
    category: "CREATIVE",
    launchMode: "CUSTOM_TAB",
    iconKey: "SPARK",
    colorKey: "INDIGO",
    notes: "Interactive fiction helper built in AI Studio",
    pwaSupported: true,
    pinned: true,
    launchCount: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user cannot read, list, or write apps", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("apps").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("apps")
      .doc("app_1")
      .set(validCreatePayload(ALICE_UID))
  );
});

test("Authenticated owner can create, list, edit, toggle pin, record launch, and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const appsCol = aliceDb.collection("users").doc(ALICE_UID).collection("apps");
  const docRef = appsCol.doc("app_1");

  // Create (no @DocumentId `id` field)
  await assertSucceeds(docRef.set(validCreatePayload(ALICE_UID)));

  // List subcollection (matches repository query)
  await assertSucceeds(appsCol.get());

  // Action 1: Edit details
  await assertSucceeds(
    docRef.update({
      name: "Story Studio v2",
      url: "https://aistudio.google.com/apps/story-studio-v2",
      category: "ASSISTANTS",
      launchMode: "EXTERNAL_BROWSER",
      iconKey: "CODE",
      colorKey: "TEAL",
      notes: "Updated notes",
      pwaSupported: true,
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Toggle pin
  await assertSucceeds(
    docRef.update({
      pinned: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action 3: Record launch
  await assertSucceeds(
    docRef.update({
      launchCount: 1,
      lastLaunchedAt: new Date(Date.now() - 400),
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Delete
  await assertSucceeds(docRef.delete());
});

test("Rejects cross-user reads, writes, and deletes", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("apps")
      .doc("bob_app")
      .set(validCreatePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDoc = aliceDb.collection("users").doc(BOB_UID).collection("apps").doc("bob_app");
  await assertFails(bobDoc.get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("apps").get());
  await assertFails(bobDoc.update({ pinned: false, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDoc.delete());
});

test("Rejects ghost fields, @DocumentId id field, invalid URLs, future timestamps, and immutable field tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const appsCol = aliceDb.collection("users").doc(ALICE_UID).collection("apps");

  // Extra @DocumentId 'id' key rejected
  await assertFails(
    appsCol.doc("app_bad_id").set(validCreatePayload(ALICE_UID, { id: "app_bad_id" }))
  );

  // Ghost field rejected
  await assertFails(
    appsCol.doc("app_ghost").set(validCreatePayload(ALICE_UID, { isAdmin: true }))
  );

  // Invalid URL scheme rejected
  await assertFails(
    appsCol.doc("app_bad_url").set(validCreatePayload(ALICE_UID, { url: "javascript:alert(1)" }))
  );

  // Future timestamp rejected
  await assertFails(
    appsCol
      .doc("app_future")
      .set(validCreatePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Valid create, then immutable createdAt tamper rejected
  await assertSucceeds(appsCol.doc("app_valid").set(validCreatePayload(ALICE_UID)));
  await assertFails(
    appsCol.doc("app_valid").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  // Decrementing launchCount rejected
  await assertSucceeds(
    appsCol.doc("app_valid").update({
      launchCount: 2,
      lastLaunchedAt: new Date(Date.now() - 300),
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    appsCol.doc("app_valid").update({
      launchCount: 1,
      lastLaunchedAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
