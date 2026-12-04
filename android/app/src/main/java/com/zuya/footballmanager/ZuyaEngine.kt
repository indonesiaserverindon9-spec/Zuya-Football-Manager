package com.zuya.footballmanager

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

data class PitchSlot(val label: String, val position: Position, val x: Float, val y: Float)

object ZuyaEngine {
    private const val PREF_NAME = "zuya_fm_prefs"
    private const val KEY_CAREER = "career_json"
    private const val KEY_OWNER = "is_owner"

    fun formationSlots(formation: Formation): List<PitchSlot> = when (formation) {
        Formation.F433 -> listOf(
            PitchSlot("GK", Position.GK, 0.50f, 0.88f),
            PitchSlot("LB", Position.DEF, 0.16f, 0.70f),
            PitchSlot("CB", Position.DEF, 0.38f, 0.73f),
            PitchSlot("CB", Position.DEF, 0.62f, 0.73f),
            PitchSlot("RB", Position.DEF, 0.84f, 0.70f),
            PitchSlot("CM", Position.MID, 0.25f, 0.48f),
            PitchSlot("CDM", Position.MID, 0.50f, 0.54f),
            PitchSlot("CM", Position.MID, 0.75f, 0.48f),
            PitchSlot("LW", Position.FWD, 0.20f, 0.22f),
            PitchSlot("ST", Position.FWD, 0.50f, 0.15f),
            PitchSlot("RW", Position.FWD, 0.80f, 0.22f)
        )
        Formation.F442 -> listOf(
            PitchSlot("GK", Position.GK, 0.50f, 0.88f),
            PitchSlot("LB", Position.DEF, 0.16f, 0.70f),
            PitchSlot("CB", Position.DEF, 0.38f, 0.73f),
            PitchSlot("CB", Position.DEF, 0.62f, 0.73f),
            PitchSlot("RB", Position.DEF, 0.84f, 0.70f),
            PitchSlot("LM", Position.MID, 0.16f, 0.46f),
            PitchSlot("CM", Position.MID, 0.39f, 0.50f),
            PitchSlot("CM", Position.MID, 0.61f, 0.50f),
            PitchSlot("RM", Position.MID, 0.84f, 0.46f),
            PitchSlot("ST", Position.FWD, 0.36f, 0.18f),
            PitchSlot("ST", Position.FWD, 0.64f, 0.18f)
        )
        Formation.F352 -> listOf(
            PitchSlot("GK", Position.GK, 0.50f, 0.88f),
            PitchSlot("CB", Position.DEF, 0.25f, 0.72f),
            PitchSlot("CB", Position.DEF, 0.50f, 0.74f),
            PitchSlot("CB", Position.DEF, 0.75f, 0.72f),
            PitchSlot("LWB", Position.MID, 0.14f, 0.48f),
            PitchSlot("CM", Position.MID, 0.36f, 0.52f),
            PitchSlot("CAM", Position.MID, 0.50f, 0.37f),
            PitchSlot("CM", Position.MID, 0.64f, 0.52f),
            PitchSlot("RWB", Position.MID, 0.86f, 0.48f),
            PitchSlot("ST", Position.FWD, 0.36f, 0.18f),
            PitchSlot("ST", Position.FWD, 0.64f, 0.18f)
        )
        Formation.F4231 -> listOf(
            PitchSlot("GK", Position.GK, 0.50f, 0.88f),
            PitchSlot("LB", Position.DEF, 0.16f, 0.71f),
            PitchSlot("CB", Position.DEF, 0.38f, 0.74f),
            PitchSlot("CB", Position.DEF, 0.62f, 0.74f),
            PitchSlot("RB", Position.DEF, 0.84f, 0.71f),
            PitchSlot("CDM", Position.MID, 0.36f, 0.54f),
            PitchSlot("CDM", Position.MID, 0.64f, 0.54f),
            PitchSlot("LAM", Position.MID, 0.20f, 0.33f),
            PitchSlot("CAM", Position.MID, 0.50f, 0.33f),
            PitchSlot("RAM", Position.MID, 0.80f, 0.33f),
            PitchSlot("ST", Position.FWD, 0.50f, 0.15f)
        )
        Formation.F532 -> listOf(
            PitchSlot("GK", Position.GK, 0.50f, 0.88f),
            PitchSlot("LWB", Position.DEF, 0.13f, 0.67f),
            PitchSlot("CB", Position.DEF, 0.31f, 0.73f),
            PitchSlot("CB", Position.DEF, 0.50f, 0.75f),
            PitchSlot("CB", Position.DEF, 0.69f, 0.73f),
            PitchSlot("RWB", Position.DEF, 0.87f, 0.67f),
            PitchSlot("CM", Position.MID, 0.29f, 0.48f),
            PitchSlot("CM", Position.MID, 0.50f, 0.50f),
            PitchSlot("CM", Position.MID, 0.71f, 0.48f),
            PitchSlot("ST", Position.FWD, 0.37f, 0.19f),
            PitchSlot("ST", Position.FWD, 0.63f, 0.19f)
        )
    }

