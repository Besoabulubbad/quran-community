package app.qurancommunity.feature.mushaf

import app.qurancommunity.core.testing.verifySnapshots
import kotlin.test.Test

class MushafScreenshotsIos {
    @Test
    fun screenshots() = verifySnapshots(mushafSnapshots)
}
