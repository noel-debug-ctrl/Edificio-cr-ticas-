package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight 8-bit chiptune sound effect synthesizer with zero external assets.
 */
class SoundFx {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    @Volatile
    var muted: Boolean = false

    @Volatile
    var volumeScale: Float = 0.85f

    fun playShoot(ammo: AmmoType) {
        val (fStart, fEnd, dur) = when (ammo) {
            AmmoType.OBVIO -> Triple(680f, 320f, 0.08f)
            AmmoType.DATO -> Triple(440f, 180f, 0.14f)
            AmmoType.SILENCIO -> Triple(920f, 520f, 0.11f)
            AmmoType.ESCOPETA -> Triple(340f, 140f, 0.13f)
            AmmoType.HILO -> Triple(840f, 480f, 0.06f)
            AmmoType.RAYO -> Triple(1280f, 380f, 0.14f)
            AmmoType.BOMBA -> Triple(260f, 95f, 0.18f)
            AmmoType.BOOMERANG -> Triple(540f, 820f, 0.12f)
            AmmoType.CANON -> Triple(190f, 70f, 0.22f)
            AmmoType.SCREENSHOT -> Triple(760f, 1120f, 0.09f)
            AmmoType.FAKE_NEWS -> Triple(620f, 960f, 0.10f)
            AmmoType.GRANADA_MOD -> Triple(320f, 115f, 0.17f)
            AmmoType.REPORTAR -> Triple(1480f, 420f, 0.16f)
        }
        val wave = if (ammo == AmmoType.CANON || ammo == AmmoType.BOMBA || ammo == AmmoType.GRANADA_MOD) 1 else 0
        playTone(fStart, fEnd, dur, wave = wave, volume = 0.22f)
    }

    fun playCoin() = playSequence(listOf(988f to 0.045f, 1319f to 0.075f), volume = 0.16f)
    fun playPurchase() = playSequence(listOf(523f to 0.06f, 659f to 0.06f, 784f to 0.06f, 1046f to 0.14f), volume = 0.23f)
    fun playEmpty() = playTone(160f, 110f, 0.09f, wave = 1, volume = 0.20f)
    fun playJump() = playTone(280f, 580f, 0.11f, wave = 0, volume = 0.18f)
    fun playHit() = playTone(320f, 140f, 0.08f, wave = 2, volume = 0.24f)
    fun playEnemyKo() = playSequence(listOf(420f to 0.06f, 560f to 0.06f, 780f to 0.10f), volume = 0.22f)
    fun playPlayerHurt() = playTone(240f, 90f, 0.20f, wave = 1, volume = 0.28f)
    fun playReload() = playSequence(listOf(340f to 0.06f, 460f to 0.06f, 620f to 0.08f, 780f to 0.09f), volume = 0.22f)
    fun playRevive() = playSequence(listOf(392f to 0.07f, 523f to 0.07f, 659f to 0.09f, 784f to 0.12f), volume = 0.25f)
    fun playVictory() = playSequence(
        listOf(523f to 0.10f, 659f to 0.10f, 784f to 0.10f, 1046f to 0.22f),
        volume = 0.24f,
    )
    fun playGameOver() = playSequence(
        listOf(360f to 0.14f, 290f to 0.14f, 220f to 0.24f),
        volume = 0.24f,
    )

    private fun playTone(
        startFreq: Float,
        endFreq: Float,
        durationSec: Float,
        wave: Int, // 0=square, 1=saw, 2=noise+square
        volume: Float,
    ) {
        val effVol = volume * volumeScale.coerceIn(0f, 1f)
        if (muted || effVol <= 0.005f) return
        scope.launch {
            runCatching {
                val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
                val samples = ShortArray(count)
                var phase = 0.0
                for (i in 0 until count) {
                    val t = i.toFloat() / count
                    val freq = startFreq + (endFreq - startFreq) * t
                    phase += 2.0 * PI * freq / sampleRate
                    val env = (1f - t * t).coerceIn(0f, 1f)
                    val s = when (wave) {
                        0 -> if (sin(phase) >= 0.0) 1f else -1f
                        1 -> ((phase / (2.0 * PI)) % 1.0).toFloat() * 2f - 1f
                        else -> {
                            val sq = if (sin(phase) >= 0.0) 0.5f else -0.5f
                            val nz = Random.nextFloat() - 0.5f
                            sq + nz
                        }
                    }
                    samples[i] = (s * env * effVol * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                writePcm(samples)
            }
        }
    }

    private fun playSequence(notes: List<Pair<Float, Float>>, volume: Float) {
        val effVol = volume * volumeScale.coerceIn(0f, 1f)
        if (muted || effVol <= 0.005f) return
        scope.launch {
            runCatching {
                val totalSamples = notes.sumOf { (sampleRate * it.second).toInt() }.coerceAtLeast(1)
                val samples = ShortArray(totalSamples)
                var offset = 0
                for ((freq, dur) in notes) {
                    val len = (sampleRate * dur).toInt().coerceAtLeast(1)
                    var phase = 0.0
                    for (i in 0 until len) {
                        if (offset + i >= totalSamples) break
                        val t = i.toFloat() / len
                        phase += 2.0 * PI * freq / sampleRate
                        val env = (1f - t * 0.65f).coerceIn(0f, 1f)
                        val sq = if (sin(phase) >= 0.0) 1f else -1f
                        samples[offset + i] = (sq * env * effVol * Short.MAX_VALUE).toInt().toShort()
                    }
                    offset += len
                }
                writePcm(samples)
            }
        }
    }

    private fun writePcm(samples: ShortArray) {
        val byteLen = samples.size * 2
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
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
            .setBufferSizeInBytes(byteLen.coerceAtLeast(2048))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = (samples.size * 1000L / sampleRate) + 40L
        Thread.sleep(sleepMs)
        track.release()
    }
}
