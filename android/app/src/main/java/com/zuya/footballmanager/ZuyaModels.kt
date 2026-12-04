package com.zuya.footballmanager

enum class Position { GK, DEF, MID, FWD }

enum class Formation(val label: String) {
    F433("4-3-3"),
    F442("4-4-2"),
    F352("3-5-2"),
    F4231("4-2-3-1"),
    F532("5-3-2")
}

enum class Mentality(val label: String) {
    DEFENSIVE("Defensive"),
    BALANCED("Balanced"),
    ATTACKING("Attacking"),
    GEGENPRESS("Gegenpress")
}

enum class AppTab(val label: String) {
    DASHBOARD("Home"),
    SQUAD("Squad"),
    TRANSFERS("Market"),
    STADIUM("Stadium"),
    LEAGUE("League"),
    OWNER("Owner")
}

data class Player(
    val id: String,
    val name: String,
    val nationality: String,
    val age: Int,
    val position: Position,
    val ovr: Int,
    val pace: Int,
    val shooting: Int,
    val passing: Int,
    val defending: Int,
    val stamina: Int,
    val morale: Int,
    val marketValue: Long,
    val wage: Long,
    val contractYears: Int,
    val goals: Int = 0,
    val assists: Int = 0,
    val isLegend: Boolean = false
)

data class ClubTemplate(
    val id: String,
    val name: String,
    val shortName: String,
    val leagueId: String,
    val rating: Int,
    val attack: Int,
    val midfield: Int,
    val defense: Int,
    val startingBudget: Long,
    val stadiumName: String,
    val baseCapacity: Int
)

data class LeagueTemplate(
    val id: String,
    val name: String,
    val country: String,
    val prizePool: Long,
    val clubs: List<ClubTemplate>
)

data class StandingRow(
    val clubId: String,
    val clubName: String,
    val shortName: String,
    val rating: Int,
    val played: Int = 0,
    val won: Int = 0,
    val drawn: Int = 0,
    val lost: Int = 0,
    val gf: Int = 0,
    val ga: Int = 0,
    val pts: Int = 0
)

data class MatchEvent(
    val minute: Int,
    val teamShort: String,
    val playerName: String,
    val detail: String
)

data class Fixture(
    val id: String,
    val matchday: Int,
    val homeClubId: String,
    val awayClubId: String,
    val homeName: String,
    val awayName: String,
    val homeShort: String,
    val awayShort: String,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val played: Boolean = false,
    val events: List<MatchEvent> = emptyList()
)

data class CareerState(
    val clubId: String,
    val clubName: String,
    val shortName: String,
    val stadiumName: String,
    val leagueId: String,
    val leagueName: String,
    val season: Int,
    val currentMatchday: Int,
    val totalMatchdays: Int,
    val budgetEuro: Long,
    val infiniteEuro: Boolean,
    val ownerFreeTransfers: Boolean,
    val ownerVictoryBoost: Boolean,
    val formation: Formation,
    val mentality: Mentality,
    val starterIds: List<String>,
    val benchIds: List<String>,
    val squad: List<Player>,
    val marketPool: List<Player>,
    val standings: List<StandingRow>,
    val fixtures: List<Fixture>,
    val stadiumLevel: Int = 1,
    val trainingLevel: Int = 1,
    val academyLevel: Int = 1,
    val medicalLevel: Int = 1,
    val sponsorLevel: Int = 1,
    val energyDrinks: Int = 3,
    val scoutPasses: Int = 2,
    val trophies: List<String> = emptyList()
)
