package app.qurancommunity.core.domain

import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.data.CollectionsRepository
import app.qurancommunity.core.model.Ayah
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.quran.QuranReader
import app.qurancommunity.core.quran.QuranStudy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** What the ayah sheet shows (design v8 C3): the ayah, its surah's name, and the visible doors it is in. */
data class AyahAbout(val ayah: Ayah, val surahName: String, val doors: List<String>)

/**
 * The ayah sheet's actions (design v8 C3): what it says about the ayah, and «احفظ», which keeps the ayah in the
 * reader's default collection («المحفوظات», on the device) or takes it out again.
 */
class AyahActions(
    private val quran: QuranReader,
    private val study: QuranStudy,
    private val collections: CollectionsRepository,
) {
    @Suppress("ReturnCount") // one early failure exit per data source, via orReturn
    suspend fun about(key: AyahKey): AppResult<AyahAbout> {
        val ayah = quran.ayah(key).orReturn { return it }
        val name = quran.surahs().orReturn { return it }.first { it.number == key.surah }.name
        val doors = study.doorsQuoting(key).orReturn { return it }.filter { it.visible }.map { it.title }
        return AppResult.Success(AyahAbout(ayah, name, doors))
    }

    /** Whether the ayah is in any collection, live. */
    fun saved(key: AyahKey): Flow<Boolean> = collections.placesOf(key).map { it.isNotEmpty() }

    /** Saves the ayah to the default collection, or, when it is already saved, takes it out of every collection. */
    suspend fun toggleSaved(key: AyahKey): Boolean {
        val places = collections.placesOf(key).first()
        return if (places.isEmpty()) {
            collections.setMembership(key, setOf(collections.ensureDefault()))
            true
        } else {
            collections.setMembership(key, emptySet())
            false
        }
    }
}
