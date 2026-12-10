package com.example.game.render3d

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.opengl.GLES20
import android.opengl.GLUtils
import com.example.R
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class TexSlot {
    WHITE,
    WOOD,
    TILE,
    BRICK,
    GRASS,
    WATER,
    ASPHALT,
    AQUASCAPE,
    FEATHER,
    SCALES,
    PLASTER,
    FABRIC,
    FOLIAGE,
    SHOP_ART,
    BIRD_POSTER,
    FISH_POSTER
}

class TextureLibrary(private val context: Context) {
    private val texIds = IntArray(TexSlot.entries.size)
    private var lastBoundSlot: TexSlot? = null

    fun loadAll() {
        GLES20.glGenTextures(texIds.size, texIds, 0)
        uploadBitmap(TexSlot.WHITE, createWhiteBitmap(), mipmap = false)
        uploadBitmap(TexSlot.WOOD, decodeRes(R.drawable.img_tex_wood_1796575139207, 512), mipmap = true)
        uploadBitmap(TexSlot.TILE, decodeRes(R.drawable.img_tex_tile_1796575152631, 512), mipmap = true)
        uploadBitmap(TexSlot.BRICK, decodeRes(R.drawable.img_tex_brick_1796575140081, 512), mipmap = true)
        uploadBitmap(TexSlot.GRASS, decodeRes(R.drawable.img_tex_grass_1796575140850, 512), mipmap = true)
        uploadBitmap(TexSlot.WATER, createWaterBitmap(), mipmap = true)
        uploadBitmap(TexSlot.ASPHALT, createAsphaltBitmap(), mipmap = true)
        uploadBitmap(TexSlot.AQUASCAPE, createAquascapeBitmap(), mipmap = true)
        uploadBitmap(TexSlot.FEATHER, createFeatherBitmap(), mipmap = true)
        uploadBitmap(TexSlot.SCALES, createScalesBitmap(), mipmap = true)
        uploadBitmap(TexSlot.PLASTER, createPlasterBitmap(), mipmap = true)
        uploadBitmap(TexSlot.FABRIC, createFabricBitmap(), mipmap = true)
        uploadBitmap(TexSlot.FOLIAGE, createFoliageBitmap(), mipmap = true)
        uploadBitmap(TexSlot.SHOP_ART, createShopArtBitmap(), mipmap = true)
        uploadBitmap(TexSlot.BIRD_POSTER, createFallbackBirdPosterBitmap(), mipmap = true)
        uploadBitmap(TexSlot.FISH_POSTER, createFallbackFishPosterBitmap(), mipmap = true)
        lastBoundSlot = null
    }

    fun resetBindCache() {
        lastBoundSlot = null
    }

    fun checkOnlineTextureUpdates() {
        val pendingAqua = com.example.game.net.OnlineSpeciesRepository.pendingAquascapeBitmap.getAndSet(null)
        if (pendingAqua != null && !pendingAqua.isRecycled) {
            uploadBitmap(TexSlot.AQUASCAPE, pendingAqua, mipmap = true)
            lastBoundSlot = null
        }
        val pendingBird = com.example.game.net.OnlineSpeciesRepository.pendingBirdPosterBitmap.getAndSet(null)
        if (pendingBird != null && !pendingBird.isRecycled) {
            uploadBitmap(TexSlot.BIRD_POSTER, pendingBird, mipmap = true)
            lastBoundSlot = null
        }
        val pendingFish = com.example.game.net.OnlineSpeciesRepository.pendingFishPosterBitmap.getAndSet(null)
        if (pendingFish != null && !pendingFish.isRecycled) {
            uploadBitmap(TexSlot.FISH_POSTER, pendingFish, mipmap = true)
            lastBoundSlot = null
        }
    }

