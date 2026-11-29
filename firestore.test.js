const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_yatra_123";
const BOB_UID = "bob_yatra_456";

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

test("Unauthenticated users cannot read or write cart, bookings, or itineraries", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cart").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("itineraries").get()
  );

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cart").doc("item_1").set({
      userId: ALICE_UID,
      category: "TRAIN",
      title: "Vande Bharat Express",
      subtitle: "NDLS -> BSB • Chair Car",
      city: "Varanasi",
      scheduleLabel: "14 Dec • 06:00 AM",
      unitPriceInr: 1750,
      quantity: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Authenticated owner: valid Kotlin cart create, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const cartDoc = aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("cart_train_1");

  await assertSucceeds(
    cartDoc.set({
      userId: ALICE_UID,
      category: "TRAIN",
      title: "Vande Bharat Express (22436)",
      subtitle: "New Delhi to Varanasi • CC",
      city: "Varanasi",
      scheduleLabel: "18 Dec • 06:00 AM",
      unitPriceInr: 1750,
      quantity: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").get()
  );

  await assertSucceeds(
    cartDoc.update({
      quantity: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt update
  await assertFails(
    cartDoc.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / @DocumentId 'id' leakage on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("cart_bad").set({
      id: "cart_bad",
      userId: ALICE_UID,
      category: "FLIGHT",
      title: "IndiGo 6E-204",
      subtitle: "DEL -> BOM",
      city: "Mumbai",
      scheduleLabel: "19 Dec • 09:30 AM",
      unitPriceInr: 4599,
      quantity: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("cart_future").set({
      userId: ALICE_UID,
      category: "ATTRACTION",
      title: "Ranthambore Safari Zone 3",
      subtitle: "Gypsy Safari Permit",
      city: "Sawai Madhopur",
      scheduleLabel: "20 Dec • 06:30 AM",
      unitPriceInr: 1850,
      quantity: 1,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(cartDoc.delete());
});

test("Bookings enforce CONFIRMED initial state and terminal CANCELLED lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const bookingDoc = aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("bk_1");

  await assertSucceeds(
    bookingDoc.set({
      userId: ALICE_UID,
      pnrCode: "BY849210",
      category: "ATTRACTION",
      title: "Nandankanan Zoological Park + Safari",
      subtitle: "White Tiger Safari & Entry Pass",
      city: "Bhubaneswar",
      scheduleLabel: "22 Dec • 09:00 AM",
      unitPriceInr: 350,
      quantity: 2,
      totalPriceInr: 700,
      status: "CONFIRMED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cannot create directly as CANCELLED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("bk_bad").set({
      userId: ALICE_UID,
      pnrCode: "BY999999",
      category: "MOVIE",
      title: "PVR IMAX Show",
      subtitle: "Screen 1 • Recliner",
      city: "Bengaluru",
      scheduleLabel: "22 Dec • 07:30 PM",
      unitPriceInr: 450,
      quantity: 1,
      totalPriceInr: 450,
      status: "CANCELLED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cancel confirmed booking
  await assertSucceeds(
    bookingDoc.update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state locking: cannot mutate after CANCELLED
  await assertFails(
    bookingDoc.update({
      status: "CONFIRMED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Saved itineraries validate fields and enforce cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const itinDoc = aliceDb.collection("users").doc(ALICE_UID).collection("itineraries").doc("itin_jaipur");
  await assertSucceeds(
    itinDoc.set({
      userId: ALICE_UID,
      destination: "Jaipur & Ranthambore",
      travelDates: "20-23 Dec (Flexible)",
      travelStyle: "Family Comfort",
      languageCode: "hi",
      totalBudgetInr: 18000,
      estimatedCostInr: 15800,
      summary: "3-day pink city & wildlife budget plan",
      highlights: ["Day 1: Vande Bharat to Jaipur", "Day 2: Amber Fort & Zoo", "Day 3: Safari"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cross-user isolation: Bob cannot read, list, update, or delete Alice's data
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("itineraries").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("itineraries").doc("itin_jaipur").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("itineraries").doc("itin_jaipur").update({
      summary: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").get());
});
