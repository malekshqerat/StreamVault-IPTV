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
}
