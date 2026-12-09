package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import com.example.R
import com.example.data.AdzanPreset
import com.example.data.BacksoundPreset
import com.example.data.LauncherSettings

class LauncherAudioManager(private val context: Context) {

    private var backsoundPlayer: MediaPlayer? = null
    private var adzanPlayer: MediaPlayer? = null
    private var currentBacksoundKey: String? = null
    private var isHomeActive: Boolean = false
    private var isAdzanPlaying: Boolean = false
    private var lastSettings: LauncherSettings? = null

    fun onHomeResumed(settings: LauncherSettings) {
        isHomeActive = true
        lastSettings = settings
        syncBacksound(settings)
    }

    fun onHomePaused() {
        isHomeActive = false
        pauseBacksound()
    }

    fun updateSettings(settings: LauncherSettings) {
        lastSettings = settings
        syncBacksound(settings)
    }

    private fun syncBacksound(settings: LauncherSettings) {
        if (!isHomeActive || !settings.backsoundEnabled || isAdzanPlaying) {
            pauseBacksound()
            return
        }

        val desiredKey = "${settings.backsoundPreset.id}:${settings.backsoundCustomUri.orEmpty()}"
        if (backsoundPlayer != null && currentBacksoundKey == desiredKey) {
            backsoundPlayer?.setVolume(settings.backsoundVolume, settings.backsoundVolume)
            if (backsoundPlayer?.isPlaying == false) {
                runCatching { backsoundPlayer?.start() }
            }
            return
        }

        releaseBacksound()
        val player = createBacksoundPlayer(settings) ?: return
        backsoundPlayer = player
        currentBacksoundKey = desiredKey
        player.isLooping = true
        player.setVolume(settings.backsoundVolume, settings.backsoundVolume)
        runCatching { player.start() }
    }

    private fun createBacksoundPlayer(settings: LauncherSettings): MediaPlayer? {
        if (settings.backsoundPreset == BacksoundPreset.CUSTOM && !settings.backsoundCustomUri.isNullOrBlank()) {
            val customPlayer = buildUriPlayer(Uri.parse(settings.backsoundCustomUri))
            if (customPlayer != null) return customPlayer
        }
        val rawRes = when (settings.backsoundPreset) {
            BacksoundPreset.CHIME -> R.raw.backsound_chime
            else -> R.raw.backsound_serenity
        }
        return buildRawPlayer(rawRes)
    }

    fun playAdzan(
        settings: LauncherSettings,
        onComplete: () -> Unit
    ) {
        stopAdzan()
        isAdzanPlaying = true
        pauseBacksound()

        val player = if (settings.adzanPreset == AdzanPreset.CUSTOM && !settings.adzanCustomUri.isNullOrBlank()) {
            buildUriPlayer(Uri.parse(settings.adzanCustomUri)) ?: buildRawPlayer(R.raw.adzan_chime)
        } else {
            buildRawPlayer(R.raw.adzan_chime)
        }

        if (player == null) {
            isAdzanPlaying = false
            onComplete()
            lastSettings?.let { syncBacksound(it) }
            return
        }

        adzanPlayer = player
        player.isLooping = false
        player.setVolume(1.0f, 1.0f)
        player.setOnCompletionListener {
            stopAdzan()
            onComplete()
        }
        player.setOnErrorListener { _, _, _ ->
            stopAdzan()
            onComplete()
            true
        }
        runCatching { player.start() }.onFailure {
            stopAdzan()
            onComplete()
        }
    }

    fun stopAdzan() {
        runCatching {
            adzanPlayer?.stop()
        }
        runCatching {
            adzanPlayer?.release()
        }
        adzanPlayer = null
        isAdzanPlaying = false
        lastSettings?.let { syncBacksound(it) }
    }

    private fun pauseBacksound() {
        runCatching {
            if (backsoundPlayer?.isPlaying == true) {
                backsoundPlayer?.pause()
            }
        }
    }

    private fun releaseBacksound() {
        runCatching { backsoundPlayer?.stop() }
        runCatching { backsoundPlayer?.release() }
        backsoundPlayer = null
        currentBacksoundKey = null
    }

    private fun buildRawPlayer(rawResId: Int): MediaPlayer? {
        return runCatching {
            val mp = MediaPlayer()
            configureAudioAttributes(mp)
            val afd = context.resources.openRawResourceFd(rawResId)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.prepare()
            mp
        }.getOrNull()
    }

    private fun buildUriPlayer(uri: Uri): MediaPlayer? {
        return runCatching {
            val mp = MediaPlayer()
            configureAudioAttributes(mp)
            mp.setDataSource(context, uri)
            mp.prepare()
            mp
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun configureAudioAttributes(mp: MediaPlayer) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
        } else {
            mp.setAudioStreamType(AudioManager.STREAM_MUSIC)
        }
    }

    fun releaseAll() {
        stopAdzan()
        releaseBacksound()
    }
}
