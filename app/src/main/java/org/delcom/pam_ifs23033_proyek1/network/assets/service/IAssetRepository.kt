package org.delcom.pam_ifs23033_proyek1.network.assets.service

import okhttp3.MultipartBody
import org.delcom.pam_ifs23033_proyek1.network.data.ResponseMessage
import org.delcom.pam_ifs23033_proyek1.network.assets.data.*

interface IAssetRepository {
    // Auth
    suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?>
    suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    // Users
    suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUser?>
    suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?>
    suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?>
    suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?>

    // Assets
    suspend fun getAssets(
        authToken: String,
        search: String? = null,
        page: Int = 1,
        perPage: Int = 10,
        status: String? = null,
        size: String? = null
    ): ResponseMessage<ResponseAssets?>

    suspend fun getAssetStats(authToken: String): ResponseMessage<ResponseAssetStats?>
    suspend fun postAsset(authToken: String, request: RequestAsset): ResponseMessage<ResponseAssetAdd?>
    suspend fun getAssetById(authToken: String, assetId: String): ResponseMessage<ResponseAsset?>
    suspend fun putAsset(authToken: String, assetId: String, request: RequestAsset): ResponseMessage<String?>
    suspend fun putAssetCover(authToken: String, assetId: String, file: MultipartBody.Part): ResponseMessage<String?>
    suspend fun deleteAsset(authToken: String, assetId: String): ResponseMessage<String?>
}