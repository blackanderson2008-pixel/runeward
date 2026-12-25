package com.jchuang1977.runeward.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundEffect {
    CARD_ATK,
    CARD_SKL,
    CARD_POW,
    HIT_FOE,
    PLAYER_HURT,
    HEAL,
    GOLD,
    VICTORY,
    DEFEAT,
    ERROR
}

class RunewardAudioEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundIds = mutableMapOf<SoundEffect, Int>()

    @Volatile
    private var bgmTrack: AudioTrack? = null

    @Volatile
    private var isForeground: Boolean = false

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var bgmEnabled: Boolean = true
        set(value) {
            field = value
            syncBgmPlayback()
        }

    @Volatile
    var hapticsEnabled: Boolean = true

    init {
        scope.launch {
            prepareSounds()
            prepareBgmTrack()
            syncBgmPlayback()
        }
    }

    fun onForegroundChanged(foreground: Boolean) {
        isForeground = foreground
        syncBgmPlayback()
    }

    private fun syncBgmPlayback() {
        val track = bgmTrack ?: return
        try {
            if (isForeground && bgmEnabled) {
                if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    track.play()
                }
            } else {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                }
            }
        } catch (_: Exception) {
            // AudioTrack state guard
        }
    }

    private fun prepareSounds() {
        try {
            val cacheDir = File(context.cacheDir, "sfx").apply { mkdirs() }
            SoundEffect.entries.forEach { effect ->
                val wavFile = File(cacheDir, "${effect.name.lowercase()}.wav")
                if (!wavFile.exists()) {
                    writeWav(wavFile, synthesize(effect))
                }
                soundIds[effect] = soundPool.load(wavFile.absolutePath, 1)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Audio synthesis is best-effort
        }
    }

    /**
     * Synthesizes a seamless 12-second dark-fantasy D-Dorian ambient loop (warm cello drone +
     * medieval harp arpeggio notes) loaded into a zero-allocation static looping AudioTrack.
     */
    private fun prepareBgmTrack() {
        try {
            val sr = 16000
            val durationSec = 12
            val totalSamples = sr * durationSec
            val samples = ShortArray(totalSamples)

            // D-Dorian mystic harp motif (notes spaced every 0.75s = 16 steps across 12s)
            val notes = doubleArrayOf(
                293.66, 349.23, 440.00, 392.00,
                329.63, 293.66, 261.63, 329.63,
                293.66, 440.00, 523.25, 440.00,
                392.00, 349.23, 329.63, 293.66
            )
            val stepSamples = totalSamples / notes.size

            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sr
                // Seamless cross-looping slow pad drone (frequencies chosen as integer cycles over 12s)
                val droneD2 = sin(2.0 * PI * 73.5 * t) * 0.30
                val droneA2 = sin(2.0 * PI * 110.25 * t) * 0.20
                val droneF3 = sin(2.0 * PI * 174.5 * t) * (0.08 + 0.05 * sin(2.0 * PI * (1.0 / 6.0) * t))
                val shimmer = sin(2.0 * PI * 294.0 * t) * (0.04 + 0.03 * sin(2.0 * PI * (1.0 / 4.0) * t))

                val stepIdx = (i / stepSamples).coerceIn(0, notes.lastIndex)
                val localT = (i % stepSamples).toDouble() / sr
                val noteFreq = notes[stepIdx]
                val harpEnv = exp(-3.4 * localT) * (1.0 - exp(-90.0 * localT))
                val harp = (sin(2.0 * PI * noteFreq * localT) + 0.25 * sin(4.0 * PI * noteFreq * localT)) * harpEnv * 0.24

                // Soft echo from previous step
                val prevIdx = (stepIdx + notes.size - 1) % notes.size
                val echoT = localT + (stepSamples.toDouble() / sr) * 0.5
                val echoEnv = exp(-3.6 * echoT)
                val echo = sin(2.0 * PI * notes[prevIdx] * echoT) * echoEnv * 0.09

                val mixed = (droneD2 + droneA2 + droneF3 + shimmer + harp + echo) * 0.26
                samples[i] = (mixed * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }

            val bytes = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
            for (s in samples) bytes.putShort(s)
            val pcmData = bytes.array()

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sr)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcmData.size)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcmData, 0, pcmData.size)
            track.setLoopPoints(0, totalSamples, -1)
            track.setVolume(0.45f)
            bgmTrack = track
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // BGM synthesis is best-effort
        }
    }

    fun play(effect: SoundEffect) {
        if (!soundEnabled) return
        val id = soundIds[effect] ?: return
        soundPool.play(id, 0.75f, 0.75f, 1, 0, 1.0f)
    }

    fun vibrate(durationMs: Long = 24L, amplitude: Int = 90) {
        if (!hapticsEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
        } catch (_: Exception) {
            // ignore
        }
    }

    private fun synthesize(effect: SoundEffect): ShortArray {
        val sr = 22050
        return when (effect) {
            SoundEffect.CARD_ATK -> generateSweep(sr, 0.14, 520.0, 170.0, noise = 0.25, gain = 0.55)
            SoundEffect.CARD_SKL -> generateChord(sr, 0.20, doubleArrayOf(440.0, 659.25), gain = 0.45)
            SoundEffect.CARD_POW -> generateChord(sr, 0.34, doubleArrayOf(293.66, 440.0, 587.33, 880.0), gain = 0.50)
            SoundEffect.HIT_FOE -> generateSweep(sr, 0.10, 260.0, 85.0, noise = 0.35, gain = 0.60)
            SoundEffect.PLAYER_HURT -> generateSweep(sr, 0.22, 145.0, 55.0, noise = 0.40, gain = 0.65)
            SoundEffect.HEAL -> generateArpeggio(sr, doubleArrayOf(523.25, 659.25, 783.99), 0.09, gain = 0.45)
            SoundEffect.GOLD -> generateArpeggio(sr, doubleArrayOf(987.77, 1318.51), 0.07, gain = 0.42)
            SoundEffect.VICTORY -> generateArpeggio(sr, doubleArrayOf(523.25, 659.25, 783.99, 1046.5), 0.11, gain = 0.50)
            SoundEffect.DEFEAT -> generateArpeggio(sr, doubleArrayOf(293.66, 261.63, 220.0, 146.83), 0.16, gain = 0.50)
            SoundEffect.ERROR -> generateSweep(sr, 0.10, 130.0, 105.0, noise = 0.05, gain = 0.45)
        }
    }

    private fun generateSweep(
        sr: Int,
        durationSec: Double,
        fStart: Double,
        fEnd: Double,
        noise: Double,
        gain: Double
    ): ShortArray {
        val n = (sr * durationSec).toInt()
        val out = ShortArray(n)
        var phase = 0.0
        val rng = Random(42)
        for (i in 0 until n) {
            val t = i.toDouble() / n
            val freq = fStart + (fEnd - fStart) * t
            phase += 2.0 * PI * freq / sr
            val env = exp(-4.2 * t) * (1.0 - exp(-45.0 * t))
            val tone = sin(phase) * (1.0 - noise) + (rng.nextDouble() * 2.0 - 1.0) * noise
            out[i] = (tone * env * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateChord(sr: Int, durationSec: Double, freqs: DoubleArray, gain: Double): ShortArray {
        val n = (sr * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sr
            val p = i.toDouble() / n
            val env = exp(-3.5 * p) * (1.0 - exp(-50.0 * p))
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            val v = (sum / freqs.size) * env * gain * Short.MAX_VALUE
            out[i] = v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateArpeggio(sr: Int, freqs: DoubleArray, noteDur: Double, gain: Double): ShortArray {
        val perNote = (sr * noteDur).toInt()
        val out = ShortArray(perNote * freqs.size)
        for (idx in freqs.indices) {
            val f = freqs[idx]
            val offset = idx * perNote
            for (i in 0 until perNote) {
                val t = i.toDouble() / sr
                val p = i.toDouble() / perNote
                val env = exp(-3.2 * p) * (1.0 - exp(-60.0 * p))
                val v = (sin(2.0 * PI * f * t) + 0.3 * sin(4.0 * PI * f * t)) * env * gain * Short.MAX_VALUE
                out[offset + i] = v.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun writeWav(file: File, samples: ShortArray) {
        val sampleRate = 22050
        val dataSize = samples.size * 2
        val buf = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN)
        buf.put("RIFF".toByteArray())
        buf.putInt(36 + dataSize)
        buf.put("WAVE".toByteArray())
        buf.put("fmt ".toByteArray())
        buf.putInt(16)
        buf.putShort(1)
        buf.putShort(1)
        buf.putInt(sampleRate)
        buf.putInt(sampleRate * 2)
        buf.putShort(2)
        buf.putShort(16)
        buf.put("data".toByteArray())
        buf.putInt(dataSize)
        for (s in samples) buf.putShort(s)
        FileOutputStream(file).use { it.write(buf.array()) }
    }
}
