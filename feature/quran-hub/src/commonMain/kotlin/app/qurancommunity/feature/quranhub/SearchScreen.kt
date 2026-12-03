package app.qurancommunity.feature.quranhub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import app.qurancommunity.core.designsystem.component.Button
import app.qurancommunity.core.designsystem.component.ButtonKind
import app.qurancommunity.core.designsystem.component.Card
import app.qurancommunity.core.designsystem.component.ChipChoice
import app.qurancommunity.core.designsystem.component.Divider
import app.qurancommunity.core.designsystem.component.EmptyState
import app.qurancommunity.core.designsystem.component.IconButton
import app.qurancommunity.core.designsystem.component.ListRow
import app.qurancommunity.core.designsystem.component.ResultsHeader
import app.qurancommunity.core.designsystem.component.RowTrailing
import app.qurancommunity.core.designsystem.component.SearchField
import app.qurancommunity.core.designsystem.component.SearchFieldLabels
import app.qurancommunity.core.designsystem.component.SectionHeader
import app.qurancommunity.core.designsystem.component.SmartLine
import app.qurancommunity.core.designsystem.component.StepChips
import app.qurancommunity.core.designsystem.component.SuggestionRow
import app.qurancommunity.core.designsystem.component.TextLink
import app.qurancommunity.core.designsystem.component.VerseCard
import app.qurancommunity.core.designsystem.icon.AppIcon
import app.qurancommunity.core.designsystem.tokens.Layout
import app.qurancommunity.core.designsystem.tokens.Space
import app.qurancommunity.core.domain.FoundAyah
import app.qurancommunity.core.domain.SearchAnswer
import app.qurancommunity.core.domain.SearchLevel
import app.qurancommunity.core.domain.TypedPlace
import app.qurancommunity.core.localization.AppFormatter
import app.qurancommunity.core.localization.LocalAppLanguage
import app.qurancommunity.core.ui.Plural
import app.qurancommunity.core.ui.pluralString
import app.qurancommunity.feature.quranhub.resources.Res
import app.qurancommunity.feature.quranhub.resources.quran_retry
import app.qurancommunity.feature.quranhub.resources.quran_search_placeholder
import app.qurancommunity.feature.quranhub.resources.search_back
import app.qurancommunity.feature.quranhub.resources.search_chip_all_forms
import app.qurancommunity.feature.quranhub.resources.search_chip_all_words
import app.qurancommunity.feature.quranhub.resources.search_chip_as_written
import app.qurancommunity.feature.quranhub.resources.search_chip_root
import app.qurancommunity.feature.quranhub.resources.search_clear
import app.qurancommunity.feature.quranhub.resources.search_clear_recent
import app.qurancommunity.feature.quranhub.resources.search_did_you_mean
import app.qurancommunity.feature.quranhub.resources.search_dropped
import app.qurancommunity.feature.quranhub.resources.search_error
import app.qurancommunity.feature.quranhub.resources.search_juz
import app.qurancommunity.feature.quranhub.resources.search_more
import app.qurancommunity.feature.quranhub.resources.search_nothing
import app.qurancommunity.feature.quranhub.resources.search_nothing_hint
import app.qurancommunity.feature.quranhub.resources.search_open_ayah
import app.qurancommunity.feature.quranhub.resources.search_open_hizb
import app.qurancommunity.feature.quranhub.resources.search_open_juz
import app.qurancommunity.feature.quranhub.resources.search_open_page
import app.qurancommunity.feature.quranhub.resources.search_open_surah
import app.qurancommunity.feature.quranhub.resources.search_page
import app.qurancommunity.feature.quranhub.resources.search_places
import app.qurancommunity.feature.quranhub.resources.search_places_few
import app.qurancommunity.feature.quranhub.resources.search_places_many
import app.qurancommunity.feature.quranhub.resources.search_places_one
import app.qurancommunity.feature.quranhub.resources.search_places_other
import app.qurancommunity.feature.quranhub.resources.search_places_two
import app.qurancommunity.feature.quranhub.resources.search_places_zero
import app.qurancommunity.feature.quranhub.resources.search_recent
import app.qurancommunity.feature.quranhub.resources.search_step_all_forms
import app.qurancommunity.feature.quranhub.resources.search_step_all_words
import app.qurancommunity.feature.quranhub.resources.search_step_root
import app.qurancommunity.feature.quranhub.resources.search_surah_number
import app.qurancommunity.feature.quranhub.resources.search_typing
import app.qurancommunity.feature.quranhub.resources.search_wider_all_forms
import app.qurancommunity.feature.quranhub.resources.search_wider_all_words
import app.qurancommunity.feature.quranhub.resources.search_wider_root
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Search, stateless (design v8 C4–C6): the field, then the recent searches before typing, or the place typed, what
 * smart search did (the line and the step chips), the count, and full verses with every match highlighted.
 */
