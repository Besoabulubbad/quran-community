package app.qurancommunity.feature.mushaf

import app.qurancommunity.core.domain.ReaderPage
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.navigation.AppNavKey
import app.qurancommunity.core.ui.ScreenState
import app.qurancommunity.core.ui.UiEffect
import app.qurancommunity.core.ui.UiIntent
import app.qurancommunity.core.ui.UiState

/**
 * The reader (design v8 C2). [opening] is where it opens (null until known); [pages] holds the pages loaded so far,
 * each with its own state; [highlight] is the verse a jump landed on, shown in `accent` on its page.
 */
data class MushafUiState(
    val opening: Int? = null,
    val current: Int? = null,
    val pages: Map<Int, ScreenState<ReaderPage>> = emptyMap(),
    val highlight: AyahKey? = null,
    val failed: Boolean = false,
) : UiState

sealed interface MushafIntent : UiIntent {
    /** [page] is on screen; [turned] when the reader swiped to it (it then becomes the reading's place). */
    data class Shown(val page: Int, val turned: Boolean) : MushafIntent
    data class Retry(val page: Int) : MushafIntent
    data object Back : MushafIntent
    data object OpenIndex : MushafIntent
    data object OpenSearch : MushafIntent
}

sealed interface MushafEffect : UiEffect {
    data object Back : MushafEffect
    data class OpenElsewhere(val path: List<AppNavKey>) : MushafEffect
}
