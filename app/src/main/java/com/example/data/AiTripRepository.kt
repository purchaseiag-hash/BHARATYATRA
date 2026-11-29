package com.example.data

import android.util.Log
import com.example.i18n.IndianLanguage
import com.example.model.AiTripDay
import com.example.model.AiTripPlan
import com.example.model.CartDayAlliedSuggestion
import com.example.model.CartItem
import com.example.model.CatalogItem
import com.example.model.TranslatedTextPair
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiTripRepository"

class AiTripRepository {

    private val tripPlanSchema = Schema.obj(
        properties = mapOf(
            "tripTitle" to Schema.string(description = "Catchy title in target language"),
            "summary" to Schema.string(description = "Brief overview of cost-optimized plan in target language"),
            "estimatedTotalInr" to Schema.integer(description = "Total estimated INR cost within budget"),
            "transportCostInr" to Schema.integer(description = "Trains/flights/local transit INR estimate"),
            "stayCostInr" to Schema.integer(description = "Hotel/homestay INR estimate"),
            "foodCostInr" to Schema.integer(description = "Street food and dining INR estimate"),
            "attractionCostInr" to Schema.integer(description = "Zoo, safari, museum, movie passes INR estimate"),
            "moneySavingTip" to Schema.string(description = "Practical flexible-date money saving tip in target language"),
            "days" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dayNumber" to Schema.integer(description = "Sequential day number starting from 1"),
                        "dayTitle" to Schema.string(description = "Day heading in target language"),
                        "city" to Schema.string(description = "Primary Indian city for this day"),
                        "locationArea" to Schema.string(description = "Specific neighborhood, ghat, or safari zone for this day"),
                        "plan" to Schema.string(description = "Concise transport and sightseeing plan for this day in target language"),
                        "alliedHotelName" to Schema.string(description = "Geographically matched hotel or stay near locationArea"),
                        "alliedHotelProximity" to Schema.string(description = "Short distance/location note from day activity in target language"),
                        "alliedHotelPriceInr" to Schema.integer(description = "1-night estimated INR price"),
                        "alliedFoodName" to Schema.string(description = "Geographically matched local restaurant or street food hub near locationArea"),
                        "alliedFoodProximity" to Schema.string(description = "Short distance/dish note in target language"),
                        "alliedFoodPriceInr" to Schema.integer(description = "Meal estimated INR price for 2"),
                        "alliedActivityName" to Schema.string(description = "Key attraction, safari, museum, or transit pass for this day"),
                        "alliedActivityPriceInr" to Schema.integer(description = "Estimated pass or ticket INR price"),
                        "estimatedCostInr" to Schema.integer(description = "Estimated total INR cost for this day")
                    )
                ),
                description = "Day-by-day budget-optimized itinerary with geographically matched allied services"
            )
        )
    )

    private val cartAlliedSchema = Schema.obj(
        properties = mapOf(
            "suggestions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dayLabel" to Schema.string(description = "Day label like Day 1, Day 2, etc."),
                        "city" to Schema.string(description = "Target city matching the cart items"),
                        "neighborhoodZone" to Schema.string(description = "Recommended neighborhood or hub near the cart bookings"),
                        "rationale" to Schema.string(description = "Why this hotel and food pairing fits the cart booking geographically in target language"),
                        "hotelTitle" to Schema.string(description = "Recommended nearby hotel name"),
                        "hotelProximity" to Schema.string(description = "Proximity to station/airport/attraction in target language"),
                        "hotelPriceInr" to Schema.integer(description = "Estimated 1-night INR fare"),
                        "foodTitle" to Schema.string(description = "Recommended nearby restaurant or street food spot"),
                        "foodProximity" to Schema.string(description = "Specialty dish and walking distance note in target language"),
                        "foodPriceInr" to Schema.integer(description = "Estimated INR meal price for 2")
                    )
                )
            )
        )
    )

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.string(),
                        "title" to Schema.string(),
                        "subtitle" to Schema.string()
                    )
                )
            )
        )
    )

    private val tripModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = tripPlanSchema
            }
        )
    }

    private val cartAlliedModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = cartAlliedSchema
            }
        )
    }

    private val translationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = translationSchema
            }
        )
    }

    private val foodGuideModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    suspend fun generateBudgetItinerary(
        destination: String,
        budgetInr: Int,
        flexibleDates: String,
        travelStyle: String,
        language: IndianLanguage
    ): Result<AiTripPlan> = try {
        val prompt = """
            You are an expert India TravelTech planner.
            Create a realistic, cost-optimized day-wise Indian trip itinerary for:
            - Destination/Route: $destination
            - Maximum Total Budget: ₹$budgetInr INR (estimatedTotalInr MUST be <= $budgetInr)
            - Flexible Dates: $flexibleDates
            - Travel Style: $travelStyle
            
            GEOGRAPHIC ALLIED SERVICE ASSIGNMENT RULE:
            For EVERY day (3 to 4 days), pick a clear `city` and `locationArea` (e.g., Old City Jaipur, Assi Ghat Varanasi, Nandankanan Highway Bhubaneswar).
            Then assign an `alliedHotelName` + `alliedHotelProximity`, an `alliedFoodName` + `alliedFoodProximity`, and an `alliedActivityName` that are geographically right next to each other so the traveler minimizes commute and stays within ₹$budgetInr.
            
            IMPORTANT LANGUAGE RULE:
            Write ALL descriptive text fields (tripTitle, summary, moneySavingTip, dayTitle, locationArea, plan, alliedHotelProximity, alliedFoodProximity) naturally in ${language.englishName} (${language.nativeName}) using the authentic ${language.scriptHint} script.
        """.trimIndent()

        val response = withTimeout(60_000L) {
            tripModel.generateContent(prompt)
        }
        val rawJson = response.text ?: throw IllegalStateException("Empty AI response.")
        val json = JSONObject(rawJson)
        val daysArr = json.getJSONArray("days")
        val days = (0 until daysArr.length()).map { i ->
            val dayObj = daysArr.getJSONObject(i)
            AiTripDay(
                dayNumber = dayObj.optInt("dayNumber", i + 1),
                dayTitle = dayObj.getString("dayTitle"),
                city = dayObj.optString("city", destination),
                locationArea = dayObj.optString("locationArea", destination),
                plan = dayObj.getString("plan"),
                alliedHotelName = dayObj.optString("alliedHotelName", "Value Heritage Stay"),
                alliedHotelProximity = dayObj.optString("alliedHotelProximity", "Near main transit hub"),
                alliedHotelPriceInr = dayObj.optInt("alliedHotelPriceInr", 2200),
                alliedFoodName = dayObj.optString("alliedFoodName", "Local Route Kitchen"),
                alliedFoodProximity = dayObj.optString("alliedFoodProximity", "Walking distance"),
                alliedFoodPriceInr = dayObj.optInt("alliedFoodPriceInr", 350),
                alliedActivityName = dayObj.optString("alliedActivityName", "Local Heritage Pass"),
                alliedActivityPriceInr = dayObj.optInt("alliedActivityPriceInr", 250),
                estimatedCostInr = dayObj.optInt("estimatedCostInr", 0)
            )
        }
        Result.success(
            AiTripPlan(
                tripTitle = json.getString("tripTitle"),
                summary = json.getString("summary"),
                estimatedTotalInr = json.optInt("estimatedTotalInr", budgetInr),
                transportCostInr = json.optInt("transportCostInr", 0),
                stayCostInr = json.optInt("stayCostInr", 0),
                foodCostInr = json.optInt("foodCostInr", 0),
                attractionCostInr = json.optInt("attractionCostInr", 0),
                moneySavingTip = json.optString("moneySavingTip", ""),
                days = days
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to generate budget itinerary", e)
        Result.failure(e)
    }

    suspend fun suggestAlliedServicesForCart(
        cartItems: List<CartItem>,
        remainingBudgetInr: Long,
        language: IndianLanguage
    ): Result<List<CartDayAlliedSuggestion>> = try {
        val cartSummary = cartItems.joinToString("\n") { item ->
            "- [${item.category}] ${item.title} | City: ${item.city} | Day/Schedule: ${item.scheduleLabel} | ₹${item.lineTotalInr}"
        }
        val prompt = """
            Analyze the user's current Unified Booking Cart and geographically assign allied Hotels and Food stops by day so everything clusters cleanly around their booked stations, airports, venues, or parks.
            
            Current Cart Items:
            $cartSummary
            Remaining Budget: ₹$remainingBudgetInr INR
            
            For each distinct day or city in the cart (up to 4 entries), suggest:
            - `dayLabel` (e.g. "Day 1", "Day 2")
            - `city` and `neighborhoodZone` matching the cart booking's location
            - A nearby `hotelTitle` + `hotelProximity` + `hotelPriceInr`
            - A nearby `foodTitle` + `foodProximity` + `foodPriceInr`
            - `rationale` explaining how this hotel & food pairing minimizes travel time from the booked item.
            
            Write `rationale`, `hotelProximity`, `foodProximity`, and `neighborhoodZone` naturally in ${language.englishName} (${language.nativeName}) using ${language.scriptHint} script.
        """.trimIndent()

        val response = withTimeout(60_000L) {
            cartAlliedModel.generateContent(prompt)
        }
        val rawJson = response.text ?: throw IllegalStateException("Empty cart allied response.")
        val json = JSONObject(rawJson)
        val arr = json.getJSONArray("suggestions")
        val list = (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            CartDayAlliedSuggestion(
                id = "allied_${i}_${obj.optString("city", "india").lowercase().replace(Regex("[^a-z0-9]"), "_")}",
                dayLabel = obj.optString("dayLabel", "Day ${i + 1}"),
                city = obj.optString("city", "India"),
                neighborhoodZone = obj.optString("neighborhoodZone", ""),
                rationale = obj.optString("rationale", ""),
                hotelTitle = obj.optString("hotelTitle", "Nearby Stay"),
                hotelProximity = obj.optString("hotelProximity", ""),
                hotelPriceInr = obj.optInt("hotelPriceInr", 2000),
                foodTitle = obj.optString("foodTitle", "Nearby Local Dining"),
                foodProximity = obj.optString("foodProximity", ""),
                foodPriceInr = obj.optInt("foodPriceInr", 350)
            )
        }
        Result.success(list)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to suggest allied services for cart", e)
        Result.failure(e)
    }

    suspend fun translateCatalogItems(
        items: List<CatalogItem>,
        language: IndianLanguage
    ): Result<Map<String, TranslatedTextPair>> = try {
        if (language == IndianLanguage.ENGLISH || items.isEmpty()) {
            return Result.success(emptyMap())
        }
        val payloadList = items.take(12).joinToString("\n") { item ->
            """{"id":"${item.id}","title":"${item.title.replace("\"", "'")}","subtitle":"${item.subtitle.replace("\"", "'")}"}"""
        }
        val prompt = """
            Translate each item's "title" and "subtitle" accurately into ${language.englishName} (${language.nativeName}) in ${language.scriptHint} script.
            Keep train numbers, flight codes, and city names clear and natural. Preserve each exact "id".
            Items:
            $payloadList
        """.trimIndent()

        val response = withTimeout(60_000L) {
            translationModel.generateContent(prompt)
        }
        val rawJson = response.text ?: throw IllegalStateException("Empty translation response.")
        val json = JSONObject(rawJson)
        val arr = json.getJSONArray("items")
        val resultMap = mutableMapOf<String, TranslatedTextPair>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            resultMap[obj.getString("id")] = TranslatedTextPair(
                title = obj.getString("title"),
                subtitle = obj.getString("subtitle")
            )
        }
        Result.success(resultMap)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to translate catalog items", e)
        Result.failure(e)
    }

    suspend fun suggestRouteFood(
        city: String,
        remainingBudgetInr: Long,
        tierLabel: String,
        language: IndianLanguage
    ): Result<String> = try {
        val prompt = """
            Suggest 3 authentic, well-rated local food stops in or along the travel route for $city, India.
            Dining tier preference: $tierLabel.
            Remaining user trip budget: ₹$remainingBudgetInr INR.
            Include dish names, approximate INR price for two, and why it fits the route.
            Respond concisely in ${language.englishName} (${language.nativeName}) using ${language.scriptHint} script.
        """.trimIndent()

        val response = withTimeout(45_000L) {
            foodGuideModel.generateContent(prompt)
        }
        val text = response.text?.trim()
            ?: throw IllegalStateException("Empty food guide response.")
        Result.success(text)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to generate route food guide", e)
        Result.failure(e)
    }
}
