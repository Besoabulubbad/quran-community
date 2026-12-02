package app.qurancommunity.core.astronomy

import app.qurancommunity.core.astronomy.resources.Res
import org.koin.core.module.Module
import org.koin.dsl.module

/** Koin module: the [Sky] on Astronomy Engine, its notable moments, and the bundled city list. */
val astronomyModule: Module = module {
    single<Sky> { EngineSky() }
    single<NotableMoments> { EngineMoments(get()) }
    single<CityDirectory> { BundledCities { path -> Res.readBytes(path) } }
}
