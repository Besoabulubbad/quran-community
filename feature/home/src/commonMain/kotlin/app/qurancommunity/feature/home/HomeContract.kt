package app.qurancommunity.feature.home

import app.qurancommunity.core.domain.MoonToday
import app.qurancommunity.core.domain.ReadingWeek
import app.qurancommunity.core.domain.Tadhkira
import app.qurancommunity.core.domain.TilawaToday
import app.qurancommunity.core.navigation.AppNavKey
import app.qurancommunity.core.ui.ScreenState
import app.qurancommunity.core.ui.UiEffect
import app.qurancommunity.core.ui.UiIntent
import app.qurancommunity.core.ui.UiState
import kotlinx.datetime.LocalDate

/**
 * الذكر (design v8 A1). Each part loads on its own: [moon] is computed at once (the lunar night joins when the place
 * is known), [tilawa] and [week] follow the reader, [tadhkira] is picked per visit. Everything is on the device.
 */
data class HomeUiState(
    val today: LocalDate? = null,
    val moon: MoonToday? = null,
    val tilawa: ScreenState<TilawaToday> = ScreenState.Loading,
    val tadhkira: ScreenState<Tadhkira> = ScreenState.Loading,
    val week: ReadingWeek? = null,
) : UiState

sealed interface HomeIntent : UiIntent {
    /** الذكر came to the foreground: a new visit may bring a new تذكرة. */
    data object Shown : HomeIntent

    /** الذكر left the foreground. */
    data object Hidden : HomeIntent

    data object OpenSearch : HomeIntent
    data object OpenMoon : HomeIntent
    data object OpenTilawa : HomeIntent
    data object OpenTadhkira : HomeIntent
    data object OpenStudy : HomeIntent
    data object OpenDiyaa : HomeIntent
    data object Retry : HomeIntent
}

sealed interface HomeEffect : UiEffect {
    /** Push [key] on الذكر's own stack. */
    data class Navigate(val key: AppNavKey) : HomeEffect

    /** Open [path] in the tab it belongs to (search lives in القرآن). */
    data class OpenElsewhere(val path: List<AppNavKey>) : HomeEffect
}
