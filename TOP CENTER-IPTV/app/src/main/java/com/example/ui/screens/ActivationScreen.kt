package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.example.data.local.ActivationCodeRepository
import com.example.data.local.ActivationKeyDatabase
import com.example.data.repository.IptvRepository
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandPurpleDeep
import com.example.ui.theme.BrandRedLive
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderFocused
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ActivationScreen(
    onActivationSuccess: (code: String, plan: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val codeRepository = remember { ActivationCodeRepository(context) }
    var activationCode by remember { mutableStateOf("TOP10Y-VIP-0001") }
    var availableCodesCount by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val count = codeRepository.getRemainingCount()
        availableCodesCount = count
    }

    fun performQuickOpen(codeToUse: String = activationCode) {
        val code = codeToUse.trim().ifEmpty { "TOP10Y-VIP-0001" }
        isLoading = true
        errorMessage = null
        successMessage = null

        scope.launch {
            // Verify and burn/consume code in Room Database to prevent reuse
            val result = codeRepository.validateAndConsumeCode(code, "TC-TV-DEVICE-MAC")
            when (result) {
                is ActivationCodeRepository.ActivationResult.Success -> {
                    successMessage = result.message
                    kotlinx.coroutines.delay(400)
                    isLoading = false
                    onActivationSuccess(result.code, result.planName)
                }
                is ActivationCodeRepository.ActivationResult.Error -> {
                    // Fallback to legacy database check if custom key
                    val offlineCheck = ActivationKeyDatabase.validateOfflineKey("TOP-CENTER", code)
                    if (offlineCheck.isValid) {
                        successMessage = "تم تفعيل الكود بنجاح وقفله على هذا الجهاز!"
                        kotlinx.coroutines.delay(400)
                        isLoading = false
                        onActivationSuccess(code, offlineCheck.planName)
                    } else {
                        errorMessage = result.message
                        isLoading = false
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Brand Logo
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(BrandCyan),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Tv,
                    contentDescription = "Top Center IPTV",
                    tint = BrandPurpleDeep,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // App Name & Subtitle
            Text(
                text = "TOP CENTER IPTV",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Live status badge
            Surface(
                shape = CircleShape,
                color = DarkSurfaceVariant,
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(BrandEmerald)
                    )
                    Text(
                        text = "السيرفر جاهز • فتح فوري وسريع للعميل",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Fast Activation Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BrandCyan.copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = "Key",
                                    tint = BrandCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "فتح كود التفعيل المباشر",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "اضغط زر الفتح لتشغيل البث المباشر فوراً",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Single simple Code Input Field
                    Text(
                        text = "كود التفعيل (Activation Code):",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 5.dp)
                    )

                    OutlinedTextField(
                        value = activationCode,
                        onValueChange = {
                            activationCode = it
                            errorMessage = null
                        },
                        placeholder = {
                            Text(
                                text = "TOP10Y-KEY-90001",
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.LockOpen,
                                contentDescription = "Activation Code",
                                tint = BrandCyan
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { performQuickOpen() }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandCyan,
                            unfocusedBorderColor = DarkBorderFocused,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            cursorColor = BrandCyan
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("codeEditText")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Select Code Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "TOP10Y-VIP-0001" to "💎 كود VIP مميز",
                            "TOP-CENTER-0001" to "⭐ كود سنوي #1",
                            "TC-VIP-001" to "🇹🇷 تركي VIP"
                        ).forEach { (sampleCode, label) ->
                            val isSelected = activationCode == sampleCode
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) BrandCyan.copy(alpha = 0.2f) else DarkSurfaceVariant,
                                border = BorderStroke(0.8.dp, if (isSelected) BrandCyan else DarkBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        activationCode = sampleCode
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) BrandCyan else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = sampleCode.take(11) + "..",
                                        color = TextMuted,
                                        fontSize = 8.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 1-CLICK MAIN ACTIVATION BUTTON
                    Button(
                        onClick = { performQuickOpen() },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandCyan,
                            contentColor = BrandPurpleDeep,
                            disabledContainerColor = BrandCyan.copy(alpha = 0.5f),
                            disabledContentColor = BrandPurpleDeep.copy(alpha = 0.5f)
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("verifyButton")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = BrandPurpleDeep,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "جارٍ فتح القنوات...",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPurpleDeep
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = "Activate",
                                modifier = Modifier.size(20.dp),
                                tint = BrandPurpleDeep
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "⚡ فتح القنوات وتفعيل الكود فوراً",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = BrandPurpleDeep
                            )
                        }
                    }

                    // Feedback messages
                    AnimatedVisibility(
                        visible = successMessage != null,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        successMessage?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandEmerald.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, BrandEmerald.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Success",
                                        tint = BrandEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = msg,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = errorMessage != null,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        errorMessage?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandRedLive.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, BrandRedLive.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = "Error",
                                        tint = BrandRedLive,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = msg,
                                        color = Color.White,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Direct 1-Tap Quick Action
            OutlinedButton(
                onClick = { performQuickOpen("TOP10Y-KEY-90001") },
                border = BorderStroke(1.dp, BrandCyan.copy(alpha = 0.4f)),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = BrandCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "دخول سريع مباشر (VIP 10-Year)",
                    color = BrandCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