    fun formatEuro(amount: Long, infinite: Boolean = false): String {
        if (infinite) return "€ ∞"
        val value = abs(amount)
        val sign = if (amount < 0) "-€" else "€"
        return when {
            value >= 1_000_000_000L -> String.format("%s%.2fB", sign, value / 1_000_000_000.0)
            value >= 1_000_000L -> String.format("%s%.2fM", sign, value / 1_000_000.0)
            value >= 1_000L -> String.format("%s%dK", sign, value / 1_000L)
            else -> "$sign$value"
        }
    }

    fun stadiumCapacity(base: Int, level: Int): Int = base + (level - 1) * 9500

    fun upgradeCost(level: Int, base: Long = 8_500_000L): Long =
        (base * 1.42.pow((level - 1).toDouble())).toLong()

    fun pickStarters(squad: List<Player>, formation: Formation): Pair<List<String>, List<String>> {
        val slots = formationSlots(formation)
        val pool = squad.sortedByDescending { it.ovr }.toMutableList()
        val starters = mutableListOf<String>()
        for (slot in slots) {
            val idx = pool.indexOfFirst { it.position == slot.position }
            val chosen = if (idx >= 0) pool.removeAt(idx) else if (pool.isNotEmpty()) pool.removeAt(0) else null
            if (chosen != null) starters.add(chosen.id)
        }
        return starters to pool.map { it.id }
    }

    fun teamOverall(career: CareerState): Int {
        val starters = career.starterIds.mapNotNull { id -> career.squad.find { it.id == id } }
        if (starters.isEmpty()) return 75
        return starters.sumOf { it.ovr } / starters.size
    }

    fun createNewCareer(league: LeagueTemplate, club: ClubTemplate, ownerMode: Boolean): CareerState {
        val squad = ZuyaData.generateClubSquad(club.id, league.country, club.rating)
        val (starters, bench) = pickStarters(squad, Formation.F433)
        val fixtures = generateSchedule(league.clubs)
        val standings = league.clubs.map {
            StandingRow(it.id, it.name, it.shortName, it.rating)
        }
        return CareerState(
            clubId = club.id,
            clubName = club.name,
            shortName = club.shortName,
            stadiumName = club.stadiumName,
            leagueId = league.id,
            leagueName = league.name,
            season = 1,
            currentMatchday = 1,
            totalMatchdays = fixtures.maxOfOrNull { it.matchday } ?: 10,
            budgetEuro = if (ownerMode) 999_999_999_999L else club.startingBudget,
            infiniteEuro = ownerMode,
            ownerFreeTransfers = ownerMode,
            ownerVictoryBoost = false,
            formation = Formation.F433,
            mentality = Mentality.BALANCED,
            starterIds = starters,
            benchIds = bench,
            squad = squad,
            marketPool = ZuyaData.createMarketPool(),
            standings = standings,
            fixtures = fixtures,
            energyDrinks = if (ownerMode) 99 else 3,
            scoutPasses = if (ownerMode) 99 else 2
        )
    }

