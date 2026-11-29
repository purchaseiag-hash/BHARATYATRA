package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.i18n.IndianLanguage
import com.example.model.AiTaskState
import com.example.model.AiTripDay
import com.example.model.AiTripPlan
import com.example.model.BookingCategory
import com.example.model.SavedItinerary
import com.example.model.UiState
import com.example.ui.components.formatInr
import com.example.ui.theme.EmeraldSavings
import kotlin.math.roundToLong

private val presetCircuits = listOf(
    "Jaipur & Ranthambore",
    "Puri, Konark & Bhubaneswar",
    "Varanasi & Prayagraj",
    "Kochi & Munnar",
    "Delhi & Agra Heritage"
)

private val presetDates = listOf(
    "Any 3 days this month • Flexible",
    "Mid-week Saver (Tue–Thu)",
    "Long Weekend (Fri–Sun)",
    "5 Days Flexible • Next Month"
)

private val travelStyles = listOf(
    "Budget Backpacker",
    "Family Comfort",
    "Wildlife & Heritage",
    "Spiritual Circuit",
    "Luxury Palace"
)

@Composable
fun TripPlannerScreen(
    selectedLanguage: IndianLanguage,
    strings: AppStrings,
    destination: String,
    budgetInr: Long,
    remainingBudgetInr: Long,
    flexibleDates: String,
    travelStyle: String,
    aiPlanState: AiTaskState<AiTripPlan>,
    selectedPlanDays: Set<Int>,
    savedItinerariesState: UiState<List<SavedItinerary>>,
    onDestinationChange: (String) -> Unit,
    onBudgetChange: (Long) -> Unit,
    onDatesChange: (String) -> Unit,
    onStyleChange: (String) -> Unit,
    onBuildAiPlan: () -> Unit,
    onTogglePlanDay: (Int) -> Unit,
    onAddDayAlliedService: (AiTripDay, BookingCategory) -> Unit,
    onAddSelectedDaysToCart: (AiTripPlan) -> Unit,
    onSavePlan: () -> Unit,
    onDeleteItinerary: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.tabPlanner,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${strings.plannerSubtitle} • ${selectedLanguage.nativeName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = destination,
                        onValueChange = onDestinationChange,
                        label = { Text(strings.destinationLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_destination_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presetCircuits) { circuit ->
                            FilterChip(
                                selected = destination == circuit,
                                onClick = { onDestinationChange(circuit) },
                                label = { Text(circuit) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    // Total INR Budget Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.budgetLabel,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = formatInr(budgetInr),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Slider(
                            value = budgetInr.toFloat(),
                            onValueChange = { onBudgetChange((it / 500f).roundToLong() * 500L) },
                            valueRange = 3000f..100000f,
                            modifier = Modifier.testTag("planner_budget_slider")
                        )
                        Text(
                            text = "${strings.remainingBudgetLabel}: ${formatInr(remainingBudgetInr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSavings,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Flexible Dates
                    Text(
                        text = strings.flexibleDatesLabel,
                        style = MaterialTheme.typography.titleSmall
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presetDates) { dateOption ->
                            FilterChip(
                                selected = flexibleDates == dateOption,
                                onClick = { onDatesChange(dateOption) },
                                label = { Text(dateOption) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    // Travel Style
                    Text(
                        text = strings.travelStyleLabel,
                        style = MaterialTheme.typography.titleSmall
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(travelStyles) { style ->
                            FilterChip(
                                selected = travelStyle == style,
                                onClick = { onStyleChange(style) },
                                label = { Text(style) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    Button(
                        onClick = onBuildAiPlan,
                        enabled = aiPlanState !is AiTaskState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("build_ai_plan_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (aiPlanState is AiTaskState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(strings.generatingPlan)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.buildAiPlanButton)
                        }
                    }
                }
            }
        }

        // AI Generated Plan Result with Day-Wise Selection & Geographic Allied Services
        when (aiPlanState) {
            is AiTaskState.Error -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiPlanState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            is AiTaskState.Success -> {
                val plan = aiPlanState.data
                item {
                    AiGeneratedPlanCard(
                        plan = plan,
                        selectedPlanDays = selectedPlanDays,
                        saveLabel = strings.saveItinerary,
                        onTogglePlanDay = onTogglePlanDay,
                        onAddDayAlliedService = onAddDayAlliedService,
                        onAddSelectedDaysToCart = { onAddSelectedDaysToCart(plan) },
                        onSavePlan = onSavePlan
                    )
                }
            }

            else -> Unit
        }

        // Saved Cloud Itineraries Section
        item {
            Text(
                text = strings.savedItinerariesTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        when (savedItinerariesState) {
            is UiState.Loading -> {
                item {
                    CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                }
            }

            is UiState.Error -> {
                item {
                    Text(
                        text = savedItinerariesState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            is UiState.Success -> {
                if (savedItinerariesState.data.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Build an AI itinerary above and tap '${strings.saveItinerary}' to store it here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(savedItinerariesState.data, key = { it.id }) { saved ->
                        SavedItineraryCard(
                            itinerary = saved,
                            onDelete = { onDeleteItinerary(saved.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiGeneratedPlanCard(
    plan: AiTripPlan,
    selectedPlanDays: Set<Int>,
    saveLabel: String,
    onTogglePlanDay: (Int) -> Unit,
    onAddDayAlliedService: (AiTripDay, BookingCategory) -> Unit,
    onAddSelectedDaysToCart: () -> Unit,
    onSavePlan: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_plan_result_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.tripTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = EmeraldSavings,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = formatInr(plan.estimatedTotalInr.toLong()),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = plan.summary,
                style = MaterialTheme.typography.bodyMedium
            )

            // Cost Breakdown Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CostChip("Transit", plan.transportCostInr, Modifier.weight(1f))
                CostChip("Stay", plan.stayCostInr, Modifier.weight(1f))
                CostChip("Food", plan.foodCostInr, Modifier.weight(1f))
                CostChip("Passes", plan.attractionCostInr, Modifier.weight(1f))
            }

            if (plan.moneySavingTip.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Savings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = plan.moneySavingTip,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Select Days & Geographically Matched Allied Services",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            plan.days.forEach { day ->
                val isSelected = day.dayNumber in selectedPlanDays
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("planner_day_card_${day.dayNumber}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onTogglePlanDay(day.dayNumber) },
                                modifier = Modifier.testTag("planner_day_checkbox_${day.dayNumber}")
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = day.dayTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${day.city} • ${day.locationArea}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                text = formatInr(day.estimatedCostInr.toLong()),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = day.plan,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        AlliedServiceMiniRow(
                            icon = Icons.Filled.Hotel,
                            label = "Stay: ${day.alliedHotelName}",
                            proximity = day.alliedHotelProximity,
                            priceInr = day.alliedHotelPriceInr,
                            onAddClick = { onAddDayAlliedService(day, BookingCategory.HOTEL) },
                            testTag = "add_day_${day.dayNumber}_hotel"
                        )

                        AlliedServiceMiniRow(
                            icon = Icons.Filled.Restaurant,
                            label = "Food: ${day.alliedFoodName}",
                            proximity = day.alliedFoodProximity,
                            priceInr = day.alliedFoodPriceInr,
                            onAddClick = { onAddDayAlliedService(day, BookingCategory.DINING) },
                            testTag = "add_day_${day.dayNumber}_food"
                        )

                        AlliedServiceMiniRow(
                            icon = Icons.Filled.ConfirmationNumber,
                            label = "Pass: ${day.alliedActivityName}",
                            proximity = day.locationArea,
                            priceInr = day.alliedActivityPriceInr,
                            onAddClick = { onAddDayAlliedService(day, BookingCategory.ATTRACTION) },
                            testTag = "add_day_${day.dayNumber}_activity"
                        )
                    }
                }
            }

            Button(
                onClick = onAddSelectedDaysToCart,
                enabled = selectedPlanDays.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("add_selected_days_to_cart_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AddShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Add Selected Days (${selectedPlanDays.size}) to Unified Cart")
            }

            OutlinedButton(
                onClick = onSavePlan,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("save_itinerary_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.BookmarkAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(saveLabel)
            }
        }
    }
}

@Composable
private fun AlliedServiceMiniRow(
    icon: ImageVector,
    label: String,
    proximity: String,
    priceInr: Int,
    onAddClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (proximity.isNotBlank()) {
                    Text(
                        text = proximity,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TextButton(
                onClick = onAddClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(testTag)
            ) {
                Text("+ ₹$priceInr", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CostChip(label: String, costInr: Int, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "₹$costInr", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SavedItineraryCard(
    itinerary: SavedItinerary,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = itinerary.destination,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${itinerary.travelDates} • ${itinerary.travelStyle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete itinerary",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = "Budget: ${formatInr(itinerary.totalBudgetInr)} • Est: ${formatInr(itinerary.estimatedCostInr)}",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldSavings,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = itinerary.summary,
                style = MaterialTheme.typography.bodySmall
            )
            itinerary.highlights.take(3).forEach { stop ->
                Text(
                    text = "• $stop",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
