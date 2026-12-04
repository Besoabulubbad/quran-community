package app.qurancommunity.feature.mushaf

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.qurancommunity.core.navigation.MushafKey
import app.qurancommunity.core.navigation.Navigator
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** The reader's destination: the Mushaf at a page or a verse. */
fun EntryProviderScope<NavKey>.mushafEntries(navigator: Navigator) {
    entry<MushafKey> { key -> MushafRoute(key, navigator) }
}

/** Koin module: the reader's ViewModel, keyed by where it opens. */
val mushafModule: Module = module {
    viewModel { (key: MushafKey) -> MushafViewModel(key, get(), get(), get(), get(), get(), get()) }
}
