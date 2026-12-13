package com.streamvault.app.ui.screens.beout

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.streamvault.app.R
import com.streamvault.app.tmdb.PlatformCatalog
import com.streamvault.app.tmdb.TmdbTitle
import com.streamvault.app.ui.components.shell.AppNavigationChrome
import com.streamvault.app.ui.components.shell.AppScreenScaffold
import com.streamvault.core.ui.design.AppColors
import com.streamvault.core.ui.interaction.TvClickableSurface
import com.streamvault.domain.model.Movie
import com.streamvault.domain.model.Series

object BeoutRoutes {
    const val MY_LIST = "beout_mylist"
    const val SPORTS = "beout_sports"
    const val TMDB = "beout_tmdb/{type}/{id}"
    const val PERSON = "beout_person/{id}"
    const val PLATFORM = "beout_platform/{id}"
    const val REMOTE = "beout_remote"
    fun tmdb(type: String, id: Int) = "beout_tmdb/$type/$id"
    fun person(id: Int) = "beout_person/$id"
    fun platform(id: String) = "beout_platform/$id"
}

@Composable
private fun CenterNote(text: String) {
    Box(Modifier.fillMaxWidth().padding(top = 90.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = AppColors.TextSecondary)
    }
}

/** Pill button of the detail pages (white = main action, glass = the others). */
@Composable
fun BeoutActionPill(text: String, main: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    TvClickableSurface(
        onClick = onClick,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Button),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (main) AppColors.Focus else com.streamvault.app.ui.design.BeoutColors.Glass,
            focusedContainerColor = if (main) Color.White else AppColors.BrandMuted,
            contentColor = if (main) AppColors.Canvas else AppColors.TextPrimary,
            focusedContentColor = if (main) AppColors.Canvas else AppColors.TextPrimary
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, com.streamvault.app.ui.design.BeoutColors.GlassLine), shape = com.streamvault.app.ui.design.BeoutShapes.Button),
            focusedBorder = Border(BorderStroke(3.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = com.streamvault.app.ui.design.BeoutShapes.Button)
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = if (main) AppColors.Canvas else AppColors.TextPrimary,
            modifier = Modifier.padding(horizontal = 26.dp, vertical = 12.dp)
        )
    }
}

private fun TmdbTitle.asEntry() = BeoutEntry(tmdb = this)

