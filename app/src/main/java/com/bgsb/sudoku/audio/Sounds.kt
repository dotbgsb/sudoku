package com.bgsb.sudoku.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

enum class Sfx { TAP, PLACE, NOTE, ERASE, ERROR, WIN, UNLOCK, START }

class Sounds(private val context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val loaded = mutableMapOf<Pair<String, Sfx>, Int>()

    fun play(pack: String, sfx: Sfx) {
        val id = loaded.getOrPut(pack to sfx) { load(pack, sfx) }
        pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun preload(pack: String) {
        for (s in Sfx.entries) if (pack to s !in loaded) loaded[pack to s] = load(pack, s)
    }

    private fun load(pack: String, sfx: Sfx): Int {
        val file = File(context.cacheDir, "sfx-v1-$pack-${sfx.name.lowercase()}.wav")
        if (!file.exists()) file.writeBytes(wav(Synth.render(pack, sfx)))
        return pool.load(file.path, 1)
    }

    private fun wav(samples: FloatArray): ByteArray {
        val rate = Synth.RATE
        val data = samples.size * 2
        val buf = ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN)
        buf.put("RIFF".toByteArray()).putInt(36 + data).put("WAVE".toByteArray())
        buf.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(1).putInt(rate).putInt(rate * 2).putShort(2).putShort(16)
        buf.put("data".toByteArray()).putInt(data)
        for (s in samples) buf.putShort((s.coerceIn(-1f, 1f) * 32000).toInt().toShort())
        return buf.array()
    }
}

object Synth {
    const val RATE = 22050

    private fun buffer(seconds: Double) = FloatArray((seconds * RATE).toInt())

    private fun tone(
        out: FloatArray,
        start: Double,
        freq: Double,
        length: Double,
        gain: Double,
        decay: Double,
        wave: (Double) -> Double = { sin(it) },
        slide: Double = 0.0,
    ) {
        val s0 = (start * RATE).toInt()
        val n = (length * RATE).toInt()
        var phase = 0.0
        for (k in 0 until n) {
            val idx = s0 + k
            if (idx >= out.size) break
            val t = k.toDouble() / RATE
            val f = freq * exp(-slide * t)
            phase += 2 * PI * f / RATE
            val env = exp(-t * decay) * minOf(1.0, k / 40.0)
            out[idx] += (wave(phase) * env * gain).toFloat()
        }
    }

    private fun noise(out: FloatArray, start: Double, length: Double, gain: Double, decay: Double, seed: Int) {
        val r = Random(seed)
        val s0 = (start * RATE).toInt()
        val n = (length * RATE).toInt()
        var last = 0.0
        for (k in 0 until n) {
            val idx = s0 + k
            if (idx >= out.size) break
            val t = k.toDouble() / RATE
            val white = r.nextDouble(-1.0, 1.0)
            val hp = white - last
            last = white
            out[idx] += (hp * exp(-t * decay) * gain).toFloat()
        }
    }

    private val square: (Double) -> Double = { sign(sin(it)) * 0.6 }
    private val tri: (Double) -> Double = { 2 / PI * kotlin.math.asin(sin(it)) }

    fun render(pack: String, sfx: Sfx): FloatArray = when (pack) {
        "pads" -> pads(sfx)
        "chip" -> chip(sfx)
        "typewriter" -> typewriter(sfx)
        "glass" -> glass(sfx)
        else -> click(sfx)
    }

    private fun arp(out: FloatArray, notes: List<Double>, step: Double, length: Double, gain: Double, decay: Double, wave: (Double) -> Double) {
        notes.forEachIndexed { i, f -> tone(out, i * step, f, length, gain, decay, wave) }
    }

