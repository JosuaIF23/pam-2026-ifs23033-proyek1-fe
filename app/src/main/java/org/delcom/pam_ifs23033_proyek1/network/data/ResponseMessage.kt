package org.delcom.pam_ifs23033_proyek1.network.data
import kotlinx.serialization.Serializable

@Serializable
data class ResponseMessage<T>(val status: String, val message: String, val data: T? = null)