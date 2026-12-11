package com.chronosflow.app.utils

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class FocusSoundMode(val label: String) {
    OFF("Silent Mode"),
    BROWN_NOISE("Deep Brown Noise"),
    GAMMA_40HZ("40Hz Gamma Focus")
}

object FocusAudioEngine {
    @Volatile
    private var isPlaying = false
    private var currentMode: FocusSoundMode = FocusSoundMode.OFF
    private var audioTrack: AudioTrack? = null

    fun playChime(enabled: Boolean) {
        if (!enabled) return
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            tone.startTone(ToneGenerator.TONE_PROP_ACK, 160)
            thread {
                Thread.sleep(220)
                runCatching { tone.release() }
            }
        }
    }

    fun setSoundMode(mode: FocusSoundMode) {
        stopAmbient()
        currentMode = mode
        if (mode == FocusSoundMode.OFF) return

        val sampleRate = 22050
        val bufferSamples = sampleRate / 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(bufferSamples * 2)

        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack = track
            isPlaying = true
            track.play()

            thread(isDaemon = true) {
                val buf = ShortArray(bufferSamples)
                var lastBrown = 0.0
                var phase = 0L
                while (isPlaying) {
                    if (mode == FocusSoundMode.BROWN_NOISE) {
                        for (i in buf.indices) {
                            val white = Random.nextDouble(-1.0, 1.0)
                            lastBrown = (lastBrown + 0.02 * white) / 1.02
                            buf[i] = (lastBrown * 9000.0).toInt().coerceIn(-32767, 32767).toShort()
                        }
                    } else {
                        for (i in buf.indices) {
                            val t = phase.toDouble() / sampleRate
                            val carrier = sin(2.0 * PI * 180.0 * t)
                            val mod = 0.65 + 0.35 * sin(2.0 * PI * 40.0 * t)
                            buf[i] = (carrier * mod * 4200.0).toInt().coerceIn(-32767, 32767).toShort()
                            phase++
                        }
                    }
                    runCatching { track.write(buf, 0, buf.size) }
                }
            }
        }
    }

    fun stopAmbient() {
        isPlaying = false
        currentMode = FocusSoundMode.OFF
        runCatching {
            audioTrack?.stop()
            audioTrack?.release()
        }
        audioTrack = null
    }
}