    fun bind(slot: TexSlot) {
        if (lastBoundSlot == slot) return
        lastBoundSlot = slot
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[slot.ordinal])
    }

    private fun decodeRes(resId: Int, maxDim: Int): Bitmap {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, opts)
        var sample = 1
        while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
            sample *= 2
        }
        val loadOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return BitmapFactory.decodeResource(context.resources, resId, loadOpts) ?: createWhiteBitmap()
    }

    private fun uploadBitmap(slot: TexSlot, bmp: Bitmap, mipmap: Boolean) {
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[slot.ordinal])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT)
        if (mipmap) {
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        } else {
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        }
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        if (mipmap) {
            GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
        }
        bmp.recycle()
    }

    private fun createWhiteBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(4, 4, Bitmap.Config.RGB_565)
        bmp.eraseColor(Color.WHITE)
        return bmp
    }

    private fun createWaterBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val pixels = IntArray(size * size)
        val invSize = 6.28318f / size.toFloat()
        for (y in 0 until size) {
            val v = y * invSize
            val cos2v = cos(v * 2f)
            val v3 = v * 3f
            val v4 = v * 4f
            val rowOff = y * size
            for (x in 0 until size) {
                val u = x * invSize
                val w1 = sin(u * 3f + cos2v) * cos(v3 - sin(u * 2f))
                val w2 = sin(u * 6f - v4) * 0.45f
                val caustic = ((w1 + w2) * 0.35f + 0.5f).coerceIn(0f, 1f)
                val crest = if (caustic > 0.72f) (caustic - 0.72f) * 3.5f else 0f
                val r = (28 + caustic * 54 + crest * 70).toInt().coerceIn(0, 255)
                val g = (146 + caustic * 66 + crest * 45).toInt().coerceIn(0, 255)
                val b = (186 + caustic * 54 + crest * 30).toInt().coerceIn(0, 255)
                pixels[rowOff + x] = Color.rgb(r, g, b)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createAsphaltBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val pixels = IntArray(size * size)
        val rng = Random(42)
        val invSizePi2 = 6.28318f / size.toFloat()
        for (y in 0 until size) {
            val wear = 1f - 0.08f * kotlin.math.abs(sin(y * invSizePi2))
            val rowOff = y * size
            for (x in 0 until size) {
                val grain = rng.nextInt(-10, 11)
                val speckle = if (rng.nextInt(18) == 0) rng.nextInt(8, 22) else 0
                val base = ((68 + grain + speckle) * wear).toInt().coerceIn(38, 120)
                pixels[rowOff + x] = Color.rgb(base, base + 2, base + 6)
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createAquascapeBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, size.toFloat(),
                intArrayOf(Color.rgb(112, 224, 238), Color.rgb(28, 134, 152), Color.rgb(12, 68, 86)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, size * 0.8f,
                intArrayOf(Color.argb(65, 220, 255, 255), Color.argb(0, 220, 255, 255)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        for (i in 0..4) {
            val path = Path().apply {
                val x = 24f + i * 52f
                moveTo(x, 0f)
                lineTo(x + 22f, 0f)
                lineTo(x + 56f, 200f)
                lineTo(x + 12f, 200f)
                close()
            }
            canvas.drawPath(path, rayPaint)
        }
        val plantPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(135, 18, 102, 64) }
        for (i in 0..9) {
            val px = i * 28f + 8f
            canvas.drawOval(px - 10f, 118f, px + 14f, 260f, plantPaint)
        }
        return bmp
    }

    private fun createFeatherBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(246, 246, 246))
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(16, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(28, 0, 0, 0)
            style = Paint.Style.STROKE
            strokeWidth = 2.0f
        }
        val shaft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(54, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        val barb = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(18, 0, 0, 0)
            style = Paint.Style.STROKE
            strokeWidth = 1.1f
        }
        for (row in -1..12) {
            val y = row * 22f
            val xOff = if (row % 2 == 0) 0f else 18f
            for (col in -1..8) {
                val x = col * 36f + xOff
                canvas.drawOval(x + 2f, y - 14f, x + 34f, y + 26f, fillPaint)
                canvas.drawArc(x, y - 14f, x + 36f, y + 26f, 18f, 144f, false, rim)
                canvas.drawLine(x + 18f, y - 8f, x + 18f, y + 22f, shaft)
                canvas.drawLine(x + 18f, y + 2f, x + 6f, y + 12f, barb)
                canvas.drawLine(x + 18f, y + 2f, x + 30f, y + 12f, barb)
            }
        }
        return bmp
    }

    private fun createScalesBitmap(): Bitmap {
        val size = 256
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(242, 247, 252))
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 0, 26, 52)
            style = Paint.Style.STROKE
            strokeWidth = 2.1f
        }
        val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(30, 255, 255, 255)
            style = Paint.Style.FILL
        }
        val shine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, 255, 255, 255)
            style = Paint.Style.FILL
        }
        for (row in -1..12) {
            val y = row * 20f
            val xOff = if (row % 2 == 0) 0f else 13f
            for (col in -1..11) {
                val x = col * 26f + xOff
                canvas.drawOval(x + 2f, y + 2f, x + 24f, y + 22f, inner)
                canvas.drawArc(x, y, x + 26f, y + 24f, 15f, 150f, false, rim)
                canvas.drawCircle(x + 11f, y + 9f, 3.2f, shine)
            }
        }
        return bmp
    }

    private fun createPlasterBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val pixels = IntArray(size * size)
        val rng = Random(99)
        for (y in 0 until size) {
            val cosY = cos(y * 0.12f)
            val rowOff = y * size
            for (x in 0 until size) {
                val wave = (sin(x * 0.16f) * cosY * 4f).toInt()
                val grain = rng.nextInt(-6, 7)
                val v = (242 + wave + grain).coerceIn(215, 255)
                pixels[rowOff + x] = Color.rgb(v, (v - 2).coerceAtLeast(210), (v - 6).coerceAtLeast(204))
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        return bmp
    }

    private fun createFabricBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(238, 238, 240))
        val warp = Paint().apply {
            color = Color.argb(24, 0, 0, 0)
            strokeWidth = 2f
        }
        val weft = Paint().apply {
            color = Color.argb(22, 255, 255, 255)
            strokeWidth = 2f
        }
        for (i in 0 until size step 6) {
            canvas.drawLine(i.toFloat(), 0f, i.toFloat(), size.toFloat(), warp)
            canvas.drawLine(0f, i.toFloat(), size.toFloat(), i.toFloat(), weft)
        }
        return bmp
    }

    private fun createFoliageBitmap(): Bitmap {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(220, 238, 214))
        val vein = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(55, 255, 255, 225)
            strokeWidth = 3f
            style = Paint.Style.STROKE
        }
        val darkVein = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(42, 18, 60, 24)
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }
        // Central leaf midrib & side veins
        canvas.drawLine(size * 0.5f, 0f, size * 0.5f, size.toFloat(), vein)
        for (y in 20 until size step 28) {
            canvas.drawLine(size * 0.5f, y.toFloat(), 16f, (y - 26).toFloat(), darkVein)
            canvas.drawLine(size * 0.5f, y.toFloat(), size - 16f, (y - 26).toFloat(), darkVein)
        }
        return bmp
    }

    private fun createShopArtBitmap(): Bitmap {
        val w = 1024
        val h = 512
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)

        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(24, 98, 96), Color.rgb(12, 54, 58)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 194, 72)
            style = Paint.Style.STROKE
            strokeWidth = 14f
        }
        canvas.drawRect(18f, 18f, w - 18f, h - 18f, outerBorder)
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, 255, 232, 165)
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRect(34f, 34f, w - 34f, h - 34f, innerBorder)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 246, 220)
            textSize = 86f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            setShadowLayer(6f, 0f, 4f, Color.argb(150, 0, 0, 0))
        }
        canvas.drawText("KUŞ & AKVA DÜNYASI", w * 0.5f, 228f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(248, 204, 102)
            textSize = 40f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("CANLI KUŞLAR  •  TROPİK AKVARYUM  •  ÜRETİM", w * 0.5f, 316f, subPaint)

        // Left Bird Emblem & Right Fish Emblem
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(46, 255, 255, 255) }
        canvas.drawCircle(116f, 392f, 52f, badgeBg)
        canvas.drawCircle(w - 116f, 392f, 52f, badgeBg)
        val goldFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(248, 204, 102) }
        // Bird icon silhouette
        canvas.drawOval(86f, 376f, 140f, 418f, goldFill)
        canvas.drawCircle(138f, 374f, 18f, goldFill)
        // Fish icon silhouette
        canvas.drawOval(w - 146f, 372f, w - 92f, 412f, goldFill)
        val tail = Path().apply {
            moveTo(w - 92f, 392f)
            lineTo(w - 68f, 370f)
            lineTo(w - 68f, 414f)
            close()
        }
        canvas.drawPath(tail, goldFill)
        return bmp
    }

    private fun createFallbackBirdPosterBitmap(): Bitmap {
        val w = 256
        val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(42, 134, 122), Color.rgb(24, 72, 82)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 213, 79) }
        canvas.drawOval(78f, 70f, 178f, 186f, body)
        val wing = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(66, 165, 245) }
        canvas.drawOval(98f, 102f, 174f, 178f, wing)
        return bmp
    }

    private fun createFallbackFishPosterBitmap(): Bitmap {
        val w = 256
        val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565)
        val canvas = Canvas(bmp)
        val bg = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(20, 122, 146), Color.rgb(10, 52, 76)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 138, 80) }
        canvas.drawOval(72f, 84f, 184f, 172f, body)
        val fin = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(77, 208, 225) }
        canvas.drawOval(48f, 96f, 90f, 160f, fin)
        return bmp
    }
}
