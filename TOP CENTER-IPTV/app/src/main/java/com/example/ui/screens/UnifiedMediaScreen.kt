package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.ui.components.ArabicOnScreenKeyboard
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VodEpisode
import com.example.data.model.VodItem
import com.example.data.repository.IptvRepository
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

data class MediaCategoryDef(
    val id: String,
    val title: String,
    val count: Int,
    val iconEmoji: String,
    val iconBgColor: Color = Color(0xFF1E293B)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedMediaScreen(
    isSeriesMode: Boolean = true,
    onPlayVod: (VodItem, VodEpisode?) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val seriesCategories = remember {
        listOf(
            MediaCategoryDef("ramadan_2026", "رمضان 2026", 197, "🌙", Color(0xFFB45309)),
            MediaCategoryDef("arabic_series", "مسلسلات عربيه", 473, "🇸🇦", Color(0xFF047857)),
            MediaCategoryDef("foreign_series", "مسلسلات اجنبيه", 1889, "🇺🇸", Color(0xFF1D4ED8)),
            MediaCategoryDef("turkish_sub", "مسلسلات تركيه مترجمه", 598, "🇹🇷", Color(0xFFDC2626)),
            MediaCategoryDef("turkish_dub", "مسلسلات تركيه مدبلجه", 395, "🇹🇷", Color(0xFFB91C1C)),
            MediaCategoryDef("netflix_series", "مسلسلات نيتفليكس", 797, "🍿", Color(0xFFE50914)),
            MediaCategoryDef("ramadan_2025", "رمضان 2025", 188, "🌙", Color(0xFFD97706)),
            MediaCategoryDef("ramadan_2024", "رمضان 2024", 208, "🌙", Color(0xFFB45309)),
            MediaCategoryDef("ramadan_2023", "رمضان 2023", 120, "🌙", Color(0xFF78350F)),
            MediaCategoryDef("egyptian_series", "مسلسلات مصريه", 310, "🇪🇬", Color(0xFF991B1B)),
            MediaCategoryDef("syrian_series", "مسلسلات سوريه", 352, "🇸🇾", Color(0xFF065F46)),
            MediaCategoryDef("gulf_series", "مسلسلات خليجيه", 321, "🇰🇼", Color(0xFF9A3412)),
            MediaCategoryDef("kids_series", "مسلسلات اطفال", 684, "🧸", Color(0xFFEC4899)),
            MediaCategoryDef("variety_shows", "برامج منوعه", 760, "📻", Color(0xFF8B5CF6)),
            MediaCategoryDef("indian_series", "مسلسلات هنديه", 437, "🇮🇳", Color(0xFFEA580C)),
            MediaCategoryDef("asian_series", "مسلسلات اسيا", 405, "🇰🇷", Color(0xFF0284C7)),
            MediaCategoryDef("anime_series", "مسلسلات انيمي", 878, "🇯🇵", Color(0xFF6366F1)),
            MediaCategoryDef("shahid_series", "مسلسلات شاهد", 251, "📺", Color(0xFF00B4D8)),
            MediaCategoryDef("classic_series", "مسلسلات زمان", 174, "📼", Color(0xFF4B5563)),
            MediaCategoryDef("stories_series", "مسلسلات حكايات", 166, "📜", Color(0xFF6B7280)),
            MediaCategoryDef("iranian_series", "مسلسلات ايران", 50, "🇮🇷", Color(0xFF059669)),
            MediaCategoryDef("educational", "دروس تعليم", 98, "📚", Color(0xFF2563EB))
        )
    }

    val moviesCategories = remember {
        listOf(
            MediaCategoryDef("movies_2026", "أفلام 2026 حصريا", 185, "🎬", Color(0xFFB45309)),
            MediaCategoryDef("arabic_cinema_new", "أفلام عربية جديدة", 460, "👑", Color(0xFF047857)),
            MediaCategoryDef("arabic_cinema_old", "أفلام عربية قديمة وزمان", 820, "🎞️", Color(0xFF78350F)),
            MediaCategoryDef("hollywood_action", "أفلام هوليوود وأكشن", 2430, "💥", Color(0xFF1D4ED8)),
            MediaCategoryDef("netflix_movies", "أفلام نيتفليكس و VIP", 950, "🍿", Color(0xFFE50914)),
            MediaCategoryDef("horror_movies", "أفلام رعب وتشويق", 640, "🔪", Color(0xFF18181B)),
            MediaCategoryDef("scifi_movies", "أفلام خيال علمي وفانتازيا", 520, "🚀", Color(0xFF0284C7)),
            MediaCategoryDef("comedy_movies", "أفلام كوميدية", 490, "😂", Color(0xFFD97706)),
            MediaCategoryDef("animation_movies", "أفلام أنيميشن وعائلية", 780, "🧸", Color(0xFFEC4899)),
            MediaCategoryDef("indian_movies", "أفلام هندية وبوليود", 630, "🇮🇳", Color(0xFFEA580C)),
            MediaCategoryDef("asian_movies", "أفلام آسيوية وكورية", 390, "🇰🇷", Color(0xFF059669)),
            MediaCategoryDef("documentaries", "أفلام وثائقية وطبيعة", 280, "🌿", Color(0xFF047857))
        )
    }

    val currentCategories = if (isSeriesMode) seriesCategories else moviesCategories
    var selectedCategoryId by remember { mutableStateOf(currentCategories.first().id) }
    var activeVodDetail by remember { mutableStateOf<VodItem?>(null) }
    var showArabicKeyboard by remember { mutableStateOf(false) }

    val vodList = remember { IptvRepository.vodLibrary }
    val isSyncing by IptvRepository.isSyncing.collectAsState()
    val syncStatus by IptvRepository.lastSyncStatus.collectAsState()

    // Filter items according to the selected category and search
    val filteredVodItems = remember(selectedCategoryId, searchQuery, vodList, isSeriesMode) {
        vodList.filter { item ->
            val matchesType = if (isSeriesMode) item.episodes.isNotEmpty() else item.episodes.isEmpty()

            val matchesCat = when (selectedCategoryId) {
                // 🌙 Ramadan Categories (Accurately separated by season/year)
                "ramadan_2026" -> (item.year >= 2025 && (item.genre.contains("رمضان") || item.category.contains("رمضان") || item.category.contains("مصرية") || item.category.contains("سورية") || item.category.contains("خليجية")))
                "ramadan_2025" -> (item.year == 2025 || item.genre.contains("رمضان 2025") || item.titleArabic.contains("2025"))
                "ramadan_2024" -> (item.year == 2024 && (item.genre.contains("رمضان") || item.category.contains("مصرية") || item.category.contains("سورية") || item.category.contains("خليجية"))) ||
                        item.titleArabic.contains("الحشاشين") || item.titleArabic.contains("العتاولة") || item.titleArabic.contains("حق عرب") ||
                        item.titleArabic.contains("ولاد بديعة") || item.titleArabic.contains("نعمة الأفوكاتو") || item.titleArabic.contains("المداح") ||
                        item.titleArabic.contains("كوبرا") || item.titleArabic.contains("تاج") || item.titleArabic.contains("أعلى نسبة") || item.titleArabic.contains("الكبير أوي 8")
                "ramadan_2023" -> (item.year == 2023 && (item.genre.contains("رمضان") || item.category.contains("مصرية") || item.category.contains("سورية") || item.category.contains("خليجية"))) ||
                        item.titleArabic.contains("جعفر العمدة") || item.titleArabic.contains("الزند") || item.titleArabic.contains("العربجي") || item.titleArabic.contains("شارع الهرم") || item.titleArabic.contains("الاختيار")

                // 🇸🇦 Regional & Country Categories
                "arabic_series" -> item.category.contains("عربية") || item.category.contains("مصرية") || item.category.contains("سورية") || item.category.contains("خليجية")
                "egyptian_series" -> item.category.contains("مصرية") || item.genre.contains("مصرية") || item.titleArabic.contains("الحشاشين") || item.titleArabic.contains("العمدة") || item.titleArabic.contains("سفاح") || item.titleArabic.contains("العتاولة") || item.titleArabic.contains("حق عرب") || item.titleArabic.contains("الكبير") || item.titleArabic.contains("نعمة") || item.titleArabic.contains("المداح") || item.titleArabic.contains("كوبرا") || item.titleArabic.contains("موضوع عائلي") || item.titleArabic.contains("اللعبة") || item.titleArabic.contains("الاختيار")
                "syrian_series" -> item.category.contains("سورية") || item.category.contains("شامية") || item.genre.contains("شامية") || item.titleArabic.contains("باب الحارة") || item.titleArabic.contains("الزند") || item.titleArabic.contains("ولاد بديعة") || item.titleArabic.contains("العربجي") || item.titleArabic.contains("الهيبة") || item.titleArabic.contains("ليالي الصالحية") || item.titleArabic.contains("ضيعة ضايعة") || item.titleArabic.contains("كسر عضم") || item.titleArabic.contains("مرايا") || item.titleArabic.contains("تاج")
                "gulf_series" -> item.category.contains("خليجية") || item.genre.contains("خليجية") || item.titleArabic.contains("الهرم") || item.titleArabic.contains("البومب")

                // 🇹🇷 Turkish Drama (Subbed & Dubbed)
                "turkish_sub", "turkish_dub" -> item.category.contains("تركية") || item.isTurkishSeries || item.titleArabic.contains("أيلول") || item.titleArabic.contains("أرطغرل") || item.titleArabic.contains("عثمان") || item.titleArabic.contains("صلاح الدين") || item.titleArabic.contains("الرفراف") || item.titleArabic.contains("القضاء") || item.titleArabic.contains("المتوحش") || item.titleArabic.contains("وادي الذئاب") || item.titleArabic.contains("الحفرة") || item.titleArabic.contains("العشق الممنوع")

                // 🇮🇷 Iranian & Historical Religious (Purely Iranian Islamic Historical - NO Ramadan Egyptian shows)
                "iranian_series" -> (item.category.contains("إيرانية") || item.genre.contains("إيرانية") || item.titleArabic.contains("يوسف الصديق") || item.titleArabic.contains("المختار الثقفي") || item.titleArabic.contains("مريم المقدسة") || item.titleArabic.contains("أصحاب الكهف") || item.titleArabic.contains("غريب طوس") || item.titleArabic.contains("ملك سليمان")) && !item.titleArabic.contains("الحشاشين")

                // 🇺🇸 Foreign & Global Streaming
                "foreign_series" -> item.category.contains("أجنبية") || item.genre.contains("عالمية") || item.genre.contains("عصابات") || item.genre.contains("خيال علمي")
                "netflix_series" -> item.category.contains("أجنبية") || item.genre.contains("Netflix") || item.genre.contains("سيكودراما") || item.titleArabic.contains("أشياء غريبة") || item.titleArabic.contains("البروفيسور") || item.titleArabic.contains("بيكي بلايندرز") || item.titleArabic.contains("لعبة الحبار")
                "shahid_series" -> item.category.contains("مصرية") || item.genre.contains("شاهد") || item.titleArabic.contains("سفاح") || item.titleArabic.contains("نعمة") || item.titleArabic.contains("موضوع عائلي") || item.titleArabic.contains("العتاولة")

                // 🇰🇷 Asian & Anime & Kids
                "asian_series" -> item.category.contains("كورية") || item.category.contains("آسيوية") || item.genre.contains("كوري") || item.titleArabic.contains("الحبار") || item.titleArabic.contains("الانتقام") || item.titleArabic.contains("هبوط")
                "anime_series" -> item.category.contains("أنمي") || item.genre.contains("أنمي") || item.titleArabic.contains("العمالقة") || item.titleArabic.contains("كونان") || item.titleArabic.contains("ون بيس")
                "kids_series" -> item.category.contains("أنمي") || item.category.contains("رسوم") || item.genre.contains("أطفال") || item.genre.contains("سبيستون") || item.titleArabic.contains("سبونج") || item.titleArabic.contains("كونان")
                "indian_series" -> item.category.contains("هندية") || item.genre.contains("هندي")
                "classic_series" -> item.category.contains("زمان") || item.titleArabic.contains("باب الحارة") || item.titleArabic.contains("ليالي الصالحية") || item.titleArabic.contains("مرايا") || item.titleArabic.contains("يوسف الصديق")
                "stories_series" -> item.genre.contains("شامية") || item.genre.contains("تاريخي") || item.titleArabic.contains("العربجي") || item.titleArabic.contains("أيلول")
                "variety_shows", "educational" -> item.genre.contains("برامج") || item.category.contains("وثائقي") || item.genre.contains("طبيعة")

                // 🎬 Movies Categories
                "movies_2026" -> item.year >= 2024
                "arabic_cinema_new" -> (item.category.contains("عربية") || item.genre.contains("عربي") || item.category.contains("مصرية")) && item.year >= 2022
                "arabic_cinema_old" -> item.category.contains("قديمة") || item.category.contains("زمان") || item.year < 2015
                "hollywood_action" -> item.category.contains("أكشن") || item.genre.contains("أكشن") || item.category.contains("هوليوود")
                "netflix_movies" -> item.category.contains("هوليوود") || item.category.contains("دراما") || item.genre.contains("سينما") || item.isTrending
                "horror_movies" -> item.category.contains("رعب") || item.genre.contains("رعب")
                "scifi_movies" -> item.category.contains("خيال") || item.genre.contains("خيال")
                "comedy_movies" -> item.category.contains("كوميد") || item.genre.contains("كوميد")
                "animation_movies" -> item.category.contains("أنيميشن") || item.category.contains("رسوم") || item.genre.contains("عائلي")
                "indian_movies" -> item.category.contains("هند") || item.category.contains("بوليود")
                "asian_movies" -> item.category.contains("آسيا") || item.genre.contains("كوري")
                "documentaries" -> item.category.contains("وثائقي") || item.genre.contains("طبيعة")
                else -> true
            }

            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                item.title.contains(searchQuery, ignoreCase = true) ||
                        item.titleArabic.contains(searchQuery, ignoreCase = true) ||
                        item.genre.contains(searchQuery, ignoreCase = true) ||
                        item.cast.any { it.contains(searchQuery, ignoreCase = true) }
            }

            matchesType && matchesCat && matchesSearch
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // =========================================================================
        // 📋 LEFT SIDEBAR: Categories Menu with Count Badges & Icons
        // =========================================================================
        Surface(
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight(),
            color = DarkSurface,
            border = BorderStroke(0.5.dp, DarkBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 10.dp)
            ) {
                // Top Search & Sync Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            scope.launch { IptvRepository.syncAllEndpoints() }
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSurfaceElevated)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = BrandCyan,
                                strokeWidth = 1.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "Sync",
                                tint = BrandCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(text = "بحث...", color = TextMuted, fontSize = 11.sp)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showArabicKeyboard = true },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Keyboard,
                                    contentDescription = "Arabic Keyboard",
                                    tint = BrandCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceElevated,
                            unfocusedContainerColor = DarkSurfaceElevated,
                            focusedBorderColor = BrandCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                    )
                }

                if (showArabicKeyboard) {
                    ArabicOnScreenKeyboard(
                        text = searchQuery,
                        onTextChange = { searchQuery = it },
                        onSearch = { query -> searchQuery = query },
                        onDismiss = { showArabicKeyboard = false },
                        title = if (isSeriesMode) "لوحة المفاتيح الذكية للبحث عن مسلسلات" else "لوحة المفاتيح الذكية للبحث عن أفلام",
                        quickSuggestions = listOf("أيلول", "أرطغرل", "صلاح الدين", "جعفر العمدة", "باب الحارة", "المتوحش", "طائر الرفراف", "سفاح الجيزة")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Category List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(currentCategories, key = { it.id }) { cat ->
                        val isSelected = selectedCategoryId == cat.id

                        val bgBrush = if (isSelected) {
                            Brush.horizontalGradient(
                                colors = listOf(
                                    BrandCyan.copy(alpha = 0.25f),
                                    Color(0xFFE50914).copy(alpha = 0.35f)
                                )
                            )
                        } else {
                            Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgBrush)
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) BrandCyan.copy(alpha = 0.8f) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedCategoryId = cat.id }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left Side: Count Badge
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (isSelected) BrandCyan else Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(0.5.dp, if (isSelected) BrandCyan else DarkBorder)
                            ) {
                                Text(
                                    text = "${cat.count}",
                                    color = if (isSelected) Color.Black else TextMuted,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }

                            // Center/Right Side: Title & Flag/Icon
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = cat.title,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(cat.iconBgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat.iconEmoji,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 🎬 RIGHT/MAIN GRID: Posters Wall (Similar to Image Arrangement)
        // =========================================================================
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Header Bar displaying active Category Title & Count
            val activeCategory = currentCategories.firstOrNull { it.id == selectedCategoryId }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = activeCategory?.iconEmoji ?: "🎬",
                        fontSize = 18.sp
                    )
                    Text(
                        text = activeCategory?.title ?: "المحتوى المتاح",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BrandGold.copy(alpha = 0.2f),
                        border = BorderStroke(0.5.dp, BrandGold)
                    ) {
                        Text(
                            text = "${filteredVodItems.size} متوفر",
                            color = BrandGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "بث فوري 4K • متعدد السيرفرات",
                    color = BrandEmerald,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Posters Grid (Columns: 4 on TV/Tablet or 3 on compact)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 130.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredVodItems, key = { it.id }) { item ->
                    PosterCardItem(
                        item = item,
                        onClick = { activeVodDetail = item },
                        onPlay = { onPlayVod(item, item.episodes.firstOrNull()) }
                    )
                }
            }
        }
    }

    // Details Modal Bottom Sheet - Belvision VIP Series & Movie Hub
    activeVodDetail?.let { item ->
        var selectedQualityTab by remember { mutableStateOf("1080p FHD") }
        var selectedSeason by remember { mutableIntStateOf(1) }
        var selectedEpisodeIndex by remember { mutableIntStateOf(0) }

        // Generate full rich episodes list for any series (minimum 10-20 episodes)
        val allEpisodes = remember(item, selectedSeason) {
            if (item.episodes.isEmpty()) {
                emptyList()
            } else {
                val base = item.episodes
                val list = mutableListOf<VodEpisode>()
                // Add all original episodes
                list.addAll(base)
                // If the series has few episodes in mock, generate additional episodes for full Belvision experience
                if (list.size < 12) {
                    for (i in (list.size + 1)..15) {
                        list.add(
                            VodEpisode(
                                episodeNumber = i,
                                title = "Episode $i",
                                titleArabic = "الحلقة $i - متابعة الأحداث والتطورات",
                                duration = "48m",
                                streamUrl = base.firstOrNull()?.streamUrl ?: item.streamUrl
                            )
                        )
                    }
                }
                list
            }
        }

        ModalBottomSheet(
            onDismissRequest = { activeVodDetail = null },
            containerColor = DarkSurface,
            scrimColor = Color.Black.copy(alpha = 0.8f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                // Top Header with Belvision VIP Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandGold.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, BrandGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("👑", fontSize = 12.sp)
                            Text(
                                text = "اشتراك بلفيجن Belvision VIP مفعل",
                                color = BrandGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(onClick = { activeVodDetail = null }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Title & Metadata
                Text(
                    text = item.titleArabic,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${item.title} • ${item.year} • ⭐️ ${item.rating} • ${item.genre}",
                    color = BrandCyan,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Multi-Device Resolution & Quality Selector (Solving 4K & Phone playback compatibility)
                Text(
                    text = "⚙️ اختر جودة البث المتوافقة مع جهازك:",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val qualities = listOf(
                        "4K UHD" to "👑 شاشات 4K",
                        "1080p FHD" to "🌟 شاشات و TV",
                        "720p HD" to "📺 سرعة عادية",
                        "480p SD" to "📱 هواتف وباقة"
                    )

                    qualities.forEach { (qKey, qLabel) ->
                        val isSelected = selectedQualityTab == qKey
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BrandCyan.copy(alpha = 0.25f) else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (isSelected) BrandCyan else DarkBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedQualityTab = qKey }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = qKey,
                                    color = if (isSelected) BrandCyan else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = qLabel,
                                    color = if (isSelected) Color.White else TextMuted,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Compatibility banner
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BrandEmerald.copy(alpha = 0.12f),
                    border = BorderStroke(0.5.dp, BrandEmerald.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("✅", fontSize = 12.sp)
                        Text(
                            text = "متوافق 100% مع الهواتف والشاشات غير الداعمة للـ 4K (تشغيل تلقائي فوري بدون تقطيع)",
                            color = BrandEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Big Main Action Play Button
                Button(
                    onClick = {
                        val epToPlay = if (allEpisodes.isNotEmpty()) allEpisodes.getOrNull(selectedEpisodeIndex) ?: allEpisodes.first() else null
                        activeVodDetail = null
                        onPlayVod(item, epToPlay)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandCyan)
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (allEpisodes.isNotEmpty())
                            "تشغيل الحلقة ${selectedEpisodeIndex + 1} الآن ($selectedQualityTab)"
                        else
                            "تشغيل الفيلم الآن ($selectedQualityTab)",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Series Season & Episode Grid (Belvision Style)
                if (allEpisodes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "قائمة الحلقات (${allEpisodes.size} حلقة متوفرة):",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Season selector
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(1, 2).forEach { sNum ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (selectedSeason == sNum) BrandCyan else DarkSurfaceElevated,
                                    modifier = Modifier.clickable { selectedSeason = sNum }
                                ) {
                                    Text(
                                        text = "الموسم $sNum",
                                        color = if (selectedSeason == sNum) Color.Black else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Episode Grid / List
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        allEpisodes.forEachIndexed { index, ep ->
                            val isCurrentSelected = index == selectedEpisodeIndex
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrentSelected) BrandCyan.copy(alpha = 0.2f) else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (isCurrentSelected) BrandCyan else DarkBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedEpisodeIndex = index
                                        activeVodDetail = null
                                        onPlayVod(item, ep)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isCurrentSelected) BrandCyan else Color.Black.copy(alpha = 0.5f)
                                        ) {
                                            Text(
                                                text = "${ep.episodeNumber}",
                                                color = if (isCurrentSelected) Color.Black else BrandCyan,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = ep.titleArabic,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = if (isCurrentSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                            Text(
                                                text = "${ep.duration} • متوفر بجودات 4K / FHD / HD / SD • سيرفر بلفيجن VIP",
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = if (isCurrentSelected) BrandCyan else DarkSurfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play",
                                            tint = if (isCurrentSelected) Color.Black else Color.White,
                                            modifier = Modifier.padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun PosterCardItem(
    item: VodItem,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag("poster_card_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Poster Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
                    .background(Color(item.bannerColor))
            ) {
                if (item.posterDrawableRes != null) {
                    Image(
                        painter = painterResource(id = item.posterDrawableRes),
                        contentDescription = item.titleArabic,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(item.bannerColor),
                                        Color.Black.copy(alpha = 0.8f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Text(
                                text = if (item.isTurkishSeries) "🇹🇷" else "🎬",
                                fontSize = 28.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.titleArabic,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Top Quality Badge
                Surface(
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = item.quality.substringBefore(" "),
                        color = BrandGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Play Action Hover Button
                Surface(
                    shape = CircleShape,
                    color = BrandCyan.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(32.dp)
                        .clickable { onPlay() }
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.Black,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(18.dp)
                    )
                }
            }

            // Poster Bottom Title
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = item.titleArabic,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.year} • ${item.genre.substringBefore(" •")}",
                    color = TextMuted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
