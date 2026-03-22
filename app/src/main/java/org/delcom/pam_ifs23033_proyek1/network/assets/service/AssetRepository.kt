package org.delcom.pam_ifs23033_proyek1.network.assets.service

import okhttp3.MultipartBody
import org.delcom.pam_ifs23033_proyek1.helper.SuspendHelper
import org.delcom.pam_ifs23033_proyek1.network.data.ResponseMessage
import org.delcom.pam_ifs23033_proyek1.network.assets.data.*

class AssetRepository(
    private val apiService: AssetApiService
) : IAssetRepository {

    // Auth
    override suspend fun postRegister(request: RequestAuthRegister) = SuspendHelper.safeApiCall { apiService.postRegister(request) }
    override suspend fun postLogin(request: RequestAuthLogin) = SuspendHelper.safeApiCall { apiService.postLogin(request) }
    override suspend fun postLogout(request: RequestAuthLogout) = SuspendHelper.safeApiCall { apiService.postLogout(request) }
    override suspend fun postRefreshToken(request: RequestAuthRefreshToken) = SuspendHelper.safeApiCall { apiService.postRefreshToken(request) }

    // Users
    override suspend fun getUserMe(authToken: String) = SuspendHelper.safeApiCall { apiService.getUserMe("Bearer $authToken") }
    override suspend fun putUserMe(authToken: String, request: RequestUserChange) = SuspendHelper.safeApiCall { apiService.putUserMe("Bearer $authToken", request) }
    override suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword) = SuspendHelper.safeApiCall { apiService.putUserMePassword("Bearer $authToken", request) }
    override suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part) = SuspendHelper.safeApiCall { apiService.putUserMePhoto("Bearer $authToken", file) }

    // Assets
    override suspend fun getAssets(authToken: String, search: String?, page: Int, perPage: Int, status: String?, size: String?) = SuspendHelper.safeApiCall {
        apiService.getAssets("Bearer $authToken", search, page, perPage, status, size)
    }
    override suspend fun getAssetStats(authToken: String) = SuspendHelper.safeApiCall { apiService.getAssetStats("Bearer $authToken") }
    override suspend fun postAsset(authToken: String, request: RequestAsset) = SuspendHelper.safeApiCall { apiService.postAsset("Bearer $authToken", request) }
    override suspend fun getAssetById(authToken: String, assetId: String) = SuspendHelper.safeApiCall { apiService.getAssetById("Bearer $authToken", assetId) }
    override suspend fun putAsset(authToken: String, assetId: String, request: RequestAsset) = SuspendHelper.safeApiCall { apiService.putAsset("Bearer $authToken", assetId, request) }
    override suspend fun putAssetCover(authToken: String, assetId: String, file: MultipartBody.Part) = SuspendHelper.safeApiCall { apiService.putAssetCover("Bearer $authToken", assetId, file) }
    override suspend fun deleteAsset(authToken: String, assetId: String) = SuspendHelper.safeApiCall { apiService.deleteAsset("Bearer $authToken", assetId) }
}