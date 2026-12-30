package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

enum class MusicTrack {
    TITLE,
    TUTORIAL_1, TUTORIAL_2, TUTORIAL_3,
    FACEBOOK_1, FACEBOOK_2, FACEBOOK_3,
    YOUTUBE_1, YOUTUBE_2, YOUTUBE_3,
    INSTAGRAM_1, INSTAGRAM_2, INSTAGRAM_3,
    TIKTOK_1, TIKTOK_2, TIKTOK_3,
    TWITTER_1, TWITTER_2, TWITTER_3,
    REDDIT_1, REDDIT_2, REDDIT_3,
    THREADS_1, THREADS_2, THREADS_3,
    DISCORD_1, DISCORD_2, DISCORD_3,
    WHATSAPP_1, WHATSAPP_2, WHATSAPP_3,
    SNAPCHAT_1, SNAPCHAT_2, SNAPCHAT_3,
    MINI_BOSS,
    BOSS,
    INFINITE,
}

private class TrackPattern(
    val bpm: Int,
    val baseMidi: Int,
    val scale: IntArray,     // semitone offsets from baseMidi
    val leadSeq: IntArray,   // scale indices (-1 = rest)
    val bassSeq: IntArray,   // root indices played every 2 steps (-1 = rest)
    val arpOffsets: IntArray,// chord tones relative to bass note
    val drumPattern: IntArray,// bitmask: 1=kick, 2=snare, 4=hat
    val leadDuty: Float,     // pulse width (0.25 or 0.5)
    val swing: Float = 0f,
)

/**
 * Real-time procedural 4-voice chiptune soundtrack engine.
 * Zero external audio files needed — generates catchy melodies, arps, basslines,
 * and percussion for Title, 3 distinct tracks per chapter, Mini-Boss, Boss, and Infinite Mode.
 */
class MusicEngine {

    private val sampleRate = 22050

    @Volatile
    var muted: Boolean = false

    @Volatile
    var volumeScale: Float = 0.85f

    @Volatile
    private var currentTrack: MusicTrack = MusicTrack.TITLE

    @Volatile
    private var running: Boolean = false

    @Volatile
    private var paused: Boolean = false

    @Volatile
    private var trackChanged: Boolean = false

    private var workerThread: Thread? = null

    fun setTrack(track: MusicTrack) {
        if (currentTrack != track) {
            currentTrack = track
            trackChanged = true
        }
    }

    fun start() {
        if (running) {
            paused = false
            return
        }
        running = true
        paused = false
        workerThread = Thread(::renderLoop, "EdificioMusicThread").apply {
            isDaemon = true
            priority = Thread.NORM_PRIORITY - 1
            start()
        }
    }

    fun pause() {
        paused = true
    }

    fun resume() {
        paused = false
        if (!running) start()
    }

    fun stop() {
        running = false
        workerThread?.interrupt()
        workerThread = null
    }

    private fun midiToHz(midi: Int): Float = (440.0 * 2.0.pow((midi - 69) / 12.0)).toFloat()

