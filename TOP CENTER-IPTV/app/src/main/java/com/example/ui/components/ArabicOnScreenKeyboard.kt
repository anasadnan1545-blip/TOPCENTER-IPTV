package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

/**
 * Built-in Virtual On-Screen Arabic & English Smart Keyboard for TV & Android Simulator.
 * Allows easy typing and fast search for series like "أيلول" (Ailoul) or channels without needing
 * an external system keyboard.
 */
@Composable
fun ArabicOnScreenKeyboard(
    text: String,
    onTextChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = "لوحة المفاتيح العربية للبحث",
    quickSuggestions: List<String> = listOf("أيلول", "أرطغرل", "صلاح الدين", "جعفر العمدة", "باب الحارة", "المتوحش", "طائر الرفراف")
) {
    var isArabic by remember { mutableStateOf(true) }

    val arabicRow1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د")
    val arabicRow2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط", "ذ")
    val arabicRow3 = listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ", "أ", "إ")
    val arabicNumbers = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

    val englishRow1 = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P")
    val englishRow2 = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
    val englishRow3 = listOf("Z", "X", "C", "V", "B", "N", "M")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, BrandCyan.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(8.dp)
                .testTag("arabic_virtual_keyboard_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with current text and close icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = BrandCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Current Search Query Display Box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DarkBackground,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, if (text.isNotEmpty()) BrandCyan else DarkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (text.isEmpty()) "اكتب هنا أو اختر من المقترحات السريعة..." else text,
                            color = if (text.isEmpty()) TextMuted else Color.White,
                            fontSize = 15.sp,
                            fontWeight = if (text.isEmpty()) FontWeight.Normal else FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        if (text.isNotEmpty()) {
                            IconButton(
                                onClick = { onTextChange("") },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Search Tags (e.g., "أيلول", "أرطغرل", etc.)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "بحث سريع:",
                        color = BrandGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    quickSuggestions.take(5).forEach { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DarkSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(0.5.dp, BrandCyan.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clickable {
                                    onTextChange(suggestion)
                                    onSearch(suggestion)
                                    onDismiss()
                                }
                        ) {
                            Text(
                                text = suggestion,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Number row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    arabicNumbers.forEach { num ->
                        KeyButton(
                            text = num,
                            onClick = { onTextChange(text + num) },
                            modifier = Modifier.padding(2.dp).size(width = 30.dp, height = 34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Letters Rows based on Language
                if (isArabic) {
                    // Arabic Row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        arabicRow1.forEach { char ->
                            KeyButton(
                                text = char,
                                onClick = { onTextChange(text + char) },
                                modifier = Modifier.padding(1.5.dp).size(width = 28.dp, height = 36.dp)
                            )
                        }
                    }

                    // Arabic Row 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        arabicRow2.forEach { char ->
                            KeyButton(
                                text = char,
                                onClick = { onTextChange(text + char) },
                                modifier = Modifier.padding(1.5.dp).size(width = 28.dp, height = 36.dp)
                            )
                        }
                    }

                    // Arabic Row 3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        arabicRow3.forEach { char ->
                            KeyButton(
                                text = char,
                                onClick = { onTextChange(text + char) },
                                modifier = Modifier.padding(1.5.dp).size(width = 28.dp, height = 36.dp)
                            )
                        }
                    }
                } else {
                    // English Row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        englishRow1.forEach { char ->
                            KeyButton(
                                text = char,
                                onClick = { onTextChange(text + char) },
                                modifier = Modifier.padding(2.dp).size(width = 32.dp, height = 36.dp)
                            )
                        }
                    }

                    // English Row 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        englishRow2.forEach { char ->
                            KeyButton(
                                text = char,
                                onClick = { onTextChange(text + char) },
                                modifier = Modifier.padding(2.dp).size(width = 32.dp, height = 36.dp)
                            )
                        }
                    }

                    // English Row 3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        englishRow3.forEach { char ->
                            KeyButton(
                                text = char,
                                onClick = { onTextChange(text + char) },
                                modifier = Modifier.padding(2.dp).size(width = 32.dp, height = 36.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom Control Keys: Language, Space, Backspace, Search Submit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language Switch Button
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isArabic) Color(0xFF0284C7) else Color(0xFF475569),
                        modifier = Modifier
                            .height(36.dp)
                            .clickable { isArabic = !isArabic }
                            .padding(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "عربي" else "EN",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Spacebar Button
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkSurfaceElevated,
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier
                            .height(36.dp)
                            .weight(1f)
                            .clickable { onTextChange("$text ") }
                            .padding(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SpaceBar,
                                contentDescription = "Space",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "مسافة",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Backspace Button
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF991B1B).copy(alpha = 0.8f),
                        modifier = Modifier
                            .height(36.dp)
                            .clickable {
                                if (text.isNotEmpty()) {
                                    onTextChange(text.dropLast(1))
                                }
                            }
                            .padding(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Backspace",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "مسح",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Submit Search Button
                    Button(
                        onClick = {
                            onSearch(text)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandCyan),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "بحث",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = DarkSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}
