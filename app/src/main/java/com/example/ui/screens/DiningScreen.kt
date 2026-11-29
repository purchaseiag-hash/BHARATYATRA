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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppStrings
import com.example.i18n.IndianLanguage
import com.example.model.AiTaskState
import com.example.model.DiningSpot
import com.example.model.DiningTier
import com.example.ui.components.formatInr
import com.example.ui.theme.EmeraldSavings

@Composable
fun DiningScreen(
    selectedLanguage: IndianLanguage,
    strings: AppStrings,
    selectedTier: DiningTier,
    fitsBudgetOnly: Boolean,
    remainingBudgetInr: Long,
    diningSpots: List<DiningSpot>,
    aiFoodState: AiTaskState<String>,
    onSelectTier: (DiningTier) -> Unit,
    onToggleFitsBudget: (Boolean) -> Unit,
    onRequestAiFoodGuide: () -> Unit,
    onAddMealPassToCart: (DiningSpot) -> Unit
) {
    val tierLabels = mapOf(
        DiningTier.ALL to strings.foodAllFilter,
        DiningTier.BUDGET_STREET to strings.foodStreetFilter,
        DiningTier.CASUAL_FAMILY to strings.foodCasualFilter,
        DiningTier.PREMIUM_FINE to strings.foodFineFilter
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Food Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_indian_dining),
                    contentDescription = strings.tabDining,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x331C1917), Color(0xD91C1917))
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            text = strings.tabDining,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${strings.remainingBudgetLabel}: ${formatInr(remainingBudgetInr)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Easy 3-Tier Dining Filter (Street Food / Casual Family / Fine Dining)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DiningTier.entries) { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { onSelectTier(tier) },
                            label = { Text(tierLabels[tier].orEmpty()) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dining_tier_${tier.name}")
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.fitsBudgetOnly} (≤ ${formatInr(remainingBudgetInr)})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = fitsBudgetOnly,
                            onCheckedChange = onToggleFitsBudget,
                            modifier = Modifier.testTag("dining_budget_switch")
                        )
                    }
                }

                OutlinedButton(
                    onClick = onRequestAiFoodGuide,
                    enabled = aiFoodState !is AiTaskState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("ai_food_guide_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (aiFoodState is AiTaskState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.generatingPlan)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${strings.aiFoodSuggestButton} (${selectedLanguage.nativeName})")
                    }
                }
            }
        }

        // Gemini AI Route Food Guide Response
        when (aiFoodState) {
            is AiTaskState.Success -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.aiFoodSuggestButton,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = aiFoodState.data,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            is AiTaskState.Error -> {
                item {
                    Text(
                        text = aiFoodState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            else -> Unit
        }

        // Dining Cards
        items(diningSpots, key = { it.id }) { spot ->
            val fitsBudget = spot.avgCostForTwoInr <= remainingBudgetInr
            DiningSpotCard(
                spot = spot,
                tierLabel = tierLabels[spot.tier].orEmpty(),
                fitsBudget = fitsBudget,
                reserveLabel = strings.reserveSpotButton,
                onReserve = { onAddMealPassToCart(spot) }
            )
        }
    }
}

@Composable
private fun DiningSpotCard(
    spot: DiningSpot,
    tierLabel: String,
    fitsBudget: Boolean,
    reserveLabel: String,
    onReserve: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dining_card_${spot.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = tierLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (fitsBudget) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Fits remaining budget",
                            tint = EmeraldSavings,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = spot.rating.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = spot.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${spot.city} • ${spot.cuisine}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = spot.signatureDish,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = spot.routeNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatInr(spot.avgCostForTwoInr)} / 2",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )

                Button(
                    onClick = onReserve,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_dining_${spot.id}"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Restaurant,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(reserveLabel)
                }
            }
        }
    }
}
