package app.qurancommunity.core.quran.font

import app.qurancommunity.core.model.MushafStyle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest

/**
 * The reader's chosen [MushafStyle] and the page fonts of both editions (ADR 0023). Only the chosen edition downloads;
 * once it is complete, the other edition's pages are removed to free the space. The choice is kept beside the fonts,
 * so the background download (WorkManager, iOS) reads it without the app's settings.
 */
class MushafFontEditions internal constructor(
    private val stores: Map<MushafEdition, PageFontStore>,
    fetcher: FontFetcher,
    private val choice: FontFiles,
) {
    private val downloaders = stores.mapValues { (_, store) ->
        PageFontDownloader(store, fetcher, names = store(MushafEdition.V2))
    }

    private val chosen = MutableStateFlow(readStyle())

    val style: StateFlow<MushafStyle> = chosen.asStateFlow()

    val edition: MushafEdition get() = MushafEdition.of(chosen.value)

    fun store(edition: MushafEdition): PageFontStore = stores.getValue(edition)

    /** The chosen edition's download progress, following the choice. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val progress: Flow<FontProgress> = chosen.flatMapLatest { downloaders.getValue(MushafEdition.of(it)).progress }

    fun select(style: MushafStyle) {
        choice.write(STYLE_FILE, style.name.encodeToByteArray())
        chosen.value = style
    }

    /** A page the reader opens goes to the front of the chosen edition's download. */
    fun focusOn(page: Int) = downloaders.getValue(edition).focusOn(page)

    /** Downloads the chosen edition's missing pages; when it is complete, the other edition is removed. */
    suspend fun downloadChosen(): DownloadOutcome {
        val downloading = edition
        val outcome = downloaders.getValue(downloading).downloadAll()
        if (outcome == DownloadOutcome.Complete && downloading == edition) {
            stores.filterKeys { it != downloading }.values.forEach { it.deleteAll() }
        }
        return outcome
    }

    private fun readStyle(): MushafStyle = choice.read(STYLE_FILE)?.decodeToString()
        ?.let { saved -> MushafStyle.entries.firstOrNull { it.name == saved } }
        ?: MushafStyle.Printed

    private companion object {
        const val STYLE_FILE = "style"
    }
}
