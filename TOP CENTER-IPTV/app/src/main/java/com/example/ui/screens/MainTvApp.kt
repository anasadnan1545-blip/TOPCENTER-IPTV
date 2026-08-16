package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ActivationManager
import com.example.data.model.VodEpisode
import com.example.data.model.VodItem
import com.example.data.repository.IptvRepository
import com.example.ui.components.InAppVodPlayer
import com.example.ui.components.TopCenterHeader
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

sealed class TvTab(val index: Int, val title: String, val icon: ImageVector) {
    object Home : TvTab(0, "الرئيسية VIP", Icons.Default.Tv)
    object LiveTv : TvTab(1, "القنوات الحية", Icons.Default.LiveTv)
    object Series : TvTab(2, "المسلسلات المحدثة", Icons.Default.Tv)
    object Movies : TvTab(3, "مستودع الأفلام", Icons.Default.Movie)
    object Matches : TvTab(4, "المباريات", Icons.Default.SportsSoccer)
    object Account : TvTab(5, "الاشتراك", Icons.Default.ManageAccounts)
}

@Composable
fun MainTvApp(
    activationManager: ActivationManager,
    onDeactivate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val channels = remember { IptvRepository.initialChannels }
    var currentChannelIndex by remember { mutableIntStateOf(0) }
    val currentChannel = channels[currentChannelIndex % channels.size]

    var activePlayingVod by remember { mutableStateOf<VodItem?>(null) }
    var activePlayingEpisode by remember { mutableStateOf<VodEpisode?>(null) }

    val isActivated by activationManager.isActivated.collectAsState()
    val planType by activationManager.planType.collectAsState()

    val tabs = listOf(
        TvTab.Home,
        TvTab.LiveTv,
        TvTab.Series,
        TvTab.Movies,
        TvTab.Matches,
        TvTab.Account
    )

    fun handleWatchChannelByName(channelName: String) {
        val foundIdx = channels.indexOfFirst {
            it.name.contains(channelName, ignoreCase = true) ||
                    it.arabicName.contains(channelName, ignoreCase = true)
        }
        if (foundIdx != -1) {
            currentChannelIndex = foundIdx
        }
        activePlayingVod = null
        selectedTabIndex = 1 // Go to Live TV
    }

    fun handlePlayVod(vodItem: VodItem, episode: VodEpisode? = null) {
        activePlayingVod = vodItem
        activePlayingEpisode = episode ?: vodItem.episodes.firstOrNull()
    }

    // If an in-app video or episode is currently playing, show full-screen InAppVodPlayer
    if (activePlayingVod != null) {
        InAppVodPlayer(
            vodItem = activePlayingVod!!,
            initialEpisode = activePlayingEpisode,
            onClose = {
                activePlayingVod = null
                activePlayingEpisode = null
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopCenterHeader(
                planType = planType,
                onSearchClick = {
                    selectedTabIndex = 1 // Go to live TV search
                },
                onAccountClick = {
                    selectedTabIndex = 5 // Account tab
                }
            )
        },
        bottomBar = {
            if (selectedTabIndex != 0) {
                NavigationBar(
                    containerColor = DarkSurface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.testTag("tv_bottom_nav")
                ) {
                    tabs.forEach { tab ->
                        val selected = selectedTabIndex == tab.index
                        NavigationBarItem(
                            selected = selected,
                            onClick = { selectedTabIndex = tab.index },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (selected) BrandCyan else TextMuted
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontSize = 9.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) Color.White else TextSecondary,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = BrandCyan.copy(alpha = 0.15f),
                                selectedIconColor = BrandCyan,
                                unselectedIconColor = TextMuted
                            )
                        )
                    }
                }
            }
        },
        containerColor = DarkBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            when (selectedTabIndex) {
                0 -> TopCenterHomeDashboard(
                    activationManager = activationManager,
                    onNavigateToChannels = { selectedTabIndex = 1 },
                    onNavigateToMovies = { selectedTabIndex = 3 },
                    onNavigateToSeries = { selectedTabIndex = 2 },
                    onNavigateToKids = { selectedTabIndex = 2 },
                    onNavigateToNetflix = { selectedTabIndex = 2 },
                    onNavigateToShahid = { selectedTabIndex = 2 },
                    onNavigateToSettings = { selectedTabIndex = 5 },
                    onPlayVod = { vod, ep -> handlePlayVod(vod, ep) }
                )
                1 -> LiveTvScreen(
                    currentChannel = currentChannel,
                    onSelectChannel = { ch ->
                        val idx = channels.indexOfFirst { it.id == ch.id }
                        if (idx != -1) currentChannelIndex = idx
                    },
                    onPreviousChannel = {
                        if (currentChannelIndex > 0) {
                            currentChannelIndex--
                        } else {
                            currentChannelIndex = channels.size - 1
                        }
                    },
                    onNextChannel = {
                        currentChannelIndex = (currentChannelIndex + 1) % channels.size
                    }
                )
                2 -> UnifiedMediaScreen(
                    isSeriesMode = true,
                    onPlayVod = { vod, ep -> handlePlayVod(vod, ep) }
                )
                3 -> UnifiedMediaScreen(
                    isSeriesMode = false,
                    onPlayVod = { vod, ep -> handlePlayVod(vod, ep) }
                )
                4 -> EpgScreen(
                    onWatchMatchChannel = { chName -> handleWatchChannelByName(chName) }
                )
                5 -> AccountScreen(
                    activationManager = activationManager,
                    onDeactivate = onDeactivate
                )
            }
        }
    }
}
