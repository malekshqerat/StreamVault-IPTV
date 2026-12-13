package com.streamvault.app.tmdb

/**
 * beOUT Streams: title clean-up for display and for matching with TMDB (no Android imports, covered by JVM tests).
 *
 * Providers prefix titles with a language or country tag ("IR - I'm Game (2026)", "|AR| Movie", "EN: Show").
 * The tag is hidden on screen and ignored when titles are compared.
 */
object TitleText {
    /**
     * A leading tag: a short code in |bars| or [brackets] ("|AR|", "[4K]"), 2 to 4 capitals before " - ", "|" or "•"
     * ("IR - "), or 2 capitals before ":" ("EN: "). Normal titles such as "Thor: Ragnarok" or "CSI: Miami" are kept.
     */
    private val PREFIX = Regex("""^\s*(?:[|\[]\s*[A-Za-z0-9+]{2,6}\s*[|\]]\s*[-:|•]?\s*|[A-Z]{2,4}\s*(?:-|\||•)\s+|[A-Z]{2}\s*:\s+)""")

    /**
     * A chain of provider codes joined by "-" or "|" before " - " ("4K-FR-HDR - ", "AR-TR-S - ", "EN|4K - ").
     * Each code is 1 to 5 capitals or digits and at least one code has two characters, so "X-Men" is kept.
     */
    private val CHAIN = Regex("""^\s*(?=[A-Z0-9+]*[A-Z0-9+]{2})[A-Z0-9+]{1,5}(?:[-|][A-Z0-9+]{1,5})+\s+[-|•]\s+""")

    private val YEAR_SUFFIX = Regex("""\s*[(\[]\s*((?:19|20)\d{2})\s*[)\]]\s*$""")
    private val TRAILING_YEAR = Regex("""\s+((?:19|20)\d{2})\s*$""")

    /** The title as shown on screen: without the provider's tag. Never returns an empty string. */
    fun display(name: String): String {
        var stripped = name
        // providers may stack tags ("|AR| 4K-HDR - Title"), so strip up to three
        repeat(3) {
            val next = CHAIN.replaceFirst(PREFIX.replaceFirst(stripped, ""), "")
            if (next == stripped) return@repeat
            stripped = next
        }
        stripped = stripped.trim()
        return stripped.ifEmpty { name.trim() }
    }

    /** The title for big headings: without the tag and without a "(2024)" year anywhere (the year is shown apart). */
    fun clean(name: String): String {
        val t = display(name).replace(Regex("""\s*[(\[]\s*(?:19|20)\d{2}\s*[)\]]"""), " ").replace(Regex("""\s+"""), " ").trim()
        return t.ifEmpty { display(name) }
    }

    /** The year written in the title ("Movie (2021)" → 2021), or null. */
    fun yearOf(name: String): Int? =
        (YEAR_SUFFIX.find(name) ?: TRAILING_YEAR.find(name))?.groupValues?.get(1)?.toIntOrNull()

    /** The title without tag and year, for searching TMDB. */
    fun searchTitle(name: String): String {
        var t = display(name)
        t = YEAR_SUFFIX.replace(t, "")
        t = TRAILING_YEAR.replace(t, "")
        return t.trim().ifEmpty { display(name) }
    }

    /** Comparable key: lower case, letters and digits only (Arabic letters kept), "&" as "and". */
    fun key(name: String): String =
        searchTitle(name)
            .lowercase()
            .replace("&", " and ")
            .replace(Regex("""[^\p{L}\p{Nd}]+"""), " ")
            .trim()
            .replace(Regex("""\s+"""), " ")

    /** Whether a library title and a TMDB title are the same work (same key; same year when both are known). */
    fun same(libraryName: String, libraryYear: Int?, tmdbTitle: String, tmdbYear: Int?): Boolean {
        if (key(libraryName) != key(tmdbTitle)) return false
        if (libraryYear == null || tmdbYear == null) return true
        return kotlin.math.abs(libraryYear - tmdbYear) <= 1
    }

    private const val SUPER_FROM = "\u2070\u00B9\u00B2\u00B3\u2074\u2075\u2076\u2077\u2078\u2079\u1D2C\u1D2E\u1D30\u1D31\u1D33\u1D34\u1D35\u1D36\u1D37\u1D38\u1D39\u1D3A\u1D3C\u1D3E\u1D3F\u1D40\u1D41\u2C7D\u1D42\u1D43\u1D47\u1D48\u1D49\u1D4D\u02B0\u2071\u02B2\u1D4F\u02E1\u1D50\u207F\u1D52\u1D56\u02B3\u02E2\u1D57\u1D58\u1D5B\u02B7\u02E3\u02B8\u1DBB"
    private const val SUPER_TO = "0123456789ABDEGHIJKLMNOPRTUVWabdeghijklmnoprstuvwxyz"

    /**
     * A group or row name for display: small raised letters become normal ("⁴ᴷ" → "4K"), and a leading country
     * code keeps its place with a dot ("AR| BEIN SPORTS" → "AR · BEIN SPORTS"), so groups of different countries
     * stay apart.
     */
    fun group(name: String): String {
        val sb = StringBuilder(name.length)
        var lastWasSuper = false
        for (ch in name) {
            val i = SUPER_FROM.indexOf(ch)
            if (i >= 0) {
                if (!lastWasSuper && sb.isNotEmpty() && sb.last() != ' ') sb.append(' ')
                sb.append(SUPER_TO[i])
                lastWasSuper = true
            } else {
                if (lastWasSuper && ch != ' ') sb.append(' ')
                sb.append(ch)
                lastWasSuper = false
            }
        }
        val t = sb.toString()
            .replace(Regex("""^\s*([A-Za-z]{2,3})\s*[|:]\s*"""), "$1 · ")
            .replace(Regex("""^\s*([A-Z]{2,3})\s+-\s+"""), "$1 · ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return t.ifEmpty { name.trim() }
    }

    /** A series episode title split for the player: clean show name, season and episode numbers. */
    data class EpisodeTitle(val name: String, val season: Int?, val episode: Int?)

    fun episode(raw: String): EpisodeTitle {
        val m = Regex("""\bS(\d{1,2})\s*E(\d{1,3})\b""", RegexOption.IGNORE_CASE).find(raw)
        val base = if (m != null && m.range.first > 0) raw.substring(0, m.range.first) else raw
        var name = clean(base)
            .replace(Regex("""\(\s*[A-Za-z]{2,3}\s*\)"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .trimEnd('-', '\u2013', '|', ':', '\u00B7', ' ')
            .trim()
        if (name.isBlank()) name = display(raw)
        return EpisodeTitle(name, m?.groupValues?.get(1)?.toIntOrNull(), m?.groupValues?.get(2)?.toIntOrNull())
    }
}
