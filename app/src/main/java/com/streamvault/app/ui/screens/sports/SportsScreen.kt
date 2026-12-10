package com.streamvault.app.ui.screens.sports

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.ui.components.shell.AppNavigationChrome
import com.streamvault.app.ui.components.shell.AppScreenScaffold
import com.streamvault.app.ui.design.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * beOUT Streams: sports section. Matches of the main leagues from ESPN's public scoreboard (no key needed), like the
 * sports page of the beouts.com web player. Times are shown in the device's time zone.
 */
private data class League(val path: String, val nameEn: String, val nameAr: String)

private val LEAGUES = listOf(
    League("soccer/uefa.champions", "UEFA Champions League", "دوري أبطال أوروبا"),
    League("soccer/eng.1", "Premier League", "الدوري الإنجليزي الممتاز"),
    League("soccer/esp.1", "LaLiga", "الدوري الإسباني"),
    League("soccer/ita.1", "Serie A", "الدوري الإيطالي"),
    League("soccer/ger.1", "Bundesliga", "الدوري الألماني"),
    League("soccer/fra.1", "Ligue 1", "الدوري الفرنسي"),
    League("soccer/ksa.1", "Saudi Pro League", "دوري روشن السعودي"),
    League("soccer/uefa.europa", "UEFA Europa League", "الدوري الأوروبي"),
    League("soccer/fifa.world", "FIFA World Cup", "كأس العالم"),
    League("basketball/nba", "NBA", "دوري كرة السلة الأمريكي")
)

private data class Match(
    val id: String,
    val startMs: Long,
    val home: String,
    val away: String,
    val homeLogo: String?,
    val awayLogo: String?,
    val homeScore: String,
    val awayScore: String,
    /** "pre", "in" or "post" (ESPN status state). */
    val state: String,
    val clock: String
)

private data class LeagueDay(val league: League, val matches: List<Match>)

private sealed interface SportsLoad {
    data object Loading : SportsLoad
    data class Done(val days: List<LeagueDay>) : SportsLoad
    data object Failed : SportsLoad
}

private fun dayKey(offsetDays: Int): String {
    val c = Calendar.getInstance()
    c.add(Calendar.DAY_OF_YEAR, offsetDays)
    return SimpleDateFormat("yyyyMMdd", Locale.US).format(c.time)
}

private fun httpGet(url: String): String? = runCatching {
    val c = URL(url).openConnection() as HttpURLConnection
    c.connectTimeout = 8000
    c.readTimeout = 10000
    c.setRequestProperty("Accept", "application/json")
    try {
        if (c.responseCode in 200..299) c.inputStream.bufferedReader().use { it.readText() } else null
    } finally {
        c.disconnect()
    }
}.getOrNull()