    private fun generateSchedule(clubs: List<ClubTemplate>): List<Fixture> {
        val list = clubs.toMutableList()
        if (list.size % 2 != 0) list.removeAt(list.lastIndex)
        val rounds = list.size - 1
        val half = list.size / 2
        val firstHalf = mutableListOf<Fixture>()
        val rotating = list.toMutableList()

        for (r in 0 until rounds) {
            for (i in 0 until half) {
                val home = rotating[i]
                val away = rotating[rotating.size - 1 - i]
                val swap = r % 2 == 1 && i == 0
                val h = if (swap) away else home
                val a = if (swap) home else away
                firstHalf.add(
                    Fixture(
                        id = "md_${r + 1}_${h.id}_${a.id}",
                        matchday = r + 1,
                        homeClubId = h.id,
                        awayClubId = a.id,
                        homeName = h.name,
                        awayName = a.name,
                        homeShort = h.shortName,
                        awayShort = a.shortName
                    )
                )
            }
            val last = rotating.removeAt(rotating.lastIndex)
            rotating.add(1, last)
        }

        val secondHalf = firstHalf.map { f ->
            Fixture(
                id = "md_${f.matchday + rounds}_${f.awayClubId}_${f.homeClubId}",
                matchday = f.matchday + rounds,
                homeClubId = f.awayClubId,
                awayClubId = f.homeClubId,
                homeName = f.awayName,
                awayName = f.homeName,
                homeShort = f.awayShort,
                awayShort = f.homeShort
            )
        }
        return (firstHalf + secondHalf).sortedBy { it.matchday }
    }

    fun sortStandings(rows: List<StandingRow>): List<StandingRow> =
        rows.sortedWith(
            compareByDescending<StandingRow> { it.pts }
                .thenByDescending { it.gf - it.ga }
                .thenByDescending { it.gf }
                .thenBy { it.clubName }
        )

