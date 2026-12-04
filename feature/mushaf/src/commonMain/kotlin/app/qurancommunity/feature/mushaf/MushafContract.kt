package app.qurancommunity.feature.mushaf

import app.qurancommunity.core.domain.AyahAbout
import app.qurancommunity.core.domain.FontsProgress
import app.qurancommunity.core.domain.PageMargins
import app.qurancommunity.core.domain.PageTheme
import app.qurancommunity.core.domain.ReaderPage
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.MushafStyle
import app.qurancommunity.core.model.PageFont
import app.qurancommunity.core.model.SurahNameFont
import app.qurancommunity.core.navigation.AppNavKey
import app.qurancommunity.core.ui.ScreenState
import app.qurancommunity.core.ui.UiEffect
import app.qurancommunity.core.ui.UiIntent
import app.qurancommunity.core.ui.UiState

/**
 * The reader (design v8 C2). [opening] is where it opens (null until known); [pages] holds the pages loaded so far,
 * each with its own state; [highlight] is the verse a jump landed on, shown in `accent` on its page.
 */
data class MushafUiState(
    val opening: Int? = null,
    val current: Int? = null,
    val pages: Map<Int, ScreenState<ReaderPage>> = emptyMap(),
    val highlight: AyahKey? = null,
    val failed: Boolean = false,
    val selected: AyahKey? = null,
    val about: AyahAbout? = null,
    val saved: Boolean = false,
    val notice: Notice? = null,
    val fonts: Map<Int, PageFont> = emptyMap(),
    val fontsProgress: FontsProgress? = null,
    val askMobileData: Boolean = false,
    val surahNames: SurahNameFont? = null,
    val settingsOpen: Boolean = false,
    val look: ReadingLook = ReadingLook(),
) : UiState

/** The reading settings as chosen (ADR 0023): the letters' style, the margins and the page's theme. */
data class ReadingLook(
    val style: MushafStyle = MushafStyle.Printed,
    val margins: PageMargins = PageMargins.Narrow,
    val theme: PageTheme = PageTheme.System,
)

/** One reading setting changed in «إعدادات القراءة». */
sealed interface ReadingChoice {
    data class Style(val style: MushafStyle) : ReadingChoice
    data class Margins(val margins: PageMargins) : ReadingChoice
    data class Theme(val theme: PageTheme) : ReadingChoice
}

/** The short confirmation after an action (design v8 §6 Toast). */
enum class Notice { Saved, Removed, Copied }

sealed interface MushafIntent : UiIntent {
    /** [page] is on screen; [turned] when the reader swiped to it (it then becomes the reading's place). */
    data class Shown(val page: Int, val turned: Boolean) : MushafIntent
    data class Retry(val page: Int) : MushafIntent
    data object Back : MushafIntent
    data object OpenIndex : MushafIntent
    data object OpenSearch : MushafIntent

    /** A word was tapped: its whole ayah is selected and the ayah sheet opens (design v8 C3; word tap is off). */
    data class TapWord(val page: Int, val line: Int, val word: Int) : MushafIntent
    data object CloseSheet : MushafIntent
    data object ToggleSave : MushafIntent
    data class Share(val text: String) : MushafIntent
    data class Copy(val text: String) : MushafIntent
    data object Ask : MushafIntent
    data object NoticeShown : MushafIntent

    /** «إعدادات القراءة» opens, closes, or one of its settings changes. */
    sealed interface Reading : MushafIntent
    data class Settings(val open: Boolean) : Reading
    data class Choose(val choice: ReadingChoice) : Reading

    /** The one-time question about downloading the Mushaf's fonts on mobile data (ADR 0013). */
    data class AnswerMobileData(val allow: Boolean) : Reading
}

sealed interface MushafEffect : UiEffect {
    data object Back : MushafEffect
    data class OpenElsewhere(val path: List<AppNavKey>) : MushafEffect
    data class Share(val text: String) : MushafEffect
    data class Copy(val text: String) : MushafEffect
}