@Composable
fun SearchScreen(state: SearchUiState, onIntent: (SearchIntent) -> Unit, modifier: Modifier = Modifier) {
    val language = LocalAppLanguage.current
    val format = remember(language) { AppFormatter(language) }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Layout.screenPadding, end = Layout.screenPadding, bottom = Space.s16),
        verticalArrangement = Arrangement.spacedBy(Space.s12),
    ) {
        item { Field(state, onIntent) }
        val answer = state.answer
        when {
            state.query.isBlank() -> recent(state, onIntent)
            state.failed -> item { Failed(onIntent) }
            answer != null -> results(state, answer, format, onIntent)
        }
    }
}

/** The field, focused with the keyboard up when search opens (once: not again on coming back from a result). */
@Composable
private fun Field(state: SearchUiState, onIntent: (SearchIntent) -> Unit) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var focusedOnce by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!focusedOnce) {
            focus.requestFocus()
            keyboard?.show()
            focusedOnce = true
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = Space.s8)) {
        IconButton(AppIcon.Back, stringResource(Res.string.search_back), { onIntent(SearchIntent.Back) })
        SearchField(
            value = state.query,
            onValueChange = { onIntent(SearchIntent.Type(it)) },
            placeholder = stringResource(Res.string.quran_search_placeholder),
            labels = SearchFieldLabels(clear = stringResource(Res.string.search_clear)),
            onSearch = { onIntent(SearchIntent.Submit) },
            focusRequester = focus,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun LazyListScope.recent(
    state: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
) {
    if (state.recent.isEmpty()) return
    item {
        SectionHeader(
            stringResource(Res.string.search_recent),
            link = stringResource(Res.string.search_clear_recent),
            onLink = { onIntent(SearchIntent.ForgetRecent) },
        )
    }
    item {
        Card(Modifier.fillMaxWidth()) {
            state.recent.forEachIndexed { i, text ->
                if (i > 0) Divider()
                SuggestionRow(text, { onIntent(SearchIntent.Pick(text)) }, recent = true)
            }
        }
    }
}

private fun LazyListScope.results(
    state: SearchUiState,
    answer: SearchAnswer,
    format: AppFormatter,
    onIntent: (SearchIntent) -> Unit,
) {
    answer.place?.let { place -> item { Place(place, state, format, onIntent) } }
    if (answer.level == null) {
        if (answer.place == null) item { Nothing() }
        return
    }
    item { Explanation(state, answer, format, onIntent) }
    items(state.shown, key = { it.ayah.key.toString() }) { found -> Result(found, format, onIntent) }
    if (state.hasMore) {
        item {
            Button(
                stringResource(Res.string.search_more),
                { onIntent(SearchIntent.More) },
                Modifier.fillMaxWidth(),
                kind = ButtonKind.Secondary,
            )
        }
    }
}

/** A place typed instead of words: one row that opens it (search-rules §8). */
@Composable
private fun Place(place: TypedPlace, state: SearchUiState, format: AppFormatter, onIntent: (SearchIntent) -> Unit) {
    val surah = state.answer?.placeSurah.orEmpty()
    val title = when (place) {
        is TypedPlace.Verse -> stringResource(Res.string.search_open_ayah, format.reference(surah, place.key.ayah))
        is TypedPlace.Verses -> stringResource(
            Res.string.search_open_ayah,
            format.reference(surah, place.from.ayah, place.to.ayah),
        )
        is TypedPlace.Page -> stringResource(Res.string.search_open_page, format.digits(place.number))
        is TypedPlace.Juz -> stringResource(Res.string.search_open_juz, format.digits(place.number))
        is TypedPlace.Hizb -> stringResource(Res.string.search_open_hizb, format.digits(place.number))
        is TypedPlace.Chapter -> stringResource(Res.string.search_open_surah, surah)
    }
    Card(Modifier.fillMaxWidth()) {
        ListRow(title, icon = AppIcon.MushafAndListening, trailing = RowTrailing.Chevron, onClick = {
            onIntent(SearchIntent.OpenPlace)
        })
    }
}

/** What smart search did (SEARCH-ENGINE §3.2), the count, and the chips for this step and the narrower one. */
@Composable
private fun Explanation(
    state: SearchUiState,
    answer: SearchAnswer,
    format: AppFormatter,
    onIntent: (SearchIntent) -> Unit,
) {
    val level = state.level ?: return
    val header = countLine(state, answer, level, format)
    val chips = stepChips(answer, level, format, onIntent)
    val wider = widerLink(answer, level, onIntent)
    val line = explanationLine(answer, level)
    Column(verticalArrangement = Arrangement.spacedBy(Space.s8)) {
        if (line != null) {
            SmartLine(line, chips, wider = wider)
            ResultsHeader(header)
        } else {
            ResultsHeader(header, note = if (state.typing) stringResource(Res.string.search_typing) else null)
            StepChips(chips, wider = wider)
        }
        if (answer.dropped.isNotEmpty()) ResultsHeader(stringResource(Res.string.search_dropped))
    }
}

/** «٤ آيات», or for one word at the step it stopped at, «١٢ موضعًا في ١٢ آية». */
@Composable
private fun countLine(state: SearchUiState, answer: SearchAnswer, level: SearchLevel, format: AppFormatter): String {
    val count = state.hits.size
    val ayahs = pluralString(Ayahs, count, format.digits(count))
    val places = answer.places?.takeIf { level == answer.level } ?: return ayahs
    return stringResource(Res.string.search_places, pluralString(Places, places, format.digits(places)), ayahs)
}

/** The chip for the step on screen and the one narrower (SEARCH-ENGINE §3.2); none for a quoted query. */
@Composable
private fun stepChips(
    answer: SearchAnswer,
    level: SearchLevel,
    format: AppFormatter,
    onIntent: (SearchIntent) -> Unit,
): List<ChipChoice> {
    if (answer.quoted || level == SearchLevel.NearSpelling) return emptyList()
    val narrower = SearchLevel.entries.getOrNull(level.ordinal - 1)?.takeIf { answer.counts[it] != null }
    return listOfNotNull(narrower, level).map { step ->
        ChipChoice(chipLabel(step, answer.counts[step] ?: 0, format), step == level) {
            onIntent(SearchIntent.ShowLevel(step))
        }
    }
}

/** «ابحث بكل الصيغ» / «ابحث بالجذر»: one step wider, up to the root. */
@Composable
private fun widerLink(answer: SearchAnswer, level: SearchLevel, onIntent: (SearchIntent) -> Unit): TextLink? {
    if (answer.quoted) return null
    val next = SearchLevel.entries.getOrNull(level.ordinal + 1)?.takeIf { it != SearchLevel.NearSpelling }
        ?: return null
    return TextLink(stringResource(widerLabel(next))) { onIntent(SearchIntent.ShowLevel(next)) }
}

/** The line on `accentTint`: the step it widened to, or «هل تقصد: …؟» (SEARCH-ENGINE §3.2). */
@Composable
private fun explanationLine(answer: SearchAnswer, level: SearchLevel): String? = when {
    level == SearchLevel.NearSpelling -> answer.corrections.values.mapNotNull { it.firstOrNull() }
        .joinToString(" ").takeIf { it.isNotEmpty() }?.let { stringResource(Res.string.search_did_you_mean, it) }
    level == answer.level -> stepLine(level)?.let { stringResource(it) }
    else -> null
}

private fun stepLine(level: SearchLevel): StringResource? = when (level) {
    SearchLevel.AllWords -> Res.string.search_step_all_words
    SearchLevel.AllForms -> Res.string.search_step_all_forms
    SearchLevel.Root -> Res.string.search_step_root
    SearchLevel.AsWritten, SearchLevel.NearSpelling -> null
}

@Composable
private fun chipLabel(level: SearchLevel, count: Int, format: AppFormatter): String = stringResource(
    when (level) {
        SearchLevel.AsWritten -> Res.string.search_chip_as_written
        SearchLevel.AllWords -> Res.string.search_chip_all_words
        SearchLevel.AllForms -> Res.string.search_chip_all_forms
        SearchLevel.Root, SearchLevel.NearSpelling -> Res.string.search_chip_root
    },
    format.digits(count),
)

/** The link to the next wider step: «وسّع البحث» (affixes), «ابحث بكل الصيغ», «ابحث بالجذر». */
private fun widerLabel(level: SearchLevel): StringResource = when (level) {
    SearchLevel.AllWords -> Res.string.search_wider_all_words
    SearchLevel.AllForms -> Res.string.search_wider_all_forms
    SearchLevel.Root, SearchLevel.AsWritten, SearchLevel.NearSpelling -> Res.string.search_wider_root
}

/**
 * A result: the full verse with every match highlighted and the Mushaf's own end mark, then where it is: «السورة ٢ ،
 * البقرة ، الصفحة ٤٢ ، الجزء ٣» (owner, 2026-12-03). Tapping opens it in the Mushaf.
 */
@Composable
private fun Result(found: FoundAyah, format: AppFormatter, onIntent: (SearchIntent) -> Unit) {
    val key = found.ayah.key
    VerseCard(
        ref = null,
        words = found.ayah.words.filterNot { it.isAyahEnd }.map { it.text },
        highlighted = found.highlighted,
        marker = found.ayah.words.lastOrNull { it.isAyahEnd }?.text,
        details = format.parts(
            stringResource(Res.string.search_surah_number, format.digits(key.surah)),
            found.surahName,
            stringResource(Res.string.search_page, format.digits(found.ayah.page)),
            stringResource(Res.string.search_juz, format.digits(found.juz)),
        ),
        onClick = { onIntent(SearchIntent.OpenAyah(key.toString())) },
    )
}

@Composable
private fun Nothing() {
    Box(Modifier.fillMaxWidth().padding(top = Space.s24)) {
        EmptyState(
            title = stringResource(Res.string.search_nothing),
            body = stringResource(Res.string.search_nothing_hint),
            action = null,
            onAction = {},
        )
    }
}

@Composable
private fun Failed(onIntent: (SearchIntent) -> Unit) {
    EmptyState(
        title = stringResource(Res.string.search_error),
        body = null,
        action = stringResource(Res.string.quran_retry),
        onAction = { onIntent(SearchIntent.Submit) },
    )
}

/** «موضع واحد»، «موضعان»، «٣ مواضع»، «١٢ موضعًا». */
private val Places = Plural(
    Res.string.search_places_zero,
    Res.string.search_places_one,
    Res.string.search_places_two,
    Res.string.search_places_few,
    Res.string.search_places_many,
    Res.string.search_places_other,
)
