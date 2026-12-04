package app.qurancommunity.core.quran

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.qurancommunity.core.model.PageFont
import app.qurancommunity.core.model.SurahNameFont
import app.qurancommunity.core.quran.db.QuranDatabase
import app.qurancommunity.core.quran.font.AndroidFontFetcher
import app.qurancommunity.core.quran.font.AndroidFontFiles
import app.qurancommunity.core.quran.font.AndroidPageFontCache
import app.qurancommunity.core.quran.font.FontDownloadScheduler
import app.qurancommunity.core.quran.font.FontFetcher
import app.qurancommunity.core.quran.font.FontFilesFor
import app.qurancommunity.core.quran.font.FontWorkerFactory
import app.qurancommunity.core.quran.font.MushafEdition
import app.qurancommunity.core.quran.font.MushafFontEditions
import app.qurancommunity.core.quran.font.PageFontProvider
import app.qurancommunity.core.quran.font.StorePageFontProvider
import app.qurancommunity.core.quran.font.StoreSurahNameFontProvider
import app.qurancommunity.core.quran.font.SurahNameFontProvider
import app.qurancommunity.core.quran.font.WorkManagerFontScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

/** Keeps the copy in `noBackupFilesDir/quran`: it is rebuilt from the APK, so it never goes into a backup. */
internal class AndroidQuranStorage(
    private val context: Context,
    private val directory: File = File(context.noBackupFilesDir, "quran"),
) : QuranStorage {

    private val database = File(directory, BundledQuranDatabase.FILE_NAME)
    private val marker = File(directory, "installed.version")

    override fun installedVersion(): String? =
        marker.takeIf { it.exists() && database.exists() }?.readText()?.trim()

    override fun install(database: ByteArray, version: String) {
        directory.mkdirs()
        marker.delete()
        val partial = File(directory, "${BundledQuranDatabase.FILE_NAME}.partial")
        partial.writeBytes(database)
        listOf("", "-journal", "-wal", "-shm").forEach { File(directory, BundledQuranDatabase.FILE_NAME + it).delete() }
        check(partial.renameTo(this.database)) { "Could not install the Quran database" }
        marker.writeText(version)
    }

    // An absolute name opens the file where it is instead of in the default databases directory.
    override fun openDriver(): SqlDriver = AndroidSqliteDriver(QuranDatabase.Schema, context, database.absolutePath)
}

internal actual val quranStorageModule: Module = module {
    single<QuranStorage> { AndroidQuranStorage(get()) }
    single<FontFilesFor> { FontFilesFor { AndroidFontFiles(get(), it.directory) } }
    single<FontFetcher> { AndroidFontFetcher() }
    single<FontDownloadScheduler> { WorkManagerFontScheduler(get()) }
    single { FontWorkerFactory(get()) }
    single<PageFontProvider> {
        val cache = get<AndroidPageFontCache>()
        StorePageFontProvider(get()) { page, style ->
            withContext(Dispatchers.IO) { cache.ttf(page, style) }?.let { PageFont.Exact(page, it.path, style = style) }
        }
    }
    single { AndroidPageFontCache(get<Context>(), get<MushafFontEditions>()) }
    single<SurahNameFontProvider> {
        val cache = get<AndroidPageFontCache>()
        StoreSurahNameFontProvider(get<MushafFontEditions>().store(MushafEdition.V2)) {
            withContext(Dispatchers.IO) { cache.surahNamesTtf() }?.let { SurahNameFont(file = it.path) }
        }
    }
}
