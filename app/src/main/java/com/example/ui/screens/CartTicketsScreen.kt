package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.i18n.IndianLanguage
import com.example.model.AiTaskState
import com.example.model.BookingCategory
import com.example.model.BookingRecord
import com.example.model.BookingStatus
import com.example.model.CartDayAlliedSuggestion
import com.example.model.CartItem
import com.example.model.UiState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.formatInr
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSavings
import com.example.ui.theme.RubyAlert
import com.example.ui.theme.RubyContainer

private val dayAssignmentOptions = listOf("Day 1", "Day 2", "Day 3", "Day 4", "Flexible")

@Composable
fun CartTicketsScreen(
    selectedLanguage: IndianLanguage,
    strings: AppStrings,
    cartState: UiState<List<CartItem>>,
    bookingsState: UiState<List<BookingRecord>>,
    cartAlliedSuggestionsState: AiTaskState<List<CartDayAlliedSuggestion>>,
    onUpdateQuantity: (String, Long) -> Unit,
    onAssignCartItemDay: (String, String, String) -> Unit,
    onSuggestAlliedForCart: (List<CartItem>) -> Unit,
    onAddSuggestedAllied: (CartDayAlliedSuggestion, Boolean) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onCheckoutAll: (List<CartItem>) -> Unit,
    onCancelBooking: (String) -> Unit
) {
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedSegment == 0,
                onClick = { selectedSegment = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("segment_unified_cart")
            ) {
                val count = (cartState as? UiState.Success)?.data?.sumOf { it.quantity } ?: 0L
                Text("${strings.unifiedCartTitle} ($count)")
            }
            SegmentedButton(
                selected = selectedSegment == 1,
                onClick = { selectedSegment = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("segment_my_tickets")
            ) {
                val count = (bookingsState as? UiState.Success)?.data?.size ?: 0
                Text("${strings.myTicketsTitle} ($count)")
            }
        }

        Spacer(Modifier.height(12.dp))

        if (selectedSegment == 0) {
            UnifiedCartList(
                selectedLanguage = selectedLanguage,
                strings = strings,
                cartState = cartState,
                cartAlliedSuggestionsState = cartAlliedSuggestionsState,
                onUpdateQuantity = onUpdateQuantity,
                onAssignCartItemDay = onAssignCartItemDay,
                onSuggestAlliedForCart = onSuggestAlliedForCart,
                onAddSuggestedAllied = onAddSuggestedAllied,
                onRemoveCartItem = onRemoveCartItem,
                onCheckoutAll = { items ->
                    onCheckoutAll(items)
                    selectedSegment = 1
                }
            )
        } else {
            ConfirmedTicketsList(
                strings = strings,
                bookingsState = bookingsState,
                onCancelBooking = onCancelBooking
            )
        }
    }
}

