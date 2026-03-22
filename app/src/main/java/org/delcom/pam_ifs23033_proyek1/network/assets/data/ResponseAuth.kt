package org.delcom.pam_ifs23033_proyek1.network.assets.data
import kotlinx.serialization.Serializable

@Serializable data class ResponseAuthRegister (val userId: String)
@Serializable data class ResponseAuthLogin (val authToken: String, val refreshToken: String)