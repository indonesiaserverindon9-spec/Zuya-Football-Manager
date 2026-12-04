package com.zuya.footballmanager

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object ZuyaData {
    const val OWNER_EMAIL = "anugerahuggah3@gmail.com"

    val LEAGUES: List<LeagueTemplate> = listOf(
        LeagueTemplate(
            id = "premier_division",
            name = "Premier Division",
            country = "England",
            prizePool = 120_000_000L,
            clubs = listOf(
                ClubTemplate("man_city", "Manchester City", "MCI", "premier_division", 88, 90, 89, 86, 165_000_000L, "Etihad Arena", 53400),
                ClubTemplate("arsenal_fc", "Arsenal London", "ARS", "premier_division", 86, 86, 87, 86, 125_000_000L, "Emirates Park", 60700),
                ClubTemplate("liverpool_reds", "Liverpool Reds", "LIV", "premier_division", 86, 88, 85, 85, 118_000_000L, "Anfield Ground", 61200),
                ClubTemplate("chelsea_blues", "Chelsea Blues", "CHE", "premier_division", 83, 83, 84, 82, 140_000_000L, "Stamford Bridge", 40300),
                ClubTemplate("man_united", "Manchester United", "MUN", "premier_division", 82, 82, 82, 81, 135_000_000L, "Old Trafford", 74300),
                ClubTemplate("tottenham_spurs", "Tottenham Hotspur", "TOT", "premier_division", 82, 84, 81, 80, 95_000_000L, "North London Stadium", 62800)
            )
        ),
        LeagueTemplate(
            id = "la_liga",
            name = "La Liga Primera",
            country = "Spain",
            prizePool = 110_000_000L,
            clubs = listOf(
                ClubTemplate("real_madrid", "Real Madrid", "RMA", "la_liga", 89, 91, 89, 86, 185_000_000L, "Santiago Bernabeu", 81000),
                ClubTemplate("fc_barcelona", "FC Barcelona", "BAR", "la_liga", 87, 88, 88, 84, 115_000_000L, "Camp Nou Arena", 99300),
                ClubTemplate("atletico_madrid", "Atletico Madrid", "ATM", "la_liga", 84, 84, 84, 85, 95_000_000L, "Metropolitano", 70400),
                ClubTemplate("athletic_bilbao", "Athletic Bilbao", "ATH", "la_liga", 81, 82, 80, 81, 62_000_000L, "San Mames", 53200),
                ClubTemplate("real_sociedad", "Real Sociedad", "RSO", "la_liga", 80, 79, 82, 80, 58_000_000L, "Anoeta Stadium", 39300),
                ClubTemplate("villarreal_cf", "Villarreal CF", "VIL", "la_liga", 79, 80, 79, 78, 54_000_000L, "La Ceramica", 23000)
            )
        ),
        LeagueTemplate(
            id = "serie_a",
            name = "Serie A Calcio",
            country = "Italy",
            prizePool = 95_000_000L,
            clubs = listOf(
                ClubTemplate("inter_milan", "Inter Milan", "INT", "serie_a", 87, 87, 87, 86, 105_000_000L, "San Siro Arena", 75800),
                ClubTemplate("ac_milan", "AC Milan", "ACM", "serie_a", 84, 85, 83, 83, 88_000_000L, "San Siro Curva", 75800),
                ClubTemplate("juventus_fc", "Juventus Turin", "JUV", "serie_a", 84, 83, 84, 85, 96_000_000L, "Allianz Turin", 41500),
                ClubTemplate("napoli_ssc", "SSC Napoli", "NAP", "serie_a", 83, 84, 83, 81, 80_000_000L, "Maradona Stadium", 54700),
                ClubTemplate("as_roma", "AS Roma", "ROM", "serie_a", 81, 82, 81, 80, 66_000_000L, "Stadio Olimpico", 70600),
                ClubTemplate("atalanta_bc", "Atalanta BC", "ATA", "serie_a", 82, 84, 81, 80, 60_000_000L, "Gewiss Stadium", 24900)
            )
        ),
        LeagueTemplate(
            id = "bundesliga",
            name = "Bundesliga",
            country = "Germany",
            prizePool = 100_000_000L,
            clubs = listOf(
                ClubTemplate("bayern_munich", "Bayern Munich", "BAY", "bundesliga", 88, 90, 87, 86, 155_000_000L, "Allianz Arena", 75000),
                ClubTemplate("bayer_leverkusen", "Bayer Leverkusen", "B04", "bundesliga", 86, 86, 87, 85, 100_000_000L, "BayArena", 30200),
                ClubTemplate("borussia_dortmund", "Borussia Dortmund", "BVB", "bundesliga", 84, 85, 83, 83, 92_000_000L, "Signal Iduna Park", 81300),
                ClubTemplate("rb_leipzig", "RB Leipzig", "RBL", "bundesliga", 83, 84, 83, 81, 86_000_000L, "Red Bull Arena", 47000),
                ClubTemplate("vfb_stuttgart", "VfB Stuttgart", "STU", "bundesliga", 80, 81, 80, 79, 52_000_000L, "MHP Arena", 60000),
                ClubTemplate("eintracht_frankfurt", "Eintracht Frankfurt", "SGE", "bundesliga", 79, 80, 79, 78, 50_000_000L, "Deutsche Bank Park", 58000)
            )
        ),
        LeagueTemplate(
            id = "liga_nusantara",
            name = "Liga Nusantara",
            country = "Indonesia",
            prizePool = 35_000_000L,
            clubs = listOf(
                ClubTemplate("persib_bandung", "Persib Bandung", "PSB", "liga_nusantara", 76, 77, 76, 75, 28_000_000L, "Gelora Bandung Lautan Api", 38000),
                ClubTemplate("persija_jakarta", "Persija Jakarta", "PSJ", "liga_nusantara", 75, 76, 75, 74, 26_000_000L, "Jakarta International Stadium", 82000),
                ClubTemplate("bali_united", "Bali United", "BAL", "liga_nusantara", 74, 75, 74, 74, 24_000_000L, "Kapten I Wayan Dipta", 18000),
                ClubTemplate("borneo_fc", "Borneo FC", "BOR", "liga_nusantara", 74, 74, 75, 73, 22_000_000L, "Segiri Samarinda", 16000),
                ClubTemplate("persebaya", "Persebaya Surabaya", "PBY", "liga_nusantara", 73, 74, 73, 72, 21_000_000L, "Gelora Bung Tomo", 46800),
                ClubTemplate("psm_makassar", "PSM Makassar", "PSM", "liga_nusantara", 73, 73, 73, 74, 20_000_000L, "Gelora BJ Habibie", 20000)
            )
        )
    )

    val WORLD_LEGENDS: List<Player> = listOf(
        makePlayer("leg_pele", "Pele", "Brazil", 24, Position.FWD, 99, isLegend = true),
        makePlayer("leg_maradona", "Diego Maradona", "Argentina", 25, Position.MID, 98, isLegend = true),
        makePlayer("leg_ronaldo9", "Ronaldo Nazario", "Brazil", 23, Position.FWD, 97, isLegend = true),
        makePlayer("leg_zidane", "Zinedine Zidane", "France", 26, Position.MID, 97, isLegend = true),
        makePlayer("leg_cruyff", "Johan Cruyff", "Netherlands", 25, Position.FWD, 97, isLegend = true),
        makePlayer("leg_ronaldinho", "Ronaldinho", "Brazil", 24, Position.MID, 96, isLegend = true),
        makePlayer("leg_maldini", "Paolo Maldini", "Italy", 26, Position.DEF, 96, isLegend = true),
        makePlayer("leg_beckenbauer", "Franz Beckenbauer", "Germany", 26, Position.DEF, 96, isLegend = true),
        makePlayer("leg_buffon", "Gianluigi Buffon", "Italy", 26, Position.GK, 96, isLegend = true),
        makePlayer("leg_henry", "Thierry Henry", "France", 25, Position.FWD, 95, isLegend = true),
        makePlayer("leg_roberto_carlos", "Roberto Carlos", "Brazil", 25, Position.DEF, 95, isLegend = true),
        makePlayer("leg_bambang", "Bambang Pamungkas", "Indonesia", 24, Position.FWD, 94, isLegend = true)
    )

    fun createMarketPool(): List<Player> {
        val regulars = listOf(
            makePlayer("mkt_1", "Kylian Vasseur", "France", 25, Position.FWD, 92),
            makePlayer("mkt_2", "Erling Solberg", "Norway", 24, Position.FWD, 92),
            makePlayer("mkt_3", "Jude Sterling", "England", 21, Position.MID, 91),
            makePlayer("mkt_4", "Vinicius Santos", "Brazil", 24, Position.FWD, 91),
            makePlayer("mkt_5", "Rodri Castellanos", "Spain", 28, Position.MID, 91),
            makePlayer("mkt_6", "Lamine Navarro", "Spain", 18, Position.FWD, 89),
            makePlayer("mkt_7", "Florian Kimmich", "Germany", 22, Position.MID, 89),
            makePlayer("mkt_8", "William Saliba", "France", 23, Position.DEF, 88),
            makePlayer("mkt_9", "Ruben Dias", "Portugal", 27, Position.DEF, 88),
            makePlayer("mkt_10", "Thibaut Martens", "Belgium", 30, Position.GK, 89),
            makePlayer("mkt_11", "Alisson Ribeiro", "Brazil", 30, Position.GK, 89),
            makePlayer("mkt_12", "Lautaro Medina", "Argentina", 27, Position.FWD, 88),
            makePlayer("mkt_13", "Marselino Pratama", "Indonesia", 20, Position.MID, 81),
            makePlayer("mkt_14", "Jay Idzeson", "Indonesia", 24, Position.DEF, 80),
            makePlayer("mkt_15", "Maarten Paes", "Indonesia", 26, Position.GK, 80),
            makePlayer("mkt_16", "Endrick Paulista", "Brazil", 18, Position.FWD, 82)
        )
        return regulars + WORLD_LEGENDS
    }

    fun makePlayer(
        id: String,
        name: String,
        nationality: String,
        age: Int,
        pos: Position,
        ovr: Int,
        isLegend: Boolean = false
    ): Player {
        val pace = if (pos == Position.GK) max(45, ovr - 22) else min(99, ovr + if (pos == Position.FWD) 4 else 1)
        val shooting = when (pos) {
            Position.FWD -> min(99, ovr + 3)
            Position.MID -> max(55, ovr - 5)
            Position.DEF -> max(40, ovr - 22)
            Position.GK -> 35
        }
        val passing = if (pos == Position.MID) min(99, ovr + 4) else max(55, ovr - 8)
        val defending = if (pos == Position.DEF || pos == Position.GK) min(99, ovr + 3) else max(35, ovr - 30)
        val value = (max(1, ovr - 58).toDouble().pow(2.35) * 45000.0).toLong()
        val wage = max(15_000L, (value * 0.0028).toLong())
        return Player(
            id = id,
            name = name,
            nationality = nationality,
            age = age,
            position = pos,
            ovr = ovr,
            pace = pace,
            shooting = shooting,
            passing = passing,
            defending = defending,
            stamina = 92 + (ovr % 7),
            morale = 85 + (ovr % 12),
            marketValue = value,
            wage = wage,
            contractYears = 3,
            isLegend = isLegend
        )
    }

    private val firstNames = mapOf(
        "England" to listOf("Harry", "Jack", "Declan", "Phil", "Cole", "Mason", "Trent", "Marcus"),
        "Spain" to listOf("Carlos", "Alvaro", "Gavi", "Dani", "Ferran", "Unai", "Mikel", "Iker"),
        "Italy" to listOf("Nicolo", "Matteo", "Lorenzo", "Federico", "Davide", "Marco", "Sandro", "Luca"),
        "Germany" to listOf("Joshua", "Leon", "Kai", "Julian", "Nico", "Leroy", "Florian", "Timo"),
        "Indonesia" to listOf("Rizky", "Bagas", "Witan", "Egy", "Asnawi", "Nadeo", "Dimas", "Yakob")
    )

    private val lastNames = mapOf(
        "England" to listOf("Kane", "Rice", "Foden", "Palmer", "Saka", "Watkins", "Stones", "Walker"),
        "Spain" to listOf("Morata", "Olmo", "Torres", "Rodri", "Merino", "Simon", "Carvajal", "Ruiz"),
        "Italy" to listOf("Barella", "Bastoni", "Chiesa", "Tonali", "Dimarco", "Retegui", "Frattesi", "Locatelli"),
        "Germany" to listOf("Kimmich", "Musiala", "Wirtz", "Havertz", "Rudiger", "Sane", "Goretzka", "Tah"),
        "Indonesia" to listOf("Ridho", "Kaffa", "Sulaeman", "Maulana", "Mangkualam", "Argawinata", "Drajad", "Sayuri")
    )

    fun generateClubSquad(clubId: String, country: String, baseRating: Int): List<Player> {
        val fList = firstNames[country] ?: firstNames["England"]!!
        val lList = lastNames[country] ?: lastNames["England"]!!
        val slots = listOf(
            Position.GK to 1, Position.GK to -4,
            Position.DEF to 2, Position.DEF to 1, Position.DEF to 0, Position.DEF to -1, Position.DEF to -3, Position.DEF to -4,
            Position.MID to 3, Position.MID to 1, Position.MID to 0, Position.MID to -2, Position.MID to -3, Position.MID to -4,
            Position.FWD to 3, Position.FWD to 1, Position.FWD to 0, Position.FWD to -2, Position.FWD to -4, Position.FWD to -5
        )
        val hash = clubId.fold(0) { acc, c -> (acc * 31 + c.code) % 997 }
        return slots.mapIndexed { idx, (pos, delta) ->
            val fn = fList[(idx + hash) % fList.size]
            val ln = lList[(idx * 3 + hash + 1) % lList.size]
            val ovr = (baseRating + delta).coerceIn(64, 93)
            makePlayer("${clubId}_p_$idx", "$fn $ln", country, 20 + (idx % 10), pos, ovr)
        }
    }
}
