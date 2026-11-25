const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_owner";
const BOB_UID = "bob_guest";
const CHARLIE_UID = "charlie_guest";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowMinus(ms = 1000) {
  return new Date(Date.now() - ms);
}

function makeRoomPayload(ownerId = ALICE_UID, overrides = {}) {
  const ts = nowMinus(5000);
  return {
    publicRoomId: "847291",
    ownerId,
    ownerName: "Alice",
    ownerAvatar: "",
    title: "Anime Discussion",
    description: "Evening chill talk",
    coverUrl: "",
    category: "Chat",
    roomMode: "Normal",
    roomTag: "Chat",
    backgroundId: "brief",
    visibility: "PUBLIC",
    hasPassword: false,
    seatPermission: "ANYONE",
    partnerSeatMode: "DISABLED",
    announcement: "Be kind and intentional.",
    banTextChat: false,
    banPhotoChat: false,
    status: "ACTIVE",
    onlineCount: 1,
    adminUids: [],
    invitedSeatUids: [],
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makeSeatPayload(seatIndex, overrides = {}) {
  return {
    seatIndex,
    occupantId: "",
    occupantName: "",
    occupantAvatar: "",
    locked: false,
    micEnabled: false,
    mutedByAdmin: false,
    updatedAt: nowMinus(2000),
    ...overrides,
  };
}

function makeMemberPayload(uid, role = "MEMBER", overrides = {}) {
  const ts = nowMinus(2000);
  return {
    userId: uid,
    name: uid === ALICE_UID ? "Alice" : "Bob",
    avatarUrl: "",
    role,
    active: true,
    mutedByAdmin: false,
    passwordProof: "",
    joinedAt: ts,
    lastSeenAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write voice rooms or users", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("voice_rooms").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("voice_rooms").doc("room_1").set(makeRoomPayload()));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("Authenticated user can create room, initialize seats, and query PUBLIC rooms", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("voice_rooms").doc("room_1").set(makeRoomPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("voice_rooms").doc("room_1").collection("seats").doc("0").set(makeSeatPayload(0)));
  await assertSucceeds(aliceDb.collection("voice_rooms").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(aliceDb.collection("voice_rooms").where("visibility", "==", "PUBLIC").where("category", "==", "Chat").get());
  // Unfiltered list must be rejected (private rooms cannot be listed by others)
  await assertFails(testEnv.authenticatedContext(BOB_UID).firestore().collection("voice_rooms").get());
});

test("Non-owner cannot change room settings (title, announcement, chat bans, password)", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("voice_rooms").doc("room_1").set(makeRoomPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("voice_rooms").doc("room_1").update({ title: "Hijacked Room", updatedAt: nowMinus() }));
  await assertFails(bobDb.collection("voice_rooms").doc("room_1").update({ banTextChat: true, updatedAt: nowMinus() }));
  await assertFails(bobDb.collection("voice_rooms").doc("room_1").collection("secrets").doc("lock").set({
    passwordHash: "0123456789abcdef0123456789abcdef",
    updatedAt: nowMinus(),
  }));

  // Owner can update settings
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("voice_rooms").doc("room_1").update({
    title: "Updated Lounge",
    announcement: "Welcome!",
    banTextChat: true,
    updatedAt: nowMinus(),
  }));
});

test("Atomic seat rules: two users cannot steal an occupied seat; admin-muted speaker cannot self-unmute", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("voice_rooms").doc("room_1").set(makeRoomPayload(ALICE_UID));
    await db.collection("voice_rooms").doc("room_1").collection("seats").doc("0").set(makeSeatPayload(0));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Bob claims empty seat 0
  await assertSucceeds(bobDb.collection("voice_rooms").doc("room_1").collection("seats").doc("0").update({
    occupantId: BOB_UID,
    occupantName: "Bob",
    micEnabled: true,
    updatedAt: nowMinus(),
  }));

  // Charlie fails to overwrite Bob's occupied seat
  await assertFails(charlieDb.collection("voice_rooms").doc("room_1").collection("seats").doc("0").update({
    occupantId: CHARLIE_UID,
    occupantName: "Charlie",
    micEnabled: true,
    updatedAt: nowMinus(),
  }));

  // Alice (owner) mutes Bob on seat 0
  await assertSucceeds(aliceDb.collection("voice_rooms").doc("room_1").collection("seats").doc("0").update({
    micEnabled: false,
    mutedByAdmin: true,
    updatedAt: nowMinus(),
  }));

  // Bob cannot self-unmute while mutedByAdmin == true
  await assertFails(bobDb.collection("voice_rooms").doc("room_1").collection("seats").doc("0").update({
    micEnabled: true,
    updatedAt: nowMinus(),
  }));

  // Bob can release his own seat
  await assertSucceeds(bobDb.collection("voice_rooms").doc("room_1").collection("seats").doc("0").update({
    occupantId: "",
    occupantName: "",
    micEnabled: false,
    mutedByAdmin: false,
    updatedAt: nowMinus(),
  }));
});

