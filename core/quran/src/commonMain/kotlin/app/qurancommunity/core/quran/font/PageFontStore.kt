package app.qurancommunity.core.quran.font

import app.qurancommunity.core.common.AppError
import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.model.MushafPage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/** Each edition's [FontFiles], in its own folder ([MushafEdition.directory]). */
internal fun interface FontFilesFor {
    fun files(edition: MushafEdition): FontFiles
}

/** Where one edition's page fonts live on the device: app storage that is never backed up (ADR 0016). */
internal interface FontFiles {
    fun read(name: String): ByteArray?
    fun exists(name: String): Boolean

    /** Writes [bytes] to [name] whole or not at all (a temporary file, then a rename). */
    fun write(name: String, bytes: ByteArray)

    fun delete(name: String)
}

/**
 * One edition's downloaded QPC page fonts (ADR 0013, 0016, 0023). A file is kept only if it is an intact font (WOFF for
 * V2, TTF for V4) and maps every glyph code its page's words use; anything else is refused, so the Mushaf never draws
 * from a damaged font.
 */
class PageFontStore internal constructor(
    private val files: FontFiles,
    val edition: MushafEdition = MushafEdition.V2,
    private val requiredGlyphs: suspend (page: Int) -> Set<Int>,
) {
    private val savedPages = MutableSharedFlow<Int>(extraBufferCapacity = SAVED_BUFFER)

    /** Pages as they are saved, so a page on screen can switch to its exact font at once. */
    val saved: SharedFlow<Int> = savedPages.asSharedFlow()

    private val surahNamesState = MutableStateFlow(files.exists(SURAH_NAMES))

    /** Whether the surah-name font is on the device; turns true the moment it is saved. */
    val surahNamesSaved: StateFlow<Boolean> = surahNamesState.asStateFlow()

    /** Checks the surah-name font (an intact WOFF that maps «سورة» and all 114 names) and keeps it. */
    fun saveSurahNames(woff: ByteArray): AppResult<Unit> = try {
        verify(woff, SURAH_NAME_CODES)
        files.write(SURAH_NAMES, woff)
        surahNamesState.value = true
        AppResult.Success(Unit)
    } catch (e: InvalidFontException) {
        AppResult.Failure(AppError.Validation("surah names: ${e.message}"))
    }

    fun hasSurahNames(): Boolean = files.exists(SURAH_NAMES)

    /** The surah-name font's WOFF bytes, or null when not downloaded. */
    fun readSurahNames(): ByteArray? = files.read(SURAH_NAMES)

    fun deleteSurahNames() {
        files.delete(SURAH_NAMES)
        surahNamesState.value = false
    }

    /** Checks [font] for [page] and keeps it, or says why it was refused. */
    suspend fun save(page: Int, font: ByteArray): AppResult<Unit> {
        requirePage(page)
        return try {
            verify(decode(font), requiredGlyphs(page))
            files.write(name(page), font)
            savedPages.tryEmit(page)
            AppResult.Success(Unit)
        } catch (e: InvalidFontException) {
            AppResult.Failure(AppError.Validation("page $page: ${e.message}"))
        }
    }

    fun has(page: Int): Boolean = files.exists(name(page))

    /** The page's stored bytes (WOFF for V2, TTF for V4), or null when not downloaded. */
    fun read(page: Int): ByteArray? = files.read(name(page))

    /** The page's stored font decoded, or null when not downloaded or damaged since (then it is deleted). */
    fun decoded(page: Int): Sfnt? = read(page)?.let { bytes ->
        runCatching { decode(bytes) }.getOrElse {
            delete(page)
            null
        }
    }

    fun delete(page: Int) = files.delete(name(page))

    /** Removes every page of this edition (the reader moved to the other one, and it is complete). */
    fun deleteAll() = present().forEach(::delete)

    private fun decode(font: ByteArray): Sfnt =
        if (edition == MushafEdition.V2) Woff.decode(font) else Woff.parseTtf(font)

    private fun name(page: Int) = edition.fileName(page)

    /** The pages already on the device. */
    fun present(): Set<Int> = (1..MushafPage.COUNT).filterTo(HashSet()) { has(it) }

    internal companion object {
        const val SAVED_BUFFER = 64
        const val SURAH_NAMES = "sura_names.woff"

        /** «سورة» (U+E000) and each surah's name, keyed by its number read as hex digits (U+E001..U+E114). */
        val SURAH_NAME_CODES: Set<Int> =
            (0..SURAH_COUNT).mapTo(HashSet()) { SURAH_WORD_CODE + it.toString().toInt(HEX) }
        private const val SURAH_COUNT = 114
        private const val SURAH_WORD_CODE = 0xE000
        private const val HEX = 16

        fun requirePage(page: Int) = require(page in 1..MushafPage.COUNT) { "Page $page is not 1..${MushafPage.COUNT}" }

        /** Decodes [woff] (every table and checksum) and checks its character map covers [glyphs]. */
        fun verify(woff: ByteArray, glyphs: Set<Int>): Sfnt = verify(Woff.decode(woff), glyphs)

        /** Checks [font]'s character map covers [glyphs]. */
        fun verify(font: Sfnt, glyphs: Set<Int>): Sfnt {
            val cmap = font.tables["cmap"] ?: throw InvalidFontException("no character map")
            val missing = Cmap.missing(cmap, glyphs)
            if (missing.isNotEmpty()) {
                throw InvalidFontException("no glyph for ${missing.size} of the page's codes")
            }
            return font
        }
    }
}
