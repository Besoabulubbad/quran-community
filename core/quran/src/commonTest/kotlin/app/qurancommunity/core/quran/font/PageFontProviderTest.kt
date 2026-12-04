package app.qurancommunity.core.quran.font

import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.MushafStyle
import app.qurancommunity.core.model.PageFont
import app.qurancommunity.core.model.QuranWord
import app.qurancommunity.core.model.drawnWith
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PageFontProviderTest {

    private val woff = TestFonts.woff(TestFonts.tables(listOf(0xFC41)))
    private val fetcher = FakeFontFetcher(woff)
    private val files: Map<MushafEdition, FontFiles> = MushafEdition.entries.associateWith { MemoryFontFiles() }
    private val editions = testEditions(fetcher, files)
    private val store = editions.store(MushafEdition.V2)
    private val provider = StorePageFontProvider(editions) { page, style ->
        val stored = editions.store(MushafEdition.of(style)).has(page)
        if (stored) PageFont.Exact(page, "p$page.ttf", style = style) else null
    }

    @Test
    fun a_page_on_the_device_is_drawn_exactly_at_once() = runTest {
        store.save(7, woff)
        val fonts = provider.font(7).take(1).toList() // it keeps following the chosen style
        assertEquals(1, fonts.size)
        assertEquals("p7.ttf", assertIs<PageFont.Exact>(fonts.single()).file)
    }

    @Test
    fun a_missing_page_draws_the_fallback_then_switches_when_it_arrives() = runTest {
        val fonts = async { provider.font(12).take(2).toList() }
        runCurrent()
        store.save(11, woff) // another page: no switch
        store.save(12, woff)
        val seen = fonts.await()
        assertEquals(PageFont.Fallback, seen[0])
        assertEquals(12, assertIs<PageFont.Exact>(seen[1]).page)
    }

    @Test
    fun asking_for_a_page_moves_it_to_the_front_of_the_download() = runTest {
        val fonts = async { provider.font(300).take(2).toList() }
        runCurrent()
        editions.downloadChosen()
        assertEquals(300, fetcher.asked.first())
        assertIs<PageFont.Exact>(fonts.await()[1])
    }

    @Test
    fun choosing_v4_keeps_drawing_v2_until_v4_arrives_and_v2_goes_once_v4_is_complete() = runTest {
        store.save(5, woff)
        val fonts = async { provider.font(5).take(3).toList() }
        runCurrent()
        editions.select(MushafStyle.Fine)
        runCurrent() // the page now waits for V4, drawn in V2 meanwhile
        editions.store(MushafEdition.V4).save(5, TestFonts.ttf(TestFonts.tables(listOf(0xFC41))))
        val seen = fonts.await().map { assertIs<PageFont.Exact>(it).style }
        assertEquals(listOf(MushafStyle.Printed, MushafStyle.Printed, MushafStyle.Fine), seen)

        assertEquals(DownloadOutcome.Complete, editions.downloadChosen())
        assertTrue(store.present().isEmpty(), "V2's pages are removed once V4 is complete")
        assertEquals(MushafStyle.Fine, testEditions(fetcher, files).style.value, "the choice is kept")
    }

    @Test
    fun a_word_is_drawn_from_its_glyph_or_its_text() {
        val word = QuranWord(1, AyahKey(1, 1), 1, glyph = "G", text = "T", isAyahEnd = false)
        assertEquals("G", word.drawnWith(PageFont.Exact(1, file = "p1.ttf")))
        assertEquals("T", word.drawnWith(PageFont.Fallback))
    }
}
