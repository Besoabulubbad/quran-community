package app.qurancommunity.feature.quranhub

import app.qurancommunity.core.domain.AyahHit
import app.qurancommunity.core.domain.FoundAyah
import app.qurancommunity.core.domain.SearchAnswer
import app.qurancommunity.core.domain.SearchLevel
import app.qurancommunity.core.navigation.AppNavKey
import app.qurancommunity.core.ui.UiEffect
import app.qurancommunity.core.ui.UiIntent
import app.qurancommunity.core.ui.UiState

/**
 * Search in القرآن (design v8 C4–C6). Before typing: the recent searches. While typing: live results. [answer] is the
 * smart search; [level] the step on screen (the one it stopped at, or a chip the reader chose) with its [hits];
 * [shown] the ones loaded so far, a page at a time.
 */
data class SearchUiState(
    val query: String = "",
    val recent: List<String> = emptyList(),
    val answer: SearchAnswer? = null,
    val level: SearchLevel? = null,
    val hits: List<AyahHit> = emptyList(),
    val shown: List<FoundAyah> = emptyList(),
    val typing: Boolean = false,
    val failed: Boolean = false,
) : UiState {
    val hasMore: Boolean get() = shown.size < hits.size
}

sealed interface SearchIntent : UiIntent {
    data class Type(val text: String) : SearchIntent
    data object Submit : SearchIntent
    data class Pick(val text: String) : SearchIntent
    data object ForgetRecent : SearchIntent
    data class ShowLevel(val level: SearchLevel) : SearchIntent
    data object More : SearchIntent
    data class OpenAyah(val verseKey: String) : SearchIntent
    data object OpenPlace : SearchIntent
    data object Back : SearchIntent
}

sealed interface SearchEffect : UiEffect {
    data class Navigate(val key: AppNavKey) : SearchEffect
    data object Back : SearchEffect
}
