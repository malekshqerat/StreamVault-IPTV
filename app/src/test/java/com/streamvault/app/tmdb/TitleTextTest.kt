package com.streamvault.app.tmdb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TitleTextTest {
    @Test
    fun display_removesProviderTags() {
        assertEquals("I'm Game (2026)", TitleText.display("IR - I'm Game (2026)"))
        assertEquals("Zanox (2022)", TitleText.display("GR - Zanox (2022)"))
        assertEquals("The Movie", TitleText.display("|AR| The Movie"))
        assertEquals("Show", TitleText.display("EN: Show"))
        assertEquals("Film", TitleText.display("[4K] Film"))
    }

    @Test
    fun display_removesStackedProviderCodes() {
        assertEquals("Le Comte de Monte-Cristo (2024)", TitleText.display("4K-FR-HDR - Le Comte de Monte-Cristo (2024)"))
        assertEquals("Title", TitleText.display("|AR| 4K-HDR - Title"))
        assertEquals("Dune", TitleText.display("EN|4K - Dune"))
        assertEquals("X-Men - Days", TitleText.display("X-Men - Days"))
        assertEquals("U-571 - extended", TitleText.display("U-571 - extended"))
    }

    @Test
    fun clean_removesYearAnywhere() {
        assertEquals("A.B.İ. اخي", TitleText.clean("AR-TR-S - A.B.İ. (2026) اخي"))
        assertEquals("Le Comte de Monte-Cristo", TitleText.clean("4K-FR-HDR - Le Comte de Monte-Cristo (2024)"))
        assertEquals("1917", TitleText.clean("1917"))
    }

    @Test
    fun group_turnsRaisedLettersNormalAndKeepsTheCountry() {
        assertEquals("AR · BEIN SPORTS NM ⚽", TitleText.group("AR| BEIN SPORTS ᴺᴹ ⚽"))
        assertEquals("AR · FOOTBALL 8K PPV ⚽", TitleText.group("AR| FOOTBALL ⁸ᴷ ᴾᴾⱽ⚽"))
        assertEquals("IR · PERSIAN SUB/DUB", TitleText.group("IR - PERSIAN SUB/DUB"))
        assertEquals("TOP MOVIES 4K 3840P DOLBy AUDIO", TitleText.group("TOP MOVIES ⁴ᴷ ³⁸⁴⁰ᴾ DOLBy AUDIO"))
        assertEquals("Action", TitleText.group("Action"))
    }

    @Test
    fun episode_splitsShowSeasonAndEpisode() {
        val e = TitleText.episode("ES - Maxton Hall Un mundo entre nosotros (DE) - S01E01 - Episodio 1 - S1E1")
        assertEquals("Maxton Hall Un mundo entre nosotros", e.name)
        assertEquals(1, e.season)
        assertEquals(1, e.episode)
        assertEquals(null, TitleText.episode("Dune Part Two").season)
    }

    @Test
    fun display_keepsNormalTitles() {
        assertEquals("Spider-Man: No Way Home", TitleText.display("Spider-Man: No Way Home"))
        assertEquals("Up", TitleText.display("Up"))
        assertEquals("1917", TitleText.display("1917"))
        assertEquals("Mission: Impossible", TitleText.display("Mission: Impossible"))
        assertEquals("Thor: Ragnarok", TitleText.display("Thor: Ragnarok"))
        assertEquals("CSI: Miami", TitleText.display("CSI: Miami"))
        assertEquals("Mad Max: Fury Road", TitleText.display("Mad Max: Fury Road"))
    }

    @Test
    fun display_neverEmpty() {
        assertEquals("AR -", TitleText.display("AR -"))
    }

    @Test
    fun yearAndSearchTitle() {
        assertEquals(2026, TitleText.yearOf("IR - I'm Game (2026)"))
        assertEquals(2019, TitleText.yearOf("6 Underground 2019"))
        assertNull(TitleText.yearOf("Up"))
        assertEquals("I'm Game", TitleText.searchTitle("IR - I'm Game (2026)"))
    }

    @Test
    fun same_comparesKeyAndYear() {
        assertTrue(TitleText.same("EN - Fast & Furious (2001)", 2001, "Fast and Furious", 2001))
        assertTrue(TitleText.same("Dune", null, "Dune", 2021))
        assertFalse(TitleText.same("Dune (1984)", 1984, "Dune", 2021))
        assertFalse(TitleText.same("Dune", 2021, "Dune: Part Two", 2024))
    }
}