@Composable
private fun UnifiedCartList(
    selectedLanguage: IndianLanguage,
    strings: AppStrings,
    cartState: UiState<List<CartItem>>,
    cartAlliedSuggestionsState: AiTaskState<List<CartDayAlliedSuggestion>>,
    onUpdateQuantity: (String, Long) -> Unit,
    onAssignCartItemDay: (String, String, String) -> Unit,
    onSuggestAlliedForCart: (List<CartItem>) -> Unit,
    onAddSuggestedAllied: (CartDayAlliedSuggestion, Boolean) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onCheckoutAll: (List<CartItem>) -> Unit
) {
    when (cartState) {
        is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        is UiState.Error -> Text(cartState.message, color = MaterialTheme.colorScheme.error)
        is UiState.Success -> {
            val items = cartState.data
            if (items.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCartCheckout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(strings.emptyCartTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(strings.emptyCartHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                val subtotal = items.sumOf { it.lineTotalInr }
                val serviceFee = (subtotal * 0.02).toLong().coerceAtLeast(15L)
                val grandTotal = subtotal + serviceFee

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // AI Day-Wise Geographical Allied Services Suggestion Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "AI Day-Wise Allied Hotels & Food",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Match nearby stays and dining to your cart's cities and day schedule.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = { onSuggestAlliedForCart(items) },
                                    enabled = cartAlliedSuggestionsState !is AiTaskState.Loading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("cart_suggest_allied_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (cartAlliedSuggestionsState is AiTaskState.Loading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(strings.generatingPlan)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Suggest Nearby Hotels & Food (${selectedLanguage.nativeName})")
                                    }
                                }

                                when (cartAlliedSuggestionsState) {
                                    is AiTaskState.Error -> {
                                        Text(
                                            text = cartAlliedSuggestionsState.message,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    is AiTaskState.Success -> {
                                        cartAlliedSuggestionsState.data.forEach { suggestion ->
                                            CartAlliedSuggestionCard(
                                                suggestion = suggestion,
                                                onAddHotel = { onAddSuggestedAllied(suggestion, true) },
                                                onAddFood = { onAddSuggestedAllied(suggestion, false) }
                                            )
                                        }
                                    }

                                    else -> Unit
                                }
                            }
                        }
                    }

                    // Cart Items with Interactive Day-Wise Assignment
                    items(items, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cart_item_${item.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CategoryBadge(
                                        category = item.categoryEnum,
                                        label = categoryLabelFor(item.categoryEnum, strings)
                                    )
                                    IconButton(
                                        onClick = { onRemoveCartItem(item.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${item.city} • ${item.scheduleLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)

                                Spacer(Modifier.height(8.dp))

                                // Day-wise assignment chips
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(dayAssignmentOptions) { dayOpt ->
                                        val isCurrentDay = item.scheduleLabel.startsWith(dayOpt, ignoreCase = true)
                                        FilterChip(
                                            selected = isCurrentDay,
                                            onClick = { onAssignCartItemDay(item.id, dayOpt, item.city) },
                                            label = { Text(dayOpt, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("assign_day_${item.id}_$dayOpt")
                                        )
                                    }
                                }

                                Spacer(Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onUpdateQuantity(item.id, item.quantity - 1L) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                                        }
                                        Text(
                                            text = item.quantity.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )
                                        IconButton(
                                            onClick = { onUpdateQuantity(item.id, item.quantity + 1L) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                                        }
                                    }

                                    Text(
                                        text = formatInr(item.lineTotalInr),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Subtotal (${items.size} items)", style = MaterialTheme.typography.bodyMedium)
                                    Text(formatInr(subtotal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Unified Platform & GST (2%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatInr(serviceFee), style = MaterialTheme.typography.bodySmall)
                                }
                                HorizontalDivider()
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(strings.totalPayable, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(formatInr(grandTotal), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                                }

                                Spacer(Modifier.height(4.dp))

                                Button(
                                    onClick = { onCheckoutAll(items) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("unified_checkout_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.checkoutButton, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartAlliedSuggestionCard(
    suggestion: CartDayAlliedSuggestion,
    onAddHotel: () -> Unit,
    onAddFood: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_allied_card_${suggestion.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${suggestion.dayLabel} • ${suggestion.city} (${suggestion.neighborhoodZone})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            if (suggestion.rationale.isNotBlank()) {
                Text(
                    text = suggestion.rationale,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Hotel, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(suggestion.hotelTitle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text(suggestion.hotelProximity, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                    onClick = onAddHotel,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_cart_allied_hotel_${suggestion.id}")
                ) {
                    Text("+ ₹${suggestion.hotelPriceInr}", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(suggestion.foodTitle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text(suggestion.foodProximity, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                    onClick = onAddFood,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_cart_allied_food_${suggestion.id}")
                ) {
                    Text("+ ₹${suggestion.foodPriceInr}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ConfirmedTicketsList(
    strings: AppStrings,
    bookingsState: UiState<List<BookingRecord>>,
    onCancelBooking: (String) -> Unit
) {
    when (bookingsState) {
        is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        is UiState.Error -> Text(bookingsState.message, color = MaterialTheme.colorScheme.error)
        is UiState.Success -> {
            val bookings = bookingsState.data
            if (bookings.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ConfirmationNumber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(strings.emptyTicketsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bookings, key = { it.id }) { booking ->
                        val isConfirmed = booking.statusEnum == BookingStatus.CONFIRMED
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ticket_card_${booking.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CategoryBadge(
                                        category = booking.categoryEnum,
                                        label = categoryLabelFor(booking.categoryEnum, strings)
                                    )

                                    Surface(
                                        color = if (isConfirmed) EmeraldContainer else RubyContainer,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = if (isConfirmed) strings.statusConfirmed else strings.statusCancelled,
                                            color = if (isConfirmed) EmeraldSavings else RubyAlert,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(booking.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(booking.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${booking.city} • ${booking.scheduleLabel}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)

                                HorizontalDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.QrCode2,
                                            contentDescription = "Booking QR Code",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text("PNR / Pass", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(booking.pnrCode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Qty: ${booking.quantity}", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            text = formatInr(booking.totalPriceInr),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (isConfirmed) {
                                    OutlinedButton(
                                        onClick = { onCancelBooking(booking.id) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("cancel_booking_${booking.id}"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(strings.cancelTicket, color = RubyAlert)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun categoryLabelFor(category: BookingCategory, strings: AppStrings): String = when (category) {
    BookingCategory.TRAIN -> strings.catTrain
    BookingCategory.FLIGHT -> strings.catFlight
    BookingCategory.HOTEL -> strings.catHotel
    BookingCategory.MOVIE -> strings.catMovie
    BookingCategory.EVENT -> strings.catEvent
    BookingCategory.ATTRACTION -> strings.catAttraction
    BookingCategory.DINING -> strings.tabDining
}
