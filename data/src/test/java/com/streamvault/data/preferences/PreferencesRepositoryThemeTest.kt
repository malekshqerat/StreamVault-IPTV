package com.streamvault.data.preferences

import com.google.common.truth.Truth.assertThat
import com.streamvault.domain.model.AppTheme
import org.junit.Test

class PreferencesRepositoryThemeTest {

    @Test
    fun `parseAppThemePreference defaults to beOUT Royal`() {
        assertThat(parseAppThemePreference(null)).isEqualTo(AppTheme.BEOUT_ROYAL)
        assertThat(parseAppThemePreference("invalid")).isEqualTo(AppTheme.BEOUT_ROYAL)
    }

    @Test
    fun `parseAppThemePreference restores a stored theme`() {
        assertThat(parseAppThemePreference("m3_purple")).isEqualTo(AppTheme.M3_PURPLE)
    }
}
