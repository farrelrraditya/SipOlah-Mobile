package com.example.sipolahmobile.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val username: String,
    val password: String,
    @SerializedName("device_name") val deviceName: String = "android"
)

data class AdminDto(
    @SerializedName("id_admin") val idAdmin: Long,
    val nama: String,
    val username: String,
    val role: String
)

data class LoginDataDto(
    val token: String,
    @SerializedName("token_type") val tokenType: String? = null,
    @SerializedName("expires_at") val expiresAt: String? = null,
    val admin: AdminDto
)

data class ChangePasswordRequest(
    @SerializedName("password_lama") val passwordLama: String,
    @SerializedName("password_baru") val passwordBaru: String,
    @SerializedName("konfirmasi_password_baru") val konfirmasiPasswordBaru: String
)
