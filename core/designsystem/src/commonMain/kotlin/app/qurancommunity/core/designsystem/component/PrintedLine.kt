package app.qurancommunity.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import app.qurancommunity.core.designsystem.AppTheme
import app.qurancommunity.core.designsystem.tokens.Border
import app.qurancommunity.core.designsystem.tokens.Radius
import app.qurancommunity.core.designsystem.tokens.Space

/** A line of a printed Mushaf page, as the layout gives it. */
sealed interface PrintedLine {
    /** Words in order; [highlighted] holds the indices shown in `accent`; a [centered] line is not justified. */
    data class Words(val words: List<String>, val centered: Boolean, val highlighted: Set<Int> = emptySet()) :
        PrintedLine

    /** The basmala on its own line, centred and not numbered. */
    data class Basmala(val words: List<String>) : PrintedLine

    /** A surah's start: its name and «مكية ، ٣٠ آية ، ترتيبها في المصحف ٦٧» in one framed line. */
    data class Band(val name: String, val details: String) : PrintedLine
}

/**
 * A printed Mushaf page (design v8 C2), right to left whatever the interface language (ADR 0014): the lines fill the
 * page from top to bottom, each full line justified edge to edge as in the printed Mushaf, centred lines centred. The
 * type is the largest at which every line fits the width and all the lines fit the height, measured for this page.
 * Words are the text the caller draws them with (the page's own font, or Digital Khatt, ADR 0013).
 */
@Composable
fun PrintedPage(lines: List<PrintedLine>, modifier: Modifier = Modifier, spoken: String? = null) {
    val base = AppTheme.text.quranCard.copy(color = AppTheme.colors.text, textDirection = TextDirection.Rtl)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val described = if (spoken != null) Modifier.semantics { contentDescription = spoken } else Modifier
        BoxWithConstraints(modifier.fillMaxSize().then(described)) {
            val widthPx = constraints.maxWidth
            val heightPx = constraints.maxHeight
            val style = remember(lines, widthPx, heightPx, base, density) {
                val gap = with(density) { Space.s4.toPx() }
                val widest = lines.maxOf { line ->
                    when (line) {
                        is PrintedLine.Words -> line.words.sumOf { measurer.measure(it, base).size.width } +
                            gap * (line.words.size - 1)
                        is PrintedLine.Basmala -> line.words.sumOf { measurer.measure(it, base).size.width } +
                            gap * (line.words.size - 1)
                        is PrintedLine.Band -> 0
                    }.toFloat()
                }.coerceAtLeast(1f)
                val lineHeight = measurer.measure("ب", base).size.height.toFloat()
                val scale = minOf(widthPx / widest, heightPx / (lineHeight * lines.size.coerceAtLeast(1)))
                base.copy(fontSize = base.fontSize * scale, lineHeight = base.lineHeight * scale)
            }
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                lines.forEach { line ->
                    when (line) {
                        is PrintedLine.Words -> WordsLine(line.words, line.centered, line.highlighted, style)
                        is PrintedLine.Basmala -> WordsLine(line.words, centered = true, emptySet(), style)
                        is PrintedLine.Band -> BandLine(line)
                    }
                }
            }
        }
    }
}

@Composable
private fun WordsLine(words: List<String>, centered: Boolean, highlighted: Set<Int>, style: TextStyle) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (centered) {
            Arrangement.spacedBy(Space.s4, Alignment.CenterHorizontally)
        } else {
            Arrangement.SpaceBetween
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        words.forEachIndexed { index, word ->
            val color = if (index in highlighted) AppTheme.colors.accent else AppTheme.colors.text
            BasicText(word, style = style.copy(color = color), maxLines = 1)
        }
    }
}

/**
 * The surah band within the page (design v8 §6 SurahBand), one framed line where the layout gives it one; with large
 * text the details wrap under the name rather than being cut.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BandLine(band: PrintedLine.Band) {
    val colors = AppTheme.colors
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .border(Border.hairline, colors.lineStrong, RoundedCornerShape(Radius.m))
            .padding(horizontal = Space.s12, vertical = Space.s4),
        horizontalArrangement = Arrangement.spacedBy(Space.s8, Alignment.CenterHorizontally),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            band.name,
            style = AppTheme.text.subhead.copy(color = colors.text, textAlign = TextAlign.Center),
            modifier = Modifier.semantics { heading() },
            maxLines = 1,
        )
        BasicText(band.details, style = AppTheme.text.meta.copy(color = colors.textMuted, textAlign = TextAlign.Center))
    }
}
