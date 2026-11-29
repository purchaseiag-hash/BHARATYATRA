package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.DirectionsRailway
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.BookingCategory
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSavings

private data class DashboardDestinationCard(
    val category: BookingCategory,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val containerTint: Color,
    val iconTint: Color,
    val testTag: String
)

@Composable
fun MainDashboard(
    strings: AppStrings,
    selectedCategory: BookingCategory?,
    onSelectCategory: (BookingCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val destinations = listOf(
        DashboardDestinationCard(
            category = BookingCategory.FLIGHT,
            title = strings.catFlight,
            subtitle = "From ₹3,890",
            icon = Icons.Filled.FlightTakeoff,
            containerTint = MaterialTheme.colorScheme.secondaryContainer,
            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
            testTag = "dashboard_card_flight"
        ),
        DashboardDestinationCard(
            category = BookingCategory.TRAIN,
            title = strings.catTrain,
            subtitle = "Vande Bharat • IRCTC",
            icon = Icons.Filled.DirectionsRailway,
            containerTint = MaterialTheme.colorScheme.primaryContainer,
            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
            testTag = "dashboard_card_train"
        ),
        DashboardDestinationCard(
            category = BookingCategory.HOTEL,
            title = strings.catHotel,
            subtitle = "Havelis & Stays",
            icon = Icons.Filled.KingBed,
            containerTint = MaterialTheme.colorScheme.tertiaryContainer,
            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
            testTag = "dashboard_card_hotel"
        ),
        DashboardDestinationCard(
            category = BookingCategory.ATTRACTION,
            title = strings.catAttraction,
            subtitle = "Zoos, Safari & Parks",
            icon = Icons.Filled.Attractions,
            containerTint = EmeraldContainer,
            iconTint = EmeraldSavings,
            testTag = "dashboard_card_attraction"
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.tabExplore,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (selectedCategory != null) {
                TextButton(
                    onClick = { onSelectCategory(null) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dashboard_show_all_button")
                ) {
                    Text(strings.catAll)
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 560.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    destinations.forEach { card ->
                        DashboardNavCard(
                            item = card,
                            isSelected = selectedCategory == card.category,
                            onClick = {
                                val next = if (selectedCategory == card.category) null else card.category
                                onSelectCategory(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardNavCard(
                            item = destinations[0],
                            isSelected = selectedCategory == destinations[0].category,
                            onClick = {
                                val next = if (selectedCategory == destinations[0].category) null else destinations[0].category
                                onSelectCategory(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardNavCard(
                            item = destinations[1],
                            isSelected = selectedCategory == destinations[1].category,
                            onClick = {
                                val next = if (selectedCategory == destinations[1].category) null else destinations[1].category
                                onSelectCategory(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardNavCard(
                            item = destinations[2],
                            isSelected = selectedCategory == destinations[2].category,
                            onClick = {
                                val next = if (selectedCategory == destinations[2].category) null else destinations[2].category
                                onSelectCategory(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardNavCard(
                            item = destinations[3],
                            isSelected = selectedCategory == destinations[3].category,
                            onClick = {
                                val next = if (selectedCategory == destinations[3].category) null else destinations[3].category
                                onSelectCategory(next)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardNavCard(
    item: DashboardDestinationCard,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isSelected) {
                item.containerTint.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.5.dp
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(item.testTag)
    ) {
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(18.dp),
            border = if (isSelected) BorderStroke(1.5.dp, item.iconTint) else null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = item.containerTint,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (isSelected) item.iconTint else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
