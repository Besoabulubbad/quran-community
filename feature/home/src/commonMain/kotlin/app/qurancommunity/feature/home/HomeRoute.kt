package app.qurancommunity.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.qurancommunity.core.navigation.Navigator
import app.qurancommunity.core.ui.CollectEffects
import org.koin.compose.viewmodel.koinViewModel

/** الذكر with its ViewModel and navigation; [HomeScreen] is the stateless part. */
@Composable
fun HomeRoute(navigator: Navigator, viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(HomeIntent.Shown)
        onPauseOrDispose { viewModel.onIntent(HomeIntent.Hidden) }
    }
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is HomeEffect.Navigate -> navigator.goTo(effect.key)
            is HomeEffect.OpenElsewhere -> navigator.resetTo(effect.path)
        }
    }
    HomeScreen(state = state, onIntent = viewModel::onIntent)
}
