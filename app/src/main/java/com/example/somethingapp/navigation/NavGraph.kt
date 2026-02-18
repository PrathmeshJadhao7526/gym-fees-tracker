package com.example.somethingapp.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.somethingapp.ui.screens.*
import com.example.somethingapp.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    startDestination: String
) {
    val dashboardViewModel: DashboardViewModel = viewModel()
    val memberViewModel: MemberViewModel = viewModel()
    val paymentViewModel: PaymentViewModel = viewModel()
    val planViewModel: PlanViewModel = viewModel()

    val currencySymbol by settingsViewModel.currencySymbol.collectAsStateWithLifecycle()
    val ownerName by settingsViewModel.ownerName.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Splash
        composable(Screen.Splash.route) {
            val isOnboarded by settingsViewModel.onboardingComplete.collectAsStateWithLifecycle()
            SplashScreen(
                onFinished = {
                    val dest = if (isOnboarded) Screen.Dashboard.route else Screen.Onboarding.route
                    navController.navigate(dest) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Onboarding
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                settingsViewModel = settingsViewModel,
                onComplete = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Dashboard
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                dashboardViewModel = dashboardViewModel,
                currencySymbol = currencySymbol,
                ownerName = ownerName,
                onNavigateToMembers = { navController.navigate(Screen.MembersList.route) },
                onNavigateToAddMember = { navController.navigate(Screen.AddEditMember.createRoute()) },
                onNavigateToMemberDetail = { id -> navController.navigate(Screen.MemberDetail.createRoute(id)) },
                onNavigateToRecordPayment = { id -> navController.navigate(Screen.RecordPayment.createRoute(id)) },
                onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                onNavigateToPlans = { navController.navigate(Screen.Plans.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        // Members List
        composable(Screen.MembersList.route) {
            MembersListScreen(
                memberViewModel = memberViewModel,
                currencySymbol = currencySymbol,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMemberDetail = { id -> navController.navigate(Screen.MemberDetail.createRoute(id)) },
                onNavigateToAddMember = { navController.navigate(Screen.AddEditMember.createRoute()) }
            )
        }

        // Member Detail
        composable(
            route = Screen.MemberDetail.route,
            arguments = listOf(navArgument("memberId") { type = NavType.LongType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getLong("memberId") ?: 0L
            MemberDetailScreen(
                memberId = memberId,
                memberViewModel = memberViewModel,
                paymentViewModel = paymentViewModel,
                currencySymbol = currencySymbol,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditMember = { id -> navController.navigate(Screen.AddEditMember.createRoute(id)) }
            )
        }

        // Add/Edit Member
        composable(
            route = Screen.AddEditMember.route,
            arguments = listOf(
                navArgument("memberId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getLong("memberId") ?: 0L
            AddEditMemberScreen(
                memberId = if (memberId > 0) memberId else null,
                memberViewModel = memberViewModel,
                planViewModel = planViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Record Payment (used from Dashboard "Collect" button)
        composable(
            route = Screen.RecordPayment.route,
            arguments = listOf(navArgument("memberId") { type = NavType.LongType })
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getLong("memberId") ?: 0L
            val mwp by memberViewModel.selectedMember.collectAsStateWithLifecycle()
            LaunchedEffect(memberId) { memberViewModel.loadMember(memberId) }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Record Payment") },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                            }
                        }
                    )
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    RecordPaymentSheet(
                        memberId = memberId,
                        memberName = mwp?.member?.name,
                        defaultAmount = mwp?.plan?.amount ?: 0.0,
                        currencySymbol = currencySymbol,
                        paymentViewModel = paymentViewModel,
                        onDismiss = { navController.popBackStack() },
                        onSuccess = { navController.popBackStack() }
                    )
                }
            }
        }

        // Plans
        composable(Screen.Plans.route) {
            PlansScreen(
                planViewModel = planViewModel,
                currencySymbol = currencySymbol,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Reports
        composable(Screen.Reports.route) {
            ReportsScreen(
                paymentViewModel = paymentViewModel,
                memberViewModel = memberViewModel,
                currencySymbol = currencySymbol,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Settings
        composable(Screen.Settings.route) {
            SettingsScreen(
                settingsViewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