    private fun click(sfx: Sfx): FloatArray {
        val o = buffer(if (sfx == Sfx.WIN || sfx == Sfx.UNLOCK || sfx == Sfx.START) 0.9 else 0.12)
        when (sfx) {
            Sfx.TAP -> { noise(o, 0.0, 0.03, 0.35, 180.0, 1); tone(o, 0.0, 2400.0, 0.03, 0.2, 160.0) }
            Sfx.PLACE -> { noise(o, 0.0, 0.04, 0.4, 140.0, 2); tone(o, 0.0, 1500.0, 0.06, 0.35, 70.0) }
            Sfx.NOTE -> tone(o, 0.0, 2900.0, 0.03, 0.25, 140.0)
            Sfx.ERASE -> tone(o, 0.0, 900.0, 0.06, 0.3, 60.0, slide = 12.0)
            Sfx.ERROR -> { tone(o, 0.0, 220.0, 0.1, 0.4, 25.0, tri); tone(o, 0.0, 233.0, 0.1, 0.3, 25.0, tri) }
            Sfx.WIN -> arp(o, listOf(523.3, 659.3, 784.0, 1046.5), 0.09, 0.5, 0.3, 7.0, tri)
            Sfx.UNLOCK -> arp(o, listOf(784.0, 1174.7, 1568.0), 0.07, 0.6, 0.28, 6.0, tri)
            Sfx.START -> arp(o, listOf(392.0, 523.3), 0.08, 0.4, 0.28, 8.0, tri)
        }
        return o
    }

    private fun pads(sfx: Sfx): FloatArray {
        val o = buffer(if (sfx == Sfx.WIN || sfx == Sfx.UNLOCK || sfx == Sfx.START) 1.0 else 0.25)
        when (sfx) {
            Sfx.TAP -> noise(o, 0.0, 0.05, 0.35, 90.0, 3)
            Sfx.PLACE -> tone(o, 0.0, 180.0, 0.2, 0.8, 18.0, slide = 14.0)
            Sfx.NOTE -> { noise(o, 0.0, 0.04, 0.3, 120.0, 4); tone(o, 0.0, 6000.0, 0.02, 0.05, 200.0) }
            Sfx.ERASE -> { noise(o, 0.0, 0.12, 0.4, 35.0, 5); tone(o, 0.0, 240.0, 0.1, 0.4, 30.0, slide = 6.0) }
            Sfx.ERROR -> { tone(o, 0.0, 70.0, 0.2, 0.8, 12.0, tri, slide = 3.0); noise(o, 0.0, 0.1, 0.3, 40.0, 6) }
            Sfx.WIN -> {
                for (i in 0 until 4) {
                    tone(o, i * 0.12, 160.0, 0.2, 0.7, 18.0, slide = 14.0)
                    noise(o, i * 0.12 + 0.06, 0.05, 0.25, 90.0, 7 + i)
                }
                tone(o, 0.48, 523.3, 0.5, 0.3, 5.0, tri)
            }
            Sfx.UNLOCK -> { tone(o, 0.0, 160.0, 0.2, 0.7, 18.0, slide = 14.0); arp(o, listOf(659.3, 987.8), 0.1, 0.5, 0.25, 6.0, tri) }
            Sfx.START -> { tone(o, 0.0, 160.0, 0.2, 0.7, 18.0, slide = 14.0); noise(o, 0.12, 0.05, 0.25, 90.0, 20); tone(o, 0.12, 392.0, 0.4, 0.25, 7.0, tri) }
        }
        return o
    }

