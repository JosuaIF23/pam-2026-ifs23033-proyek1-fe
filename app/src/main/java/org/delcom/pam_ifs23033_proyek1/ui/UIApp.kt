package org.delcom.pam_ifs23033_proyek1.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.delcom.pam_ifs23033_proyek1.helper.ConstHelper
import org.delcom.pam_ifs23033_proyek1.ui.components.CustomSnackbar
import org.delcom.pam_ifs23033_proyek1.ui.screens.HomeScreen
import org.delcom.pam_ifs23033_proyek1.ui.screens.ProfileScreen
import org.delcom.pam_ifs23033_proyek1.ui.screens.assets.*
import org.delcom.pam_ifs23033_proyek1.ui.screens.auth.*
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthViewModel
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun UIApp(
    navController: NavHostController = rememberNavController(),
    assetViewModel: AssetViewModel,
    authViewModel: AuthViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState){ snackbarData ->
            CustomSnackbar(snackbarData, onDismiss = { snackbarHostState.currentSnackbarData?.dismiss() })
        } },
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = ConstHelper.RouteNames.Home.path,
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
        ) {
            composable(route = ConstHelper.RouteNames.AuthLogin.path) {
                AuthLoginScreen(navController, snackbarHostState, authViewModel)
            }
            composable(route = ConstHelper.RouteNames.AuthRegister.path) {
                AuthRegisterScreen(navController, snackbarHostState, authViewModel)
            }
            composable(route = ConstHelper.RouteNames.Home.path) {
                HomeScreen(navController, authViewModel, assetViewModel)
            }
            composable(route = ConstHelper.RouteNames.Profile.path) {
                ProfileScreen(navController, authViewModel, assetViewModel)
            }
            composable(route = ConstHelper.RouteNames.Assets.path) {
                AssetsScreen(navController, authViewModel, assetViewModel)
            }
            composable(route = ConstHelper.RouteNames.AssetsAdd.path) {
                AssetsAddScreen(navController, snackbarHostState, authViewModel, assetViewModel)
            }
            composable(
                route = ConstHelper.RouteNames.AssetsDetail.path,
                arguments = listOf(navArgument("assetId") { type = NavType.StringType })
            ) { backStackEntry ->
                val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
                AssetsDetailScreen(navController, snackbarHostState, authViewModel, assetViewModel, assetId)
            }
            composable(
                route = ConstHelper.RouteNames.AssetsEdit.path,
                arguments = listOf(navArgument("assetId") { type = NavType.StringType })
            ) { backStackEntry ->
                val assetId = backStackEntry.arguments?.getString("assetId") ?: ""
                AssetsEditScreen(navController, snackbarHostState, authViewModel, assetViewModel, assetId)
            }
        }
    }
}