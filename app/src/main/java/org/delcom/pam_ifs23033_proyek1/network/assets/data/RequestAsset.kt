package org.delcom.pam_ifs23033_proyek1.network.assets.data
import kotlinx.serialization.Serializable

@Serializable
data class RequestAsset (
    val name: String,
    val description: String,
    val status: String = "AVAILABLE",
    val size: String = "SMALL"
)