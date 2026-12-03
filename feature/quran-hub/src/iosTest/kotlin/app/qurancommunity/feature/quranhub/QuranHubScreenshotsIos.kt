package app.qurancommunity.feature.quranhub

import app.qurancommunity.core.testing.verifySnapshots
import kotlin.test.Test

class QuranHubScreenshotsIos {
    @Test
    fun screenshots() = verifySnapshots(quranHubSnapshots)
}
