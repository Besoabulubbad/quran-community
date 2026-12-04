package app.qurancommunity.core.audio

import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.playImmediatelyAtRate
import platform.AVFoundation.rate
import platform.AVFoundation.seekToTime
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMake
import platform.Foundation.NSURL

/**
 * Plays with AVPlayer under the playback audio session (iOS is built, not distributed: ADR 0010; lock-screen controls
 * come with distribution).
 */
@OptIn(ExperimentalForeignApi::class)
internal class AvEngine : AudioEngine {

    private var player: AVPlayer? = null
    private var speed = 1f

    override suspend fun load(url: String, title: String) {
        AVAudioSession.sharedInstance().run {
            setCategory(AVAudioSessionCategoryPlayback, error = null)
            setActive(true, error = null)
        }
        val address = checkNotNull(NSURL.URLWithString(url)) { "Not a URL: $url" }
        player = AVPlayer(playerItem = AVPlayerItem(uRL = address))
    }

    override suspend fun play() {
        player?.playImmediatelyAtRate(speed)
    }

    override suspend fun pause() {
        player?.pause()
    }

    override suspend fun seekTo(ms: Long) {
        player?.seekToTime(CMTimeMake(value = ms, timescale = MILLIS))
    }

    override suspend fun setSpeed(speed: Float) {
        this.speed = speed
        player?.let { if (it.rate > 0f) it.playImmediatelyAtRate(speed) }
    }

    override suspend fun position(): EnginePosition {
        val current = player ?: return EnginePosition(0, playing = false, ended = false)
        val ms = (CMTimeGetSeconds(current.currentTime()) * MILLIS).toLong()
        val total = current.currentItem?.let { CMTimeGetSeconds(it.duration) * MILLIS }
        val ended = total != null && !total.isNaN() && ms >= total.toLong()
        return EnginePosition(ms, playing = current.rate > 0f, ended = ended)
    }

    override suspend fun stop() {
        player?.pause()
        player = null
    }

    private companion object {
        const val MILLIS = 1000
    }
}

internal actual val audioEngineModule: Module = module {
    single<AudioEngine> { AvEngine() }
}
