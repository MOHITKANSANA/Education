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
const ADMIN_UID = "admin_789";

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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Mohit Student",
    email: "student@example.com",
    selectedExamId: "ras",
    xpPoints: 120,
    streakDays: 3,
    todayMinutes: 45,
    dailyGoalMinutes: 180,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("progress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
});

test("Owner can create, read, and partially update profile; rejects ghost fields & future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update: exam switch
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedExamId: "sainik",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: XP/stats
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xpPoints: 160,
      todayMinutes: 60,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / @DocumentId field injection
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      ...validProfile(BOB_UID, created),
      id: BOB_UID,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedExamId: "rms",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks reads/writes on profiles and subcollections", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID, created));
    await db.collection("users").doc(BOB_UID).collection("notes").doc("note_1").set({
      userId: BOB_UID,
      lectureId: 1,
      timestampSec: 120,
      content: "Bob private note",
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").doc("note_1").delete());
});

test("Owner can list empty subcollections and manage notes, progress, mains_answers, and bookmarks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Empty subcollection list must succeed
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("progress").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("mains_answers").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  // Lecture Note create + update + delete
  const noteRef = aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("n_1");
  await assertSucceeds(noteRef.set({
    userId: ALICE_UID,
    lectureId: 2,
    timestampSec: 95,
    content: "Aravalli peaks summary",
    createdAt: created,
    updatedAt: created,
  }));
  await assertSucceeds(noteRef.update({
    content: "Updated Aravalli peaks summary",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertSucceeds(noteRef.delete());

  // Video Progress create + partial update
  const progRef = aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("lec_2");
  await assertSucceeds(progRef.set({
    userId: ALICE_UID,
    lectureId: 2,
    lastPositionSec: 300,
    totalDurationSec: 2700,
    completed: false,
    createdAt: created,
    updatedAt: created,
  }));
  await assertSucceeds(progRef.update({
    completed: true,
    lastPositionSec: 2700,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Daily Mains Answer create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mains_answers").doc("ans_1").set({
      userId: ALICE_UID,
      questionPrompt: "Explain Aravalli economic importance.",
      userAnswer: "Minerals, monsoon barrier, biodiversity, tourism.",
      modelAnswer: "Model answer text",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bookmark create + reject invalid itemType
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("affair_1").set({
      userId: ALICE_UID,
      itemType: "affair",
      itemKey: "1",
      saved: true,
      title: "Rajasthan Solar Energy Record",
      subtitle: "RAS Pre/Mains",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bad_1").set({
      userId: ALICE_UID,
      itemType: "invalid_type",
      itemKey: "1",
      saved: true,
      title: "Bad",
      subtitle: "",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Verified admin email can list users; unverified spoof is rejected", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "mohitkansana82@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_1", {
    email: "mohitkansana82@gmail.com",
    email_verified: false,
  }).firestore();

  await assertSucceeds(adminDb.collection("users").get());
  await assertFails(spoofDb.collection("users").get());
});

test("CMS lectures & Online OMR tests: admin-only writes, student filtered published reads", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "mohitkansana82@gmail.com",
    email_verified: true,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);

  const lecturePayload = {
    ownerUid: ADMIN_UID,
    batchId: 1,
    chapterName: "Rajasthan Polity",
    title: "Governor & CM Powers",
    teacherName: "SuperEdu Faculty",
    videoUrl: "https://youtu.be/dQw4w9WgXcQ",
    youtubeId: "dQw4w9WgXcQ",
    pdfTitle: "Polity_Notes.pdf",
    pdfUrl: "https://drive.google.com/file/d/abc123XYZ/view",
    defaultSpeed: 1.0,
    durationSec: 2400,
    live: false,
    published: true,
    createdAt: ts,
    updatedAt: ts,
  };

  const omrPayload = {
    ownerUid: ADMIN_UID,
    title: "RAS Prelims Full Mock 01",
    examTag: "RPSC RAS",
    questionCount: 10,
    marksPerCorrect: 2.0,
    negativeMarks: 0.66,
    answerKey: "ABCDABCDAB",
    published: true,
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated denied
  await assertFails(unauthDb.collection("cms_lectures").where("published", "==", true).get());
  await assertFails(unauthDb.collection("cms_omr_tests").where("published", "==", true).get());

  // Student cannot write
  await assertFails(studentDb.collection("cms_lectures").doc("lec_1").set({ ...lecturePayload, ownerUid: ALICE_UID }));
  await assertFails(studentDb.collection("cms_omr_tests").doc("omr_1").set({ ...omrPayload, ownerUid: ALICE_UID }));

  // Verified admin creates & updates
  await assertSucceeds(adminDb.collection("cms_lectures").doc("lec_1").set(lecturePayload));
  await assertSucceeds(adminDb.collection("cms_lectures").doc("lec_1").update({
    title: "Governor & CM Powers (Updated)",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(adminDb.collection("cms_omr_tests").doc("omr_1").set(omrPayload));

  // Draft item hidden from students
  await assertSucceeds(adminDb.collection("cms_omr_tests").doc("omr_draft").set({
    ...omrPayload,
    published: false,
  }));

  // Student filtered published query succeeds; unfiltered query fails
  await assertSucceeds(studentDb.collection("cms_lectures").where("published", "==", true).get());
  await assertSucceeds(studentDb.collection("cms_omr_tests").where("published", "==", true).get());
  await assertFails(studentDb.collection("cms_omr_tests").get());
  await assertFails(studentDb.collection("cms_omr_tests").doc("omr_draft").get());

  // Student cannot delete; admin can delete
  await assertFails(studentDb.collection("cms_lectures").doc("lec_1").delete());
  await assertSucceeds(adminDb.collection("cms_lectures").doc("lec_1").delete());
  await assertSucceeds(adminDb.collection("cms_omr_tests").doc("omr_1").delete());
});

test("Broadcast notifications, Current Affairs images, Chat moderation & Live 1v1 rules", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "mohitkansana82@gmail.com",
    email_verified: true,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const otherDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1500);

  // Admin broadcast notifications
  await assertFails(studentDb.collection("cms_notifications").doc("n1").set({
    ownerUid: ALICE_UID, title: "Spam", message: "Nope", category: "Notice", published: true, createdAt: ts,
  }));
  await assertSucceeds(adminDb.collection("cms_notifications").doc("n1").set({
    ownerUid: ADMIN_UID, title: "Class Live", message: "Join RAS Class now!", category: "Live", published: true, createdAt: ts,
  }));
  await assertSucceeds(studentDb.collection("cms_notifications").where("published", "==", true).get());

  // Current Affairs with image URL
  await assertSucceeds(adminDb.collection("cms_affairs").doc("ca1").set({
    ownerUid: ADMIN_UID,
    headline: "Rajasthan Budget Highlight",
    dateLabel: "Today",
    category: "Rajasthan",
    summary: "Key takeaways for RAS",
    tag: "RAS",
    imageUrl: "https://example.com/news.jpg",
    published: true,
    createdAt: ts,
    updatedAt: ts,
  }));
  await assertSucceeds(studentDb.collection("cms_affairs").where("published", "==", true).get());

  // Student chat visible to admin, isolated from other students
  await assertSucceeds(studentDb.collection("cms_chat_messages").doc("m1").set({
    senderUid: ALICE_UID, lectureId: 1, senderName: "Alice", teacher: false, message: "Doubt in slide 2", timestampLabel: "04:10", createdAt: ts,
  }));
  await assertSucceeds(adminDb.collection("cms_chat_messages").get());
  await assertFails(otherDb.collection("cms_chat_messages").get());
  await assertSucceeds(adminDb.collection("cms_chat_messages").doc("m1").delete());

  // Live 1v1 matchmaking
  await assertSucceeds(studentDb.collection("live_matches").doc("lm1").set({
    hostUid: ALICE_UID, hostName: "Alice", guestUid: "", guestName: "", examTag: "RPSC RAS",
    status: "waiting", hostScore: 0, guestScore: 0, createdAt: ts, updatedAt: ts,
  }));
  await assertSucceeds(otherDb.collection("live_matches").where("status", "==", "waiting").get());
  await assertSucceeds(studentDb.collection("live_matches").doc("lm1").delete());
});


