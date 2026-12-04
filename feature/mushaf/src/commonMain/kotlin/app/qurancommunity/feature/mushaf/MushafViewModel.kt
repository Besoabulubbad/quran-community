package app.qurancommunity.feature.mushaf

import androidx.lifecycle.viewModelScope
import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.domain.AyahActions
import app.qurancommunity.core.domain.MobileData
import app.qurancommunity.core.domain.MushafFonts
import app.qurancommunity.core.domain.ReadMushaf
import app.qurancommunity.core.domain.ReaderSettings
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.MushafLine
import app.qurancommunity.core.model.MushafPage
import app.qurancommunity.core.navigation.CommunityKey
import app.qurancommunity.core.navigation.ComposeKey
import app.qurancommunity.core.navigation.MushafKey
import app.qurancommunity.core.navigation.MushafSearchKey
import app.qurancommunity.core.navigation.QuranHubKey
import app.qurancommunity.core.platform.NetworkInfo
import app.qurancommunity.core.ui.ScreenState
import app.qurancommunity.core.ui.ScreenViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Opens at the key's verse or page, or where the Mushaf reading was left (docs/specs/screens.md §4). Pages load around
 * the one on screen. A page the reader turned to becomes the reading's place; the opening page of a jump does not.
 */
class MushafViewModel(
    private val key: MushafKey,
    private val reader: ReadMushaf,
    private val actions: AyahActions,
    private val mushafFonts: MushafFonts,
    private val network: NetworkInfo,
    private val settings: ReaderSettings,
) : ScreenViewModel<MushafUiState, MushafIntent, MushafEffect>(MushafUiState()) {

    private var savedJob: Job? = null
    private val fontJobs = mutableMapOf<Int, Job>()

    init {
        open()
        viewModelScope.launch { mushafFonts.progress.collect { setState { copy(fontsProgress = it) } } }
        viewModelScope.launch { askAboutMobileData() }
        // Every surah's basmala is drawn in page 1's font (the printed basmala), so page 1 is followed from the start.
        followFont(BASMALA_PAGE)
        viewModelScope.launch { mushafFonts.surahNames().collect { setState { copy(surahNames = it) } } }
        viewModelScope.launch {
            combine(mushafFonts.style, settings.margins, settings.theme, ::ReadingLook)
                .collect { setState { copy(look = it) } }
        }
    }

    override fun handle(intent: MushafIntent) = when (intent) {
        is MushafIntent.Shown -> shown(intent.page, intent.turned)
        is MushafIntent.Retry -> load(intent.page, force = true)
        MushafIntent.Back -> sendEffect(MushafEffect.Back)
        MushafIntent.OpenIndex -> sendEffect(MushafEffect.OpenElsewhere(listOf(QuranHubKey)))
        MushafIntent.OpenSearch -> sendEffect(MushafEffect.OpenElsewhere(listOf(MushafSearchKey())))
        is MushafIntent.TapWord -> tap(intent.page, intent.line, intent.word)
        MushafIntent.CloseSheet -> close()
        MushafIntent.ToggleSave -> toggleSave()
        is MushafIntent.Share -> sendEffect(MushafEffect.Share(intent.text))
        is MushafIntent.Copy -> {
            sendEffect(MushafEffect.Copy(intent.text))
            setState { copy(notice = Notice.Copied) }
        }
        MushafIntent.Ask -> ask()
        MushafIntent.NoticeShown -> setState { copy(notice = null) }
        is MushafIntent.Reading -> reading(intent)
    }

    private fun reading(intent: MushafIntent.Reading) = when (intent) {
        is MushafIntent.Settings -> setState { copy(settingsOpen = intent.open) }
        is MushafIntent.Choose -> choose(intent.choice)
        is MushafIntent.AnswerMobileData -> {
            setState { copy(askMobileData = false) }
            viewModelScope.launch { mushafFonts.answer(intent.allow) }
            Unit
        }
    }

    /** A reading setting changed; a new font style starts its edition's download (on mobile data, after asking). */
    private fun choose(choice: ReadingChoice) {
        viewModelScope.launch {
            when (choice) {
                is ReadingChoice.Style -> {
                    mushafFonts.choose(choice.style)
                    askAboutMobileData()
                }
                is ReadingChoice.Margins -> settings.setMargins(choice.margins)
                is ReadingChoice.Theme -> settings.setTheme(choice.theme)
            }
        }
    }

    /** On mobile data, with the question never answered, ask once (ADR 0013); on Wi-Fi the download just runs. */
    private suspend fun askAboutMobileData() {
        if (network.metered() && mushafFonts.mobileData() == MobileData.NotAsked) {
            setState { copy(askMobileData = true) }
        }
    }

    /** Each loaded page follows its font: the fallback, then the exact font the moment it is on the device. */
    private fun followFont(page: Int) {
        if (fontJobs.containsKey(page)) return
        fontJobs[page] = viewModelScope.launch {
            mushafFonts.font(page).collect { font -> setState { copy(fonts = fonts + (page to font)) } }
        }
    }

    /** The tapped word's whole ayah is selected; the sheet opens with what it says about it. */
    private fun tap(page: Int, line: Int, word: Int) {
        val loaded = (currentState.pages[page] as? ScreenState.Content)?.data ?: return
        val words = loaded.page.lines.getOrNull(line) as? MushafLine.Words ?: return
        val key = words.words.getOrNull(word)?.ayah ?: return
        setState { copy(selected = key, about = null) }
        viewModelScope.launch {
            val about = (actions.about(key) as? AppResult.Success)?.value
            if (currentState.selected == key) setState { copy(about = about) }
        }
        savedJob?.cancel()
        savedJob = viewModelScope.launch { actions.saved(key).collect { saved -> setState { copy(saved = saved) } } }
    }

    private fun close() {
        savedJob?.cancel()
        setState { copy(selected = null, about = null) }
    }

    private fun toggleSave() {
        val key = currentState.selected ?: return
        viewModelScope.launch {
            val saved = actions.toggleSaved(key)
            setState { copy(notice = if (saved) Notice.Saved else Notice.Removed) }
        }
    }

    /** «اسأل عنها في المجتمع»: a question in المجتمع with this verse attached (design v8 B7). */
    private fun ask() {
        val key = currentState.selected ?: return
        close()
        val compose = ComposeKey(postType = QUESTION, verseKey = key.toString())
        sendEffect(MushafEffect.OpenElsewhere(listOf(CommunityKey, compose)))
    }

    private fun open() {
        viewModelScope.launch {
            val verse = key.verseKey?.let(::parseVerse)
            when (val start = reader.start(key.page, verse)) {
                is AppResult.Success -> {
                    val (page, verse) = start.value
                    setState { copy(opening = page, current = page, highlight = verse) }
                    around(start.value.page)
                }
                is AppResult.Failure -> setState { copy(failed = true) }
            }
        }
    }

    private fun shown(page: Int, turned: Boolean) {
        setState { copy(current = page) }
        around(page)
        if (!turned) return
        viewModelScope.launch {
            val loaded = (currentState.pages[page] as? ScreenState.Content)?.data ?: return@launch
            reader.read(loaded)
        }
    }

    /** The page on screen and its neighbours, so a swipe never shows an empty page. */
    private fun around(page: Int) {
        for (near in page - 1..page + 1) if (near in 1..MushafPage.COUNT) load(near)
    }

    private fun load(page: Int, force: Boolean = false) {
        val known = currentState.pages[page]
        if (!force && (known is ScreenState.Content || known is ScreenState.Loading)) return
        setState { copy(pages = pages + (page to ScreenState.Loading)) }
        viewModelScope.launch {
            val state = when (val result = reader.page(page)) {
                is AppResult.Success -> ScreenState.Content(result.value)
                is AppResult.Failure -> ScreenState.fromError(result.error)
            }
            setState { copy(pages = pages + (page to state)) }
            if (state is ScreenState.Content) followFont(page)
        }
    }

    companion object {
        /** The page whose font draws 1:1, the basmala every surah's start shows. */
        const val BASMALA_PAGE = 1
        private const val QUESTION = "question"
    }

    private fun parseVerse(text: String): AyahKey? =
        text.split(':').mapNotNull { it.toIntOrNull() }.takeIf { it.size == 2 }?.let { AyahKey(it[0], it[1]) }
}
