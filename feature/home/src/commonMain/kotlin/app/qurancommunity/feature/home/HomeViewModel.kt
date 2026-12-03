package app.qurancommunity.feature.home

import androidx.lifecycle.viewModelScope
import app.qurancommunity.core.common.AppClock
import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.common.DispatcherProvider
import app.qurancommunity.core.domain.GetMoonToday
import app.qurancommunity.core.domain.GetReadingWeek
import app.qurancommunity.core.domain.GetTilawaToday
import app.qurancommunity.core.domain.PickTadhkira
import app.qurancommunity.core.model.Place
import app.qurancommunity.core.navigation.DiyaaKey
import app.qurancommunity.core.navigation.DoorsKey
import app.qurancommunity.core.navigation.HizbKey
import app.qurancommunity.core.navigation.MoonKey
import app.qurancommunity.core.navigation.MushafKey
import app.qurancommunity.core.navigation.MushafSearchKey
import app.qurancommunity.core.platform.LocationPermission
import app.qurancommunity.core.platform.LocationProvider
import app.qurancommunity.core.ui.ScreenState
import app.qurancommunity.core.ui.ScreenViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(
    private val getMoon: GetMoonToday,
    private val getTilawa: GetTilawaToday,
    private val pickTadhkira: PickTadhkira,
    private val getWeek: GetReadingWeek,
    private val location: LocationProvider,
    private val clock: AppClock,
    private val dispatchers: DispatcherProvider,
) : ScreenViewModel<HomeUiState, HomeIntent, HomeEffect>(HomeUiState()) {

    private var tilawaJob: Job? = null

    init {
        setState { copy(today = clock.today()) }
        viewModelScope.launch { loadMoon() }
        followTilawa()
        viewModelScope.launch { getWeek().collect { week -> setState { copy(week = week) } } }
    }

    override fun handle(intent: HomeIntent) = when (intent) {
        HomeIntent.Shown -> {
            viewModelScope.launch { loadTadhkira() }
            Unit
        }
        HomeIntent.Hidden -> {
            viewModelScope.launch { pickTadhkira.leave() }
            Unit
        }
        HomeIntent.OpenSearch -> sendEffect(HomeEffect.OpenElsewhere(listOf(MushafSearchKey())))
        HomeIntent.OpenMoon -> sendEffect(HomeEffect.Navigate(MoonKey))
        HomeIntent.OpenTilawa -> openTilawa()
        HomeIntent.OpenTadhkira -> openTadhkira()
        HomeIntent.OpenStudy -> sendEffect(HomeEffect.Navigate(DoorsKey))
        HomeIntent.OpenDiyaa -> sendEffect(HomeEffect.Navigate(DiyaaKey))
        HomeIntent.Retry -> {
            followTilawa()
            viewModelScope.launch { loadTadhkira() }
            Unit
        }
    }

    /** The moon at once without a place, then «الليلة n» when an approximate location is allowed. */
    private suspend fun loadMoon() {
        val withoutPlace = withContext(dispatchers.default) { getMoon(null) }
        setState { copy(moon = withoutPlace) }
        if (location.permission() != LocationPermission.Granted) return
        val point = (location.currentApproximate() as? AppResult.Success)?.value ?: return
        val withPlace = withContext(dispatchers.default) { getMoon(Place(point.latitude, point.longitude)) }
        setState { copy(moon = withPlace) }
    }

    private fun followTilawa() {
        tilawaJob?.cancel()
        tilawaJob = viewModelScope.launch {
            getTilawa().collect { result ->
                val tilawa = when (result) {
                    is AppResult.Success -> ScreenState.Content(result.value)
                    is AppResult.Failure -> ScreenState.fromError(result.error)
                }
                setState { copy(tilawa = tilawa) }
            }
        }
    }

    private suspend fun loadTadhkira() {
        val tadhkira = when (val result = pickTadhkira()) {
            is AppResult.Success -> ScreenState.Content(result.value)
            is AppResult.Failure -> ScreenState.fromError(result.error)
        }
        setState { copy(tadhkira = tadhkira) }
    }

    /** The Hizb reading where it was left; after the last ayah, the next hizb. */
    private fun openTilawa() {
        val tilawa = (currentState.tilawa as? ScreenState.Content)?.data ?: return
        val hizb = if (tilawa.finished) tilawa.hizb % HIZBS + 1 else tilawa.hizb
        sendEffect(HomeEffect.Navigate(HizbKey(hizb)))
    }

    /** The Mushaf at the verse, scrolled to it and highlighted (docs/specs/screens.md §1). */
    private fun openTadhkira() {
        val verse = (currentState.tadhkira as? ScreenState.Content)?.data?.verses?.firstOrNull() ?: return
        sendEffect(HomeEffect.Navigate(MushafKey(verseKey = verse.key.toString())))
    }

    private companion object {
        const val HIZBS = 60
    }
}
