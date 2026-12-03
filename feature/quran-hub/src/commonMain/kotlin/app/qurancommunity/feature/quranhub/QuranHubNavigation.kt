package app.qurancommunity.feature.quranhub

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.qurancommunity.core.domain.PlaceWords
import app.qurancommunity.core.navigation.MushafSearchKey
import app.qurancommunity.core.navigation.Navigator
import app.qurancommunity.core.navigation.QuranHubKey
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** القرآن's destinations: the index (the tab's root) and search. */
fun EntryProviderScope<NavKey>.quranHubEntries(navigator: Navigator) {
    entry<QuranHubKey> { QuranIndexRoute(navigator) }
    entry<MushafSearchKey> { key -> SearchRoute(key.query, navigator) }
}

/** Koin module: the index and search ViewModels. */
val quranHubModule: Module = module {
    viewModelOf(::QuranIndexViewModel)
    viewModel { (query: String?, words: PlaceWords) -> SearchViewModel(query, words, get(), get()) }
}
