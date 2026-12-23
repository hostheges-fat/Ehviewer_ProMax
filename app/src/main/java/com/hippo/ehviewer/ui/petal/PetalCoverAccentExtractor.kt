package com.hippo.ehviewer.ui.petal

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.util.LruCache
import java.util.concurrent.Executor

object PetalCoverAccentExtractor {
    private val cache = LruCache<String, Int>(192)
    private val pending = HashMap<String, MutableList<AccentListener>>()

    fun interface AccentListener {
        fun onAccentReady(key: String, color: Int)
    }

    @JvmStatic
    fun request(key: String, bitmap: Bitmap, executor: Executor, main: Handler, listener: AccentListener) {
        val hit = synchronized(cache) { cache.get(key) }
        if (hit != null) {
            main.post { listener.onAccentReady(key, hit) }
            return
        }

        val shouldStart = synchronized(pending) {
            val listeners = pending[key]
            if (listeners != null) {
                listeners.add(listener)
                false
            } else {
                pending[key] = mutableListOf(listener)
                true
            }
        }
        if (!shouldStart) return

        try {
            executor.execute {
                val color = try {
                    val sample = if (android.os.Build.VERSION.SDK_INT >= 26 &&
                        bitmap.config == Bitmap.Config.HARDWARE
                    ) bitmap.copy(Bitmap.Config.ARGB_8888, false) else bitmap
                    if (sample == null || sample.isRecycled) {
                        null
                    } else {
                        try {
                            extract(sample)
                        } finally {
                            if (sample !== bitmap && !sample.isRecycled) sample.recycle()
                        }
                    }
                } catch (_: RuntimeException) {
                    null
                } catch (_: OutOfMemoryError) {
                    null
                }

                val listeners = synchronized(pending) { pending.remove(key).orEmpty() }
                if (color != null) synchronized(cache) { cache.put(key, color) }
                if (color != null && listeners.isNotEmpty()) {
                    main.post { listeners.forEach { it.onAccentReady(key, color) } }
                }
            }
        } catch (_: RuntimeException) {
            synchronized(pending) { pending.remove(key) }
        }
    }

    private data class Bucket(var weight: Float = 0f, var red: Float = 0f, var green: Float = 0f, var blue: Float = 0f)

    private fun extract(bitmap: Bitmap): Int? {
        if (bitmap.isRecycled || bitmap.width <= 0 || bitmap.height <= 0) return null
        val bins = Array(24) { Bucket() }
        val hsv = FloatArray(3)
        val sampleWidth = minOf(40, bitmap.width)
        val sampleHeight = minOf(40, bitmap.height)
        for (y in 0 until sampleHeight) {
            for (x in 0 until sampleWidth) {
                val px = ((x + .5f) * bitmap.width / sampleWidth).toInt().coerceIn(0, bitmap.width - 1)
                val py = ((y + .5f) * bitmap.height / sampleHeight).toInt().coerceIn(0, bitmap.height - 1)
                val color = bitmap.getPixel(px, py)
                if (Color.alpha(color) < 190) continue
                Color.colorToHSV(color, hsv)
                if (hsv[1] < .28f || hsv[2] < .22f || hsv[2] > .95f) continue
                val bucket = bins[(hsv[0] / 15f).toInt().coerceIn(0, 23)]
                val weight = .45f + hsv[1] * 1.5f + (1f - kotlin.math.abs(hsv[2] - .62f)) * .3f
                bucket.weight += weight
                bucket.red += Color.red(color) * weight
                bucket.green += Color.green(color) * weight
                bucket.blue += Color.blue(color) * weight
            }
        }
        val best = bins.maxByOrNull { it.weight } ?: return null
        if (best.weight <= 0f) return null
        return Color.rgb(
            (best.red / best.weight).toInt().coerceIn(0, 255),
            (best.green / best.weight).toInt().coerceIn(0, 255),
            (best.blue / best.weight).toInt().coerceIn(0, 255)
        )
    }
}
