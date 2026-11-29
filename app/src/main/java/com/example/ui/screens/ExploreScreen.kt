package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.IndiaCatalogData
import com.example.i18n.AppStrings
import com.example.i18n.IndianLanguage
import com.example.model.BookingCategory
import com.example.model.CartItem
import com.example.model.CatalogItem
import com.example.model.TranslatedTextPair
import com.example.ui.components.CategoryBadge
import com.example.ui.components.MainDashboard
import com.example.ui.components.formatInr
import com.example.ui.theme.EmeraldSavings

@Composable
fun ExploreScreen(
    selectedLanguage: IndianLanguage,
    strings: AppStrings,
    selectedCategory: BookingCategory?,
    selectedCity: String,
    searchQuery: String,
    catalogItems: List<CatalogItem>,
    cartItems: List<CartItem>,
    translationsForLanguage: Map<String, TranslatedTextPair>,
    isTranslating: Boolean,
    onSelectCategory: (BookingCategory?) -> Unit,
    onSelectCity: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTranslateCatalog: () -> Unit,
    onAddToCart: (CatalogItem) -> Unit,
    onOpenAiPlanner: () -> Unit
) {
    val categoryLabels = mapOf(
        null to strings.catAll,
        BookingCategory.TRAIN to strings.catTrain,
        BookingCategory.FLIGHT to strings.catFlight,
        BookingCategory.HOTEL to strings.catHotel,
        BookingCategory.MOVIE to strings.catMovie,
        BookingCategory.EVENT to strings.catEvent,
        BookingCategory.ATTRACTION to strings.catAttraction
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_india_hero),
                    contentDescription = strings.welcomeTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xD91C1917), Color(0x401C1917))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.welcomeTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.exploreSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF5EFE6),
                            maxLines = 2
                        )
                        Button(
                            onClick = onOpenAiPlanner,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("hero_ai_planner_button"),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(strings.tabPlanner, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Main Dashboard Card-Based Navigation (Flights, Trains, Hotels, Attractions)
        item {
            MainDashboard(
                strings = strings,
                selectedCategory = selectedCategory,
                onSelectCategory = onSelectCategory
            )
        }

        // Search + Gemini Dynamic Translation CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(strings.searchPlaceholder) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = strings.searchPlaceholder)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input")
                )

                if (selectedLanguage != IndianLanguage.ENGLISH) {
                    OutlinedButton(
                        onClick = onTranslateCatalog,
                        enabled = !isTranslating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("translate_catalog_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isTranslating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.translatingLabel)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("${strings.translateWithGemini} (${selectedLanguage.nativeName})")
                        }
                    }
                }
            }
        }

        // Unified Category Tabs (Yatra Transport & Stays + BookMyShow Movies, Events & Safari Passes)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${strings.transportAndStays} • ${strings.entertainmentAndPasses}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val orderedCategories = listOf(
                        null,
                        BookingCategory.TRAIN,
                        BookingCategory.FLIGHT,
                        BookingCategory.HOTEL,
                        BookingCategory.MOVIE,
                        BookingCategory.EVENT,
                        BookingCategory.ATTRACTION
                    )
                    items(orderedCategories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            label = { Text(categoryLabels[category].orEmpty()) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("category_chip_${category?.wireValue ?: "ALL"}")
                        )
                    }
                }
            }
        }

        // Indian Cities Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IndiaCatalogData.cities) { city ->
                    FilterChip(
                        selected = selectedCity == city,
                        onClick = { onSelectCity(city) },
                        leadingIcon = if (city != "All India") {
                            {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        label = { Text(city) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("city_chip_$city")
                    )
                }
            }
        }

        // Featured Wildlife Safari Spotlight Card when viewing All or Attractions
        if (selectedCategory == null || selectedCategory == BookingCategory.ATTRACTION) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_safari_pass),
                            contentDescription = strings.catAttraction,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.catAttraction,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Nandankanan Zoo, Ranthambore Safari, Amber Fort & Victoria Memorial QR Passes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Catalog Cards
        items(catalogItems, key = { it.id }) { item ->
            val translated = translationsForLanguage[item.id]
            val displayTitle = translated?.title ?: item.title
            val displaySubtitle = translated?.subtitle ?: item.subtitle
            val cartCount = cartItems.firstOrNull { it.id == "cat_${item.id}" }?.quantity ?: 0L
            val categoryLabel = categoryLabels[item.category] ?: item.category.name

            CatalogBookingCard(
                item = item,
                displayTitle = displayTitle,
                displaySubtitle = displaySubtitle,
                categoryLabel = categoryLabel,
                cartCount = cartCount,
                addLabel = strings.addToCart,
                addedLabel = strings.addedBadge,
                onAddToCart = { onAddToCart(item) }
            )
        }
    }
}

@Composable
private fun CatalogBookingCard(
    item: CatalogItem,
    displayTitle: String,
    displaySubtitle: String,
    categoryLabel: String,
    cartCount: Long,
    addLabel: String,
    addedLabel: String,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("catalog_card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(category = item.category, label = categoryLabel)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = item.badge,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = item.rating,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = displaySubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${item.city} • ${item.scheduleLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatInr(item.priceInr),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (cartCount > 0) {
                        Text(
                            text = "$addedLabel ($cartCount)",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSavings,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = onAddToCart,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_to_cart_${item.id}"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(addLabel)
                }
            }
        }
    }
}
