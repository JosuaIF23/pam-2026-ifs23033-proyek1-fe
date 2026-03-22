package org.delcom.pam_ifs23033_proyek1.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_ifs23033_proyek1.network.assets.data.*
import org.delcom.pam_ifs23033_proyek1.network.assets.service.IAssetRepository
import javax.inject.Inject

sealed interface ProfileUIState {
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
    object Loading : ProfileUIState
}

sealed interface AssetsUIState {
    data class Success(val data: List<ResponseAssetData>) : AssetsUIState
    data class Error(val message: String) : AssetsUIState
    object Loading : AssetsUIState
}

sealed interface AssetUIState {
    data class Success(val data: ResponseAssetData) : AssetUIState
    data class Error(val message: String) : AssetUIState
    object Loading : AssetUIState
}

sealed interface AssetActionUIState {
    data class Success(val message: String) : AssetActionUIState
    data class Error(val message: String) : AssetActionUIState
    object Loading : AssetActionUIState
    object Idle : AssetActionUIState
}

sealed interface StatsUIState {
    data class Success(val data: ResponseAssetStatsData) : StatsUIState
    data class Error(val message: String) : StatsUIState
    object Loading : StatsUIState
}

data class UIStateAsset(
    val profile: ProfileUIState = ProfileUIState.Loading,
    val stats: StatsUIState = StatsUIState.Loading,
    val assets: AssetsUIState = AssetsUIState.Loading,
    var asset: AssetUIState = AssetUIState.Loading,
    var assetAdd: AssetActionUIState = AssetActionUIState.Idle,
    var assetChange: AssetActionUIState = AssetActionUIState.Idle,
    var assetDelete: AssetActionUIState = AssetActionUIState.Idle,
    var assetChangeCover: AssetActionUIState = AssetActionUIState.Idle,
    var profileChange: AssetActionUIState = AssetActionUIState.Idle,
    var profileChangePassword: AssetActionUIState = AssetActionUIState.Idle,
    var profileChangePhoto: AssetActionUIState = AssetActionUIState.Idle
)

