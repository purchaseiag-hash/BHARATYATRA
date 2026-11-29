package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AiTripPlan
import com.example.model.BookingCategory
import com.example.model.BookingRecord
import com.example.model.BookingStatus
import com.example.model.CartItem
import com.example.model.CatalogItem
import com.example.model.DiningSpot
import com.example.model.SavedItinerary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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
import kotlin.random.Random

class FirestoreTravelRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch" }
        val path = "users/$uid/cart"
        emitAll(
            db.collection("users").document(uid).collection("cart")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CartItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookings(userId: String): Flow<List<BookingRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch" }
        val path = "users/$uid/bookings"
        emitAll(
            db.collection("users").document(uid).collection("bookings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BookingRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeItineraries(userId: String): Flow<List<SavedItinerary>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch" }
        val path = "users/$uid/itineraries"
        emitAll(
            db.collection("users").document(uid).collection("itineraries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedItinerary::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addCatalogItemToCart(item: CatalogItem): Result<Unit> {
        var docPath = "users/unknown/cart"
        return try {
            val uid = requireUserId()
            val sanitizedId = item.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val safeId = "cat_$sanitizedId".take(120)
            val docRef = db.collection("users").document(uid).collection("cart").document(safeId)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val currentQty = (existingSnap.getLong("quantity") ?: 1L).coerceIn(1L, 19L)
                docRef.update(
                    mapOf(
                        "quantity" to (currentQty + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "category" to item.category.wireValue,
                    "title" to item.title.take(120),
                    "subtitle" to item.subtitle.take(180),
                    "city" to item.city.take(60),
                    "scheduleLabel" to item.scheduleLabel.take(80),
                    "unitPriceInr" to item.priceInr.coerceIn(0L, 500000L),
                    "quantity" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addDiningToCart(spot: DiningSpot): Result<Unit> {
        val mealPass = CatalogItem(
            id = "meal_${spot.id}",
            category = BookingCategory.DINING,
            title = "${spot.name} (Priority Table)",
            subtitle = "${spot.cuisine} • ${spot.signatureDish}",
            city = spot.city,
            scheduleLabel = "Flexible Meal Pass • Today",
            priceInr = spot.avgCostForTwoInr,
            rating = spot.rating.toString(),
            badge = "Dining Pass"
        )
        return addCatalogItemToCart(mealPass)
    }

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit> {
        var docPath = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID required" }
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            docPath = docRef.path
            if (newQuantity <= 0L) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQuantity.coerceIn(1L, 20L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCartScheduleLabel(cartItemId: String, scheduleLabel: String): Result<Unit> {
        var docPath = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID required" }
            val cleanLabel = scheduleLabel.trim().take(80).ifBlank { "Flexible" }
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "scheduleLabel" to cleanLabel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCatalogItemsBatchToCart(items: List<CatalogItem>): Result<Int> {
        var count = 0
        for (item in items) {
            val res = addCatalogItemToCart(item)
            if (res.isFailure) {
                return Result.failure(res.exceptionOrNull() ?: IllegalStateException("Batch add failed"))
            }
            count++
        }
        return Result.success(count)
    }

    suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        var docPath = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID required" }
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun checkoutUnifiedCart(cartItems: List<CartItem>): Result<Int> {
        var path = "users/unknown/bookings"
        return try {
            val uid = requireUserId()
            require(cartItems.isNotEmpty()) { "Cart is empty" }
            path = "users/$uid/bookings"

            val batch = db.batch()
            val userDoc = db.collection("users").document(uid)

            cartItems.forEach { item ->
                val bookingRef = userDoc.collection("bookings").document()
                val pnr = "BY${Random.nextInt(100000, 999999)}"
                val bookingPayload = mapOf(
                    "userId" to uid,
                    "pnrCode" to pnr,
                    "category" to item.category,
                    "title" to item.title.take(120),
                    "subtitle" to item.subtitle.take(180),
                    "city" to item.city.take(60),
                    "scheduleLabel" to item.scheduleLabel.take(80),
                    "unitPriceInr" to item.unitPriceInr.coerceIn(0L, 500000L),
                    "quantity" to item.quantity.coerceIn(1L, 20L),
                    "totalPriceInr" to item.lineTotalInr.coerceIn(0L, 10000000L),
                    "status" to BookingStatus.CONFIRMED.wireValue,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(bookingRef, bookingPayload)
                if (item.id.isNotBlank()) {
                    batch.delete(userDoc.collection("cart").document(item.id))
                }
            }
            batch.commit().await()
            Result.success(cartItems.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> {
        var docPath = "users/unknown/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank()) { "Booking ID required" }
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to BookingStatus.CANCELLED.wireValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveItinerary(
        destination: String,
        travelDates: String,
        travelStyle: String,
        languageCode: String,
        totalBudgetInr: Long,
        plan: AiTripPlan
    ): Result<Unit> {
        var docPath = "users/unknown/itineraries"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("itineraries").document()
            docPath = docRef.path

            val highlights = plan.days.take(10).map { day ->
                "${day.dayTitle}: ${day.plan} (₹${day.estimatedCostInr})".take(200)
            }

            val payload = mapOf(
                "userId" to uid,
                "destination" to destination.trim().take(100).ifBlank { "India Circuit" },
                "travelDates" to travelDates.trim().take(100).ifBlank { "Flexible Dates" },
                "travelStyle" to travelStyle.trim().take(60).ifBlank { "Balanced" },
                "languageCode" to languageCode.take(10),
                "totalBudgetInr" to totalBudgetInr.coerceIn(500L, 10000000L),
                "estimatedCostInr" to plan.estimatedTotalInr.toLong().coerceIn(0L, 10000000L),
                "summary" to "${plan.tripTitle} — ${plan.summary} Tip: ${plan.moneySavingTip}".take(1200),
                "highlights" to highlights,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteItinerary(itineraryId: String): Result<Unit> {
        var docPath = "users/unknown/itineraries/$itineraryId"
        return try {
            val uid = requireUserId()
            require(itineraryId.isNotBlank()) { "Itinerary ID required" }
            val docRef = db.collection("users").document(uid).collection("itineraries").document(itineraryId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
