package app.qurancommunity.feature.mushaf

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.qurancommunity.core.designsystem.AppTheme
import app.qurancommunity.core.designsystem.component.SegmentedControl
import app.qurancommunity.core.domain.MushafFonts
import app.qurancommunity.core.domain.PageMargins
import app.qurancommunity.core.domain.PageTheme
import app.qurancommunity.core.localization.AppFormatter
import app.qurancommunity.core.model.MushafStyle
import app.qurancommunity.feature.mushaf.resources.Res
import app.qurancommunity.feature.mushaf.resources.reader_margins
import app.qurancommunity.feature.mushaf.resources.reader_margins_narrow
import app.qurancommunity.feature.mushaf.resources.reader_margins_normal
import app.qurancommunity.feature.mushaf.resources.reader_settings
import app.qurancommunity.feature.mushaf.resources.reader_style
import app.qurancommunity.feature.mushaf.resources.reader_style_fine
import app.qurancommunity.feature.mushaf.resources.reader_style_fine_note
import app.qurancommunity.feature.mushaf.resources.reader_style_printed
import app.qurancommunity.feature.mushaf.resources.reader_style_printed_note
import app.qurancommunity.feature.mushaf.resources.reader_style_size
import app.qurancommunity.feature.mushaf.resources.reader_style_tajweed
import app.qurancommunity.feature.mushaf.resources.reader_style_tajweed_note
import app.qurancommunity.feature.mushaf.resources.reader_theme
import app.qurancommunity.feature.mushaf.resources.reader_theme_dark
import app.qurancommunity.feature.mushaf.resources.reader_theme_light
import app.qurancommunity.feature.mushaf.resources.reader_theme_system
import org.jetbrains.compose.resources.stringResource

/**
 * «إعدادات القراءة» (ADR 0023): the Mushaf's letters (المطبوع، الأرق، التجويد) with what each is and its download size,
 * the margins, and the page's theme. Every change applies at once; a new style's pages switch as they arrive.
 */
@Composable
internal fun ReadingSettingsSheet(look: ReadingLook, format: AppFormatter, onChoose: (ReadingChoice) -> Unit) {
    val colors = AppTheme.colors
    BasicText(
        stringResource(Res.string.reader_settings),
        style = AppTheme.text.title.copy(color = colors.text),
        modifier = Modifier.semantics { heading() },
    )

    Label(stringResource(Res.string.reader_style))
    val styles = MushafStyle.entries
    SegmentedControl(
        options = listOf(
            stringResource(Res.string.reader_style_printed),
            stringResource(Res.string.reader_style_fine),
            stringResource(Res.string.reader_style_tajweed),
        ),
        selected = styles.indexOf(look.style),
        onSelect = { onChoose(ReadingChoice.Style(styles[it])) },
        modifier = Modifier.fillMaxWidth(),
    )
    val note = when (look.style) {
        MushafStyle.Printed -> Res.string.reader_style_printed_note
        MushafStyle.Fine -> Res.string.reader_style_fine_note
        MushafStyle.Tajweed -> Res.string.reader_style_tajweed_note
    }
    val megabytes = MushafFonts.totalBytes(look.style) / BYTES_PER_MEGABYTE
    BasicText(
        format.parts(stringResource(note), stringResource(Res.string.reader_style_size, format.digits(megabytes))),
        style = AppTheme.text.bodyS.copy(color = colors.textMuted),
    )

    Label(stringResource(Res.string.reader_margins))
    val margins = PageMargins.entries
    SegmentedControl(
        options = listOf(
            stringResource(Res.string.reader_margins_narrow),
            stringResource(Res.string.reader_margins_normal),
        ),
        selected = margins.indexOf(look.margins),
        onSelect = { onChoose(ReadingChoice.Margins(margins[it])) },
        modifier = Modifier.fillMaxWidth(),
    )

    Label(stringResource(Res.string.reader_theme))
    val themes = PageTheme.entries
    SegmentedControl(
        options = listOf(
            stringResource(Res.string.reader_theme_system),
            stringResource(Res.string.reader_theme_light),
            stringResource(Res.string.reader_theme_dark),
        ),
        selected = themes.indexOf(look.theme),
        onSelect = { onChoose(ReadingChoice.Theme(themes[it])) },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Label(text: String) {
    BasicText(
        text,
        style = AppTheme.text.subhead.copy(color = AppTheme.colors.text),
        modifier = Modifier.semantics { heading() },
    )
}

internal const val BYTES_PER_MEGABYTE = 1024L * 1024
