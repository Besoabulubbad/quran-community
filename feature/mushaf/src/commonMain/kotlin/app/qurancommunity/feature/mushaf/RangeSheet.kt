package app.qurancommunity.feature.mushaf

import androidx.compose.runtime.Composable
import app.qurancommunity.core.designsystem.component.AyahAction
import app.qurancommunity.core.designsystem.component.AyahSheet
import app.qurancommunity.core.designsystem.icon.AppIcon
import app.qurancommunity.core.domain.Passage
import app.qurancommunity.core.localization.AppFormatter
import app.qurancommunity.feature.mushaf.resources.Res
import app.qurancommunity.feature.mushaf.resources.reader_copy
import app.qurancommunity.feature.mushaf.resources.reader_range_hint
import app.qurancommunity.feature.mushaf.resources.reader_range_ref
import app.qurancommunity.feature.mushaf.resources.reader_range_title
import app.qurancommunity.feature.mushaf.resources.reader_range_title_across
import app.qurancommunity.feature.mushaf.resources.reader_share
import app.qurancommunity.feature.mushaf.resources.reader_share_ref
import app.qurancommunity.feature.mushaf.resources.reader_sheet_title
import org.jetbrains.compose.resources.stringResource

/**
 * The sheet for ayahs chosen by long presses: «البقرة ٢–٥» (or «البقرة ٢٨٦ – آل عمران ٣» across surahs), with شارك and
 * انسخ, which carry every ayah's words from the text in order, then the reference. After the first press it names the
 * one ayah and says how to extend it.
 */
@Composable
internal fun RangeSheet(passage: Passage, waiting: Boolean, format: AppFormatter, onIntent: (MushafIntent) -> Unit) {
    val from = passage.from
    val to = passage.to
    val first = passage.names.getValue(from.surah)
    val last = passage.names.getValue(to.surah)
    val title = when {
        from == to -> stringResource(Res.string.reader_sheet_title, first, format.digits(from.ayah))
        from.surah == to.surah ->
            stringResource(Res.string.reader_range_title, first, format.digits(from.ayah), format.digits(to.ayah))
        else -> stringResource(
            Res.string.reader_range_title_across,
            first,
            format.digits(from.ayah),
            last,
            format.digits(to.ayah),
        )
    }
    val reference = when {
        from == to -> stringResource(Res.string.reader_share_ref, first, format.digits(from.ayah))
        from.surah == to.surah ->
            stringResource(Res.string.reader_range_ref, first, format.digits(from.ayah), format.digits(to.ayah))
        else -> title
    }
    val text = passage.ayahs.joinToString(" ") { ayah -> ayah.words.joinToString(" ") { it.text } } + "\n" + reference
    AyahSheet(
        title = title,
        actions = listOf(
            AyahAction(AppIcon.Share, stringResource(Res.string.reader_share), { onIntent(MushafIntent.Share(text)) }),
            AyahAction(AppIcon.Copy, stringResource(Res.string.reader_copy), { onIntent(MushafIntent.Copy(text)) }),
        ),
        ask = null,
        doors = if (waiting) stringResource(Res.string.reader_range_hint) else null,
    )
}
