package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * 100% offline PCM audio synthesizer + Android haptic feedback engine for Gym Mode.
 * Generates crisp metallic bell/gong, countdown beeps, transition double-tones, and rest chimes
 * without any external audio assets.
 */
class GymAudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 44100

    @Volatile var soundEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true

    fun playCountdownBeep() {
        if (soundEnabled) {
            scope.launch { playPcm(generateTone(freqHz = 880.0, durationMs = 90, amplitude = 0.65)) }
        }
        vibratePulse(45L, 140)
    }

    fun playWorkStartGong() {
        if (soundEnabled) {
            scope.launch { playPcm(generateGong(durationMs = 460)) }
        }
        vibratePulse(160L, 255)
    }

    fun playTransitionDoubleTone() {
        if (soundEnabled) {
            scope.launch {
                val p1 = generateTone(freqHz = 784.0, durationMs = 95, amplitude = 0.7)
                val gap = ShortArray((sampleRate * 0.055).toInt())
                val p2 = generateTone(freqHz = 1046.5, durationMs = 115, amplitude = 0.75)
                playPcm(p1 + gap + p2)
            }
        }
        vibratePattern(longArrayOf(0, 70, 60, 90))
    }

    fun playRestTone() {
        if (soundEnabled) {
            scope.launch {
                val p1 = generateTone(freqHz = 440.0, durationMs = 130, amplitude = 0.55)
                val p2 = generateTone(freqHz = 330.0, durationMs = 190, amplitude = 0.5)
                playPcm(p1 + p2)
            }
        }
        vibratePulse(85L, 160)
    }

    fun playAlertWarning() {
        if (soundEnabled) {
            scope.launch {
                val p1 = generateTone(freqHz = 1175.0, durationMs = 80, amplitude = 0.75)
                val gap = ShortArray((sampleRate * 0.05).toInt())
                playPcm(p1 + gap + p1)
            }
        }
        vibratePattern(longArrayOf(0, 80, 50, 80))
    }

    fun playCompleteFanfare() {
        if (soundEnabled) {
            scope.launch {
                val n1 = generateTone(freqHz = 523.25, durationMs = 120, amplitude = 0.65)
                val n2 = generateTone(freqHz = 659.25, durationMs = 120, amplitude = 0.68)
                val n3 = generateTone(freqHz = 783.99, durationMs = 280, amplitude = 0.75)
                playPcm(n1 + n2 + n3)
            }
        }
        vibratePattern(longArrayOf(0, 100, 60, 100, 60, 200))
    }

    fun playMetronomeTick() {
        if (soundEnabled) {
            scope.launch { playPcm(generateTone(freqHz = 1320.0, durationMs = 30, amplitude = 0.35)) }
        }
    }

    private fun generateTone(freqHz: Double, durationMs: Int, amplitude: Double): ShortArray {
        val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        val attackSamples = (sampleRate * 0.008).toInt().coerceAtLeast(1)
        val releaseSamples = (sampleRate * 0.025).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = when {
                i < attackSamples -> i.toDouble() / attackSamples
                i > count - releaseSamples -> (count - i).toDouble() / releaseSamples
                else -> 1.0
            }.coerceIn(0.0, 1.0)
            val sample = (sin(2.0 * PI * freqHz * t) * 0.85 + sin(4.0 * PI * freqHz * t) * 0.15) * amplitude * env
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateGong(durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        val attackSamples = (sampleRate * 0.006).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val decay = exp(-5.8 * t)
            val wave = sin(2.0 * PI * 1046.5 * t) * 0.55 +
                sin(2.0 * PI * 1568.0 * t) * 0.25 +
                sin(2.0 * PI * 523.25 * t) * 0.20
            val sample = wave * attack * decay * 0.85
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playPcm(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        try {
            val bufferBytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L / sampleRate) + 80L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe fallback if audio device is unavailable
        }
    }

    private fun getVibrator(): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun vibratePulse(durationMs: Long, amplitude: Int) {
        if (!vibrationEnabled) return
        try {
            val vibrator = getVibrator() ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (_: Throwable) {
        }
    }

    private fun vibratePattern(timings: LongArray) {
        if (!vibrationEnabled) return
        try {
            val vibrator = getVibrator() ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        } catch (_: Throwable) {
        }
    }
}
