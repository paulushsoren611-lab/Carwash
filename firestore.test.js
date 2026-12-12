const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_vja_101";
const BOB_UID = "bob_vja_202";
const ADMIN_UID = "admin_pms_001";
const WORKER_UID = "worker_raju_303";
const ADMIN_EMAIL = "paulushsoren611@gmail.com";
const WORKER_EMAIL = "raju.wash@pmscarwash.in";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function validUserPayload(uid) {
  const ts = pastTime();
  return {
    userId: uid,
    name: "Ravi Kumar",
    email: "ravi@example.com",
    phone: "9848012345",
    preferredArea: "Patamata",
    language: "en",
    referralCode: "PMSVJA12",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBookingPayload(uid) {
  const ts = pastTime();
  return {
    bookingCode: "PMS-VJA-849201",
    userId: uid,
    customerName: "Ravi Kumar",
    customerPhone: "9848012345",
    serviceId: "svc_exterior",
    serviceName: "Exterior Car Wash",
    vehicleType: "SEDAN",
    vehicleNumber: "AP16AB1234",
    area: "Patamata",
    doorstepAddress: "Plot 42, Auto Nagar Main Road, Patamata",
    bookingDate: "2026-12-15",
    timeSlot: "9:00 AM - 10:30 AM",
    instructions: "Call on arrival near gate",
    basePriceInr: 199,
    discountInr: 0,
    couponCode: "",
    totalPriceInr: 199,
    paymentMethod: "CASH_ON_SERVICE",
    paymentStatus: "PAY_ON_SERVICE",
    paymentReference: "",
    status: "BOOKING_CONFIRMED",
    workerId: "",
    workerName: "",
    workerPhone: "",
    workerEmail: "",
    rating: 0,
    reviewText: "",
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

test("Unauthenticated user is denied all reads and writes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("services").where("city", "==", "Vijayawada").get());
  await assertFails(unauth.collection("bookings").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
});

test("User profile isolation, partial updates, and PII blanket protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@test.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).update({
    name: "Ravi K",
    phone: "9848099999",
    preferredArea: "Benz Circle",
    language: "te",
    updatedAt: pastTime(1000),
  }));

  // Shadow update with ghost field must fail
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    isAdmin: true,
    updatedAt: pastTime(500),
  }));

  // Cross-user PII read and list must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Admin can list customers
  await assertSucceeds(adminDb.collection("users").get());
});

test("User subcollections (vehicles, addresses, notifications) owner-only access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTime();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh_1").set({
      label: "Hyundai Creta",
      vehicleType: "SUV",
      registrationNumber: "AP16CD5678",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      label: "Home",
      area: "Labbipet",
      fullAddress: "Door 12-4-8, MG Road, Labbipet",
      landmark: "Near PVP Square",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      title: "Booking Confirmed",
      message: "Booking PMS-VJA-849201 confirmed for Patamata",
      bookingCode: "PMS-VJA-849201",
      read: false,
      createdAt: ts,
    })
  );

  // Unfiltered owner subcollection list succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("addresses").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get());

  // Cross-user subcollection read fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("vehicles").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("addresses").get());
});

test("Catalog collections enforce Vijayawada query filter and Admin-only writes + email_verified guard", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore();
  const ts = pastTime();

  const servicePayload = {
    name: "Exterior Car Wash",
    nameTelugu: "ఎక్స్‌టీరియర్ కార్ వాష్",
    description: "Foam wash and microfiber dry",
    descriptionTelugu: "ఫోమ్ వాష్ మరియు మైక్రోఫైబర్ డ్రై",
    priceInr: 199,
    durationMins: 35,
    category: "CAR",
    imageKey: "exterior",
    available: true,
    popular: true,
    city: "Vijayawada",
    sortOrder: 1,
    createdAt: ts,
    updatedAt: ts,
  };

  // Spoofed unverified admin email MUST fail
  await assertFails(spoofAdminDb.collection("services").doc("svc_1").set(servicePayload));
  // Regular customer write MUST fail
  await assertFails(aliceDb.collection("services").doc("svc_1").set(servicePayload));
  // Verified admin write succeeds
  await assertSucceeds(adminDb.collection("services").doc("svc_1").set(servicePayload));

  // Customer filtered query matching rules succeeds; unfiltered fails
  await assertSucceeds(aliceDb.collection("services").where("city", "==", "Vijayawada").get());
  await assertFails(aliceDb.collection("services").get());
});

