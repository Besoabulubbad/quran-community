package app.qurancommunity.feature.mushaf

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.qurancommunity.core.navigation.MushafKey
import app.qurancommunity.core.navigation.Navigator
import app.qurancommunity.core.ui.CollectEffects
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The reader with its ViewModel and navigation; [MushafScreen] is the stateless part. */
@Composable
fun MushafRoute(key: MushafKey, navigator: Navigator) {
    val viewModel: MushafViewModel = koinViewModel { parametersOf(key) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            MushafEffect.Back -> navigator.back()
            is MushafEffect.OpenElsewhere -> navigator.resetTo(effect.path)
        }
    }
    MushafScreen(state = state, onIntent = viewModel::onIntent)
}
