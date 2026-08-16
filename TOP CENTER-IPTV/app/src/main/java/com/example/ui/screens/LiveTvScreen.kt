package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Channel
import com.example.data.repository.IptvRepository
import com.example.ui.components.ArabicOnScreenKeyboard
import com.example.ui.components.ChannelCard
import com.example.ui.components.VideoPlayerView
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRedLive
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun LiveTvScreen(
    currentChannel: Channel,
    onSelectChannel: (Channel) -> Unit,
    onPreviousChannel: () -> Unit,
    onNextChannel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var showOnlyFavorites by remember { mutableStateOf(false) }
    var showArabicKeyboard by remember { mutableStateOf(false) }

    val favoriteIds by IptvRepository.favoriteChannelIds.collectAsState()
    val allChannels = remember { IptvRepository.initialChannels }

    val filteredChannels = remember(selectedCategory, searchQuery, showOnlyFavorites, favoriteIds) {
        allChannels.filter { channel ->
            val matchesCategory = selectedCategory == "الكل" || channel.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                    channel.name.contains(searchQuery, ignoreCase = true) ||
                    channel.arabicName.contains(searchQuery, ignoreCase = true) ||
                    channel.currentShowArabic.contains(searchQuery, ignoreCase = true) ||
                    channel.number.toString().contains(searchQuery)
            val matchesFavorite = !showOnlyFavorites || favoriteIds.contains(channel.id)

            matchesCategory && matchesSearch && matchesFavorite
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Active Stream Player at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            VideoPlayerView(
                channel = currentChannel,
                onPreviousChannel = onPreviousChannel,
                onNextChannel = onNextChannel,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
        }

        // Filter Controls Bar: Search & Favorites
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "بحث عن قناة، مباراة، أو رقم...",
                        color = TextMuted,
                        fontSize = 12.sp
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { showArabicKeyboard = true },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Keyboard,
                                contentDescription = "Arabic Keyboard",
                                tint = BrandCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = DarkBorder,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("channel_search_field")
            )

            // Favorites Filter Toggle Button
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (showOnlyFavorites) BrandRedLive.copy(alpha = 0.2f) else DarkSurface,
                border = BorderStroke(1.dp, if (showOnlyFavorites) BrandRedLive else DarkBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showOnlyFavorites = !showOnlyFavorites }
                    .height(48.dp)
                    .testTag("filter_favorites_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Favorites",
                        tint = if (showOnlyFavorites) BrandRedLive else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "المفضلة",
                        color = if (showOnlyFavorites) Color.White else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showArabicKeyboard) {
            ArabicOnScreenKeyboard(
                text = searchQuery,
                onTextChange = { searchQuery = it },
                onSearch = { query -> searchQuery = query },
                onDismiss = { showArabicKeyboard = false },
                title = "لوحة المفاتيح الذكية للبحث عن القنوات والبث المباشر",
                quickSuggestions = listOf("فلسطين", "beIN SPORTS", "Al Jazeera", "MBC", "القدس", "الفجر", "الوثائقية", "أبوظبي")
            )
        }

        // Category Horizontal Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IptvRepository.categories.forEach { (arabicCat, _) ->
                val isSelected = selectedCategory == arabicCat
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) BrandCyan else DarkSurfaceVariant,
                    border = BorderStroke(1.dp, if (isSelected) BrandCyan else DarkBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { selectedCategory = arabicCat }
                ) {
                    Text(
                        text = arabicCat,
                        color = if (isSelected) Color.Black else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Channel Count / Info Row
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
                Text(
                    text = "القنوات الحية (${filteredChannels.size})",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = BrandCyan.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = ".m3u8 Live",
                        color = BrandCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
            Text(
                text = "⚡ السيرفر: newline.one:8080",
                color = BrandEmerald,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Channels List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filteredChannels.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tv,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "لا توجد قنوات مطابقة لبحثك",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(filteredChannels, key = { it.id }) { channel ->
                    val isCurrent = currentChannel.id == channel.id
                    val isFav = favoriteIds.contains(channel.id)

                    ChannelCard(
                        channel = channel,
                        isSelected = isCurrent,
                        isFavorite = isFav,
                        onSelect = { onSelectChannel(channel) },
                        onToggleFavorite = { IptvRepository.toggleFavorite(channel.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
