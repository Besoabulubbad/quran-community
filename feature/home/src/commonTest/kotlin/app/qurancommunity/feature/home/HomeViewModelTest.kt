package app.qurancommunity.feature.home

import app.cash.turbine.test
import app.qurancommunity.core.common.AppClock
import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.data.PreferencesRepository
import app.qurancommunity.core.data.ReadingRepository
import app.qurancommunity.core.data.ReadingTimeRepository
import app.qurancommunity.core.data.SkyRepository
import app.qurancommunity.core.domain.GetMoonToday
import app.qurancommunity.core.domain.GetReadingWeek
import app.qurancommunity.core.domain.GetTilawaToday
import app.qurancommunity.core.domain.PickTadhkira
import app.qurancommunity.core.domain.Tadhkira
import app.qurancommunity.core.model.Ayah
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.AyahPosition
import app.qurancommunity.core.model.Diyaa
import app.qurancommunity.core.model.Door
import app.qurancommunity.core.model.DoorEntry
import app.qurancommunity.core.model.Hizb
import app.qurancommunity.core.model.HizbPosition
import app.qurancommunity.core.model.LunarNight
import app.qurancommunity.core.model.MoonPhaseName
import app.qurancommunity.core.model.MoonState
import app.qurancommunity.core.model.MushafPage
import app.qurancommunity.core.model.MushafPosition
import app.qurancommunity.core.model.Place
import app.qurancommunity.core.model.RevelationPlace
import app.qurancommunity.core.model.Slide
import app.qurancommunity.core.model.Surah
import app.qurancommunity.core.navigation.DoorsKey
import app.qurancommunity.core.navigation.HizbKey
import app.qurancommunity.core.navigation.MushafKey
import app.qurancommunity.core.navigation.MushafSearchKey
import app.qurancommunity.core.platform.LocationPermission
import app.qurancommunity.core.quran.ContentReader
import app.qurancommunity.core.quran.QuranReader
import app.qurancommunity.core.testing.FakeLocationProvider
import app.qurancommunity.core.testing.TestDispatcherProvider
import app.qurancommunity.core.testing.runAppTest
import app.qurancommunity.core.ui.ScreenState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

class HomeViewModelTest {

    private val now = Instant.parse("2026-12-02T10:00:00Z")

    private val clock = object : AppClock {
        override val timeZone: TimeZone = TimeZone.UTC
        override fun now(): Instant = now
    }

    private val sky = object : SkyRepository {
        override fun moon(at: Instant) = MoonState(at, 270.0, MoonPhaseName.LastQuarter, 0.46, 384_000.0)
        override fun nextNewMoon(after: Instant): Instant {
            var next = now - 22.days
            while (next <= after) next += 29.days
            return next
        }
        override fun lunarNight(place: Place, at: Instant) = LunarNight(23, at, at, at)
    }

    private val firstHizb = Hizb(1, 1, AyahKey(1, 1), AyahKey(2, 74), emptyList())
    private val lastHizb = Hizb(60, 30, AyahKey(100, 9), AyahKey(114, 6), emptyList())
    private val pages = mapOf(1 to 1, 2 to 11, 100 to 599, 114 to 604)

    private val content = object : ContentReader {
        override suspend fun doors(): AppResult<List<Door>> = AppResult.Success(
            listOf(
                Door(
                    "d", 1, "باب", "كلمة", "", emptyList(),
                    listOf(DoorEntry("e", "13:21-22", listOf(AyahKey(13, 21), AyahKey(13, 22)), "", emptyList(), true)),
                    emptyList(), null, true, null,
                ),
            ),
        )
        override suspend fun slides(): AppResult<List<Slide>> = error("unused")
        override suspend fun hizbs() = AppResult.Success(listOf(firstHizb, lastHizb))
        override suspend fun diyaa(): AppResult<Diyaa> = error("unused")
    }

    private val quran = object : QuranReader {
        override suspend fun page(number: Int): AppResult<MushafPage> = error("unused")
        override suspend fun ayah(key: AyahKey) = AppResult.Success(Ayah(key, 1, emptyList(), ""))
        override suspend fun surahs() = AppResult.Success(
            listOf(1, 2, 13, 100, 114).map { Surah(it, "سورة $it", 10, RevelationPlace.Meccan, 1, 1) },
        )
        override suspend fun position(key: AyahKey) =
            AppResult.Success(AyahPosition(key, pages.getValue(key.surah), 1, 1, 1, false))
    }

