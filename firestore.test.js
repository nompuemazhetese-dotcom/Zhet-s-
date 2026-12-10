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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("flashcards").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      title: "Unauthorized",
      content: "Should fail",
      topic: "Digital Literacy",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner: user profile create, XP update, and ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Learner",
      dailyGoalLessons: 2,
      totalXp: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 50,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 100,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Authenticated owner: lessonProgress, quizAttempts, flashcards, and notes CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Lesson progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("digital_1").set({
      lessonId: "digital_1",
      trackId: "digital_literacy",
      completed: true,
      completedAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("digital_1").update({
      completed: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Quiz attempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("attempt_1").set({
      trackId: "digital_literacy",
      trackTitle: "Digital Literacy & Safety",
      score: 4,
      totalQuestions: 4,
      xpEarned: 40,
      createdAt: now,
      updatedAt: now,
    })
  );
  // Quiz attempts are immutable on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("attempt_1").update({
      score: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Flashcard create & partial mastered toggle
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("card_1").set({
      front: "What is the 50/30/20 rule?",
      back: "Allocate 50% to needs, 30% to wants, and 20% to savings.",
      topic: "Financial Empowerment",
      mastered: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("card_1").update({
      mastered: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject extra @DocumentId 'id' key inside flashcard payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("card_2").set({
      id: "card_2",
      front: "Invalid id field",
      back: "Should be rejected",
      topic: "General",
      mastered: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Study note create, list, update, delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      title: "Active Listening Takeaway",
      content: "Summarize what the speaker said before responding.",
      topic: "Communication",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      title: "Active Listening Key Takeaway",
      content: "Pause, reflect, and summarize before replying.",
      topic: "Communication",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete()
  );
});

test("Cross-user isolation: Alice cannot read or write Bob's data", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      dailyGoalLessons: 2,
      totalXp: 100,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(BOB_UID).collection("notes").doc("bob_note").set({
      title: "Bob Private Note",
      content: "Private study notes",
      topic: "Science",
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("notes").doc("bob_note").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("notes").doc("bob_note").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
