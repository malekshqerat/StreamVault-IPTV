package com.streamvault.app.tmdb

import androidx.annotation.DrawableRes
import com.streamvault.app.R
import java.util.Locale

/**
 * beOUT Streams: streaming platforms, the same list and name matching as the beouts.com web player (lib/platforms.ts).
 * A platform owns the subscription's movie and series groups whose names match it.
 */
data class StreamPlatform(
    val id: String,
    val en: String,
    val ar: String,
    val match: Regex,
    @DrawableRes val logo: Int?
) {
    fun displayName(): String = if (Locale.getDefault().language == "ar") ar else en
}

object PlatformCatalog {
    private fun rx(p: String) = Regex(p, RegexOption.IGNORE_CASE)

    val ALL: List<StreamPlatform> = listOf(
        StreamPlatform("netflix", "Netflix", "نتفليكس", rx("netflix|نتفليكس|نتفلكس|نيتفلكس"), R.drawable.platform_netflix),
        StreamPlatform("prime", "Prime Video", "برايم فيديو", rx("amazon|prime ?video|\\bprime\\b|أمازون|امازون|برايم"), R.drawable.platform_prime),
        StreamPlatform("apple", "Apple TV+", "آبل تي في+", rx("apple ?tv|\\bapple\\b|آبل|ابل تي"), R.drawable.platform_apple),
        StreamPlatform("disney", "Disney+", "ديزني+", rx("disney|ديزني"), R.drawable.platform_disney),
        StreamPlatform("hbo", "HBO Max", "إتش بي أو", rx("\\bhbo\\b|hbo ?max|اتش بي او|إتش بي أو"), R.drawable.platform_hbo),
        StreamPlatform("osn", "OSN+", "أو إس إن+", rx("\\bosn\\b|او اس ان|أو إس إن"), R.drawable.platform_osn),
        StreamPlatform("shahid", "Shahid", "شاهد", rx("shahid|(^|[^\\u0600-\\u06FF])شاهد([^\\u0600-\\u06FF]|$)"), R.drawable.platform_shahid),
        StreamPlatform("bein", "beIN", "بي إن", rx("\\bbein\\b|be ?in ?(sport|movies|drama|series|box|gourmet|4k)|بي ?إن|بي ان"), R.drawable.platform_bein),
        StreamPlatform("watchit", "WATCH IT", "واتش إت", rx("watch ?it\\b|واتش ات|واتش إت|ووتش ات"), R.drawable.platform_watchit),
        StreamPlatform("starz", "STARZ", "ستارز", rx("starz|ستارز"), R.drawable.platform_starz),
        StreamPlatform("paramount", "Paramount+", "باراماونت+", rx("paramount|باراماونت"), R.drawable.platform_paramount),
        StreamPlatform("hulu", "Hulu", "هولو", rx("\\bhulu\\b|هولو"), R.drawable.platform_hulu),
        StreamPlatform("peacock", "Peacock", "بيكوك", rx("peacock|بيكوك"), R.drawable.platform_peacock),
        StreamPlatform("crunchyroll", "Crunchyroll", "كرانشي رول", rx("crunchy ?roll|كرانشي"), R.drawable.platform_crunchyroll),
        StreamPlatform("yango", "Yango Play", "يانغو بلاي", rx("yango|يانغو|يانجو"), R.drawable.platform_yango),
        StreamPlatform("tod", "TOD", "تود", rx("\\btod\\b"), R.drawable.platform_tod),
        StreamPlatform("stc", "stc tv", "stc tv", rx("stc ?tv|jawwy|جوي تي في"), R.drawable.platform_stc)
    )

    fun byId(id: String): StreamPlatform? = ALL.firstOrNull { it.id == id }

    /** Whether a group name belongs to the platform. */
    fun matches(platform: StreamPlatform, groupName: String): Boolean = platform.match.containsMatchIn(groupName)
}
