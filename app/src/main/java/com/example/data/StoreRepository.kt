package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StoreRepository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun currentUserEmail(): String = auth.currentUser?.email ?: ""

    private fun isBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
    }

    // --- ADMIN ROLE CHECK ---

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (isBootstrappedAdmin()) return true
        return try {
            val snap = db.collection("admins").document(user.uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    // --- PACKAGES ---

    fun observePackages(): Flow<List<MembershipPackage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("packages")
                .snapshots()
                .map { snapshot ->
                    val items = snapshot.toObjects(
                        MembershipPackage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    if (items.isEmpty()) DefaultCatalog.packages
                    else items.sortedBy { it.sortOrder }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, "packages")
                    }
                    throw error
                }
        )
    }

    // --- STORE CONFIG ---

    fun observeStoreConfig(): Flow<StoreConfig> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("config").document("store")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            StoreConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        ) ?: DefaultCatalog.storeConfig
                    } else {
                        DefaultCatalog.storeConfig
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, "config/store")
                    }
                    throw error
                }
        )
    }

    // --- CUSTOMER ORDERS (Strictly scoped with whereEqualTo("userId", uid)) ---

    fun observeMyOrders(userId: String): Flow<List<TopUpOrder>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TopUpOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, "orders")
                    }
                    throw error
                }
        )
    }

    // --- ADMIN ALL ORDERS ---

    fun observeAllOrders(): Flow<List<TopUpOrder>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("orders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TopUpOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, "orders")
                    }
                    throw error
                }
        )
    }

    // --- CREATE ORDER (Always PENDING_VERIFICATION & paymentVerified = false) ---

    suspend fun createOrder(
        orderRef: String,
        selectedPackage: MembershipPackage,
        playerUid: String,
        playerName: String,
        whatsappNumber: String,
        paymentMethod: PaymentMethod,
        paymentRef: String,
        receiptBase64: String?,
        receiptMimeType: String?,
    ): Result<TopUpOrder> {
        var docPath = "orders"
        return try {
            val uid = requireUserId()
            val email = currentUserEmail().take(120)
            val cleanUid = playerUid.trim()
            val cleanName = playerName.trim()
            val cleanPhone = whatsappNumber.trim()
            val cleanRef = paymentRef.trim().take(60)
            val hasReceipt = !receiptBase64.isNullOrBlank()

            require(cleanUid.length in 5..20) { "Player UID must be 5 to 20 characters." }
            require(cleanName.length in 2..50) { "Player name must be 2 to 50 characters." }
            require(cleanPhone.length in 6..20) { "WhatsApp number must be 6 to 20 characters." }
            require(selectedPackage.priceLkr in 1..1_000_000) { "Invalid package price." }

            val orderDocRef = db.collection("orders").document()
            docPath = orderDocRef.path

            val orderPayload = buildMap<String, Any> {
                put("userId", uid)
                if (email.isNotBlank()) put("customerEmail", email)
                put("orderRef", orderRef.take(30))
                put("playerUid", cleanUid)
                put("playerName", cleanName)
                put("whatsappNumber", cleanPhone)
                put("packageId", selectedPackage.id.take(40))
                put("packageNameEn", selectedPackage.nameEn.take(60))
                put("packageNameSi", selectedPackage.nameSi.take(80))
                put("amountLkr", selectedPackage.priceLkr)
                put("paymentMethod", paymentMethod.wireValue)
                if (cleanRef.isNotBlank()) put("paymentRef", cleanRef)
                put("hasReceipt", hasReceipt)
                // NEVER automatically mark payments as verified on client creation
                put("status", OrderStatus.PENDING_VERIFICATION.wireValue)
                put("paymentVerified", false)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            orderDocRef.set(orderPayload).await()

            if (hasReceipt && receiptBase64 != null) {
                val receiptRef = db.collection("order_receipts").document(orderDocRef.id)
                val receiptPayload = mapOf(
                    "userId" to uid,
                    "orderId" to orderDocRef.id,
                    "imageBase64" to receiptBase64,
                    "mimeType" to (receiptMimeType ?: "image/jpeg"),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                try {
                    receiptRef.set(receiptPayload).await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.CREATE, receiptRef.path)
                    // Non-fatal: order exists with orderRef, customer can still send slip via WhatsApp
                }
            }

            Result.success(
                TopUpOrder(
                    id = orderDocRef.id,
                    userId = uid,
                    customerEmail = email,
                    orderRef = orderRef,
                    playerUid = cleanUid,
                    playerName = cleanName,
                    whatsappNumber = cleanPhone,
                    packageId = selectedPackage.id,
                    packageNameEn = selectedPackage.nameEn,
                    packageNameSi = selectedPackage.nameSi,
                    amountLkr = selectedPackage.priceLkr,
                    paymentMethod = paymentMethod.wireValue,
                    paymentRef = cleanRef,
                    hasReceipt = hasReceipt,
                    status = OrderStatus.PENDING_VERIFICATION.wireValue,
                    paymentVerified = false,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- READ RECEIPT ---

    suspend fun getReceipt(orderId: String): Result<OrderReceipt?> {
        val docPath = "order_receipts/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Order ID must not be blank." }
            val snap = db.collection("order_receipts").document(orderId).get().await()
            val receipt = if (snap.exists()) {
                snap.toObject(
                    OrderReceipt::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            } else {
                null
            }
            Result.success(receipt)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN MUTATIONS ---

    suspend fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        paymentVerified: Boolean,
        adminNote: String? = null,
    ): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Order ID must not be blank." }
            val updateMap = buildMap<String, Any> {
                put("status", newStatus.wireValue)
                put("paymentVerified", paymentVerified)
                if (adminNote != null) put("adminNote", adminNote.trim().take(300))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("orders").document(orderId).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePackage(pkg: MembershipPackage): Result<Unit> {
        val docPath = "packages/${pkg.id}"
        return try {
            requireUserId()
            require(pkg.id.isNotBlank()) { "Package ID required." }
            require(pkg.priceLkr in 1..1_000_000) { "Price must be between 1 and 1,000,000 LKR." }
            val payload = buildMap<String, Any> {
                put("nameEn", pkg.nameEn.trim().take(60))
                put("nameSi", pkg.nameSi.trim().take(80))
                put("priceLkr", pkg.priceLkr)
                put("descriptionEn", pkg.descriptionEn.trim().take(200))
                put("descriptionSi", pkg.descriptionSi.trim().take(250))
                put("badgeEn", pkg.badgeEn.trim().take(30))
                put("badgeSi", pkg.badgeSi.trim().take(40))
                put("sortOrder", pkg.sortOrder.coerceIn(0L, 100L))
                put("active", pkg.active)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("packages").document(pkg.id).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveStoreConfig(config: StoreConfig): Result<Unit> {
        val docPath = "config/store"
        return try {
            requireUserId()
            val payload = mapOf(
                "whatsappNumber" to config.whatsappNumber.trim().take(20),
                "ezCashNumber" to config.ezCashNumber.trim().take(20),
                "ezCashName" to config.ezCashName.trim().take(80),
                "bankName" to config.bankName.trim().take(80),
                "bankBranch" to config.bankBranch.trim().take(80),
                "bankAccountNumber" to config.bankAccountNumber.trim().take(40),
                "bankAccountHolder" to config.bankAccountHolder.trim().take(80),
                "instructionsEn" to config.instructionsEn.trim().take(600),
                "instructionsSi" to config.instructionsSi.trim().take(800),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("config").document("store").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultsIfMissing(): Result<Unit> {
        return try {
            requireUserId()
            for (pkg in DefaultCatalog.packages) {
                val docRef = db.collection("packages").document(pkg.id)
                if (!docRef.get().await().exists()) {
                    savePackage(pkg)
                }
            }
            val cfgRef = db.collection("config").document("store")
            if (!cfgRef.get().await().exists()) {
                saveStoreConfig(DefaultCatalog.storeConfig)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "packages/seed")
            Result.failure(e)
        }
    }
}
