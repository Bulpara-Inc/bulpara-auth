package com.bulpara.auth

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class AuthConfig(
    val googleWebClientId: String,
    val branding: AuthBranding = AuthBranding(),
)

data class AuthBranding(
    val title: String = "Sign in to get started",
    @DrawableRes val logoResId: Int = 0,
    val backgroundColor: Color = Color(0xFFFAF8F5),
)