@HiltViewModel
@Keep
class AssetViewModel @Inject constructor(
    private val repository: IAssetRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateAsset())
    val uiState = _uiState.asStateFlow()

    private var currentPage = 1
    private var isLastPage = false
    private var isFetching = false
    private val currentAssetsList = mutableListOf<ResponseAssetData>()

    fun resetAndGetAllAssets(authToken: String, search: String? = null, filter: String? = null, size: String? = null) {
        currentPage = 1
        isLastPage = false
        currentAssetsList.clear()
        getAllAssets(authToken, search, filter, size)
    }

    fun getAllAssets(authToken: String, search: String? = null, filter: String? = null, size: String? = null) {
        if (isLastPage || isFetching) return
        isFetching = true
        viewModelScope.launch {
            if (currentPage == 1) _uiState.update { it.copy(assets = AssetsUIState.Loading) }
            val result = runCatching { repository.getAssets(authToken, search, currentPage, 10, filter, size) }
            result.onSuccess { response ->
                isFetching = false
                if (response.status == "success") {
                    val newAssets = response.data?.assets ?: emptyList()
                    if (newAssets.size < 10) isLastPage = true
                    currentAssetsList.addAll(newAssets)
                    _uiState.update { it.copy(assets = AssetsUIState.Success(currentAssetsList.toList())) }
                    currentPage++
                } else { _uiState.update { it.copy(assets = AssetsUIState.Error(response.message)) } }
            }.onFailure { e -> isFetching = false; _uiState.update { it.copy(assets = AssetsUIState.Error(e.message ?: "Error")) } }
        }
    }

    fun getAssetStats(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(stats = StatsUIState.Loading) }
            val result = runCatching { repository.getAssetStats(authToken) }
            result.onSuccess { res -> _uiState.update { it.copy(stats = if (res.status == "success") StatsUIState.Success(res.data!!.stats) else StatsUIState.Error(res.message)) } }
        }
    }

    fun getAssetById(authToken: String, assetId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(asset = AssetUIState.Loading) }
            val result = runCatching { repository.getAssetById(authToken, assetId) }
            result.onSuccess { res -> _uiState.update { it.copy(asset = if (res.status == "success") AssetUIState.Success(res.data!!.asset) else AssetUIState.Error(res.message)) } }
        }
    }

    fun putAssetCover(authToken: String, assetId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(assetChangeCover = AssetActionUIState.Loading) }
            val result = runCatching { repository.putAssetCover(authToken, assetId, file) }
            result.onSuccess { res ->
                if (res.status == "success") {
                    _uiState.update { it.copy(assetChangeCover = AssetActionUIState.Success(res.message)) }
                    getAssetById(authToken, assetId)
                } else {
                    _uiState.update { it.copy(assetChangeCover = AssetActionUIState.Error(res.message)) }
                }
            }
            result.onFailure { e ->
                _uiState.update { it.copy(assetChangeCover = AssetActionUIState.Error(e.message ?: "Unknown Error")) }
            }
        }
    }

    fun deleteAsset(authToken: String, assetId: String) {
        _uiState.update { it.copy(assetDelete = AssetActionUIState.Loading) }
        viewModelScope.launch {
            val result = runCatching { repository.deleteAsset(authToken, assetId) }
            result.onSuccess { res -> _uiState.update { it.copy(assetDelete = if (res.status == "success") AssetActionUIState.Success(res.message) else AssetActionUIState.Error(res.message)) } }
        }
    }

    fun postAsset(authToken: String, name: String, description: String, status: String, size: String) {
        _uiState.update { it.copy(assetAdd = AssetActionUIState.Loading) }
        viewModelScope.launch {
            val result = runCatching { repository.postAsset(authToken, RequestAsset(name, description, status, size)) }
            result.onSuccess { res -> _uiState.update { it.copy(assetAdd = if (res.status == "success") AssetActionUIState.Success(res.message) else AssetActionUIState.Error(res.message)) } }
            result.onFailure { e -> _uiState.update { it.copy(assetAdd = AssetActionUIState.Error(e.message ?: "Error")) } }
        }
    }

    fun putAsset(authToken: String, assetId: String, name: String, description: String, status: String, size: String) {
        _uiState.update { it.copy(assetChange = AssetActionUIState.Loading) }
        viewModelScope.launch {
            val result = runCatching { repository.putAsset(authToken, assetId, RequestAsset(name, description, status, size)) }
            result.onSuccess { res -> _uiState.update { it.copy(assetChange = if (res.status == "success") AssetActionUIState.Success(res.message) else AssetActionUIState.Error(res.message)) } }
            result.onFailure { e -> _uiState.update { it.copy(assetChange = AssetActionUIState.Error(e.message ?: "Error")) } }
        }
    }

    fun getProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = ProfileUIState.Loading) }
            val result = runCatching { repository.getUserMe(authToken) }
            result.onSuccess { res -> _uiState.update { it.copy(profile = if (res.status == "success") ProfileUIState.Success(res.data!!.user) else ProfileUIState.Error(res.message)) } }
            result.onFailure { e -> _uiState.update { it.copy(profile = ProfileUIState.Error(e.message ?: "Error")) } }
        }
    }

    fun putUserMe(authToken: String, name: String, username: String, about: String?, role: String?) {
        _uiState.update { it.copy(profileChange = AssetActionUIState.Loading) }
        viewModelScope.launch {
            val result = runCatching { repository.putUserMe(authToken, RequestUserChange(name, username, about, role)) }
            result.onSuccess { res -> _uiState.update { it.copy(profileChange = if (res.status == "success") AssetActionUIState.Success(res.message) else AssetActionUIState.Error(res.message)) } }
        }
    }

    fun putUserMePassword(authToken: String, oldPassword: String, newPassword: String) {
        _uiState.update { it.copy(profileChangePassword = AssetActionUIState.Loading) }
        viewModelScope.launch {
            // PERBAIKAN: Menetapkan secara spesifik agar tidak terbalik
            val request = RequestUserChangePassword(
                password = oldPassword,
                newPassword = newPassword
            )
            val result = runCatching { repository.putUserMePassword(authToken, request) }
            result.onSuccess { res -> _uiState.update { it.copy(profileChangePassword = if (res.status == "success") AssetActionUIState.Success(res.message) else AssetActionUIState.Error(res.message)) } }
        }
    }

    fun putUserMePhoto(authToken: String, file: MultipartBody.Part) {
        _uiState.update { it.copy(profileChangePhoto = AssetActionUIState.Loading) }
        viewModelScope.launch {
            val result = runCatching { repository.putUserMePhoto(authToken, file) }
            result.onSuccess { res -> _uiState.update { it.copy(profileChangePhoto = if (res.status == "success") AssetActionUIState.Success(res.message) else AssetActionUIState.Error(res.message)) } }
        }
    }
}