package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiTripRepository
import com.example.data.FirestoreTravelRepository
import com.example.data.IndiaCatalogData
import com.example.i18n.IndianLanguage
import com.example.model.AiTaskState
import com.example.model.AiTripDay
import com.example.model.AiTripPlan
import com.example.model.BookingCategory
import com.example.model.BookingRecord
import com.example.model.CartDayAlliedSuggestion
import com.example.model.CartItem
import com.example.model.CatalogItem
import com.example.model.DiningSpot
import com.example.model.DiningTier
import com.example.model.SavedItinerary
import com.example.model.TranslatedTextPair
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "TravelViewModel"
private const val STOP_TIMEOUT_MS = 5000L

class TravelViewModel(
    private val firestoreRepo: FirestoreTravelRepository,
    private val aiRepo: AiTripRepository,
    private val currentUserId: String
) : ViewModel() {

    val cartState: StateFlow<UiState<List<CartItem>>> = firestoreRepo.observeCart(currentUserId)
        .map<List<CartItem>, UiState<List<CartItem>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing cart", root)
            emit(UiState.Error(root.localizedMessage ?: "Failed to load cart"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val bookingsState: StateFlow<UiState<List<BookingRecord>>> = firestoreRepo.observeBookings(currentUserId)
        .map<List<BookingRecord>, UiState<List<BookingRecord>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing bookings", root)
            emit(UiState.Error(root.localizedMessage ?: "Failed to load bookings"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val itinerariesState: StateFlow<UiState<List<SavedItinerary>>> = firestoreRepo.observeItineraries(currentUserId)
        .map<List<SavedItinerary>, UiState<List<SavedItinerary>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing itineraries", root)
            emit(UiState.Error(root.localizedMessage ?: "Failed to load saved trips"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    // Explore Filters
    private val _selectedCategory = MutableStateFlow<BookingCategory?>(null)
    val selectedCategory: StateFlow<BookingCategory?> = _selectedCategory.asStateFlow()

    private val _selectedCity = MutableStateFlow("All India")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredCatalog: StateFlow<List<CatalogItem>> = combine(
        _selectedCategory,
        _selectedCity,
        _searchQuery
    ) { category, city, query ->
        IndiaCatalogData.catalogItems.filter { item ->
            val catMatch = category == null || item.category == category
            val cityMatch = city == "All India" || item.city.equals(city, ignoreCase = true)
            val q = query.trim()
            val queryMatch = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.subtitle.contains(q, ignoreCase = true) ||
                item.city.contains(q, ignoreCase = true) ||
                item.badge.contains(q, ignoreCase = true)
            catMatch && cityMatch && queryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), IndiaCatalogData.catalogItems)

    // Catalog AI translations keyed by languageCode -> (itemId -> TranslatedTextPair)
    private val _catalogTranslations = MutableStateFlow<Map<String, Map<String, TranslatedTextPair>>>(emptyMap())
    val catalogTranslations: StateFlow<Map<String, Map<String, TranslatedTextPair>>> = _catalogTranslations.asStateFlow()

    private val _isTranslatingCatalog = MutableStateFlow(false)
    val isTranslatingCatalog: StateFlow<Boolean> = _isTranslatingCatalog.asStateFlow()

    // Trip Planner & Budget State
    private val _tripBudgetInr = MutableStateFlow(18000L)
    val tripBudgetInr: StateFlow<Long> = _tripBudgetInr.asStateFlow()

    private val _plannerDestination = MutableStateFlow("Jaipur & Ranthambore")
    val plannerDestination: StateFlow<String> = _plannerDestination.asStateFlow()

    private val _plannerDates = MutableStateFlow("Any 3 days this month • Flexible")
    val plannerDates: StateFlow<String> = _plannerDates.asStateFlow()

    private val _plannerStyle = MutableStateFlow("Family Comfort")
    val plannerStyle: StateFlow<String> = _plannerStyle.asStateFlow()

    private val _aiPlanState = MutableStateFlow<AiTaskState<AiTripPlan>>(AiTaskState.Idle)
    val aiPlanState: StateFlow<AiTaskState<AiTripPlan>> = _aiPlanState.asStateFlow()

    private val _selectedPlanDays = MutableStateFlow<Set<Int>>(emptySet())
    val selectedPlanDays: StateFlow<Set<Int>> = _selectedPlanDays.asStateFlow()

    private val _cartAlliedSuggestionsState =
        MutableStateFlow<AiTaskState<List<CartDayAlliedSuggestion>>>(AiTaskState.Idle)
    val cartAlliedSuggestionsState: StateFlow<AiTaskState<List<CartDayAlliedSuggestion>>> =
        _cartAlliedSuggestionsState.asStateFlow()

    // Dining Filters & AI Route Food Guide
    private val _selectedDiningTier = MutableStateFlow(DiningTier.ALL)
    val selectedDiningTier: StateFlow<DiningTier> = _selectedDiningTier.asStateFlow()

    private val _fitsBudgetOnly = MutableStateFlow(false)
    val fitsBudgetOnly: StateFlow<Boolean> = _fitsBudgetOnly.asStateFlow()

    private val _aiFoodState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val aiFoodState: StateFlow<AiTaskState<String>> = _aiFoodState.asStateFlow()

    // Snackbar / Status feedback
    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    val cartTotalInr: StateFlow<Long> = cartState.map { state ->
        (state as? UiState.Success)?.data?.sumOf { it.lineTotalInr } ?: 0L
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0L)

    val remainingBudgetInr: StateFlow<Long> = combine(_tripBudgetInr, cartTotalInr) { budget, cart ->
        (budget - cart).coerceAtLeast(0L)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 18000L)

    val filteredDiningSpots: StateFlow<List<DiningSpot>> = combine(
        _selectedDiningTier,
        _selectedCity,
        _fitsBudgetOnly,
        remainingBudgetInr
    ) { tier, city, budgetOnly, remaining ->
        IndiaCatalogData.diningSpots.filter { spot ->
            val tierMatch = tier == DiningTier.ALL || spot.tier == tier
            val cityMatch = city == "All India" || spot.city.equals(city, ignoreCase = true)
            val budgetMatch = !budgetOnly || spot.avgCostForTwoInr <= remaining
            tierMatch && cityMatch && budgetMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), IndiaCatalogData.diningSpots)

    fun selectCategory(category: BookingCategory?) {
        _selectedCategory.value = category
    }

    fun selectCity(city: String) {
        _selectedCity.value = city
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateTripBudget(budgetInr: Long) {
        _tripBudgetInr.value = budgetInr.coerceIn(2000L, 200000L)
    }

    fun updatePlannerDestination(value: String) {
        _plannerDestination.value = value
    }

    fun updatePlannerDates(value: String) {
        _plannerDates.value = value
    }

    fun updatePlannerStyle(value: String) {
        _plannerStyle.value = value
    }

    fun selectDiningTier(tier: DiningTier) {
        _selectedDiningTier.value = tier
    }

    fun toggleFitsBudgetOnly(enabled: Boolean) {
        _fitsBudgetOnly.value = enabled
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun addToCart(item: CatalogItem) {
        viewModelScope.launch {
            val result = firestoreRepo.addCatalogItemToCart(item)
            _actionMessage.value = result.fold(
                onSuccess = { "Added ${item.title} to cart" },
                onFailure = { it.localizedMessage ?: "Failed to add to cart" }
            )
        }
    }

    fun addDiningPassToCart(spot: DiningSpot) {
        viewModelScope.launch {
            val result = firestoreRepo.addDiningToCart(spot)
            _actionMessage.value = result.fold(
                onSuccess = { "Added ${spot.name} meal pass to cart" },
                onFailure = { it.localizedMessage ?: "Failed to add meal pass" }
            )
        }
    }

    fun updateCartQuantity(itemId: String, newQuantity: Long) {
        viewModelScope.launch {
            val result = firestoreRepo.updateCartQuantity(itemId, newQuantity)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update quantity"
            }
        }
    }

    fun removeFromCart(itemId: String) {
        viewModelScope.launch {
            val result = firestoreRepo.removeFromCart(itemId)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to remove item"
            }
        }
    }

    fun checkoutCart(items: List<CartItem>) {
        if (items.isEmpty()) return
        viewModelScope.launch {
            val result = firestoreRepo.checkoutUnifiedCart(items)
            _actionMessage.value = result.fold(
                onSuccess = { count -> "Confirmed $count booking(s)! Check My Tickets & Passes." },
                onFailure = { it.localizedMessage ?: "Checkout failed" }
            )
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            val result = firestoreRepo.cancelBooking(bookingId)
            _actionMessage.value = result.fold(
                onSuccess = { "Booking cancelled" },
                onFailure = { it.localizedMessage ?: "Failed to cancel booking" }
            )
        }
    }

    fun generateBudgetItinerary(language: IndianLanguage) {
        val dest = _plannerDestination.value.trim().ifBlank { "Jaipur & Ranthambore" }
        val dates = _plannerDates.value.trim().ifBlank { "Flexible 3 days" }
        val style = _plannerStyle.value.trim().ifBlank { "Family Comfort" }
        val budget = _tripBudgetInr.value.toInt()

        viewModelScope.launch {
            _aiPlanState.value = AiTaskState.Loading
            val result = aiRepo.generateBudgetItinerary(
                destination = dest,
                budgetInr = budget,
                flexibleDates = dates,
                travelStyle = style,
                language = language
            )
            _aiPlanState.value = result.fold(
                onSuccess = { plan ->
                    _selectedPlanDays.value = plan.days.map { it.dayNumber }.toSet()
                    AiTaskState.Success(plan)
                },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "AI trip optimization failed") }
            )
        }
    }

    fun togglePlanDaySelection(dayNumber: Int) {
        val current = _selectedPlanDays.value
        _selectedPlanDays.value = if (dayNumber in current) current - dayNumber else current + dayNumber
    }

    fun addDayAlliedServiceToCart(day: AiTripDay, category: BookingCategory) {
        val scheduleLabel = "Day ${day.dayNumber} • ${day.locationArea}".take(80)
        val item = when (category) {
            BookingCategory.HOTEL -> CatalogItem(
                id = "ai_hotel_d${day.dayNumber}_${day.city}",
                category = BookingCategory.HOTEL,
                title = day.alliedHotelName,
                subtitle = "${day.alliedHotelProximity} (${day.locationArea})",
                city = day.city,
                scheduleLabel = scheduleLabel,
                priceInr = day.alliedHotelPriceInr.toLong().coerceAtLeast(500L),
                rating = "AI Pick",
                badge = "Day ${day.dayNumber} Stay"
            )
            BookingCategory.DINING -> CatalogItem(
                id = "ai_food_d${day.dayNumber}_${day.city}",
                category = BookingCategory.DINING,
                title = day.alliedFoodName,
                subtitle = "${day.alliedFoodProximity} (${day.locationArea})",
                city = day.city,
                scheduleLabel = scheduleLabel,
                priceInr = day.alliedFoodPriceInr.toLong().coerceAtLeast(100L),
                rating = "AI Pick",
                badge = "Day ${day.dayNumber} Food"
            )
            else -> CatalogItem(
                id = "ai_act_d${day.dayNumber}_${day.city}",
                category = BookingCategory.ATTRACTION,
                title = day.alliedActivityName,
                subtitle = day.plan,
                city = day.city,
                scheduleLabel = scheduleLabel,
                priceInr = day.alliedActivityPriceInr.toLong().coerceAtLeast(100L),
                rating = "AI Pick",
                badge = "Day ${day.dayNumber} Pass"
            )
        }
        addToCart(item)
    }

    fun addSelectedDaysToCart(plan: AiTripPlan) {
        val chosenDays = plan.days.filter { it.dayNumber in _selectedPlanDays.value }
        if (chosenDays.isEmpty()) {
            _actionMessage.value = "Select at least one day to add to your cart."
            return
        }
        val itemsToAdd = chosenDays.flatMap { day ->
            val scheduleLabel = "Day ${day.dayNumber} • ${day.locationArea}".take(80)
            listOf(
                CatalogItem(
                    id = "ai_hotel_d${day.dayNumber}_${day.city}",
                    category = BookingCategory.HOTEL,
                    title = day.alliedHotelName,
                    subtitle = "${day.alliedHotelProximity} (${day.locationArea})",
                    city = day.city,
                    scheduleLabel = scheduleLabel,
                    priceInr = day.alliedHotelPriceInr.toLong().coerceAtLeast(500L),
                    rating = "AI Pick",
                    badge = "Day ${day.dayNumber} Stay"
                ),
                CatalogItem(
                    id = "ai_food_d${day.dayNumber}_${day.city}",
                    category = BookingCategory.DINING,
                    title = day.alliedFoodName,
                    subtitle = "${day.alliedFoodProximity} (${day.locationArea})",
                    city = day.city,
                    scheduleLabel = scheduleLabel,
                    priceInr = day.alliedFoodPriceInr.toLong().coerceAtLeast(100L),
                    rating = "AI Pick",
                    badge = "Day ${day.dayNumber} Food"
                ),
                CatalogItem(
                    id = "ai_act_d${day.dayNumber}_${day.city}",
                    category = BookingCategory.ATTRACTION,
                    title = day.alliedActivityName,
                    subtitle = day.plan,
                    city = day.city,
                    scheduleLabel = scheduleLabel,
                    priceInr = day.alliedActivityPriceInr.toLong().coerceAtLeast(100L),
                    rating = "AI Pick",
                    badge = "Day ${day.dayNumber} Pass"
                )
            )
        }
        viewModelScope.launch {
            val result = firestoreRepo.addCatalogItemsBatchToCart(itemsToAdd)
            _actionMessage.value = result.fold(
                onSuccess = { count -> "Added $count day-wise bookings (Hotel, Food & Passes) to cart!" },
                onFailure = { it.localizedMessage ?: "Failed to add selected days" }
            )
        }
    }

    fun assignCartItemDay(cartItemId: String, dayTag: String, currentCity: String) {
        viewModelScope.launch {
            val label = if (dayTag == "Flexible") "Flexible • $currentCity" else "$dayTag • $currentCity"
            val result = firestoreRepo.updateCartScheduleLabel(cartItemId, label)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to assign day"
            }
        }
    }

    fun suggestAlliedServicesForCart(cartItems: List<CartItem>, language: IndianLanguage) {
        if (cartItems.isEmpty()) {
            _actionMessage.value = "Add at least one booking to your cart first."
            return
        }
        viewModelScope.launch {
            _cartAlliedSuggestionsState.value = AiTaskState.Loading
            val result = aiRepo.suggestAlliedServicesForCart(
                cartItems = cartItems,
                remainingBudgetInr = remainingBudgetInr.value,
                language = language
            )
            _cartAlliedSuggestionsState.value = result.fold(
                onSuccess = { AiTaskState.Success(it) },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "Failed to suggest allied services") }
            )
        }
    }

    fun addSuggestedAlliedServiceToCart(suggestion: CartDayAlliedSuggestion, isHotel: Boolean) {
        val schedule = "${suggestion.dayLabel} • ${suggestion.neighborhoodZone}".take(80)
        val item = if (isHotel) {
            CatalogItem(
                id = "cart_hotel_${suggestion.id}",
                category = BookingCategory.HOTEL,
                title = suggestion.hotelTitle,
                subtitle = "${suggestion.hotelProximity} (${suggestion.neighborhoodZone})",
                city = suggestion.city,
                scheduleLabel = schedule,
                priceInr = suggestion.hotelPriceInr.toLong().coerceAtLeast(500L),
                rating = "AI Match",
                badge = suggestion.dayLabel
            )
        } else {
            CatalogItem(
                id = "cart_food_${suggestion.id}",
                category = BookingCategory.DINING,
                title = suggestion.foodTitle,
                subtitle = "${suggestion.foodProximity} (${suggestion.neighborhoodZone})",
                city = suggestion.city,
                scheduleLabel = schedule,
                priceInr = suggestion.foodPriceInr.toLong().coerceAtLeast(100L),
                rating = "AI Match",
                badge = suggestion.dayLabel
            )
        }
        addToCart(item)
    }

    fun saveCurrentItinerary(language: IndianLanguage) {
        val plan = (_aiPlanState.value as? AiTaskState.Success)?.data ?: return
        viewModelScope.launch {
            val result = firestoreRepo.saveItinerary(
                destination = _plannerDestination.value,
                travelDates = _plannerDates.value,
                travelStyle = _plannerStyle.value,
                languageCode = language.code,
                totalBudgetInr = _tripBudgetInr.value,
                plan = plan
            )
            _actionMessage.value = result.fold(
                onSuccess = { "Saved trip itinerary to your cloud account" },
                onFailure = { it.localizedMessage ?: "Could not save itinerary" }
            )
        }
    }

    fun deleteItinerary(itineraryId: String) {
        viewModelScope.launch {
            val result = firestoreRepo.deleteItinerary(itineraryId)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not delete itinerary"
            }
        }
    }

    fun translateVisibleCatalog(language: IndianLanguage) {
        if (language == IndianLanguage.ENGLISH || _isTranslatingCatalog.value) return
        val items = filteredCatalog.value
        viewModelScope.launch {
            _isTranslatingCatalog.value = true
            val result = aiRepo.translateCatalogItems(items, language)
            result.fold(
                onSuccess = { translated ->
                    val existingForLang = _catalogTranslations.value[language.code].orEmpty()
                    _catalogTranslations.value = _catalogTranslations.value +
                        (language.code to (existingForLang + translated))
                },
                onFailure = {
                    _actionMessage.value = it.localizedMessage ?: "Translation failed"
                }
            )
            _isTranslatingCatalog.value = false
        }
    }

    fun requestAiFoodRecommendations(language: IndianLanguage) {
        val city = if (_selectedCity.value == "All India") _plannerDestination.value else _selectedCity.value
        val tierLabel = when (_selectedDiningTier.value) {
            DiningTier.ALL -> "Balanced Mix (Street Food + Casual Family + Fine Dining)"
            DiningTier.BUDGET_STREET -> "Budget Street Food & Dhabas (₹50–₹250)"
            DiningTier.CASUAL_FAMILY -> "Casual Family Restaurants (₹350–₹900)"
            DiningTier.PREMIUM_FINE -> "Premium Fine Dining (₹1,500+)"
        }
        viewModelScope.launch {
            _aiFoodState.value = AiTaskState.Loading
            val result = aiRepo.suggestRouteFood(
                city = city,
                remainingBudgetInr = remainingBudgetInr.value,
                tierLabel = tierLabel,
                language = language
            )
            _aiFoodState.value = result.fold(
                onSuccess = { AiTaskState.Success(it) },
                onFailure = { AiTaskState.Error(it.localizedMessage ?: "Food guide generation failed") }
            )
        }
    }
}
