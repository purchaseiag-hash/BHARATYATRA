package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.AiTripRepository
import com.example.data.FirestoreTravelRepository
import com.example.firebase.configureAppCheck
import com.example.i18n.IndianLanguage
import com.example.i18n.LanguagePreferences
import com.example.i18n.localizedStrings
import com.example.model.UiState
import com.example.ui.components.BharatYatraTopBar
import com.example.ui.screens.CartTicketsScreen
import com.example.ui.screens.DiningScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.TripPlannerScreen
import com.example.ui.theme.BharatYatraTheme
import com.example.viewmodel.TravelViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class BharatYatraTab {
    EXPLORE,
    PLANNER,
    DINING,
    CART
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Step 1: Configure Firebase App Check with launch intent before UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            BharatYatraTheme {
                BharatYatraApp()
            }
        }
    }
}

@Composable
private fun BharatYatraApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val languagePrefs = remember { LanguagePreferences(context.applicationContext) }
    val selectedLanguage by languagePrefs.selectedLanguage.collectAsStateWithLifecycle(
        initialValue = IndianLanguage.ENGLISH
    )
    val strings = remember(selectedLanguage) { localizedStrings(selectedLanguage) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            selectedLanguage = selectedLanguage,
            strings = strings,
            languagePreferences = languagePrefs,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: TravelViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        TravelViewModel(
                            firestoreRepo = FirestoreTravelRepository(db),
                            aiRepo = AiTripRepository(),
                            currentUserId = uid
                        )
                    }
                }
            )
            AuthenticatedSuperApp(
                viewModel = viewModel,
                selectedLanguage = selectedLanguage,
                strings = strings,
                languagePreferences = languagePrefs,
                onSignOut = {
                    val cm = CredentialManager.create(context)
                    signOut(cm, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedSuperApp(
    viewModel: TravelViewModel,
    selectedLanguage: IndianLanguage,
    strings: com.example.i18n.AppStrings,
    languagePreferences: LanguagePreferences,
    onSignOut: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(BharatYatraTab.EXPLORE) }
    val snackbarHostState = remember { SnackbarHostState() }

    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val itinerariesState by viewModel.itinerariesState.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val catalogItems by viewModel.filteredCatalog.collectAsStateWithLifecycle()
    val catalogTranslations by viewModel.catalogTranslations.collectAsStateWithLifecycle()
    val isTranslatingCatalog by viewModel.isTranslatingCatalog.collectAsStateWithLifecycle()
    val tripBudgetInr by viewModel.tripBudgetInr.collectAsStateWithLifecycle()
    val remainingBudgetInr by viewModel.remainingBudgetInr.collectAsStateWithLifecycle()
    val plannerDestination by viewModel.plannerDestination.collectAsStateWithLifecycle()
    val plannerDates by viewModel.plannerDates.collectAsStateWithLifecycle()
    val plannerStyle by viewModel.plannerStyle.collectAsStateWithLifecycle()
    val aiPlanState by viewModel.aiPlanState.collectAsStateWithLifecycle()
    val selectedPlanDays by viewModel.selectedPlanDays.collectAsStateWithLifecycle()
    val cartAlliedSuggestionsState by viewModel.cartAlliedSuggestionsState.collectAsStateWithLifecycle()
    val selectedDiningTier by viewModel.selectedDiningTier.collectAsStateWithLifecycle()
    val fitsBudgetOnly by viewModel.fitsBudgetOnly.collectAsStateWithLifecycle()
    val diningSpots by viewModel.filteredDiningSpots.collectAsStateWithLifecycle()
    val aiFoodState by viewModel.aiFoodState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    // Return to Explore tab cleanly on system Back from secondary tabs
    BackHandler(enabled = activeTab != BharatYatraTab.EXPLORE) {
        activeTab = BharatYatraTab.EXPLORE
    }

    val cartItemsList = (cartState as? UiState.Success)?.data.orEmpty()
    val cartBadgeCount = cartItemsList.sumOf { it.quantity }.toInt()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                BharatYatraTopBar(
                    selectedLanguage = selectedLanguage,
                    remainingBudgetInr = remainingBudgetInr,
                    strings = strings,
                    languagePreferences = languagePreferences,
                    onSignOutClick = onSignOut
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        BharatYatraTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = { TabIcon(tab, selected, cartBadgeCount) },
                                label = { Text(tabLabel(tab, strings), maxLines = 1) },
                                modifier = Modifier.testTag("nav_tab_${tab.name}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail {
                        BharatYatraTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = { TabIcon(tab, selected, cartBadgeCount) },
                                label = { Text(tabLabel(tab, strings), maxLines = 1) },
                                modifier = Modifier.testTag("rail_tab_${tab.name}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeTab) {
                        BharatYatraTab.EXPLORE -> ExploreScreen(
                            selectedLanguage = selectedLanguage,
                            strings = strings,
                            selectedCategory = selectedCategory,
                            selectedCity = selectedCity,
                            searchQuery = searchQuery,
                            catalogItems = catalogItems,
                            cartItems = cartItemsList,
                            translationsForLanguage = catalogTranslations[selectedLanguage.code].orEmpty(),
                            isTranslating = isTranslatingCatalog,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectCity = viewModel::selectCity,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onTranslateCatalog = { viewModel.translateVisibleCatalog(selectedLanguage) },
                            onAddToCart = viewModel::addToCart,
                            onOpenAiPlanner = { activeTab = BharatYatraTab.PLANNER }
                        )

                        BharatYatraTab.PLANNER -> TripPlannerScreen(
                            selectedLanguage = selectedLanguage,
                            strings = strings,
                            destination = plannerDestination,
                            budgetInr = tripBudgetInr,
                            remainingBudgetInr = remainingBudgetInr,
                            flexibleDates = plannerDates,
                            travelStyle = plannerStyle,
                            aiPlanState = aiPlanState,
                            selectedPlanDays = selectedPlanDays,
                            savedItinerariesState = itinerariesState,
                            onDestinationChange = viewModel::updatePlannerDestination,
                            onBudgetChange = viewModel::updateTripBudget,
                            onDatesChange = viewModel::updatePlannerDates,
                            onStyleChange = viewModel::updatePlannerStyle,
                            onBuildAiPlan = { viewModel.generateBudgetItinerary(selectedLanguage) },
                            onTogglePlanDay = viewModel::togglePlanDaySelection,
                            onAddDayAlliedService = viewModel::addDayAlliedServiceToCart,
                            onAddSelectedDaysToCart = viewModel::addSelectedDaysToCart,
                            onSavePlan = { viewModel.saveCurrentItinerary(selectedLanguage) },
                            onDeleteItinerary = viewModel::deleteItinerary
                        )

                        BharatYatraTab.DINING -> DiningScreen(
                            selectedLanguage = selectedLanguage,
                            strings = strings,
                            selectedTier = selectedDiningTier,
                            fitsBudgetOnly = fitsBudgetOnly,
                            remainingBudgetInr = remainingBudgetInr,
                            diningSpots = diningSpots,
                            aiFoodState = aiFoodState,
                            onSelectTier = viewModel::selectDiningTier,
                            onToggleFitsBudget = viewModel::toggleFitsBudgetOnly,
                            onRequestAiFoodGuide = { viewModel.requestAiFoodRecommendations(selectedLanguage) },
                            onAddMealPassToCart = viewModel::addDiningPassToCart
                        )

                        BharatYatraTab.CART -> CartTicketsScreen(
                            selectedLanguage = selectedLanguage,
                            strings = strings,
                            cartState = cartState,
                            bookingsState = bookingsState,
                            cartAlliedSuggestionsState = cartAlliedSuggestionsState,
                            onUpdateQuantity = viewModel::updateCartQuantity,
                            onAssignCartItemDay = viewModel::assignCartItemDay,
                            onSuggestAlliedForCart = { items ->
                                viewModel.suggestAlliedServicesForCart(items, selectedLanguage)
                            },
                            onAddSuggestedAllied = viewModel::addSuggestedAlliedServiceToCart,
                            onRemoveCartItem = viewModel::removeFromCart,
                            onCheckoutAll = viewModel::checkoutCart,
                            onCancelBooking = viewModel::cancelBooking
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIcon(tab: BharatYatraTab, selected: Boolean, cartCount: Int) {
    val icon = when (tab) {
        BharatYatraTab.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
        BharatYatraTab.PLANNER -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
        BharatYatraTab.DINING -> if (selected) Icons.Filled.Restaurant else Icons.Outlined.Restaurant
        BharatYatraTab.CART -> if (selected) Icons.Filled.ConfirmationNumber else Icons.Outlined.ConfirmationNumber
    }
    if (tab == BharatYatraTab.CART && cartCount > 0) {
        BadgedBox(badge = { Badge { Text(cartCount.toString()) } }) {
            Icon(imageVector = icon, contentDescription = tab.name)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.name)
    }
}

private fun tabLabel(tab: BharatYatraTab, strings: com.example.i18n.AppStrings): String = when (tab) {
    BharatYatraTab.EXPLORE -> strings.tabExplore
    BharatYatraTab.PLANNER -> strings.tabPlanner
    BharatYatraTab.DINING -> strings.tabDining
    BharatYatraTab.CART -> strings.tabCart
}
