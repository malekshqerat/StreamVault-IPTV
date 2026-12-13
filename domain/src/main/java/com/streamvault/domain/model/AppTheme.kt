package com.streamvault.domain.model

enum class AppTheme(val storageValue: String) {
    /** beOUT: the website's purple, the default theme of beOUT Streams. */
    BEOUT_ROYAL("beout_royal"),
    CLASSIC_BLUE("classic_blue"),
    M3_PURPLE("m3_purple"),
    LIGHT("light"),
    FOREST("forest"),
    SUNSET("sunset"),
    OCEAN("ocean"),
    ROSE("rose"),
    AMOLED_BLACK("amoled_black"),
    VINTAGE("vintage");

    companion object {
        val DEFAULT: AppTheme = BEOUT_ROYAL

        fun fromStorage(value: String?): AppTheme {
            val normalized = value?.trim().orEmpty()
            return entries.firstOrNull { theme ->
                theme.storageValue.equals(normalized, ignoreCase = true)
            } ?: DEFAULT
        }
    }
}
