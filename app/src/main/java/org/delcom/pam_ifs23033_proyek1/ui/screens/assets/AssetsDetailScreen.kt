package org.delcom.pam_ifs23033_proyek1.ui.screens.assets

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_ifs23033_proyek1.R
import org.delcom.pam_ifs23033_proyek1.helper.ConstHelper
import org.delcom.pam_ifs23033_proyek1.helper.RouteHelper
import org.delcom.pam_ifs23033_proyek1.helper.SuspendHelper
import org.delcom.pam_ifs23033_proyek1.helper.SuspendHelper.SnackBarType
import org.delcom.pam_ifs23033_proyek1.helper.ToolsHelper
import org.delcom.pam_ifs23033_proyek1.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_ifs23033_proyek1.network.assets.data.ResponseAssetData
import org.delcom.pam_ifs23033_proyek1.ui.components.BottomDialog
import org.delcom.pam_ifs23033_proyek1.ui.components.BottomDialogType
import org.delcom.pam_ifs23033_proyek1.ui.components.BottomNavComponent
import org.delcom.pam_ifs23033_proyek1.ui.components.LoadingUI
import org.delcom.pam_ifs23033_proyek1.ui.components.TopAppBarComponent
import org.delcom.pam_ifs23033_proyek1.ui.components.TopAppBarMenuItem
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthViewModel
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetActionUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetViewModel

@Composable
fun AssetsDetailScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    assetViewModel: AssetViewModel,
    assetId: String
) {
    val uiStateAsset by assetViewModel.uiState.collectAsState()
    val uiStateAuth by authViewModel.uiState.collectAsState()

    var isScreenLoading by remember { mutableStateOf(true) }
    var isActionLoading by remember { mutableStateOf(false) }
    var isConfirmDelete by remember { mutableStateOf(false) }
    var asset by remember { mutableStateOf<ResponseAssetData?>(null) }
    val authToken = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        assetViewModel.getAssetById(authToken.value!!, assetId)
    }

    LaunchedEffect(uiStateAsset.asset) {
        if (uiStateAsset.asset is AssetUIState.Success) {
            asset = (uiStateAsset.asset as AssetUIState.Success).data
            isScreenLoading = false
        } else if (uiStateAsset.asset is AssetUIState.Error) {
            RouteHelper.back(navController)
        }
    }

    fun onDelete() {
        if (authToken.value == null) return
        isActionLoading = true
        assetViewModel.deleteAsset(authToken.value!!, assetId)
    }

    LaunchedEffect(uiStateAsset.assetDelete) {
        when (val state = uiStateAsset.assetDelete) {
            is AssetActionUIState.Success -> {
                isActionLoading = false
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, "Berhasil menghapus data")
                RouteHelper.to(navController, ConstHelper.RouteNames.Assets.path, true)
            }
            is AssetActionUIState.Error -> {
                isActionLoading = false
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
            }
            else -> {}
        }
    }

    fun onChangeCover(context: Context, file: Uri) {
        if (authToken.value == null) return
        isActionLoading = true
        val filePart = uriToMultipart(context, file, "file")
        assetViewModel.putAssetCover(authToken.value!!, assetId, filePart)
    }

    LaunchedEffect(uiStateAsset.assetChangeCover) {
        when (val state = uiStateAsset.assetChangeCover) {
            is AssetActionUIState.Success -> {
                isActionLoading = false
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, "Cover berhasil diperbarui")
                authToken.value?.let { assetViewModel.getAssetById(it, assetId) }
            }
            is AssetActionUIState.Error -> {
                isActionLoading = false
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message)
            }
            else -> {}
        }
    }

    if (isScreenLoading || asset == null) {
        LoadingUI()
        return
    }

    // PROTEKSI NULL UNTUK SEMUA VARIABEL
    val safeName = asset?.name ?: "Detail Barang"
    val safeId = asset?.id ?: assetId

    val detailMenuItems = listOf(
        TopAppBarMenuItem("Ubah Data", Icons.Filled.Edit, null, { RouteHelper.to(navController, ConstHelper.RouteNames.AssetsEdit.path.replace("{assetId}", safeId)) }),
        TopAppBarMenuItem("Hapus Data", Icons.Filled.Delete, null, { isConfirmDelete = true }, true)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            TopAppBarComponent(navController = navController, title = safeName, showBackButton = true, customMenuItems = detailMenuItems)

            Box(modifier = Modifier.weight(1f)) {
                AssetsDetailUI(asset = asset!!, onChangeCover = ::onChangeCover)

                BottomDialog(
                    type = BottomDialogType.ERROR, show = isConfirmDelete, onDismiss = { isConfirmDelete = false },
                    title = "Hapus Data", message = "Apakah yakin ingin menghapus data ini?",
                    confirmText = "Hapus", onConfirm = { onDelete() }, destructiveAction = true
                )
            }
            BottomNavComponent(navController = navController)
        }

        if (isActionLoading) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun AssetsDetailUI(asset: ResponseAssetData, onChangeCover: (context: Context, file: Uri) -> Unit) {
    val context = LocalContext.current
    var localImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let {
            localImageUri = it
            onChangeCover(context, it)
        }
    }

    // PROTEKSI NULL (Sangat Penting)
    val safeId = asset.id ?: ""
    val safeUpdate = asset.updatedAt ?: "0"
    val safeName = asset.name ?: "Tanpa Nama"
    val safeStatus = asset.status ?: "AVAILABLE"
    val safeSize = asset.size ?: "SMALL"
    val safeDesc = asset.description ?: "Tidak ada deskripsi"

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = localImageUri ?: "${ToolsHelper.getAssetImage(safeId, safeUpdate)}?t=${System.currentTimeMillis()}",
            contentDescription = "Cover",
            placeholder = painterResource(R.drawable.img_placeholder),
            error = painterResource(R.drawable.img_placeholder),
            modifier = Modifier
                .size(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(20.dp))
        Text(safeName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row {
            BadgeStatus(if (safeStatus == "AVAILABLE") "Tersedia" else "Dipinjam", if (safeStatus == "AVAILABLE") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(8.dp))
            BadgeStatus(safeSize, MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(20.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Text(safeDesc, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
        }
    }
}