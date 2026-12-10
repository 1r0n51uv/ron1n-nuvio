package com.nuvio.tv.livetv.calendar

import android.content.Context

/**
 * ron1n-tv: OK su una scheda del Calendario in Home (In arrivo) che passa in TV: con un solo
 * canale che la trasmette adesso si apre quel canale; altrimenti la ricerca della TV col titolo,
 * cioè l'elenco dei canali che la trasmettono.
 */
object RonCalendarClick {
    sealed interface Result {
        data object Played : Result
        data class Search(val title: String) : Result
    }

    /** Null quando la scheda non ha messe in onda in TV: allora si cercano le fonti come sempre. */
    fun open(context: Context, contentId: String, videoId: String?): Result? {
        val ep = runCatching {
            dagger.hilt.android.EntryPointAccessors.fromApplication(context.applicationContext, CalendarEntryPoint::class.java)
        }.getOrNull() ?: return null
        val repo = ep.liveCalendarRepository()
        val entry = repo.state.value.entries.firstOrNull { it.contentId == contentId && (videoId == null || it.videoId == videoId) }
            ?: repo.state.value.entries.firstOrNull { it.contentId == contentId && it.guide != null }
            ?: return null
        val hits = repo.channelsOf(entry)
        if (hits.isEmpty()) return null
        val now = System.currentTimeMillis()
        val onNow = hits.filter { now in it.startMs until it.stopMs }
        if (onNow.size == 1) {
            val ch = repo.channelOf(onNow.first()) ?: return Result.Search(entry.title)
            ep.liveTvPlayback().play(ch)
            CalendarNav.openLiveTv()
            return Result.Played
        }
        return Result.Search(entry.title)
    }
}
