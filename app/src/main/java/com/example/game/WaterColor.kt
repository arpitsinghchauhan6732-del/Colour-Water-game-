package com.example.game

import androidx.compose.ui.graphics.Color

enum class WaterColor(
    val id: Int,
    val label: String,
    val primaryColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val symbol: String
) {
    RED(0, "Red", Color(0xFFFF2942), Color(0xFFFF7082), Color(0xFFB30D22), "●"),
    BLUE(1, "Blue", Color(0xFF3430FF), Color(0xFF726FFF), Color(0xFF1A17AD), "▲"),
    YELLOW(2, "Yellow", Color(0xFFF5D814), Color(0xFFFFF170), Color(0xFFB59B00), "★"),
    GREEN(3, "Green", Color(0xFF23E333), Color(0xFF75FF80), Color(0xFF0E9C1A), "■"),
    PINK(4, "Pink", Color(0xFFE01EFF), Color(0xFFF27AFF), Color(0xFF960BAD), "♦"),
    CYAN(5, "Cyan", Color(0xFF42D6F5), Color(0xFF8EEBFF), Color(0xFF1294B0), "◆"),
    ORANGE(6, "Orange", Color(0xFFFF9314), Color(0xFFFFB95E), Color(0xFFBA6200), "✚"),
    PURPLE(7, "Purple", Color(0xFF8E3BFF), Color(0xFFB882FF), Color(0xFF5615B3), "▼"),
    LIME(8, "Lime", Color(0xFFA3E635), Color(0xFFCEF77C), Color(0xFF699C12), "◈"),
    CORAL(9, "Coral", Color(0xFFFF5C8D), Color(0xFFFF98B7), Color(0xFFB52B56), "✦"),
    TEAL(10, "Teal", Color(0xFF14B8A6), Color(0xFF5EEAD4), Color(0xFF0B786C), "◉"),
    INDIGO(11, "Indigo", Color(0xFF6366F1), Color(0xFFA5A7FF), Color(0xFF393BB0), "⬟");

    companion object {
        fun fromId(id: Int): WaterColor = entries.firstOrNull { it.id == id } ?: RED
    }
}

enum class DifficultyTier(val label: String, val startLevel: Int, val endLevel: Int, val accentColor: Color) {
    EASY("Easy", 1, 150, Color(0xFF23E333)),
    MEDIUM("Medium", 151, 400, Color(0xFF42D6F5)),
    HARD("Hard", 401, 750, Color(0xFFFF9314)),
    EXPERT("Expert", 751, 1050, Color(0xFFE01EFF));

    companion object {
        fun forLevel(level: Int): DifficultyTier = when {
            level <= 150 -> EASY
            level <= 400 -> MEDIUM
            level <= 750 -> HARD
            else -> EXPERT
        }
    }
}

enum class TubeStyle(
    val id: String,
    val title: String,
    val description: String,
    val costCoins: Int,
    val rimColor: Color,
    val rimHighlight: Color,
    val glassStroke: Color,
    val glassFill: Color
) {
    CRYSTAL_CLASSIC(
        id = "CRYSTAL_CLASSIC",
        title = "Crystal Lab",
        description = "Signature icy-cyan rimmed glass tubes",
        costCoins = 0,
        rimColor = Color(0xFF6EDCF2),
        rimHighlight = Color(0xFFE0FAFF),
        glassStroke = Color(0xFFD6DCE5),
        glassFill = Color(0x18FFFFFF)
    ),
    NEON_GLOW(
        id = "NEON_GLOW",
        title = "Neon Edge",
        description = "Electric magenta & violet cyber flasks",
        costCoins = 150,
        rimColor = Color(0xFFE040FB),
        rimHighlight = Color(0xFFFCE4FF),
        glassStroke = Color(0xFFE99EFF),
        glassFill = Color(0x1AE040FB)
    ),
    GOLDEN_FLASK(
        id = "GOLDEN_FLASK",
        title = "Royal Gold",
        description = "Champagne gold rimmed alchemist tubes",
        costCoins = 300,
        rimColor = Color(0xFFFFCA28),
        rimHighlight = Color(0xFFFFF4C4),
        glassStroke = Color(0xFFFFDF85),
        glassFill = Color(0x18FFCA28)
    ),
    ARCTIC_PRISM(
        id = "ARCTIC_PRISM",
        title = "Arctic Prism",
        description = "Frosted sapphire crystal test tubes",
        costCoins = 450,
        rimColor = Color(0xFF60A5FA),
        rimHighlight = Color(0xFFEFF6FF),
        glassStroke = Color(0xFFBFDBFE),
        glassFill = Color(0x1C93C5FD)
    );

    companion object {
        fun fromId(id: String?): TubeStyle = entries.firstOrNull { it.id == id } ?: CRYSTAL_CLASSIC
    }
}
