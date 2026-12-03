package app.qurancommunity.feature.mushaf

import app.qurancommunity.core.designsystem.preview.PreviewVariant
import app.qurancommunity.core.testing.ScreenshotSuite
import app.qurancommunity.core.testing.SnapshotCase
import org.robolectric.ParameterizedRobolectricTestRunner

class MushafScreenshots(case: SnapshotCase, variant: PreviewVariant) : ScreenshotSuite(case, variant) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}[{1}]")
        fun parameters() = screenshotParameters(mushafSnapshots)
    }
}
