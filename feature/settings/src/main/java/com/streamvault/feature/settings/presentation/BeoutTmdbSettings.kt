package com.streamvault.feature.settings.presentation

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.streamvault.core.ui.design.AppColors
import com.streamvault.feature.settings.R
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * beOUT: Settings > Movies > TMDB. The TMDB key typed by hand and the country of "Top 10 in your country".
 * Stored in the "beout_tmdb" preferences that the beOUT home reads (app module, TmdbSettings), which
 * follows changes to them. Without a key the beOUT home uses the key or proxy from the beOUT panel.
 */
internal object BeoutTmdbPrefs {
    const val PREFS = "beout_tmdb"
    const val KEY_API = "api_key"
    const val KEY_REGION = "region"
    const val AUTO = "auto"

    /** Countries offered (ISO codes, shown with the device's country names), as in the beOUT 1.10 settings. */
    val CHOICES = listOf(
        "SA", "AE", "EG", "IL", "PS", "JO", "KW", "QA", "BH", "OM", "IQ", "LB", "MA", "DZ", "TN",
        "TR", "US", "GB", "DE", "FR", "NL", "SE", "ES", "IT", "CA", "AU"
    )

    fun countryName(code: String): String = Locale("", code).getDisplayCountry(Locale.getDefault()).ifBlank { code }

    fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val http by lazy {
        OkHttpClient.Builder().connectTimeout(8, TimeUnit.SECONDS).readTimeout(10, TimeUnit.SECONDS).build()
    }

    /** True when TMDB accepts the key (v3 key as api_key, v4 read token as a bearer token). */
    suspend fun testKey(key: String): Boolean = withContext(Dispatchers.IO) {
        val k = key.trim()
        if (k.isBlank()) return@withContext false
        val builder = if (k.length > 40) {
            Request.Builder().url("https://api.themoviedb.org/3/configuration").header("Authorization", "Bearer $k")
        } else {
            Request.Builder().url("https://api.themoviedb.org/3/configuration?api_key=$k")
        }
        runCatching { http.newCall(builder.build()).execute().use { it.isSuccessful } }.getOrDefault(false)
    }
}

@Composable
internal fun BeoutTmdbSettingsBlock(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { BeoutTmdbPrefs.prefs(context) }
    var savedKey by remember { mutableStateOf(prefs.getString(BeoutTmdbPrefs.KEY_API, "").orEmpty()) }
    var region by remember { mutableStateOf(prefs.getString(BeoutTmdbPrefs.KEY_REGION, BeoutTmdbPrefs.AUTO).orEmpty().ifBlank { BeoutTmdbPrefs.AUTO }) }
    var editingKey by remember { mutableStateOf(false) }
    var pickingRegion by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    val statusChecking = stringResource(R.string.settings_tmdb_checking)
    val statusOk = stringResource(R.string.settings_tmdb_key_ok)
    val statusBad = stringResource(R.string.settings_tmdb_key_bad)
    val statusRemoved = stringResource(R.string.settings_tmdb_key_removed)
    val autoLabel = stringResource(R.string.settings_tmdb_region_auto)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.settings_tmdb_title), style = MaterialTheme.typography.titleMedium, color = AppColors.TextPrimary)
        Text(stringResource(R.string.settings_tmdb_subtitle), style = MaterialTheme.typography.bodySmall, color = AppColors.TextSecondary)
        ClickableSettingsRow(
            label = stringResource(R.string.settings_tmdb_key),
            value = if (savedKey.isBlank()) stringResource(R.string.settings_tmdb_key_none)
            else savedKey.take(4) + "\u2022\u2022\u2022\u2022" + savedKey.takeLast(4),
            onClick = { editingKey = true }
        )
        status?.let { SettingsRow(label = stringResource(R.string.settings_tmdb_status), value = it) }
        ClickableSettingsRow(
            label = stringResource(R.string.settings_tmdb_region),
            value = if (region == BeoutTmdbPrefs.AUTO) autoLabel else BeoutTmdbPrefs.countryName(region),
            onClick = { pickingRegion = true }
        )
    }

    if (editingKey) {
        SimpleTextValueDialog(
            title = stringResource(R.string.settings_tmdb_key),
            subtitle = stringResource(R.string.settings_tmdb_key_hint),
            initialValue = savedKey,
            onDismiss = { editingKey = false },
            onConfirm = { value ->
                editingKey = false
                if (value.isBlank()) {
                    prefs.edit().putString(BeoutTmdbPrefs.KEY_API, "").apply()
                    savedKey = ""
                    status = statusRemoved
                } else {
                    status = statusChecking
                    scope.launch {
                        // the key is saved only when TMDB accepts it
                        if (BeoutTmdbPrefs.testKey(value)) {
                            prefs.edit().putString(BeoutTmdbPrefs.KEY_API, value.trim()).apply()
                            savedKey = value.trim()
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
            Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                val options = listOf(BeoutTmdbPrefs.AUTO) + BeoutTmdbPrefs.CHOICES
                val current = options.indexOf(region).coerceAtLeast(0)
                options.forEachIndexed { index, code ->
                    LevelOption(
                        level = index,
                        text = if (code == BeoutTmdbPrefs.AUTO) autoLabel else BeoutTmdbPrefs.countryName(code),
                        currentLevel = current,
                        onSelect = {
                            prefs.edit().putString(BeoutTmdbPrefs.KEY_REGION, code).apply()
                            region = code
                            pickingRegion = false
                        }
                    )
                }
            }
        }
    }
}
