package com.renterutilities.pay.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.renterutilities.pay.data.AppContainer
import com.renterutilities.pay.ui.navigation.Routes
import com.renterutilities.pay.ui.screens.HomeScreen
import com.renterutilities.pay.ui.screens.LoginScreen
import com.renterutilities.pay.ui.screens.PayUtilityScreen
import com.renterutilities.pay.ui.screens.ReceiptScreen
import com.renterutilities.pay.ui.viewmodel.AppViewModel
import com.renterutilities.pay.ui.viewmodel.AppViewModelFactory

@Composable
fun RenterUtilitiesApp(container: AppContainer) {
    val navController = rememberNavController()
    val factory = AppViewModelFactory(container.tenantRepository)
    val appViewModel: AppViewModel = viewModel(factory = factory)
    val session by appViewModel.session.collectAsState()

    val startDestination = if (session == null) Routes.LOGIN else Routes.HOME

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = { email, password, leaseCode ->
                    appViewModel.login(email, password, leaseCode) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                },
                isLoading = appViewModel.isLoading,
                errorMessage = appViewModel.errorMessage,
            )
        }
        composable(Routes.HOME) {
            val currentSession = session ?: return@composable
            HomeScreen(
                renterName = currentSession.renter.fullName,
                unitLabel = currentSession.renter.unitLabel,
                utilities = appViewModel.utilities,
                paymentHistory = appViewModel.paymentHistory,
                isLoading = appViewModel.isLoading,
                errorMessage = appViewModel.errorMessage,
                onRefresh = { appViewModel.refresh(currentSession) },
                onPay = { utilityId ->
                    navController.navigate(Routes.pay(utilityId))
                },
                onLogout = {
                    appViewModel.logout {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
            )
        }
        composable(
            route = Routes.PAY,
            arguments = listOf(navArgument("utilityId") { type = NavType.StringType }),
        ) { entry ->
            val utilityId = entry.arguments?.getString("utilityId") ?: return@composable
            val currentSession = session ?: return@composable
            val utility = appViewModel.utilities.find { it.id == utilityId }
            if (utility == null) {
                navController.popBackStack()
                return@composable
            }
            PayUtilityScreen(
                utility = utility,
                isLoading = appViewModel.isLoading,
                errorMessage = appViewModel.errorMessage,
                onBack = { navController.popBackStack() },
                onConfirmPay = {
                    appViewModel.pay(currentSession, utility.id) { receipt ->
                        navController.navigate(Routes.receipt(receipt.confirmationCode)) {
                            popUpTo(Routes.HOME)
                        }
                    }
                },
            )
        }
        composable(
            route = Routes.RECEIPT,
            arguments = listOf(navArgument("confirmationCode") { type = NavType.StringType }),
        ) { entry ->
            val code = entry.arguments?.getString("confirmationCode") ?: return@composable
            val receipt = appViewModel.lastReceipt
                ?.takeIf { it.confirmationCode == code }
                ?: appViewModel.paymentHistory.firstOrNull { it.confirmationCode == code }
            if (receipt == null) {
                navController.navigate(Routes.HOME) { popUpTo(0) }
                return@composable
            }
            ReceiptScreen(
                receipt = receipt,
                onDone = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}