test("Booking creation, payment spoof prevention, worker progression, terminal locking, and review", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@test.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const workerDb = testEnv.authenticatedContext(WORKER_UID, { email: WORKER_EMAIL, email_verified: true }).firestore();

  // Customer CANNOT self-mark paymentStatus PAID on create
  await assertFails(
    aliceDb.collection("bookings").doc("bk_spoof").set({
      ...validBookingPayload(ALICE_UID),
      paymentStatus: "PAID",
    })
  );

  // Extra @DocumentId 'id' key MUST fail
  await assertFails(
    aliceDb.collection("bookings").doc("bk_extra_id").set({
      ...validBookingPayload(ALICE_UID),
      id: "bk_extra_id",
    })
  );

  // Future timestamp MUST fail
  await assertFails(
    aliceDb.collection("bookings").doc("bk_future").set({
      ...validBookingPayload(ALICE_UID),
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Valid customer booking succeeds
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_1").set(validBookingPayload(ALICE_UID))
  );

  // Customer filtered query succeeds; unfiltered query fails
  await assertSucceeds(aliceDb.collection("bookings").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("bookings").get());
  await assertFails(bobDb.collection("bookings").doc("bk_1").get());

  // Admin assigns worker
  await assertSucceeds(
    adminDb.collection("bookings").doc("bk_1").update({
      status: "WORKER_ASSIGNED",
      workerId: "wk_raju",
      workerName: "Raju",
      workerPhone: "9848022222",
      workerEmail: WORKER_EMAIL,
      updatedAt: pastTime(3000),
    })
  );

  // Worker queries assigned jobs
  await assertSucceeds(workerDb.collection("bookings").where("workerEmail", "==", WORKER_EMAIL).get());

  // Worker CANNOT skip steps (WORKER_ASSIGNED -> WASHING_COMPLETED must fail)
  await assertFails(
    workerDb.collection("bookings").doc("bk_1").update({
      status: "WASHING_COMPLETED",
      paymentStatus: "PAY_ON_SERVICE",
      updatedAt: pastTime(2500),
    })
  );

  // Worker progresses step by step cleanly
  await assertSucceeds(
    workerDb.collection("bookings").doc("bk_1").update({
      status: "WORKER_ON_THE_WAY",
      paymentStatus: "PAY_ON_SERVICE",
      updatedAt: pastTime(2000),
    })
  );
  await assertSucceeds(
    workerDb.collection("bookings").doc("bk_1").update({
      status: "WASHING_STARTED",
      paymentStatus: "PAY_ON_SERVICE",
      updatedAt: pastTime(1500),
    })
  );
  await assertSucceeds(
    workerDb.collection("bookings").doc("bk_1").update({
      status: "WASHING_COMPLETED",
      paymentStatus: "PAID",
      updatedAt: pastTime(1000),
    })
  );

  // Terminal state lock: worker cannot modify after WASHING_COMPLETED
  await assertFails(
    workerDb.collection("bookings").doc("bk_1").update({
      status: "WASHING_STARTED",
      paymentStatus: "PAID",
      updatedAt: pastTime(500),
    })
  );

  // Customer can submit review once completed
  await assertSucceeds(
    aliceDb.collection("bookings").doc("bk_1").update({
      rating: 5,
      reviewText: "Spotless doorstep car wash in Patamata!",
      updatedAt: pastTime(300),
    })
  );
});
