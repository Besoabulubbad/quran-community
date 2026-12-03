package app.qurancommunity.feature.home

import app.qurancommunity.core.testing.verifySnapshots
import kotlin.test.Test

class HomeScreenshotsIos {
    @Test
    fun screenshots() = verifySnapshots(homeSnapshots)
}
