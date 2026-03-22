package org.delcom.pam_ifs23033_proyek1.ui.screens.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_ifs23033_proyek1.R
import org.delcom.pam_ifs23033_proyek1.helper.ConstHelper
import org.delcom.pam_ifs23033_proyek1.helper.RouteHelper
import org.delcom.pam_ifs23033_proyek1.helper.ToolsHelper
import org.delcom.pam_ifs23033_proyek1.network.assets.data.ResponseAssetData
import org.delcom.pam_ifs23033_proyek1.ui.components.BottomNavComponent
import org.delcom.pam_ifs23033_proyek1.ui.components.LoadingUI
import org.delcom.pam_ifs23033_proyek1.ui.components.TopAppBarComponent
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetViewModel
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetsUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthViewModel

@Composable
fun BadgeStatus(text: String, color: Color) {
    Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(color.copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
        Text(text = text, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AssetsScreen(navController: NavHostController, authViewModel: AuthViewModel, assetViewModel: AssetViewModel) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateAsset by assetViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedSize by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    var assets by remember { mutableStateOf<List<ResponseAssetData>>(emptyList()) }
    var authToken by remember { mutableStateOf<String?>(null) }

    fun fetchAssetsData() {
        val authState = uiStateAuth.auth
        if (authState is AuthUIState.Success) {
            isLoading = true
            authToken = authState.data.authToken
            assetViewModel.resetAndGetAllAssets(authToken ?: "", searchQuery.text, selectedStatus, selectedSize)
        }
    }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth !is AuthUIState.Success) {
            // PERBAIKAN ANTI-STRESS TEST: Harus ke AuthLogin, bukan Home
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            return@LaunchedEffect
        }
        fetchAssetsData()
    }

    val shouldLoadMore = remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItem >= (totalItems - 2) && totalItems > 0
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && uiStateAsset.assets !is AssetsUIState.Loading) {
            assetViewModel.getAllAssets(authToken ?: "", searchQuery.text, selectedStatus, selectedSize)
        }
    }

    LaunchedEffect(uiStateAsset.assets) {
        if (uiStateAsset.assets !is AssetsUIState.Loading) {
            isLoading = false
            assets = if (uiStateAsset.assets is AssetsUIState.Success) {
                (uiStateAsset.assets as AssetsUIState.Success).data
            } else {
                emptyList()
            }
        }
    }

    if (isLoading && assets.isEmpty()) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(
            navController = navController, title = "Inventory BEM", showBackButton = false,
            withSearch = true, searchQuery = searchQuery, onSearchQueryChange = { searchQuery = it },
            onSearchAction = { fetchAssetsData() }
        )

        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(null to "Semua", "AVAILABLE" to "Tersedia", "BORROWED" to "Dipinjam").forEach { (key, label) ->
                    FilterChip(selected = selectedStatus == key, onClick = { selectedStatus = key; fetchAssetsData() }, label = { Text(label) })
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(null to "Semua", "SMALL" to "Kecil", "MEDIUM" to "Sedang", "BIG" to "Besar").forEach { (key, label) ->
                    FilterChip(selected = selectedSize == key, onClick = { selectedSize = key; fetchAssetsData() }, label = { Text(label) })
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            AssetsUI(assets = assets, onOpen = { id ->
                val route = ConstHelper.RouteNames.AssetsDetail.path.replace("{assetId}", id)
                RouteHelper.to(navController, route)
            }, listState = listState)

            Box(modifier = Modifier.fillMaxSize()) {
                FloatingActionButton(
                    onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.AssetsAdd.path) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Barang")
                }
            }
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun AssetsUI(assets: List<ResponseAssetData>, onOpen: (String) -> Unit, listState: LazyListState) {
    if (assets.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Belum ada barang di Inventory!", style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            items(assets) { asset -> AssetItemUI(asset, onOpen) }
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun AssetItemUI(asset: ResponseAssetData, onOpen: (String) -> Unit) {
    val safeId = asset.id ?: ""
    val safeName = asset.name ?: "Tanpa Nama"
    val safeDesc = asset.description ?: "Tidak ada deskripsi"
    val safeStatus = asset.status ?: "AVAILABLE"
    val safeSize = asset.size ?: "SMALL"
    val safeUpdate = asset.updatedAt ?: "0"

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onOpen(safeId) },
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ToolsHelper.getAssetImage(safeId, safeUpdate) + "?t=$safeUpdate",
                contentDescription = safeName,
                placeholder = painterResource(R.drawable.img_placeholder),
                error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.size(70.dp).clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(text = safeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = safeDesc, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    BadgeStatus(text = if (safeStatus == "AVAILABLE") "Tersedia" else "Dipinjam", color = if (safeStatus == "AVAILABLE") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    BadgeStatus(text = safeSize, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}