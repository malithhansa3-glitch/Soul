const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_customer_123";
const BOB_UID = "bob_customer_456";
const ADMIN_UID = "admin_soul_001";
const ADMIN_EMAIL = "malithhansa3@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_999", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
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

// --- AUTH & DEFAULT DENY ---

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("packages").get());
  await assertFails(unauthDb.collection("config").doc("store").get());
  await assertFails(unauthDb.collection("orders").get());
  await assertFails(unauthDb.collection("order_receipts").doc("order_1").get());
  await assertFails(unauthDb.collection("admins").doc(ADMIN_UID).get());
});

// --- PACKAGES & STORE CONFIG ---

test("Admin can manage packages and config; customers can only read; spoofed email denied", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofDb = spoofedAdminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const pkgPayload = {
    nameEn: "Weekly Lite",
    nameSi: "සතිපතා ලයිට්",
    priceLkr: 130,
    descriptionEn: "7 days light diamond membership",
    descriptionSi: "දින 7 සාමාජිකත්වය",
    badgeEn: "STARTER",
    badgeSi: "ආරම්භක",
    sortOrder: 1,
    active: true,
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("packages").doc("weekly_lite").set(pkgPayload));
  await assertFails(spoofDb.collection("packages").doc("weekly_lite").set(pkgPayload));
  await assertSucceeds(adminDb.collection("packages").doc("weekly_lite").set(pkgPayload));
  await assertSucceeds(aliceDb.collection("packages").doc("weekly_lite").get());
  await assertSucceeds(aliceDb.collection("packages").get());

  // Admin can update package price
  await assertSucceeds(
    adminDb.collection("packages").doc("weekly_lite").update({
      priceLkr: 140,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("packages").doc("weekly_lite").update({
      priceLkr: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Store config
  const configPayload = {
    whatsappNumber: "94770000000",
    ezCashNumber: "0770000000",
    ezCashName: "Soul Top Up Store",
    bankName: "Commercial Bank",
    bankBranch: "Colombo",
    bankAccountNumber: "8001234567",
    bankAccountHolder: "Soul Top Up Store",
    instructionsEn: "Transfer exact LKR amount and upload receipt.",
    instructionsSi: "නිවැරදි LKR මුදල ගෙවා රිසිට්පත උඩුගත කරන්න.",
    updatedAt: now,
  };
  await assertFails(aliceDb.collection("config").doc("store").set(configPayload));
  await assertSucceeds(adminDb.collection("config").doc("store").set(configPayload));
  await assertSucceeds(aliceDb.collection("config").doc("store").get());
});

// --- ORDERS SECURITY & KOTLIN PARITY ---

test("Customer can create PENDING_VERIFICATION order matching package price, cannot self-approve or tamper price", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("packages").doc("weekly").set({
      nameEn: "Weekly",
      nameSi: "සතිපතා",
      priceLkr: 570,
      sortOrder: 2,
      active: true,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const baseOrder = {
    userId: ALICE_UID,
    customerEmail: "alice@example.com",
    orderRef: "SOUL-AB12CD",
    playerUid: "1234567890",
    playerName: "SoulHunter",
    whatsappNumber: "0771234567",
    packageId: "weekly",
    packageNameEn: "Weekly",
    packageNameSi: "සතිපතා",
    amountLkr: 570,
    paymentMethod: "EZ_CASH",
    paymentRef: "EZ998877",
    hasReceipt: true,
    status: "PENDING_VERIFICATION",
    paymentVerified: false,
    createdAt: created,
    updatedAt: created,
  };

  // Valid order succeeds
  await assertSucceeds(aliceDb.collection("orders").doc("order_valid_1").set(baseOrder));

  // Self-approved order MUST fail
  await assertFails(
    aliceDb.collection("orders").doc("order_self_approve").set({
      ...baseOrder,
      status: "APPROVED",
      paymentVerified: true,
    })
  );

  // paymentVerified=true on create MUST fail
  await assertFails(
    aliceDb.collection("orders").doc("order_verified_true").set({
      ...baseOrder,
      paymentVerified: true,
    })
  );

  // Price mismatch MUST fail
  await assertFails(
    aliceDb.collection("orders").doc("order_tampered_price").set({
      ...baseOrder,
      amountLkr: 50,
    })
  );

  // Extra @DocumentId "id" key MUST fail
  await assertFails(
    aliceDb.collection("orders").doc("order_with_id").set({
      ...baseOrder,
      id: "order_with_id",
    })
  );

  // Ghost field injection MUST fail
  await assertFails(
    aliceDb.collection("orders").doc("order_ghost").set({
      ...baseOrder,
      bonusDiamonds: 9999,
    })
  );

  // Future timestamp MUST fail
  await assertFails(
    aliceDb.collection("orders").doc("order_future_ts").set({
      ...baseOrder,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Cross-user impersonation MUST fail
  await assertFails(
    aliceDb.collection("orders").doc("order_spoof_user").set({
      ...baseOrder,
      userId: BOB_UID,
    })
  );

  // Customer cannot update/approve own order after creation
  await assertFails(
    aliceDb.collection("orders").doc("order_valid_1").update({
      status: "APPROVED",
      paymentVerified: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Customer cannot delete order
  await assertFails(aliceDb.collection("orders").doc("order_valid_1").delete());
});

test("Multi-user order isolation and query alignment; Admin can list and verify all orders", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("orders").doc("order_alice").set({
      userId: ALICE_UID,
      orderRef: "SOUL-ALICE1",
      playerUid: "111222333",
      playerName: "AliceFF",
      whatsappNumber: "0771111111",
      packageId: "weekly_lite",
      packageNameEn: "Weekly Lite",
      packageNameSi: "සතිපතා ලයිට්",
      amountLkr: 130,
      paymentMethod: "EZ_CASH",
      hasReceipt: false,
      status: "PENDING_VERIFICATION",
      paymentVerified: false,
      createdAt: created,
      updatedAt: created,
    });
    await ctx.firestore().collection("orders").doc("order_bob").set({
      userId: BOB_UID,
      orderRef: "SOUL-BOB001",
      playerUid: "444555666",
      playerName: "BobFF",
      whatsappNumber: "0772222222",
      packageId: "monthly",
      packageNameEn: "Monthly",
      packageNameSi: "මාසික",
      amountLkr: 2800,
      paymentMethod: "BANK_TRANSFER",
      hasReceipt: true,
      status: "PENDING_VERIFICATION",
      paymentVerified: false,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminContext().firestore();
  const spoofDb = spoofedAdminContext().firestore();

  // Alice can read her own order and query by userId
  await assertSucceeds(aliceDb.collection("orders").doc("order_alice").get());
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());

  // Alice cannot read Bob's order or run unfiltered list query
  await assertFails(aliceDb.collection("orders").doc("order_bob").get());
  await assertFails(aliceDb.collection("orders").get());

  // Spoofed admin (unverified email) cannot list all orders
  await assertFails(spoofDb.collection("orders").get());

  // Verified admin can list all orders and approve/complete Bob's order
  await assertSucceeds(adminDb.collection("orders").get());
  await assertSucceeds(
    adminDb.collection("orders").doc("order_bob").update({
      status: "APPROVED",
      paymentVerified: true,
      adminNote: "Slip verified",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin cannot mutate immutable amountLkr or playerUid
  await assertFails(
    adminDb.collection("orders").doc("order_bob").update({
      amountLkr: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

// --- ORDER RECEIPTS ISOLATION ---

test("Payment receipts are strictly isolated to owner and admin", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("orders").doc("order_r1").set({
      userId: ALICE_UID,
      orderRef: "SOUL-RCPT01",
      playerUid: "999888777",
      playerName: "SoulPro",
      whatsappNumber: "0773333333",
      packageId: "monthly",
      packageNameEn: "Monthly",
      packageNameSi: "මාසික",
      amountLkr: 2800,
      paymentMethod: "BANK_TRANSFER",
      hasReceipt: true,
      status: "PENDING_VERIFICATION",
      paymentVerified: false,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();

  const receiptPayload = {
    userId: ALICE_UID,
    orderId: "order_r1",
    imageBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8",
    mimeType: "image/jpeg",
    createdAt: created,
  };

  // Bob cannot upload receipt for Alice's order
  await assertFails(
    bobDb.collection("order_receipts").doc("order_r1").set({
      ...receiptPayload,
      userId: BOB_UID,
    })
  );

  // Alice can upload receipt for her own order
  await assertSucceeds(aliceDb.collection("order_receipts").doc("order_r1").set(receiptPayload));

  // Alice and Admin can read; Bob cannot
  await assertSucceeds(aliceDb.collection("order_receipts").doc("order_r1").get());
  await assertSucceeds(adminDb.collection("order_receipts").doc("order_r1").get());
  await assertFails(bobDb.collection("order_receipts").doc("order_r1").get());
});
