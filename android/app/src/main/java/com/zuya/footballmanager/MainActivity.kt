package com.zuya.footballmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ZuyaTheme {
                ZuyaManagerRoot(context = this)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZuyaManagerRoot(context: android.content.Context) {
    var isOwner by remember { mutableStateOf(ZuyaEngine.loadOwnerFlag(context)) }
    var career by remember { mutableStateOf(ZuyaEngine.loadCareer(context)) }
    var showClubPicker by remember { mutableStateOf(career == null) }
    var activeTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    var showLiveMatch by remember { mutableStateOf(false) }

    fun updateCareer(next: CareerState) {
        career = next
        ZuyaEngine.saveCareer(context, next)
    }

    if (showClubPicker || career == null) {
        ClubSelectionScreen(
            isOwner = isOwner,
            hasSavedCareer = career != null,
            onUnlockOwner = { email ->
                if (email.equals(ZuyaData.OWNER_EMAIL, ignoreCase = true)) {
                    isOwner = true
                    ZuyaEngine.saveOwnerFlag(context, true)
                    career?.let {
                        updateCareer(it.copy(infiniteEuro = true, ownerFreeTransfers = true, budgetEuro = 999_999_999_999L))
                    }
                    true
                } else {
                    false
                }
            },
            onResumeCareer = { showClubPicker = false },
            onSelectClub = { league, club ->
                val created = ZuyaEngine.createNewCareer(league, club, isOwner)
                updateCareer(created)
                showClubPicker = false
                activeTab = AppTab.DASHBOARD
            }
        )
        return
    }

    val currentCareer = career!!
    val visibleTabs = if (isOwner) AppTab.entries else AppTab.entries.filter { it != AppTab.OWNER }

    Scaffold(
        containerColor = ZuyaColors.BgCanvas,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ZuyaColors.BgSurface,
                    titleContentColor = ZuyaColors.TextPrimary
                ),
                title = {
                    Column {
                        Text(currentCareer.clubName, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "S${currentCareer.season} · MD ${currentCareer.currentMatchday.coerceAtMost(currentCareer.totalMatchdays)}/${currentCareer.totalMatchdays} · ${ZuyaEngine.formatEuro(currentCareer.budgetEuro, currentCareer.infiniteEuro)}",
                            fontSize = 11.sp,
                            color = ZuyaColors.Gold
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showClubPicker = true }) {
                        Text("Switch", color = ZuyaColors.Emerald, fontSize = 12.sp)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = ZuyaColors.BgSurface) {
                visibleTabs.forEach { tab ->
                    val selected = activeTab == tab
                    val icon = when (tab) {
                        AppTab.DASHBOARD -> Icons.Default.Home
                        AppTab.SQUAD -> Icons.Default.Groups
                        AppTab.TRANSFERS -> Icons.Default.SwapHoriz
                        AppTab.STADIUM -> Icons.Default.Apartment
                        AppTab.LEAGUE -> Icons.Default.EmojiEvents
                        AppTab.OWNER -> Icons.Default.Star
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                icon,
                                contentDescription = tab.label,
                                tint = if (selected) (if (tab == AppTab.OWNER) ZuyaColors.Gold else ZuyaColors.Emerald) else ZuyaColors.TextMuted
                            )
                        },
                        label = {
                            Text(
                                tab.label,
                                fontSize = 10.sp,
                                color = if (selected) Color.White else ZuyaColors.TextMuted
                            )
                        }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (activeTab) {
                AppTab.DASHBOARD -> DashboardTab(
                    career = currentCareer,
                    isOwner = isOwner,
                    onPlayLiveMatch = { showLiveMatch = true },
                    onQuickSim = { updateCareer(ZuyaEngine.simulateMatchday(currentCareer, false)) },
                    onAdvanceSeason = { updateCareer(ZuyaEngine.advanceSeason(currentCareer)) },
                    onOpenOwner = { activeTab = AppTab.OWNER }
                )
                AppTab.SQUAD -> SquadTab(career = currentCareer, onUpdateCareer = ::updateCareer)
                AppTab.TRANSFERS -> TransfersTab(career = currentCareer, isOwner = isOwner, onUpdateCareer = ::updateCareer)
                AppTab.STADIUM -> StadiumTab(career = currentCareer, onUpdateCareer = ::updateCareer)
                AppTab.LEAGUE -> LeagueTab(career = currentCareer)
                AppTab.OWNER -> if (isOwner) {
                    OwnerConsoleTab(
                        career = currentCareer,
                        onUpdateCareer = ::updateCareer,
                        onAutoWinMatch = { updateCareer(ZuyaEngine.simulateMatchday(currentCareer, true)) }
                    )
                }
            }
        }
    }

    if (showLiveMatch) {
        LiveMatchDialog(
            career = currentCareer,
            isOwner = isOwner,
            onFinish = { finishedState ->
                updateCareer(finishedState)
                showLiveMatch = false
            },
            onDismiss = { showLiveMatch = false }
        )
    }
}
