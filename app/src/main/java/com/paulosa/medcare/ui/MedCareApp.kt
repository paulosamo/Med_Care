package com.paulosa.medcare.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.paulosa.medcare.data.AppContainer
import com.paulosa.medcare.ui.navigation.Routes
import com.paulosa.medcare.ui.screens.AppointmentsScreen
import com.paulosa.medcare.ui.screens.AuthScreen
import com.paulosa.medcare.ui.screens.BillingScreen
import com.paulosa.medcare.ui.screens.BookAppointmentScreen
import com.paulosa.medcare.ui.screens.DoctorsScreen
import com.paulosa.medcare.ui.screens.EmergencyScreen
import com.paulosa.medcare.ui.screens.HealthProfileScreen
import com.paulosa.medcare.ui.screens.HomeScreen
import com.paulosa.medcare.ui.screens.MedicationsScreen
import com.paulosa.medcare.ui.screens.OnboardingScreen
import com.paulosa.medcare.ui.screens.ProfileScreen
import com.paulosa.medcare.ui.screens.RecordsScreen
import com.paulosa.medcare.ui.viewmodel.AppointmentViewModel
import com.paulosa.medcare.ui.viewmodel.AuthViewModel
import com.paulosa.medcare.ui.viewmodel.BillingViewModel
import com.paulosa.medcare.ui.viewmodel.DoctorViewModel
import com.paulosa.medcare.ui.viewmodel.HomeViewModel
import com.paulosa.medcare.ui.viewmodel.MedCareViewModelFactory
import com.paulosa.medcare.ui.viewmodel.MedicationViewModel
import com.paulosa.medcare.ui.viewmodel.ProfileViewModel
import com.paulosa.medcare.ui.viewmodel.RecordViewModel

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun MedCareApp(
    container: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val authFactory = remember { MedCareViewModelFactory(container) }
    val authViewModel: AuthViewModel = viewModel(factory = authFactory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val user = authState.user
    val startDestination = remember {
        when {
            container.authRepository.currentUser.value != null -> Routes.HOME
            !container.onboardingStore.isComplete() -> Routes.ONBOARDING
            else -> Routes.LOGIN
        }
    }

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    LaunchedEffect(user?.uid, currentRoute) {
        if (currentRoute == null) return@LaunchedEffect
        if (user != null && currentRoute in setOf(Routes.SPLASH, Routes.ONBOARDING, Routes.LOGIN)) {
            navController.navigate(Routes.HOME) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        } else if (user == null && currentRoute !in setOf(Routes.ONBOARDING, Routes.LOGIN, Routes.SPLASH)) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val showBottomBar = user != null && currentRoute in Routes.bottomBarRoutes
    val factory = remember(user?.uid) { MedCareViewModelFactory(container, user) }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                val tabs = listOf(
                    TabItem(Routes.HOME, "Home", Icons.Default.Home),
                    TabItem(Routes.APPOINTMENTS, "Visits", Icons.Default.CalendarMonth),
                    TabItem(Routes.DOCTORS, "Doctors", Icons.Default.LocalHospital),
                    TabItem(Routes.MEDICATIONS, "Meds", Icons.Default.Medication),
                    TabItem(Routes.PROFILE, "Profile", Icons.Default.Person)
                )
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.SPLASH) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onFinished = {
                        container.onboardingStore.markComplete()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.LOGIN) {
                AuthScreen(authViewModel)
            }
            composable(Routes.HOME) {
                val vm: HomeViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = vm,
                    onBook = { navController.navigate(Routes.book()) },
                    onAppointments = { navController.navigate(Routes.APPOINTMENTS) },
                    onRecords = { navController.navigate(Routes.RECORDS) },
                    onMedications = { navController.navigate(Routes.MEDICATIONS) },
                    onBilling = { navController.navigate(Routes.BILLING) },
                    onEmergency = { navController.navigate(Routes.EMERGENCY) },
                    onHealthProfile = { navController.navigate(Routes.HEALTH_PROFILE) }
                )
            }
            composable(Routes.APPOINTMENTS) {
                val vm: AppointmentViewModel = viewModel(factory = factory)
                AppointmentsScreen(vm, onBook = { navController.navigate(Routes.book()) })
            }
            composable(
                route = Routes.BOOK,
                arguments = listOf(navArgument("doctorId") { type = NavType.StringType; defaultValue = "" })
            ) { entry ->
                val vm: AppointmentViewModel = viewModel(factory = factory)
                BookAppointmentScreen(
                    viewModel = vm,
                    preselectedDoctorId = entry.arguments?.getString("doctorId"),
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.DOCTORS) {
                val vm: DoctorViewModel = viewModel(factory = factory)
                DoctorsScreen(vm, onBook = { doctor -> navController.navigate(Routes.book(doctor.id)) })
            }
            composable(Routes.MEDICATIONS) {
                val vm: MedicationViewModel = viewModel(factory = factory)
                MedicationsScreen(vm)
            }
            composable(Routes.PROFILE) {
                val vm: ProfileViewModel = viewModel(factory = factory)
                ProfileScreen(
                    authViewModel = authViewModel,
                    profileViewModel = vm,
                    onHealthProfile = { navController.navigate(Routes.HEALTH_PROFILE) },
                    onRecords = { navController.navigate(Routes.RECORDS) },
                    onBilling = { navController.navigate(Routes.BILLING) }
                )
            }
            composable(Routes.HEALTH_PROFILE) {
                val vm: ProfileViewModel = viewModel(factory = factory)
                HealthProfileScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.RECORDS) {
                val vm: RecordViewModel = viewModel(factory = factory)
                RecordsScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.BILLING) {
                val vm: BillingViewModel = viewModel(factory = factory)
                BillingScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.EMERGENCY) {
                EmergencyScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
