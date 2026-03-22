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
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.AssetViewModel

@Composable
fun AssetsAddScreen(navController: NavHostController, snackbarHost: SnackbarHostState, authViewModel: AuthViewModel, assetViewModel: AssetViewModel) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateAsset by assetViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var tmpAsset by remember { mutableStateOf<ResponseAssetData?>(null) }
    val authToken = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if(uiStateAuth.auth !is AuthUIState.Success){ RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true); return@LaunchedEffect }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        assetViewModel.uiState.value.assetAdd = AssetActionUIState.Loading
    }

    fun onSave(name: String, description: String, size: String) {
        if(authToken.value == null) return
        isLoading = true
        tmpAsset = ResponseAssetData(name = name, description = description, size = size)
        assetViewModel.postAsset(authToken = authToken.value!!, name = name, description = description, status = "AVAILABLE", size = size)
    }

    LaunchedEffect(uiStateAsset.assetAdd) {
        when (val state = uiStateAsset.assetAdd) {
            is AssetActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SnackBarType.SUCCESS, state.message)
                RouteHelper.to(navController, ConstHelper.RouteNames.Assets.path, true)
                isLoading = false
            }
            is AssetActionUIState.Error -> { SuspendHelper.showSnackBar(snackbarHost, SnackBarType.ERROR, state.message); isLoading = false }
            else -> {}
        }
    }

    if (isLoading) { LoadingUI(); return }

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController = navController, title = "Tambah Barang", showBackButton = true)
        Box(modifier = Modifier.weight(1f)) { AssetsAddUI(tmpAsset = tmpAsset, onSave = ::onSave) }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun AssetsAddUI(tmpAsset: ResponseAssetData?, onSave: (String, String, String) -> Unit) {
    val alertState = remember { mutableStateOf(AlertState()) }
    var dataName by remember { mutableStateOf(tmpAsset?.name ?: "") }
    var dataDescription by remember { mutableStateOf(tmpAsset?.description ?: "") }
    var dataSize by remember { mutableStateOf(tmpAsset?.size ?: "SMALL") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(value = dataName, onValueChange = { dataName = it }, label = { Text("Nama Barang") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next))
        OutlinedTextField(value = dataDescription, onValueChange = { dataDescription = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth().height(120.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done), maxLines = 5, minLines = 3)
        Text("Ukuran Barang", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Small" to "SMALL", "Medium" to "MEDIUM", "Big" to "BIG").forEach { (label, value) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { dataSize = value }) {
                    RadioButton(selected = (dataSize == value), onClick = { dataSize = value })
                    Text(text = label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = {
                if(dataName.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Nama tidak boleh kosong!"); return@FloatingActionButton }
                if(dataDescription.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Deskripsi tidak boleh kosong!"); return@FloatingActionButton }
                onSave(dataName, dataDescription, dataSize)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp), containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Icon(Icons.Default.Save, "Simpan Data") }
    }

    if (alertState.value.isVisible) {
        AlertDialog(onDismissRequest = { AlertHelper.dismiss(alertState) }, title = { Text(alertState.value.type.title) }, text = { Text(alertState.value.message) }, confirmButton = { TextButton(onClick = { AlertHelper.dismiss(alertState) }) { Text("OK") } })
    }
}