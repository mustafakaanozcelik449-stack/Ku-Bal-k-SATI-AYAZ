package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEngine(context: Context) : TextToSpeech.OnInitListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    @Volatile var enabled: Boolean = true
    @Volatile private var lastBirdAudioMs: Long = 0L

    private data class SyrinxNote(
        val offsetMs: Int,
        val durationMs: Int,
        val startHz: Float,
        val peakHz: Float,
        val endHz: Float,
        val fmDepthHz: Float,
        val fmRateHz: Float,
        val harmonic2Weight: Float,
        val harmonic3Weight: Float,
        val breathNoise: Float,
        val gain: Float
    )

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val res = tts?.setLanguage(Locale("tr", "TR"))
            ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            if (!ttsReady) {
                tts?.setLanguage(Locale.getDefault())
                ttsReady = true
            }
            tts?.setPitch(1.42f)
            tts?.setSpeechRate(1.04f)
        }
    }

    /**
     * Plays procedural parrot speech cadence (syllable-matched formant chirps)
     * AND triggers Android TTS when available so talking birds genuinely vocalize.
     */
    fun speakParrotPhrase(phrase: String, pitch: Float = 1.42f) {
        if (!enabled || phrase.isBlank()) return
        if (ttsReady) {
            tts?.setPitch(pitch)
            tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "parrot_${System.currentTimeMillis()}")
        }
        scope.launch {
            val syllables = phrase.trim().split(" ").filter { it.isNotBlank() }.take(4)
            var offset = 0
            val notes = mutableListOf<SyrinxNote>()
            for (word in syllables) {
                val base = 1150f + (word.length.coerceIn(2, 8) * 85f)
                val isVowel = word.firstOrNull()?.lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')
                val dur = (78 + word.length * 11).coerceIn(85, 175)
                notes.add(
                    SyrinxNote(
                        offsetMs = offset,
                        durationMs = dur,
                        startHz = base,
                        peakHz = if (isVowel) base * 1.24f else base * 1.08f,
                        endHz = if (isVowel) base * 1.15f else base * 0.86f,
                        fmDepthHz = 42f,
                        fmRateHz = 22f,
                        harmonic2Weight = 0.24f,
                        harmonic3Weight = 0.10f,
                        breathNoise = 0.03f,
                        gain = 0.16f
                    )
                )
                offset += dur + 38
            }
            playSyrinxSequence(notes, totalMs = offset + 30)
        }
    }

    fun playBirdChirp(baseHz: Float = 1900f) {
        playRealisticBirdCall(speciesId = "", baseHz = baseHz)
    }

    /**
     * Realistic multi-harmonic avian syrinx synthesis with phase-continuous FM trills,
     * breath transients, and species-specific melodies.
     */
    fun playRealisticBirdCall(speciesId: String, baseHz: Float = 2200f, ambient: Boolean = false) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val cooldown = if (ambient) 2200L else 140L
        if (now - lastBirdAudioMs < cooldown) return
        lastBirdAudioMs = now

        val gainScale = if (ambient) 0.58f else 1.0f
        scope.launch {
            val f = baseHz.coerceIn(480f, 3900f)
            val notes: List<SyrinxNote> = when (speciesId) {
                "diamond_dove" -> listOf(
                    SyrinxNote(0, 170, 440f, 540f, 470f, 10f, 9f, 0.08f, 0.02f, 0.01f, 0.16f * gainScale),
                    SyrinxNote(210, 220, 460f, 595f, 430f, 12f, 8f, 0.09f, 0.02f, 0.01f, 0.17f * gainScale),
                    SyrinxNote(475, 250, 450f, 575f, 415f, 14f, 8f, 0.08f, 0.02f, 0.01f, 0.15f * gainScale)
                )

                "canary", "goldfinch", "siskin", "red_factor_canary" -> listOf(
                    SyrinxNote(0, 95, f * 0.90f, f * 1.28f, f * 1.05f, 140f, 34f, 0.18f, 0.06f, 0.02f, 0.15f * gainScale),
                    SyrinxNote(115, 110, f * 1.02f, f * 1.38f, f * 1.18f, 195f, 42f, 0.20f, 0.07f, 0.02f, 0.16f * gainScale),
                    SyrinxNote(245, 130, f * 1.15f, f * 1.46f, f * 0.98f, 220f, 46f, 0.22f, 0.08f, 0.02f, 0.16f * gainScale),
                    SyrinxNote(400, 90, f * 1.10f, f * 1.35f, f * 1.26f, 110f, 30f, 0.17f, 0.05f, 0.01f, 0.14f * gainScale)
                )

                "zebra_finch", "gouldian_finch", "java_sparrow" -> listOf(
                    SyrinxNote(0, 62, f * 0.92f, f * 1.22f, f * 0.85f, 55f, 24f, 0.26f, 0.12f, 0.03f, 0.15f * gainScale),
                    SyrinxNote(88, 68, f * 0.95f, f * 1.28f, f * 0.88f, 65f, 26f, 0.26f, 0.12f, 0.03f, 0.16f * gainScale),
                    SyrinxNote(185, 85, f * 1.05f, f * 1.35f, f * 1.15f, 80f, 28f, 0.22f, 0.09f, 0.02f, 0.15f * gainScale)
                )

                "budgie", "lovebird", "parrotlets" -> listOf(
                    SyrinxNote(0, 68, f * 0.82f, f * 1.18f, f * 1.02f, 95f, 28f, 0.20f, 0.08f, 0.03f, 0.16f * gainScale),
                    SyrinxNote(90, 58, f * 1.04f, f * 1.30f, f * 0.94f, 110f, 32f, 0.20f, 0.08f, 0.03f, 0.15f * gainScale),
                    SyrinxNote(170, 95, f * 0.90f, f * 1.34f, f * 1.18f, 135f, 36f, 0.18f, 0.07f, 0.02f, 0.16f * gainScale),
                    SyrinxNote(290, 64, f * 1.12f, f * 1.40f, f * 1.08f, 85f, 26f, 0.18f, 0.06f, 0.02f, 0.14f * gainScale)
                )

                "cockatiel", "rosella", "quaker_parrot" -> listOf(
                    SyrinxNote(0, 145, f * 0.78f, f * 1.25f, f * 1.22f, 36f, 12f, 0.14f, 0.04f, 0.02f, 0.17f * gainScale),
                    SyrinxNote(175, 165, f * 1.12f, f * 1.38f, f * 0.92f, 45f, 14f, 0.15f, 0.04f, 0.02f, 0.17f * gainScale),
                    SyrinxNote(365, 95, f * 0.98f, f * 1.32f, f * 1.28f, 30f, 16f, 0.12f, 0.03f, 0.02f, 0.15f * gainScale)
                )

                "african_grey", "amazon_parrot", "scarlet_macaw", "hyacinth_macaw",
                "umbrella_cockatoo", "eclectus", "toucan" -> listOf(
                    SyrinxNote(0, 145, f * 0.72f, f * 1.06f, f * 0.68f, 65f, 24f, 0.34f, 0.18f, 0.06f, 0.17f * gainScale),
                    SyrinxNote(185, 120, f * 0.88f, f * 1.22f, f * 0.96f, 52f, 18f, 0.30f, 0.14f, 0.04f, 0.16f * gainScale)
                )

                else -> {
                    val v = 0.94f + Random.nextFloat() * 0.12f
                    listOf(
                        SyrinxNote(0, 82, f * 0.88f * v, f * 1.26f * v, f * 1.04f * v, 110f, 30f, 0.20f, 0.07f, 0.02f, 0.16f * gainScale),
                        SyrinxNote(105, 96, f * 1.02f * v, f * 1.38f * v, f * 1.12f * v, 130f, 34f, 0.22f, 0.08f, 0.02f, 0.15f * gainScale),
                        SyrinxNote(225, 74, f * 1.10f * v, f * 1.34f * v, f * 0.96f * v, 85f, 26f, 0.18f, 0.06f, 0.02f, 0.13f * gainScale)
                    )
                }
            }
            val totalMs = (notes.maxOfOrNull { it.offsetMs + it.durationMs } ?: 200) + 40
            playSyrinxSequence(notes, totalMs)
        }
    }

    private fun playSyrinxSequence(notes: List<SyrinxNote>, totalMs: Int) {
        if (notes.isEmpty() || totalMs <= 0) return
        runCatching {
            val sampleRate = 22050
            val totalSamples = (sampleRate * totalMs) / 1000
            val mix = FloatArray(totalSamples)

            for (note in notes) {
                val startSample = (sampleRate * note.offsetMs) / 1000
                val nSamples = ((sampleRate * note.durationMs) / 1000).coerceAtLeast(16)
                var phase = 0.0
                for (i in 0 until nSamples) {
                    val idx = startSample + i
                    if (idx >= totalSamples) break
                    val u = i.toFloat() / nSamples
                    // Smooth arch pitch curve: start -> peak around u=0.38 -> end
                    val contour = if (u < 0.38f) {
                        val k = u / 0.38f
                        note.startHz + (note.peakHz - note.startHz) * sin(k * PI * 0.5).toFloat()
                    } else {
                        val k = (u - 0.38f) / 0.62f
                        note.peakHz + (note.endHz - note.peakHz) * (k * k)
                    }
                    val fm = note.fmDepthHz * sin(2.0 * PI * note.fmRateHz * (i.toDouble() / sampleRate)).toFloat()
                    val instHz = (contour + fm).coerceIn(180f, 7500f)
                    phase += (2.0 * PI * instHz) / sampleRate

                    // Asymmetric natural vocal envelope (fast attack ~12%, gentle decay)
                    val attack = (u / 0.12f).coerceIn(0f, 1f)
                    val release = exp((-u * 2.1f).toDouble()).toFloat()
                    val taper = if (u > 0.88f) ((1f - u) / 0.12f).coerceIn(0f, 1f) else 1f
                    val env = attack * release * taper

                    val fund = sin(phase)
                    val h2 = sin(phase * 2.0) * note.harmonic2Weight
                    val h3 = sin(phase * 3.0) * note.harmonic3Weight
                    val breath = if (u < 0.25f) ((Random.nextFloat() * 2f - 1f) * note.breathNoise * (1f - u * 4f)) else 0f

                    mix[idx] += ((fund + h2 + h3).toFloat() + breath) * env * note.gain
                }
            }

            val buffer = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val clipped = mix[i].coerceIn(-0.92f, 0.92f)
                buffer[i] = (clipped * Short.MAX_VALUE).toInt().toShort()
            }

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
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(totalMs.toLong() + 30L)
            track.stop()
            track.release()
        }
    }

    fun playThiefAlarm() {
        if (!enabled) return
        scope.launch {
            playToneBurst(durationMs = 130, startHz = 880f, endHz = 620f, volume = 0.22f, doublePulse = true)
        }
    }

    fun playPoliceSiren() {
        if (!enabled) return
        scope.launch {
            playToneBurst(durationMs = 180, startHz = 720f, endHz = 1040f, volume = 0.20f, doublePulse = false)
            Thread.sleep(35L)
            playToneBurst(durationMs = 180, startHz = 1040f, endHz = 700f, volume = 0.20f, doublePulse = false)
        }
    }

    fun playWaterSplash() {
        if (!enabled) return
        scope.launch {
            playToneBurst(durationMs = 120, startHz = 520f, endHz = 280f, volume = 0.14f, doublePulse = false)
        }
    }

    fun playCoinChime() {
        if (!enabled) return
        scope.launch {
            playToneBurst(durationMs = 90, startHz = 1180f, endHz = 1560f, volume = 0.18f, doublePulse = false)
        }
    }

    fun playUiPop() {
        if (!enabled) return
        scope.launch {
            playToneBurst(durationMs = 55, startHz = 680f, endHz = 880f, volume = 0.10f, doublePulse = false)
        }
    }

    fun playFootstep(outdoor: Boolean = false) {
        if (!enabled) return
        scope.launch {
            playToneBurst(
                durationMs = 38,
                startHz = if (outdoor) 190f else 145f,
                endHz = 82f,
                volume = 0.055f,
                doublePulse = false
            )
        }
    }

    fun playVehicleHorn(isAircraft: Boolean = false, isBoat: Boolean = false) {
        if (!enabled) return
        scope.launch {
            when {
                isAircraft -> playToneBurst(durationMs = 150, startHz = 740f, endHz = 920f, volume = 0.16f, doublePulse = false)
                isBoat -> playToneBurst(durationMs = 260, startHz = 185f, endHz = 172f, volume = 0.22f, doublePulse = false)
                else -> {
                    playToneBurst(durationMs = 95, startHz = 440f, endHz = 430f, volume = 0.20f, doublePulse = false)
                    Thread.sleep(55L)
                    playToneBurst(durationMs = 135, startHz = 540f, endHz = 530f, volume = 0.20f, doublePulse = false)
                }
            }
        }
    }

    private fun playToneBurst(
        durationMs: Int,
        startHz: Float,
        endHz: Float,
        volume: Float,
        doublePulse: Boolean
    ) {
        runCatching {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val freq = startHz + (endHz - startHz) * sin(t * PI).toFloat()
                phase += (2.0 * PI * freq) / sampleRate
                val env = if (doublePulse) {
                    val sub = (t * 2f) % 1f
                    sin(sub * PI).toFloat() * exp(-t * 1.4f)
                } else {
                    sin(t * PI).toFloat() * exp(-t * 2.0f)
                }
                val sample = sin(phase) * env * volume * Short.MAX_VALUE
                buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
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
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
            track.stop()
            track.release()
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }
}