private val ISO = SimpleDateFormat("yyyy-MM-dd'T'HH:mm'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
private val ISO_S = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

private fun parseScoreboard(body: String): List<Match> {
    val events = runCatching { JSONObject(body).optJSONArray("events") }.getOrNull() ?: return emptyList()
    val out = ArrayList<Match>()
    for (i in 0 until events.length()) {
        val e = events.optJSONObject(i) ?: continue
        val comp = e.optJSONArray("competitions")?.optJSONObject(0) ?: continue
        val teams = comp.optJSONArray("competitors") ?: continue
        var home: JSONObject? = null
        var away: JSONObject? = null
        for (t in 0 until teams.length()) {
            val c = teams.optJSONObject(t) ?: continue
            if (c.optString("homeAway") == "home") home = c else away = c
        }
        if (home == null || away == null) continue
        val date = e.optString("date")
        val start = synchronized(ISO) { runCatching { ISO.parse(date)?.time }.getOrNull() }
            ?: synchronized(ISO_S) { runCatching { ISO_S.parse(date)?.time }.getOrNull() }
            ?: continue
        val status = e.optJSONObject("status")
        val type = status?.optJSONObject("type")
        fun team(o: JSONObject) = o.optJSONObject("team")
        out += Match(
            id = e.optString("id"),
            startMs = start,
            home = team(home)?.optString("displayName").orEmpty(),
            away = team(away)?.optString("displayName").orEmpty(),
            homeLogo = team(home)?.optString("logo")?.takeIf { it.startsWith("http") },
            awayLogo = team(away)?.optString("logo")?.takeIf { it.startsWith("http") },
            homeScore = home.optString("score"),
            awayScore = away.optString("score"),
            state = type?.optString("state").orEmpty(),
            clock = type?.optString("shortDetail").orEmpty()
        )
    }
    return out.sortedBy { it.startMs }
}

private suspend fun loadDay(dayOffset: Int): SportsLoad = withContext(Dispatchers.IO) {
    val key = dayKey(dayOffset)
    coroutineScope {
        val results = LEAGUES.map { league ->
            async {
                val body = httpGet("https://site.api.espn.com/apis/site/v2/sports/${league.path}/scoreboard?dates=$key")
                league to body
            }
        }.awaitAll()
        if (results.all { it.second == null }) return@coroutineScope SportsLoad.Failed
        SportsLoad.Done(
            results.mapNotNull { (league, body) ->
                val matches = body?.let(::parseScoreboard).orEmpty()
                if (matches.isEmpty()) null else LeagueDay(league, matches)
            }
        )
    }
}

@Composable
fun SportsScreen(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    var day by rememberSaveable { mutableIntStateOf(0) }
    var reload by remember { mutableIntStateOf(0) }
    val load by produceState<SportsLoad>(SportsLoad.Loading, day, reload) {
        value = SportsLoad.Loading
        value = loadDay(day)
    }
    val arabic = Locale.getDefault().language == "ar"
    val timeFormat = remember { java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT) }

    AppScreenScaffold(
        currentRoute = currentRoute,
        onNavigate = onNavigate,
        title = stringResource(R.string.nav_sports),
        navigationChrome = AppNavigationChrome.TopBar,
        showScreenHeader = false
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DayTab(stringResource(R.string.sports_yesterday), day == -1) { day = -1 }
            DayTab(stringResource(R.string.sports_today), day == 0) { day = 0 }
            DayTab(stringResource(R.string.sports_tomorrow), day == 1) { day = 1 }
            DayTab(stringResource(R.string.sports_refresh), false) { reload++ }
        }
        when (val l = load) {
            SportsLoad.Loading -> CenterNote(stringResource(R.string.sports_loading))
            SportsLoad.Failed -> CenterNote(stringResource(R.string.sports_failed))
            is SportsLoad.Done -> if (l.days.isEmpty()) {
                CenterNote(stringResource(R.string.sports_empty))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    l.days.forEach { ld ->
                        item(key = "h-" + ld.league.path) {
                            Text(
                                text = if (arabic) ld.league.nameAr else ld.league.nameEn,
                                style = MaterialTheme.typography.headlineSmall,
                                color = AppColors.TextPrimary,
                                modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)
                            )
                        }
                        items(ld.matches, key = { ld.league.path + "-" + it.id }) { m ->
                            MatchRow(m, timeFormat.format(Date(m.startMs)))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterNote(text: String) {
    Box(Modifier.fillMaxWidth().padding(top = 80.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = AppColors.TextSecondary)
    }
}

@Composable
private fun DayTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(999.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) AppColors.BrandMuted else AppColors.Glass,
            focusedContainerColor = AppColors.Focus
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, AppColors.GlassLine), shape = RoundedCornerShape(999.dp))
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun MatchRow(m: Match, time: String) {
    // focusable, so the remote can scroll through the list
    Surface(
        onClick = {},
        modifier = Modifier.fillMaxWidth(),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(18.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = AppColors.Glass,
            focusedContainerColor = AppColors.SurfaceEmphasis
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, AppColors.GlassLine), shape = RoundedCornerShape(18.dp)),
            focusedBorder = Border(BorderStroke(3.dp, AppColors.Brand), shape = RoundedCornerShape(18.dp))
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.01f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamSide(m.home, m.homeLogo, Modifier.weight(1f), alignEnd = true)
            Column(
                modifier = Modifier.width(170.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val showScore = m.state == "in" || m.state == "post"
                Text(
                    text = if (showScore) "${m.homeScore}  -  ${m.awayScore}" else time,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    maxLines = 1
                )
                val live = m.state == "in"
                Text(
                    text = if (m.state == "pre") stringResource(R.string.sports_upcoming) else m.clock,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (live) AppColors.Live else AppColors.TextTertiary,
                    maxLines = 1
                )
            }
            TeamSide(m.away, m.awayLogo, Modifier.weight(1f), alignEnd = false)
        }
    }
}

@Composable
private fun TeamSide(name: String, logo: String?, modifier: Modifier, alignEnd: Boolean) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp, if (alignEnd) Alignment.End else Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val logoView: @Composable () -> Unit = {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center
            ) {
                if (logo != null) AsyncImage(model = logo, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(36.dp))
            }
        }
        if (!alignEnd) logoView()
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            color = AppColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (alignEnd) logoView()
    }
}
