package com.streamvault.app.ui.screens.settings

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.streamvault.app.R
import com.streamvault.app.tmdb.TmdbClient
import com.streamvault.app.tmdb.TmdbRegion
import com.streamvault.app.tmdb.TmdbSettings
import kotlinx.coroutines.launch

/** beOUT Streams: Settings > TMDB (own API key entered by hand, country for "Top 10 in your country"). */
internal fun LazyListScope.settingsTmdbSection() {
    item(key = "tmdb_settings") {
        TmdbSettingsBlock()
    }
}

@Composable
private fun TmdbSettingsBlock() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editingKey by remember { mutableStateOf(false) }
    var pickingRegion by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var savedKey by remember { mutableStateOf(TmdbSettings.apiKey) }
    // beOUT 1.7.2: after the key dialog closes, focus goes straight back to the key row. Before, nothing held the
    // focus, so the Enter/OK press that closed the dialog could land on another button of Settings (such as the
    // subscription card), which opened the subscription screen.
    val keyRowRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    var dialogWasOpen by remember { mutableStateOf(false) }
    LaunchedEffect(editingKey) {
        if (editingKey) {
            dialogWasOpen = true
        } else if (dialogWasOpen) {
            kotlinx.coroutines.delay(60)
            runCatching { keyRowRequester.requestFocus() }
        }
    }
    var detected by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        TmdbSettings.init(context)
        detected = runCatching { TmdbRegion.detect(context) }.getOrNull()
    }
    val statusChecking = stringResource(R.string.settings_tmdb_checking)
    val statusOk = stringResource(R.string.settings_tmdb_key_ok)
    val statusBad = stringResource(R.string.settings_tmdb_key_bad)
    val statusRemoved = stringResource(R.string.settings_tmdb_key_removed)

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsSectionHeader(
            title = stringResource(R.string.settings_tmdb_title),
            subtitle = stringResource(R.string.settings_tmdb_subtitle)
        )
        val key = savedKey
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .focusRequester(keyRowRequester)
                .focusGroup()
        ) {
            ClickableSettingsRow(
                label = stringResource(R.string.settings_tmdb_key),
                value = if (key.isBlank()) stringResource(R.string.settings_tmdb_key_none)
                else key.take(4) + "••••" + key.takeLast(4),
                onClick = { editingKey = true }
            )
        }
        status?.let { SettingsRow(label = stringResource(R.string.settings_tmdb_status), value = it) }
        val region = TmdbSettings.region
        ClickableSettingsRow(
            label = stringResource(R.string.settings_tmdb_region),
            value = if (region == TmdbSettings.AUTO) {
                stringResource(R.string.settings_tmdb_region_auto) + (detected?.let { " (" + TmdbRegion.countryName(it) + ")" } ?: "")
            } else {
                TmdbRegion.countryName(region)
            },
            onClick = { pickingRegion = true }
        )
    }

    if (editingKey) {
        SimpleTextValueDialog(
            title = stringResource(R.string.settings_tmdb_key),
            subtitle = stringResource(R.string.settings_tmdb_key_hint),
            initialValue = TmdbSettings.apiKey,
            onDismiss = { editingKey = false },
            onConfirm = { value ->
                editingKey = false
                if (value.isBlank()) {
                    TmdbSettings.saveApiKey(context, "")
                    savedKey = ""
                    status = statusRemoved
                } else {
                    status = statusChecking
                    scope.launch {
                        // the key is saved only when TMDB accepts it
                        if (TmdbClient.testKey(value)) {
                            TmdbSettings.saveApiKey(context, value)
                            savedKey = TmdbSettings.apiKey
                            status = statusOk
                        } else {
                            status = statusBad
                        }
                    }
                }
            }
        )
    }

    if (pickingRegion) {
        PremiumSelectionDialog(
            title = stringResource(R.string.settings_tmdb_region),
            onDismiss = { pickingRegion = false }
        ) {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())
            ) {
                val options = listOf(TmdbSettings.AUTO) + TmdbRegion.CHOICES
                val current = options.indexOf(TmdbSettings.region).coerceAtLeast(0)
                val autoLabel = stringResource(R.string.settings_tmdb_region_auto)
                options.forEachIndexed { index, code ->
                    LevelOption(
                        level = index,
                        text = if (code == TmdbSettings.AUTO) autoLabel else TmdbRegion.countryName(code),
                        currentLevel = current,
                        onSelect = {
                            TmdbSettings.saveRegion(context, code)
                            pickingRegion = false
                        }
                    )
                }
            }
        }
    }
}
