package org.delcom.pam_ifs23033_proyek1.network.assets.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestUserChange(
    val name: String,
    val username: String,
    val about: String? = null,
    val role: String? = null
)

@Serializable
data class RequestUserChangePassword(
    // URUTAN INI SANGAT PENTING: password lama di atas, newPassword di bawah
    val password: String,
    val newPassword: String
)
