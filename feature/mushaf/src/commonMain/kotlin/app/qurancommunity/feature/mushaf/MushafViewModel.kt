package app.qurancommunity.feature.mushaf

import androidx.lifecycle.viewModelScope
import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.domain.ReadMushaf
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.MushafPage
import app.qurancommunity.core.navigation.MushafKey
import app.qurancommunity.core.navigation.MushafSearchKey
import app.qurancommunity.core.navigation.QuranHubKey
import app.qurancommunity.core.ui.ScreenState
import app.qurancommunity.core.ui.ScreenViewModel
import kotlinx.coroutines.launch

/**
 * Opens at the key's verse or page, or where the Mushaf reading was left (docs/specs/screens.md §4). Pages load around
 * the one on screen. A page the reader turned to becomes the reading's place; the opening page of a jump does not.
 */
class MushafViewModel(
    private val key: MushafKey,
    private val reader: ReadMushaf,
) : ScreenViewModel<MushafUiState, MushafIntent, MushafEffect>(MushafUiState()) {

    init {
        open()
    }

    override fun handle(intent: MushafIntent) = when (intent) {
        is MushafIntent.Shown -> shown(intent.page, intent.turned)
        is MushafIntent.Retry -> load(intent.page, force = true)
        MushafIntent.Back -> sendEffect(MushafEffect.Back)
        MushafIntent.OpenIndex -> sendEffect(MushafEffect.OpenElsewhere(listOf(QuranHubKey)))
        MushafIntent.OpenSearch -> sendEffect(MushafEffect.OpenElsewhere(listOf(MushafSearchKey())))
    }

    private fun open() {
        viewModelScope.launch {
            val verse = key.verseKey?.let(::parseVerse)
            when (val start = reader.start(key.page, verse)) {
                is AppResult.Success -> {
                    val (page, verse) = start.value
                    setState { copy(opening = page, current = page, highlight = verse) }
                    around(start.value.page)
                }
                is AppResult.Failure -> setState { copy(failed = true) }
            }
        }
    }

    private fun shown(page: Int, turned: Boolean) {
        setState { copy(current = page) }
        around(page)
        if (!turned) return
        viewModelScope.launch {
            val loaded = (currentState.pages[page] as? ScreenState.Content)?.data ?: return@launch
            reader.read(loaded)
        }
    }

    /** The page on screen and its neighbours, so a swipe never shows an empty page. */
    private fun around(page: Int) {
        for (near in page - 1..page + 1) if (near in 1..MushafPage.COUNT) load(near)
    }

    private fun load(page: Int, force: Boolean = false) {
        val known = currentState.pages[page]
        if (!force && (known is ScreenState.Content || known is ScreenState.Loading)) return
        setState { copy(pages = pages + (page to ScreenState.Loading)) }
        viewModelScope.launch {
            val state = when (val result = reader.page(page)) {
                is AppResult.Success -> ScreenState.Content(result.value)
                is AppResult.Failure -> ScreenState.fromError(result.error)
            }
            setState { copy(pages = pages + (page to state)) }
        }
    }

    private fun parseVerse(text: String): AyahKey? =
        text.split(':').mapNotNull { it.toIntOrNull() }.takeIf { it.size == 2 }?.let { AyahKey(it[0], it[1]) }
}
