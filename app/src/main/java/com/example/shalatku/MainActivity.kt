package com.example.shalatku

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.shalatku.data.DatabaseProvider
import com.example.shalatku.data.LocationProvider
import com.example.shalatku.data.PrayerRepository
import com.example.shalatku.data.SalatKuSettingsRepository
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.shalatku.navigation.Home
import com.example.shalatku.navigation.PrayerDetail
import com.example.shalatku.navigation.Tasbih
import com.example.shalatku.navigation.Tracker
import com.example.shalatku.ui.screens.PrayerDetailScreen
import com.example.shalatku.ui.theme.ShalatkuTheme
import com.example.shalatku.navigation.Log as LogRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShalatkuTheme {
                ShalatkuApp()
            }
        }
    }
}

// The ViewModel now needs a DAO, a settings repository and a location provider,
// so the default no-arg viewModel() factory no longer works
fun salatKuViewModelFactory(context: Context): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val appContext = context.applicationContext
        SalatKuViewModel(
            dao = DatabaseProvider.getDatabase(appContext).prayerLogDao(),
            settingsRepository = SalatKuSettingsRepository(appContext),
            locationProvider = LocationProvider(appContext),
            repository = PrayerRepository()
        )
    }
}

@Composable
fun ShalatkuApp(
    viewModel: SalatKuViewModel = viewModel(factory = salatKuViewModelFactory(LocalContext.current))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    // Stage 4: ask for location once, then do the first load (with the fallback city if denied)
    val context = LocalContext.current
    var askedPermission by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { viewModel.loadOnStart() }
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted || askedPermission) {
            viewModel.loadOnStart()
        } else {
            askedPermission = true
            permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    // The current destination drives both the selected item and the bar's visibility
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val showBottomBar = destination?.hasRoute<PrayerDetail>() != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = destination?.hasRoute<Home>() == true,
                        onClick = { navController.navigateToTopLevel(Home) },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<Tracker>() == true,
                        onClick = { navController.navigateToTopLevel(Tracker) },
                        icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                        label = { Text("Tracker") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<Tasbih>() == true,
                        onClick = { navController.navigateToTopLevel(Tasbih) },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        label = { Text("Tasbih") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<LogRoute>() == true,
                        onClick = { navController.navigateToTopLevel(LogRoute) },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        label = { Text("Log") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Home> {
                HomeScreen(
                    uiState = uiState,
                    onRefreshPrayerTimes = viewModel::loadPrayerTimes,
                    onLoad = { viewModel.loadPrayers() },
                    onLoadWithError = { viewModel.loadPrayers(shouldFail = true) },
                    onCancel = viewModel::cancelLoading,
                    onSelectMethod = viewModel::setCalculationMethod,
                    onLoadQibla = viewModel::loadQibla,
                    onNextReminder = viewModel::nextReminder
                )
            }
            composable<Tracker> {
                TrackerScreen(
                    prayers = uiState.prayers,
                    donePrayers = uiState.donePrayers,
                    doneCount = uiState.doneCount,
                    onToggle = viewModel::togglePrayer,
                    onClear = viewModel::clearPrayers,
                    onPrayerClick = { name -> navController.navigate(PrayerDetail(name)) }
                )
            }
            composable<Tasbih> {
                TasbihScreen(
                    count = uiState.tasbihCount,
                    rounds = uiState.completedRounds,
                    roundSize = uiState.roundSize,
                    roundSizeOptions = uiState.roundSizeOptions,
                    onSelectRoundSize = viewModel::setRoundSize,
                    onIncrement = viewModel::incrementTasbih,
                    onReset = viewModel::resetTasbih
                )
            }
            composable<LogRoute> {
                LogScreen(cells = sampleLog)
            }
            composable<PrayerDetail> { backStackEntry ->
                val route = backStackEntry.toRoute<PrayerDetail>()
                PrayerDetailScreen(
                    prayer = getPrayerByName(uiState, route.name),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

// Helper: find a Prayer by name in the current uiState
fun getPrayerByName(uiState: SalatKuUiState, name: String): Prayer? =
    uiState.prayers.find { it.name == name }

// Switch between top-level destinations without piling up the back stack
private fun NavController.navigateToTopLevel(route: Any) {
    navigate(route) {
        popUpTo(Home) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
