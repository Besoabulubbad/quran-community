package app.qurancommunity.core.quran

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.qurancommunity.core.model.MushafStyle
import app.qurancommunity.core.model.PageFont
import app.qurancommunity.core.model.SurahNameFont
import app.qurancommunity.core.quran.db.QuranDatabase
import app.qurancommunity.core.quran.font.FontDownloadScheduler
import app.qurancommunity.core.quran.font.FontFetcher
import app.qurancommunity.core.quran.font.FontFilesFor
import app.qurancommunity.core.quran.font.IosFontFetcher
import app.qurancommunity.core.quran.font.IosFontFiles
import app.qurancommunity.core.quran.font.IosFontScheduler
import app.qurancommunity.core.quran.font.MushafEdition
import app.qurancommunity.core.quran.font.MushafFontEditions
import app.qurancommunity.core.quran.font.PageFontProvider
import app.qurancommunity.core.quran.font.StorePageFontProvider
import app.qurancommunity.core.quran.font.StoreSurahNameFontProvider
import app.qurancommunity.core.quran.font.SurahNameFontProvider
import app.qurancommunity.core.quran.font.Woff
import co.touchlab.sqliter.DatabaseConfiguration
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile

/** Keeps the copy in Application Support/quran, excluded from iCloud and device backups. */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal class IosQuranStorage(
    private val directory: String = defaultDirectory(),
) : QuranStorage {

    private val files = NSFileManager.defaultManager
    private val database = "$directory/${BundledQuranDatabase.FILE_NAME}"
    private val marker = "$directory/installed.version"

    override fun installedVersion(): String? {
        if (!files.fileExistsAtPath(database) || !files.fileExistsAtPath(marker)) return null
        return NSString.stringWithContentsOfFile(marker, NSUTF8StringEncoding, null)?.trim()
    }

    override fun install(database: ByteArray, version: String) {
        files.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
        files.removeItemAtPath(marker, null)
        listOf("", "-journal", "-wal", "-shm").forEach { files.removeItemAtPath(this.database + it, null) }
        check(database.toNSData().writeToFile(this.database, atomically = true)) {
            "Could not install the Quran database"
        }
        NSURL.fileURLWithPath(directory).setResourceValue(true, NSURLIsExcludedFromBackupKey, null)
        check(version.toNSData().writeToFile(marker, atomically = true)) { "Could not record the Quran version" }
    }

    override fun openDriver(): SqlDriver = NativeSqliteDriver(
        schema = QuranDatabase.Schema,
        name = BundledQuranDatabase.FILE_NAME,
        onConfiguration = { config ->
            config.copy(extendedConfig = DatabaseConfiguration.Extended(basePath = directory))
        },
    )

    private fun String.toNSData(): NSData = encodeToByteArray().toNSData()

    private fun ByteArray.toNSData(): NSData = usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
    }

    companion object {
        fun defaultDirectory(): String {
            val base = NSFileManager.defaultManager.URLForDirectory(
                directory = NSApplicationSupportDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = true,
                error = null,
            )
            return checkNotNull(base?.path) { "No Application Support directory" } + "/quran"
        }
    }
}

internal actual val quranStorageModule: Module = module {
    single<QuranStorage> { IosQuranStorage() }
    single<FontFilesFor> { FontFilesFor { IosFontFiles.forEdition(it.directory) } }
    single<FontFetcher> { IosFontFetcher() }
    single<FontDownloadScheduler> { IosFontScheduler(get()) }
    single<SurahNameFontProvider> {
        val store = get<MushafFontEditions>().store(MushafEdition.V2)
        StoreSurahNameFontProvider(store) {
            withContext(Dispatchers.Default) { store.readSurahNames() }?.let { SurahNameFont(bytes = it) }
        }
    }
    single<PageFontProvider> {
        val editions = get<MushafFontEditions>()
        StorePageFontProvider(editions) { page, style ->
            withContext(Dispatchers.Default) {
                val light = iosPageFont(editions, page, style) ?: return@withContext null
                val dark = if (style == MushafStyle.Tajweed) iosPageFont(editions, page, style, dark = true) else null
                PageFont.Exact(page, bytes = light, style = style, darkBytes = dark)
            }
        }
    }
}

/**
 * The bytes iOS draws [page] from in [style]: V2's WOFF as stored; V4's TTF without its hinting, and without its colour
 * tables unless tajweed is drawn in colour.
 */
private fun iosPageFont(
    editions: MushafFontEditions,
    page: Int,
    style: MushafStyle,
    dark: Boolean = false,
): ByteArray? {
    val edition = MushafEdition.of(style)
    val store = editions.store(edition)
    if (edition == MushafEdition.V2) return store.read(page)
    val font = store.decoded(page) ?: return null
    val drop = if (style == MushafStyle.Tajweed) Woff.HINTING else Woff.HINTING + Woff.COLOUR
    val palette = if (style == MushafStyle.Tajweed && dark) Woff.DARK_PALETTE else Woff.LIGHT_PALETTE
    return Woff.without(font, drop, palette)
}
