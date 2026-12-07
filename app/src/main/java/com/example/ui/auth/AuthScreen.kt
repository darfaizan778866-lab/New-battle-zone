package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(
    onAuthSuccess: (preferAdminPortal: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedPortal by remember { mutableStateOf("CUSTOMER") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { onAuthSuccess(false) },
            onUnauthenticated = { /* Show interactive Google Sign-In button */ },
            scope = scope,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        // Atmospheric Esports Arena Header Backdrop
        Image(
            painter = painterResource(id = R.drawable.img_hero_arena_1796635663549),
            contentDescription = "Battlezone9t gaming lounge interior",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.35f),
                            ObsidianVoid.copy(alpha = 0.85f),
                            ObsidianVoid,
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            // Glowing Emblem Badge
            Surface(
                shape = CircleShape,
                color = ObsidianVoid,
                border = BorderStroke(
                    2.dp,
                    Brush.linearGradient(listOf(NeonCyan, ElectricViolet)),
                ),
                shadowElevation = 12.dp,
                modifier = Modifier.size(96.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_battlezone_emblem_1796635660492),
                    contentDescription = "Battlezone9t emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .clip(CircleShape),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "BATTLEZONE9T",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "NEXT-GEN GAMING CAFE & LIVE ARENA",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Hardware Highlights Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ArenaFeatureChip(Icons.Default.SportsEsports, "3x PS5", NeonCyan, Modifier.weight(1f))
                ArenaFeatureChip(Icons.Default.DirectionsCar, "G29 Sim", SolarAmber, Modifier.weight(1f))
                ArenaFeatureChip(Icons.Default.ViewInAr, "2x Quest 3", ElectricViolet, Modifier.weight(1f))
                ArenaFeatureChip(Icons.Default.VideogameAsset, "PC & Tekken", NeonCyan, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Portal Selector + Google Sign-In Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                shape = RoundedCornerShape(24.dp),
                color = CarbonSurface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, BorderSlate),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Customer vs Admin Portal Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ElevatedSlate)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PortalTabButton(
                            label = "Gamer Login",
                            icon = Icons.Default.SportsEsports,
                            selected = selectedPortal == "CUSTOMER",
                            accent = NeonCyan,
                            testTag = "auth_tab_customer",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedPortal = "CUSTOMER"
                                errorMessage = null
                            },
                        )
                        PortalTabButton(
                            label = "Owner Admin",
                            icon = Icons.Default.AdminPanelSettings,
                            selected = selectedPortal == "ADMIN",
                            accent = ElectricViolet,
                            testTag = "auth_tab_admin",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedPortal = "ADMIN"
                                errorMessage = null
                            },
                        )
                    }

                    Text(
                        text = if (selectedPortal == "CUSTOMER") {
                            "Sign in with your Google (Gmail) account to track live station availability, book PS5 / PC / G29 / VR slots, buy Tekken 3 coins, and pay via GPay or Paytm."
                        } else {
                            "Cafe Owner Portal: Sign in with your authorized owner Gmail account to manage live station timers, verify UPI UTR payments, log walk-in coins/boards, and track revenue."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CrimsonPulse.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, CrimsonPulse.copy(alpha = 0.5f)),
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonPulse,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    val buttonColor = if (selectedPortal == "CUSTOMER") NeonCyan else ElectricViolet
                    val buttonContentColor = if (selectedPortal == "CUSTOMER") ObsidianVoid else TextPrimary

                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            val preferAdmin = selectedPortal == "ADMIN"
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess(preferAdmin)
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                },
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonColor,
                            contentColor = buttonContentColor,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = buttonContentColor,
                                strokeWidth = 2.5.dp,
                            )
                        } else {
                            Icon(
                                imageVector = if (selectedPortal == "CUSTOMER") {
                                    Icons.AutoMirrored.Filled.Login
                                } else {
                                    Icons.Default.AdminPanelSettings
                                },
                                contentDescription = "Google Sign In",
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (selectedPortal == "CUSTOMER") {
                                    "Sign in with Google"
                                } else {
                                    "Owner Google Sign-In"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Text(
                        text = "Secured by Firebase Auth & Role-Based Firestore Access",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ArenaFeatureChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CarbonSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PortalTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accent.copy(alpha = 0.7f)) else null,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) accent else TextSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else TextSecondary,
            )
        }
    }
}
