package org.delcom.pam_ifs23033_proyek1.network.assets.data
import kotlinx.serialization.Serializable

@Serializable data class ResponseAssets (val assets: List<ResponseAssetData>)
@Serializable data class ResponseAsset (val asset: ResponseAssetData)
@Serializable data class ResponseAssetAdd (val assetId: String)
@Serializable data class ResponseAssetStats (val stats: ResponseAssetStatsData)

@Serializable
data class ResponseAssetData(
    val id: String = "", val userId: String = "", val name: String, val description: String,
    val status: String = "AVAILABLE", val cover: String? = null, val size: String = "SMALL",
    val createdAt: String = "", var updatedAt: String = ""
)

@Serializable
data class ResponseAssetStatsData(val total: Long = 0, val available: Long = 0, val borrowed: Long = 0)