package app.qurancommunity.feature.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.qurancommunity.core.designsystem.AppTheme
import app.qurancommunity.core.designsystem.component.EmptyState
import app.qurancommunity.core.designsystem.component.PageBar
import app.qurancommunity.core.designsystem.component.PrintedLine
import app.qurancommunity.core.designsystem.component.PrintedPage
import app.qurancommunity.core.designsystem.component.ReaderTopBar
import app.qurancommunity.core.designsystem.component.ReaderTopBarLabels
import app.qurancommunity.core.designsystem.tokens.Layout
import app.qurancommunity.core.designsystem.tokens.Space
import app.qurancommunity.core.domain.ReaderPage
import app.qurancommunity.core.localization.AppFormatter
import app.qurancommunity.core.localization.LocalAppLanguage
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.MushafLine
import app.qurancommunity.core.model.MushafPage
import app.qurancommunity.core.model.RevelationPlace
import app.qurancommunity.core.ui.Plural
import app.qurancommunity.core.ui.ScreenState
import app.qurancommunity.core.ui.pluralString
import app.qurancommunity.feature.mushaf.resources.Res
import app.qurancommunity.feature.mushaf.resources.reader_ayahs_few
import app.qurancommunity.feature.mushaf.resources.reader_ayahs_many
import app.qurancommunity.feature.mushaf.resources.reader_ayahs_one
import app.qurancommunity.feature.mushaf.resources.reader_ayahs_other
import app.qurancommunity.feature.mushaf.resources.reader_ayahs_two
import app.qurancommunity.feature.mushaf.resources.reader_ayahs_zero
import app.qurancommunity.feature.mushaf.resources.reader_back
import app.qurancommunity.feature.mushaf.resources.reader_error
import app.qurancommunity.feature.mushaf.resources.reader_hizb
import app.qurancommunity.feature.mushaf.resources.reader_index
import app.qurancommunity.feature.mushaf.resources.reader_juz
import app.qurancommunity.feature.mushaf.resources.reader_meccan
import app.qurancommunity.feature.mushaf.resources.reader_medinan
import app.qurancommunity.feature.mushaf.resources.reader_of
import app.qurancommunity.feature.mushaf.resources.reader_order
import app.qurancommunity.feature.mushaf.resources.reader_page
import app.qurancommunity.feature.mushaf.resources.reader_quarter
import app.qurancommunity.feature.mushaf.resources.reader_retry
import app.qurancommunity.feature.mushaf.resources.reader_search
import app.qurancommunity.feature.mushaf.resources.reader_surah
import app.qurancommunity.feature.mushaf.resources.reader_surahs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import org.jetbrains.compose.resources.stringResource

/**
 * The reader, stateless (design v8 C2): the top bar (back, the surah, «الجزء ، الحزب ، الربع», search, index), the
 * printed pages swiped right to left as in a Mushaf, and «الصفحة n من ٦٠٤».
 */
@Composable
fun MushafScreen(state: MushafUiState, onIntent: (MushafIntent) -> Unit, modifier: Modifier = Modifier) {
    val language = LocalAppLanguage.current
    val format = remember(language) { AppFormatter(language) }
    val opening = state.opening
    Column(modifier.fillMaxSize().background(AppTheme.colors.mushafBg)) {
        val current = state.current?.let { (state.pages[it] as? ScreenState.Content)?.data }
        ReaderTopBar(
            surah = current?.surah?.name.orEmpty(),
            place = current?.let { place(it, format) }.orEmpty(),
            labels = ReaderTopBarLabels(
                back = stringResource(Res.string.reader_back),
                surahs = stringResource(Res.string.reader_surahs),
                search = stringResource(Res.string.reader_search),
                index = stringResource(Res.string.reader_index),
            ),
            onBack = { onIntent(MushafIntent.Back) },
            onSurahs = { onIntent(MushafIntent.OpenIndex) },
            onSearch = { onIntent(MushafIntent.OpenSearch) },
            onIndex = { onIntent(MushafIntent.OpenIndex) },
        )
        if (opening != null) {
            Pages(state, opening, format, onIntent, Modifier.weight(1f))
            PageBar(
                page = stringResource(Res.string.reader_page, format.digits(state.current ?: opening)),
                of = stringResource(Res.string.reader_of, format.digits(MushafPage.COUNT)),
            )
        } else if (state.failed) {
            Failed(state.current ?: 1, onIntent)
        }
    }
}