/** TMDB title page (the web player's details): picture, story, cast, trailer, similar titles. */
@Composable
fun BeoutTmdbDetailScreen(
    type: String,
    id: Int,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
    viewModel: BeoutScreensViewModel = hiltViewModel()
) {
    val state by viewModel.detail.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val firstFocus = androidx.compose.runtime.remember { FocusRequester() }
    LaunchedEffect(type, id) { viewModel.loadDetail(type, id) }

    AppScreenScaffold(
        currentRoute = currentRoute,
        onNavigate = onNavigate,
        title = state.details?.title?.title.orEmpty(),
        navigationChrome = AppNavigationChrome.TopBar,
        showScreenHeader = false
    ) {
        val d = state.details
        when {
            state.loading -> CenterNote(stringResource(R.string.beout_loading))
            d == null -> CenterNote(stringResource(R.string.beout_tmdb_failed))
            else -> Box(Modifier.fillMaxSize()) {
                // beOUT Cinema: the title's picture fills the whole screen behind the page
                val ambient = com.streamvault.app.ui.components.shell.LocalAmbientBackdrop.current
                LaunchedEffect(d.title.id) { ambient?.show(d.title.backdrop ?: d.title.poster, "detail") }
                LaunchedEffect(state.movie, state.series) {
                    if (state.movie != null || state.series != null) runCatching { firstFocus.requestFocus() }
                }
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 40.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    item(key = "head") {
                        BeoutDetailHero(
                            label = stringResource(if (type == "tv") R.string.badge_series else R.string.badge_movie),
                            title = d.title.title,
                            rating = d.title.vote.toFloat(),
                            meta = listOfNotNull(
                                d.title.year?.toString(),
                                d.runtimeMinutes?.let { stringResource(R.string.beout_minutes, it) },
                                d.seasons?.let { stringResource(R.string.beout_seasons, it) },
                                d.genres.take(3).joinToString(" · ").ifBlank { null }
                            ),
                            overview = d.title.overview,
                            modifier = Modifier.padding(start = 28.dp)
                        ) {
                            val movie = state.movie
                            val series = state.series
                            when {
                                movie != null -> BeoutPill("▶  " + stringResource(R.string.beout_play), main = true, modifier = Modifier.focusRequester(firstFocus)) { onMovieClick(movie) }
                                series != null -> BeoutPill("▶  " + stringResource(R.string.beout_open_series), main = true, modifier = Modifier.focusRequester(firstFocus)) { onSeriesClick(series) }
                            }
                            d.trailerKey?.let { key ->
                                BeoutPill(stringResource(R.string.beout_trailer), main = false) {
                                    val app = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:$key")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$key")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    if (runCatching { context.startActivity(app) }.isFailure) runCatching { context.startActivity(web) }
                                }
                            }
                            if (movie == null && series == null) {
                                Text(
                                    text = stringResource(R.string.beout_not_in_subscription),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AppColors.TextPrimary,
                                    modifier = Modifier.clip(com.streamvault.app.ui.design.BeoutShapes.Button).background(AppColors.Live.copy(alpha = 0.25f)).padding(horizontal = 18.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    if (d.cast.isNotEmpty()) {
                        item(key = "cast") {
                            Column {
                                BeoutRailTitle(stringResource(R.string.beout_cast))
                                LazyRow(contentPadding = PaddingValues(horizontal = 28.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    items(d.cast, key = { it.id }) { c ->
                                        Column(Modifier.width(130.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TvClickableSurface(
                                                onClick = { onNavigate(BeoutRoutes.person(c.id)) },
                                                modifier = Modifier.size(110.dp),
                                                shape = ClickableSurfaceDefaults.shape(CircleShape),
                                                colors = ClickableSurfaceDefaults.colors(containerColor = AppColors.SurfaceElevated, focusedContainerColor = AppColors.SurfaceElevated),
                                                border = ClickableSurfaceDefaults.border(focusedBorder = Border(BorderStroke(3.dp, com.streamvault.app.ui.design.BeoutColors.FocusRing), shape = CircleShape)),
                                                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.08f)
                                            ) {
                                                AsyncImage(model = c.photo, contentDescription = c.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                            }
                                            Text(c.name, style = MaterialTheme.typography.bodyMedium, color = AppColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            if (c.role.isNotBlank()) Text(c.role, style = MaterialTheme.typography.labelMedium, color = AppColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (d.similar.isNotEmpty()) {
                        item(key = "similar") {
                            BeoutRail(
                                title = stringResource(R.string.beout_similar),
                                entries = d.similar.map { it.asEntry() },
                                ranked = false,
                                onOpen = { e -> e.tmdb?.let { onNavigate(BeoutRoutes.tmdb(it.type, it.id)) } }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A person (actor) page: photo, details, biography and works. */
@Composable
fun BeoutPersonScreen(
    id: Int,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    viewModel: BeoutScreensViewModel = hiltViewModel()
) {
    val state by viewModel.person.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.loadPerson(id) }
    AppScreenScaffold(
        currentRoute = currentRoute,
        onNavigate = onNavigate,
        title = state.person?.name.orEmpty(),
        navigationChrome = AppNavigationChrome.TopBar,
        showScreenHeader = false
    ) {
        val p = state.person
        when {
            state.loading -> CenterNote(stringResource(R.string.beout_loading))
            p == null -> CenterNote(stringResource(R.string.beout_tmdb_failed))
            else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 40.dp)) {
                item(key = "head") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = 20.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        AsyncImage(
                            model = p.photo,
                            contentDescription = p.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(width = 200.dp, height = 290.dp).clip(com.streamvault.app.ui.design.BeoutShapes.Card).background(AppColors.SurfaceElevated)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(p.name, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                            val meta = listOfNotNull(p.birthday, p.place).joinToString("  ·  ")
                            if (meta.isNotBlank()) Text(meta, style = MaterialTheme.typography.titleSmall, color = AppColors.BrandStrong)
                            if (p.biography.isNotBlank()) {
                                // focusable so the remote can reach the text and scroll on
                                TvClickableSurface(
                                    onClick = {},
                                    shape = ClickableSurfaceDefaults.shape(com.streamvault.app.ui.design.BeoutShapes.Card),
                                    colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = com.streamvault.app.ui.design.BeoutColors.Glass),
                                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1f)
                                ) {
                                    Text(p.biography, style = MaterialTheme.typography.bodyLarge, color = AppColors.TextSecondary, maxLines = 10, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(8.dp))
                                }
                            }
                        }
                    }
                }
                if (p.works.isNotEmpty()) {
                    item(key = "works") {
                        BeoutRail(
                            title = stringResource(R.string.beout_known_for),
                            entries = p.works.take(40).map { it.asEntry() },
                            ranked = false,
                            onOpen = { e -> e.tmdb?.let { onNavigate(BeoutRoutes.tmdb(it.type, it.id)) } }
                        )
                    }
                }
            }
        }
    }
}

/** A platform page: the platform's series and movie groups of the subscription. */
@Composable
fun BeoutPlatformScreen(
    platformId: String,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
    viewModel: BeoutScreensViewModel = hiltViewModel()
) {
    val state by viewModel.list.collectAsStateWithLifecycle()
    LaunchedEffect(platformId) { viewModel.loadPlatform(platformId) }
    val platform = PlatformCatalog.byId(platformId)
    AppScreenScaffold(
        currentRoute = currentRoute,
        onNavigate = onNavigate,
        title = platform?.displayName().orEmpty(),
        navigationChrome = AppNavigationChrome.TopBar,
        showScreenHeader = false
    ) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 40.dp)) {
            item(key = "logo") {
                Box(
                    Modifier.padding(start = 28.dp, top = 12.dp).size(width = 260.dp, height = 110.dp)
                        .clip(com.streamvault.app.ui.design.BeoutShapes.Card).background(Color(0xF2F5F2FB)).padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val logo = platform?.logo
                    if (logo != null) Image(painterResource(logo), contentDescription = platform?.displayName(), contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    else Text(platform?.displayName().orEmpty(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AppColors.Canvas)
                }
            }
            if (state.rows.isEmpty()) {
                item(key = "note") { CenterNote(stringResource(if (state.loading) R.string.beout_loading else R.string.beout_platform_empty)) }
            }
            state.rows.forEachIndexed { i, row ->
                item(key = "row$i") {
                    BeoutRail(
                        title = com.streamvault.app.tmdb.TitleText.display(row.title),
                        entries = row.entries,
                        ranked = false,
                        onOpen = { e ->
                            e.movie?.let(onMovieClick) ?: e.series?.let(onSeriesClick)
                        }
                    )
                }
            }
        }
    }
}

/** My list (a tab, as on the web player): saved films and series. */
@Composable
fun BeoutMyListScreen(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
    viewModel: BeoutScreensViewModel = hiltViewModel()
) {
    val state by viewModel.list.collectAsStateWithLifecycle()
    val moviesTitle = stringResource(R.string.nav_movies)
    val seriesTitle = stringResource(R.string.nav_series)
    LaunchedEffect(Unit) { viewModel.loadMyList(moviesTitle, seriesTitle) }
    AppScreenScaffold(
        currentRoute = currentRoute,
        onNavigate = onNavigate,
        title = stringResource(R.string.beout_row_my_list),
        navigationChrome = AppNavigationChrome.TopBar,
        showScreenHeader = false
    ) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 40.dp)) {
            if (state.rows.isEmpty()) {
                item(key = "note") { CenterNote(stringResource(if (state.loading) R.string.beout_loading else R.string.beout_my_list_empty)) }
            }
            state.rows.forEachIndexed { i, row ->
                item(key = "row$i") {
                    BeoutRail(
                        title = row.title,
                        entries = row.entries,
                        ranked = false,
                        onOpen = { e -> e.movie?.let(onMovieClick) ?: e.series?.let(onSeriesClick) }
                    )
                }
            }
        }
    }
}