    private fun chip(sfx: Sfx): FloatArray {
        val o = buffer(if (sfx == Sfx.WIN || sfx == Sfx.UNLOCK || sfx == Sfx.START) 0.9 else 0.15)
        when (sfx) {
            Sfx.TAP -> tone(o, 0.0, 1760.0, 0.03, 0.2, 60.0, square)
            Sfx.PLACE -> { tone(o, 0.0, 880.0, 0.04, 0.25, 30.0, square); tone(o, 0.04, 1320.0, 0.05, 0.2, 30.0, square) }
            Sfx.NOTE -> tone(o, 0.0, 2640.0, 0.03, 0.15, 60.0, square)
            Sfx.ERASE -> tone(o, 0.0, 660.0, 0.1, 0.25, 15.0, square, slide = 10.0)
            Sfx.ERROR -> { tone(o, 0.0, 196.0, 0.06, 0.3, 10.0, square); tone(o, 0.07, 147.0, 0.08, 0.3, 10.0, square) }
            Sfx.WIN -> arp(o, listOf(523.3, 659.3, 784.0, 1046.5, 1318.5), 0.08, 0.12, 0.25, 10.0, square)
            Sfx.UNLOCK -> arp(o, listOf(1046.5, 1568.0, 2093.0), 0.06, 0.1, 0.22, 12.0, square)
            Sfx.START -> arp(o, listOf(523.3, 784.0), 0.07, 0.1, 0.22, 12.0, square)
        }
        return o
    }

    private fun typewriter(sfx: Sfx): FloatArray {
        val o = buffer(if (sfx == Sfx.WIN || sfx == Sfx.UNLOCK || sfx == Sfx.START) 1.2 else 0.15)
        when (sfx) {
            Sfx.TAP -> { noise(o, 0.0, 0.02, 0.5, 250.0, 10); noise(o, 0.012, 0.02, 0.3, 300.0, 11) }
            Sfx.PLACE -> { noise(o, 0.0, 0.04, 0.6, 120.0, 12); tone(o, 0.0, 3200.0, 0.02, 0.15, 220.0); noise(o, 0.025, 0.02, 0.3, 300.0, 13) }
            Sfx.NOTE -> noise(o, 0.0, 0.02, 0.35, 300.0, 14)
            Sfx.ERASE -> { noise(o, 0.0, 0.1, 0.35, 30.0, 15) }
            Sfx.ERROR -> { noise(o, 0.0, 0.05, 0.6, 80.0, 16); tone(o, 0.0, 150.0, 0.08, 0.3, 40.0, tri) }
            Sfx.WIN, Sfx.UNLOCK, Sfx.START -> {
                noise(o, 0.0, 0.08, 0.4, 40.0, 17)
                tone(o, 0.12, 2093.0, 1.0, 0.3, 4.0)
                tone(o, 0.12, 4186.0, 0.8, 0.1, 6.0)
                tone(o, 0.12, 5274.0, 0.6, 0.06, 8.0)
            }
        }
        return o
    }

    private fun glass(sfx: Sfx): FloatArray {
        val o = buffer(if (sfx == Sfx.WIN || sfx == Sfx.UNLOCK || sfx == Sfx.START) 1.6 else 0.5)
        fun bell(t: Double, f: Double, g: Double) {
            tone(o, t, f, 1.4, g, 5.0)
            tone(o, t, f * 2.76, 0.8, g * 0.35, 9.0)
            tone(o, t, f * 5.4, 0.4, g * 0.15, 16.0)
        }
        when (sfx) {
            Sfx.TAP -> tone(o, 0.0, 3135.0, 0.1, 0.12, 40.0)
            Sfx.PLACE -> bell(0.0, 1318.5, 0.25)
            Sfx.NOTE -> tone(o, 0.0, 2637.0, 0.15, 0.1, 30.0)
            Sfx.ERASE -> tone(o, 0.0, 1975.5, 0.2, 0.15, 20.0, slide = 4.0)
            Sfx.ERROR -> { bell(0.0, 415.3, 0.2); bell(0.0, 440.0, 0.15) }
            Sfx.WIN -> listOf(1046.5, 1318.5, 1568.0, 2093.0).forEachIndexed { i, f -> bell(i * 0.1, f, 0.2) }
            Sfx.UNLOCK -> listOf(1568.0, 2349.3).forEachIndexed { i, f -> bell(i * 0.12, f, 0.22) }
            Sfx.START -> bell(0.0, 1046.5, 0.22)
        }
        return o
    }
}
