package app.qurancommunity.core.quran.font

import app.qurancommunity.core.model.MushafStyle
import app.qurancommunity.core.model.PageFont
import app.qurancommunity.core.model.SurahNameFont
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onSubscription

/** The font each Mushaf page is drawn with, switching from the fallback to the exact page as soon as it arrives. */
interface PageFontProvider {
    /**
     * [PageFont.Exact] if the page's font is on the device; otherwise [PageFont.Fallback] first, then
     * [PageFont.Exact] the moment the page is saved. Asking for a page moves it to the front of the download.
     */
    fun font(page: Int): Flow<PageFont>
}

/** The surah-name calligraphy font: null until it is on the device, then the font, the moment it is saved. */
interface SurahNameFontProvider {
    fun font(): Flow<SurahNameFont?>
}

/** [ready] returns the platform's ready-to-draw font when it is stored, or null. */
internal class StoreSurahNameFontProvider(
    private val store: PageFontStore,
    private val ready: suspend () -> SurahNameFont?,
) : SurahNameFontProvider {
    override fun font(): Flow<SurahNameFont?> = flow {
        val now = ready()
        emit(now)
        if (now == null) {
            store.surahNamesSaved.first { it }
            ready()?.let { emit(it) }
        }
    }
}

/**
 * [exact] returns the platform's ready-to-draw font for a page stored in a style's edition, or null when it is not on
 * the device. The page follows the chosen style; while its edition downloads, a page the other edition already has is
 * drawn in that one rather than the fallback.
 */
internal class StorePageFontProvider(
    private val editions: MushafFontEditions,
    private val exact: suspend (page: Int, style: MushafStyle) -> PageFont.Exact?,
) : PageFontProvider {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun font(page: Int): Flow<PageFont> = editions.style.flatMapLatest { style -> font(page, style) }

    private fun font(page: Int, style: MushafStyle): Flow<PageFont> = flow {
        PageFontStore.requirePage(page)
        editions.focusOn(page)
        val ready = exact(page, style)
        if (ready != null) {
            emit(ready)
        } else {
            emit(meanwhile(page, style) ?: PageFont.Fallback)
            val store = editions.store(MushafEdition.of(style))
            // Subscribe first, then check again, so a page saved in between is not missed.
            store.saved
                .onSubscription { if (store.has(page)) emit(page) }
                .filter { it == page }
                .first()
            exact(page, style)?.let { emit(it) }
        }
    }

    /** The page in the other edition, if it is still on the device. */
    private suspend fun meanwhile(page: Int, style: MushafStyle): PageFont.Exact? {
        val other = if (MushafEdition.of(style) == MushafEdition.V2) MushafStyle.Fine else MushafStyle.Printed
        return if (editions.store(MushafEdition.of(other)).has(page)) exact(page, other) else null
    }
}
