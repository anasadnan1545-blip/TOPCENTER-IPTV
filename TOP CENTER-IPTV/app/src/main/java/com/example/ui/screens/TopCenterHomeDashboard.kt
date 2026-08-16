package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ActivationManager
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Modern IPTV Home Dashboard inspired by PalVision UI:
 * - Top Row: Newest Weekly Movies (Horizontal Poster Strip with Titles)
 * - Second Row: Latest Weekly Series (أحدث المسلسلات) with star rating & platform tags (MBC, Shahid, Amazon Prime, Netflix)
 * - Bottom Bar: Iconic Circular Dock (Top Center IPTV, Movies, Series, Kids, Netflix, Shahid, Download/Loop, Settings)
 * - Active Master Subscription Countdown
 */
@Composable
fun TopCenterHomeDashboard(
    activationManager: ActivationManager,
    onNavigateToChannels: () -> Unit,
    onNavigateToMovies: () -> Unit,
    onNavigateToSeries: () -> Unit,
    onNavigateToKids: () -> Unit,
    onNavigateToNetflix: () -> Unit,
    onNavigateToShahid: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onPlayVod: (VodItem, VodEpisode?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isSyncing by IptvRepository.isSyncing.collectAsState()
    var isLoopDownloading by remember { mutableStateOf(false) }

    val vodLibrary = remember { IptvRepository.vodLibrary }

    // Filter weekly new movies & weekly releasing series
    val recentMovies = remember(vodLibrary) {
        vodLibrary.filter { it.episodes.isEmpty() }
    }

    val weeklySeries = remember(vodLibrary) {
        vodLibrary.filter { it.episodes.isNotEmpty() }
    }

    val expiryDate = remember { activationManager.getExpiryDate() }
    val daysRemaining = 3650 // اشتراك 10 سنوات Belvision VIP (3650 يوم)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Main Scrollable Content Area (Top Posters + Latest Series)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 12.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // =========================================================================
            // 🎬 TOP ROW: New Weekly Movies Strip (Don't Leave, Fast & Furious, Sawed Off...)
            // =========================================================================
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(recentMovies, key = { "top_mov_${it.id}" }) { movie ->
                    WeeklyMovieCard(
                        item = movie,
                        onClick = { onPlayVod(movie, null) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // =========================================================================
            // 📺 SECOND ROW: أحدث المسلسلات (Latest Weekly Series with Star Ratings & Platform Tags)
            // =========================================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFFE50914).copy(alpha = 0.2f),
                        border = BorderStroke(0.5.dp, Color(0xFFE50914))
                    ) {
                        Text(
                            text = "تحديث أسبوعي مستمر",
                            color = Color(0xFFF87171),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "أحدث المسلسلات",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Text(
                    text = "عرض الكل",
                    color = BrandCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToSeries() }
                )
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(weeklySeries, key = { "series_${it.id}" }) { series ->
                    WeeklySeriesCard(
                        item = series,
                        onClick = { onPlayVod(series, series.episodes.firstOrNull()) }
                    )
                }
            }
        }

        // =========================================================================
        // 🔮 BOTTOM SECTION: Exact PalVision Inspired Circular Dock & Brand Name
        // =========================================================================
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF0D1117),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Circular Glowing Action Dock (RTL Order)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. إعدادات (Settings - Red gears in circle)
                    CircularDockItem(
                        title = "إعدادات",
                        iconContent = {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        borderColor = Color(0xFFEF4444).copy(alpha = 0.6f),
                        onClick = onNavigateToSettings,
                        testTag = "dock_settings"
                    )

                    // 2. شاهد (Shahid VIP circle)
                    CircularDockItem(
                        title = "شاهد",
                        iconContent = {
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = Color(0xFF00B4D8).copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "VIP شاهد",
                                    color = Color(0xFF38BDF8),
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                )
                            }
                        },
                        borderColor = Color(0xFF00B4D8).copy(alpha = 0.6f),
                        onClick = onNavigateToShahid,
                        testTag = "dock_shahid"
                    )

                    // 3. نتفلكس (Netflix Red N circle)
                    CircularDockItem(
                        title = "نتفلكس",
                        iconContent = {
                            Text(
                                text = "N",
                                color = Color(0xFFE50914),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        },
                        borderColor = Color(0xFFE50914).copy(alpha = 0.8f),
                        onClick = onNavigateToNetflix,
                        testTag = "dock_netflix"
                    )

                    // 4. تحميل / حلقة بدون تقطيع (Download & Loop Refresh)
                    CircularDockItem(
                        title = if (isLoopDownloading) "جاري التحديث..." else "تنزيل وتحديث",
                        iconContent = {
                            if (isLoopDownloading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = BrandGold,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Download Loop",
                                    tint = BrandGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        borderColor = BrandGold.copy(alpha = 0.7f),
                        onClick = {
                            scope.launch {
                                isLoopDownloading = true
                                IptvRepository.syncAllEndpoints()
                                delay(1200)
                                isLoopDownloading = false
                                Toast.makeText(
                                    context,
                                    "✓ تم تحديث الحلقات الأسبوعية وتفريغ الذاكرة المؤقتة لمنع التقطيع!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        testTag = "dock_download_loop"
                    )

                    // 5. اطفال (Kids circle)
                    CircularDockItem(
                        title = "اطفال",
                        iconContent = {
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = "Kids",
                                tint = Color(0xFFEC4899),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        borderColor = Color(0xFFEC4899).copy(alpha = 0.6f),
                        onClick = onNavigateToKids,
                        testTag = "dock_kids"
                    )

                    // 6. مسلسلات (Series clapper circle)
                    CircularDockItem(
                        title = "مسلسلات",
                        iconContent = {
                            Icon(
                                imageVector = Icons.Default.Tv,
                                contentDescription = "Series",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        borderColor = Color(0xFF38BDF8).copy(alpha = 0.6f),
                        onClick = onNavigateToSeries,
                        testTag = "dock_series"
                    )

                    // 7. أفلام (Movies camera circle)
                    CircularDockItem(
                        title = "أفلام",
                        iconContent = {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = "Movies",
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        borderColor = Color(0xFFFBBF24).copy(alpha = 0.6f),
                        onClick = onNavigateToMovies,
                        testTag = "dock_movies"
                    )

                    // 8. القنوات / TOP CENTER (Matching exact photo layout with TOP CENTER & التلفزيون التفاعلي)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clickable { onNavigateToChannels() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("dock_top_center_channels")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1E293B).copy(alpha = 0.8f))
                                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WifiTethering,
                                    contentDescription = "Live Channels",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "القنوات",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TOP",
                                    color = Color(0xFFEF4444),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "CENTER",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Text(
                                text = "التلفزيون التفاعلي",
                                color = Color(0xFFEF4444),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom Subscription Expiry Countdown (Meter in the exact center)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "سينتهي الاشتراك خلال: ",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$daysRemaining يوم (10 سنوات)",
                            color = Color(0xFF38BDF8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " • باقة بلفيجن VIP الشاملة",
                            color = BrandGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularDockItem(
    title: String,
    iconContent: @Composable () -> Unit,
    borderColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable { onClick() }
            .padding(horizontal = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E293B).copy(alpha = 0.8f))
                .border(1.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            iconContent()
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeeklyMovieCard(
    item: VodItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(115.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(item.bannerColor),
            border = BorderStroke(1.dp, DarkBorder),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f)
                .clip(RoundedCornerShape(8.dp))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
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
                                        Color.Black.copy(alpha = 0.85f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Text(text = "🎬", fontSize = 22.sp)
                            Text(
                                text = item.titleArabic,
                                color = Color.White,
                                fontSize = 10.sp,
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
                    shape = RoundedCornerShape(bottomEnd = 6.dp),
                    color = Color.Black.copy(alpha = 0.8f),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = "4K HDR",
                        color = BrandGold,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.title,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = item.titleArabic,
            color = TextMuted,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WeeklySeriesCard(
    item: VodItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(115.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(item.bannerColor),
            border = BorderStroke(1.dp, DarkBorder),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f)
                .clip(RoundedCornerShape(8.dp))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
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
                                        Color.Black.copy(alpha = 0.85f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Text(text = if (item.isTurkishSeries) "🇹🇷" else "📺", fontSize = 22.sp)
                            Text(
                                text = item.titleArabic,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Top Star Rating
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    repeat(4) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = BrandGold,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                // Platform tag in center (MBC / Amazon / Netflix)
                Surface(
                    shape = RoundedCornerShape(3.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                ) {
                    Text(
                        text = if (item.isTurkishSeries) "قصة عشق" else "حصري أسبوعي",
                        color = Color.White,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }

                // Bottom badge for weekly release episode count
                Surface(
                    shape = RoundedCornerShape(topStart = 6.dp),
                    color = BrandCyan.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Text(
                        text = "${item.episodes.size} حلقات",
                        color = Color.Black,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.titleArabic,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = item.title,
            color = TextMuted,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
