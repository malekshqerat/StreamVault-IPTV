package com.streamvault.app.ui.screens.player

import androidx.lifecycle.viewModelScope
import com.streamvault.domain.model.Channel
import kotlinx.coroutines.launch

/**
 * beOUT 1.9: loads what is on now for the channels of the in-player list (at most [limit] of them, the ones
 * around the playing channel), so each row can show the programme and its progress.
 */
fun PlayerViewModel.loadChannelListNowPlaying(channels: List<Channel>, aroundChannelId: Long, limit: Int = 120) {
    val providerId = currentProviderId.takeIf { it > 0L } ?: return
    if (channels.isEmpty()) return
    val center = channels.indexOfFirst { it.id == aroundChannelId }.coerceAtLeast(0)
    val from = (center - limit / 2).coerceAtLeast(0)
    val window = channels.subList(from, (from + limit).coerceAtMost(channels.size))
    viewModelScope.launch {
        val now = System.currentTimeMillis()
        val map = runCatching {
            epgRepository.getResolvedProgramsForChannels(
                providerId = providerId,
                channelIds = window.map { it.id },
                startTime = now - 3 * 60 * 60 * 1000L,
                endTime = now + 60 * 60 * 1000L
            )
        }.getOrDefault(emptyMap())
        val nowPlaying = map.mapNotNull { (key, programs) ->
            programs.firstOrNull { it.startTime <= now && it.endTime > now }?.let { key to it }
        }.toMap()
        _channelListNowPlaying.value = _channelListNowPlaying.value + nowPlaying
    }
}
