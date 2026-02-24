package com.bulpara.auth

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bulpara.auth.internal.AnimDuration
import com.bulpara.auth.internal.CornerRadius
import com.bulpara.auth.internal.GlassCircle
import com.bulpara.auth.internal.GoogleButton
import com.bulpara.auth.internal.GoogleGIcon
import com.bulpara.auth.internal.HeroArea
import com.bulpara.auth.internal.Spacing

@Composable
fun SignInScreen(
    config: AuthConfig,
    viewModel: SignInViewModel,
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val authState by viewModel.authManager.authState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var heroVisible by remember { mutableStateOf(false) }

    LaunchedEffect(authState) {
        if (authState is AuthState.SignedIn) onSignedIn()
    }

    LaunchedEffect(Unit) {
        heroVisible = true
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = config.branding.backgroundColor,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // ── Hero area (top ~55%) ────────────────────────────
            AnimatedVisibility(
                visible = heroVisible,
                enter = fadeIn(animationSpec = tween(durationMillis = AnimDuration.heroMs)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxSize(HeroArea.heightFraction)
                        .background(
                            Brush.linearGradient(config.branding.gradientColors),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        // Frosted glass circle with logo
                        if (config.branding.logoResId != 0) {
                            Box(
                                modifier = Modifier
                                    .size(GlassCircle.size)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = GlassCircle.backgroundAlpha)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(id = config.branding.logoResId),
                                    contentDescription = null,
                                    modifier = Modifier.size(GlassCircle.iconSize),
                                )
                            }

                            Spacer(modifier = Modifier.height(Spacing.xl))
                        }

                        // Title
                        Text(
                            text = config.branding.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = Spacing.xl),
                        )

                        // Subtitle
                        config.branding.subtitle?.let { subtitle ->
                            Spacer(modifier = Modifier.height(Spacing.sm))

                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                lineHeight = 24.sp,
                                modifier = Modifier.padding(horizontal = Spacing.xxl),
                            )
                        }
                    }
                }
            }

            // ── Sign-in area (bottom) ───────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing.xl)
                    .padding(bottom = Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Google sign-in button
                OutlinedButton(
                    onClick = {
                        (context as? Activity)?.let { activity ->
                            viewModel.signInWithGoogle(activity)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(GoogleButton.height),
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(CornerRadius.button),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                    ),
                    border = BorderStroke(1.dp, Color(GoogleButton.borderColor)),
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(Spacing.lg),
                            strokeWidth = Spacing.xxs,
                            color = config.branding.gradientColors.first(),
                        )
                    } else {
                        Icon(
                            imageVector = GoogleGIcon,
                            contentDescription = null,
                            modifier = Modifier.size(GoogleButton.iconSize),
                            tint = Color.Unspecified,
                        )

                        Spacer(modifier = Modifier.width(Spacing.sm))

                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color(GoogleButton.textColor),
                        )
                    }
                }

                uiState.error?.let { error ->
                    Spacer(modifier = Modifier.height(Spacing.md))

                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