    fun simulateMatchday(career: CareerState, forceOwnerWin: Boolean = false): CareerState {
        val md = career.currentMatchday
        if (md > career.totalMatchdays) return career

        val userOvr = teamOverall(career)
        val starters = career.starterIds.mapNotNull { id -> career.squad.find { it.id == id } }
        val attackers = starters.filter { it.position == Position.FWD || it.position == Position.MID }.ifEmpty { starters }

        val updatedStandings = career.standings.map { it.copy() }.toMutableList()
        var userWon = false
        var userDrew = false
        var userIsHome = false
        val goalScorerIds = mutableListOf<String>()

        val updatedFixtures = career.fixtures.map { fix ->
            if (fix.matchday != md) return@map fix

            val isUserMatch = fix.homeClubId == career.clubId || fix.awayClubId == career.clubId
            val homeR = updatedStandings.find { it.clubId == fix.homeClubId }?.rating ?: 78
            val awayR = updatedStandings.find { it.clubId == fix.awayClubId }?.rating ?: 78

            var hg = 0
            var ag = 0
            val events = mutableListOf<MatchEvent>()

            if (isUserMatch) {
                userIsHome = fix.homeClubId == career.clubId
                if (forceOwnerWin || career.ownerVictoryBoost) {
                    val userG = 4 + Random.nextInt(3)
                    val oppG = if (forceOwnerWin) 0 else if (Random.nextFloat() < 0.25f) 1 else 0
                    hg = if (userIsHome) userG else oppG
                    ag = if (userIsHome) oppG else userG
                    repeat(userG) { idx ->
                        val scorer = attackers.randomOrNull()
                        if (scorer != null) {
                            goalScorerIds.add(scorer.id)
                            events.add(MatchEvent(10 + idx * 13, career.shortName, scorer.name, "Clinical finish"))
                        }
                    }
                } else {
                    val diff = ((if (userIsHome) userOvr + 2 - awayR else homeR + 2 - userOvr)) / 14.0
                    val hLambda = max(0.35, 1.35 + diff)
                    val aLambda = max(0.30, 1.15 - diff)
                    repeat(6) {
                        if (Random.nextDouble() < hLambda / 6.0) hg++
                        if (Random.nextDouble() < aLambda / 6.0) ag++
                    }
                    val userG = if (userIsHome) hg else ag
                    repeat(userG) { idx ->
                        val scorer = attackers.randomOrNull()
                        if (scorer != null) {
                            goalScorerIds.add(scorer.id)
                            events.add(MatchEvent(12 + idx * 14, career.shortName, scorer.name, "Goal from open play"))
                        }
                    }
                }
                val uG = if (userIsHome) hg else ag
                val oG = if (userIsHome) ag else hg
                userWon = uG > oG
                userDrew = uG == oG
            } else {
                val diff = (homeR + 2 - awayR) / 14.0
                val hLambda = max(0.35, 1.35 + diff)
                val aLambda = max(0.30, 1.15 - diff)
                repeat(6) {
                    if (Random.nextDouble() < hLambda / 6.0) hg++
                    if (Random.nextDouble() < aLambda / 6.0) ag++
                }
            }

            // Update standings
            for (i in updatedStandings.indices) {
                val row = updatedStandings[i]
                updatedStandings[i] = when (row.clubId) {
                    fix.homeClubId -> row.copy(
                        played = row.played + 1,
                        won = row.won + if (hg > ag) 1 else 0,
                        drawn = row.drawn + if (hg == ag) 1 else 0,
                        lost = row.lost + if (hg < ag) 1 else 0,
                        gf = row.gf + hg,
                        ga = row.ga + ag,
                        pts = row.pts + if (hg > ag) 3 else if (hg == ag) 1 else 0
                    )
                    fix.awayClubId -> row.copy(
                        played = row.played + 1,
                        won = row.won + if (ag > hg) 1 else 0,
                        drawn = row.drawn + if (ag == hg) 1 else 0,
                        lost = row.lost + if (ag < hg) 1 else 0,
                        gf = row.gf + ag,
                        ga = row.ga + hg,
                        pts = row.pts + if (ag > hg) 3 else if (ag == hg) 1 else 0
                    )
                    else -> row
                }
            }

            fix.copy(homeGoals = hg, awayGoals = ag, played = true, events = events)
        }

        val clubTpl = ZuyaData.LEAGUES.find { it.id == career.leagueId }?.clubs?.find { it.id == career.clubId }
        val cap = stadiumCapacity(clubTpl?.baseCapacity ?: 45000, career.stadiumLevel)
        val ticketIncome = if (userIsHome) cap.toLong() * (38L + career.stadiumLevel * 5L) else 0L
        val sponsorIncome = 1_200_000L + career.sponsorLevel * 950_000L
        val winBonus = if (userWon) 1_800_000L else if (userDrew) 650_000L else 0L
        val wages = career.squad.sumOf { it.wage }
        val net = ticketIncome + sponsorIncome + winBonus - wages
        val nextBudget = if (career.infiniteEuro) 999_999_999_999L else max(0L, career.budgetEuro + net)

        val recovery = 6 + career.medicalLevel * 2
        val nextSquad = career.squad.map { p ->
            val scored = goalScorerIds.count { it == p.id }
            val isStarter = career.starterIds.contains(p.id)
            p.copy(
                goals = p.goals + scored,
                stamina = if (isStarter) max(35, p.stamina - 12 + recovery / 2) else min(100, p.stamina + recovery),
                morale = (p.morale + if (userWon) 4 else if (userDrew) 1 else -2).coerceIn(40, 100)
            )
        }

        return career.copy(
            currentMatchday = md + 1,
            budgetEuro = nextBudget,
            squad = nextSquad,
            standings = updatedStandings,
            fixtures = updatedFixtures
        )
    }

    fun advanceSeason(career: CareerState): CareerState {
        val league = ZuyaData.LEAGUES.find { it.id == career.leagueId } ?: ZuyaData.LEAGUES.first()
        val sorted = sortStandings(career.standings)
        val champion = sorted.firstOrNull()
        val trophies = if (champion?.clubId == career.clubId) {
            career.trophies + "Season ${career.season}: ${league.name} Champions"
        } else {
            career.trophies
        }
        val nextSquad = career.squad.map { p ->
            val growth = if (p.age <= 23) 2 else if (p.age <= 27) 1 else 0
            p.copy(
                age = p.age + 1,
                ovr = min(99, p.ovr + growth + if (career.trainingLevel >= 5) 1 else 0),
                stamina = 100,
                morale = 90,
                goals = 0,
                assists = 0
            )
        }
        val nextFixtures = generateSchedule(league.clubs)
        val nextStandings = league.clubs.map { StandingRow(it.id, it.name, it.shortName, it.rating) }
        return career.copy(
            season = career.season + 1,
            currentMatchday = 1,
            totalMatchdays = nextFixtures.maxOfOrNull { it.matchday } ?: 10,
            budgetEuro = if (career.infiniteEuro) 999_999_999_999L else career.budgetEuro + league.prizePool / 2,
            squad = nextSquad,
            standings = nextStandings,
            fixtures = nextFixtures,
            trophies = trophies
        )
    }