@Composable
private fun Pages(
    state: MushafUiState,
    opening: Int,
    format: AppFormatter,
    onIntent: (MushafIntent) -> Unit,
    modifier: Modifier,
) {
    val pager = rememberPagerState(initialPage = opening - 1) { MushafPage.COUNT }
    LaunchedEffect(pager) {
        // The opening page is shown, not read; every page settled on after a swipe is read.
        onIntent(MushafIntent.Shown(opening, turned = false))
        snapshotFlow { pager.settledPage }.distinctUntilChanged().drop(1).collect { index ->
            onIntent(MushafIntent.Shown(index + 1, turned = true))
        }
    }
    HorizontalPager(state = pager, modifier = modifier.fillMaxWidth(), beyondViewportPageCount = 1) { index ->
        val number = index + 1
        Box(Modifier.fillMaxSize().padding(horizontal = Layout.screenPadding, vertical = Space.s8)) {
            when (val page = state.pages[number]) {
                is ScreenState.Content -> PrintedPage(lines(page.data, state.highlight, format))
                is ScreenState.Error, is ScreenState.Offline -> Failed(number, onIntent)
                ScreenState.Loading, ScreenState.Empty, null -> Unit
            }
        }
    }
}

/** The page's lines for the printed page: the surah bands, the basmala, and the words (the arrival verse lit). */
@Composable
private fun lines(page: ReaderPage, highlight: AyahKey?, format: AppFormatter): List<PrintedLine> =
    page.page.lines.map { line ->
        when (line) {
            is MushafLine.SurahTitle -> {
                val surah = page.bands.getValue(line.surah)
                PrintedLine.Band(
                    name = stringResource(Res.string.reader_surah, surah.name),
                    details = format.parts(
                        stringResource(
                            if (surah.place == RevelationPlace.Meccan) {
                                Res.string.reader_meccan
                            } else {
                                Res.string.reader_medinan
                            },
                        ),
                        pluralString(Ayahs, surah.ayahCount, format.digits(surah.ayahCount)),
                        stringResource(Res.string.reader_order, format.digits(surah.number)),
                    ),
                )
            }
            is MushafLine.Basmala -> PrintedLine.Basmala(page.basmala)
            is MushafLine.Words -> PrintedLine.Words(
                words = line.words.map { it.text },
                centered = line.centered,
                highlighted = line.words.indices.filterTo(HashSet()) { line.words[it].ayah == highlight },
            )
        }
    }

/** «الجزء ٢٩ ، الحزب ٥٧ ، الربع ١». */
@Composable
private fun place(page: ReaderPage, format: AppFormatter): String = format.parts(
    stringResource(Res.string.reader_juz, format.digits(page.juz)),
    stringResource(Res.string.reader_hizb, format.digits(page.hizb)),
    stringResource(Res.string.reader_quarter, format.digits(page.quarter)),
)

@Composable
private fun Failed(page: Int, onIntent: (MushafIntent) -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EmptyState(
            title = stringResource(Res.string.reader_error),
            body = null,
            action = stringResource(Res.string.reader_retry),
            onAction = { onIntent(MushafIntent.Retry(page)) },
        )
    }
}

/** «آية واحدة»، «آيتان»، «٧ آيات»، «٣٠ آية». */
private val Ayahs = Plural(
    Res.string.reader_ayahs_zero,
    Res.string.reader_ayahs_one,
    Res.string.reader_ayahs_two,
    Res.string.reader_ayahs_few,
    Res.string.reader_ayahs_many,
    Res.string.reader_ayahs_other,
)
