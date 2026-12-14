package com.streamvault.app.ui.screens.beout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.beout.BeoutConfig
import com.streamvault.app.ui.components.shell.AppNavigationChrome
import com.streamvault.app.ui.components.shell.AppScreenScaffold
import com.streamvault.core.ui.design.AppColors
import com.streamvault.core.ui.interaction.TvClickableSurface
import com.streamvault.domain.model.Channel
import com.streamvault.domain.repository.ChannelRepository
import com.streamvault.domain.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/** One football match from the beOUT website (football-data.org through the site's function). */
data class BeoutMatch(
    val id: Long,
    val startMs: Long,
    val status: String,
    val competitionCode: String,
    val competitionName: String,
    val competitionEmblem: String?,
    val home: String,
    val homeCrest: String?,
    val away: String,
    val awayCrest: String?,
    val homeScore: Int?,
    val awayScore: Int?
) {
    val live: Boolean get() = status == "IN_PLAY" || status == "PAUSED" || status == "LIVE"
    val finished: Boolean get() = status == "FINISHED" || status == "AWARDED"
}

data class BeoutSportsState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val matches: List<BeoutMatch> = emptyList(),
    /** Start of the chosen day (local time). */
    val day: Long = startOfDay(System.currentTimeMillis()),
    val message: String? = null
)

internal fun startOfDay(ms: Long): Long = Calendar.getInstance().apply {
    timeInMillis = ms
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

@HiltViewModel
class BeoutSportsViewModel @Inject constructor(
    private val providerRepository: ProviderRepository,
    private val channelRepository: ChannelRepository
) : ViewModel() {
    private val _state = MutableStateFlow(BeoutSportsState())
    val state: StateFlow<BeoutSportsState> = _state.asStateFlow()

    private val http by lazy {
        OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).build()
    }

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, failed = false) }
            val list = withContext(Dispatchers.IO) { runCatching { load() }.getOrNull() }
            _state.update { it.copy(loading = false, failed = list == null, matches = list.orEmpty()) }
        }
    }

    fun chooseDay(day: Long) = _state.update { it.copy(day = day) }

    fun clearMessage() = _state.update { it.copy(message = null) }

    private fun load(): List<BeoutMatch> = fetchBeoutMatches(http)

    /**
     * Finds the channel that shows a match in the subscription: names set in the beOUT panel for the competition
     * first, then the team names. Calls [onFound] with the channel, or shows a message.
     */
    fun watch(match: BeoutMatch, notFound: String, onFound: (Channel) -> Unit) {
        viewModelScope.launch {
            val providerId = providerRepository.getActiveProvider().first()?.id
            if (providerId == null) {
                _state.update { it.copy(message = notFound) }
                return@launch
            }
            val names = BeoutConfig.sportsChannels[match.competitionCode].orEmpty() + listOf(match.home, match.away)
            for (name in names) {
                val hits = withTimeoutOrNull(4000) { channelRepository.searchChannels(providerId, name).first() }.orEmpty()
                val pick = hits.firstOrNull { it.name.contains(name, ignoreCase = true) } ?: hits.firstOrNull()
                if (pick != null) {
                    onFound(pick)
                    return@launch
                }
            }
            _state.update { it.copy(message = notFound) }
        }
    }
}

