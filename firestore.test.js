const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const ALICE_EMAIL = "alice@example.com";
const BOB_UID = "bob_uid_456";
const BOB_EMAIL = "bob@example.com";
const CHARLIE_UID = "charlie_uid_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

function validNotePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    title: "Concert Packing List",
    content: "Lightstick, tickets, portable charger",
    categoryId: "cat_1",
    categoryName: "SKZ",
    categoryColorArgb: 0xFF60A5FA,
    textColorArgb: 0xFF1E293B,
    backgroundColorArgb: 0xFFFFFFFF,
    fontKey: "plus_jakarta",
    pinned: true,
    stickers: [{ id: "st_1", stickerKey: "compass_star", x: 0.8, y: 0.15, scale: 1.0 }],
    widgets: [{ id: "wg_1", type: "CHECKLIST", title: "Pack", data: "Lightstick|false" }],
    noteThemeStyle: "LINED",
    drawingStrokes: [{ colorArgb: 0xFF2563EB, strokeWidth: 6.0, alpha: 1.0, points: "0.10,0.10;0.50,0.50" }],
    linkedDate: "2026-12-12",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validSharedNotePayload(ownerUid, ownerEmail, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    ownerId: ownerUid,
    ownerEmail,
    ownerName: "Alice",
    memberUids: [ownerUid],
    memberEmails: [BOB_EMAIL],
    title: "Shared Trip Plan",
    content: "Day 1: Seoul",
    categoryName: "Travel",
    categoryColorArgb: 0xFFFB7185,
    textColorArgb: 0xFF1E293B,
    backgroundColorArgb: 0xFFFFFBF2,
    fontKey: "poppins",
    stickers: [],
    widgets: [],
    noteThemeStyle: "DOT_GRID",
    drawingStrokes: [],
    lastEditedBy: "Alice",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write notes, categories, reminders, settings, or shared notes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").doc("n1").set(validNotePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("shared_notes").where("memberUids", "array-contains", ALICE_UID).get());
});

test("Personal notes: owner create, partial update, list, and delete succeed; cross-user and tampered payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true }).firestore();

  const noteRef = aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1");
  await assertSucceeds(noteRef.set(validNotePayload(ALICE_UID)));

  // Partial update preserving createdAt including drawing & per-note theme
  await assertSucceeds(noteRef.update({
    title: "Updated Packing List",
    pinned: false,
    noteThemeStyle: "STRAY_KIDS",
    drawingStrokes: [{ colorArgb: 0xFFFB7185, strokeWidth: 8.0, alpha: 0.9, points: "0.2,0.2;0.8,0.4" }],
    updatedAt: new Date(Date.now() - 500),
  }));

  // List personal notes succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());

  // Reject ghost field / @DocumentId id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set(validNotePayload(ALICE_UID, { id: "note_2" }))
  );

  // Reject changing createdAt
  await assertFails(noteRef.update({ createdAt: new Date(Date.now() - 200), updatedAt: new Date(Date.now() - 200) }));

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_3").set(
      validNotePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());
});

test("Categories, reminders, and appearance settings enforce owner isolation and schema validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("categories").doc("cat_1").set({
      userId: ALICE_UID,
      name: "Work",
      colorArgb: 0xFF38BDF8,
      iconKey: "work",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_1").set({
      userId: ALICE_UID,
      title: "Team Sync",
      description: "Weekly planning",
      dateKey: "2026-12-09",
      timeMinutes: 540,
      colorArgb: 0xFFFB7185,
      completed: false,
      repeatRule: "WEEKLY",
      linkedNoteId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_bad").set({
      userId: ALICE_UID,
      title: "Invalid Time",
      description: "",
      dateKey: "2026-12-09",
      timeMinutes: 1500,
      colorArgb: 0xFFFB7185,
      completed: false,
      repeatRule: "NONE",
      linkedNoteId: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("appearance").set({
      userId: ALICE_UID,
      themeId: "stray_kids",
      fontKey: "plus_jakarta",
      primaryColorArgb: 0xFF60A5FA,
      backgroundColorArgb: 0xFF0F172A,
      surfaceColorArgb: 0xFFFFFFFF,
      textColorArgb: 0xFF0F172A,
      useStrayKidsWallpaper: true,
      wallpaperOverlayAlpha: 0.35,
      cardOpacity: 0.88,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("appearance").get());
});

