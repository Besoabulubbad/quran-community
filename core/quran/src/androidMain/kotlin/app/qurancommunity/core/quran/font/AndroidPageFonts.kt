package app.qurancommunity.core.quran.font

import android.content.Context
import android.os.Build
import app.qurancommunity.core.model.MushafStyle
import java.io.File

/** Page fonts in `noBackupFilesDir/mushaf/<edition>`: rebuilt by download, so never in a backup. */
internal class AndroidFontFiles(private val directory: File) : FontFiles {

    constructor(context: Context, edition: String) : this(File(context.noBackupFilesDir, "mushaf/$edition"))

    override fun read(name: String): ByteArray? = File(directory, name).takeIf { it.isFile }?.readBytes()

    override fun exists(name: String): Boolean = File(directory, name).isFile

    override fun write(name: String, bytes: ByteArray) {
        directory.mkdirs()
        val partial = File(directory, "$name.partial")
        partial.writeBytes(bytes)
        if (!partial.renameTo(File(directory, name))) {
            partial.delete()
            error("Could not store $name")
        }
    }

    override fun delete(name: String) {
        File(directory, name).delete()
    }
}

/**
 * Android draws only TTF/OTF, so a page's WOFF is inflated to a TTF the first time the page is drawn and kept in a
 * small cache of recent pages (ADR 0016). The cache is rebuilt from the stored WOFF if the system clears it.
 */
class AndroidPageFontCache internal constructor(
    private val editions: MushafFontEditions,
    private val directory: File,
    private val keep: Int = DEFAULT_KEEP,
    /** Android draws COLRv1 colour fonts from Android 13; before that, tajweed draws in one colour. */
    private val drawsColour: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
) {
    constructor(context: Context, editions: MushafFontEditions) : this(editions, File(context.cacheDir, DIRECTORY)) {
        // Fonts cached before hinting was dropped draw some glyphs mangled: rebuild them.
        // Earlier caches: hinted, then still with the hinting's per-size widths ('hdmx').
        OLD_DIRECTORIES.forEach { File(context.cacheDir, it).deleteRecursively() }
    }

    /** The page's TTF file in [style], or null when that edition's page is not downloaded. */
    @Synchronized
    fun ttf(page: Int, style: MushafStyle = MushafStyle.Printed, dark: Boolean = false): File? {
        PageFontStore.requirePage(page)
        val edition = MushafEdition.of(style)
        val colour = style == MushafStyle.Tajweed && drawsColour
        val file = File(directory, "${prefix(edition, colour, dark)}p$page.ttf")
        // A cached file outlives its edition's pages when that edition is removed (another style was completed): it
        // is used only while the edition still holds the page, so a page never stays on a stale or partial font.
        if (file.isFile && !editions.store(edition).has(page)) file.delete()
        if (file.isFile) {
            file.setLastModified(System.currentTimeMillis())
            return file
        }
        val font = editions.store(edition).decoded(page) ?: return null
        // No hinting (FreeType mangles some QPC glyphs with it); no colour tables unless tajweed is drawn in colour.
        val drop = if (edition == MushafEdition.V4 && !colour) Woff.HINTING + Woff.COLOUR else Woff.HINTING
        directory.mkdirs()
        val partial = File(directory, "${file.name}.partial")
        val palette = if (colour && dark) Woff.DARK_PALETTE else Woff.LIGHT_PALETTE
        partial.writeBytes(Woff.without(font, drop, palette))
        partial.renameTo(file)
        prune()
        return file
    }

    /** The surah-name font as a TTF (kept beside the page cache, never pruned), or null when not downloaded. */
    @Synchronized
    fun surahNamesTtf(): File? {
        val file = File(directory, SURAH_NAMES_TTF)
        if (file.isFile) return file
        val store = editions.store(MushafEdition.V2)
        val font = store.readSurahNames()?.let { woff ->
            runCatching { Woff.decode(woff) }.getOrElse {
                store.deleteSurahNames()
                null
            }
        } ?: return null
        directory.mkdirs()
        val partial = File(directory, "$SURAH_NAMES_TTF.partial")
        partial.writeBytes(Woff.unhinted(font))
        partial.renameTo(file)
        return file
    }

    /** One cache file per drawing: V2; V4 in one colour; V4 tajweed in colour, light or dark. */
    private fun prefix(edition: MushafEdition, colour: Boolean, dark: Boolean) = when {
        edition == MushafEdition.V2 -> ""
        colour && dark -> "v4cd-"
        colour -> "v4c-"
        else -> "v4-"
    }

    private fun prune() {
        directory.listFiles { f -> f.name.endsWith(".ttf") }.orEmpty()
            .sortedByDescending { it.lastModified() }
            .drop(keep)
            .forEach { it.delete() }
    }

    private companion object {
        const val DEFAULT_KEEP = 30
        const val DIRECTORY = "mushaf-ttf-outline-widths"
        val OLD_DIRECTORIES = listOf("mushaf-ttf", "mushaf-ttf-unhinted")

        /** Not ".ttf", so pruning the page cache leaves it alone. */
        const val SURAH_NAMES_TTF = "sura_names.font"
    }
}
