package app.qurancommunity.core.quran.font

import app.qurancommunity.core.model.MushafStyle
import app.qurancommunity.core.testing.runAppTest
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AndroidPageFontCacheTest {

    private val dir = Files.createTempDirectory("fonts").toFile()
    private val woff = TestFonts.woff(TestFonts.tables(listOf(0xFC41)))
    private val editions = testEditions(
        FakeFontFetcher(woff),
        files = MushafEdition.entries.associateWith { AndroidFontFiles(dir.resolve("store/${it.directory}")) },
    )
    private val store = editions.store(MushafEdition.V2)

    @Test
    fun a_stored_page_becomes_a_ttf_and_the_cache_keeps_the_newest() = runAppTest {
        val cache = AndroidPageFontCache(editions, dir.resolve("ttf"), keep = 3)
        assertNull(cache.ttf(1)) // not downloaded: the fallback is drawn
        for (page in 1..5) store.save(page, woff)
        for (page in 1..5) {
            val ttf = cache.ttf(page)!!
            assertContentEquals(Woff.decode(woff).bytes, ttf.readBytes())
            ttf.setLastModified(page * 1_000L)
        }
        assertEquals(3, dir.resolve("ttf").listFiles()!!.count { it.name.endsWith(".ttf") })
    }

    @Test
    fun a_cached_page_whose_edition_was_removed_is_not_used() = runAppTest {
        store.save(4, woff)
        val cache = AndroidPageFontCache(editions, dir.resolve("gone"))
        assertNotNull(cache.ttf(4))
        store.deleteAll() // the other style was completed: this edition goes
        assertNull(cache.ttf(4), "the cached file is not drawn once its page is gone")
    }

    @Test
    fun a_font_damaged_in_storage_is_dropped_so_it_downloads_again() = runAppTest {
        store.save(7, woff)
        dir.resolve("store/qpc-v2/p7.woff").writeBytes(woff.copyOf(woff.size - 8))
        assertNull(AndroidPageFontCache(editions, dir.resolve("ttf")).ttf(7))
        assertFalse(store.has(7))
    }

    @Test
    fun v4_keeps_its_colour_tables_only_for_tajweed_where_colour_is_drawn() = runAppTest {
        val coloured = TestFonts.tables(listOf(0xFC41)) + mapOf("COLR" to ByteArray(4), "CPAL" to ByteArray(4))
        val sorted = coloured.entries.sortedBy { it.key }.associate { it.toPair() }
        editions.store(MushafEdition.V4).save(3, TestFonts.ttf(sorted))
        fun tags(file: java.io.File) = Woff.parseTtf(file.readBytes()).tables.keys
        val colour = AndroidPageFontCache(editions, dir.resolve("c"), drawsColour = true)
        assertTrue("COLR" in tags(colour.ttf(3, MushafStyle.Tajweed)!!))
        assertFalse("COLR" in tags(colour.ttf(3, MushafStyle.Fine)!!))
        val old = AndroidPageFontCache(editions, dir.resolve("o"), drawsColour = false)
        assertFalse("COLR" in tags(old.ttf(3, MushafStyle.Tajweed)!!), "before Android 13, one colour")
        assertNull(colour.ttf(3, MushafStyle.Printed), "V2's page 3 is not downloaded")
    }
}
