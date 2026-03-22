package org.delcom.pam_ifs23033_proyek1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_ifs23033_proyek1.R
import org.delcom.pam_ifs23033_proyek1.helper.ConstHelper
import org.delcom.pam_ifs23033_proyek1.helper.RouteHelper
import org.delcom.pam_ifs23033_proyek1.helper.ToolsHelper
import org.delcom.pam_ifs23033_proyek1.network.assets.data.ResponseUserData
import org.delcom.pam_ifs23033_proyek1.ui.components.BottomNavComponent
import org.delcom.pam_ifs23033_proyek1.ui.components.LoadingUI
import org.delcom.pam_ifs23033_proyek1.ui.components.StatusCard
import org.delcom.pam_ifs23033_proyek1.ui.components.TopAppBarComponent
import org.delcom.pam_ifs23033_proyek1.ui.components.TopAppBarMenuItem
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthLogoutUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthViewModel
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetViewModel
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.ProfileUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.StatsUIState

@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    assetViewModel: AssetViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateAsset by assetViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(true) }
    var authToken by remember { mutableStateOf<String?>(null) }
    var profile by remember { mutableStateOf<ResponseUserData?>(null) }

    // KUNCI ANTI-STRESS TEST 1: Jangan load token jika sudah pernah load!
    LaunchedEffect(Unit) {
        if (uiStateAuth.auth is AuthUIState.Loading) {
            authViewModel.loadTokenFromPreferences()
        }
    }

    // KUNCI ANTI-STRESS TEST 2: Cukup amankan token, hapus auto-refresh token yang nyepam server
    LaunchedEffect(uiStateAuth.auth) {
        when (val authState = uiStateAuth.auth) {
            is AuthUIState.Success -> {
                authToken = authState.data.authToken
                isLoading = false
            }
            is AuthUIState.Error -> {
                RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            }
            else -> {}
        }
    }

    LaunchedEffect(authToken) {
        authToken?.let {
            assetViewModel.getAssetStats(it)
            assetViewModel.getProfile(it)
        }
    }

    LaunchedEffect(uiStateAsset.profile) {
        if(uiStateAsset.profile is ProfileUIState.Success){
            profile = (uiStateAsset.profile as ProfileUIState.Success).data
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout is AuthLogoutUIState.Success || uiStateAuth.authLogout is AuthLogoutUIState.Error) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    if (isLoading || authToken == null) {
        LoadingUI()
        return
    }

    val menuItems = listOf(
        TopAppBarMenuItem(text = "Profile", icon = Icons.Filled.Person, route = ConstHelper.RouteNames.Profile.path),
        TopAppBarMenuItem(text = "Logout", icon = Icons.AutoMirrored.Filled.Logout, route = null, onClick = { authViewModel.logout(authToken!!) })
    )

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = "Home", showBackButton = false, customMenuItems = menuItems)
        Box(modifier = Modifier.weight(1f)) {
            HomeUI(statsState = uiStateAsset.stats, profile = profile)
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun HomeUI(statsState: StatsUIState, profile: ResponseUserData?) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        if (profile != null) {
            val safeUpdate = profile.updatedAt ?: "0"
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = ToolsHelper.getUserImage(profile.id) + "?t=$safeUpdate",
                    contentDescription = "Profile Picture",
                    placeholder = painterResource(R.drawable.img_placeholder),
                    error = painterResource(R.drawable.img_placeholder),
                    modifier = Modifier.size(50.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Halo, ${profile.name}!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(profile.role ?: "Anggota BEM", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth().padding(8.dp), elevation = CardDefaults.cardElevation(defaultElevation = 6.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Text("📦 Inventory BEM", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        when (statsState) {
            is StatsUIState.Loading -> Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is StatsUIState.Error -> Text("Gagal memuat: ${statsState.message}", color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth().padding(16.dp), textAlign = TextAlign.Center)
            is StatsUIState.Success -> {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusCard("Total", statsState.data.total.toString(), Icons.AutoMirrored.Filled.List, Modifier.weight(1f))
                    StatusCard("Tersedia", statsState.data.available.toString(), Icons.Default.CheckCircle, Modifier.weight(1f))
                    StatusCard("Dipinjam", statsState.data.borrowed.toString(), Icons.Default.Info, Modifier.weight(1f))
                }
            }
        }
    }
}