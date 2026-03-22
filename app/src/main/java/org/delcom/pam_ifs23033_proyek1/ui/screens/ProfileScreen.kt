package org.delcom.pam_ifs23033_proyek1.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.delcom.pam_ifs23033_proyek1.R
import org.delcom.pam_ifs23033_proyek1.helper.ConstHelper
import org.delcom.pam_ifs23033_proyek1.helper.RouteHelper
import org.delcom.pam_ifs23033_proyek1.helper.ToolsHelper
import org.delcom.pam_ifs23033_proyek1.network.assets.data.ResponseUserData
import org.delcom.pam_ifs23033_proyek1.ui.components.*
import org.delcom.pam_ifs23033_proyek1.ui.viewmodels.*
import java.io.File
import java.io.FileOutputStream

@Composable
fun ProfileScreen(navController: NavHostController, authViewModel: AuthViewModel, assetViewModel: AssetViewModel) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateAsset by assetViewModel.uiState.collectAsState()

    var isScreenLoading by remember { mutableStateOf(true) }
    var profile by remember { mutableStateOf<ResponseUserData?>(null) }
    var authToken by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showEditPasswordDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let {
            val filePart = getMultipartFromUri(context, it)
            if (filePart != null && authToken != null) {
                assetViewModel.putUserMePhoto(authToken!!, filePart)
            }
        }
    }

    LaunchedEffect(Unit) {
        if(uiStateAuth.auth !is AuthUIState.Success){
            // PERBAIKAN ANTI-STRESS TEST: Harus ke AuthLogin
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            return@LaunchedEffect
        }
        authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        assetViewModel.getProfile(authToken ?: "")
    }

    LaunchedEffect(uiStateAsset.profile) {
        if(uiStateAsset.profile is ProfileUIState.Success) {
            profile = (uiStateAsset.profile as ProfileUIState.Success).data
            isScreenLoading = false
        } else if (uiStateAsset.profile is ProfileUIState.Error) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    LaunchedEffect(uiStateAsset.profileChange, uiStateAsset.profileChangePassword, uiStateAsset.profileChangePhoto) {
        listOf(uiStateAsset.profileChange, uiStateAsset.profileChangePassword, uiStateAsset.profileChangePhoto).forEach { state ->
            if (state is AssetActionUIState.Success) {
                Toast.makeText(context, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                assetViewModel.uiState.value.profileChange = AssetActionUIState.Idle
                assetViewModel.uiState.value.profileChangePassword = AssetActionUIState.Idle
                assetViewModel.uiState.value.profileChangePhoto = AssetActionUIState.Idle
                assetViewModel.getProfile(authToken ?: "")
            } else if (state is AssetActionUIState.Error) {
                Toast.makeText(context, "Error: ${state.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout is AuthLogoutUIState.Success || uiStateAuth.authLogout is AuthLogoutUIState.Error) {
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
        }
    }

    if(isScreenLoading || profile == null) { LoadingUI(); return }

    val menuItems = listOf(
        TopAppBarMenuItem("Logout", Icons.AutoMirrored.Filled.Logout, null, {
            authToken?.let { authViewModel.logout(it) }
        })
    )

    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, "Profile", false, customMenuItems = menuItems)
        Box(modifier = Modifier.weight(1f)) {
            ProfileUI(
                profile!!,
                onEditPhotoClick = { photoPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onEditProfileClick = { showEditProfileDialog = true },
                onEditPasswordClick = { showEditPasswordDialog = true }
            )
        }
        BottomNavComponent(navController)
    }

    if (showEditProfileDialog) {
        var inputName by remember { mutableStateOf(profile!!.name) }
        var inputUsername by remember { mutableStateOf(profile!!.username) }
        var inputAbout by remember { mutableStateOf(profile!!.about ?: "") }
        var inputRole by remember { mutableStateOf(profile!!.role ?: "") }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false }, title = { Text("Edit Profil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = inputName, onValueChange = { inputName = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = inputUsername, onValueChange = { inputUsername = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = inputRole, onValueChange = { inputRole = it }, label = { Text("Jabatan BEM") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = inputAbout, onValueChange = { inputAbout = it }, label = { Text("Tentang Saya") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                }
            },
            confirmButton = { Button(onClick = { assetViewModel.putUserMe(authToken ?: "", inputName, inputUsername, inputAbout, inputRole); showEditProfileDialog = false }) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { showEditProfileDialog = false }) { Text("Batal") } }
        )
    }

    if (showEditPasswordDialog) {
        var oldPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showEditPasswordDialog = false }, title = { Text("Ubah Kata Sandi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = oldPassword, onValueChange = { oldPassword = it }, label = { Text("Sandi Lama") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newPassword, onValueChange = { newPassword = it }, label = { Text("Sandi Baru") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { assetViewModel.putUserMePassword(authToken ?: "", oldPassword, newPassword); showEditPasswordDialog = false }) { Text("Ubah Sandi") } },
            dismissButton = { TextButton(onClick = { showEditPasswordDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
fun ProfileUI(profile: ResponseUserData, onEditPhotoClick: () -> Unit, onEditProfileClick: () -> Unit, onEditPasswordClick: () -> Unit){
    val safeUpdate = profile.updatedAt ?: "0"

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 16.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    AsyncImage(
                        model = ToolsHelper.getUserImage(profile.id) + "?t=$safeUpdate",
                        contentDescription = "Photo Profil", placeholder = painterResource(R.drawable.img_placeholder), error = painterResource(R.drawable.img_placeholder),
                        modifier = Modifier.size(120.dp).clip(CircleShape).border(3.dp, MaterialTheme.colorScheme.primary, CircleShape).clickable { onEditPhotoClick() },
                        contentScale = ContentScale.Crop
                    )
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary).clickable { onEditPhotoClick() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Edit, "Edit Foto", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = profile.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(text = "@${profile.username}", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!profile.role.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(text = profile.role, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                if (!profile.about.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = profile.about, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onEditProfileClick, modifier = Modifier.fillMaxWidth(0.8f).padding(vertical = 8.dp)) {
            Icon(Icons.Default.Person, null); Spacer(Modifier.width(8.dp)); Text("Edit Profil")
        }
        OutlinedButton(onClick = onEditPasswordClick, modifier = Modifier.fillMaxWidth(0.8f)) {
            Icon(Icons.Default.Lock, null); Spacer(Modifier.width(8.dp)); Text("Ubah Kata Sandi")
        }
    }
}

fun getMultipartFromUri(context: Context, uri: Uri): MultipartBody.Part? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val tempFile = File.createTempFile("profile_", ".jpg", context.cacheDir)
        val outputStream = FileOutputStream(tempFile)
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
        val reqFile = tempFile.asRequestBody("image/*".toMediaTypeOrNull())
        MultipartBody.Part.createFormData("file", tempFile.name, reqFile)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}