package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BookingCategory(val wireValue: String) {
    TRAIN("TRAIN"),
    FLIGHT("FLIGHT"),
    HOTEL("HOTEL"),
    MOVIE("MOVIE"),
    EVENT("EVENT"),
    ATTRACTION("ATTRACTION"),
    DINING("DINING");

    companion object {
        fun fromWire(raw: String?): BookingCategory =
            entries.firstOrNull { it.wireValue == raw } ?: ATTRACTION
    }
}

enum class DiningTier {
    ALL,
    BUDGET_STREET,
    CASUAL_FAMILY,
    PREMIUM_FINE
}

enum class BookingStatus(val wireValue: String) {
    CONFIRMED("CONFIRMED"),
    CANCELLED("CANCELLED");

    companion object {
        fun fromWire(raw: String?): BookingStatus =
            entries.firstOrNull { it.wireValue == raw } ?: CONFIRMED
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = BookingCategory.TRAIN.wireValue,
    val title: String = "",
    val subtitle: String = "",
    val city: String = "",
    val scheduleLabel: String = "",
    val unitPriceInr: Long = 0L,
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: BookingCategory get() = BookingCategory.fromWire(category)
    val lineTotalInr: Long get() = unitPriceInr * quantity
}

@Keep
@IgnoreExtraProperties
data class BookingRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pnrCode: String = "",
    val category: String = BookingCategory.TRAIN.wireValue,
    val title: String = "",
    val subtitle: String = "",
    val city: String = "",
    val scheduleLabel: String = "",
    val unitPriceInr: Long = 0L,
    val quantity: Long = 1L,
    val totalPriceInr: Long = 0L,
    val status: String = BookingStatus.CONFIRMED.wireValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: BookingCategory get() = BookingCategory.fromWire(category)
    val statusEnum: BookingStatus get() = BookingStatus.fromWire(status)
}

@Keep
@IgnoreExtraProperties
data class SavedItinerary(
    @DocumentId val id: String = "",
    val userId: String = "",
    val destination: String = "",
    val travelDates: String = "",
    val travelStyle: String = "",
    val languageCode: String = "en",
    val totalBudgetInr: Long = 0L,
    val estimatedCostInr: Long = 0L,
    val summary: String = "",
    val highlights: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CatalogItem(
    val id: String,
    val category: BookingCategory,
    val title: String,
    val subtitle: String,
    val city: String,
    val scheduleLabel: String,
    val priceInr: Long,
    val rating: String,
    val badge: String
)

data class DiningSpot(
    val id: String,
    val name: String,
    val city: String,
    val cuisine: String,
    val signatureDish: String,
    val tier: DiningTier,
    val avgCostForTwoInr: Long,
    val rating: Double,
    val routeNote: String
)

data class AiTripDay(
    val dayNumber: Int,
    val dayTitle: String,
    val city: String,
    val locationArea: String,
    val plan: String,
    val alliedHotelName: String,
    val alliedHotelProximity: String,
    val alliedHotelPriceInr: Int,
    val alliedFoodName: String,
    val alliedFoodProximity: String,
    val alliedFoodPriceInr: Int,
    val alliedActivityName: String,
    val alliedActivityPriceInr: Int,
    val estimatedCostInr: Int
)

data class AiTripPlan(
    val tripTitle: String,
    val summary: String,
    val estimatedTotalInr: Int,
    val transportCostInr: Int,
    val stayCostInr: Int,
    val foodCostInr: Int,
    val attractionCostInr: Int,
    val moneySavingTip: String,
    val days: List<AiTripDay>
)

data class CartDayAlliedSuggestion(
    val id: String,
    val dayLabel: String,
    val city: String,
    val neighborhoodZone: String,
    val rationale: String,
    val hotelTitle: String,
    val hotelProximity: String,
    val hotelPriceInr: Int,
    val foodTitle: String,
    val foodProximity: String,
    val foodPriceInr: Int
)

data class TranslatedTextPair(
    val title: String,
    val subtitle: String
)
