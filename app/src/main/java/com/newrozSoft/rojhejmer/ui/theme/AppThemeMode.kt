package com.newrozSoft.rojhejmer.ui.theme

enum class AppThemeMode(val id: String) {
    DEFAULT("default"),
    AUTO_SEASON("auto_season"),
    SPRING("spring"),
    SUMMER("summer"),
    AUTUMN("autumn"),
    WINTER("winter");

    /**
     * Resolves the actual season theme mode.
     * If this mode is [AUTO_SEASON], it determines the season based on the Kurdish month (1..12):
     * - 1..3: Spring (Xakelêwe, Banemer, Cozerdan)
     * - 4..6: Summer (Pûşper, Gelawêj, Xermanan)
     * - 7..9: Autumn (Rezebər, Gelarêzan, Sermawexz)
     * - 10..12: Winter (Befranbar, Rêbendan, Reşemê)
     */
    fun resolveSeason(kurdishMonth: Int): AppThemeMode {
        if (this != AUTO_SEASON) return this
        val month = kurdishMonth.coerceIn(1, 12)
        return when (month) {
            1, 2, 3 -> SPRING
            4, 5, 6 -> SUMMER
            7, 8, 9 -> AUTUMN
            else -> WINTER
        }
    }
}