    private class Reading(position: HizbPosition?) : ReadingRepository {
        private val hizb = MutableStateFlow(position)
        override fun mushafPosition(): Flow<MushafPosition?> = emptyFlow()
        override fun hizbPosition(): Flow<HizbPosition?> = hizb
        override suspend fun saveMushafPosition(position: MushafPosition) = Unit
        override suspend fun saveHizbPosition(position: HizbPosition) = Unit
        override fun recentPages(): Flow<List<Int>> = flowOf(emptyList())
        override suspend fun pageOpened(page: Int) = Unit
    }

    private val preferences = object : PreferencesRepository {
        val values = MutableStateFlow(mapOf<String, String>())
        override fun observe(key: String): Flow<String?> = values.map { it[key] }
        override suspend fun put(key: String, value: String) {
            values.value += key to value
        }
        override suspend fun remove(key: String) {
            values.value -= key
        }
    }

    private val time = object : ReadingTimeRepository {
        override fun days(from: LocalDate, to: LocalDate): Flow<Map<LocalDate, Long>> = flowOf(emptyMap())
        override suspend fun add(day: LocalDate, seconds: Long) = Unit
    }

    private fun viewModel(
        dispatchers: TestDispatcherProvider,
        position: HizbPosition? = null,
        permission: LocationPermission = LocationPermission.Granted,
    ) = HomeViewModel(
        getMoon = GetMoonToday(sky, clock),
        getTilawa = GetTilawaToday(Reading(position), content, quran),
        pickTadhkira = PickTadhkira(content, quran, preferences, clock),
        getWeek = GetReadingWeek(time, clock),
        location = FakeLocationProvider(permissionState = permission),
        clock = clock,
        dispatchers = dispatchers,
    )

    @Test
    fun the_night_comes_with_the_place_and_not_without_it() = runAppTest { dispatchers ->
        val withPlace = viewModel(dispatchers)
        testScheduler.advanceUntilIdle()
        assertEquals(23, withPlace.state.value.moon?.lunarNight)
        assertEquals(LocalDate(2026, 12, 2), withPlace.state.value.today)

        val withoutPlace = viewModel(dispatchers, permission = LocationPermission.Denied)
        testScheduler.advanceUntilIdle()
        assertEquals(22, withoutPlace.state.value.moon?.ageDays)
        assertNull(withoutPlace.state.value.moon?.lunarNight)
    }

    @Test
    fun tadhkira_arrives_when_the_screen_is_shown_and_opens_the_mushaf_at_its_verse() = runAppTest { dispatchers ->
        val home = viewModel(dispatchers)
        home.onIntent(HomeIntent.Shown)
        testScheduler.advanceUntilIdle()
        val tadhkira = assertIs<ScreenState.Content<*>>(home.state.value.tadhkira)
        assertIs<Tadhkira>(tadhkira.data)
        home.effects.test {
            home.onIntent(HomeIntent.OpenTadhkira)
            assertEquals(HomeEffect.Navigate(MushafKey(verseKey = "13:21")), awaitItem())
        }
    }

    @Test
    fun search_opens_in_quran_and_the_sections_open_on_dhikr() = runAppTest { dispatchers ->
        val home = viewModel(dispatchers)
        home.effects.test {
            home.onIntent(HomeIntent.OpenSearch)
            assertEquals(HomeEffect.OpenElsewhere(listOf(MushafSearchKey())), awaitItem())
            home.onIntent(HomeIntent.OpenStudy)
            assertEquals(HomeEffect.Navigate(DoorsKey), awaitItem())
        }
    }

    @Test
    fun a_finished_last_hizb_offers_the_first_again() = runAppTest { dispatchers ->
        val home = viewModel(dispatchers, position = HizbPosition(60, 604, AyahKey(114, 6)))
        testScheduler.advanceUntilIdle()
        home.effects.test {
            home.onIntent(HomeIntent.OpenTilawa)
            assertEquals(HomeEffect.Navigate(HizbKey(1)), awaitItem())
        }
    }
}