    // Local SharedPreferences Persistence
    fun saveOwnerFlag(context: Context, isOwner: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_OWNER, isOwner).apply()
    }

    fun loadOwnerFlag(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_OWNER, false)

    fun saveCareer(context: Context, career: CareerState) {
        val root = JSONObject().apply {
            put("clubId", career.clubId)
            put("clubName", career.clubName)
            put("shortName", career.shortName)
            put("stadiumName", career.stadiumName)
            put("leagueId", career.leagueId)
            put("leagueName", career.leagueName)
            put("season", career.season)
            put("currentMatchday", career.currentMatchday)
            put("totalMatchdays", career.totalMatchdays)
            put("budgetEuro", career.budgetEuro)
            put("infiniteEuro", career.infiniteEuro)
            put("ownerFreeTransfers", career.ownerFreeTransfers)
            put("ownerVictoryBoost", career.ownerVictoryBoost)
            put("formation", career.formation.name)
            put("mentality", career.mentality.name)
            put("stadiumLevel", career.stadiumLevel)
            put("trainingLevel", career.trainingLevel)
            put("academyLevel", career.academyLevel)
            put("medicalLevel", career.medicalLevel)
            put("sponsorLevel", career.sponsorLevel)
            put("energyDrinks", career.energyDrinks)
            put("scoutPasses", career.scoutPasses)
            put("starterIds", JSONArray(career.starterIds))
            put("benchIds", JSONArray(career.benchIds))
            put("trophies", JSONArray(career.trophies))
            put("squad", playersToJson(career.squad))
            put("marketPool", playersToJson(career.marketPool))
            put("standings", JSONArray().apply {
                career.standings.forEach { s ->
                    put(JSONObject().apply {
                        put("clubId", s.clubId)
                        put("clubName", s.clubName)
                        put("shortName", s.shortName)
                        put("rating", s.rating)
                        put("played", s.played)
                        put("won", s.won)
                        put("drawn", s.drawn)
                        put("lost", s.lost)
                        put("gf", s.gf)
                        put("ga", s.ga)
                        put("pts", s.pts)
                    })
                }
            })
            put("fixtures", JSONArray().apply {
                career.fixtures.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("matchday", f.matchday)
                        put("homeClubId", f.homeClubId)
                        put("awayClubId", f.awayClubId)
                        put("homeName", f.homeName)
                        put("awayName", f.awayName)
                        put("homeShort", f.homeShort)
                        put("awayShort", f.awayShort)
                        put("homeGoals", f.homeGoals)
                        put("awayGoals", f.awayGoals)
                        put("played", f.played)
                    })
                }
            })
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_CAREER, root.toString()).apply()
    }

    fun loadCareer(context: Context): CareerState? {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CAREER, null) ?: return null
        return try {
            val o = JSONObject(raw)
            CareerState(
                clubId = o.getString("clubId"),
                clubName = o.getString("clubName"),
                shortName = o.getString("shortName"),
                stadiumName = o.getString("stadiumName"),
                leagueId = o.getString("leagueId"),
                leagueName = o.getString("leagueName"),
                season = o.getInt("season"),
                currentMatchday = o.getInt("currentMatchday"),
                totalMatchdays = o.getInt("totalMatchdays"),
                budgetEuro = o.getLong("budgetEuro"),
                infiniteEuro = o.getBoolean("infiniteEuro"),
                ownerFreeTransfers = o.getBoolean("ownerFreeTransfers"),
                ownerVictoryBoost = o.getBoolean("ownerVictoryBoost"),
                formation = Formation.valueOf(o.getString("formation")),
                mentality = Mentality.valueOf(o.getString("mentality")),
                starterIds = jsonToStrings(o.getJSONArray("starterIds")),
                benchIds = jsonToStrings(o.getJSONArray("benchIds")),
                squad = jsonToPlayers(o.getJSONArray("squad")),
                marketPool = jsonToPlayers(o.getJSONArray("marketPool")),
                standings = jsonToStandings(o.getJSONArray("standings")),
                fixtures = jsonToFixtures(o.getJSONArray("fixtures")),
                stadiumLevel = o.getInt("stadiumLevel"),
                trainingLevel = o.getInt("trainingLevel"),
                academyLevel = o.getInt("academyLevel"),
                medicalLevel = o.getInt("medicalLevel"),
                sponsorLevel = o.getInt("sponsorLevel"),
                energyDrinks = o.getInt("energyDrinks"),
                scoutPasses = o.getInt("scoutPasses"),
                trophies = jsonToStrings(o.getJSONArray("trophies"))
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun playersToJson(list: List<Player>) = JSONArray().apply {
        list.forEach { p ->
            put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("nationality", p.nationality)
                put("age", p.age)
                put("position", p.position.name)
                put("ovr", p.ovr)
                put("pace", p.pace)
                put("shooting", p.shooting)
                put("passing", p.passing)
                put("defending", p.defending)
                put("stamina", p.stamina)
                put("morale", p.morale)
                put("marketValue", p.marketValue)
                put("wage", p.wage)
                put("contractYears", p.contractYears)
                put("goals", p.goals)
                put("assists", p.assists)
                put("isLegend", p.isLegend)
            })
        }
    }

    private fun jsonToPlayers(arr: JSONArray): List<Player> = (0 until arr.length()).map { i ->
        val p = arr.getJSONObject(i)
        Player(
            id = p.getString("id"),
            name = p.getString("name"),
            nationality = p.getString("nationality"),
            age = p.getInt("age"),
            position = Position.valueOf(p.getString("position")),
            ovr = p.getInt("ovr"),
            pace = p.getInt("pace"),
            shooting = p.getInt("shooting"),
            passing = p.getInt("passing"),
            defending = p.getInt("defending"),
            stamina = p.getInt("stamina"),
            morale = p.getInt("morale"),
            marketValue = p.getLong("marketValue"),
            wage = p.getLong("wage"),
            contractYears = p.getInt("contractYears"),
            goals = p.getInt("goals"),
            assists = p.getInt("assists"),
            isLegend = p.getBoolean("isLegend")
        )
    }

    private fun jsonToStrings(arr: JSONArray): List<String> =
        (0 until arr.length()).map { arr.getString(it) }

    private fun jsonToStandings(arr: JSONArray): List<StandingRow> = (0 until arr.length()).map { i ->
        val s = arr.getJSONObject(i)
        StandingRow(
            clubId = s.getString("clubId"),
            clubName = s.getString("clubName"),
            shortName = s.getString("shortName"),
            rating = s.getInt("rating"),
            played = s.getInt("played"),
            won = s.getInt("won"),
            drawn = s.getInt("drawn"),
            lost = s.getInt("lost"),
            gf = s.getInt("gf"),
            ga = s.getInt("ga"),
            pts = s.getInt("pts")
        )
    }

    private fun jsonToFixtures(arr: JSONArray): List<Fixture> = (0 until arr.length()).map { i ->
        val f = arr.getJSONObject(i)
        Fixture(
            id = f.getString("id"),
            matchday = f.getInt("matchday"),
            homeClubId = f.getString("homeClubId"),
            awayClubId = f.getString("awayClubId"),
            homeName = f.getString("homeName"),
            awayName = f.getString("awayName"),
            homeShort = f.getString("homeShort"),
            awayShort = f.getString("awayShort"),
            homeGoals = f.getInt("homeGoals"),
            awayGoals = f.getInt("awayGoals"),
            played = f.getBoolean("played")
        )
    }
}
