package com.luci.ultimate.models

data class Theme(
    val id: String,
    val name: String,
    val primaryColor: Int,
    val secondaryColor: Int,
    val accentColor: Int,
    val backgroundColor: Int,
    val cardBackgroundColor: Int,
    val textColor: Int,
    val glowColor: Int,
    val gradientStart: Int,
    val gradientEnd: Int
)

object ThemePresets {
    val PURPLE_NEON = Theme(
        id = "purple_neon",
        name = "Purple Neon",
        primaryColor = 0xFF8B5CFF.toInt(),
        secondaryColor = 0xFFFF6FB5.toInt(),
        accentColor = 0xFFB86EFF.toInt(),
        backgroundColor = 0xFF0A0A12.toInt(),
        cardBackgroundColor = 0xFF1A1A28.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFF8B5CFF.toInt(),
        gradientStart = 0xFF8B5CFF.toInt(),
        gradientEnd = 0xFFFF6FB5.toInt()
    )

    val RED_GAMING = Theme(
        id = "red_gaming",
        name = "Red Gaming",
        primaryColor = 0xFFFF3B3B.toInt(),
        secondaryColor = 0xFFFF8080.toInt(),
        accentColor = 0xFFFF5555.toInt(),
        backgroundColor = 0xFF120A0A.toInt(),
        cardBackgroundColor = 0xFF281A1A.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFFFF3B3B.toInt(),
        gradientStart = 0xFFFF3B3B.toInt(),
        gradientEnd = 0xFFFF8080.toInt()
    )

    val BLUE_CYBER = Theme(
        id = "blue_cyber",
        name = "Blue Cyber",
        primaryColor = 0xFF00D9FF.toInt(),
        secondaryColor = 0xFF00A3FF.toInt(),
        accentColor = 0xFF33E0FF.toInt(),
        backgroundColor = 0xFF0A1218.toInt(),
        cardBackgroundColor = 0xFF1A2530.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFF00D9FF.toInt(),
        gradientStart = 0xFF00D9FF.toInt(),
        gradientEnd = 0xFF00A3FF.toInt()
    )

    val GREEN_MATRIX = Theme(
        id = "green_matrix",
        name = "Green Matrix",
        primaryColor = 0xFF00FF88.toInt(),
        secondaryColor = 0xFF00CC66.toInt(),
        accentColor = 0xFF33FFA0.toInt(),
        backgroundColor = 0xFF0A120E.toInt(),
        cardBackgroundColor = 0xFF1A281F.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFF00FF88.toInt(),
        gradientStart = 0xFF00FF88.toInt(),
        gradientEnd = 0xFF00CC66.toInt()
    )

    val GOLD_ELITE = Theme(
        id = "gold_elite",
        name = "Gold Elite",
        primaryColor = 0xFFFFD700.toInt(),
        secondaryColor = 0xFFFFB800.toInt(),
        accentColor = 0xFFFFE033.toInt(),
        backgroundColor = 0xFF121008.toInt(),
        cardBackgroundColor = 0xFF282418.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFFFFD700.toInt(),
        gradientStart = 0xFFFFD700.toInt(),
        gradientEnd = 0xFFFFB800.toInt()
    )

    val WHITE_GHOST = Theme(
        id = "white_ghost",
        name = "White Ghost",
        primaryColor = 0xFFFFFFFF.toInt(),
        secondaryColor = 0xFFCCCCCC.toInt(),
        accentColor = 0xFFEEEEEE.toInt(),
        backgroundColor = 0xFF0A0A0A.toInt(),
        cardBackgroundColor = 0xFF1A1A1A.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFFFFFFFF.toInt(),
        gradientStart = 0xFFFFFFFF.toInt(),
        gradientEnd = 0xFFCCCCCC.toInt()
    )

    val ANIME_STYLE = Theme(
        id = "anime_style",
        name = "Anime Style",
        primaryColor = 0xFFFF77AA.toInt(),
        secondaryColor = 0xFFFF99CC.toInt(),
        accentColor = 0xFFFF88BB.toInt(),
        backgroundColor = 0xFF120A0F.toInt(),
        cardBackgroundColor = 0xFF281A23.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFFFF77AA.toInt(),
        gradientStart = 0xFFFF77AA.toInt(),
        gradientEnd = 0xFFFF99CC.toInt()
    )

    val SPACE_GALAXY = Theme(
        id = "space_galaxy",
        name = "Space Galaxy",
        primaryColor = 0xFF9D4EDD.toInt(),
        secondaryColor = 0xFF5A189A.toInt(),
        accentColor = 0xFFB565E8.toInt(),
        backgroundColor = 0xFF0A0510.toInt(),
        cardBackgroundColor = 0xFF1A1020.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFF9D4EDD.toInt(),
        gradientStart = 0xFF9D4EDD.toInt(),
        gradientEnd = 0xFF5A189A.toInt()
    )

    val SAKURA_VIBES = Theme(
        id = "sakura_vibes",
        name = "Sakura Vibes",
        primaryColor = 0xFFFFB7CE.toInt(),
        secondaryColor = 0xFFFF85B3.toInt(),
        accentColor = 0xFFFFC8DC.toInt(),
        backgroundColor = 0xFF120A0D.toInt(),
        cardBackgroundColor = 0xFF281A20.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFFFFB7CE.toInt(),
        gradientStart = 0xFFFFB7CE.toInt(),
        gradientEnd = 0xFFFF85B3.toInt()
    )

    val NEON_DRAGON = Theme(
        id = "neon_dragon",
        name = "Neon Dragon",
        primaryColor = 0xFFFF00FF.toInt(),
        secondaryColor = 0xFF00FFFF.toInt(),
        accentColor = 0xFFFF33FF.toInt(),
        backgroundColor = 0xFF0A0A12.toInt(),
        cardBackgroundColor = 0xFF1A1A28.toInt(),
        textColor = 0xFFFFFFFF.toInt(),
        glowColor = 0xFFFF00FF.toInt(),
        gradientStart = 0xFFFF00FF.toInt(),
        gradientEnd = 0xFF00FFFF.toInt()
    )

    val ALL_THEMES = listOf(
        PURPLE_NEON,
        RED_GAMING,
        BLUE_CYBER,
        GREEN_MATRIX,
        GOLD_ELITE,
        WHITE_GHOST,
        ANIME_STYLE,
        SPACE_GALAXY,
        SAKURA_VIBES,
        NEON_DRAGON
    )

    fun getThemeById(id: String): Theme? {
        return ALL_THEMES.find { it.id == id }
    }
}
