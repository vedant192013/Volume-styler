const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_volumeos_123";
const BOB_UID = "bob_volumeos_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validThemeConfig() {
  return {
    backgroundOpacity: 78,
    blurIntensity: 65,
    backgroundColorHex: "#121826",
    gradientStartHex: "#121826",
    gradientEndHex: "#1E293B",
    useGradient: true,
    backgroundBrightness: 100,
    backgroundSaturation: 100,
    glassTransparency: 60,
    borderOpacity: 85,
    borderThicknessDp: 2,
    borderColorHex: "#00E5FF",
    rgbGlowOpacity: 90,
    sliderTrackOpacity: 35,
    sliderFillOpacity: 100,
    iconOpacity: 100,
    shadowIntensity: 55,
    sliderThicknessDp: 28,
    sliderShape: "PILL",
    sliderFillHex: "#00E5FF",
    sliderTrackHex: "#2A3448",
    iconColorHex: "#FFFFFF",
    textColorHex: "#F8FAFC",
    fontStyle: "SPACE_GROTESK",
    animationStyle: "SPRING",
    hapticEnabled: true,
    rgbEnabled: true,
    rgbMode: "RAINBOW",
    rgbBrightness: 90,
    rgbSpeed: 10,
    rgbPrimaryHex: "#00E5FF",
    rgbSecondaryHex: "#7C4DFF",
    panelOrientation: "VERTICAL",
    panelShape: "ROUNDED",
    panelPosition: "RIGHT",
    panelSize: "STANDARD",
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

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("community_themes").where("visibility", "==", "PUBLIC").get());
  await assertFails(
    unauthDb.collection("community_themes").doc("theme_1").set({
      creatorId: ALICE_UID,
      creatorUsername: "Alice",
      themeName: "Hack Theme",
      description: "Test",
      category: "RGB",
      stylePreset: "RGB_EDGE",
      visibility: "PUBLIC",
      config: validThemeConfig(),
      downloads: 0,
      likes: 0,
      ratingSum: 0,
      ratingCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner create/update/read succeeds; cross-user PII read/write fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceAudio",
      email: "alice@example.com",
      photoUrl: "https://example.com/a.png",
      bio: "ColorOS volume enthusiast",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "AlicePro",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ username: "Hijack" }));

  // Public profile can be read by others without exposing email PII
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AlicePro",
      bio: "ColorOS volume enthusiast",
      publicVisible: true,
      publishedCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(bobDb.collection("public_profiles").doc(ALICE_UID).get());
  await assertSucceeds(bobDb.collection("public_profiles").where("publicVisible", "==", true).get());
  await assertFails(bobDb.collection("public_profiles").doc(ALICE_UID).update({ username: "Hijack" }));
});

test("Personal themes subcollection: owner CRUD succeeds, cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("themes").doc("draft_1").set({
      userId: ALICE_UID,
      themeName: "Midnight Cyber",
      description: "Custom neon slider",
      category: "RGB",
      folder: "DRAFT",
      stylePreset: "RGB_EDGE",
      config: validThemeConfig(),
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("themes").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("themes").doc("draft_1").update({
      themeName: "Midnight Cyber v2",
      folder: "SAVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("themes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("themes").doc("draft_1").delete());
});

test("Community themes: publish, filtered public list, engagement increment, owner-only edit/delete, and report", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Alice publishes theme (must start with 0 counters)
  await assertSucceeds(
    aliceDb.collection("community_themes").doc("pub_1").set({
      creatorId: ALICE_UID,
      creatorUsername: "AlicePro",
      themeName: "Android 17 Neon Glass",
      description: "Expressive transparent edge glow",
      category: "ANDROID",
      stylePreset: "ANDROID_17_EXPRESSIVE",
      visibility: "PUBLIC",
      config: validThemeConfig(),
      downloads: 0,
      likes: 0,
      ratingSum: 0,
      ratingCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject inflated counters on create
  await assertFails(
    aliceDb.collection("community_themes").doc("pub_fake").set({
      creatorId: ALICE_UID,
      creatorUsername: "AlicePro",
      themeName: "Inflated",
      description: "Fake counts",
      category: "RGB",
      stylePreset: "RGB_EDGE",
      visibility: "PUBLIC",
      config: validThemeConfig(),
      downloads: 9999,
      likes: 0,
      ratingSum: 0,
      ratingCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query succeeds, unfiltered query fails
  await assertSucceeds(
    bobDb.collection("community_themes").where("visibility", "==", "PUBLIC").get()
  );
  await assertFails(bobDb.collection("community_themes").get());

  // Bob can increment downloads by +1 and like by +1
  await assertSucceeds(
    bobDb.collection("community_themes").doc("pub_1").update({
      downloads: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    bobDb.collection("community_themes").doc("pub_1").collection("likes").doc(BOB_UID).set({
      userId: BOB_UID,
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Bob CANNOT edit Alice's theme name or delete it
  await assertFails(
    bobDb.collection("community_themes").doc("pub_1").update({
      themeName: "Stolen Theme",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("community_themes").doc("pub_1").delete());

  // Bob CAN submit a report referencing an existing theme
  await assertSucceeds(
    bobDb.collection("reports").doc("rep_1").set({
      reporterId: BOB_UID,
      themeId: "pub_1",
      reason: "Misleading title",
      status: "OPEN",
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Alice CAN delete her own theme
  await assertSucceeds(aliceDb.collection("community_themes").doc("pub_1").delete());
});
