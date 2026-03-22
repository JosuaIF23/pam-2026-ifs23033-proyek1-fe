package org.delcom.pam_ifs23033_proyek1.network.assets.service

import okhttp3.MultipartBody
import org.delcom.pam_ifs23033_proyek1.network.data.ResponseMessage
import org.delcom.pam_ifs23033_proyek1.network.assets.data.*
import retrofit2.http.*

interface AssetApiService {
    @POST("auth/register") suspend fun postRegister(@Body request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    @POST("auth/login") suspend fun postLogin(@Body request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    @POST("auth/logout") suspend fun postLogout(@Body request: RequestAuthLogout): ResponseMessage<String?>
    @POST("auth/refresh-token") suspend fun postRefreshToken(@Body request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    @GET("users/me") suspend fun getUserMe(@Header("Authorization") authToken: String): ResponseMessage<ResponseUser?>
    @PUT("users/me") suspend fun putUserMe(@Header("Authorization") authToken: String, @Body request: RequestUserChange): ResponseMessage<String?>
    @PUT("users/me/password") suspend fun putUserMePassword(@Header("Authorization") authToken: String, @Body request: RequestUserChangePassword): ResponseMessage<String?>
    @Multipart @PUT("users/me/photo") suspend fun putUserMePhoto(@Header("Authorization") authToken: String, @Part file: MultipartBody.Part): ResponseMessage<String?>

    @GET("assets") suspend fun getAssets(@Header("Authorization") authToken: String, @Query("search") search: String? = null, @Query("page") page: Int = 1, @Query("perPage") perPage: Int = 10, @Query("status") status: String? = null, @Query("size") size: String? = null): ResponseMessage<ResponseAssets?>
    @GET("assets/stats") suspend fun getAssetStats(@Header("Authorization") authToken: String): ResponseMessage<ResponseAssetStats?>
    @POST("assets") suspend fun postAsset(@Header("Authorization") authToken: String, @Body request: RequestAsset): ResponseMessage<ResponseAssetAdd?>
    @GET("assets/{assetId}") suspend fun getAssetById(@Header("Authorization") authToken: String, @Path("assetId") assetId: String): ResponseMessage<ResponseAsset?>
    @PUT("assets/{assetId}") suspend fun putAsset(@Header("Authorization") authToken: String, @Path("assetId") assetId: String, @Body request: RequestAsset): ResponseMessage<String?>
    @Multipart @PUT("assets/{assetId}/cover") suspend fun putAssetCover(@Header("Authorization") authToken: String, @Path("assetId") assetId: String, @Part file: MultipartBody.Part): ResponseMessage<String?>
    @DELETE("assets/{assetId}") suspend fun deleteAsset(@Header("Authorization") authToken: String, @Path("assetId") assetId: String): ResponseMessage<String?>
}