package com.streamvault.app.ui.screens.beout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.streamvault.app.R
import com.streamvault.app.beout.BeoutConfig
import com.streamvault.domain.model.Movie
import com.streamvault.domain.model.Series

/**
 * beOUT home: hero, "Pick for me", Top 10, platforms and the TMDB rows, shown at the top of Home
 * (in the slot upstream used for Stremio). Home's own rows (continue watching, channels, recent) follow it.
 * Returns true when something was drawn.
 */
@Composable
fun BeoutHomeShelf(
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
    onOpenTmdb: (type: String, id: Int) -> Unit,
    onOpenPlatform: (String) -> Unit,
    onPlayChannel: (com.streamvault.domain.model.Channel) -> Unit,
    viewModel: BeoutHomeViewModel = hiltViewModel()
): Boolean {
    val beout by viewModel.state.collectAsStateWithLifecycle()
    if (beout.hero.isEmpty() && beout.rows.isEmpty() && beout.platforms.isEmpty()) return false
    val openEntry: (BeoutEntry) -> Unit = { e ->
        when {
            e.movie != null -> onMovieClick(e.movie)
            e.series != null -> onSeriesClick(e.series)
            e.tmdb != null -> onOpenTmdb(e.tmdb.type, e.tmdb.id)
        }
    }
    Column(Modifier.fillMaxWidth()) {
        if (beout.hero.isNotEmpty()) BeoutHero(entries = beout.hero, onOpen = openEntry)
        val pickPool = (beout.hero + beout.rows.flatMap { it.entries }).filter { it.available }.distinctBy { it.key }
        if (pickPool.size >= 3 && BeoutConfig.pickForMe) {
            Row(Modifier.padding(start = 28.dp, top = 2.dp, bottom = 6.dp)) {
                BeoutPill(text = stringResource(R.string.beout_pick_for_me), main = false) {
                    val good = pickPool.filter { it.rating >= 6.5 }.ifEmpty { pickPool }
                    openEntry(good.random())
                }
            }
        }
        val first = listOf("top_country")
        val second = listOf("my_list", "new_week", "new_episodes")
        beout.rows.filter { it.id in first }.forEach { row ->
            BeoutRail(title = beoutRowTitle(row), entries = row.entries, ranked = row.ranked, onOpen = openEntry)
        }
        if (beout.platforms.isNotEmpty() && BeoutConfig.platformsEnabled) {
            BeoutPlatformsRail(tiles = beout.platforms, onOpen = { tile -> onOpenPlatform(tile.platform.id) })
        }
        // beOUT: today's matches (same source as the Sports page)
        BeoutTodayMatchesRail(onPlayChannel = onPlayChannel)
        beout.rows.filter { it.id in second }.forEach { row ->
            BeoutRail(title = beoutRowTitle(row), entries = row.entries, ranked = row.ranked, onOpen = openEntry)
        }
        beout.rows.filter { it.id !in first && it.id !in second }.forEach { row ->
            BeoutRail(title = beoutRowTitle(row), entries = row.entries, ranked = row.ranked, onOpen = openEntry)
        }
    }
    return true
}
