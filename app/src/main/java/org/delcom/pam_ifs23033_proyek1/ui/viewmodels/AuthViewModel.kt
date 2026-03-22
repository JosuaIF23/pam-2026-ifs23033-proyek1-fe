package org.delcom.pam_ifs23033_proyek1.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.delcom.pam_ifs23033_proyek1.network.assets.data.RequestAuthLogin
import org.delcom.pam_ifs23033_proyek1.network.assets.data.RequestAuthLogout
import org.delcom.pam_ifs23033_proyek1.network.assets.data.RequestAuthRefreshToken
import org.delcom.pam_ifs23033_proyek1.network.assets.data.RequestAuthRegister
import org.delcom.pam_ifs23033_proyek1.network.assets.data.ResponseAuthLogin
import org.delcom.pam_ifs23033_proyek1.network.assets.service.IAssetRepository
import org.delcom.pam_ifs23033_proyek1.prefs.AuthTokenPref
import javax.inject.Inject

sealed interface AuthUIState {
    data class Success(val data: ResponseAuthLogin) : AuthUIState
    data class Error(val message: String) : AuthUIState
    object Loading : AuthUIState
}

sealed interface AuthActionUIState {
    data class Success(val message: String) : AuthActionUIState
    data class Error(val message: String) : AuthActionUIState
    object Loading : AuthActionUIState
}

sealed interface AuthLogoutUIState {
    data class Success(val message: String) : AuthLogoutUIState
    data class Error(val message: String) : AuthLogoutUIState
    object Loading : AuthLogoutUIState
}

data class UIStateAuth(
    val auth: AuthUIState = AuthUIState.Loading,
    var authRegister: AuthActionUIState = AuthActionUIState.Loading,
    var authLogout: AuthLogoutUIState = AuthLogoutUIState.Loading,
    var authRefreshToken: AuthActionUIState = AuthActionUIState.Loading,
)

@HiltViewModel
@Keep
class AuthViewModel @Inject constructor(
    private val repository: IAssetRepository,
    private val authTokenPref: AuthTokenPref
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateAuth())
    val uiState = _uiState.asStateFlow()

    fun register(name: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authRegister = AuthActionUIState.Loading) }
            val result = runCatching { repository.postRegister(RequestAuthRegister(name, username, password)) }
            result.onSuccess { res ->
                _uiState.update { it.copy(authRegister = if (res.status == "success") AuthActionUIState.Success(res.data!!.userId) else AuthActionUIState.Error(res.message)) }
            }.onFailure { e ->
                _uiState.update { it.copy(authRegister = AuthActionUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            // PERBAIKAN ANTI-LOOPING: Bersihkan semua sisa status sebelumnya
            _uiState.update {
                it.copy(
                    auth = AuthUIState.Loading,
                    authLogout = AuthLogoutUIState.Loading,
                    authRegister = AuthActionUIState.Loading
                )
            }

            val result = runCatching { repository.postLogin(RequestAuthLogin(username, password)) }
            result.onSuccess { res ->
                if (res.status == "success" && res.data != null) {
                    authTokenPref.saveAuthToken(res.data.authToken)
                    authTokenPref.saveRefreshToken(res.data.refreshToken)
                    _uiState.update { it.copy(auth = AuthUIState.Success(res.data)) }
                } else {
                    _uiState.update { it.copy(auth = AuthUIState.Error(res.message)) }
                }
            }.onFailure { e ->
                _uiState.update { it.copy(auth = AuthUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun logout(authToken: String) {
        viewModelScope.launch {
            authTokenPref.clearAuthToken()
            authTokenPref.clearRefreshToken()
            _uiState.update { it.copy(authLogout = AuthLogoutUIState.Loading) }
            val result = runCatching { repository.postLogout(RequestAuthLogout(authToken)) }
            result.onSuccess { res ->
                _uiState.update { it.copy(authLogout = if (res.status == "success") AuthLogoutUIState.Success(res.message) else AuthLogoutUIState.Error(res.message)) }
            }.onFailure { e ->
                _uiState.update { it.copy(authLogout = AuthLogoutUIState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    fun refreshToken(authToken: String, refreshToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading, authRefreshToken = AuthActionUIState.Loading) }
            val result = runCatching { repository.postRefreshToken(RequestAuthRefreshToken(authToken, refreshToken)) }
            result.onSuccess { res ->
                if (res.status == "success" && res.data != null) {
                    authTokenPref.saveAuthToken(res.data.authToken)
                    authTokenPref.saveRefreshToken(res.data.refreshToken)
                    _uiState.update { it.copy(auth = AuthUIState.Success(res.data), authRefreshToken = AuthActionUIState.Success(res.message)) }
                } else {
                    _uiState.update { it.copy(auth = AuthUIState.Error(res.message), authRefreshToken = AuthActionUIState.Error(res.message)) }
                }
            }.onFailure { e ->
                _uiState.update { it.copy(auth = AuthUIState.Error(e.message ?: "Error"), authRefreshToken = AuthActionUIState.Error(e.message ?: "Error")) }
            }
        }
    }

    fun loadTokenFromPreferences() {
        viewModelScope.launch {
            // PERBAIKAN ANTI-LOOPING: Bersihkan sisa status logout sebelumnya
            _uiState.update {
                it.copy(
                    auth = AuthUIState.Loading,
                    authLogout = AuthLogoutUIState.Loading,
                    authRegister = AuthActionUIState.Loading
                )
            }

            val authToken = authTokenPref.getAuthToken()
            val refreshToken = authTokenPref.getRefreshToken()

            if (authToken.isNullOrEmpty() || refreshToken.isNullOrEmpty()) {
                _uiState.update { it.copy(auth = AuthUIState.Error("Token tidak tersedia")) }
            } else {
                _uiState.update { it.copy(auth = AuthUIState.Success(ResponseAuthLogin(authToken, refreshToken))) }
            }
        }
    }
}