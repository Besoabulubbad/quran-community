package app.qurancommunity.core.quran.font

import app.qurancommunity.core.model.MushafStyle

/**
 * A generation of the King Fahd Complex page fonts, downloaded from Quran Foundation's CDN (ADR 0013, 0016, 0023). Both
 * use the same glyph code for each word, so the layout's glyphs draw in either.
 */
enum class MushafEdition(
    /** The folder its pages are kept in. */
    val directory: String,
    private val base: String,
    private val extension: String,
    /** The whole Mushaf, measured on the 604 files. */
    val totalBytes: Long,
) {
    /** QPC V2 as WOFF (ADR 0016). */
    V2("qpc-v2", "https://verses.quran.foundation/fonts/quran/hafs/v2/woff", "woff", 104L * MB),

    /** QPC V4 with its tajweed colours (COLRv1), as TTF: the CDN serves V4 only as TTF or WOFF2 (ADR 0023). */
    V4("qpc-v4", "https://verses.quran.foundation/fonts/quran/hafs/v4/colrv1/ttf", "ttf", 150L * MB),
    ;

    fun url(page: Int): String = "$base/${fileName(page)}"

    fun fileName(page: Int): String = "p$page.$extension"

    companion object {
        fun of(style: MushafStyle): MushafEdition = if (style == MushafStyle.Printed) V2 else V4
    }
}

private const val MB = 1024L * 1024
