package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.LiveTv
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.VodEpisode
import com.example.data.model.VodItem
import com.example.data.repository.IptvRepository
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VodScreen(
    onPlayVod: (VodItem, VodEpisode?) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedVodCategory by remember { mutableStateOf("الكل") }
    var activeVodDetail by remember { mutableStateOf<VodItem?>(null) }
    val scope = rememberCoroutineScope()

    val isSyncing by IptvRepository.isSyncing.collectAsState()
    val syncStatus by IptvRepository.lastSyncStatus.collectAsState()

    val vodCategories = listOf(
        "الكل",
        "🌙 مسلسلات رمضان الحصرية",
        "🇹🇷 مسلسلات تركية (قصة عشق)",
        "🇸🇾 مسلسلات سورية وشامية",
        "🇪🇬 مسلسلات مصرية وعربية",
        "🇺🇸 مسلسلات أجنبية (HBO • Netflix)",
        "🇰🇷 مسلسلات كورية (K-Drama)",
        "🇯🇵 مسلسلات أنمي وسبيستون",
        "👑 أفلام عربية جديدة (سينما VIP)",
        "🎞️ أفلام عربية قديمة وكلاسيكية",
        "🎬 سينما العالم (World Movies 4K)",
        "💥 أفلام هوليوود وأكشن",
        "🔪 أفلام رعب وتشويق",
        "🚀 أفلام خيال علمي وفانتازيا",
        "🎭 أفلام دراما وجريمة",
        "🍿 أفلام كوميدية ورومانسية",
        "🧸 أفلام أنيميشن وعائلة",
        "🌏 سينما آسيا وكوريا",
        "🇮🇳 سينما بوليود والهند",
        "🌿 أفلام وثائقية وطبيعة",
        "موقع Ashq.on (مسلسلات)",
        "موقع Akwan (أفلام ومسلسلات)",
        "موقع Allo TV (أفلام ومسلسلات)"
    )
    val vodList = remember { IptvRepository.vodLibrary }

    val filteredList = remember(selectedVodCategory, searchQuery, vodList) {
        vodList.filter { item ->
            val matchesCategory = when (selectedVodCategory) {
                "الكل" -> true
                "🌙 مسلسلات رمضان الحصرية" -> item.category.contains("رمضان") || item.genre.contains("رمضان")
                "🇹🇷 مسلسلات تركية (قصة عشق)" -> item.category.contains("تركية") || item.isTurkishSeries || item.sourceProvider.contains("Ashq.on", ignoreCase = true)
                "🇸🇾 مسلسلات سورية وشامية" -> item.category.contains("سورية") || item.category.contains("شامية") || item.genre.contains("شامية")
                "🇪🇬 مسلسلات مصرية وعربية" -> item.category.contains("مصرية") || (item.category.contains("عربية") && item.episodes.isNotEmpty())
                "🇺🇸 مسلسلات أجنبية (HBO • Netflix)" -> item.category.contains("أجنبية") || (item.genre.contains("عالمية") && item.episodes.isNotEmpty())
                "🇰🇷 مسلسلات كورية (K-Drama)" -> item.category.contains("كورية") || (item.genre.contains("كوري") && item.episodes.isNotEmpty())
                "🇯🇵 مسلسلات أنمي وسبيستون" -> item.category.contains("أنمي") || item.genre.contains("أنمي") || item.genre.contains("كونان")
                "👑 أفلام عربية جديدة (سينما VIP)" -> (item.category.contains("عربية ومصرية") || (item.genre.contains("عربي") && item.year >= 2020)) && item.episodes.isEmpty()
                "🎞️ أفلام عربية قديمة وكلاسيكية" -> (item.category.contains("قديمة") || item.category.contains("كلاسيكية") || item.year < 2015) && item.category.contains("عربية") && item.episodes.isEmpty()
                "🎬 سينما العالم (World Movies 4K)" -> item.episodes.isEmpty() || item.category.contains("أفلام") || item.category.contains("سينما")
                "💥 أفلام هوليوود وأكشن" -> (item.category.contains("أكشن") || item.genre.contains("أكشن")) && item.episodes.isEmpty()
                "🔪 أفلام رعب وتشويق" -> (item.category.contains("رعب") || item.genre.contains("رعب")) && item.episodes.isEmpty()
                "🚀 أفلام خيال علمي وفانتازيا" -> (item.category.contains("خيال علمي") || item.genre.contains("خيال")) && item.episodes.isEmpty()
                "🎭 أفلام دراما وجريمة" -> (item.category.contains("دراما") || item.genre.contains("جريمة")) && item.episodes.isEmpty()
                "🍿 أفلام كوميدية ورومانسية" -> (item.category.contains("كوميدي") || item.genre.contains("رومانسي")) && item.episodes.isEmpty()
                "🧸 أفلام أنيميشن وعائلة" -> (item.category.contains("أنيميشن") || item.genre.contains("عائلية")) && item.episodes.isEmpty()
                "🌏 سينما آسيا وكوريا" -> (item.category.contains("آسيا") || item.genre.contains("كوري")) && item.episodes.isEmpty()
                "🇮🇳 سينما بوليود والهند" -> (item.category.contains("بوليود") || item.genre.contains("هندي")) && item.episodes.isEmpty()
                "🌿 أفلام وثائقية وطبيعة" -> (item.category.contains("وثائقي") || item.genre.contains("وثائقي")) && item.episodes.isEmpty()
                "موقع Ashq.on (مسلسلات)" -> item.sourceProvider.contains("Ashq.on", ignoreCase = true) || item.isTurkishSeries
                "موقع Akwan (أفلام ومسلسلات)" -> item.sourceProvider.contains("Akwan", ignoreCase = true)
                "موقع Allo TV (أفلام ومسلسلات)" -> item.sourceProvider.contains("Allo", ignoreCase = true)
                else -> true
            }

            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                item.title.contains(searchQuery, ignoreCase = true) ||
                        item.titleArabic.contains(searchQuery, ignoreCase = true) ||
                        item.genre.contains(searchQuery, ignoreCase = true) ||
                        item.sourceProvider.contains(searchQuery, ignoreCase = true) ||
                        item.cast.any { it.contains(searchQuery, ignoreCase = true) }
            }

            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar for quick search across Allo TV, Akwan, Ashq.on
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "ابحث عن فيلم أو مسلسل أو ممثل في Allo TV و Akwan و Ashq.on...",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = BrandCyan,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedBorderColor = BrandCyan,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Dynamic Server Sync & Live Endpoints Header
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, DarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isSyncing) BrandGold else BrandEmerald)
                    )
                    Column {
                        Text(
                            text = "المواقع المنظمة: Allo TV • Akwan • Ashq.on",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = syncStatus,
                            color = TextSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BrandCyan.copy(alpha = 0.15f),
                    border = BorderStroke(0.5.dp, BrandCyan),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = !isSyncing) {
                            scope.launch {
                                IptvRepository.syncAllEndpoints()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                color = BrandCyan,
                                strokeWidth = 1.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "Sync",
                                tint = BrandCyan,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (isSyncing) "جلب..." else "تحديث الميديا",
                            color = BrandCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Hero Spotlight Banner with Actual Generated Artwork
        val bannerDrawable = when (selectedVodCategory) {
            "موقع Ashq.on (مسلسلات)" -> R.drawable.img_banner_3esk_1786816312526
            "موقع Akwan (أفلام ومسلسلات)" -> R.drawable.img_banner_akwam_1786816326552
            "موقع Allo TV (أفلام ومسلسلات)" -> R.drawable.img_banner_alloy_1786816339983
            else -> R.drawable.img_banner_3esk_1786816312526
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, DarkBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable {
                    val item = filteredList.firstOrNull() ?: vodList.firstOrNull()
                    if (item != null) {
                        onPlayVod(item, item.episodes.firstOrNull())
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                // Background Poster Image
                Image(
                    painter = painterResource(id = bannerDrawable),
                    contentDescription = "Spotlight Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dark gradient overlay for text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = BrandGold
                    ) {
                        Text(
                            text = "🌐 المواقع المعتمدة: Allo TV • Akwan • Ashq.on",
                            color = Color.Black,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = "المؤسس عثمان • أحدث الأفلام والمسلسلات 4K",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = "⭐ 9.2 • 2024 • مسلسلات وأفلام داخل المشغل بدون مغادرة التطبيق",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BrandCyan,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "تشغيل فوري",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Three Main Branded Interface Action Website Cards: Allo TV, Akwan, Ashq.on
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("موقع Ashq.on (مسلسلات)", Icons.Default.Tv, "مسلسلات Ashq.on"),
                Triple("موقع Akwan (أفلام ومسلسلات)", Icons.Default.Movie, "سينما ومسلسلات Akwan"),
                Triple("موقع Allo TV (أفلام ومسلسلات)", Icons.Default.LiveTv, "قنوات وميديا Allo TV")
            ).forEach { (catTitle, icon, subtitle) ->
                val isSelected = selectedVodCategory == catTitle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) BrandCyan.copy(alpha = 0.2f) else DarkSurface,
                    border = BorderStroke(1.dp, if (isSelected) BrandCyan else DarkBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedVodCategory = catTitle }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = catTitle,
                            tint = if (isSelected) BrandCyan else BrandGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = catTitle.substringBefore(" ("),
                            color = if (isSelected) BrandCyan else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = subtitle,
                            color = TextMuted,
                            fontSize = 8.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Categories Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(vodCategories) { cat ->
                val isSelected = selectedVodCategory == cat
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) BrandCyan else DarkSurfaceVariant,
                    border = BorderStroke(1.dp, if (isSelected) BrandCyan else DarkBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedVodCategory = cat }
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.Black else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Results count indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "المحتوى المتاح (${filteredList.size} عمل/حلقة)",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "تشغيل مباشر 4K داخل التطبيق",
                color = BrandEmerald,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // VOD Grid / Cards List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredList, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { activeVodDetail = item }
                        .testTag("vod_card_${item.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Poster Thumbnail Box
                        Box(
                            modifier = Modifier
                                .size(width = 68.dp, height = 88.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(item.bannerColor)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.posterDrawableRes != null) {
                                Image(
                                    painter = painterResource(id = item.posterDrawableRes),
                                    contentDescription = item.titleArabic,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (item.isTurkishSeries) {
                                        Text(text = "🇹🇷", fontSize = 16.sp)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Movie,
                                            contentDescription = null,
                                            tint = BrandGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.quality,
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.streamFormat,
                                        color = BrandCyan,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }

                        // Details
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.titleArabic,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = "${item.title} (${item.year}) • ${item.sourceProvider}",
                                color = BrandCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Rating",
                                        tint = BrandGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${item.rating}",
                                        color = BrandGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = "• ${item.duration}",
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )

                                Text(
                                    text = "• ${item.category}",
                                    color = BrandEmerald,
                                    fontSize = 10.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = item.description,
                                color = TextSecondary,
                                fontSize = 10.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Play Button Icon -> Directly play inside App
                        IconButton(
                            onClick = {
                                onPlayVod(item, item.episodes.firstOrNull())
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BrandCyan)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play VOD",
                                tint = Color.Black
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Modal Details Bottom Sheet with Episodes Selector
    activeVodDetail?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { activeVodDetail = null },
            containerColor = DarkSurfaceVariant,
            dragHandle = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.titleArabic,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = { activeVodDetail = null }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                Text(
                    text = "${item.title} • ${item.year} • ${item.duration} • ${item.quality} (${item.streamFormat})",
                    color = BrandCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DarkSurface,
                    border = BorderStroke(0.5.dp, DarkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = BrandEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "المصدر: ${item.sourceProvider} • الرابط: ${item.sourceEndpoint}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Text(
                    text = item.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "طاقم البطولة: ${item.cast.joinToString("، ")}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                // Episode Selector if series has episodes
                if (item.episodes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "اختر الحلقة للمشاهدة مباشرة داخل التطبيق (${item.episodes.size} حلقات 4K من ${item.sourceProvider}):",
                        color = BrandGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    item.episodes.forEach { ep ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurface,
                            border = BorderStroke(0.5.dp, DarkBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    onPlayVod(item, ep)
                                    activeVodDetail = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = BrandCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = ep.titleArabic,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${ep.duration} • جودة فائقة 4K",
                                            color = TextMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = BrandCyan
                                ) {
                                    Text(
                                        text = "مشاهدة الآن",
                                        color = Color.Black,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Direct In-App Play Full Button
                Button(
                    onClick = {
                        onPlayVod(item, item.episodes.firstOrNull())
                        activeVodDetail = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Inside App"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "مشاهدة الحلقة/الفيلم داخل التطبيق (4K HDR)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
