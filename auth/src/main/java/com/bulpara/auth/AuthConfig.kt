package com.bulpara.auth

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class AuthConfig(
    val googleWebClientId: String,
    val branding: AuthBranding = AuthBranding(),
)

data class FeatureHighlight(
    val icon: ImageVector,
    val text: String,
)

data class AuthBranding(
    val title: String = "Welcome",
    val subtitle: String? = null,
    @DrawableRes val logoResId: Int = 0,
    val gradientColors: List<Color> = listOf(Color(0xFF5C6BC0), Color(0xFF00BFA6)),
    val backgroundColor: Color = Color(0xFFFAF8F5),
    val featureHighlights: List<FeatureHighlight> = emptyList(),
)
