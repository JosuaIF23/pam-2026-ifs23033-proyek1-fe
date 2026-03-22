package org.delcom.pam_ifs23033_proyek1.ui.screens.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_ifs23033_proyek1.helper.AlertHelper
import org.delcom.pam_ifs23033_proyek1.helper.AlertState
import org.delcom.pam_ifs23033_proyek1.helper.AlertType
import org.delcom.pam_ifs23033_proyek1.helper.ConstHelper
import org.delcom.pam_ifs23033_proyek1.helper.RouteHelper
import org.delcom.pam_ifs23033_proyek1.helper.SuspendHelper
import org.delcom.pam_ifs23033_proyek1.helper.SuspendHelper.SnackBarType
import org.delcom.pam_ifs23033_proyek1.network.assets.data.ResponseAssetData
import org.delcom.pam_ifs23033_proyek1.ui.components.BottomNavComponent
import org.delcom.pam_ifs23033_proyek1.ui.components.LoadingUI
import org.delcom.pam_ifs23033_proyek1.ui.components.TopAppBarComponent
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AuthViewModel
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetActionUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetUIState
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetViewModel

@Composable
fun AssetsEditScreen(navController: NavHostController, snackbarHost: SnackbarHostState, authViewModel: AuthViewModel, assetViewModel: AssetViewModel, assetId: String) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateAsset by assetViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var asset by remember { mutableStateOf<ResponseAssetData?>(null) }
    val authToken = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        if(uiStateAuth.auth !is AuthUIState.Success){ RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true); return@LaunchedEffect }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        assetViewModel.uiState.value.asset = AssetUIState.Loading
        assetViewModel.uiState.value.assetChange = AssetActionUIState.Loading
        assetViewModel.getAssetById(authToken.value!!, assetId)
    }

    LaunchedEffect(uiStateAsset.asset) {
        if (uiStateAsset.asset !is AssetUIState.Loading) {
            if (uiStateAsset.asset is AssetUIState.Success) { asset = (uiStateAsset.asset as AssetUIState.Success).data; isLoading = false }
            else { RouteHelper.back(navController); isLoading = false }
        }
    }

    fun onSave(name: String, description: String, status: String, size: String) {
        isLoading = true
        assetViewModel.putAsset(authToken = authToken.value!!, assetId = assetId, name = name, description = description, status = status, size = size)
    }

    LaunchedEffect(uiStateAsset.assetChange) {
        when (val state = uiStateAsset.assetChange) {
            is AssetActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                RouteHelper.to(navController = navController, destination = ConstHelper.RouteNames.AssetsDetail.path.replace("{assetId}", assetId), popUpTo = ConstHelper.RouteNames.AssetsDetail.path.replace("{assetId}", assetId), removeBackStack = true)
                isLoading = false
            }
            is AssetActionUIState.Error -> { SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message); isLoading = false }
            else -> {}
        }
    }

    if (isLoading || asset == null) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = "Ubah Barang", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) { AssetsEditUI(asset = asset!!, onSave = ::onSave) }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun AssetsEditUI(asset: ResponseAssetData, onSave: (String, String, String, String) -> Unit) {
    val alertState = remember { mutableStateOf(AlertState()) }
    var dataName by remember { mutableStateOf(asset.name) }
    var dataDescription by remember { mutableStateOf(asset.description) }
    var dataStatus by remember { mutableStateOf(asset.status) }
    var dataSize by remember { mutableStateOf(asset.size) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(value = dataName, onValueChange = { dataName = it }, label = { Text("Nama Barang") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next))
        OutlinedTextField(value = dataDescription, onValueChange = { dataDescription = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth().height(120.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done), maxLines = 5, minLines = 3)

        Text("Status", color = MaterialTheme.colorScheme.primary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = dataStatus == "AVAILABLE", onClick = { dataStatus = "AVAILABLE" }); Text("Di Inventory (Tersedia)")
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(selected = dataStatus == "BORROWED", onClick = { dataStatus = "BORROWED" }); Text("Dipinjam")
        }

        Text("Ukuran", color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            listOf("SMALL", "MEDIUM", "BIG").forEach { size ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { dataSize = size }) {
                    RadioButton(selected = dataSize == size, onClick = { dataSize = size }); Text(size)
                }
            }
        }
        Spacer(modifier = Modifier.height(64.dp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = {
                if (dataName.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Nama tidak boleh kosong!"); return@FloatingActionButton }
                if (dataDescription.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Deskripsi tidak boleh kosong!"); return@FloatingActionButton }
                onSave(dataName, dataDescription, dataStatus, dataSize)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp), containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Icon(imageVector = Icons.Default.Save, contentDescription = "Simpan Data") }
    }

    if (alertState.value.isVisible) {
        AlertDialog(onDismissRequest = { AlertHelper.dismiss(alertState) }, title = { Text(alertState.value.type.title) }, text = { Text(alertState.value.message) }, confirmButton = { TextButton(onClick = { AlertHelper.dismiss(alertState) }) { Text("OK") } })
    }
}