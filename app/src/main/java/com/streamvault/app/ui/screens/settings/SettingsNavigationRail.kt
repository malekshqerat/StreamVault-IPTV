package com.streamvault.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.streamvault.app.R
import com.streamvault.app.ui.design.AppColors
import com.streamvault.app.ui.theme.Primary

private data class SettingsNavEntry(
    val label: String,
    val icon: String,
    val accent: Color,
    /** Which content page it opens (kept stable so saved positions stay right). */
    val category: Int = -1
)

@Composable
internal fun SettingsNavigationRail(
    selectedCategory: Int,
    focusRequester: FocusRequester,
    onCategorySelected: (Int) -> Unit
) {
    val entries = listOf(
        SettingsNavEntry(
            label = stringResource(R.string.settings_providers),
            icon = "P",
            accent = Primary,
            category = 0
        ),
        SettingsNavEntry(
            label = stringResource(R.string.settings_playback),
            icon = ">",
            accent = AppColors.BrandFuchsia,
            category = 1
        ),
        SettingsNavEntry(
            label = stringResource(R.string.beout_settings_appearance),
            icon = "A",
            accent = AppColors.BrandFuchsia,
            category = 9
        ),
        SettingsNavEntry(
            label = stringResource(R.string.settings_browsing),
            icon = "#",
            accent = AppColors.BrandFuchsia,
            category = 2
        ),
        SettingsNavEntry(
            label = stringResource(R.string.settings_privacy),
            icon = "L",
            accent = AppColors.BrandFuchsia,
            category = 3
        ),
        SettingsNavEntry(
            label = stringResource(R.string.settings_recording_title),
            icon = "R",
            accent = AppColors.BrandFuchsia,
            category = 4
        ),
        SettingsNavEntry(
            label = stringResource(R.string.settings_backup_restore),
            icon = "B",
            accent = AppColors.BrandFuchsia,
            category = 5
        ),
        SettingsNavEntry(
            label = "EPG Sources",
            icon = "E",
            accent = AppColors.BrandFuchsia,
            category = 6
        ),
        SettingsNavEntry(
            label = stringResource(R.string.settings_tmdb_title),
            icon = "T",
            accent = AppColors.BrandFuchsia,
            category = 7
        ),
        SettingsNavEntry(
            label = stringResource(R.string.settings_about),
            icon = "i",
            accent = AppColors.BrandFuchsia,
            category = 8
        )
    )

    LazyColumn(
        modifier = Modifier
            .width(236.dp)
            .fillMaxHeight()
            .background(Color.Black.copy(alpha = 0.25f)),
        contentPadding = PaddingValues(top = 76.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        itemsIndexed(entries) { _, entry ->
            SettingsNavItem(
                label = entry.label,
                badgeChar = entry.icon,
                accentColor = entry.accent,
                isSelected = selectedCategory == entry.category,
                modifier = if (selectedCategory == entry.category) Modifier.focusRequester(focusRequester) else Modifier,
                onClick = { onCategorySelected(entry.category) }
            )
        }
    }
}