/** beOUT Sports: today's and the coming days' matches; "Watch" opens the channel from your subscription. */
@Composable
fun BeoutSportsScreen(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onPlayChannel: (Channel) -> Unit,
    viewModel: BeoutSportsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val notFound = stringResource(R.string.beout_sports_no_channel)
    val dayFormat = remember { SimpleDateFormat("EEE d MMM", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val today = startOfDay(System.currentTimeMillis())
    val days = remember(today) { (0..6).map { today + it * 86_400_000L } }
    val dayMatches = state.matches.filter { startOfDay(it.startMs) == state.day }
    val liveNow = state.matches.filter { it.live }

    LaunchedEffect(state.message) {
        if (state.message != null) {
            kotlinx.coroutines.delay(3500)
            viewModel.clearMessage()
        }
    }

    AppScreenScaffold(
        currentRoute = currentRoute,
        onNavigate = onNavigate,
        title = stringResource(R.string.beout_nav_sports),
        navigationChrome = AppNavigationChrome.TopBar,
        showScreenHeader = false
    ) {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 28.dp, end = 28.dp, top = 18.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "title") {
                    Text(
                        text = stringResource(R.string.beout_nav_sports),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                }
                item(key = "days") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                        items(days) { d ->
                            val label = when (d) {
                                today -> stringResource(R.string.beout_sports_today)
                                today + 86_400_000L -> stringResource(R.string.beout_sports_tomorrow)
                                else -> dayFormat.format(Date(d))
                            }
                            BeoutChip(text = label, selected = d == state.day, onClick = { viewModel.chooseDay(d) })
                        }
                    }
                }
                if (liveNow.isNotEmpty() && state.day == today) {
                    item(key = "live_title") { BeoutSectionTitle("● " + stringResource(R.string.beout_sports_live)) }
                    items(liveNow, key = { "live" + it.id }) { m ->
                        MatchRow(m, timeFormat) { viewModel.watch(m, notFound, onPlayChannel) }
                    }
                }
                when {
                    state.loading && state.matches.isEmpty() -> item(key = "loading") { SportsNote(stringResource(R.string.beout_loading)) }
                    state.failed -> item(key = "failed") { SportsNote(stringResource(R.string.beout_sports_error)) }
                    dayMatches.isEmpty() -> item(key = "empty") { SportsNote(stringResource(R.string.beout_sports_empty)) }
                    else -> dayMatches.groupBy { it.competitionName }.forEach { (competition, list) ->
                        item(key = "c_" + competition + state.day) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 10.dp)
                            ) {
                                list.first().competitionEmblem?.let {
                                    AsyncImage(model = it, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(30.dp))
                                }
                                BeoutSectionTitle(competition)
                            }
                        }
                        items(list, key = { "m" + it.id }) { m ->
                            MatchRow(m, timeFormat) { viewModel.watch(m, notFound, onPlayChannel) }
                        }
                    }
                }
            }
            state.message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleSmall,
                    color = AppColors.TextPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp)
                        .clip(com.streamvault.app.ui.design.BeoutShapes.Button)
                        .background(AppColors.SurfaceEmphasis)
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun SportsNote(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = AppColors.TextSecondary,
        modifier = Modifier.padding(vertical = 40.dp)
    )
}

/** A match: time or score in the middle, the teams with their crests on both sides, and a Watch pill. */
@Composable
private fun MatchRow(m: BeoutMatch, timeFormat: SimpleDateFormat, onWatch: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = com.streamvault.app.ui.design.BeoutShapes.Card
    TvClickableSurface(
        onClick = onWatch,
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .onFocusChanged { focused = it.isFocused },
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(containerColor = com.streamvault.app.ui.design.BeoutColors.Glass, focusedContainerColor = AppColors.SurfaceElevated),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, com.streamvault.app.ui.design.BeoutColors.GlassLine), shape = shape),
            focusedBorder = Border(BorderStroke(2.dp, AppColors.Brand), shape = shape)
        ),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow(elevationColor = AppColors.Brand.copy(alpha = 0.45f), elevation = 12.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f)
    ) {
        // beOUT Signature: a match is a cinema ticket (notches on both sides, a dashed tear line before Watch)
        Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-11).dp)
                .size(22.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(AppColors.Canvas)
        )
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 11.dp)
                .size(22.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(AppColors.Canvas)
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Team(name = m.home, crest = m.homeCrest, alignEnd = true, modifier = Modifier.weight(1f))
            Column(
                modifier = Modifier.width(150.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val center = if (m.homeScore != null && m.awayScore != null && (m.live || m.finished)) {
                    "${m.homeScore}  -  ${m.awayScore}"
                } else {
                    timeFormat.format(Date(m.startMs))
                }
                Text(center, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1)
                when {
                    m.live -> Text(
                        text = stringResource(R.string.beout_sports_live),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.clip(com.streamvault.app.ui.design.BeoutShapes.Small).background(AppColors.Live).padding(horizontal = 8.dp, vertical = 1.dp)
                    )
                    m.finished -> Text(stringResource(R.string.beout_sports_finished), style = MaterialTheme.typography.labelMedium, color = AppColors.TextTertiary)
                }
            }
            Team(name = m.away, crest = m.awayCrest, alignEnd = false, modifier = Modifier.weight(1f))
            androidx.compose.foundation.Canvas(Modifier.padding(start = 16.dp).width(2.dp).height(52.dp)) {
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = androidx.compose.ui.geometry.Offset(size.width / 2, 0f),
                    end = androidx.compose.ui.geometry.Offset(size.width / 2, size.height),
                    strokeWidth = size.width,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            }
            Text(
                text = "▶  " + stringResource(R.string.beout_sports_watch),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (focused) AppColors.Canvas else AppColors.TextPrimary,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .clip(com.streamvault.app.ui.design.BeoutShapes.Button)
                    .background(if (focused) AppColors.Focus else AppColors.BrandMuted)
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            )
        }
        }
    }
}

@Composable
private fun Team(name: String, crest: String?, alignEnd: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp, if (alignEnd) Alignment.End else Alignment.Start)
    ) {
        val label: @Composable RowScope.() -> Unit = {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
        val logo: @Composable RowScope.() -> Unit = {
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                if (crest != null) AsyncImage(model = crest, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(38.dp))
            }
        }
        if (alignEnd) { label(); logo() } else { logo(); label() }
    }
}