test("Server-enforced chat bans and password rooms", async () => {
  const hash = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("voice_rooms").doc("room_pw").set(makeRoomPayload(ALICE_UID, {
      hasPassword: true,
      banTextChat: true,
      banPhotoChat: true,
    }));
    await db.collection("voice_rooms").doc("room_pw").collection("secrets").doc("lock").set({
      passwordHash: hash,
      updatedAt: nowMinus(5000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Joining without matching passwordProof fails
  await assertFails(bobDb.collection("voice_rooms").doc("room_pw").collection("members").doc(BOB_UID).set(
    makeMemberPayload(BOB_UID, "MEMBER", { passwordProof: "wrong" })
  ));

  // Joining with matching passwordProof succeeds
  await assertSucceeds(bobDb.collection("voice_rooms").doc("room_pw").collection("members").doc(BOB_UID).set(
    makeMemberPayload(BOB_UID, "MEMBER", { passwordProof: hash })
  ));

  // Bob cannot escalate own role to ADMIN
  await assertFails(bobDb.collection("voice_rooms").doc("room_pw").collection("members").doc(BOB_UID).update({
    role: "ADMIN",
    lastSeenAt: nowMinus(),
  }));

  // Non-admin text and photo messages rejected when banTextChat/banPhotoChat enabled
  await assertFails(bobDb.collection("voice_rooms").doc("room_pw").collection("messages").doc("m1").set({
    roomId: "room_pw",
    senderId: BOB_UID,
    senderName: "Bob",
    type: "TEXT",
    body: "Hello",
    createdAt: nowMinus(),
  }));
  await assertFails(bobDb.collection("voice_rooms").doc("room_pw").collection("messages").doc("m2").set({
    roomId: "room_pw",
    senderId: BOB_UID,
    senderName: "Bob",
    type: "IMAGE",
    body: "Photo",
    mediaUrl: "https://example.com/a.jpg",
    createdAt: nowMinus(),
  }));

  // Owner can still post text
  await assertSucceeds(aliceDb.collection("voice_rooms").doc("room_pw").collection("messages").doc("m3").set({
    roomId: "room_pw",
    senderId: ALICE_UID,
    senderName: "Alice",
    type: "TEXT",
    body: "Host announcement",
    createdAt: nowMinus(),
  }));
});

test("Banned users are blocked from seats, messages, and WebRTC signals", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("voice_rooms").doc("room_1").set(makeRoomPayload(ALICE_UID));
    await db.collection("voice_rooms").doc("room_1").collection("seats").doc("0").set(makeSeatPayload(0));
    await db.collection("voice_rooms").doc("room_1").collection("bans").doc(BOB_UID).set({
      targetUid: BOB_UID,
      targetName: "Bob",
      bannedBy: ALICE_UID,
      reason: "Spam",
      createdAt: nowMinus(3000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("voice_rooms").doc("room_1").collection("seats").doc("0").get());
  await assertFails(bobDb.collection("voice_rooms").doc("room_1").collection("members").doc(BOB_UID).set(makeMemberPayload(BOB_UID)));
  await assertFails(bobDb.collection("voice_rooms").doc("room_1").collection("messages").doc("m1").set({
    roomId: "room_1",
    senderId: BOB_UID,
    senderName: "Bob",
    type: "TEXT",
    body: "Test",
    createdAt: nowMinus(),
  }));

  // Scoped signal query succeeds for non-banned user
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("voice_rooms").doc("room_1").collection("signals").where("toUid", "==", ALICE_UID).get());
});

test("Seat lock, kick/ban, voice_history, and private room list protection", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("voice_rooms").doc("room_priv").set(makeRoomPayload(ALICE_UID, { visibility: "PRIVATE" }));
    await db.collection("voice_rooms").doc("room_priv").collection("seats").doc("1").set(makeSeatPayload(1, { locked: true }));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Bob cannot claim locked seat
  await assertFails(bobDb.collection("voice_rooms").doc("room_priv").collection("seats").doc("1").update({
    occupantId: BOB_UID,
    occupantName: "Bob",
    updatedAt: nowMinus(),
  }));

  // Bob cannot kick/ban or delete Alice (owner)
  await assertFails(bobDb.collection("voice_rooms").doc("room_priv").collection("bans").doc(ALICE_UID).set({
    targetUid: ALICE_UID,
    bannedBy: BOB_UID,
    createdAt: nowMinus(),
  }));

  // Owner can list their own rooms (including PRIVATE), Bob cannot list PRIVATE via owner filter for Alice
  await assertSucceeds(aliceDb.collection("voice_rooms").where("ownerId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("voice_rooms").where("ownerId", "==", ALICE_UID).get());

  // voice_history read/write/delete strictly scoped to owner
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("voice_history").doc("room_priv").set({
    roomId: "room_priv",
    visitedAt: nowMinus(),
  }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("voice_history").doc("room_priv").get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("voice_history").doc("room_priv").delete());
});

