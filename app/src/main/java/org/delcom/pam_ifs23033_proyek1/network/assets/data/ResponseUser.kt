package org.delcom.pam_ifs23033_proyek1.network.assets.data
import kotlinx.serialization.Serializable

@Serializable data class ResponseUser (val user: ResponseUserData)
@Serializable data class ResponseUserData(
    val id: String, val name: String, val username: String, val about: String? = null,
    val role: String? = null, val createdAt: String, val updatedAt: String
)