/** The matches from the site's feed (beOUT panel source), oldest first. Also used by the screensaver. */
internal fun fetchBeoutMatches(http: OkHttpClient): List<BeoutMatch> {
    val req = BeoutConfig.siteHeaders(Request.Builder().url(BeoutConfig.sportsUrl)).header("Accept", "application/json").build()
    val body = http.newCall(req).execute().use { r -> if (r.isSuccessful) r.body?.string() else null } ?: error("http")
    val arr = JSONObject(body).optJSONArray("matches") ?: return emptyList()
    val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
    return (0 until arr.length()).mapNotNull { i ->
        val m = arr.optJSONObject(i) ?: return@mapNotNull null
        val start = runCatching { iso.parse(m.optString("utcDate"))?.time }.getOrNull() ?: return@mapNotNull null
        val comp = m.optJSONObject("competition")
        val home = m.optJSONObject("homeTeam")
        val away = m.optJSONObject("awayTeam")
        val score = m.optJSONObject("score")
        BeoutMatch(
            id = m.optLong("id"),
            startMs = start,
            status = m.optString("status"),
            competitionCode = comp?.optString("code").orEmpty(),
            competitionName = comp?.optString("name").orEmpty(),
            competitionEmblem = comp?.optString("emblem")?.takeIf { it.startsWith("http") },
            home = home?.optString("shortName")?.takeIf { it.isNotBlank() && it != "null" } ?: home?.optString("name").orEmpty(),
            homeCrest = home?.optString("crest")?.takeIf { it.startsWith("http") },
            away = away?.optString("shortName")?.takeIf { it.isNotBlank() && it != "null" } ?: away?.optString("name").orEmpty(),
            awayCrest = away?.optString("crest")?.takeIf { it.startsWith("http") },
            homeScore = score?.takeIf { !it.isNull("home") }?.optInt("home"),
            awayScore = score?.takeIf { !it.isNull("away") }?.optInt("away")
        )
    }.sortedBy { it.startMs }
}


/**
 * beOUT: today's matches on Home (from the same source as the Sports page). Shows nothing when there are none
 * or when the panel hides the row ("sports_today"). OK opens the channel from the subscription.
 */
@Composable
fun BeoutTodayMatchesRail(
    onPlayChannel: (Channel) -> Unit,
    viewModel: BeoutSportsViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if ("sports_today" in BeoutConfig.homeHidden || !BeoutConfig.isVisible("sports")) return
    val today = startOfDay(System.currentTimeMillis())
    val matches = state.matches
        .filter { startOfDay(it.startMs) == today && !it.finished }
        .sortedWith(compareByDescending<BeoutMatch> { it.live }.thenBy { it.startMs })
    if (matches.isEmpty()) return
    val notFound = stringResource(R.string.beout_sports_no_channel)
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(state.message) {
        state.message?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }
    Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Text(
            text = stringResource(R.string.beout_home_matches_today),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextPrimary,
            modifier = Modifier.padding(start = 28.dp, bottom = 10.dp)
        )
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(matches.size, key = { matches[it].id }) { i ->
                val m = matches[i]
                MatchCard(m, timeFormat) { viewModel.watch(m, notFound, onPlayChannel) }
            }
        }
    }
}

@Composable
private fun MatchCard(m: BeoutMatch, timeFormat: SimpleDateFormat, onWatch: () -> Unit) {
    val shape = com.streamvault.app.ui.design.BeoutShapes.Card
    TvClickableSurface(
        onClick = onWatch,
        modifier = Modifier.size(width = 330.dp, height = 116.dp),
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(containerColor = AppColors.SurfaceElevated, focusedContainerColor = AppColors.SurfaceEmphasis),
        border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(2.dp, AppColors.Focus), shape = shape)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    m.competitionName,
                    style = MaterialTheme.typography.labelMedium,
                    color = AppColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (m.live) {
                    Text(
                        text = stringResource(R.string.beout_sports_live),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.clip(com.streamvault.app.ui.design.BeoutShapes.Small).background(AppColors.Live).padding(horizontal = 8.dp, vertical = 1.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Team(name = m.home, crest = m.homeCrest, alignEnd = true, modifier = Modifier.weight(1f))
                val center = if (m.homeScore != null && m.awayScore != null && m.live) {
                    "${m.homeScore} - ${m.awayScore}"
                } else {
                    timeFormat.format(Date(m.startMs))
                }
                Text(
                    center,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                Team(name = m.away, crest = m.awayCrest, alignEnd = false, modifier = Modifier.weight(1f))
            }
        }
    }
}