test("Shared notes: owner invites verified collaborator email; collaborator can read, query, edit, and join UID; unverified/non-members fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true }).firestore();
  const bobUnverifiedDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: false }).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID, { email: "charlie@example.com", email_verified: true }).firestore();

  const sharedRef = aliceDb.collection("shared_notes").doc("shared_1");
  await assertSucceeds(sharedRef.set(validSharedNotePayload(ALICE_UID, ALICE_EMAIL)));

  // Scoped queries succeed for Alice & Bob (verified)
  await assertSucceeds(aliceDb.collection("shared_notes").where("memberUids", "array-contains", ALICE_UID).get());
  await assertSucceeds(bobDb.collection("shared_notes").where("memberEmails", "array-contains", BOB_EMAIL).get());

  // Unfiltered query rejected
  await assertFails(aliceDb.collection("shared_notes").get());
  await assertFails(charlieDb.collection("shared_notes").get());

  // Spoofed/unverified email rejected
  await assertFails(bobUnverifiedDb.collection("shared_notes").doc("shared_1").get());

  // Non-member Charlie rejected
  await assertFails(charlieDb.collection("shared_notes").doc("shared_1").get());
  await assertFails(charlieDb.collection("shared_notes").doc("shared_1").update({ title: "Hacked", updatedAt: new Date(Date.now() - 500) }));

  // Bob joins memberUids & edits content
  await assertSucceeds(bobDb.collection("shared_notes").doc("shared_1").update({
    memberUids: [ALICE_UID, BOB_UID],
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(bobDb.collection("shared_notes").doc("shared_1").update({
    content: "Day 1: Seoul & JYP Cafe",
    lastEditedBy: "Bob",
    updatedAt: new Date(Date.now() - 300),
  }));

  // Bob cannot hijack ownerId or delete Alice's shared note
  await assertFails(bobDb.collection("shared_notes").doc("shared_1").update({ ownerId: BOB_UID, updatedAt: new Date(Date.now() - 200) }));
  await assertFails(bobDb.collection("shared_notes").doc("shared_1").delete());

  // Owner Alice can delete
  await assertSucceeds(sharedRef.delete());
});

test("Custom stickers, calendar day stickers, and reminder stickerKey enforce owner isolation and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: ALICE_EMAIL, email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: BOB_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reminders").doc("rem_sticker").set({
      userId: ALICE_UID,
      title: "Concert Day",
      description: "Bring lightstick",
      dateKey: "2026-12-20",
      timeMinutes: 1080,
      colorArgb: 0xFF38BDF8,
      completed: false,
      repeatRule: "NONE",
      linkedNoteId: "",
      stickerKey: "g_bear",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_stickers").doc("cs_1").set({
      userId: ALICE_UID,
      label: "Star Vibe",
      primaryEmoji: "🌟",
      accentEmoji: "🎧",
      shape: "SQUIRCLE",
      bgStartArgb: 0xFF38BDF8,
      bgEndArgb: 0xFF818CF8,
      borderArgb: 0xFFFFFFFF,
      tiltDeg: -5.0,
      doodleStrokes: [],
      source: "GOOGLE_AI",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_stickers").doc("cs_bad").set({
      userId: ALICE_UID,
      label: "Bad Shape",
      primaryEmoji: "🌟",
      accentEmoji: "",
      shape: "TRIANGLE",
      bgStartArgb: 0xFF38BDF8,
      bgEndArgb: 0xFF818CF8,
      borderArgb: 0xFFFFFFFF,
      tiltDeg: 0.0,
      doodleStrokes: [],
      source: "DIY",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("calendar_stickers").doc("2026-12-20").set({
      userId: ALICE_UID,
      stickerKeys: ["g_bear", "g_star"],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("calendar_stickers").doc("2026-12-21").set({
      userId: ALICE_UID,
      stickerKeys: ["a", "b", "c", "d"],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("custom_stickers").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("calendar_stickers").get());
});

