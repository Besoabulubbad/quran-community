package app.qurancommunity.feature.home

import app.qurancommunity.core.common.AppError
import app.qurancommunity.core.domain.MoonToday
import app.qurancommunity.core.domain.ReadingDay
import app.qurancommunity.core.domain.ReadingWeek
import app.qurancommunity.core.domain.Tadhkira
import app.qurancommunity.core.domain.TilawaToday
import app.qurancommunity.core.model.Ayah
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.MoonPhaseName
import app.qurancommunity.core.model.QuranWord
import app.qurancommunity.core.testing.SnapshotCase
import app.qurancommunity.core.ui.ScreenState
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * الذكر (design v8 A1) in its states. The verse is الفاتحة ٢, the sample used across the screenshot suites; a real
 * screen takes its words from the bundled text. Light and dark at 100, 130 and 200 %, also at 320 dp.
 */
internal val homeSnapshots = listOf(
    SnapshotCase("home_reading", fullMatrix = true) { HomeScreen(reading, {}) },
    SnapshotCase("home_firstVisit", fullMatrix = true) { HomeScreen(firstVisit, {}) },
    SnapshotCase("home_finished") { HomeScreen(finished, {}) },
    SnapshotCase("home_error") { HomeScreen(failed, {}) },
)

private val wednesday = LocalDate(2026, 12, 2)

private val fatiha2 = Ayah(
    key = AyahKey(1, 2),
    page = 1,
    words = listOf("ٱلْحَمْدُ", "لِلَّهِ", "رَبِّ", "ٱلْعَٰلَمِينَ").mapIndexed { i, text ->
        QuranWord(i, AyahKey(1, 2), i + 1, "", text, isAyahEnd = false)
    },
    tanzilText = "",
)

private val moon = MoonToday(
    phase = MoonPhaseName.LastQuarter,
    litPercent = 46,
    waxing = false,
    litFraction = 0.46,
    ageDays = 22,
    nightsToNewMoon = 8,
    lunarNight = 23,
)

private fun week(vararg seconds: Long) = ReadingWeek(
    seconds.mapIndexed { i, s -> ReadingDay(LocalDate(2026, 11, 29).plus(DatePeriod(days = i)), s) },
)

private val reading = HomeUiState(
    today = wednesday,
    moon = moon,
    tilawa = ScreenState.Content(TilawaToday(3, "البقرة", 22, 31, 25, finished = false)),
    tadhkira = ScreenState.Content(Tadhkira("e1", "الفاتحة", listOf(fatiha2))),
    week = week(1_800, 600, 0, 3_000, 0, 0, 0),
)

private val firstVisit = HomeUiState(
    today = wednesday,
    moon = moon.copy(lunarNight = null), // no place: the weekday alone
    tilawa = ScreenState.Content(TilawaToday(1, "الفاتحة", 1, 11, null, finished = false)),
    tadhkira = ScreenState.Content(Tadhkira("e1", "الفاتحة", listOf(fatiha2))),
    week = week(0, 0, 0, 0, 0, 0, 0),
)

private val finished = reading.copy(
    tilawa = ScreenState.Content(TilawaToday(3, "البقرة", 22, 31, 31, finished = true)),
)

private val failed = reading.copy(
    tilawa = ScreenState.Error(AppError.Unexpected()),
    tadhkira = ScreenState.Error(AppError.Unexpected()),
)
