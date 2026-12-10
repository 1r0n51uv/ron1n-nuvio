package com.nuvio.tv.livetv.branding

import com.nuvio.tv.R

/**
 * "Nuvio + IPTV" branding. The fork's own logo images sit next to Nuvio's (they don't replace
 * them), so Nuvio's artwork stays untouched and future Nuvio updates merge cleanly.
 */
object LiveTvBranding {
    const val APP_NAME = "ron1n tv" // ron1n-tv
    const val TAGLINE = "TV  ·  Film  ·  Serie  ·  Sport" // ron1n-tv

    /** The "Nuvio + IPTV" version of a theme's Nuvio wordmark. */
    @Suppress("UNUSED_PARAMETER")
    fun iptvWordmark(nuvioWordmark: Int): Int = R.drawable.ron1n_wordmark // ron1n-tv: il nostro logo

    private fun nuvioIptvWordmark(nuvioWordmark: Int): Int = when (nuvioWordmark) {
        R.drawable.app_logo_wordmark_gold -> R.drawable.livetv_wordmark_iptv_gold
        R.drawable.app_logo_wordmark_jade -> R.drawable.livetv_wordmark_iptv_jade
        R.drawable.app_logo_wordmark_rose_gold -> R.drawable.livetv_wordmark_iptv_rose_gold
        R.drawable.app_logo_wordmark_arctic_blue -> R.drawable.livetv_wordmark_iptv_arctic_blue
        R.drawable.app_logo_wordmark_graphite -> R.drawable.livetv_wordmark_iptv_graphite
        else -> R.drawable.livetv_wordmark_iptv
    }
}
