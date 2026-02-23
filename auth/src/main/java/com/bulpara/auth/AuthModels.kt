package com.bulpara.auth

import com.google.gson.annotations.SerializedName

data class GoogleAuthRequest(
    @SerializedName("id_token") val idToken: String,
)

data class AuthResponse(
    val token: String,
    val user: UserProfile,
)

data class UserProfile(
    val id: String,
    val email: String,
    val tier: String,
    @SerializedName("credits_remaining") val creditsRemaining: Int,
    @SerializedName("credits_reset_date") val creditsResetDate: String,
)
