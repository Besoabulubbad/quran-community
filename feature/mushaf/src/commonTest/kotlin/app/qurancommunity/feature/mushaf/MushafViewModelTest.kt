package app.qurancommunity.feature.mushaf

import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.data.ReadingRepository
import app.qurancommunity.core.domain.ReadMushaf
import app.qurancommunity.core.model.Ayah
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.AyahPosition
import app.qurancommunity.core.model.HizbPosition
import app.qurancommunity.core.model.MushafLine
import app.qurancommunity.core.model.MushafPage
import app.qurancommunity.core.model.MushafPosition
import app.qurancommunity.core.model.QuranWord
import app.qurancommunity.core.model.RevelationPlace
import app.qurancommunity.core.model.Surah
import app.qurancommunity.core.navigation.MushafKey
import app.qurancommunity.core.quran.QuranReader
import app.qurancommunity.core.testing.runAppTest
import app.qurancommunity.core.ui.ScreenState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class MushafViewModelTest {

    /** Every page opens with the ayah whose number is the page, in surah 2. */
    private val quran = object : QuranReader {
        override suspend fun page(number: Int) = AppResult.Success(
            MushafPage(
                number,
                listOf(MushafLine.Words(1, false, listOf(QuranWord(1, AyahKey(2, number), 1, "", "كلمة", false)))),
            ),
        )
        override suspend fun ayah(key: AyahKey) = AppResult.Success(Ayah(key, 1, emptyList(), ""))
        override suspend fun surahs() =
            AppResult.Success(listOf(Surah(2, "البقرة", 286, RevelationPlace.Medinan, 87, 2)))
        override suspend fun position(key: AyahKey) = AppResult.Success(AyahPosition(key, 40, 2, 3, 1, false))
    }

    private class Reading : ReadingRepository {
        val mushaf = MutableStateFlow<MushafPosition?>(null)
        override fun mushafPosition(): Flow<MushafPosition?> = mushaf
        override fun hizbPosition(): Flow<HizbPosition?> = emptyFlow()
        override suspend fun saveMushafPosition(position: MushafPosition) {
            mushaf.value = position
        }
        override suspend fun saveHizbPosition(position: HizbPosition) = Unit
        override fun recentPages(): Flow<List<Int>> = flowOf(emptyList())
        override suspend fun pageOpened(page: Int) = Unit
    }

    @Test
    fun a_jump_opens_at_its_verse_highlighted_and_the_reading_moves_only_when_a_page_is_turned() = runAppTest {
        val reading = Reading()
        val model = MushafViewModel(MushafKey(verseKey = "2:40"), ReadMushaf(quran, reading))
        testScheduler.advanceUntilIdle()
        assertEquals(40, model.state.value.opening)
        assertEquals(AyahKey(2, 40), model.state.value.highlight)
        assertIs<ScreenState.Content<*>>(model.state.value.pages[41], "the neighbours load too")

        model.onIntent(MushafIntent.Shown(40, turned = false))
        testScheduler.advanceUntilIdle()
        assertNull(reading.mushaf.value, "showing the jump's page is not reading it")

        model.onIntent(MushafIntent.Shown(41, turned = true))
        testScheduler.advanceUntilIdle()
        assertEquals(MushafPosition(41, AyahKey(2, 41)), reading.mushaf.value)
        assertEquals(41, model.state.value.current)
    }
}
