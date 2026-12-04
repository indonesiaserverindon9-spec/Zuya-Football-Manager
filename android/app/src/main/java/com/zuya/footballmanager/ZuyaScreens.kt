package com.zuya.footballmanager

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun ClubSelectionScreen(
    isOwner: Boolean,
    hasSavedCareer: Boolean,
    onUnlockOwner: (String) -> Boolean,
    onResumeCareer: () -> Unit,
    onSelectClub: (LeagueTemplate, ClubTemplate) -> Unit
) {
    var selectedLeagueId by remember { mutableStateOf(ZuyaData.LEAGUES.first().id) }
    var showOwnerDialog by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var authError by remember { mutableStateOf<String?>(null) }

    val activeLeague = ZuyaData.LEAGUES.find { it.id == selectedLeagueId } ?: ZuyaData.LEAGUES.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ZuyaColors.BgCanvas)
            .padding(16.dp)
    ) {
        // Hero Header Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ZuyaColors.BgSurface)
                .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Zuya Football Manager",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ZuyaColors.TextPrimary
            )
            Text(
                text = "Manage squads, formations, transfers, legends, and stadiums.",
                fontSize = 13.sp,
                color = ZuyaColors.TextMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (hasSavedCareer) {
                    Button(
                        onClick = onResumeCareer,
                        colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Emerald)
                    ) {
                        Text("Continue Career", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { showOwnerDialog = true },
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isOwner) ZuyaColors.Gold else ZuyaColors.Hairline
                    )
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = if (isOwner) ZuyaColors.Gold else ZuyaColors.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (isOwner) "Owner Active" else "Owner Sign-In",
                        color = if (isOwner) ZuyaColors.Gold else ZuyaColors.TextPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // League Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ZuyaData.LEAGUES.forEach { league ->
                val active = league.id == activeLeague.id
                FilterChip(
                    selected = active,
                    onClick = { selectedLeagueId = league.id },
                    label = { Text(league.name, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ZuyaColors.Emerald,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Club List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(activeLeague.clubs) { club ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ZuyaColors.BgSurface)
                        .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ZuyaColors.BgElevated)
                                .border(1.dp, ZuyaColors.Emerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = club.shortName,
                                fontWeight = FontWeight.Bold,
                                color = ZuyaColors.Emerald,
                                fontSize = 13.sp
                            )
                        }
                        Column {
                            Text(
                                text = club.name,
                                fontWeight = FontWeight.Bold,
                                color = ZuyaColors.TextPrimary,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "OVR ${club.rating} · ${if (isOwner) "€ ∞" else ZuyaEngine.formatEuro(club.startingBudget)}",
                                fontSize = 12.sp,
                                color = ZuyaColors.TextMuted
                            )
                        }
                    }

                    Button(
                        onClick = { onSelectClub(activeLeague, club) },
                        colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Emerald),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Manage", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showOwnerDialog) {
        Dialog(onDismissRequest = { showOwnerDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ZuyaColors.BgSurface)
                    .border(1.dp, ZuyaColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Owner Verification",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ZuyaColors.Gold
                )
                Text(
                    "Enter creator email to unlock Unlimited Euro and the Owner Admin Console.",
                    fontSize = 13.sp,
                    color = ZuyaColors.TextMuted
                )
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it; authError = null },
                    label = { Text("Creator Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (authError != null) {
                    Text(authError!!, color = ZuyaColors.Crimson, fontSize = 12.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showOwnerDialog = false }) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (onUnlockOwner(emailInput.trim())) {
                                showOwnerDialog = false
                            } else {
                                authError = "Email does not match Owner account."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Gold)
                    ) {
                        Text("Unlock Owner", color = Color(0xFF0B1218), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardTab(
    career: CareerState,
    isOwner: Boolean,
    onPlayLiveMatch: () -> Unit,
    onQuickSim: () -> Unit,
    onAdvanceSeason: () -> Unit,
    onOpenOwner: () -> Unit
) {
    val sorted = ZuyaEngine.sortStandings(career.standings)
    val rank = sorted.indexOfFirst { it.clubId == career.clubId } + 1
    val teamOvr = ZuyaEngine.teamOverall(career)
    val seasonDone = career.currentMatchday > career.totalMatchdays
    val nextFix = career.fixtures.find {
        it.matchday == career.currentMatchday && (it.homeClubId == career.clubId || it.awayClubId == career.clubId)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = "Treasury",
                    value = ZuyaEngine.formatEuro(career.budgetEuro, career.infiniteEuro),
                    accent = ZuyaColors.Gold,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "Rank",
                    value = "#$rank / ${sorted.size}",
                    accent = ZuyaColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = "XI OVR",
                    value = "$teamOvr",
                    accent = ZuyaColors.Emerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Next Matchday Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ZuyaColors.BgSurface)
                    .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(16.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (seasonDone) {
                    Text(
                        text = if (rank == 1) "Champions of ${career.leagueName}!" else "Season ${career.season} Complete",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ZuyaColors.Gold
                    )
                    Button(
                        onClick = onAdvanceSeason,
                        colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Gold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start Season ${career.season + 1}", color = Color(0xFF0B1218), fontWeight = FontWeight.Bold)
                    }
                } else if (nextFix != null) {
                    Text(
                        text = "Matchday ${career.currentMatchday} / ${career.totalMatchdays} · ${career.leagueName}",
                        fontSize = 12.sp,
                        color = ZuyaColors.Emerald,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${nextFix.homeName}  vs  ${nextFix.awayName}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ZuyaColors.TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPlayLiveMatch,
                            colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Emerald),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play Live", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onQuickSim,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Instant Sim")
                        }
                    }
                }
            }
        }

        if (isOwner) {
            item {
                Button(
                    onClick = onOpenOwner,
                    colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Gold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF0B1218))
                    Spacer(Modifier.width(8.dp))
                    Text("Open Owner Euro Vault", color = Color(0xFF0B1218), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Top Standings Snapshot
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ZuyaColors.BgSurface)
                    .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("League Table", fontWeight = FontWeight.Bold, color = ZuyaColors.TextPrimary, fontSize = 16.sp)
                sorted.forEachIndexed { idx, row ->
                    val isUser = row.clubId == career.clubId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isUser) ZuyaColors.Emerald.copy(alpha = 0.14f) else Color.Transparent, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${idx + 1}. ${row.clubName}",
                            color = if (isUser) Color.White else ZuyaColors.TextMuted,
                            fontWeight = if (isUser) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "P${row.played}  ${row.pts} pts",
                            color = ZuyaColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KpiCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ZuyaColors.BgSurface)
            .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, fontSize = 11.sp, color = ZuyaColors.TextMuted)
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun SquadTab(career: CareerState, onUpdateCareer: (CareerState) -> Unit) {
    var selectedSwapId by remember { mutableStateOf<String?>(null) }
    val slots = ZuyaEngine.formationSlots(career.formation)
    val starters = career.starterIds.mapNotNull { id -> career.squad.find { it.id == id } }
    val bench = career.benchIds.mapNotNull { id -> career.squad.find { it.id == id } }

    fun handleSwap(id: String) {
        val first = selectedSwapId
        if (first == null) {
            selectedSwapId = id
            return
        }
        if (first == id) {
            selectedSwapId = null
            return
        }
        val nextS = career.starterIds.toMutableList()
        val nextB = career.benchIds.toMutableList()
        val s1 = nextS.indexOf(first)
        val s2 = nextS.indexOf(id)
        val b1 = nextB.indexOf(first)
        val b2 = nextB.indexOf(id)
        when {
            s1 >= 0 && s2 >= 0 -> { val t = nextS[s1]; nextS[s1] = nextS[s2]; nextS[s2] = t }
            s1 >= 0 && b2 >= 0 -> { nextS[s1] = id; nextB[b2] = first }
            b1 >= 0 && s2 >= 0 -> { nextS[s2] = first; nextB[b1] = id }
            b1 >= 0 && b2 >= 0 -> { val t = nextB[b1]; nextB[b1] = nextB[b2]; nextB[b2] = t }
        }
        onUpdateCareer(career.copy(starterIds = nextS, benchIds = nextB))
        selectedSwapId = null
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Formation Selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Formation.entries.forEach { fmt ->
                    FilterChip(
                        selected = career.formation == fmt,
                        onClick = {
                            val (s, b) = ZuyaEngine.pickStarters(career.squad, fmt)
                            onUpdateCareer(career.copy(formation = fmt, starterIds = s, benchIds = b))
                            selectedSwapId = null
                        },
                        label = { Text(fmt.label) }
                    )
                }
            }
        }

        // 2D Tactical Pitch
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ZuyaColors.PitchGreen)
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            ) {
                val w = maxWidth
                val h = maxHeight
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val line = Color.White.copy(alpha = 0.35f)
                    drawRect(line, Offset(16f, 16f), Size(size.width - 32f, size.height - 32f), style = Stroke(2f))
                    drawLine(line, Offset(16f, size.height / 2f), Offset(size.width - 16f, size.height / 2f), strokeWidth = 2f)
                    drawCircle(line, radius = 56f, center = Offset(size.width / 2f, size.height / 2f), style = Stroke(2f))
                }

                slots.forEachIndexed { idx, slot ->
                    val player = starters.getOrNull(idx)
                    if (player != null) {
                        val isSel = selectedSwapId == player.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .offset(x = (w * slot.x) - 26.dp, y = (h * slot.y) - 24.dp)
                                .width(52.dp)
                                .clickable { handleSwap(player.id) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isSel) ZuyaColors.Gold else if (player.isLegend) Color(0xFFB45309) else ZuyaColors.BgCanvas)
                                    .border(2.dp, if (isSel) Color.White else ZuyaColors.Emerald, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${player.ovr}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.Black else Color.White
                                )
                            }
                            Text(
                                player.name.substringAfterLast(' '),
                                fontSize = 10.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                if (selectedSwapId != null) "Tap another player to swap positions" else "Tap any player on pitch or bench to swap",
                fontSize = 12.sp,
                color = ZuyaColors.Gold
            )
        }

        // Bench & Actions
        items(bench) { player ->
            val isSel = selectedSwapId == player.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSel) ZuyaColors.Gold.copy(alpha = 0.2f) else ZuyaColors.BgSurface)
                    .border(1.dp, if (isSel) ZuyaColors.Gold else ZuyaColors.Hairline, RoundedCornerShape(10.dp))
                    .clickable { handleSwap(player.id) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${player.position.name} · ${player.name}",
                        color = ZuyaColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        "Stamina ${player.stamina}% · Age ${player.age}",
                        color = ZuyaColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${player.ovr}", fontWeight = FontWeight.Bold, color = ZuyaColors.Emerald, fontSize = 16.sp)
                    TextButton(onClick = {
                        val cost = if (career.infiniteEuro) 0L else 1_200_000L
                        if (career.infiniteEuro || career.budgetEuro >= cost) {
                            onUpdateCareer(
                                career.copy(
                                    budgetEuro = if (career.infiniteEuro) career.budgetEuro else career.budgetEuro - cost,
                                    squad = career.squad.map {
                                        if (it.id == player.id && it.ovr < 99) it.copy(ovr = it.ovr + 1) else it
                                    }
                                )
                            )
                        }
                    }) {
                        Text("+OVR", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun TransfersTab(
    career: CareerState,
    isOwner: Boolean,
    onUpdateCareer: (CareerState) -> Unit
) {
    var filterLegends by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    val filtered = career.marketPool.filter { p ->
        (!filterLegends || p.isLegend) &&
            (search.isBlank() || p.name.contains(search, ignoreCase = true) || p.nationality.contains(search, ignoreCase = true))
    }.sortedByDescending { it.ovr }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search players...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = filterLegends,
                onClick = { filterLegends = !filterLegends },
                label = { Text("Legends") }
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { player ->
                val freeForOwner = isOwner && (career.infiniteEuro || career.ownerFreeTransfers)
                val fee = if (freeForOwner) 0L else player.marketValue
                val canAfford = career.infiniteEuro || career.budgetEuro >= fee
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ZuyaColors.BgSurface)
                        .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${player.name}${if (player.isLegend) " (Legend)" else ""}",
                            color = if (player.isLegend) ZuyaColors.Gold else ZuyaColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            "${player.position.name} · ${player.nationality} · OVR ${player.ovr}",
                            color = ZuyaColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        enabled = canAfford,
                        onClick = {
                            val signed = player.copy(stamina = 100, morale = 95)
                            onUpdateCareer(
                                career.copy(
                                    budgetEuro = if (career.infiniteEuro) career.budgetEuro else career.budgetEuro - fee,
                                    squad = listOf(signed) + career.squad,
                                    benchIds = listOf(signed.id) + career.benchIds,
                                    marketPool = career.marketPool.filter { it.id != player.id }
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (player.isLegend) ZuyaColors.Gold else ZuyaColors.Emerald
                        )
                    ) {
                        Text(
                            if (fee == 0L) "Sign €0" else ZuyaEngine.formatEuro(fee),
                            color = if (player.isLegend) Color.Black else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StadiumTab(career: CareerState, onUpdateCareer: (CareerState) -> Unit) {
    val clubTpl = ZuyaData.LEAGUES.find { it.id == career.leagueId }?.clubs?.find { it.id == career.clubId }
    val cap = ZuyaEngine.stadiumCapacity(clubTpl?.baseCapacity ?: 45000, career.stadiumLevel)

    val itemsList = listOf(
        Triple("Stadium (${cap} seats)", career.stadiumLevel, 12_000_000L),
        Triple("Training Ground", career.trainingLevel, 7_500_000L),
        Triple("Youth Academy", career.academyLevel, 7_000_000L),
        Triple("Medical Center", career.medicalLevel, 6_500_000L),
        Triple("Commercial Sponsors", career.sponsorLevel, 8_500_000L)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                career.stadiumName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ZuyaColors.TextPrimary
            )
            Text(
                "Treasury: ${ZuyaEngine.formatEuro(career.budgetEuro, career.infiniteEuro)}",
                fontSize = 13.sp,
                color = ZuyaColors.Gold
            )
        }

        items(itemsList.indices.toList()) { idx ->
            val (title, level, baseCost) = itemsList[idx]
            val cost = if (career.infiniteEuro) 0L else ZuyaEngine.upgradeCost(level, baseCost)
            val isMax = level >= 10
            val canAfford = career.infiniteEuro || career.budgetEuro >= cost
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZuyaColors.BgSurface)
                    .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, color = ZuyaColors.TextPrimary, fontSize = 15.sp)
                    Text("Level $level / 10", color = ZuyaColors.Emerald, fontSize = 12.sp)
                }
                Button(
                    enabled = !isMax && canAfford,
                    onClick = {
                        val nextBudget = if (career.infiniteEuro) career.budgetEuro else career.budgetEuro - cost
                        val next = when (idx) {
                            0 -> career.copy(budgetEuro = nextBudget, stadiumLevel = level + 1)
                            1 -> career.copy(budgetEuro = nextBudget, trainingLevel = level + 1)
                            2 -> career.copy(budgetEuro = nextBudget, academyLevel = level + 1)
                            3 -> career.copy(budgetEuro = nextBudget, medicalLevel = level + 1)
                            else -> career.copy(budgetEuro = nextBudget, sponsorLevel = level + 1)
                        }
                        onUpdateCareer(next)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Emerald)
                ) {
                    Text(
                        if (isMax) "MAX" else if (cost == 0L) "Free" else ZuyaEngine.formatEuro(cost),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LeagueTab(career: CareerState) {
    val sorted = ZuyaEngine.sortStandings(career.standings)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "${career.leagueName} · Season ${career.season}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ZuyaColors.TextPrimary
            )
        }
        items(sorted.indices.toList()) { idx ->
            val row = sorted[idx]
            val isUser = row.clubId == career.clubId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isUser) ZuyaColors.Emerald.copy(alpha = 0.16f) else ZuyaColors.BgSurface)
                    .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${idx + 1}. ${row.clubName}",
                    color = ZuyaColors.TextPrimary,
                    fontWeight = if (isUser) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "W${row.won} D${row.drawn} L${row.lost}  ${row.pts} pts",
                    color = ZuyaColors.Emerald,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
        if (career.trophies.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                Text("Trophy Cabinet", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ZuyaColors.Gold)
            }
            items(career.trophies) { trophy ->
                Text("• $trophy", color = ZuyaColors.TextPrimary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun OwnerConsoleTab(
    career: CareerState,
    onUpdateCareer: (CareerState) -> Unit,
    onAutoWinMatch: () -> Unit
) {
    var customName by remember { mutableStateOf("Zuya Wonderkid") }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ZuyaColors.BgSurface)
                .border(1.dp, ZuyaColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Owner Admin Console", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = ZuyaColors.Gold)
            Text("Verified: ${ZuyaData.OWNER_EMAIL}", fontSize = 12.sp, color = ZuyaColors.TextMuted)
            Text(
                "Balance: ${ZuyaEngine.formatEuro(career.budgetEuro, career.infiniteEuro)}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ZuyaColors.TextPrimary
            )
        }

        if (feedback != null) {
            Text(feedback!!, color = ZuyaColors.Emerald, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        Button(
            onClick = {
                val nextInf = !career.infiniteEuro
                onUpdateCareer(
                    career.copy(
                        infiniteEuro = nextInf,
                        ownerFreeTransfers = nextInf,
                        budgetEuro = if (nextInf) 999_999_999_999L else 500_000_000L
                    )
                )
                feedback = if (nextInf) "Unlimited Euro (€ ∞) Activated!" else "Standard Treasury Mode"
            },
            colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Gold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (career.infiniteEuro) "Infinite Euro (€ ∞): ON" else "Enable Unlimited Euro (€ ∞)",
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("+€50M" to 50_000_000L, "+€500M" to 500_000_000L, "+€10B" to 10_000_000_000L).forEach { (label, amt) ->
                OutlinedButton(
                    onClick = {
                        onUpdateCareer(career.copy(budgetEuro = (career.budgetEuro + amt).coerceAtMost(999_999_999_999L)))
                        feedback = "Added $label Euro!"
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(label, color = ZuyaColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Button(
            onClick = {
                onUpdateCareer(
                    career.copy(
                        stadiumLevel = 10,
                        trainingLevel = 10,
                        academyLevel = 10,
                        medicalLevel = 10,
                        sponsorLevel = 10,
                        energyDrinks = 99,
                        scoutPasses = 99
                    )
                )
                feedback = "All Facilities Maxed to Level 10!"
            },
            colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Emerald),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Max All Stadium & Facilities (Lv.10)", fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = {
                val existingIds = career.squad.map { it.id }.toSet()
                val added = ZuyaData.WORLD_LEGENDS.filter { it.id !in existingIds }
                onUpdateCareer(
                    career.copy(
                        squad = added + career.squad,
                        benchIds = added.map { it.id } + career.benchIds,
                        marketPool = career.marketPool.filter { m -> added.none { it.id == m.id } }
                    )
                )
                feedback = "Unlocked ${added.size} World Legends (94–99 OVR)!"
            },
            colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.BgElevated),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Unlock All World Legends (€0)", color = ZuyaColors.Gold, fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = {
                onUpdateCareer(
                    career.copy(
                        squad = career.squad.map {
                            it.copy(ovr = 99, pace = 99, passing = 99, stamina = 100, morale = 100)
                        }
                    )
                )
                feedback = "All Squad Players Boosted to 99 OVR!"
            },
            colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.BgElevated),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Boost Entire Squad to 99 OVR", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    onUpdateCareer(career.copy(ownerVictoryBoost = !career.ownerVictoryBoost))
                    feedback = "Victory Boost: ${if (!career.ownerVictoryBoost) "ON" else "OFF"}"
                },
                colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.BgElevated),
                modifier = Modifier.weight(1f)
            ) {
                Text(if (career.ownerVictoryBoost) "Victory Boost: ON" else "Victory Boost: OFF", fontSize = 12.sp)
            }
            if (career.currentMatchday <= career.totalMatchdays) {
                Button(
                    onClick = {
                        onAutoWinMatch()
                        feedback = "Won Matchday 5-0!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Emerald),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Win 5-0 Instant", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Custom Superstar Spawner
        OutlinedTextField(
            value = customName,
            onValueChange = { customName = it },
            label = { Text("Custom 99 OVR Player Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (customName.isNotBlank()) {
                    val p = ZuyaData.makePlayer("custom_${System.currentTimeMillis()}", customName.trim(), "Indonesia", 19, Position.FWD, 99, true)
                    onUpdateCareer(career.copy(squad = listOf(p) + career.squad, benchIds = listOf(p.id) + career.benchIds))
                    feedback = "Spawned ${p.name} (99 OVR FWD)!"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Gold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Spawn 99 OVR Superstar (€0)", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LiveMatchDialog(
    career: CareerState,
    isOwner: Boolean,
    onFinish: (CareerState) -> Unit,
    onDismiss: () -> Unit
) {
    val fix = career.fixtures.find {
        it.matchday == career.currentMatchday && (it.homeClubId == career.clubId || it.awayClubId == career.clubId)
    } ?: return

    val userIsHome = fix.homeClubId == career.clubId
    var minute by remember { mutableStateOf(0) }
    var homeG by remember { mutableStateOf(0) }
    var awayG by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (minute < 90) {
            delay(80)
            minute++
            val boost = isOwner && career.ownerVictoryBoost
            if (Random.nextFloat() < if (boost && userIsHome) 0.045f else 0.016f) homeG++
            if (Random.nextFloat() < if (boost && !userIsHome) 0.045f else 0.014f) awayG++
        }
        finished = true
    }

    Dialog(onDismissRequest = { if (finished) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ZuyaColors.BgSurface)
                .border(1.dp, ZuyaColors.Hairline, RoundedCornerShape(16.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                if (finished) "FULL TIME" else "${minute}'",
                color = ZuyaColors.Emerald,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                "${fix.homeShort}  $homeG - $awayG  ${fix.awayShort}",
                color = ZuyaColors.TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp
            )
            Text(
                "${fix.homeName} vs ${fix.awayName}",
                color = ZuyaColors.TextMuted,
                fontSize = 12.sp
            )

            if (isOwner && !finished) {
                Button(
                    onClick = { if (userIsHome) homeG++ else awayG++ },
                    colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Gold)
                ) {
                    Text("Owner +1 Goal", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            if (finished) {
                Button(
                    onClick = {
                        val updatedStandings = career.standings.map { row ->
                            when (row.clubId) {
                                fix.homeClubId -> row.copy(
                                    played = row.played + 1,
                                    won = row.won + if (homeG > awayG) 1 else 0,
                                    drawn = row.drawn + if (homeG == awayG) 1 else 0,
                                    lost = row.lost + if (homeG < awayG) 1 else 0,
                                    gf = row.gf + homeG,
                                    ga = row.ga + awayG,
                                    pts = row.pts + if (homeG > awayG) 3 else if (homeG == awayG) 1 else 0
                                )
                                fix.awayClubId -> row.copy(
                                    played = row.played + 1,
                                    won = row.won + if (awayG > homeG) 1 else 0,
                                    drawn = row.drawn + if (awayG == homeG) 1 else 0,
                                    lost = row.lost + if (awayG < homeG) 1 else 0,
                                    gf = row.gf + awayG,
                                    ga = row.ga + homeG,
                                    pts = row.pts + if (awayG > homeG) 3 else if (awayG == homeG) 1 else 0
                                )
                                else -> row
                            }
                        }
                        val nextFixes = career.fixtures.map {
                            if (it.id == fix.id) it.copy(homeGoals = homeG, awayGoals = awayG, played = true) else it
                        }
                        onFinish(
                            career.copy(
                                currentMatchday = career.currentMatchday + 1,
                                standings = updatedStandings,
                                fixtures = nextFixes
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ZuyaColors.Emerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Match Result", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
