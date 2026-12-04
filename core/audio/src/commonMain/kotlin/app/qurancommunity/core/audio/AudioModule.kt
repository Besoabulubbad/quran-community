package app.qurancommunity.core.audio

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module

/** The platform's [AudioEngine]. */
internal expect val audioEngineModule: Module

/** Koin module: one [RecitationPlayer] for the app, over the platform engine. */
val audioModule: Module = module {
    includes(audioEngineModule)
    single<RecitationSource> { NotYetAvailableSource() }
    single { RecitationPlayer(get(), get(), CoroutineScope(SupervisorJob() + Dispatchers.Main)) }
}
