package app.qurancommunity.feature.quranhub

import app.qurancommunity.core.domain.AyahHit
import app.qurancommunity.core.domain.FoundAyah
import app.qurancommunity.core.domain.IndexPart
import app.qurancommunity.core.domain.QuranIndex
import app.qurancommunity.core.domain.SearchAnswer
import app.qurancommunity.core.domain.SearchLevel
import app.qurancommunity.core.domain.TypedPlace
import app.qurancommunity.core.model.Ayah
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.QuranWord
import app.qurancommunity.core.model.RevelationPlace
import app.qurancommunity.core.model.Surah
import app.qurancommunity.core.testing.SnapshotCase
import app.qurancommunity.core.ui.ScreenState

/**
 * القرآن (design v8 C1, C4–C6) in its states. The verse is الفاتحة ٢, the sample used across the screenshot suites;
 * the real screen takes its words from the bundled text. Light and dark at 100, 130 and 200 %, also at 320 dp.
 */
internal val quranHubSnapshots = listOf(
    SnapshotCase("quran_index", fullMatrix = true) {
        QuranIndexScreen(QuranIndexUiState(ScreenState.Content(index)), {})
    },
    SnapshotCase("quran_index_juz") {
        QuranIndexScreen(QuranIndexUiState(ScreenState.Content(index), IndexTab.Juz), {})
    },
    SnapshotCase("search_recent") { SearchScreen(SearchUiState(recent = listOf("الصبر والصلاة", "الحمد")), {}) },
    SnapshotCase("search_results", fullMatrix = true) { SearchScreen(oneWord, {}) },
    SnapshotCase("search_widened", fullMatrix = true) { SearchScreen(widened, {}) },
    SnapshotCase("search_place_nothing") { SearchScreen(placeOnly, {}) },
)

private val index = QuranIndex(
    surahs = listOf(
        Surah(1, "الفاتحة", 7, RevelationPlace.Meccan, 5, 1),
        Surah(2, "البقرة", 286, RevelationPlace.Medinan, 87, 2),
        Surah(114, "الناس", 6, RevelationPlace.Meccan, 21, 604),
    ),
    juz = listOf(IndexPart(1, 1, "الفاتحة", 1), IndexPart(2, 22, "البقرة", 142)),
    hizbs = listOf(IndexPart(1, 1, "الفاتحة", 1), IndexPart(2, 11, "البقرة", 75)),
)

private val fatiha2 = Ayah(
    key = AyahKey(1, 2),
    page = 1,
    words = listOf("ٱلْحَمْدُ", "لِلَّهِ", "رَبِّ", "ٱلْعَٰلَمِينَ", "۝٢").mapIndexed { i, text ->
        QuranWord(i, AyahKey(1, 2), i + 1, "", text, isAyahEnd = i == 4)
    },
    tanzilText = "",
)

private val hit = AyahHit(AyahKey(1, 2), emptyList())

private fun answer(
    level: SearchLevel?,
    counts: Map<SearchLevel, Int>,
    places: Int? = null,
    place: TypedPlace? = null,
) = SearchAnswer(level, listOf(hit), counts, places, quoted = false, emptyList(), emptyMap(), place, "الفاتحة")

private val oneWord = SearchUiState(
    query = "الحمد",
    answer = answer(SearchLevel.AsWritten, mapOf(SearchLevel.AsWritten to 1, SearchLevel.AllWords to 23), places = 1),
    level = SearchLevel.AsWritten,
    hits = listOf(hit),
    shown = listOf(FoundAyah(fatiha2, "الفاتحة", setOf(0), juz = 1)),
    typing = true,
)

private val widened = oneWord.copy(
    query = "حمد رب",
    answer = answer(
        SearchLevel.AllForms,
        mapOf(SearchLevel.AsWritten to 0, SearchLevel.AllWords to 6, SearchLevel.AllForms to 42),
    ),
    level = SearchLevel.AllForms,
    shown = listOf(FoundAyah(fatiha2, "الفاتحة", setOf(0, 2), juz = 1)),
    hits = List(42) { hit },
    typing = false,
)

private val placeOnly = SearchUiState(
    query = "٢:٣٠٠",
    answer = answer(null, emptyMap(), place = null),
)
