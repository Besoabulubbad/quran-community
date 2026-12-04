package app.qurancommunity.core.audio

import app.qurancommunity.core.common.AppResult
import app.qurancommunity.core.model.AyahKey
import app.qurancommunity.core.model.PlayScope
import app.qurancommunity.core.model.PlaybackState
import app.qurancommunity.core.model.RecitationRepeat
import app.qurancommunity.core.model.SurahRecitation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Where a recitation comes from: one surah's file and its ayahs' timings (ADR 0007). */
interface RecitationSource {
    suspend fun surah(surah: Int): AppResult<SurahRecitation>
}

/** Where the engine is in the loaded file. */
data class EnginePosition(val ms: Long, val playing: Boolean, val ended: Boolean)

/**
 * The platform's audio player: Media3 behind a media session on Android (background playback and media controls,
 * ADR 0024), AVPlayer on iOS. It plays one file at a time; [RecitationPlayer] decides what and where.
 */
interface AudioEngine {
    suspend fun load(url: String, title: String)
    suspend fun play()
    suspend fun pause()
    suspend fun seekTo(ms: Long)
    suspend fun setSpeed(speed: Float)
    suspend fun position(): EnginePosition
    suspend fun stop()
}

/**
 * The recitation (design v8 MushafPlay, ADR 0007): plays one ayah («استمع») or from an ayah onwards («من هنا»),
 * following the timings to know the ayah being recited, repeating an ayah or the surah, and moving to the next surah
 * when one ends. Every surah is one file; the engine is asked where it is every [tickMs].
 */
class RecitationPlayer(
    private val source: RecitationSource,
    private val engine: AudioEngine,
    private val scope: CoroutineScope,
    private val tickMs: Long = TICK_MS,
) {
    private val playback = MutableStateFlow(PlaybackState())

    val state: StateFlow<PlaybackState> = playback.asStateFlow()

    private var loaded: SurahRecitation? = null
    private var job: Job? = null

    /** «استمع»: this ayah, then stop (or again and again with the ayah repeated). */
    fun playAyah(key: AyahKey) = start(PlayScope.Ayah(key))

    /** «من هنا»: from this ayah onwards, surah after surah. */
    fun playFrom(key: AyahKey) = start(PlayScope.FromHere(key))

    fun pause() {
        scope.launch { engine.pause() }
        playback.update { it.copy(playing = false) }
    }

    fun resume() {
        if (playback.value.scope == null) return
        scope.launch { engine.play() }
        playback.update { it.copy(playing = true) }
    }

    fun stop() {
        job?.cancel()
        scope.launch { engine.stop() }
        playback.value = PlaybackState(speed = playback.value.speed, repeat = playback.value.repeat)
    }

    fun setSpeed(speed: Float) {
        scope.launch { engine.setSpeed(speed) }
        playback.update { it.copy(speed = speed) }
    }

    /** Off → the ayah → the surah → off. */
    fun cycleRepeat() = playback.update {
        it.copy(repeat = RecitationRepeat.entries[(it.repeat.ordinal + 1) % RecitationRepeat.entries.size])
    }

    /** The next or previous ayah in the playing surah (the first or last ayah keeps its place). */
    fun skip(forward: Boolean) {
        val surah = loaded
        val current = playback.value.current
        val playing = playback.value.scope
        if (surah == null || current == null || playing == null) return
        val index = surah.ayahs.indexOfFirst { it.key == current }
        val target = surah.ayahs.getOrNull(if (forward) index + 1 else index - 1)?.key ?: return
        start(if (playing is PlayScope.Ayah) PlayScope.Ayah(target) else PlayScope.FromHere(target))
    }

    private fun start(play: PlayScope) {
        job?.cancel()
        playback.update { it.copy(scope = play, current = play.start, playing = false, loading = true, failed = false) }
        job = scope.launch {
            val surah = load(play.start.surah) ?: return@launch
            val timing = surah.timing(play.start) ?: return@launch fail()
            engine.seekTo(timing.fromMs)
            engine.setSpeed(playback.value.speed)
            engine.play()
            playback.update { it.copy(loading = false, playing = true) }
            follow(play)
        }
    }

    /** Loads [number]'s recitation into the engine (once per surah), or marks the play failed. */
    private suspend fun load(number: Int): SurahRecitation? {
        loaded?.takeIf { it.surah == number }?.let { return it }
        return when (val result = source.surah(number)) {
            is AppResult.Success -> result.value.also {
                engine.load(it.audioUrl, title = "${it.surah}")
                loaded = it
            }
            is AppResult.Failure -> {
                fail()
                null
            }
        }
    }

    private fun fail() {
        playback.update { it.copy(loading = false, playing = false, failed = true) }
    }

    /** Follows the engine: the ayah being recited, the end of the scope, repeats, and the next surah. */
    private suspend fun follow(play: PlayScope) {
        var surah = loaded ?: return
        while (scope.isActive) {
            delay(tickMs)
            val at = engine.position()
            if (!at.playing && !at.ended) {
                playback.update { it.copy(playing = false) }
                continue
            }
            when (val step = step(play, surah, at)) {
                is Step.Again -> engine.seekTo(step.fromMs)
                Step.Done -> {
                    engine.pause()
                    playback.update { it.copy(playing = false, current = play.start) }
                    return
                }
                Step.SurahEnded -> surah = nextSurah(surah) ?: return
                is Step.Reciting -> playback.update { it.copy(current = step.key, playing = true) }
            }
        }
    }

    /** What follows from where the engine is. */
    private sealed interface Step {
        /** The ayah ended and is repeated: back to its start. */
        data class Again(val fromMs: Long) : Step

        /** «استمع» covers one ayah, and it ended. */
        data object Done : Step

        /** The surah ended: again, the next surah, or the end of the Mushaf. */
        data object SurahEnded : Step

        data class Reciting(val key: AyahKey) : Step
    }

    private fun step(play: PlayScope, surah: SurahRecitation, at: EnginePosition): Step {
        val reciting = surah.ayahAt(at.ms)
        val previous = playback.value.current?.let(surah::timing) ?: reciting
        val ayahDone = at.ended || at.ms >= previous.toMs
        return when {
            ayahDone && playback.value.repeat == RecitationRepeat.Ayah -> Step.Again(previous.fromMs)
            ayahDone && play is PlayScope.Ayah -> Step.Done
            at.ended || at.ms >= surah.ayahs.last().toMs -> Step.SurahEnded
            else -> Step.Reciting(reciting.key)
        }
    }

    /** At a surah's end: the same surah again (repeat surah), the next one, or nothing after the last. */
    private suspend fun nextSurah(ended: SurahRecitation): SurahRecitation? {
        val again = playback.value.repeat == RecitationRepeat.Surah
        if (!again && ended.surah == LAST_SURAH) {
            engine.pause()
            playback.update { it.copy(playing = false) }
            return null
        }
        val next = if (again) ended else load(ended.surah + 1) ?: return null
        val first = next.ayahs.first()
        engine.seekTo(first.fromMs)
        engine.play()
        playback.update { it.copy(current = first.key, playing = true) }
        return next
    }

    private companion object {
        const val TICK_MS = 100L
        const val LAST_SURAH = 114
    }
}