    private fun renderLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)

        val audioTrack = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return

        try {
            audioTrack.play()
            var step = 0
            var leadPhase = 0.0
            var bassPhase = 0.0
            var arpPhase = 0.0
            var lastTrack = currentTrack
            var activePattern = patternFor(lastTrack)
            val maxChunk = 2048

            while (running) {
                if (paused || muted || volumeScale <= 0.01f) {
                    Thread.sleep(60)
                    continue
                }

                if (trackChanged || lastTrack != currentTrack) {
                    lastTrack = currentTrack
                    activePattern = patternFor(lastTrack)
                    trackChanged = false
                    step = 0
                }

                val p = activePattern
                val sixteenthSec = 60.0 / (p.bpm * 4.0)
                val stepLen = (sampleRate * sixteenthSec).toInt().coerceAtLeast(256)
                val buffer = ShortArray(stepLen)

                val leadIdx = p.leadSeq[step % p.leadSeq.size]
                val bassIdx = p.bassSeq[(step / 2) % p.bassSeq.size]
                val arpOffset = p.arpOffsets[step % p.arpOffsets.size]
                val drumMask = p.drumPattern[step % p.drumPattern.size]

                val leadHz = if (leadIdx >= 0) midiToHz(p.baseMidi + 12 + p.scale[leadIdx.mod(p.scale.size)]) else 0f
                val bassMidi = if (bassIdx >= 0) p.baseMidi - 12 + p.scale[bassIdx.mod(p.scale.size)] else p.baseMidi - 12
                val bassHz = if (bassIdx >= 0) midiToHz(bassMidi) else 0f
                val arpHz = midiToHz(bassMidi + 24 + arpOffset)

                // Keep music cozy beneath crisp SFX
                val masterGain = (0.16f * volumeScale).coerceIn(0f, 0.22f)
                val rng = Random(step * 31 + lastTrack.ordinal * 97)

                for (i in 0 until stepLen) {
                    val t = i.toFloat() / stepLen
                    var mix = 0f

                    // 1. Lead melody (pulse wave)
                    if (leadHz > 0f) {
                        leadPhase = (leadPhase + leadHz.toDouble() / sampleRate) % 1.0
                        val env = (if (t < 0.06f) t / 0.06f else (1f - t * 0.72f)).coerceIn(0f, 1f)
                        val wave = if (leadPhase < p.leadDuty) 0.52f else -0.52f
                        mix += wave * env * 0.42f
                    }

                    // 2. Bassline (warm saw/square hybrid)
                    if (bassHz > 0f) {
                        bassPhase = (bassPhase + bassHz.toDouble() / sampleRate) % 1.0
                        val bEnv = (1f - t * 0.55f).coerceIn(0f, 1f)
                        val saw = (bassPhase * 2.0 - 1.0).toFloat()
                        val sq = if (bassPhase < 0.5) 0.7f else -0.7f
                        mix += (saw * 0.55f + sq * 0.45f) * bEnv * 0.34f
                    }

                    // 3. Arpeggio sparkle (soft triangle wave)
                    arpPhase = (arpPhase + arpHz.toDouble() / sampleRate) % 1.0
                    val tri = (if (arpPhase < 0.5) arpPhase * 4.0 - 1.0 else 3.0 - arpPhase * 4.0).toFloat()
                    val aEnv = (1f - t * 0.85f).coerceIn(0f, 1f)
                    mix += tri * aEnv * 0.16f

                    // 4. Retro percussion
                    if ((drumMask and 1) != 0 && t < 0.48f) {
                        val kt = t / 0.48f
                        val kFreq = 135f * (1f - kt * 0.75f)
                        val kick = sin(2.0 * PI * kFreq * (i.toDouble() / sampleRate)).toFloat()
                        mix += kick * (1f - kt) * (1f - kt) * 0.58f
                    }
                    if ((drumMask and 2) != 0 && t < 0.42f) {
                        val st = t / 0.42f
                        val nz = (rng.nextFloat() * 2f - 1f)
                        mix += nz * (1f - st) * (1f - st) * 0.34f
                    }
                    if ((drumMask and 4) != 0 && t < 0.18f) {
                        val ht = t / 0.18f
                        val nz = (rng.nextFloat() * 2f - 1f)
                        mix += nz * (1f - ht) * 0.14f
                    }

                    buffer[i] = (mix * masterGain * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }

                // Write in bounded chunks so track switches & pause stay super responsive
                var pos = 0
                while (pos < buffer.size && running && !paused && !trackChanged) {
                    val count = minOf(maxChunk, buffer.size - pos)
                    audioTrack.write(buffer, pos, count)
                    pos += count
                }
                step = (step + 1) % 64
            }
        } catch (_: InterruptedException) {
            // Graceful stop
        } catch (_: Throwable) {
            // Audio unavailable on headless environment — stay silent without crashing
        } finally {
            runCatching {
                audioTrack.stop()
                audioTrack.release()
            }
        }
    }

    private fun patternFor(track: MusicTrack): TrackPattern = when (track) {
        MusicTrack.TITLE -> TrackPattern(
            bpm = 118, baseMidi = 60, scale = major,
            leadSeq = intArrayOf(0, -1, 2, 4, 5, -1, 4, 2, 3, -1, 2, 1, 0, -1, -1, 4, 7, -1, 6, 4, 5, -1, 4, 2, 1, 2, 3, 4, 2, -1, -1, -1),
            bassSeq = intArrayOf(0, 0, 4, 4, 5, 5, 3, 3, 0, 0, 4, 4, 2, 2, 4, 4),
            arpOffsets = intArrayOf(0, 4, 7, 12),
            drumPattern = intArrayOf(5, 4, 6, 4, 5, 4, 6, 4),
            leadDuty = 0.25f,
        )

        // TUTORIAL (3 bright playful variations)
        MusicTrack.TUTORIAL_1 -> TrackPattern(
            bpm = 122, baseMidi = 62, scale = major,
            leadSeq = intArrayOf(0, 2, 4, -1, 4, 5, 4, 2, 3, -1, 1, 2, 0, -1, 2, -1),
            bassSeq = intArrayOf(0, 0, 3, 3, 4, 4, 0, 0),
            arpOffsets = intArrayOf(0, 4, 7, 4),
            drumPattern = intArrayOf(5, 0, 6, 0, 5, 0, 6, 4),
            leadDuty = 0.5f,
        )
        MusicTrack.TUTORIAL_2 -> TrackPattern(
            bpm = 128, baseMidi = 64, scale = pentMajor,
            leadSeq = intArrayOf(4, -1, 3, 2, 0, 2, 3, -1, 4, 5, 4, 3, 2, -1, 0, -1),
            bassSeq = intArrayOf(0, 2, 3, 2, 0, 3, 4, 2),
            arpOffsets = intArrayOf(0, 7, 12, 7),
            drumPattern = intArrayOf(5, 4, 6, 4, 5, 1, 6, 4),
            leadDuty = 0.25f,
        )
        MusicTrack.TUTORIAL_3 -> TrackPattern(
            bpm = 132, baseMidi = 60, scale = major,
            leadSeq = intArrayOf(0, 4, 7, 4, 5, 3, 6, 4, 2, 5, 4, 2, 1, 3, 2, -1),
            bassSeq = intArrayOf(0, 5, 3, 4),
            arpOffsets = intArrayOf(0, 4, 7, 11),
            drumPattern = intArrayOf(1, 4, 6, 4, 5, 4, 6, 4),
            leadDuty = 0.25f,
        )

        // FACEBOOK (3 nostalgic bouncy pop grooves)
        MusicTrack.FACEBOOK_1 -> TrackPattern(
            bpm = 126, baseMidi = 57, scale = major,
            leadSeq = intArrayOf(0, -1, 4, 4, 5, 4, 2, -1, 3, 3, 2, 1, 0, -1, 2, 4),
            bassSeq = intArrayOf(0, 0, 5, 5, 3, 3, 4, 4),
            arpOffsets = intArrayOf(0, 4, 7, 12),
            drumPattern = intArrayOf(5, 4, 2, 4, 5, 4, 2, 6),
            leadDuty = 0.5f,
        )
        MusicTrack.FACEBOOK_2 -> TrackPattern(
            bpm = 130, baseMidi = 59, scale = minor,
            leadSeq = intArrayOf(0, 2, 3, 5, 4, 3, 2, -1, 0, 3, 5, 7, 6, 5, 4, -1),
            bassSeq = intArrayOf(0, 0, 6, 6, 3, 3, 4, 4),
            arpOffsets = intArrayOf(0, 3, 7, 12),
            drumPattern = intArrayOf(5, 0, 6, 4, 5, 1, 6, 4),
            leadDuty = 0.25f,
        )
        MusicTrack.FACEBOOK_3 -> TrackPattern(
            bpm = 134, baseMidi = 62, scale = major,
            leadSeq = intArrayOf(4, 4, 5, 7, 6, 4, 2, -1, 3, 5, 4, 2, 1, 2, 0, -1),
            bassSeq = intArrayOf(0, 4, 5, 3),
            arpOffsets = intArrayOf(0, 7, 4, 12),
            drumPattern = intArrayOf(5, 4, 6, 1, 5, 4, 6, 4),
            leadDuty = 0.25f,
        )

        // YOUTUBE (3 energetic creator-montage beats)
        MusicTrack.YOUTUBE_1 -> TrackPattern(
            bpm = 138, baseMidi = 58, scale = minor,
            leadSeq = intArrayOf(0, 0, 3, 5, -1, 5, 4, 3, 2, 2, 4, 7, -1, 5, 3, 2),
            bassSeq = intArrayOf(0, 0, 5, 5, 6, 6, 4, 4),
            arpOffsets = intArrayOf(0, 3, 7, 10),
            drumPattern = intArrayOf(5, 4, 6, 4, 5, 1, 6, 6),
            leadDuty = 0.25f,
        )
        MusicTrack.YOUTUBE_2 -> TrackPattern(
            bpm = 142, baseMidi = 60, scale = dorian,
            leadSeq = intArrayOf(7, 5, 4, 3, 4, 5, 7, -1, 6, 4, 3, 2, 0, 2, 3, -1),
            bassSeq = intArrayOf(0, 3, 5, 4),
            arpOffsets = intArrayOf(0, 7, 10, 12),
            drumPattern = intArrayOf(5, 4, 6, 1, 5, 4, 2, 6),
            leadDuty = 0.5f,
        )
        MusicTrack.YOUTUBE_3 -> TrackPattern(
            bpm = 144, baseMidi = 55, scale = pentMinor,
            leadSeq = intArrayOf(0, 2, 3, 2, 4, 3, 2, 0, 4, 4, 3, 2, 5, 4, 3, -1),
            bassSeq = intArrayOf(0, 0, 3, 3, 4, 4, 2, 2),
            arpOffsets = intArrayOf(0, 5, 7, 12),
            drumPattern = intArrayOf(5, 1, 6, 4, 5, 1, 6, 4),
            leadDuty = 0.25f,
        )

        // INSTAGRAM (3 dreamy synthwave grooves)
        MusicTrack.INSTAGRAM_1 -> TrackPattern(
            bpm = 120, baseMidi = 61, scale = major,
            leadSeq = intArrayOf(4, -1, 2, 4, 6, -1, 4, 2, 3, -1, 1, 3, 5, -1, 4, -1),
            bassSeq = intArrayOf(0, 0, 2, 2, 3, 3, 4, 4),
            arpOffsets = intArrayOf(0, 4, 7, 11),
            drumPattern = intArrayOf(5, 0, 4, 0, 6, 0, 4, 0),
            leadDuty = 0.5f,
        )
        MusicTrack.INSTAGRAM_2 -> TrackPattern(
            bpm = 126, baseMidi = 63, scale = dorian,
            leadSeq = intArrayOf(0, -1, 3, 5, 7, 5, 4, 3, 2, -1, 4, 6, 5, 4, 2, -1),
            bassSeq = intArrayOf(0, 0, 5, 5, 4, 4, 3, 3),
            arpOffsets = intArrayOf(0, 3, 7, 11),
            drumPattern = intArrayOf(5, 4, 6, 4, 5, 4, 6, 0),
            leadDuty = 0.25f,
        )
        MusicTrack.INSTAGRAM_3 -> TrackPattern(
            bpm = 132, baseMidi = 60, scale = pentMajor,
            leadSeq = intArrayOf(5, 4, 2, 0, 2, 4, 5, -1, 7, 5, 4, 2, 3, 2, 0, -1),
            bassSeq = intArrayOf(0, 3, 4, 2),
            arpOffsets = intArrayOf(0, 4, 7, 14),
            drumPattern = intArrayOf(5, 4, 2, 4, 5, 4, 2, 4),
            leadDuty = 0.5f,
        )

        // TIKTOK (3 fast hyper-catchy electro loops)
        MusicTrack.TIKTOK_1 -> TrackPattern(
            bpm = 148, baseMidi = 62, scale = pentMinor,
            leadSeq = intArrayOf(0, 0, 4, 3, 2, -1, 3, 4, 5, 5, 4, 3, 2, 3, 0, -1),
            bassSeq = intArrayOf(0, 0, 3, 3, 2, 2, 4, 4),
            arpOffsets = intArrayOf(0, 7, 12, 10),
            drumPattern = intArrayOf(5, 4, 6, 5, 5, 4, 6, 4),
            leadDuty = 0.25f,
        )
        MusicTrack.TIKTOK_2 -> TrackPattern(
            bpm = 152, baseMidi = 64, scale = minor,
            leadSeq = intArrayOf(7, 4, 7, 5, 6, 3, 6, 4, 5, 2, 5, 3, 4, 2, 0, -1),
            bassSeq = intArrayOf(0, 6, 5, 4),
            arpOffsets = intArrayOf(0, 3, 7, 12),
            drumPattern = intArrayOf(5, 1, 6, 4, 5, 1, 6, 6),
            leadDuty = 0.25f,
        )
        MusicTrack.TIKTOK_3 -> TrackPattern(
            bpm = 150, baseMidi = 59, scale = dorian,
            leadSeq = intArrayOf(0, 3, 2, 4, 3, 5, 4, 7, 6, 5, 4, 3, 2, 0, 3, -1),
            bassSeq = intArrayOf(0, 2, 3, 5),
            arpOffsets = intArrayOf(0, 7, 12, 7),
            drumPattern = intArrayOf(5, 4, 2, 1, 5, 4, 2, 6),
            leadDuty = 0.5f,
        )

        // TWITTER (3 sharp cyber/funk night riffs)
        MusicTrack.TWITTER_1 -> TrackPattern(
            bpm = 136, baseMidi = 56, scale = minor,
            leadSeq = intArrayOf(0, -1, 0, 3, 2, -1, 4, 3, 5, -1, 4, 2, 1, 2, 0, -1),
            bassSeq = intArrayOf(0, 0, 4, 4, 5, 5, 6, 6),
            arpOffsets = intArrayOf(0, 3, 7, 10),
            drumPattern = intArrayOf(5, 4, 6, 4, 5, 1, 2, 6),
            leadDuty = 0.25f,
        )
        MusicTrack.TWITTER_2 -> TrackPattern(
            bpm = 140, baseMidi = 57, scale = harmMinor,
            leadSeq = intArrayOf(0, 2, 3, 6, 7, 6, 3, 2, 4, 3, 2, 1, 0, -1, 6, 7),
            bassSeq = intArrayOf(0, 0, 3, 3, 6, 6, 5, 4),
            arpOffsets = intArrayOf(0, 3, 7, 11),
            drumPattern = intArrayOf(5, 4, 6, 1, 5, 4, 6, 6),
            leadDuty = 0.25f,
        )
        MusicTrack.TWITTER_3 -> TrackPattern(
            bpm = 146, baseMidi = 60, scale = dorian,
            leadSeq = intArrayOf(7, 6, 5, 3, 5, 4, 2, 0, 3, 2, 4, 5, 7, 5, 6, -1),
            bassSeq = intArrayOf(0, 4, 6, 5),
            arpOffsets = intArrayOf(0, 5, 7, 12),
            drumPattern = intArrayOf(5, 1, 6, 4, 5, 1, 6, 1),
            leadDuty = 0.5f,
        )

        // REDDIT (3 crunchy forum synth loops)
        MusicTrack.REDDIT_1 -> TrackPattern(
            bpm = 134, baseMidi = 55, scale = dorian,
            leadSeq = intArrayOf(0, 3, 2, 0, 4, 3, 5, 4, 2, 3, 0, -1, 6, 5, 4, 2),
            bassSeq = intArrayOf(0, 0, 2, 2, 4, 4, 3, 3),
            arpOffsets = intArrayOf(0, 3, 7, 10),
            drumPattern = intArrayOf(5, 4, 2, 4, 5, 4, 6, 1),
            leadDuty = 0.5f,
        )
        MusicTrack.REDDIT_2 -> TrackPattern(
            bpm = 140, baseMidi = 58, scale = minor,
            leadSeq = intArrayOf(0, 0, 5, 4, 3, 2, 3, -1, 4, 4, 7, 5, 4, 3, 2, 0),
            bassSeq = intArrayOf(0, 5, 3, 4),
            arpOffsets = intArrayOf(0, 7, 10, 12),
            drumPattern = intArrayOf(5, 1, 6, 4, 5, 4, 2, 6),
            leadDuty = 0.25f,
        )
        MusicTrack.REDDIT_3 -> TrackPattern(
            bpm = 138, baseMidi = 60, scale = pentMinor,
            leadSeq = intArrayOf(4, 2, 0, 2, 3, 5, 4, 2, 5, 4, 3, 2, 0, -1, 4, -1),
            bassSeq = intArrayOf(0, 0, 4, 4, 5, 5, 2, 2),
            arpOffsets = intArrayOf(0, 5, 7, 12),
            drumPattern = intArrayOf(5, 4, 6, 0, 5, 1, 6, 4),
            leadDuty = 0.25f,
        )

        // THREADS (3 sleek minimalist dark-pulse grooves)
        MusicTrack.THREADS_1 -> TrackPattern(
            bpm = 124, baseMidi = 62, scale = minor,
            leadSeq = intArrayOf(0, -1, 4, -1, 3, 2, 0, -1, 5, -1, 4, -1, 2, 3, 1, -1),
            bassSeq = intArrayOf(0, 0, 3, 3, 5, 5, 4, 4),
            arpOffsets = intArrayOf(0, 3, 7, 14),
            drumPattern = intArrayOf(5, 0, 4, 0, 6, 0, 4, 1),
            leadDuty = 0.5f,
        )
        MusicTrack.THREADS_2 -> TrackPattern(
            bpm = 130, baseMidi = 60, scale = dorian,
            leadSeq = intArrayOf(7, 5, 4, 2, 3, -1, 4, 5, 6, 5, 3, 2, 0, -1, 2, -1),
            bassSeq = intArrayOf(0, 2, 4, 3),
            arpOffsets = intArrayOf(0, 7, 11, 12),
            drumPattern = intArrayOf(5, 4, 6, 4, 5, 0, 6, 4),
            leadDuty = 0.25f,
        )
        MusicTrack.THREADS_3 -> TrackPattern(
            bpm = 136, baseMidi = 57, scale = pentMinor,
            leadSeq = intArrayOf(0, 2, 3, 5, 4, 3, 2, 0, 2, 4, 5, 7, 5, 4, 3, -1),
            bassSeq = intArrayOf(0, 0, 5, 5, 3, 3, 4, 4),
            arpOffsets = intArrayOf(0, 3, 10, 12),
            drumPattern = intArrayOf(5, 4, 2, 4, 5, 4, 6, 4),
            leadDuty = 0.5f,
        )

        // DISCORD (3 upbeat gamer/voice-call synth riffs)
        MusicTrack.DISCORD_1 -> TrackPattern(
            bpm = 142, baseMidi = 59, scale = minor,
            leadSeq = intArrayOf(0, 3, 7, 5, 4, 3, 2, 3, 4, 5, 7, 4, 3, 2, 0, -1),
            bassSeq = intArrayOf(0, 0, 6, 6, 5, 5, 4, 4),
            arpOffsets = intArrayOf(0, 3, 7, 12),
            drumPattern = intArrayOf(5, 4, 6, 1, 5, 4, 6, 5),
            leadDuty = 0.25f,
        )
        MusicTrack.DISCORD_2 -> TrackPattern(
            bpm = 146, baseMidi = 61, scale = dorian,
            leadSeq = intArrayOf(4, 4, 7, 5, 3, 5, 4, 2, 0, 3, 5, 7, 6, 4, 2, 0),
            bassSeq = intArrayOf(0, 3, 4, 5),
            arpOffsets = intArrayOf(0, 7, 12, 7),
            drumPattern = intArrayOf(5, 1, 6, 4, 5, 1, 6, 6),
            leadDuty = 0.25f,
        )
        MusicTrack.DISCORD_3 -> TrackPattern(
            bpm = 150, baseMidi = 56, scale = pentMinor,
            leadSeq = intArrayOf(7, 5, 4, 5, 7, 4, 3, 2, 0, 2, 3, 5, 4, 3, 2, -1),
            bassSeq = intArrayOf(0, 0, 4, 4, 3, 3, 5, 5),
            arpOffsets = intArrayOf(0, 5, 7, 10),
            drumPattern = intArrayOf(5, 4, 6, 5, 5, 1, 6, 4),
            leadDuty = 0.5f,
        )

        // WHATSAPP (3 bouncy upbeat notification pop grooves)
        MusicTrack.WHATSAPP_1 -> TrackPattern(
            bpm = 128, baseMidi = 63, scale = pentMajor,
            leadSeq = intArrayOf(0, 2, 4, 5, 4, 2, 3, -1, 0, 3, 4, 7, 5, 4, 2, -1),
            bassSeq = intArrayOf(0, 0, 4, 4, 2, 2, 3, 3),
            arpOffsets = intArrayOf(0, 4, 7, 12),
            drumPattern = intArrayOf(5, 4, 2, 4, 5, 0, 2, 6),
            leadDuty = 0.5f,
        )
        MusicTrack.WHATSAPP_2 -> TrackPattern(
            bpm = 132, baseMidi = 65, scale = major,
            leadSeq = intArrayOf(4, 2, 4, 5, 7, 5, 4, 2, 1, 2, 3, 5, 4, 2, 0, -1),
            bassSeq = intArrayOf(0, 3, 4, 5),
            arpOffsets = intArrayOf(0, 4, 7, 11),
            drumPattern = intArrayOf(5, 4, 6, 4, 5, 4, 2, 4),
            leadDuty = 0.25f,
        )
        MusicTrack.WHATSAPP_3 -> TrackPattern(
            bpm = 136, baseMidi = 60, scale = dorian,
            leadSeq = intArrayOf(0, 4, 3, 5, 4, 2, 0, 2, 3, 5, 7, 5, 4, 3, 2, -1),
            bassSeq = intArrayOf(0, 0, 2, 2, 3, 3, 4, 4),
            arpOffsets = intArrayOf(0, 7, 10, 12),
            drumPattern = intArrayOf(5, 0, 6, 4, 5, 1, 6, 4),
            leadDuty = 0.5f,
        )

        // SNAPCHAT (3 bright hyper-playful electro pop tracks)
        MusicTrack.SNAPCHAT_1 -> TrackPattern(
            bpm = 144, baseMidi = 64, scale = pentMajor,
            leadSeq = intArrayOf(0, 4, 5, 4, 7, 5, 4, 2, 0, 2, 4, 5, 4, 2, 0, -1),
            bassSeq = intArrayOf(0, 0, 3, 3, 4, 4, 2, 2),
            arpOffsets = intArrayOf(0, 4, 7, 12),
            drumPattern = intArrayOf(5, 4, 6, 4, 5, 4, 6, 1),
            leadDuty = 0.25f,
        )
        MusicTrack.SNAPCHAT_2 -> TrackPattern(
            bpm = 150, baseMidi = 62, scale = major,
            leadSeq = intArrayOf(7, 5, 4, 7, 6, 4, 2, 6, 5, 4, 2, 5, 4, 2, 0, -1),
            bassSeq = intArrayOf(0, 5, 3, 4),
            arpOffsets = intArrayOf(0, 4, 7, 14),
            drumPattern = intArrayOf(5, 1, 6, 4, 5, 1, 6, 5),
            leadDuty = 0.25f,
        )
        MusicTrack.SNAPCHAT_3 -> TrackPattern(
            bpm = 154, baseMidi = 66, scale = pentMinor,
            leadSeq = intArrayOf(0, 3, 4, 5, 7, 5, 4, 3, 2, 4, 5, 4, 3, 2, 0, -1),
            bassSeq = intArrayOf(0, 0, 4, 4, 5, 5, 3, 3),
            arpOffsets = intArrayOf(0, 7, 12, 10),
            drumPattern = intArrayOf(5, 4, 2, 5, 5, 4, 6, 6),
            leadDuty = 0.5f,
        )

        // MINI BOSS (driving tense riff!)
        MusicTrack.MINI_BOSS -> TrackPattern(
            bpm = 156, baseMidi = 55, scale = harmMinor,
            leadSeq = intArrayOf(0, 0, 3, 0, 6, 4, 3, 2, 0, 0, 3, 5, 7, 6, 4, 3),
            bassSeq = intArrayOf(0, 0, 6, 6, 5, 5, 4, 4),
            arpOffsets = intArrayOf(0, 3, 6, 12),
            drumPattern = intArrayOf(5, 1, 6, 1, 5, 1, 6, 6),
            leadDuty = 0.25f,
        )

        // FINAL BOSS (epic intense double-time battle!)
        MusicTrack.BOSS -> TrackPattern(
            bpm = 166, baseMidi = 52, scale = harmMinor,
            leadSeq = intArrayOf(0, 3, 4, 7, 6, 4, 3, 1, 0, 4, 5, 7, 8, 7, 6, 4, 7, 5, 4, 3, 2, 3, 4, 6, 7, 6, 5, 4, 3, 2, 1, 0),
            bassSeq = intArrayOf(0, 0, 0, 6, 5, 5, 4, 4, 3, 3, 6, 6, 5, 5, 4, 7),
            arpOffsets = intArrayOf(0, 3, 7, 12),
            drumPattern = intArrayOf(5, 1, 6, 5, 5, 1, 6, 7),
            leadDuty = 0.25f,
        )

        // INFINITE MODE (relentless high-energy arcade groove!)
        MusicTrack.INFINITE -> TrackPattern(
            bpm = 154, baseMidi = 59, scale = pentMinor,
            leadSeq = intArrayOf(0, 2, 4, 3, 5, 4, 2, 0, 4, 5, 7, 5, 4, 2, 3, 4),
            bassSeq = intArrayOf(0, 3, 4, 5),
            arpOffsets = intArrayOf(0, 7, 10, 12),
            drumPattern = intArrayOf(5, 4, 6, 1, 5, 4, 6, 5),
            leadDuty = 0.25f,
        )
    }

    companion object {
        private val major = intArrayOf(0, 2, 4, 5, 7, 9, 11, 12)
        private val minor = intArrayOf(0, 2, 3, 5, 7, 8, 10, 12)
        private val harmMinor = intArrayOf(0, 2, 3, 5, 7, 8, 11, 12, 14)
        private val dorian = intArrayOf(0, 2, 3, 5, 7, 9, 10, 12)
        private val pentMajor = intArrayOf(0, 2, 4, 7, 9, 12)
        private val pentMinor = intArrayOf(0, 3, 5, 7, 10, 12)

        fun forChapterAndLevel(chapterId: ChapterId, levelInChapter: Int): MusicTrack {
            val variant = (levelInChapter - 1).mod(3)
            return when (chapterId) {
                ChapterId.TUTORIAL -> listOf(MusicTrack.TUTORIAL_1, MusicTrack.TUTORIAL_2, MusicTrack.TUTORIAL_3)[variant]
                ChapterId.FACEBOOK -> listOf(MusicTrack.FACEBOOK_1, MusicTrack.FACEBOOK_2, MusicTrack.FACEBOOK_3)[variant]
                ChapterId.YOUTUBE -> listOf(MusicTrack.YOUTUBE_1, MusicTrack.YOUTUBE_2, MusicTrack.YOUTUBE_3)[variant]
                ChapterId.INSTAGRAM -> listOf(MusicTrack.INSTAGRAM_1, MusicTrack.INSTAGRAM_2, MusicTrack.INSTAGRAM_3)[variant]
                ChapterId.TIKTOK -> listOf(MusicTrack.TIKTOK_1, MusicTrack.TIKTOK_2, MusicTrack.TIKTOK_3)[variant]
                ChapterId.TWITTER -> listOf(MusicTrack.TWITTER_1, MusicTrack.TWITTER_2, MusicTrack.TWITTER_3)[variant]
                ChapterId.REDDIT -> listOf(MusicTrack.REDDIT_1, MusicTrack.REDDIT_2, MusicTrack.REDDIT_3)[variant]
                ChapterId.THREADS -> listOf(MusicTrack.THREADS_1, MusicTrack.THREADS_2, MusicTrack.THREADS_3)[variant]
                ChapterId.DISCORD -> listOf(MusicTrack.DISCORD_1, MusicTrack.DISCORD_2, MusicTrack.DISCORD_3)[variant]
                ChapterId.WHATSAPP -> listOf(MusicTrack.WHATSAPP_1, MusicTrack.WHATSAPP_2, MusicTrack.WHATSAPP_3)[variant]
                ChapterId.SNAPCHAT -> listOf(MusicTrack.SNAPCHAT_1, MusicTrack.SNAPCHAT_2, MusicTrack.SNAPCHAT_3)[variant]
            }
        }
    }
}
