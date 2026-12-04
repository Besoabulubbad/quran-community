package app.qurancommunity.core.quran

import app.qurancommunity.core.quran.font.FontFilesFor
import app.qurancommunity.core.quran.font.MushafEdition
import app.qurancommunity.core.quran.font.MushafFontEditions
import app.qurancommunity.core.quran.font.PageFontStore
import org.koin.core.module.Module
import org.koin.dsl.module

/** Where the platform keeps the installed copy and the downloaded page fonts. */
internal expect val quranStorageModule: Module

/** Koin module: [QuranReader] over the bundled database and [ContentReader] over the bundled content. */
val quranModule: Module = module {
    includes(quranStorageModule)
    single { QuranDatabaseProvider(get()) }
    single<QuranReader> { SqlQuranReader(get(), get()) }
    single<ContentReader> { BundledContentReader(get(), get()) }
    single { QuranTextIndex(get(), get()) }
    single<QuranSearch> { IndexedQuranSearch(get(), get(), get(), get()) }
    single<QuranStudy> { SqlQuranStudy(get(), get(), get(), get(), get()) }
    single {
        val provider = get<QuranDatabaseProvider>()
        val glyphs: suspend (Int) -> Set<Int> = { page ->
            provider.get().quranQueries.pageGlyphs(page.toLong()).executeAsList()
                .flatMapTo(HashSet()) { glyph -> glyph.map(Char::code) }
        }
        val files = get<FontFilesFor>()
        MushafFontEditions(
            stores = MushafEdition.entries.associateWith { PageFontStore(files.files(it), it, glyphs) },
            fetcher = get(),
            choice = files.files(MushafEdition.V2),
        )
    }
}
