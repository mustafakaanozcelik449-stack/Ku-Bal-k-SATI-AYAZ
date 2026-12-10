package com.example.game.render3d

import com.example.game.model.CityAndChainCatalog
import com.example.game.model.TurkeySeason
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

object MatId {
    const val STANDARD = 0f
    const val WATER = 1f
    const val EMISSIVE = 2f
    const val GLASS = 3f
    const val TILE = 4f
    const val WOOD = 5f
    const val GRASS = 6f
    const val MASONRY = 7f
}

/**
 * Packed interleaved 3D vertex buffer:
 * [x, y, z, nx, ny, nz, u, v, r, g, b, materialTag] = 12 floats per vertex.
 */
class MeshAccumulator(initialFloats: Int = 65536) {
    private var data = FloatArray(initialFloats)
    var floatCount = 0
        private set

    fun vertexCount(): Int = floatCount / 12

    private fun ensure(extra: Int) {
        if (floatCount + extra > data.size) {
            data = data.copyOf((data.size * 2).coerceAtLeast(floatCount + extra))
        }
    }

    fun addTriFull(
        x1: Float, y1: Float, z1: Float, nx1: Float, ny1: Float, nz1: Float, u1: Float, v1: Float,
        x2: Float, y2: Float, z2: Float, nx2: Float, ny2: Float, nz2: Float, u2: Float, v2: Float,
        x3: Float, y3: Float, z3: Float, nx3: Float, ny3: Float, nz3: Float, u3: Float, v3: Float,
        r: Float, g: Float, b: Float,
        mat: Float
    ) {
        ensure(36)
        val i = floatCount
        data[i] = x1; data[i + 1] = y1; data[i + 2] = z1; data[i + 3] = nx1; data[i + 4] = ny1; data[i + 5] = nz1; data[i + 6] = u1; data[i + 7] = v1; data[i + 8] = r; data[i + 9] = g; data[i + 10] = b; data[i + 11] = mat
        data[i + 12] = x2; data[i + 13] = y2; data[i + 14] = z2; data[i + 15] = nx2; data[i + 16] = ny2; data[i + 17] = nz2; data[i + 18] = u2; data[i + 19] = v2; data[i + 20] = r; data[i + 21] = g; data[i + 22] = b; data[i + 23] = mat
        data[i + 24] = x3; data[i + 25] = y3; data[i + 26] = z3; data[i + 27] = nx3; data[i + 28] = ny3; data[i + 29] = nz3; data[i + 30] = u3; data[i + 31] = v3; data[i + 32] = r; data[i + 33] = g; data[i + 34] = b; data[i + 35] = mat
        floatCount += 36
    }

    fun addQuadUv(
        x1: Float, y1: Float, z1: Float, u1: Float, v1: Float,
        x2: Float, y2: Float, z2: Float, u2: Float, v2: Float,
        x3: Float, y3: Float, z3: Float, u3: Float, v3: Float,
        x4: Float, y4: Float, z4: Float, u4: Float, v4: Float,
        nx: Float, ny: Float, nz: Float,
        r: Float, g: Float, b: Float,
        mat: Float = 0f
    ) {
        addTriFull(x1, y1, z1, nx, ny, nz, u1, v1, x2, y2, z2, nx, ny, nz, u2, v2, x3, y3, z3, nx, ny, nz, u3, v3, r, g, b, mat)
        addTriFull(x1, y1, z1, nx, ny, nz, u1, v1, x3, y3, z3, nx, ny, nz, u3, v3, x4, y4, z4, nx, ny, nz, u4, v4, r, g, b, mat)
    }

    fun addBox(
        minX: Float, minY: Float, minZ: Float,
        maxX: Float, maxY: Float, maxZ: Float,
        r: Float, g: Float, b: Float,
        mat: Float = 0f,
        uvScale: Float = 0.5f
    ) {
        val sx = (maxX - minX) * uvScale
        val sy = (maxY - minY) * uvScale
        val sz = (maxZ - minZ) * uvScale

        // Front (+Z)
        addQuadUv(minX, minY, maxZ, 0f, sy, maxX, minY, maxZ, sx, sy, maxX, maxY, maxZ, sx, 0f, minX, maxY, maxZ, 0f, 0f, 0f, 0f, 1f, r, g, b, mat)
        // Back (-Z)
        addQuadUv(maxX, minY, minZ, 0f, sy, minX, minY, minZ, sx, sy, minX, maxY, minZ, sx, 0f, maxX, maxY, minZ, 0f, 0f, 0f, 0f, -1f, r, g, b, mat)
        // Left (-X)
        addQuadUv(minX, minY, minZ, 0f, sy, minX, minY, maxZ, sz, sy, minX, maxY, maxZ, sz, 0f, minX, maxY, minZ, 0f, 0f, -1f, 0f, 0f, r, g, b, mat)
        // Right (+X)
        addQuadUv(maxX, minY, maxZ, 0f, sy, maxX, minY, minZ, sz, sy, maxX, maxY, minZ, sz, 0f, maxX, maxY, maxZ, 0f, 0f, 1f, 0f, 0f, r, g, b, mat)
        // Top (+Y)
        addQuadUv(minX, maxY, maxZ, 0f, sz, maxX, maxY, maxZ, sx, sz, maxX, maxY, minZ, sx, 0f, minX, maxY, minZ, 0f, 0f, 0f, 1f, 0f, r, g, b, mat)
        // Bottom (-Y)
        addQuadUv(minX, minY, minZ, 0f, sz, maxX, minY, minZ, sx, sz, maxX, minY, maxZ, sx, 0f, minX, minY, maxZ, 0f, 0f, 0f, -1f, 0f, r, g, b, mat)
    }

    fun addGableRoof(
        minX: Float, minY: Float, minZ: Float,
        maxX: Float, maxY: Float, maxZ: Float,
        r: Float, g: Float, b: Float,
        mat: Float = MatId.MASONRY,
        uvScale: Float = 0.5f
    ) {
        val midZ = (minZ + maxZ) * 0.5f
        val dy = maxY - minY
        val dz = (maxZ - minZ) * 0.5f
        val len = hypot(dy, dz).coerceAtLeast(0.01f)
        val ny = dz / len
        val nz = dy / len
        val sx = (maxX - minX) * uvScale
        val sl = len * uvScale

        // Front slope (+Z, +Y)
        addQuadUv(minX, minY, maxZ, 0f, sl, maxX, minY, maxZ, sx, sl, maxX, maxY, midZ, sx, 0f, minX, maxY, midZ, 0f, 0f, 0f, ny, nz, r, g, b, mat)
        // Back slope (-Z, +Y)
        addQuadUv(maxX, minY, minZ, 0f, sl, minX, minY, minZ, sx, sl, minX, maxY, midZ, sx, 0f, maxX, maxY, midZ, 0f, 0f, 0f, ny, -nz, r, g, b, mat)
        // Left gable (-X)
        addTriFull(minX, minY, minZ, -1f, 0f, 0f, 0f, sl, minX, minY, maxZ, -1f, 0f, 0f, sl, sl, minX, maxY, midZ, -1f, 0f, 0f, sl * 0.5f, 0f, r * 0.9f, g * 0.9f, b * 0.9f, mat)
        // Right gable (+X)
        addTriFull(maxX, minY, maxZ, 1f, 0f, 0f, 0f, sl, maxX, minY, minZ, 1f, 0f, 0f, sl, sl, maxX, maxY, midZ, 1f, 0f, 0f, sl * 0.5f, 0f, r * 0.9f, g * 0.9f, b * 0.9f, mat)
        // Underside
        addQuadUv(minX, minY, minZ, 0f, 1f, maxX, minY, minZ, 1f, 1f, maxX, minY, maxZ, 1f, 0f, minX, minY, maxZ, 0f, 0f, 0f, -1f, 0f, r * 0.7f, g * 0.7f, b * 0.7f, mat)
    }

    fun toPrimitiveMesh(): PrimitiveMesh {
        val bb = ByteBuffer.allocateDirect(floatCount * 4).order(ByteOrder.nativeOrder())
        val fb = bb.asFloatBuffer()
        fb.put(data, 0, floatCount)
        fb.position(0)
        return PrimitiveMesh(fb, vertexCount())
    }
}

data class PrimitiveMesh(
    val buffer: FloatBuffer,
    val vertexCount: Int,
    @Volatile var vboId: Int = 0
)

data class StaticWorldChunk(
    val cx: Float,
    val cz: Float,
    val radius: Float,
    val batches: Map<TexSlot, PrimitiveMesh>
)

private class ChunkedSlotAccumulator(
    private val slot: TexSlot,
    private val chunkSize: Float = 90f,
    private val cellAccumulators: MutableMap<Long, EnumMapSlotBucket>
) {
    private val originOffset = 320f

    private fun keyFor(x: Float, z: Float): Long {
        val ix = floor((x + originOffset) / chunkSize).toInt()
        val iz = floor((z + originOffset) / chunkSize).toInt()
        return (ix.toLong() shl 32) or (iz.toLong() and 0xFFFFFFFFL)
    }

    private fun accAt(x: Float, z: Float): MeshAccumulator {
        val k = keyFor(x, z)
        val bucket = cellAccumulators.getOrPut(k) {
            val ix = floor((x + originOffset) / chunkSize).toInt()
            val iz = floor((z + originOffset) / chunkSize).toInt()
            val cx = -originOffset + (ix + 0.5f) * chunkSize
            val cz = -originOffset + (iz + 0.5f) * chunkSize
            EnumMapSlotBucket(cx, cz, chunkSize * 0.78f)
        }
        return bucket.get(slot)
    }

    fun addBox(
        minX: Float, minY: Float, minZ: Float,
        maxX: Float, maxY: Float, maxZ: Float,
        r: Float, g: Float, b: Float,
        mat: Float = 0f,
        uvScale: Float = 0.5f
    ) {
        val spanX = maxX - minX
        val spanZ = maxZ - minZ
        if (spanX <= 58f && spanZ <= 58f) {
            accAt((minX + maxX) * 0.5f, (minZ + maxZ) * 0.5f)
                .addBox(minX, minY, minZ, maxX, maxY, maxZ, r, g, b, mat, uvScale)
            return
        }
        val nx = (spanX / 54f).toInt().coerceAtLeast(1)
        val nz = (spanZ / 54f).toInt().coerceAtLeast(1)
        val stepX = spanX / nx
        val stepZ = spanZ / nz
        for (ix in 0 until nx) {
            val x1 = minX + ix * stepX
            val x2 = if (ix == nx - 1) maxX else x1 + stepX
            for (iz in 0 until nz) {
                val z1 = minZ + iz * stepZ
                val z2 = if (iz == nz - 1) maxZ else z1 + stepZ
                accAt((x1 + x2) * 0.5f, (z1 + z2) * 0.5f)
                    .addBox(x1, minY, z1, x2, maxY, z2, r, g, b, mat, uvScale)
            }
        }
    }

    fun addGableRoof(
        minX: Float, minY: Float, minZ: Float,
        maxX: Float, maxY: Float, maxZ: Float,
        r: Float, g: Float, b: Float,
        mat: Float = MatId.MASONRY,
        uvScale: Float = 0.5f
    ) {
        accAt((minX + maxX) * 0.5f, (minZ + maxZ) * 0.5f)
            .addGableRoof(minX, minY, minZ, maxX, maxY, maxZ, r, g, b, mat, uvScale)
    }

    fun addQuadUv(
        x1: Float, y1: Float, z1: Float, u1: Float, v1: Float,
        x2: Float, y2: Float, z2: Float, u2: Float, v2: Float,
        x3: Float, y3: Float, z3: Float, u3: Float, v3: Float,
        x4: Float, y4: Float, z4: Float, u4: Float, v4: Float,
        nx: Float, ny: Float, nz: Float,
        r: Float, g: Float, b: Float,
        mat: Float = 0f
    ) {
        val cx = (x1 + x2 + x3 + x4) * 0.25f
        val cz = (z1 + z2 + z3 + z4) * 0.25f
        accAt(cx, cz).addQuadUv(x1, y1, z1, u1, v1, x2, y2, z2, u2, v2, x3, y3, z3, u3, v3, x4, y4, z4, u4, v4, nx, ny, nz, r, g, b, mat)
    }
}

private class EnumMapSlotBucket(
    val cx: Float,
    val cz: Float,
    val radius: Float
) {
    val map = LinkedHashMap<TexSlot, MeshAccumulator>(12)
    fun get(slot: TexSlot): MeshAccumulator = map.getOrPut(slot) { MeshAccumulator(4096) }
}

data class UrbanBlockDef(
    val x1: Float,
    val z1: Float,
    val x2: Float,
    val z2: Float,
    val height: Float,
    val r: Float,
    val g: Float,
    val b: Float,
    val isSkyscraper: Boolean = false,
    val hasStorefront: Boolean = true,
    val useBrick: Boolean = false
)

object World3DMeshBuilder {

    val DENSE_URBAN_BLOCKS: List<UrbanBlockDef> = listOf(
        // West Coast & Airport Strip (Z: -28..2)
        UrbanBlockDef(-196f, -27f, -170f, -8f, 15.5f, 0.90f, 0.86f, 0.80f, useBrick = true),
        UrbanBlockDef(-166f, -27f, -142f, -6f, 13.0f, 0.84f, 0.90f, 0.95f),
        UrbanBlockDef(-138f, -27f, -116f, -8f, 16.5f, 0.88f, 0.84f, 0.78f, useBrick = true),
        UrbanBlockDef(-112f, -27f, -97f, -6f, 12.5f, 0.94f, 0.88f, 0.82f),
        UrbanBlockDef(-86f, -27f, -65f, -12f, 15.0f, 0.86f, 0.82f, 0.78f, useBrick = true),
        UrbanBlockDef(-86f, -9.5f, -65f, 1.8f, 10.2f, 0.96f, 0.90f, 0.82f, useBrick = true),
        // East Core Connector (between existing East Tower and N-S Blvd)
        UrbanBlockDef(95.8f, -19.2f, 106.5f, 1.8f, 13.5f, 0.90f, 0.86f, 0.80f, useBrick = true),

        // West Central Market, Shopping Mall & Cultural Quarter (X: -86..-38)
        UrbanBlockDef(-85f, -74f, -64f, -42f, 16.0f, 0.84f, 0.88f, 0.94f),
        UrbanBlockDef(-60f, -74f, -38f, -58f, 13.5f, 0.92f, 0.86f, 0.78f, useBrick = true),
        UrbanBlockDef(-60f, -54f, -38f, -41f, 9.8f, 0.96f, 0.91f, 0.84f),
        UrbanBlockDef(-85f, -124f, -64f, -90f, 17.5f, 0.88f, 0.83f, 0.77f, useBrick = true),
        UrbanBlockDef(-60f, -124f, -38f, -90f, 14.0f, 0.86f, 0.90f, 0.93f),

        // North & West Villas Infill Townhouses & Neighborhood Shops (Z: -126..-88)
        UrbanBlockDef(-27f, -99f, -12f, -89f, 9.5f, 0.94f, 0.88f, 0.80f, useBrick = true),
        UrbanBlockDef(-8f, -99f, 7f, -89f, 8.8f, 0.96f, 0.92f, 0.86f),
        UrbanBlockDef(24f, -97f, 48f, -89f, 9.4f, 0.92f, 0.86f, 0.78f, useBrick = true),
        UrbanBlockDef(42f, -121f, 49f, -101f, 10.5f, 0.90f, 0.94f, 0.88f),
        UrbanBlockDef(60f, -99f, 82f, -89f, 9.6f, 0.88f, 0.92f, 0.96f),
        UrbanBlockDef(85f, -96f, 105f, -89f, 9.2f, 0.96f, 0.88f, 0.80f, useBrick = true),
        UrbanBlockDef(-188f, -99f, -154f, -89f, 9.4f, 0.94f, 0.90f, 0.84f),
        UrbanBlockDef(-148f, -99f, -100f, -89f, 9.8f, 0.90f, 0.86f, 0.80f, useBrick = true),
        UrbanBlockDef(-196f, -122f, -189f, -90f, 11.2f, 0.86f, 0.88f, 0.92f),
        UrbanBlockDef(-163f, -123f, -153f, -103f, 10.5f, 0.94f, 0.87f, 0.80f, useBrick = true),
        UrbanBlockDef(-128f, -123f, -120f, -103f, 10.5f, 0.88f, 0.92f, 0.88f),

        // Logistics Hub Annex (keeping 74..85, -62..-48 branch/cargo clear)
        UrbanBlockDef(58f, -55f, 72f, -42f, 11.0f, 0.82f, 0.85f, 0.88f, hasStorefront = false),

        // Hospital Annex, University Campus & North Midtown Lofts (Z: -186..-138)
        UrbanBlockDef(-85f, -147f, -63f, -138.5f, 11.5f, 0.94f, 0.96f, 0.98f),
        UrbanBlockDef(-59f, -147f, -38f, -138.5f, 12.0f, 0.90f, 0.94f, 0.97f),
        UrbanBlockDef(-27f, -184f, -4f, -156f, 17.0f, 0.88f, 0.84f, 0.78f, useBrick = true),
        UrbanBlockDef(2f, -184f, 26f, -156f, 18.5f, 0.84f, 0.88f, 0.93f),
        UrbanBlockDef(30f, -184f, 49f, -142f, 20.0f, 0.92f, 0.86f, 0.80f, useBrick = true),
        UrbanBlockDef(-27f, -152f, 25f, -140f, 9.6f, 0.95f, 0.91f, 0.84f),
        UrbanBlockDef(58f, -184f, 81f, -141f, 21.0f, 0.82f, 0.87f, 0.92f),
        UrbanBlockDef(84f, -184f, 106f, -141f, 24.0f, 0.88f, 0.84f, 0.79f, useBrick = true),

        // North Grand Residential Quarter Infill (Z: -246..-198)
        UrbanBlockDef(-85f, -244f, -62f, -202f, 21.0f, 0.86f, 0.84f, 0.80f, useBrick = true),
        UrbanBlockDef(-58f, -244f, -38f, -202f, 18.5f, 0.88f, 0.90f, 0.94f),
        UrbanBlockDef(39f, -242f, 49f, -204f, 19.5f, 0.90f, 0.85f, 0.79f, useBrick = true),
        UrbanBlockDef(94f, -242f, 106f, -204f, 22.0f, 0.84f, 0.88f, 0.93f),

        // West Airport Cargo, Hotels & Stadium Arena Plaza
        UrbanBlockDef(-194f, -184f, -160f, -141f, 14.0f, 0.80f, 0.84f, 0.89f, hasStorefront = false),
        UrbanBlockDef(-154f, -184f, -128f, -141f, 19.0f, 0.86f, 0.90f, 0.95f),
        UrbanBlockDef(-124f, -184f, -97f, -141f, 13.5f, 0.92f, 0.88f, 0.82f),
        UrbanBlockDef(-264f, -184f, -236f, -142f, 14.5f, 0.82f, 0.84f, 0.86f, hasStorefront = false),
        UrbanBlockDef(-232f, -184f, -208f, -142f, 15.5f, 0.84f, 0.82f, 0.80f, hasStorefront = false),
        UrbanBlockDef(-264f, -244f, -236f, -202f, 16.0f, 0.84f, 0.86f, 0.90f),
        UrbanBlockDef(-232f, -244f, -208f, -202f, 18.0f, 0.78f, 0.84f, 0.92f),

        // Downtown Financial Skyscraper Metropolis Infill (X: 117..315, Z: -246..-6)
        UrbanBlockDef(164f, -26f, 181f, -6f, 28.0f, 0.78f, 0.86f, 0.94f, isSkyscraper = true),
        UrbanBlockDef(302f, -26f, 315f, -6f, 22.0f, 0.88f, 0.86f, 0.82f, isSkyscraper = true),
        UrbanBlockDef(166f, -72f, 181f, -44f, 32.0f, 0.74f, 0.84f, 0.93f, isSkyscraper = true),
        UrbanBlockDef(303f, -74f, 315f, -46f, 24.0f, 0.84f, 0.88f, 0.92f, isSkyscraper = true),
        UrbanBlockDef(196f, -125f, 220f, -92f, 40.0f, 0.76f, 0.85f, 0.94f, isSkyscraper = true),
        UrbanBlockDef(228f, -125f, 253f, -92f, 34.0f, 0.88f, 0.84f, 0.80f, isSkyscraper = true),
        UrbanBlockDef(269f, -125f, 294f, -92f, 38.0f, 0.72f, 0.84f, 0.95f, isSkyscraper = true),
        UrbanBlockDef(298f, -125f, 315f, -94f, 26.0f, 0.86f, 0.88f, 0.90f, isSkyscraper = true),
        UrbanBlockDef(118f, -184f, 143f, -142f, 42.0f, 0.74f, 0.84f, 0.94f, isSkyscraper = true),
        UrbanBlockDef(150f, -184f, 181f, -140f, 52.0f, 0.68f, 0.80f, 0.96f, isSkyscraper = true),
        UrbanBlockDef(230f, -182f, 254f, -142f, 36.0f, 0.86f, 0.86f, 0.92f, isSkyscraper = true),
        UrbanBlockDef(269f, -184f, 294f, -142f, 32.0f, 0.80f, 0.86f, 0.93f, isSkyscraper = true),
        UrbanBlockDef(298f, -182f, 315f, -144f, 24.0f, 0.88f, 0.85f, 0.82f, isSkyscraper = true),
        UrbanBlockDef(118f, -244f, 145f, -200f, 38.0f, 0.78f, 0.86f, 0.93f, isSkyscraper = true),
        UrbanBlockDef(152f, -244f, 181f, -200f, 48.0f, 0.70f, 0.82f, 0.95f, isSkyscraper = true),
        UrbanBlockDef(196f, -244f, 223f, -202f, 44.0f, 0.76f, 0.86f, 0.94f, isSkyscraper = true),
        UrbanBlockDef(230f, -244f, 255f, -202f, 34.0f, 0.88f, 0.86f, 0.84f, isSkyscraper = true),
        UrbanBlockDef(269f, -244f, 295f, -202f, 30.0f, 0.80f, 0.85f, 0.92f, isSkyscraper = true),
        UrbanBlockDef(299f, -242f, 315f, -204f, 22.0f, 0.88f, 0.88f, 0.86f, isSkyscraper = true)
    )

    fun buildUnitCube(): PrimitiveMesh {
        val acc = MeshAccumulator(500)
        acc.addBox(-0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 1f, 1f, 1f, 0f, uvScale = 1f)
        return acc.toPrimitiveMesh()
    }

    fun buildUnitSphere(stacks: Int = 10, slices: Int = 14): PrimitiveMesh {
        val acc = MeshAccumulator(stacks * slices * 72)
        for (i in 0 until stacks) {
            val lat0 = PI * (-0.5 + i.toDouble() / stacks)
            val lat1 = PI * (-0.5 + (i + 1).toDouble() / stacks)
            val y0 = (0.5 * sin(lat0)).toFloat()
            val r0 = (0.5 * cos(lat0)).toFloat()
            val y1 = (0.5 * sin(lat1)).toFloat()
            val r1 = (0.5 * cos(lat1)).toFloat()
            val v0 = i.toFloat() / stacks
            val v1 = (i + 1).toFloat() / stacks

            for (j in 0 until slices) {
                val lon0 = 2.0 * PI * j / slices
                val lon1 = 2.0 * PI * (j + 1) / slices
                val u0 = j.toFloat() / slices
                val u1 = (j + 1).toFloat() / slices
                val c0 = cos(lon0).toFloat()
                val s0 = sin(lon0).toFloat()
                val c1 = cos(lon1).toFloat()
                val s1 = sin(lon1).toFloat()

                val nx00 = (cos(lat0) * c0).toFloat(); val ny00 = sin(lat0).toFloat(); val nz00 = (cos(lat0) * s0).toFloat()
                val nx10 = (cos(lat1) * c0).toFloat(); val ny10 = sin(lat1).toFloat(); val nz10 = (cos(lat1) * s0).toFloat()
                val nx11 = (cos(lat1) * c1).toFloat(); val ny11 = sin(lat1).toFloat(); val nz11 = (cos(lat1) * s1).toFloat()
                val nx01 = (cos(lat0) * c1).toFloat(); val ny01 = sin(lat0).toFloat(); val nz01 = (cos(lat0) * s1).toFloat()

                acc.addTriFull(
                    r0 * c0, y0, r0 * s0, nx00, ny00, nz00, u0, v0,
                    r1 * c0, y1, r1 * s0, nx10, ny10, nz10, u0, v1,
                    r1 * c1, y1, r1 * s1, nx11, ny11, nz11, u1, v1,
                    1f, 1f, 1f, 0f
                )
                acc.addTriFull(
                    r0 * c0, y0, r0 * s0, nx00, ny00, nz00, u0, v0,
                    r1 * c1, y1, r1 * s1, nx11, ny11, nz11, u1, v1,
                    r0 * c1, y0, r0 * s1, nx01, ny01, nz01, u1, v0,
                    1f, 1f, 1f, 0f
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    fun buildUnitCylinder(slices: Int = 14): PrimitiveMesh {
        val acc = MeshAccumulator(slices * 144)
        for (j in 0 until slices) {
            val lon0 = 2.0 * PI * j / slices
            val lon1 = 2.0 * PI * (j + 1) / slices
            val u0 = j.toFloat() / slices
            val u1 = (j + 1).toFloat() / slices
            val c0 = cos(lon0).toFloat()
            val s0 = sin(lon0).toFloat()
            val c1 = cos(lon1).toFloat()
            val s1 = sin(lon1).toFloat()
            val x0 = 0.5f * c0; val z0 = 0.5f * s0
            val x1 = 0.5f * c1; val z1 = 0.5f * s1

            acc.addTriFull(
                x0, -0.5f, z0, c0, 0f, s0, u0, 1f,
                x0, 0.5f, z0, c0, 0f, s0, u0, 0f,
                x1, 0.5f, z1, c1, 0f, s1, u1, 0f,
                1f, 1f, 1f, 0f
            )
            acc.addTriFull(
                x0, -0.5f, z0, c0, 0f, s0, u0, 1f,
                x1, 0.5f, z1, c1, 0f, s1, u1, 0f,
                x1, -0.5f, z1, c1, 0f, s1, u1, 1f,
                1f, 1f, 1f, 0f
            )
            acc.addTriFull(0f, 0.5f, 0f, 0f, 1f, 0f, 0.5f, 0.5f, x1, 0.5f, z1, 0f, 1f, 0f, 0.5f + x1, 0.5f + z1, x0, 0.5f, z0, 0f, 1f, 0f, 0.5f + x0, 0.5f + z0, 1f, 1f, 1f, 0f)
            acc.addTriFull(0f, -0.5f, 0f, 0f, -1f, 0f, 0.5f, 0.5f, x0, -0.5f, z0, 0f, -1f, 0f, 0.5f + x0, 0.5f + z0, x1, -0.5f, z1, 0f, -1f, 0f, 0.5f + x1, 0.5f + z1, 1f, 1f, 1f, 0f)
        }
        return acc.toPrimitiveMesh()
    }

    fun buildUnitCone(slices: Int = 12): PrimitiveMesh {
        val acc = MeshAccumulator(slices * 72)
        val nySlope = 0.4472f
        val nrSlope = 0.8944f
        for (j in 0 until slices) {
            val lon0 = 2.0 * PI * j / slices
            val lon1 = 2.0 * PI * (j + 1) / slices
            val u0 = j.toFloat() / slices
            val u1 = (j + 1).toFloat() / slices
            val c0 = cos(lon0).toFloat()
            val s0 = sin(lon0).toFloat()
            val c1 = cos(lon1).toFloat()
            val s1 = sin(lon1).toFloat()
            val cm = cos((lon0 + lon1) * 0.5).toFloat()
            val sm = sin((lon0 + lon1) * 0.5).toFloat()

            acc.addTriFull(
                0.5f * c0, -0.5f, 0.5f * s0, nrSlope * c0, nySlope, nrSlope * s0, u0, 1f,
                0f, 0.5f, 0f, nrSlope * cm, nySlope, nrSlope * sm, (u0 + u1) * 0.5f, 0f,
                0.5f * c1, -0.5f, 0.5f * s1, nrSlope * c1, nySlope, nrSlope * s1, u1, 1f,
                1f, 1f, 1f, 0f
            )
            acc.addTriFull(0f, -0.5f, 0f, 0f, -1f, 0f, 0.5f, 0.5f, 0.5f * c0, -0.5f, 0.5f * s0, 0f, -1f, 0f, 0f, 0f, 0.5f * c1, -0.5f, 0.5f * s1, 0f, -1f, 0f, 1f, 0f, 1f, 1f, 1f, 0f)
        }
        return acc.toPrimitiveMesh()
    }

    fun buildUnitWedge(): PrimitiveMesh {
        val acc = MeshAccumulator(360)
        acc.addGableRoof(-0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 1f, 1f, 1f, 0f, uvScale = 1f)
        return acc.toPrimitiveMesh()
    }

    /**
     * Smooth capsule along Y axis (-0.5..+0.5) for articulated human limbs, necks, and bird legs.
     */
    fun buildUnitCapsule(stacks: Int = 8, slices: Int = 12): PrimitiveMesh {
        val acc = MeshAccumulator(stacks * slices * 72)
        for (i in 0 until stacks) {
            val t0 = i.toFloat() / stacks
            val t1 = (i + 1).toFloat() / stacks
            val y0 = -0.5f + t0
            val y1 = -0.5f + t1
            val r0 = (0.5f * kotlin.math.sqrt((1f - ((t0 - 0.5f) * 2f) * ((t0 - 0.5f) * 2f)).coerceAtLeast(0f)) * 0.45f + 0.28f * sin(t0 * PI).toFloat()).coerceAtLeast(0.01f)
            val r1 = (0.5f * kotlin.math.sqrt((1f - ((t1 - 0.5f) * 2f) * ((t1 - 0.5f) * 2f)).coerceAtLeast(0f)) * 0.45f + 0.28f * sin(t1 * PI).toFloat()).coerceAtLeast(0.01f)
            val ny0 = (t0 - 0.5f) * 0.9f
            val ny1 = (t1 - 0.5f) * 0.9f

            for (j in 0 until slices) {
                val a0 = 2.0 * PI * j / slices
                val a1 = 2.0 * PI * (j + 1) / slices
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                val u0 = j.toFloat() / slices; val u1 = (j + 1).toFloat() / slices

                acc.addTriFull(
                    r0 * c0, y0, r0 * s0, c0, ny0, s0, u0, t0,
                    r1 * c0, y1, r1 * s0, c0, ny1, s0, u0, t1,
                    r1 * c1, y1, r1 * s1, c1, ny1, s1, u1, t1,
                    1f, 1f, 1f, 0f
                )
                acc.addTriFull(
                    r0 * c0, y0, r0 * s0, c0, ny0, s0, u0, t0,
                    r1 * c1, y1, r1 * s1, c1, ny1, s1, u1, t1,
                    r0 * c1, y0, r0 * s1, c1, ny0, s1, u1, t0,
                    1f, 1f, 1f, 0f
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Tailored flat-capped limb mesh (-0.5..+0.5 Y) for natural sleeves, trousers, and neck without balloon bulging.
     */
    fun buildUnitLimb(stacks: Int = 5, slices: Int = 10): PrimitiveMesh {
        val acc = MeshAccumulator(stacks * slices * 72 + slices * 72)
        fun radAt(t: Float): Float = when {
            t <= 0.15f -> 0.36f + (t / 0.15f) * 0.04f
            t <= 0.72f -> 0.40f + ((t - 0.15f) / 0.57f) * 0.07f
            else -> 0.47f - ((t - 0.72f) / 0.28f) * 0.03f
        }
        for (i in 0 until stacks) {
            val t0 = i.toFloat() / stacks
            val t1 = (i + 1).toFloat() / stacks
            val y0 = -0.5f + t0
            val y1 = -0.5f + t1
            val r0 = radAt(t0)
            val r1 = radAt(t1)
            for (j in 0 until slices) {
                val a0 = 2.0 * PI * j / slices
                val a1 = 2.0 * PI * (j + 1) / slices
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                val u0 = j.toFloat() / slices; val u1 = (j + 1).toFloat() / slices
                acc.addTriFull(r0 * c0, y0, r0 * s0, c0, 0f, s0, u0, t0, r1 * c0, y1, r1 * s0, c0, 0f, s0, u0, t1, r1 * c1, y1, r1 * s1, c1, 0f, s1, u1, t1, 1f, 1f, 1f, 0f)
                acc.addTriFull(r0 * c0, y0, r0 * s0, c0, 0f, s0, u0, t0, r1 * c1, y1, r1 * s1, c1, 0f, s1, u1, t1, r0 * c1, y0, r0 * s1, c1, 0f, s1, u1, t0, 1f, 1f, 1f, 0f)
            }
        }
        val rBot = radAt(0f)
        val rTop = radAt(1f)
        for (j in 0 until slices) {
            val a0 = 2.0 * PI * j / slices
            val a1 = 2.0 * PI * (j + 1) / slices
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
            acc.addTriFull(0f, 0.5f, 0f, 0f, 1f, 0f, 0.5f, 0.5f, rTop * c1, 0.5f, rTop * s1, 0f, 1f, 0f, 0.5f + rTop * c1, 0.5f + rTop * s1, rTop * c0, 0.5f, rTop * s0, 0f, 1f, 0f, 0.5f + rTop * c0, 0.5f + rTop * s0, 1f, 1f, 1f, 0f)
            acc.addTriFull(0f, -0.5f, 0f, 0f, -1f, 0f, 0.5f, 0.5f, rBot * c0, -0.5f, rBot * s0, 0f, -1f, 0f, 0.5f + rBot * c0, 0.5f + rBot * s0, rBot * c1, -0.5f, rBot * s1, 0f, -1f, 0f, 0.5f + rBot * c1, 0.5f + rBot * s1, 1f, 1f, 1f, 0f)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted stylized human hand (wrist at +0.45, tapered fingertips at -0.50, palm along X/Y).
     */
    fun buildUnitHand(): PrimitiveMesh {
        val acc = MeshAccumulator(480)
        // Sculpted palm block
        acc.addBox(-0.42f, -0.08f, -0.28f, 0.42f, 0.48f, 0.28f, 1f, 1f, 1f, 0f, uvScale = 1f)
        // Tapered four-finger wedge extending downward (-Y)
        acc.addBox(-0.38f, -0.52f, -0.20f, 0.38f, -0.06f, 0.20f, 0.96f, 0.96f, 0.96f, 0f, uvScale = 1f)
        return acc.toPrimitiveMesh()
    }

    /**
     * Tailored athletic V-taper human torso (-0.5 waist to +0.5 shoulders) with structured chest & flat back.
     */
    fun buildUnitTaperedTorso(rings: Int = 8, slices: Int = 12): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72 + slices * 72)
        fun rxAt(t: Float): Float = when {
            t < 0.80f -> 0.37f + 0.16f * (t / 0.80f)
            else -> 0.53f - 0.30f * ((t - 0.80f) / 0.20f)
        }
        fun rzAt(t: Float): Float = when {
            t < 0.72f -> 0.31f + 0.11f * sin((t / 0.72f) * PI * 0.60).toFloat()
            else -> 0.40f - 0.22f * ((t - 0.72f) / 0.28f)
        }
        for (i in 0 until rings) {
            val t0 = i.toFloat() / rings
            val t1 = (i + 1).toFloat() / rings
            val y0 = -0.5f + t0
            val y1 = -0.5f + t1
            val rx0 = rxAt(t0); val rz0 = rzAt(t0)
            val rx1 = rxAt(t1); val rz1 = rzAt(t1)
            val ny0 = if (t0 > 0.80f) 0.55f else -0.04f
            val ny1 = if (t1 > 0.80f) 0.60f else -0.04f

            for (j in 0 until slices) {
                val a0 = 2.0 * PI * j / slices
                val a1 = 2.0 * PI * (j + 1) / slices
                // Subtle squircle flattening so chest & back look tailored instead of round
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                val qx0 = kotlin.math.sign(c0) * kotlin.math.abs(c0).pow(0.82f)
                val qz0 = kotlin.math.sign(s0) * kotlin.math.abs(s0).pow(0.82f)
                val qx1 = kotlin.math.sign(c1) * kotlin.math.abs(c1).pow(0.82f)
                val qz1 = kotlin.math.sign(s1) * kotlin.math.abs(s1).pow(0.82f)
                val u0 = j.toFloat() / slices; val u1 = (j + 1).toFloat() / slices

                acc.addTriFull(
                    rx0 * qx0, y0, rz0 * qz0, c0, ny0, s0, u0, t0,
                    rx1 * qx0, y1, rz1 * qz0, c0, ny1, s0, u0, t1,
                    rx1 * qx1, y1, rz1 * qz1, c1, ny1, s1, u1, t1,
                    1f, 1f, 1f, 0f
                )
                acc.addTriFull(
                    rx0 * qx0, y0, rz0 * qz0, c0, ny0, s0, u0, t0,
                    rx1 * qx1, y1, rz1 * qz1, c1, ny1, s1, u1, t1,
                    rx0 * qx1, y0, rz0 * qz1, c1, ny0, s1, u1, t0,
                    1f, 1f, 1f, 0f
                )
            }
        }
        val rxTop = rxAt(1f); val rzTop = rzAt(1f)
        val rxBot = rxAt(0f); val rzBot = rzAt(0f)
        for (j in 0 until slices) {
            val a0 = 2.0 * PI * j / slices
            val a1 = 2.0 * PI * (j + 1) / slices
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
            acc.addTriFull(0f, 0.5f, 0f, 0f, 1f, 0f, 0.5f, 0.5f, rxTop * c1, 0.5f, rzTop * s1, 0f, 1f, 0f, 1f, 1f, rxTop * c0, 0.5f, rzTop * s0, 0f, 1f, 0f, 0f, 1f, 1f, 1f, 1f, 0f)
            acc.addTriFull(0f, -0.5f, 0f, 0f, -1f, 0f, 0.5f, 0.5f, rxBot * c0, -0.5f, rzBot * s0, 0f, -1f, 0f, 0f, 0f, rxBot * c1, -0.5f, rzBot * s1, 0f, -1f, 0f, 1f, 0f, 1f, 1f, 1f, 0f)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted multi-blade arching botanical leaf cluster (for lifelike aquarium & potted plants).
     */
    fun buildUnitLeafCluster(blades: Int = 5): PrimitiveMesh {
        val acc = MeshAccumulator(blades * 4 * 72)
        for (b in 0 until blades) {
            val angle = (2.0 * PI * b / blades).toFloat()
            val ca = cos(angle); val sa = sin(angle)
            val lean = 0.26f + (b % 2) * 0.14f
            val hScale = 0.80f + (b % 3) * 0.12f

            // 3 segments curving upward and outward from root (0,0,0)
            val segs = 3
            for (k in 0 until segs) {
                val t0 = k.toFloat() / segs
                val t1 = (k + 1).toFloat() / segs
                val y0 = t0 * hScale
                val y1 = t1 * hScale * (1f - t1 * 0.14f)
                val rOut0 = t0 * t0 * lean
                val rOut1 = t1 * t1 * lean
                val w0 = sin(t0 * PI * 0.85 + 0.15).toFloat() * 0.15f
                val w1 = sin(t1 * PI * 0.85 + 0.15).toFloat() * 0.15f * (1f - t1 * 0.55f)

                val cx0 = ca * rOut0; val cz0 = sa * rOut0
                val cx1 = ca * rOut1; val cz1 = sa * rOut1
                // Tangent perpendicular in XZ
                val px = -sa; val pz = ca

                val x0L = cx0 - px * w0; val z0L = cz0 - pz * w0
                val x0R = cx0 + px * w0; val z0R = cz0 + pz * w0
                val x1L = cx1 - px * w1; val z1L = cz1 - pz * w1
                val x1R = cx1 + px * w1; val z1R = cz1 + pz * w1

                // Front & back faces
                acc.addQuadUv(x0L, y0, z0L, 0f, 1f - t0, x0R, y0, z0R, 1f, 1f - t0, x1R, y1, z1R, 1f, 1f - t1, x1L, y1, z1L, 0f, 1f - t1, ca * 0.4f, 0.8f, sa * 0.4f, 1f, 1f, 1f, 0f)
                acc.addQuadUv(x0R, y0, z0R, 1f, 1f - t0, x0L, y0, z0L, 0f, 1f - t0, x1L, y1, z1L, 0f, 1f - t1, x1R, y1, z1R, 1f, 1f - t1, -ca * 0.4f, 0.8f, -sa * 0.4f, 0.92f, 0.96f, 0.92f, 0f)
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Parametric fusiform fish body oriented along +X (nose at +0.5, slender tail peduncle at -0.5).
     */
    fun buildUnitFishBody(rings: Int = 12, slices: Int = 12): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72)
        fun radiusY(t: Float): Float {
            // t=0 tail (-0.5), t=1 nose (+0.5)
            return (0.10f + 0.48f * sin(t.toDouble().pow(0.72) * PI).toFloat()).coerceAtLeast(0.02f)
        }
        fun radiusZ(t: Float): Float {
            return (0.04f + 0.36f * sin(t.toDouble().pow(0.78) * PI).toFloat()).coerceAtLeast(0.015f)
        }
        for (i in 0 until rings) {
            val t0 = i.toFloat() / rings
            val t1 = (i + 1).toFloat() / rings
            val x0 = -0.5f + t0
            val x1 = -0.5f + t1
            val ry0 = if (i == 0) 0.04f else radiusY(t0)
            val rz0 = if (i == 0) 0.02f else radiusZ(t0)
            val ry1 = if (i == rings - 1) 0.02f else radiusY(t1)
            val rz1 = if (i == rings - 1) 0.02f else radiusZ(t1)

            for (j in 0 until slices) {
                val a0 = 2.0 * PI * j / slices
                val a1 = 2.0 * PI * (j + 1) / slices
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                val u0 = t0; val u1 = t1
                val v0 = j.toFloat() / slices; val v1 = (j + 1).toFloat() / slices

                acc.addTriFull(
                    x0, ry0 * s0, rz0 * c0, (x0 * 0.4f), s0, c0, u0, v0,
                    x1, ry1 * s0, rz1 * c0, (x1 * 0.4f), s0, c0, u1, v0,
                    x1, ry1 * s1, rz1 * c1, (x1 * 0.4f), s1, c1, u1, v1,
                    1f, 1f, 1f, 0f
                )
                acc.addTriFull(
                    x0, ry0 * s0, rz0 * c0, (x0 * 0.4f), s0, c0, u0, v0,
                    x1, ry1 * s1, rz1 * c1, (x1 * 0.4f), s1, c1, u1, v1,
                    x0, ry0 * s1, rz0 * c1, (x0 * 0.4f), s1, c1, u0, v1,
                    1f, 1f, 1f, 0f
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Parametric sculpted avian torso oriented along +X (slender tail root at -0.5, proud chest at +0.3).
     */
    fun buildUnitBirdBody(rings: Int = 10, slices: Int = 12): PrimitiveMesh {
        val acc = MeshAccumulator(rings * slices * 72)
        fun rad(t: Float): Float = (0.04f + 0.46f * sin(t.toDouble().pow(0.76) * PI).toFloat()).coerceAtLeast(0.02f)
        fun yOff(t: Float): Float = -0.06f * sin(t * PI).toFloat() + (t - 0.5f) * 0.14f

        for (i in 0 until rings) {
            val t0 = i.toFloat() / rings
            val t1 = (i + 1).toFloat() / rings
            val x0 = -0.5f + t0
            val x1 = -0.5f + t1
            val r0 = if (i == 0) 0.03f else rad(t0)
            val r1 = if (i == rings - 1) 0.04f else rad(t1)
            val yo0 = yOff(t0); val yo1 = yOff(t1)

            for (j in 0 until slices) {
                val a0 = 2.0 * PI * j / slices
                val a1 = 2.0 * PI * (j + 1) / slices
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                acc.addTriFull(
                    x0, yo0 + r0 * s0, r0 * 0.88f * c0, x0 * 0.3f, s0, c0, t0, j.toFloat() / slices,
                    x1, yo1 + r1 * s0, r1 * 0.88f * c0, x1 * 0.3f, s0, c0, t1, j.toFloat() / slices,
                    x1, yo1 + r1 * s1, r1 * 0.88f * c1, x1 * 0.3f, s1, c1, t1, (j + 1).toFloat() / slices,
                    1f, 1f, 1f, 0f
                )
                acc.addTriFull(
                    x0, yo0 + r0 * s0, r0 * 0.88f * c0, x0 * 0.3f, s0, c0, t0, j.toFloat() / slices,
                    x1, yo1 + r1 * s1, r1 * 0.88f * c1, x1 * 0.3f, s1, c1, t1, (j + 1).toFloat() / slices,
                    x0, yo0 + r0 * s1, r0 * 0.88f * c1, x0 * 0.3f, s1, c1, t0, (j + 1).toFloat() / slices,
                    1f, 1f, 1f, 0f
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sleek forked/fan tail fin extending from X=0 back to X=-0.95 (thin double-sided silhouette).
     */
    fun buildUnitTailFin(): PrimitiveMesh {
        val acc = MeshAccumulator(240)
        // Upper lobe
        acc.addQuadUv(0f, -0.06f, 0.03f, 1f, 0.5f, -0.85f, 0.45f, 0.01f, 0f, 0f, -0.45f, 0.05f, 0.01f, 0.5f, 0.5f, 0f, 0.08f, 0.03f, 1f, 0.3f, 0f, 0f, 1f, 1f, 1f, 1f)
        acc.addQuadUv(0f, 0.08f, -0.03f, 1f, 0.3f, -0.45f, 0.05f, -0.01f, 0.5f, 0.5f, -0.85f, 0.45f, -0.01f, 0f, 0f, 0f, -0.06f, -0.03f, 1f, 0.5f, 0f, 0f, -1f, 1f, 1f, 1f)
        // Lower lobe
        acc.addQuadUv(0f, -0.08f, 0.03f, 1f, 0.7f, -0.45f, -0.05f, 0.01f, 0.5f, 0.5f, -0.85f, -0.45f, 0.01f, 0f, 1f, 0f, 0.06f, 0.03f, 1f, 0.5f, 0f, 0f, 1f, 1f, 1f, 1f)
        acc.addQuadUv(0f, 0.06f, -0.03f, 1f, 0.5f, -0.85f, -0.45f, -0.01f, 0f, 1f, -0.45f, -0.05f, -0.01f, 0.5f, 0.5f, 0f, -0.08f, -0.03f, 1f, 0.7f, 0f, 0f, -1f, 1f, 1f, 1f)
        return acc.toPrimitiveMesh()
    }

    /**
     * Curved hookbill beak pointing +X and curving downward at the tip.
     */
    fun buildUnitHookBeak(): PrimitiveMesh {
        val acc = MeshAccumulator(240)
        // Upper curved mandible (2 segments)
        acc.addTriFull(-0.2f, 0.16f, 0.18f, 0f, 1f, 0.2f, 0f, 0f, -0.2f, -0.05f, 0.22f, 0f, 0f, 1f, 0f, 1f, 0.35f, 0.05f, 0.08f, 0.3f, 0.5f, 0.8f, 0.6f, 0.4f, 1f, 1f, 1f, 0f)
        acc.addTriFull(-0.2f, 0.16f, -0.18f, 0f, 1f, -0.2f, 0f, 0f, 0.35f, 0.05f, -0.08f, 0.3f, 0.5f, -0.8f, 0.6f, 0.4f, -0.2f, -0.05f, -0.22f, 0f, 0f, -1f, 0f, 1f, 1f, 1f, 1f, 0f)
        acc.addTriFull(-0.2f, 0.16f, 0.18f, 0f, 1f, 0f, 0f, 0f, 0.35f, 0.05f, 0.08f, 0.3f, 0.9f, 0.2f, 0.6f, 0f, 0.35f, 0.05f, -0.08f, 0.3f, 0.9f, -0.2f, 0.6f, 1f, 1f, 1f, 1f, 0f)
        acc.addTriFull(-0.2f, 0.16f, 0.18f, 0f, 1f, 0f, 0f, 0f, 0.35f, 0.05f, -0.08f, 0.3f, 0.9f, -0.2f, 0.6f, 1f, -0.2f, 0.16f, -0.18f, 0f, 1f, 0f, 0f, 1f, 1f, 1f, 1f, 0f)
        // Hooked sharp tip
        acc.addTriFull(0.35f, 0.05f, 0.08f, 0.4f, 0.4f, 0.8f, 0.6f, 0f, 0.18f, -0.08f, 0f, 0.5f, -0.5f, 0.5f, 0.8f, 1f, 0.52f, -0.24f, 0f, 0.8f, -0.4f, 0f, 1f, 1f, 1f, 1f, 1f, 0f)
        acc.addTriFull(0.35f, 0.05f, -0.08f, 0.4f, 0.4f, -0.8f, 0.6f, 0f, 0.52f, -0.24f, 0f, 0.8f, -0.4f, 0f, 1f, 1f, 0.18f, -0.08f, 0f, 0.5f, -0.5f, -0.5f, 0.8f, 1f, 1f, 1f, 1f, 0f)
        acc.addTriFull(0.35f, 0.05f, 0.08f, 0.6f, 0.7f, 0f, 0.6f, 0f, 0.52f, -0.24f, 0f, 0.8f, 0.4f, 0f, 1f, 1f, 0.35f, 0.05f, -0.08f, 0.6f, 0.7f, 0f, 0.6f, 1f, 1f, 1f, 1f, 0f)
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted stylized human head with defined jawline, tapered chin, flat temples, cheekbones & brow plane (-0.5..+0.5, facing +Z).
     */
    fun buildUnitHumanHead(stacks: Int = 10, slices: Int = 14): PrimitiveMesh {
        val acc = MeshAccumulator(stacks * slices * 72)
        fun rxAt(t: Float): Float = when {
            t < 0.08f -> 0.14f + (t / 0.08f) * 0.12f
            t < 0.30f -> 0.26f + ((t - 0.08f) / 0.22f) * 0.14f
            t < 0.68f -> 0.40f + 0.03f * sin(((t - 0.30f) / 0.38f) * PI).toFloat()
            else -> 0.41f * cos(((t - 0.68f) / 0.32f) * PI * 0.48).toFloat().coerceAtLeast(0.01f)
        }
        fun rzAt(t: Float): Float = when {
            t < 0.10f -> 0.16f + (t / 0.10f) * 0.16f
            t < 0.34f -> 0.32f + ((t - 0.10f) / 0.24f) * 0.14f
            t < 0.68f -> 0.46f + 0.02f * sin(((t - 0.34f) / 0.34f) * PI).toFloat()
            else -> 0.46f * cos(((t - 0.68f) / 0.32f) * PI * 0.48).toFloat().coerceAtLeast(0.01f)
        }
        fun zShiftAt(t: Float): Float = when {
            t < 0.34f -> (0.34f - t) * 0.12f
            t > 0.72f -> -(t - 0.72f) * 0.10f
            else -> 0f
        }

        for (i in 0 until stacks) {
            val t0 = i.toFloat() / stacks
            val t1 = (i + 1).toFloat() / stacks
            val y0 = -0.5f + t0
            val y1 = -0.5f + t1

            val rx0 = rxAt(t0); val rz0 = rzAt(t0); val zs0 = zShiftAt(t0)
            val rx1 = rxAt(t1); val rz1 = rzAt(t1); val zs1 = zShiftAt(t1)
            val ny0 = if (t0 < 0.15f) -0.7f else if (t0 > 0.75f) 0.7f else 0f
            val ny1 = if (t1 < 0.15f) -0.7f else if (t1 > 0.75f) 0.7f else 0f

            for (j in 0 until slices) {
                val a0 = 2.0 * PI * j / slices
                val a1 = 2.0 * PI * (j + 1) / slices
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                // Flatten front face slightly and narrow chin front so head reads sculpted, not spherical
                val qx0 = kotlin.math.sign(c0) * kotlin.math.abs(c0).pow(0.86f)
                val qz0 = kotlin.math.sign(s0) * kotlin.math.abs(s0).pow(0.86f)
                val qx1 = kotlin.math.sign(c1) * kotlin.math.abs(c1).pow(0.86f)
                val qz1 = kotlin.math.sign(s1) * kotlin.math.abs(s1).pow(0.86f)

                val brow0 = if (t0 in 0.56f..0.68f && s0 > 0.5f) 0.03f * s0 else 0f
                val brow1 = if (t1 in 0.56f..0.68f && s0 > 0.5f) 0.03f * s0 else 0f
                val brow0b = if (t0 in 0.56f..0.68f && s1 > 0.5f) 0.03f * s1 else 0f
                val brow1b = if (t1 in 0.56f..0.68f && s1 > 0.5f) 0.03f * s1 else 0f

                acc.addTriFull(
                    rx0 * qx0, y0, rz0 * qz0 + zs0 + brow0, c0, ny0, s0, j.toFloat() / slices, t0,
                    rx1 * qx0, y1, rz1 * qz0 + zs1 + brow1, c0, ny1, s0, j.toFloat() / slices, t1,
                    rx1 * qx1, y1, rz1 * qz1 + zs1 + brow1b, c1, ny1, s1, (j + 1).toFloat() / slices, t1,
                    1f, 1f, 1f, 0f
                )
                acc.addTriFull(
                    rx0 * qx0, y0, rz0 * qz0 + zs0 + brow0, c0, ny0, s0, j.toFloat() / slices, t0,
                    rx1 * qx1, y1, rz1 * qz1 + zs1 + brow1b, c1, ny1, s1, (j + 1).toFloat() / slices, t1,
                    rx0 * qx1, y0, rz0 * qz1 + zs0 + brow0b, c1, ny0, s1, (j + 1).toFloat() / slices, t0,
                    1f, 1f, 1f, 0f
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted angular-crown hair cap wrapping sides, forehead hairline & nape cleanly without round ball shapes.
     */
    fun buildUnitHairCap(stacks: Int = 7, slices: Int = 14): PrimitiveMesh {
        val acc = MeshAccumulator(stacks * slices * 72)
        for (i in 0 until stacks) {
            val t0 = i.toFloat() / stacks
            val t1 = (i + 1).toFloat() / stacks
            val y0 = -0.10f + t0 * 0.65f
            val y1 = -0.10f + t1 * 0.65f
            fun radAt(t: Float): Float = when {
                t < 0.72f -> 0.45f + 0.06f * sin((t / 0.72f) * PI * 0.85).toFloat()
                else -> 0.48f * cos(((t - 0.72f) / 0.28f) * PI * 0.47).toFloat().coerceAtLeast(0.02f)
            }
            val r0 = radAt(t0)
            val r1 = radAt(t1)

            for (j in 0 until slices) {
                val a0 = 2.0 * PI * j / slices
                val a1 = 2.0 * PI * (j + 1) / slices
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                val midSin = (s0 + s1) * 0.5f
                // Open front face cleanly below forehead hairline; swept higher over temples
                if (midSin > 0.28f && y0 < 0.22f) continue
                val qx0 = kotlin.math.sign(c0) * kotlin.math.abs(c0).pow(0.86f)
                val qz0 = kotlin.math.sign(s0) * kotlin.math.abs(s0).pow(0.86f)
                val qx1 = kotlin.math.sign(c1) * kotlin.math.abs(c1).pow(0.86f)
                val qz1 = kotlin.math.sign(s1) * kotlin.math.abs(s1).pow(0.86f)

                acc.addTriFull(
                    r0 * qx0, y0, r0 * 1.08f * qz0, c0, t0 * 0.6f, s0, j.toFloat() / slices, t0,
                    r1 * qx0, y1, r1 * 1.08f * qz0, c0, t1 * 0.6f, s0, j.toFloat() / slices, t1,
                    r1 * qx1, y1, r1 * 1.08f * qz1, c1, t1 * 0.6f, s1, (j + 1).toFloat() / slices, t1,
                    1f, 1f, 1f, 0f
                )
                acc.addTriFull(
                    r0 * qx0, y0, r0 * 1.08f * qz0, c0, t0 * 0.6f, s0, j.toFloat() / slices, t0,
                    r1 * qx1, y1, r1 * 1.08f * qz1, c1, t1 * 0.6f, s1, (j + 1).toFloat() / slices, t1,
                    r0 * qx1, y0, r0 * 1.08f * qz1, c1, t0 * 0.6f, s1, (j + 1).toFloat() / slices, t0,
                    1f, 1f, 1f, 0f
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted curved avian wing extending back (-X) & out (+Z) with tapered primary flight tips.
     */
    fun buildUnitBirdWing(): PrimitiveMesh {
        val acc = MeshAccumulator(480)
        // Wing segments from shoulder (0,0,0) -> mid-elbow -> tapered primary feather tip (-1.0)
        val xPts = floatArrayOf(0.18f, -0.18f, -0.62f, -1.02f)
        val yPts = floatArrayOf(0.06f, 0.08f, 0.02f, -0.05f)
        val zOut = floatArrayOf(0.16f, 0.42f, 0.34f, 0.08f)
        val thick = floatArrayOf(0.10f, 0.08f, 0.04f, 0.015f)
        for (i in 0 until 3) {
            val x0 = xPts[i]; val x1 = xPts[i + 1]
            val y0 = yPts[i]; val y1 = yPts[i + 1]
            val z0 = zOut[i]; val z1 = zOut[i + 1]
            val th0 = thick[i]; val th1 = thick[i + 1]
            // Top surface (+Y)
            acc.addQuadUv(x0, y0 + th0, 0f, i / 3f, 0f, x1, y1 + th1, 0f, (i + 1) / 3f, 0f, x1, y1, z1, (i + 1) / 3f, 1f, x0, y0, z0, i / 3f, 1f, 0f, 1f, 0.2f, 1f, 1f, 1f, 0f)
            // Bottom surface (-Y)
            acc.addQuadUv(x0, y0, z0, i / 3f, 1f, x1, y1, z1, (i + 1) / 3f, 1f, x1, y1 - th1, 0f, (i + 1) / 3f, 0f, x0, y0 - th0, 0f, i / 3f, 0f, 0f, -1f, -0.2f, 0.9f, 0.9f, 0.9f, 0f)
            // Leading edge cap
            acc.addQuadUv(x0, y0 - th0, 0f, i / 3f, 0f, x1, y1 - th1, 0f, (i + 1) / 3f, 0f, x1, y1 + th1, 0f, (i + 1) / 3f, 1f, x0, y0 + th0, 0f, i / 3f, 1f, 0.4f, 0f, -1f, 0.96f, 0.96f, 0.96f, 0f)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Graceful pleated veil/fan caudal or dorsal fin mesh extending back (-X) with scalloped trailing waves.
     */
    fun buildUnitFlowingFin(rays: Int = 5): PrimitiveMesh {
        val acc = MeshAccumulator(rays * 144)
        for (i in 0 until rays) {
            val f0 = i.toFloat() / rays
            val f1 = (i + 1).toFloat() / rays
            val y0 = -0.5f + f0
            val y1 = -0.5f + f1
            val waveZ0 = 0.06f * sin(f0 * PI * 3f).toFloat()
            val waveZ1 = 0.06f * sin(f1 * PI * 3f).toFloat()
            val reach0 = -0.78f - 0.22f * sin(f0 * PI).toFloat()
            val reach1 = -0.78f - 0.22f * sin(f1 * PI).toFloat()
            // Double-sided fin ray membrane
            acc.addQuadUv(0f, y0 * 0.28f, 0.015f, 1f, f0, reach0, y0 * 0.72f, waveZ0 + 0.01f, 0f, f0, reach1, y1 * 0.72f, waveZ1 + 0.01f, 0f, f1, 0f, y1 * 0.28f, 0.015f, 1f, f1, 0f, 0f, 1f, 1f, 1f, 1f, 0f)
            acc.addQuadUv(0f, y1 * 0.28f, -0.015f, 1f, f1, reach1, y1 * 0.72f, waveZ1 - 0.01f, 0f, f1, reach0, y0 * 0.72f, waveZ0 - 0.01f, 0f, f0, 0f, y0 * 0.28f, -0.015f, 1f, f0, 0f, 0f, -1f, 0.95f, 0.95f, 0.95f, 0f)
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Smooth inward-facing horizon sky gradient band + soft sunlit dome (zenith -> crisp sky -> warm horizon).
     */
    fun buildSkyDome(slices: Int = 24): PrimitiveMesh {
        val acc = MeshAccumulator(slices * 220)
        val radius = 78f
        val yLevels = floatArrayOf(-4f, 6f, 20f, 44f, 64f)
        val rLevels = floatArrayOf(radius, radius * 0.98f, radius * 0.88f, radius * 0.56f, 0.1f)
        // Vertex color vertical sky gradient (tinted uniformly in renderer by time of day)
        val colR = floatArrayOf(1.00f, 0.96f, 0.80f, 0.62f, 0.50f)
        val colG = floatArrayOf(0.98f, 0.97f, 0.90f, 0.78f, 0.68f)
        val colB = floatArrayOf(0.95f, 0.98f, 1.00f, 1.00f, 0.98f)
        for (band in 0 until yLevels.lastIndex) {
            val y0 = yLevels[band]; val y1 = yLevels[band + 1]
            val r0 = rLevels[band]; val r1 = rLevels[band + 1]
            for (j in 0 until slices) {
                val a0 = 2.0 * PI * j / slices
                val a1 = 2.0 * PI * (j + 1) / slices
                val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
                val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
                // Inward winding
                acc.addTriFull(
                    r0 * c0, y0, r0 * s0, -c0, 0f, -s0, 0f, 0f,
                    r0 * c1, y0, r0 * s1, -c1, 0f, -s1, 1f, 0f,
                    r1 * c1, y1, r1 * s1, -c1, 0f, -s1, 1f, 1f,
                    colR[band], colG[band], colB[band], MatId.EMISSIVE
                )
                acc.addTriFull(
                    r0 * c0, y0, r0 * s0, -c0, 0f, -s0, 0f, 0f,
                    r1 * c1, y1, r1 * s1, -c1, 0f, -s1, 1f, 1f,
                    r1 * c0, y1, r1 * s0, -c0, 0f, -s0, 0f, 1f,
                    colR[band + 1], colG[band + 1], colB[band + 1], MatId.EMISSIVE
                )
            }
        }
        return acc.toPrimitiveMesh()
    }

    /**
     * Sculpted rounded sneaker/shoe oriented along +Z (rounded heel at -0.36, rounded toe cap at +0.62).
     */
    fun buildUnitShoe(slices: Int = 10): PrimitiveMesh {
        val acc = MeshAccumulator(480)
        // Smooth rounded capsule/loafers silhouette
        for (j in 0 until slices) {
            val a0 = 2.0 * PI * j / slices
            val a1 = 2.0 * PI * (j + 1) / slices
            val c0 = cos(a0).toFloat(); val s0 = sin(a0).toFloat()
            val c1 = cos(a1).toFloat(); val s1 = sin(a1).toFloat()
            // Mid-upper collar (-0.36..+0.25)
            acc.addQuadUv(
                0.46f * c0, -0.45f, -0.05f + 0.36f * s0, 0f, 1f,
                0.46f * c1, -0.45f, -0.05f + 0.36f * s1, 1f, 1f,
                0.40f * c1, 0.34f, -0.05f + 0.28f * s1, 1f, 0f,
                0.40f * c0, 0.34f, -0.05f + 0.28f * s0, 0f, 0f,
                c0, 0.2f, s0, 1f, 1f, 1f, 0f
            )
        }
        // Tapered rounded toe box (+Z)
        acc.addBox(-0.42f, -0.45f, 0.16f, 0.42f, 0.08f, 0.56f, 1f, 1f, 1f, 0f, uvScale = 1f)
        acc.addGableRoof(-0.40f, 0.06f, 0.16f, 0.40f, 0.30f, 0.52f, 1f, 1f, 1f, 0f, uvScale = 1f)
        return acc.toPrimitiveMesh()
    }

    fun buildStaticWorldBatches(shopThemeId: String): Map<TexSlot, PrimitiveMesh> {
        // Legacy monolithic accessor kept for compatibility; runtime renderer uses buildChunkedStaticWorld.
        val merged = buildChunkedStaticWorld(shopThemeId, "MERKEZ", TurkeySeason.ILKBAHAR)
        return merged.firstOrNull()?.batches ?: emptyMap()
    }

    /**
     * Builds the expanded 2D multi-avenue city grid partitioned into 72m spatial VBO chunks
     * so World3DRenderer frustum- & distance-culls whole city districts per frame!
     */
    fun buildChunkedStaticWorld(
        shopThemeId: String,
        cityId: String = "MERKEZ",
        season: TurkeySeason = TurkeySeason.ILKBAHAR
    ): List<StaticWorldChunk> {
        val city = CityAndChainCatalog.cityById(cityId)
        val gR = city.groundTintR
        val gG = city.groundTintG
        val gB = city.groundTintB
        val fR = season.foliageR
        val fG = season.foliageG
        val fB = season.foliageB

        val buckets = LinkedHashMap<Long, EnumMapSlotBucket>(32)
        val wood = ChunkedSlotAccumulator(TexSlot.WOOD, cellAccumulators = buckets)
        val tile = ChunkedSlotAccumulator(TexSlot.TILE, cellAccumulators = buckets)
        val brick = ChunkedSlotAccumulator(TexSlot.BRICK, cellAccumulators = buckets)
        val grass = ChunkedSlotAccumulator(TexSlot.GRASS, cellAccumulators = buckets)
        val water = ChunkedSlotAccumulator(TexSlot.WATER, cellAccumulators = buckets)
        val asphalt = ChunkedSlotAccumulator(TexSlot.ASPHALT, cellAccumulators = buckets)
        val plaster = ChunkedSlotAccumulator(TexSlot.PLASTER, cellAccumulators = buckets)
        val fabric = ChunkedSlotAccumulator(TexSlot.FABRIC, cellAccumulators = buckets)
        val shopArt = ChunkedSlotAccumulator(TexSlot.SHOP_ART, cellAccumulators = buckets)
        val birdPoster = ChunkedSlotAccumulator(TexSlot.BIRD_POSTER, cellAccumulators = buckets)
        val fishPoster = ChunkedSlotAccumulator(TexSlot.FISH_POSTER, cellAccumulators = buckets)
        val solid = ChunkedSlotAccumulator(TexSlot.WHITE, cellAccumulators = buckets)

        // ============================================================
        // 1. PERSONAL ROOM (X: -10..0, Z: -10..2)
        // ============================================================
        wood.addBox(-10f, -0.2f, -10f, 0f, 0f, 2f, 1f, 0.96f, 0.90f, MatId.WOOD, uvScale = 0.45f)
        // Woven Area Rug + Cozy Bed + Desk
        fabric.addBox(-7.4f, 0.005f, -6.4f, -2.6f, 0.03f, -1.6f, 0.85f, 0.64f, 0.44f, MatId.STANDARD, uvScale = 1.4f)
        fabric.addBox(-7.1f, 0.031f, -6.1f, -2.9f, 0.04f, -1.9f, 0.24f, 0.54f, 0.56f, MatId.STANDARD, uvScale = 1.4f)
        // Bed at back-left corner (-9.7..-7.7, Z: -9.6..-7.4) + Nightstand & Warm Lamp
        wood.addBox(-9.8f, 0f, -9.8f, -7.8f, 0.36f, -7.5f, 0.92f, 0.85f, 0.78f, MatId.WOOD)
        wood.addBox(-9.8f, 0.36f, -9.88f, -7.8f, 1.05f, -9.74f, 0.80f, 0.68f, 0.54f, MatId.WOOD) // Headboard
        fabric.addBox(-9.75f, 0.36f, -9.75f, -7.85f, 0.54f, -7.55f, 0.24f, 0.58f, 0.64f, MatId.STANDARD, uvScale = 1.2f) // Blanket
        fabric.addBox(-9.7f, 0.54f, -9.7f, -8.0f, 0.68f, -9.1f, 0.97f, 0.96f, 0.93f, MatId.STANDARD, uvScale = 1.2f) // Pillows
        wood.addBox(-7.7f, 0f, -9.8f, -7.1f, 0.55f, -9.15f, 0.86f, 0.76f, 0.66f, MatId.WOOD) // Nightstand
        solid.addBox(-7.48f, 0.55f, -9.55f, -7.32f, 0.75f, -9.39f, 0.82f, 0.64f, 0.42f, MatId.STANDARD)
        solid.addBox(-7.58f, 0.75f, -9.65f, -7.22f, 0.96f, -9.29f, 1.0f, 0.93f, 0.72f, MatId.EMISSIVE) // Bedside warm lamp
        // Room Bookshelf + Colorful Field Guides (-2.8..-1.2, Z: -9.9..-9.45)
        wood.addBox(-2.8f, 0f, -9.94f, -1.2f, 2.15f, -9.46f, 0.84f, 0.74f, 0.62f, MatId.WOOD)
        for (ry in listOf(0.55f, 1.15f, 1.75f)) {
            wood.addBox(-2.72f, ry, -9.50f, -1.28f, ry + 0.05f, -9.42f, 0.94f, 0.86f, 0.76f, MatId.WOOD)
            solid.addBox(-2.62f, ry + 0.05f, -9.70f, -2.36f, ry + 0.38f, -9.48f, 0.85f, 0.36f, 0.28f, MatId.STANDARD)
            solid.addBox(-2.32f, ry + 0.05f, -9.70f, -2.08f, ry + 0.42f, -9.48f, 0.16f, 0.62f, 0.60f, MatId.STANDARD)
            solid.addBox(-2.02f, ry + 0.05f, -9.70f, -1.78f, ry + 0.35f, -9.48f, 0.92f, 0.74f, 0.24f, MatId.STANDARD)
            solid.addBox(-1.72f, ry + 0.05f, -9.70f, -1.42f, ry + 0.40f, -9.48f, 0.32f, 0.68f, 0.40f, MatId.STANDARD)
        }
        // Room Desk & Monitor (-9.5..-7.8, Z: -3.2..-1.6) + Ergonomic Desk Chair + Wall Clock
        wood.addBox(-9.5f, 0f, -3.2f, -7.8f, 0.76f, -1.6f, 0.88f, 0.80f, 0.70f, MatId.WOOD)
        solid.addBox(-9.3f, 0.76f, -2.9f, -8.8f, 1.18f, -2.0f, 0.18f, 0.74f, 0.84f, MatId.EMISSIVE)
        solid.addBox(-9.12f, 0.76f, -2.52f, -8.98f, 0.88f, -2.38f, 0.24f, 0.27f, 0.31f, MatId.STANDARD)
        fabric.addBox(-7.45f, 0.42f, -2.72f, -6.95f, 0.50f, -2.18f, 0.20f, 0.48f, 0.52f, MatId.STANDARD)
        fabric.addBox(-7.05f, 0.50f, -2.70f, -6.92f, 1.02f, -2.20f, 0.20f, 0.48f, 0.52f, MatId.STANDARD)
        solid.addBox(-7.26f, 0.04f, -2.50f, -7.14f, 0.42f, -2.38f, 0.24f, 0.27f, 0.30f, MatId.STANDARD)
        wood.addBox(-5.65f, 2.55f, -9.97f, -5.35f, 2.85f, -9.91f, 0.72f, 0.56f, 0.40f, MatId.WOOD)
        solid.addBox(-5.60f, 2.60f, -9.90f, -5.40f, 2.80f, -9.88f, 0.98f, 0.96f, 0.92f, MatId.STANDARD)
        // Room Ground Ceiling (= 2nd Floor Slab bottom Y:3.85..4.10) & Pendant Lamp
        plaster.addBox(-10f, 3.85f, -10f, 0f, 4.10f, 2f, 0.96f, 0.94f, 0.88f, MatId.STANDARD, uvScale = 0.5f)
        solid.addBox(-5.3f, 3.74f, -4.3f, -4.7f, 3.85f, -3.7f, 1.0f, 0.95f, 0.78f, MatId.EMISSIVE)
        // Room Walls + Wooden Baseboards + Framed Internet Bird Art + Cozy Window Curtains
        plaster.addBox(-10.25f, 0f, -10.25f, 0f, 3.85f, -10f, 0.94f, 0.90f, 0.83f, MatId.STANDARD, uvScale = 0.45f)
        wood.addBox(-10f, 0f, -10f, 0f, 0.18f, -9.94f, 0.82f, 0.75f, 0.68f, MatId.WOOD)
        plaster.addBox(-10.25f, 0f, -10f, -10f, 3.85f, 2f, 0.92f, 0.88f, 0.80f, MatId.STANDARD, uvScale = 0.45f)
        wood.addBox(-10f, 0f, -10f, -9.94f, 0.18f, 2f, 0.82f, 0.75f, 0.68f, MatId.WOOD)
        wood.addBox(-6.6f, 1.55f, -9.98f, -4.4f, 2.65f, -9.93f, 0.72f, 0.62f, 0.50f, MatId.WOOD)
        birdPoster.addQuadUv(-6.5f, 1.65f, -9.91f, 0f, 1f, -4.5f, 1.65f, -9.91f, 1f, 1f, -4.5f, 2.55f, -9.91f, 1f, 0f, -6.5f, 2.55f, -9.91f, 0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, MatId.STANDARD)
        fabric.addBox(-8.4f, 0.95f, 1.72f, -7.85f, 2.75f, 1.88f, 0.18f, 0.56f, 0.60f, MatId.STANDARD)
        fabric.addBox(-2.15f, 0.95f, 1.72f, -1.6f, 2.75f, 1.88f, 0.18f, 0.56f, 0.60f, MatId.STANDARD)
        // Room Front Wall facing Street (Z = 2) — exterior brick facade!
        brick.addBox(-10f, 0f, 1.88f, 0f, 1.0f, 2.16f, 0.98f, 0.92f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(-10f, 2.75f, 1.88f, 0f, 3.85f, 2.16f, 0.98f, 0.92f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(-10f, 1.0f, 1.88f, -8.4f, 2.75f, 2.16f, 0.98f, 0.92f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(-1.6f, 1.0f, 1.88f, 0f, 2.75f, 2.16f, 0.98f, 0.92f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        wood.addBox(-8.4f, 0.98f, 1.86f, -1.6f, 1.06f, 2.18f, 0.82f, 0.72f, 0.64f, MatId.WOOD)
        wood.addBox(-5.05f, 1.0f, 1.94f, -4.95f, 2.75f, 2.10f, 0.82f, 0.72f, 0.64f, MatId.WOOD)
        // Dividing Wall Room <-> Shop (X = 0) with timber archway
        plaster.addBox(-0.16f, 0f, -10f, 0.16f, 3.85f, -5.5f, 0.93f, 0.89f, 0.82f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(-0.16f, 0f, -1.5f, 0.16f, 3.85f, 2f, 0.93f, 0.89f, 0.82f, MatId.STANDARD, uvScale = 0.45f)
        wood.addBox(-0.16f, 2.75f, -5.5f, 0.16f, 3.85f, -1.5f, 0.88f, 0.80f, 0.70f, MatId.WOOD)
        wood.addBox(-0.20f, 0f, -5.56f, 0.20f, 2.78f, -5.42f, 0.82f, 0.74f, 0.66f, MatId.WOOD)
        wood.addBox(-0.20f, 0f, -1.58f, 0.20f, 2.78f, -1.44f, 0.82f, 0.74f, 0.66f, MatId.WOOD)

        // ============================================================
        // 2. 3D PET & AQUA SHOP (X: 0..14, Z: -10..2) + STAIRCASE TO 2ND FLOOR
        // ============================================================
        when (shopThemeId) {
            "shop_paint_cedar" -> wood.addBox(0f, -0.2f, -10f, 14f, 0f, 2f, 1.0f, 0.95f, 0.88f, MatId.WOOD, uvScale = 0.45f)
            "shop_paint_sakura" -> tile.addBox(0f, -0.2f, -10f, 14f, 0f, 2f, 1.0f, 0.92f, 0.96f, MatId.TILE, uvScale = 0.45f)
            "shop_paint_ocean" -> tile.addBox(0f, -0.2f, -10f, 14f, 0f, 2f, 0.86f, 0.96f, 1.0f, MatId.TILE, uvScale = 0.45f)
            "shop_paint_emerald" -> tile.addBox(0f, -0.2f, -10f, 14f, 0f, 2f, 0.88f, 0.98f, 0.90f, MatId.TILE, uvScale = 0.45f)
            else -> tile.addBox(0f, -0.2f, -10f, 14f, 0f, 2f, 1f, 1f, 1f, MatId.TILE, uvScale = 0.45f)
        }
        // Shop Ceiling / 2nd Floor Slab (leaving open stairwell cutout X: 8.5..13.85, Z: 0.10..1.88)
        plaster.addBox(0f, 3.85f, -10f, 8.5f, 4.10f, 2f, 0.97f, 0.95f, 0.90f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(8.5f, 3.85f, -10f, 14f, 4.10f, 0.10f, 0.97f, 0.95f, 0.90f, MatId.STANDARD, uvScale = 0.45f)
        // Top stair landing slab (X: 12.6..14.0, Z: 0.10..1.88)
        wood.addBox(12.6f, 3.85f, 0.10f, 14.0f, 4.10f, 1.88f, 0.92f, 0.82f, 0.72f, MatId.WOOD)
        // Oak Wood Staircase climbing from X=8.6 (Y=0) to X=12.6 (Y=4.10) along Z=0.25..1.65
        for (step in 0 until 16) {
            val sx1 = 8.60f + step * 0.25f
            val sx2 = sx1 + 0.27f
            val syTop = (step + 1) * (4.10f / 16f)
            val syBot = (syTop - 0.30f).coerceAtLeast(0f)
            wood.addBox(sx1, syBot, 0.25f, sx2, syTop, 1.65f, 0.92f, 0.78f, 0.62f, MatId.WOOD)
            // Handrail baluster post every 3rd step
            if (step % 3 == 0) {
                solid.addBox(sx1 + 0.08f, syTop, 0.24f, sx1 + 0.16f, syTop + 0.92f, 0.32f, 0.24f, 0.28f, 0.31f, MatId.STANDARD)
            }
        }
        // Sloped stair handrail beam + 2nd floor stairwell safety guardrail
        wood.addBox(8.55f, 0.90f, 0.18f, 8.69f, 1.05f, 0.34f, 0.76f, 0.58f, 0.40f, MatId.WOOD)
        solid.addBox(8.46f, 4.10f, 0.06f, 12.56f, 4.18f, 0.14f, 0.24f, 0.28f, 0.31f, MatId.STANDARD)
        solid.addBox(8.46f, 4.98f, 0.06f, 12.56f, 5.08f, 0.16f, 0.78f, 0.58f, 0.38f, MatId.WOOD)
        solid.addBox(8.44f, 4.10f, 0.06f, 8.54f, 5.08f, 1.88f, 0.24f, 0.28f, 0.31f, MatId.STANDARD)
        for (rx in listOf(8.5f, 9.8f, 11.1f, 12.48f)) {
            solid.addBox(rx - 0.04f, 4.10f, 0.06f, rx + 0.04f, 5.04f, 0.14f, 0.24f, 0.28f, 0.31f, MatId.STANDARD)
        }

        for (bx in listOf(2.5f, 7.0f, 11.5f)) {
            wood.addBox(bx - 0.12f, 3.70f, -10f, bx + 0.12f, 3.86f, 0.05f, 0.78f, 0.70f, 0.62f, MatId.WOOD)
        }
        for ((lx, lz) in listOf(3.8f to -5.0f, 10.2f to -5.0f, 7.0f to -1.8f)) {
            solid.addBox(lx - 0.03f, 3.15f, lz - 0.03f, lx + 0.03f, 3.85f, lz + 0.03f, 0.22f, 0.24f, 0.27f, MatId.STANDARD)
            solid.addBox(lx - 0.32f, 2.98f, lz - 0.32f, lx + 0.32f, 3.16f, lz + 0.32f, 0.13f, 0.48f, 0.50f, MatId.STANDARD)
            solid.addBox(lx - 0.22f, 2.90f, lz - 0.22f, lx + 0.22f, 3.00f, lz + 0.22f, 1.0f, 0.94f, 0.72f, MatId.EMISSIVE)
        }
        // Shop Back Wall + Wood Wainscoting + Stocked Display Shelves + Center Banner + Online Bird & Fish Gallery Art
        plaster.addBox(0f, 0f, -10.25f, 14f, 3.85f, -10f, 0.96f, 0.93f, 0.87f, MatId.STANDARD, uvScale = 0.45f)
        wood.addBox(0f, 0f, -10f, 14f, 0.92f, -9.93f, 0.94f, 0.88f, 0.82f, MatId.WOOD)
        shopArt.addQuadUv(5.1f, 2.15f, -9.96f, 0f, 1f, 8.9f, 2.15f, -9.96f, 1f, 1f, 8.9f, 3.40f, -9.96f, 1f, 0f, 5.1f, 3.40f, -9.96f, 0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, MatId.EMISSIVE)
        // Framed online Discus/Reef photo on Shop Aquarium Wall (right of banner) + Bird photo (left)
        wood.addBox(0.30f, 2.45f, -9.98f, 1.05f, 3.35f, -9.91f, 0.72f, 0.56f, 0.40f, MatId.WOOD)
        birdPoster.addQuadUv(0.36f, 2.52f, -9.89f, 0f, 1f, 0.99f, 2.52f, -9.89f, 1f, 1f, 0.99f, 3.28f, -9.89f, 1f, 0f, 0.36f, 3.28f, -9.89f, 0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, MatId.STANDARD)
        wood.addBox(12.95f, 2.45f, -9.98f, 13.72f, 3.35f, -9.91f, 0.72f, 0.56f, 0.40f, MatId.WOOD)
        fishPoster.addQuadUv(13.01f, 2.52f, -9.89f, 0f, 1f, 13.66f, 2.52f, -9.89f, 1f, 1f, 13.66f, 3.28f, -9.89f, 1f, 0f, 13.01f, 3.28f, -9.89f, 0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, MatId.STANDARD)
        // Warm brass wall sconces above display walls
        for (sx in listOf(4.65f, 9.35f)) {
            solid.addBox(sx - 0.08f, 2.68f, -9.95f, sx + 0.08f, 2.86f, -9.80f, 0.78f, 0.62f, 0.28f, MatId.STANDARD)
            solid.addBox(sx - 0.14f, 2.84f, -9.92f, sx + 0.14f, 3.04f, -9.72f, 1.0f, 0.92f, 0.70f, MatId.EMISSIVE)
        }
        // Indoor Potted Shop Plants flanking entrance & room archway
        for ((px, pz) in listOf(0.75f to -0.85f, 13.25f to -0.85f, 0.75f to -6.2f)) {
            brick.addBox(px - 0.24f, 0f, pz - 0.24f, px + 0.24f, 0.42f, pz + 0.24f, 0.78f, 0.44f, 0.30f, MatId.MASONRY)
            grass.addBox(px - 0.30f, 0.42f, pz - 0.30f, px + 0.30f, 0.92f, pz + 0.30f, 0.22f, 0.62f, 0.34f, MatId.GRASS)
            grass.addBox(px - 0.18f, 0.88f, pz - 0.18f, px + 0.18f, 1.24f, pz + 0.18f, 0.28f, 0.70f, 0.38f, MatId.GRASS)
        }
        for (shelfBaseX in listOf(1.2f, 9.8f)) {
            wood.addBox(shelfBaseX, 0f, -9.92f, shelfBaseX + 3.0f, 2.45f, -9.45f, 0.88f, 0.80f, 0.72f, MatId.WOOD)
            for (sy in listOf(0.85f, 1.55f, 2.25f)) {
                wood.addBox(shelfBaseX + 0.08f, sy, -9.46f, shelfBaseX + 2.92f, sy + 0.06f, -9.36f, 0.95f, 0.88f, 0.80f, MatId.WOOD)
                solid.addBox(shelfBaseX + 0.22f, sy + 0.06f, -9.66f, shelfBaseX + 0.62f, sy + 0.46f, -9.42f, 0.92f, 0.72f, 0.24f, MatId.STANDARD)
                solid.addBox(shelfBaseX + 0.85f, sy + 0.06f, -9.66f, shelfBaseX + 1.28f, sy + 0.42f, -9.42f, 0.16f, 0.65f, 0.62f, MatId.STANDARD)
                solid.addBox(shelfBaseX + 1.55f, sy + 0.06f, -9.66f, shelfBaseX + 1.95f, sy + 0.48f, -9.42f, 0.86f, 0.39f, 0.26f, MatId.STANDARD)
                solid.addBox(shelfBaseX + 2.20f, sy + 0.06f, -9.66f, shelfBaseX + 2.65f, sy + 0.40f, -9.42f, 0.34f, 0.72f, 0.38f, MatId.STANDARD)
            }
        }
        // Dividing Wall Shop <-> Sandbox (X = 14)
        plaster.addBox(13.84f, 0f, -10f, 14.16f, 3.85f, -5.5f, 0.94f, 0.91f, 0.85f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(13.84f, 0f, -1.5f, 14.16f, 3.85f, 2f, 0.94f, 0.91f, 0.85f, MatId.STANDARD, uvScale = 0.45f)
        wood.addBox(13.84f, 2.80f, -5.5f, 14.16f, 3.85f, -1.5f, 0.86f, 0.78f, 0.70f, MatId.WOOD)

        // Exterior Brick Shop Front (Ground) + Limestone Plinth, Corner Pilasters, Window Mullions, Cornices, Awning & Framed Doors
        brick.addBox(-10.12f, 0f, 2.12f, 14.12f, 0.30f, 2.28f, 0.78f, 0.76f, 0.73f, MatId.MASONRY, uvScale = 0.6f)
        // Architectural vertical stone pilasters framing building bays & corners
        for (pilX in listOf(-10.02f, -0.14f, 4.42f, 8.58f, 14.02f)) {
            plaster.addBox(pilX - 0.16f, 0f, 1.88f, pilX + 0.16f, 7.92f, 2.30f, 0.92f, 0.89f, 0.84f, MatId.MASONRY, uvScale = 0.4f)
            plaster.addBox(pilX - 0.20f, 3.80f, 1.84f, pilX + 0.20f, 4.10f, 2.36f, 0.86f, 0.83f, 0.78f, MatId.MASONRY)
        }
        // Horizontal limestone belt course between 1st & 2nd floor + upper roofline cornice
        plaster.addBox(-10.22f, 3.82f, 1.84f, 14.22f, 4.08f, 2.34f, 0.90f, 0.87f, 0.82f, MatId.MASONRY, uvScale = 0.5f)
        plaster.addBox(-10.24f, 7.72f, 1.82f, 14.24f, 7.96f, 2.38f, 0.89f, 0.86f, 0.81f, MatId.MASONRY, uvScale = 0.5f)
        // Room Ground Window Stone Sill, Header Lintel & Flower Box
        plaster.addBox(-8.55f, 0.92f, 1.84f, -1.45f, 1.04f, 2.28f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
        plaster.addBox(-8.52f, 2.72f, 1.86f, -1.48f, 2.92f, 2.28f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
        wood.addBox(-7.4f, 0.68f, 2.18f, -2.6f, 0.96f, 2.52f, 0.76f, 0.58f, 0.44f, MatId.WOOD)
        grass.addBox(-7.3f, 0.96f, 2.23f, -2.7f, 1.14f, 2.47f, 0.34f, 0.72f, 0.34f, MatId.GRASS)
        solid.addBox(-6.6f, 1.14f, 2.28f, -6.3f, 1.24f, 2.42f, 0.96f, 0.42f, 0.48f, MatId.STANDARD)
        solid.addBox(-4.2f, 1.14f, 2.28f, -3.9f, 1.24f, 2.42f, 0.98f, 0.82f, 0.28f, MatId.STANDARD)

        brick.addBox(0f, 0f, 1.88f, 4.5f, 0.95f, 2.18f, 1.0f, 0.95f, 0.90f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(0f, 2.95f, 1.88f, 14f, 3.92f, 2.18f, 1.0f, 0.95f, 0.90f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(8.5f, 0f, 1.88f, 14f, 0.95f, 2.18f, 1.0f, 0.95f, 0.90f, MatId.MASONRY, uvScale = 0.45f)
        // Front Shop Window Trim, Stone Lintels & Mullions
        wood.addBox(0.32f, 0.93f, 1.86f, 4.18f, 1.03f, 2.26f, 0.80f, 0.68f, 0.54f, MatId.WOOD)
        plaster.addBox(0.24f, 2.92f, 1.86f, 4.24f, 3.12f, 2.26f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
        wood.addBox(2.20f, 1.0f, 1.94f, 2.30f, 2.95f, 2.12f, 0.80f, 0.68f, 0.54f, MatId.WOOD)
        wood.addBox(8.82f, 0.93f, 1.86f, 13.68f, 1.03f, 2.26f, 0.80f, 0.68f, 0.54f, MatId.WOOD)
        plaster.addBox(8.76f, 2.92f, 1.86f, 13.74f, 3.12f, 2.26f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
        wood.addBox(11.20f, 1.0f, 1.94f, 11.30f, 2.95f, 2.12f, 0.80f, 0.68f, 0.54f, MatId.WOOD)
        // Boutique Shop Entrance Threshold, Iron Door Framing & Transom Beam
        plaster.addBox(4.45f, 0.0f, 2.18f, 8.55f, 0.06f, 2.66f, 0.84f, 0.82f, 0.78f, MatId.MASONRY)
        solid.addBox(4.42f, 0f, 1.84f, 4.62f, 2.98f, 2.22f, 0.20f, 0.24f, 0.27f, MatId.STANDARD)
        solid.addBox(8.38f, 0f, 1.84f, 8.58f, 2.98f, 2.22f, 0.20f, 0.24f, 0.27f, MatId.STANDARD)
        solid.addBox(4.42f, 2.74f, 1.84f, 8.58f, 2.98f, 2.24f, 0.20f, 0.24f, 0.27f, MatId.STANDARD)
        fabric.addBox(5.2f, 0.01f, 2.18f, 7.8f, 0.05f, 3.05f, 0.64f, 0.34f, 0.22f, MatId.STANDARD, uvScale = 1.6f)
        // Striped Boutique Awning (Alternating Teal & Warm Cream) + Decorative Iron Brackets
        for (aIdx in 0 until 8) {
            val ax1 = 3.55f + aIdx * 0.74f
            val ax2 = ax1 + 0.74f
            if (aIdx % 2 == 0) {
                solid.addGableRoof(ax1, 2.90f, 2.16f, ax2, 3.44f, 3.68f, 0.11f, 0.55f, 0.58f, MatId.STANDARD)
            } else {
                solid.addGableRoof(ax1, 2.90f, 2.16f, ax2, 3.44f, 3.68f, 0.97f, 0.94f, 0.86f, MatId.STANDARD)
            }
        }
        solid.addBox(3.64f, 2.48f, 2.22f, 3.74f, 2.94f, 2.86f, 0.18f, 0.21f, 0.24f, MatId.STANDARD)
        solid.addBox(9.26f, 2.48f, 2.22f, 9.36f, 2.94f, 2.86f, 0.18f, 0.21f, 0.24f, MatId.STANDARD)
        // Hanging warm brass entrance lantern under awning
        solid.addBox(6.46f, 2.74f, 2.55f, 6.54f, 3.00f, 2.63f, 0.22f, 0.25f, 0.28f, MatId.STANDARD)
        solid.addBox(6.38f, 2.54f, 2.47f, 6.62f, 2.76f, 2.71f, 1.0f, 0.92f, 0.66f, MatId.EMISSIVE)
        wood.addBox(4.24f, 3.16f, 2.16f, 8.76f, 3.82f, 2.30f, 0.72f, 0.54f, 0.36f, MatId.WOOD)
        solid.addGableRoof(4.14f, 3.80f, 2.14f, 8.86f, 4.18f, 2.40f, 0.22f, 0.26f, 0.30f, MatId.STANDARD)
        shopArt.addQuadUv(4.3f, 3.22f, 2.32f, 0f, 1f, 8.7f, 3.22f, 2.32f, 1f, 1f, 8.7f, 3.74f, 2.32f, 1f, 0f, 4.3f, 3.74f, 2.32f, 0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, MatId.EMISSIVE)
        // Sidewalk Flower Planter Boxes flanking the Shop Entrance
        for (px in listOf(2.2f, 10.8f)) {
            wood.addBox(px - 0.85f, 0.06f, 2.35f, px + 0.85f, 0.44f, 2.85f, 0.82f, 0.68f, 0.54f, MatId.WOOD)
            grass.addBox(px - 0.75f, 0.42f, 2.42f, px + 0.75f, 0.66f, 2.78f, 0.38f, 0.76f, 0.36f, MatId.GRASS)
            solid.addBox(px - 0.50f, 0.66f, 2.50f, px - 0.25f, 0.78f, 2.70f, 0.96f, 0.45f, 0.45f, MatId.STANDARD)
            solid.addBox(px + 0.20f, 0.66f, 2.50f, px + 0.48f, 0.78f, 2.70f, 0.98f, 0.82f, 0.28f, MatId.STANDARD)
            solid.addBox(px - 0.14f, 0.66f, 2.50f, px + 0.10f, 0.80f, 2.70f, 0.96f, 0.64f, 0.82f, MatId.STANDARD)
        }

        // ============================================================
        // 2B. 2ND FLOOR LOFT & OPEN-AIR TERRACE BALCONY (Y = 4.10 .. 7.75)
        // ============================================================
        // Warm Oak Parquet Overlay on 2nd Floor
        wood.addBox(-10f, 4.10f, -10f, 8.5f, 4.13f, 2.0f, 0.98f, 0.92f, 0.84f, MatId.WOOD, uvScale = 0.45f)
        wood.addBox(8.5f, 4.10f, -10f, 14f, 4.13f, 0.10f, 0.98f, 0.92f, 0.84f, MatId.WOOD, uvScale = 0.45f)
        // 2nd Floor Ceiling, Timber Beams, Warm Pendant Lights, Gable Roof & Brick Chimney
        plaster.addBox(-10f, 7.65f, -10f, 14f, 7.92f, 2f, 0.97f, 0.95f, 0.90f, MatId.STANDARD, uvScale = 0.45f)
        for (bx in listOf(-6.5f, -1.5f, 3.5f, 9.5f)) {
            wood.addBox(bx - 0.12f, 7.50f, -10f, bx + 0.12f, 7.66f, 2f, 0.78f, 0.70f, 0.62f, MatId.WOOD)
        }
        for ((lx, lz) in listOf(-5.5f to -4.8f, 3.8f to -5.0f, 10.0f to -5.0f)) {
            solid.addBox(lx - 0.03f, 6.95f, lz - 0.03f, lx + 0.03f, 7.65f, lz + 0.03f, 0.22f, 0.24f, 0.27f, MatId.STANDARD)
            solid.addBox(lx - 0.30f, 6.78f, lz - 0.30f, lx + 0.30f, 6.96f, lz + 0.30f, 0.90f, 0.62f, 0.28f, MatId.STANDARD)
            solid.addBox(lx - 0.20f, 6.70f, lz - 0.20f, lx + 0.20f, 6.80f, lz + 0.20f, 1.0f, 0.94f, 0.72f, MatId.EMISSIVE)
        }
        brick.addGableRoof(-10.42f, 7.90f, -10.42f, 14.42f, 10.12f, 2.42f, 0.86f, 0.56f, 0.48f, MatId.MASONRY, uvScale = 0.4f)
        // Roof Eaves Fascia Trim & Terracotta Ridge Tile Cap
        wood.addBox(-10.46f, 7.82f, 2.30f, 14.46f, 7.96f, 2.46f, 0.92f, 0.89f, 0.83f, MatId.WOOD)
        wood.addBox(-10.46f, 7.82f, -10.46f, 14.46f, 7.96f, -10.30f, 0.92f, 0.89f, 0.83f, MatId.WOOD)
        solid.addBox(-10.46f, 10.02f, -4.16f, 14.46f, 10.22f, -3.84f, 0.68f, 0.34f, 0.28f, MatId.MASONRY)
        // Twin Front Roof Dormer Windows (Architectural Loft Skylight Gables)
        for (dx in listOf(-4.8f, 8.4f)) {
            plaster.addBox(dx - 1.15f, 8.05f, -0.35f, dx + 1.15f, 9.22f, 1.55f, 0.94f, 0.90f, 0.84f, MatId.STANDARD)
            brick.addGableRoof(dx - 1.28f, 9.22f, -0.45f, dx + 1.28f, 9.88f, 1.72f, 0.78f, 0.44f, 0.36f, MatId.MASONRY)
            wood.addBox(dx - 0.82f, 8.20f, 1.50f, dx + 0.82f, 9.04f, 1.62f, 0.95f, 0.92f, 0.86f, MatId.WOOD)
            solid.addBox(dx - 0.70f, 8.30f, 1.55f, dx + 0.70f, 8.94f, 1.61f, 1.0f, 0.92f, 0.68f, MatId.EMISSIVE)
            wood.addBox(dx - 0.04f, 8.28f, 1.58f, dx + 0.04f, 8.96f, 1.64f, 0.95f, 0.92f, 0.86f, MatId.WOOD)
        }
        // Brick Chimney + Limestone Chimney Crown & Terracotta Flue
        brick.addBox(-8.6f, 8.2f, -8.6f, -7.7f, 10.50f, -7.7f, 0.88f, 0.62f, 0.54f, MatId.MASONRY)
        plaster.addBox(-8.74f, 10.46f, -8.74f, -7.56f, 10.66f, -7.56f, 0.88f, 0.85f, 0.79f, MatId.MASONRY)
        solid.addBox(-8.36f, 10.66f, -8.36f, -7.94f, 10.92f, -7.94f, 0.74f, 0.44f, 0.34f, MatId.MASONRY)

        // 2nd Floor North Wall (Z = -10.25 .. -10.0, Y = 4.10 .. 7.65) with Panoramic Hills Windows + Bird Poster Art
        plaster.addBox(-10.25f, 4.10f, -10.25f, 14.15f, 5.05f, -10.0f, 0.95f, 0.91f, 0.84f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(-10.25f, 6.95f, -10.25f, 14.15f, 7.65f, -10.0f, 0.95f, 0.91f, 0.84f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(-10.25f, 5.05f, -10.25f, -7.5f, 6.95f, -10.0f, 0.95f, 0.91f, 0.84f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(-2.5f, 5.05f, -10.25f, 4.0f, 6.95f, -10.0f, 0.95f, 0.91f, 0.84f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(10.0f, 5.05f, -10.25f, 14.15f, 6.95f, -10.0f, 0.95f, 0.91f, 0.84f, MatId.STANDARD, uvScale = 0.45f)
        wood.addBox(-0.6f, 5.20f, -9.98f, 2.2f, 6.75f, -9.92f, 0.72f, 0.58f, 0.44f, MatId.WOOD)
        birdPoster.addQuadUv(-0.48f, 5.32f, -9.90f, 0f, 1f, 2.08f, 5.32f, -9.90f, 1f, 1f, 2.08f, 6.63f, -9.90f, 1f, 0f, -0.48f, 6.63f, -9.90f, 0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, MatId.STANDARD)
        wood.addBox(10.4f, 5.20f, -9.98f, 13.0f, 6.75f, -9.92f, 0.72f, 0.58f, 0.44f, MatId.WOOD)
        fishPoster.addQuadUv(10.52f, 5.32f, -9.90f, 0f, 1f, 12.88f, 5.32f, -9.90f, 1f, 1f, 12.88f, 6.63f, -9.90f, 1f, 0f, 10.52f, 6.63f, -9.90f, 0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, MatId.STANDARD)

        // 2nd Floor West Wall (X = -10.25..-10.0) & East Wall with Garden View Window (X = 13.84..14.16)
        plaster.addBox(-10.25f, 4.10f, -10f, -10f, 7.65f, 2f, 0.94f, 0.90f, 0.83f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(13.84f, 4.10f, -10f, 14.16f, 5.05f, 2f, 0.94f, 0.90f, 0.83f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(13.84f, 6.95f, -10f, 14.16f, 7.65f, 2f, 0.94f, 0.90f, 0.83f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(13.84f, 5.05f, -10f, 14.16f, 6.95f, -7.0f, 0.94f, 0.90f, 0.83f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(13.84f, 5.05f, -1.5f, 14.16f, 6.95f, 2f, 0.94f, 0.90f, 0.83f, MatId.STANDARD, uvScale = 0.45f)

        // 2nd Floor South Facade (Z = 1.88..2.18) with Wide Balcony Doorway (X = 3.4..7.4) & Framed Window Mullions + Flower Boxes
        brick.addBox(-10f, 4.10f, 1.88f, 3.4f, 5.02f, 2.18f, 0.98f, 0.93f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(7.4f, 4.10f, 1.88f, 14f, 5.02f, 2.18f, 0.98f, 0.93f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(-10f, 7.02f, 1.88f, 14f, 7.90f, 2.18f, 0.98f, 0.93f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(-10f, 5.02f, 1.88f, -8.2f, 7.02f, 2.18f, 0.98f, 0.93f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(-1.8f, 5.02f, 1.88f, 3.4f, 7.02f, 2.18f, 0.98f, 0.93f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(7.4f, 5.02f, 1.88f, 8.6f, 7.02f, 2.18f, 0.98f, 0.93f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        brick.addBox(12.8f, 5.02f, 1.88f, 14f, 7.02f, 2.18f, 0.98f, 0.93f, 0.88f, MatId.MASONRY, uvScale = 0.45f)
        // 2nd Floor South Window Stone Sills, Lintels, Mullions & Window Boxes
        plaster.addBox(-8.32f, 4.94f, 1.84f, -1.68f, 5.06f, 2.28f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
        plaster.addBox(-8.30f, 6.98f, 1.84f, -1.70f, 7.16f, 2.28f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
        wood.addBox(-5.05f, 5.02f, 1.94f, -4.95f, 7.02f, 2.12f, 0.94f, 0.91f, 0.85f, MatId.WOOD)
        wood.addBox(-6.6f, 4.76f, 2.18f, -3.4f, 5.00f, 2.48f, 0.76f, 0.58f, 0.44f, MatId.WOOD)
        grass.addBox(-6.5f, 5.00f, 2.22f, -3.5f, 5.16f, 2.44f, 0.36f, 0.74f, 0.34f, MatId.GRASS)
        plaster.addBox(8.50f, 4.94f, 1.84f, 12.90f, 5.06f, 2.28f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
        plaster.addBox(8.52f, 6.98f, 1.84f, 12.88f, 7.16f, 2.28f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
        wood.addBox(10.65f, 5.02f, 1.94f, 10.75f, 7.02f, 2.12f, 0.94f, 0.91f, 0.85f, MatId.WOOD)
        // Balcony Door Frame Posts & Lintel Header
        solid.addBox(3.32f, 4.10f, 1.84f, 3.46f, 7.04f, 2.24f, 0.24f, 0.28f, 0.31f, MatId.STANDARD)
        solid.addBox(7.34f, 4.10f, 1.84f, 7.48f, 7.04f, 2.24f, 0.24f, 0.28f, 0.31f, MatId.STANDARD)
        solid.addBox(3.32f, 6.92f, 1.84f, 7.48f, 7.10f, 2.26f, 0.24f, 0.28f, 0.31f, MatId.STANDARD)

        // 2nd Floor Cozy Loft Lounge Furniture (Sofa, Cushions, Coffee Table, Rug, Standing Lamp)
        fabric.addBox(-8.4f, 4.131f, -7.6f, -3.4f, 4.155f, -2.6f, 0.88f, 0.72f, 0.56f, MatId.STANDARD, uvScale = 1.4f)
        fabric.addBox(-8.2f, 4.156f, -7.4f, -3.6f, 4.165f, -2.8f, 0.16f, 0.54f, 0.58f, MatId.STANDARD, uvScale = 1.4f)
        // L-Sofa + Accent Pillows
        fabric.addBox(-8.8f, 4.13f, -8.6f, -4.2f, 4.58f, -7.4f, 0.22f, 0.48f, 0.52f, MatId.STANDARD, uvScale = 1.3f)
        fabric.addBox(-8.8f, 4.58f, -8.6f, -4.2f, 5.04f, -8.25f, 0.18f, 0.42f, 0.46f, MatId.STANDARD, uvScale = 1.3f)
        fabric.addBox(-8.8f, 4.13f, -7.4f, -7.5f, 4.58f, -4.6f, 0.22f, 0.48f, 0.52f, MatId.STANDARD, uvScale = 1.3f)
        fabric.addBox(-8.8f, 4.58f, -7.4f, -8.45f, 5.04f, -4.6f, 0.18f, 0.42f, 0.46f, MatId.STANDARD, uvScale = 1.3f)
        fabric.addBox(-8.2f, 4.58f, -8.20f, -7.55f, 4.90f, -7.75f, 0.90f, 0.44f, 0.30f, MatId.STANDARD)
        fabric.addBox(-5.6f, 4.58f, -8.20f, -4.95f, 4.90f, -7.75f, 0.94f, 0.76f, 0.26f, MatId.STANDARD)
        // Coffee Table, Magazines & Warm Floor Lamp
        wood.addBox(-6.6f, 4.13f, -6.3f, -4.8f, 4.56f, -5.1f, 0.84f, 0.70f, 0.54f, MatId.WOOD)
        solid.addBox(-6.0f, 4.56f, -5.8f, -5.4f, 4.62f, -5.4f, 0.18f, 0.62f, 0.65f, MatId.STANDARD)
        solid.addBox(-3.65f, 4.13f, -8.25f, -3.55f, 5.75f, -8.15f, 0.24f, 0.26f, 0.29f, MatId.STANDARD)
        solid.addBox(-3.82f, 5.75f, -8.42f, -3.38f, 6.08f, -7.98f, 1.0f, 0.92f, 0.68f, MatId.EMISSIVE)

        // 2nd Floor Open-Air Balcony Terrace Deck (X: -2..12, Z: 2.0..4.55) + Handrails + Terrace Bistro
        wood.addBox(-2.0f, 3.92f, 2.0f, 12.0f, 4.11f, 4.55f, 0.88f, 0.74f, 0.58f, MatId.WOOD, uvScale = 0.5f)
        solid.addBox(-2.0f, 5.08f, 4.44f, 12.0f, 5.18f, 4.56f, 0.76f, 0.58f, 0.40f, MatId.WOOD)
        solid.addBox(-2.0f, 5.08f, 2.0f, -1.88f, 5.18f, 4.56f, 0.76f, 0.58f, 0.40f, MatId.WOOD)
        solid.addBox(11.88f, 5.08f, 2.0f, 12.0f, 5.18f, 4.56f, 0.76f, 0.58f, 0.40f, MatId.WOOD)
        for (px in -2..12 step 2) {
            solid.addBox(px - 0.05f, 4.11f, 4.45f, px + 0.05f, 5.12f, 4.55f, 0.24f, 0.28f, 0.31f, MatId.STANDARD)
        }
        // Balcony Terrace Table + Two Bistro Chairs + Flowering Planter
        wood.addBox(0.4f, 4.11f, 2.85f, 1.6f, 4.86f, 3.85f, 0.84f, 0.68f, 0.52f, MatId.WOOD)
        wood.addBox(-0.25f, 4.11f, 3.12f, 0.25f, 4.56f, 3.58f, 0.78f, 0.60f, 0.46f, MatId.WOOD)
        wood.addBox(1.75f, 4.11f, 3.12f, 2.25f, 4.56f, 3.58f, 0.78f, 0.60f, 0.46f, MatId.WOOD)
        wood.addBox(9.0f, 4.11f, 3.85f, 11.4f, 4.48f, 4.35f, 0.80f, 0.64f, 0.48f, MatId.WOOD)
        grass.addBox(9.1f, 4.48f, 3.92f, 11.3f, 4.72f, 4.28f, 0.38f, 0.76f, 0.36f, MatId.GRASS)
        solid.addBox(9.4f, 4.72f, 4.02f, 9.68f, 4.85f, 4.20f, 0.96f, 0.42f, 0.52f, MatId.STANDARD)
        solid.addBox(10.5f, 4.72f, 4.02f, 10.80f, 4.85f, 4.20f, 0.98f, 0.82f, 0.28f, MatId.STANDARD)

        // Checkout Counter
        wood.addBox(5.7f, 0f, -2.45f, 8.3f, 1.02f, -1.45f, 0.85f, 0.75f, 0.65f, MatId.WOOD)
        tile.addBox(5.62f, 1.02f, -2.52f, 8.38f, 1.10f, -1.38f, 1f, 0.98f, 0.94f, MatId.TILE)
        solid.addBox(6.2f, 1.10f, -2.18f, 6.85f, 1.40f, -1.68f, 0.24f, 0.26f, 0.29f, MatId.STANDARD)
        solid.addBox(6.3f, 1.40f, -2.05f, 6.75f, 1.72f, -1.96f, 0.14f, 0.76f, 0.82f, MatId.EMISSIVE)
        solid.addBox(7.25f, 1.10f, -2.15f, 7.85f, 1.16f, -1.75f, 0.16f, 0.62f, 0.74f, MatId.EMISSIVE)

        // ============================================================
        // 3. XL OPEN SANDBOX MEADOW (X: 14..50, Z: -20..2)
        // ============================================================
        grass.addBox(14f, -0.2f, -20f, 35f, 0f, 2f, 1f * fR, 1f * fG, 1f * fB, MatId.GRASS, uvScale = 0.35f)
        grass.addBox(35f, -0.2f, -20f, 50f, 0f, -7.5f, 1f * fR, 1f * fG, 1f * fB, MatId.GRASS, uvScale = 0.35f)
        grass.addBox(46f, -0.2f, -7.5f, 50f, 0f, 2f, 0.96f * fR, 1f * fG, 0.94f * fB, MatId.GRASS, uvScale = 0.35f)
        // Garden stone paths branching to fountain, park & clinic side walkway
        brick.addBox(14f, 0.005f, -4.4f, 35f, 0.04f, -2.6f, 0.86f, 0.84f, 0.80f, MatId.MASONRY, uvScale = 0.6f)
        brick.addBox(21.2f, 0.005f, -16.5f, 22.8f, 0.04f, -4.4f, 0.86f, 0.84f, 0.80f, MatId.MASONRY, uvScale = 0.6f)
        brick.addBox(46.2f, 0.005f, -11.0f, 48.2f, 0.04f, 2.0f, 0.86f, 0.84f, 0.80f, MatId.MASONRY, uvScale = 0.6f)
        // Timber Perimeter Fence along North (Z = -20) & East (X = 50) with wide city gate opening
        wood.addBox(14f, 0.75f, -20.0f, 50f, 0.92f, -19.86f, 0.88f, 0.80f, 0.70f, MatId.WOOD)
        wood.addBox(14f, 0.32f, -20.0f, 50f, 0.48f, -19.86f, 0.88f, 0.80f, 0.70f, MatId.WOOD)
        for (fx in 14..50 step 2) {
            if (fx in 20..24) continue
            wood.addBox(fx - 0.10f, 0f, -20.05f, fx + 0.10f, 1.15f, -19.82f, 0.78f, 0.70f, 0.60f, MatId.WOOD)
        }
        wood.addBox(49.85f, 0.75f, -20.0f, 50f, 0.92f, 2f, 0.88f, 0.80f, 0.70f, MatId.WOOD)
        wood.addBox(49.85f, 0.32f, -20.0f, 50f, 0.48f, 2f, 0.88f, 0.80f, 0.70f, MatId.WOOD)
        for (fz in -18..2 step 2) {
            wood.addBox(49.82f, 0f, fz - 0.10f, 50.05f, 1.15f, fz + 0.10f, 0.78f, 0.70f, 0.60f, MatId.WOOD)
        }

        // ============================================================
        // 3B. VETERİNER KLİNİĞİ (X: 35..46, Z: -7.5..2.0, Door X: 38.5..42.5)
        // ============================================================
        tile.addBox(35f, -0.2f, -7.5f, 46f, 0f, 2.0f, 0.92f, 0.98f, 0.97f, MatId.TILE, uvScale = 0.55f)
        plaster.addBox(35f, 3.85f, -7.5f, 46f, 4.10f, 2.0f, 0.96f, 0.98f, 0.98f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(35f, 0f, -7.65f, 46f, 3.92f, -7.30f, 0.94f, 0.98f, 0.97f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(34.85f, 0f, -7.5f, 35.25f, 3.92f, 2.0f, 0.94f, 0.98f, 0.97f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(45.75f, 0f, -7.5f, 46.15f, 3.92f, 2.0f, 0.94f, 0.98f, 0.97f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(35f, 0f, 1.86f, 38.5f, 1.0f, 2.18f, 0.95f, 0.98f, 0.97f, MatId.MASONRY)
        plaster.addBox(42.5f, 0f, 1.86f, 46f, 1.0f, 2.18f, 0.95f, 0.98f, 0.97f, MatId.MASONRY)
        plaster.addBox(35f, 2.82f, 1.86f, 46f, 3.92f, 2.18f, 0.95f, 0.98f, 0.97f, MatId.MASONRY)
        plaster.addBox(35f, 1.0f, 1.86f, 35.8f, 2.82f, 2.18f, 0.95f, 0.98f, 0.97f, MatId.MASONRY)
        plaster.addBox(38.1f, 1.0f, 1.86f, 38.5f, 2.82f, 2.18f, 0.95f, 0.98f, 0.97f, MatId.MASONRY)
        plaster.addBox(42.5f, 1.0f, 1.86f, 42.9f, 2.82f, 2.18f, 0.95f, 0.98f, 0.97f, MatId.MASONRY)
        plaster.addBox(45.2f, 1.0f, 1.86f, 46f, 2.82f, 2.18f, 0.95f, 0.98f, 0.97f, MatId.MASONRY)
        solid.addBox(34.82f, 3.74f, 1.82f, 46.18f, 3.98f, 2.26f, 0.11f, 0.58f, 0.56f, MatId.STANDARD)
        solid.addGableRoof(34.72f, 3.96f, -7.85f, 46.28f, 5.75f, 2.38f, 0.12f, 0.56f, 0.58f, MatId.MASONRY)
        solid.addGableRoof(38.15f, 2.88f, 2.16f, 42.85f, 3.38f, 3.45f, 0.15f, 0.68f, 0.56f, MatId.STANDARD)
        solid.addBox(39.4f, 4.18f, 2.36f, 41.6f, 5.10f, 2.46f, 0.96f, 0.98f, 0.98f, MatId.STANDARD)
        solid.addBox(40.32f, 4.28f, 2.46f, 40.68f, 5.00f, 2.54f, 0.88f, 0.24f, 0.24f, MatId.EMISSIVE)
        solid.addBox(40.08f, 4.50f, 2.46f, 40.92f, 4.78f, 2.54f, 0.88f, 0.24f, 0.24f, MatId.EMISSIVE)
        solid.addBox(39.3f, 0f, -4.25f, 41.7f, 0.95f, -3.05f, 0.90f, 0.95f, 0.96f, MatId.STANDARD)
        solid.addBox(39.24f, 0.95f, -4.32f, 41.76f, 1.03f, -2.98f, 0.72f, 0.86f, 0.88f, MatId.TILE)
        solid.addBox(39.6f, 1.03f, -3.85f, 40.15f, 1.45f, -3.72f, 0.14f, 0.76f, 0.82f, MatId.EMISSIVE)
        wood.addBox(36.2f, 0f, -7.25f, 44.8f, 2.45f, -6.65f, 0.92f, 0.94f, 0.92f, MatId.WOOD)
        for (cy in listOf(0.85f, 1.55f, 2.20f)) {
            solid.addBox(36.6f, cy + 0.05f, -6.95f, 37.3f, cy + 0.42f, -6.68f, 0.18f, 0.72f, 0.54f, MatId.STANDARD)
            solid.addBox(38.4f, cy + 0.05f, -6.95f, 39.1f, cy + 0.42f, -6.68f, 0.20f, 0.66f, 0.88f, MatId.STANDARD)
            solid.addBox(41.8f, cy + 0.05f, -6.95f, 42.5f, cy + 0.42f, -6.68f, 0.96f, 0.58f, 0.32f, MatId.STANDARD)
            solid.addBox(43.4f, cy + 0.05f, -6.95f, 44.2f, cy + 0.42f, -6.68f, 0.92f, 0.34f, 0.38f, MatId.STANDARD)
        }
        wood.addBox(35.6f, 0f, -1.5f, 38.0f, 0.48f, -0.5f, 0.78f, 0.68f, 0.54f, MatId.WOOD)
        for (clx in listOf(38.0f, 43.0f)) {
            solid.addBox(clx - 0.03f, 3.15f, -3.53f, clx + 0.03f, 3.85f, -3.47f, 0.22f, 0.24f, 0.27f, MatId.STANDARD)
            solid.addBox(clx - 0.24f, 2.95f, -3.74f, clx + 0.24f, 3.15f, -3.26f, 0.92f, 0.98f, 0.98f, MatId.EMISSIVE)
        }

        // ============================================================
        // 3C. POLİS KARAKOLU (X: -48.0..-36.5, Z: -7.5..2.0, Door X: -43.5..-40.5)
        // ============================================================
        tile.addBox(-48f, -0.2f, -7.5f, -36.5f, 0f, 2.0f, 0.88f, 0.92f, 0.97f, MatId.TILE, uvScale = 0.55f)
        plaster.addBox(-48f, 3.85f, -7.5f, -36.5f, 4.12f, 2.0f, 0.92f, 0.94f, 0.97f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(-48f, 0f, -7.65f, -36.5f, 3.92f, -7.30f, 0.89f, 0.92f, 0.96f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(-48.15f, 0f, -7.5f, -47.75f, 3.92f, 2.0f, 0.89f, 0.92f, 0.96f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(-36.75f, 0f, -7.5f, -36.35f, 3.92f, 2.0f, 0.89f, 0.92f, 0.96f, MatId.STANDARD, uvScale = 0.45f)
        // Front facade with door opening at X = -43.5..-40.5
        plaster.addBox(-48f, 0f, 1.86f, -43.5f, 1.0f, 2.18f, 0.86f, 0.90f, 0.95f, MatId.MASONRY)
        plaster.addBox(-40.5f, 0f, 1.86f, -36.5f, 1.0f, 2.18f, 0.86f, 0.90f, 0.95f, MatId.MASONRY)
        plaster.addBox(-48f, 2.85f, 1.86f, -36.5f, 3.92f, 2.18f, 0.86f, 0.90f, 0.95f, MatId.MASONRY)
        plaster.addBox(-48f, 1.0f, 1.86f, -47.2f, 2.85f, 2.18f, 0.86f, 0.90f, 0.95f, MatId.MASONRY)
        plaster.addBox(-44.3f, 1.0f, 1.86f, -43.5f, 2.85f, 2.18f, 0.86f, 0.90f, 0.95f, MatId.MASONRY)
        plaster.addBox(-40.5f, 1.0f, 1.86f, -39.7f, 2.85f, 2.18f, 0.86f, 0.90f, 0.95f, MatId.MASONRY)
        plaster.addBox(-37.3f, 1.0f, 1.86f, -36.5f, 2.85f, 2.18f, 0.86f, 0.90f, 0.95f, MatId.MASONRY)
        // Police Navy Cornice, Parapet, Sign Banner & Siren Beacon
        solid.addBox(-48.20f, 3.74f, 1.82f, -36.30f, 4.18f, 2.28f, 0.12f, 0.24f, 0.48f, MatId.STANDARD)
        plaster.addBox(-48.10f, 4.18f, -7.60f, -36.40f, 5.20f, 2.24f, 0.88f, 0.90f, 0.94f, MatId.MASONRY)
        solid.addBox(-44.6f, 4.22f, 2.24f, -39.4f, 4.96f, 2.40f, 0.10f, 0.26f, 0.56f, MatId.STANDARD)
        solid.addBox(-44.4f, 4.32f, 2.38f, -42.2f, 4.86f, 2.46f, 0.16f, 0.58f, 0.98f, MatId.EMISSIVE)
        solid.addBox(-41.8f, 4.32f, 2.38f, -39.6f, 4.86f, 2.46f, 0.95f, 0.24f, 0.24f, MatId.EMISSIVE)
        solid.addGableRoof(-43.9f, 2.88f, 2.16f, -40.1f, 3.38f, 3.40f, 0.12f, 0.28f, 0.58f, MatId.STANDARD)
        // Police Reception Counter (X: -43.6..-40.4, Z: -4.4..-3.2), Monitor, Filing Cabinets & Evidence Board
        wood.addBox(-43.6f, 0f, -4.4f, -40.4f, 0.98f, -3.2f, 0.34f, 0.42f, 0.56f, MatId.WOOD)
        tile.addBox(-43.66f, 0.98f, -4.46f, -40.34f, 1.06f, -3.14f, 0.92f, 0.94f, 0.96f, MatId.TILE)
        solid.addBox(-43.1f, 1.06f, -4.05f, -42.45f, 1.48f, -3.92f, 0.14f, 0.72f, 0.96f, MatId.EMISSIVE)
        solid.addBox(-44.5f, 1.35f, -7.28f, -39.5f, 2.85f, -7.18f, 0.72f, 0.56f, 0.38f, MatId.WOOD)
        solid.addBox(-44.1f, 1.65f, -7.17f, -42.8f, 2.45f, -7.14f, 0.96f, 0.94f, 0.88f, MatId.STANDARD)
        solid.addBox(-42.4f, 1.75f, -7.17f, -41.0f, 2.55f, -7.14f, 0.94f, 0.82f, 0.76f, MatId.STANDARD)
        solid.addBox(-40.7f, 1.65f, -7.17f, -39.8f, 2.35f, -7.14f, 0.88f, 0.92f, 0.98f, MatId.STANDARD)
        wood.addBox(-47.2f, 0f, -1.6f, -45.0f, 0.48f, -0.5f, 0.70f, 0.58f, 0.46f, MatId.WOOD)
        for (plx in listOf(-44.5f, -39.5f)) {
            solid.addBox(plx - 0.03f, 3.15f, -3.53f, plx + 0.03f, 3.85f, -3.47f, 0.22f, 0.24f, 0.27f, MatId.STANDARD)
            solid.addBox(plx - 0.26f, 2.95f, -3.74f, plx + 0.26f, 3.15f, -3.26f, 0.94f, 0.97f, 1.0f, MatId.EMISSIVE)
        }

        // ============================================================
        // 3D. ŞEHİR OTO & MOTOR GALERİSİ (X: 56.5..68.5, Z: -7.5..2.0, Door X: 60.5..64.5)
        // ============================================================
        tile.addBox(56.5f, -0.2f, -7.5f, 68.5f, 0f, 2.0f, 0.94f, 0.94f, 0.96f, MatId.TILE, uvScale = 0.50f)
        plaster.addBox(56.5f, 3.95f, -7.5f, 68.5f, 4.25f, 2.0f, 0.96f, 0.96f, 0.98f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(56.5f, 0f, -7.65f, 68.5f, 4.02f, -7.30f, 0.92f, 0.93f, 0.96f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(56.35f, 0f, -7.5f, 56.75f, 4.02f, 2.0f, 0.92f, 0.93f, 0.96f, MatId.STANDARD, uvScale = 0.45f)
        plaster.addBox(68.25f, 0f, -7.5f, 68.65f, 4.02f, 2.0f, 0.92f, 0.93f, 0.96f, MatId.STANDARD, uvScale = 0.45f)
        // Front Showroom Facade with Doorway (X = 60.5..64.5) & Large Window Bays
        plaster.addBox(56.5f, 0f, 1.86f, 60.5f, 0.72f, 2.18f, 0.24f, 0.27f, 0.32f, MatId.MASONRY)
        plaster.addBox(64.5f, 0f, 1.86f, 68.5f, 0.72f, 2.18f, 0.24f, 0.27f, 0.32f, MatId.MASONRY)
        plaster.addBox(56.5f, 2.95f, 1.86f, 68.5f, 4.02f, 2.18f, 0.24f, 0.27f, 0.32f, MatId.MASONRY)
        plaster.addBox(56.5f, 0.72f, 1.86f, 57.1f, 2.95f, 2.18f, 0.24f, 0.27f, 0.32f, MatId.MASONRY)
        plaster.addBox(59.9f, 0.72f, 1.86f, 60.5f, 2.95f, 2.18f, 0.24f, 0.27f, 0.32f, MatId.MASONRY)
        plaster.addBox(64.5f, 0.72f, 1.86f, 65.1f, 2.95f, 2.18f, 0.24f, 0.27f, 0.32f, MatId.MASONRY)
        plaster.addBox(67.9f, 0.72f, 1.86f, 68.5f, 2.95f, 2.18f, 0.24f, 0.27f, 0.32f, MatId.MASONRY)
        // Modern Dealership Fascia, Orange-Teal Showroom Canopy & Signboard
        solid.addBox(56.30f, 3.82f, 1.82f, 68.70f, 4.30f, 2.34f, 0.94f, 0.44f, 0.14f, MatId.STANDARD)
        plaster.addBox(56.40f, 4.30f, -7.60f, 68.60f, 5.45f, 2.26f, 0.26f, 0.30f, 0.36f, MatId.MASONRY)
        solid.addBox(59.4f, 4.42f, 2.26f, 65.6f, 5.15f, 2.42f, 0.98f, 0.72f, 0.18f, MatId.EMISSIVE)
        solid.addGableRoof(60.1f, 2.96f, 2.16f, 64.9f, 3.44f, 3.45f, 0.94f, 0.44f, 0.14f, MatId.STANDARD)
        // Dealership Sales Desk (X: 60.8..64.2, Z: -4.4..-3.2) & Display Turntable Pads
        wood.addBox(60.8f, 0f, -4.4f, 64.2f, 0.98f, -3.2f, 0.22f, 0.26f, 0.30f, MatId.STANDARD)
        tile.addBox(60.74f, 0.98f, -4.46f, 64.26f, 1.06f, -3.14f, 0.98f, 0.62f, 0.20f, MatId.TILE)
        solid.addBox(61.5f, 1.06f, -4.02f, 62.15f, 1.48f, -3.88f, 0.16f, 0.84f, 0.96f, MatId.EMISSIVE)
        solid.addBox(57.2f, 0f, -3.8f, 59.6f, 0.14f, -1.2f, 0.32f, 0.36f, 0.42f, MatId.STANDARD)
        solid.addBox(65.4f, 0f, -3.8f, 67.8f, 0.14f, -1.2f, 0.32f, 0.36f, 0.42f, MatId.STANDARD)
        for (dlx in listOf(59.2f, 65.8f)) {
            solid.addBox(dlx - 0.03f, 3.25f, -3.53f, dlx + 0.03f, 3.95f, -3.47f, 0.22f, 0.24f, 0.27f, MatId.STANDARD)
            solid.addBox(dlx - 0.30f, 3.05f, -3.78f, dlx + 0.30f, 3.25f, -3.22f, 1.0f, 0.96f, 0.88f, MatId.EMISSIVE)
        }

        // ============================================================
        // 4. EXPANDED CITY BOULEVARD, CROSS AVENUES, NORTH RING ROAD & PROMENADE (-65..95)
        // ============================================================
        // Continuous North City Sidewalk (Z: 2.0..5.2) across all -65..95
        tile.addBox(-65f, -0.15f, 2f, 95f, 0.06f, 5.2f, 0.96f, 0.94f, 0.90f, MatId.TILE, uvScale = 0.4f)
        // South Waterfront Plaza & Promenade (Z: 10.6..14.0)
        tile.addBox(-65f, -0.14f, 10.6f, -14.5f, 0.08f, 14.0f, 0.90f, 0.87f, 0.82f, MatId.TILE, uvScale = 0.45f)
        wood.addBox(-14.5f, -0.15f, 10.6f, 52.0f, 0.08f, 14.0f, 0.95f, 0.88f, 0.80f, MatId.WOOD, uvScale = 0.4f)
        tile.addBox(52.0f, -0.14f, 10.6f, 95.0f, 0.08f, 14.0f, 0.90f, 0.87f, 0.82f, MatId.TILE, uvScale = 0.45f)
        // Sidewalk stone curb
        solid.addBox(-65f, -0.16f, 5.05f, 95f, 0.08f, 5.25f, 0.68f, 0.66f, 0.62f, MatId.MASONRY)
        // Main City Asphalt Boulevard (X: -65..95, Z: 5.2..10.6) — cleanly elevated above grass (-0.18)
        asphalt.addBox(-65f, -0.14f, 5.2f, 95f, 0.0f, 10.6f, gR, gG, gB, MatId.MASONRY, uvScale = 0.4f)
        for (sx in -62..90 step 4) {
            solid.addBox(sx.toFloat(), 0.004f, 7.76f, sx + 1.9f, 0.016f, 8.04f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
        }
        // North-South Cross Avenues connecting Boulevard to North Ring Street
        asphalt.addBox(-35.8f, -0.14f, -24.5f, -30.4f, 0.0f, 5.2f, gR, gG, gB, MatId.MASONRY, uvScale = 0.4f)
        asphalt.addBox(50.4f, -0.14f, -24.5f, 55.8f, 0.0f, 5.2f, gR, gG, gB, MatId.MASONRY, uvScale = 0.4f)
        for (sz in -22..2 step 4) {
            solid.addBox(-33.24f, 0.004f, sz.toFloat(), -32.96f, 0.016f, sz + 1.9f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
            solid.addBox(52.96f, 0.004f, sz.toFloat(), 53.24f, 0.016f, sz + 1.9f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
        }
        // North City Ring Street (X: -88..108, Z: -24.5..-20.2)
        asphalt.addBox(-88.2f, -0.14f, -24.5f, 108.2f, 0.0f, -20.2f, gR, gG, gB, MatId.MASONRY, uvScale = 0.4f)
        for (sx in -84..104 step 5) {
            solid.addBox(sx.toFloat(), 0.004f, -22.46f, sx + 2.2f, 0.016f, -22.22f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
        }
        // Zebra Crosswalks in front of Police Station, Pet Shop, Vet Clinic & Oto Galerisi
        for (czOff in 0 until 5) {
            val z1 = 5.45f + czOff * 1.02f
            solid.addBox(-42.9f, 0.004f, z1, -41.1f, 0.018f, z1 + 0.56f, 0.95f, 0.95f, 0.92f, MatId.STANDARD)
            solid.addBox(5.6f, 0.004f, z1, 7.4f, 0.018f, z1 + 0.56f, 0.95f, 0.95f, 0.92f, MatId.STANDARD)
            solid.addBox(39.6f, 0.004f, z1, 41.4f, 0.018f, z1 + 0.56f, 0.95f, 0.95f, 0.92f, MatId.STANDARD)
            solid.addBox(61.6f, 0.004f, z1, 63.4f, 0.018f, z1 + 0.56f, 0.95f, 0.95f, 0.92f, MatId.STANDARD)
        }
        // Sidewalk & Promenade Park Benches + Harbor Bollard Posts across City Waterfront
        for ((bx, bz) in listOf(
            -50.0f to 2.45f, -34.6f to 11.4f, -7.4f to 2.45f, 15.8f to 2.45f,
            33.2f to 2.45f, 55.2f to 11.4f, 75.0f to 2.45f, 1.5f to 13.0f, 11.2f to 13.0f, -26.5f to 11.5f
        )) {
            wood.addBox(bx, 0.06f, bz, bx + 1.8f, 0.46f, bz + 0.60f, 0.88f, 0.70f, 0.50f, MatId.WOOD)
            wood.addBox(bx, 0.46f, bz, bx + 1.8f, 0.92f, bz + 0.14f, 0.82f, 0.64f, 0.46f, MatId.WOOD)
        }
        for (bx in -62..92 step 4) {
            if (bx in 4..8) continue
            wood.addBox(bx - 0.10f, 0.08f, 13.72f, bx + 0.10f, 0.88f, 13.92f, 0.72f, 0.56f, 0.42f, MatId.WOOD)
        }
        wood.addBox(-62.0f, 0.68f, 13.78f, 4.1f, 0.76f, 13.86f, 0.84f, 0.74f, 0.58f, MatId.WOOD)
        wood.addBox(8.9f, 0.68f, 13.78f, 92.0f, 0.76f, 13.86f, 0.84f, 0.74f, 0.58f, MatId.WOOD)
        // Lush City Boulevard Trees with Planter Curbs
        for ((tx, tz) in listOf(
            -49.2f to 3.9f, -35.8f to 3.9f, -24.0f to 3.9f, -9.2f to 3.9f,
            15.6f to 3.9f, 28.5f to 3.9f, 47.4f to 3.9f, 55.6f to 3.9f, 69.5f to 3.9f, 82.8f to 3.9f
        )) {
            brick.addBox(tx - 0.55f, 0.06f, tz - 0.55f, tx + 0.55f, 0.34f, tz + 0.55f, 0.84f, 0.78f, 0.70f, MatId.MASONRY)
            wood.addBox(tx - 0.16f, 0.34f, tz - 0.16f, tx + 0.16f, 2.35f, tz + 0.16f, 0.76f, 0.56f, 0.40f, MatId.WOOD)
            grass.addBox(tx - 1.15f, 2.15f, tz - 1.15f, tx + 1.15f, 3.65f, tz + 1.15f, 0.34f * fR, 0.74f * fG, 0.36f * fB, MatId.GRASS, uvScale = 0.5f)
            grass.addBox(tx - 0.80f, 3.45f, tz - 0.80f, tx + 0.80f, 4.35f, tz + 0.80f, 0.42f * fR, 0.82f * fG, 0.42f * fB, MatId.GRASS, uvScale = 0.5f)
        }

        // City Boulevard Streetlamps
        for (lx in listOf(-60f, -47f, -36f, -26f, -18f, -6f, 2.5f, 11.5f, 20f, 29f, 36.5f, 44.5f, 54f, 67f, 78f, 89f)) {
            solid.addBox(lx - 0.12f, 0.06f, 4.55f, lx + 0.12f, 0.45f, 4.79f, 0.20f, 0.23f, 0.26f, MatId.STANDARD)
            solid.addBox(lx - 0.06f, 0.45f, 4.61f, lx + 0.06f, 3.15f, 4.73f, 0.20f, 0.23f, 0.26f, MatId.STANDARD)
            solid.addBox(lx - 0.20f, 3.15f, 4.47f, lx + 0.20f, 3.55f, 4.87f, 1.0f, 0.92f, 0.64f, MatId.EMISSIVE)
        }

        // ============================================================
        // 5. EXTENDED T-HEAD HARBOR PIER & LIGHTHOUSE (Ocean unified below)
        // ============================================================
        wood.addBox(4.2f, -0.05f, 14.0f, 8.8f, 0.16f, 29.8f, 0.92f, 0.84f, 0.74f, MatId.WOOD, uvScale = 0.5f)
        wood.addBox(1.4f, -0.05f, 27.5f, 11.6f, 0.16f, 29.8f, 0.92f, 0.84f, 0.74f, MatId.WOOD, uvScale = 0.5f)
        for (pz in listOf(14.5f, 18.0f, 21.5f, 25.0f, 29.2f)) {
            wood.addBox(4.28f, -1.2f, pz, 4.56f, 0.88f, pz + 0.28f, 0.74f, 0.65f, 0.56f, MatId.WOOD)
            wood.addBox(8.44f, -1.2f, pz, 8.72f, 0.88f, pz + 0.28f, 0.74f, 0.65f, 0.56f, MatId.WOOD)
        }
        wood.addBox(1.50f, -1.2f, 27.6f, 1.78f, 0.88f, 29.6f, 0.74f, 0.65f, 0.56f, MatId.WOOD)
        wood.addBox(11.22f, -1.2f, 27.6f, 11.50f, 0.88f, 29.6f, 0.74f, 0.65f, 0.56f, MatId.WOOD)
        wood.addBox(4.35f, 0.72f, 14.5f, 4.50f, 0.84f, 27.6f, 0.82f, 0.74f, 0.65f, MatId.WOOD)
        wood.addBox(8.50f, 0.72f, 14.5f, 8.65f, 0.84f, 27.6f, 0.82f, 0.74f, 0.65f, MatId.WOOD)
        // Distant Scenic Harbor Lighthouse on Rocky Breakwater Headland (-24, 32)
        brick.addBox(-28.0f, -0.45f, 28.0f, -20.0f, 0.95f, 36.0f, 0.72f, 0.70f, 0.66f, MatId.MASONRY, uvScale = 0.4f)
        plaster.addBox(-26.1f, 0.95f, 29.9f, -21.9f, 1.38f, 34.1f, 0.82f, 0.80f, 0.76f, MatId.MASONRY)
        brick.addBox(-25.4f, 1.38f, 30.6f, -22.6f, 4.2f, 33.4f, 0.96f, 0.95f, 0.92f, MatId.MASONRY)
        brick.addBox(-25.2f, 4.2f, 30.8f, -22.8f, 6.8f, 33.2f, 0.86f, 0.28f, 0.24f, MatId.MASONRY)
        brick.addBox(-25.0f, 6.8f, 31.0f, -23.0f, 9.2f, 33.0f, 0.96f, 0.95f, 0.92f, MatId.MASONRY)
        plaster.addBox(-25.8f, 9.15f, 30.2f, -22.2f, 9.40f, 33.8f, 0.84f, 0.82f, 0.78f, MatId.MASONRY)
        solid.addBox(-25.75f, 9.85f, 30.25f, -22.25f, 9.95f, 30.35f, 0.18f, 0.21f, 0.25f, MatId.STANDARD)
        solid.addBox(-25.75f, 9.85f, 33.65f, -22.25f, 9.95f, 33.75f, 0.18f, 0.21f, 0.25f, MatId.STANDARD)
        solid.addBox(-25.75f, 9.85f, 30.25f, -25.65f, 9.95f, 33.75f, 0.18f, 0.21f, 0.25f, MatId.STANDARD)
        solid.addBox(-22.35f, 9.85f, 30.25f, -22.25f, 9.95f, 33.75f, 0.18f, 0.21f, 0.25f, MatId.STANDARD)
        for ((gx, gz) in listOf(-25.7f to 30.3f, -22.3f to 30.3f, -25.7f to 33.7f, -22.3f to 33.7f)) {
            solid.addBox(gx - 0.06f, 9.40f, gz - 0.06f, gx + 0.06f, 9.92f, gz + 0.06f, 0.18f, 0.21f, 0.25f, MatId.STANDARD)
        }
        solid.addBox(-24.8f, 9.4f, 31.2f, -23.2f, 10.6f, 32.8f, 1.0f, 0.94f, 0.70f, MatId.EMISSIVE)
        brick.addGableRoof(-25.2f, 10.6f, 30.8f, -22.8f, 11.9f, 33.2f, 0.82f, 0.25f, 0.22f, MatId.MASONRY)
        solid.addBox(-24.06f, 11.88f, 31.94f, -23.94f, 12.45f, 32.06f, 0.86f, 0.72f, 0.30f, MatId.STANDARD)

        // ============================================================
        // 6. DETAILED NEIGHBORING TOWN BUILDINGS & MULTI-STORY CITY TOWERS
        // ============================================================
        // West Bakery & Townhouse (X: -18..-10.5)
        brick.addBox(-18.08f, 0f, 1.98f, -10.42f, 0.30f, 2.18f, 0.78f, 0.76f, 0.72f, MatId.MASONRY)
        brick.addBox(-18f, 0f, -8f, -10.5f, 4.9f, 2f, 1.0f, 0.95f, 0.90f, MatId.MASONRY, uvScale = 0.45f)
        plaster.addBox(-18.14f, 0f, 1.88f, -17.84f, 4.94f, 2.22f, 0.90f, 0.87f, 0.82f, MatId.MASONRY)
        plaster.addBox(-10.66f, 0f, 1.88f, -10.36f, 4.94f, 2.22f, 0.90f, 0.87f, 0.82f, MatId.MASONRY)
        plaster.addBox(-18.16f, 2.68f, 1.88f, -10.34f, 2.86f, 2.24f, 0.90f, 0.87f, 0.82f, MatId.MASONRY)
        plaster.addBox(-18.18f, 4.78f, 1.88f, -10.32f, 4.98f, 2.28f, 0.90f, 0.87f, 0.82f, MatId.MASONRY)
        brick.addGableRoof(-18.4f, 4.9f, -8.4f, -10.1f, 7.0f, 2.4f, 0.82f, 0.52f, 0.45f, MatId.MASONRY, uvScale = 0.4f)
        solid.addBox(-18.44f, 6.96f, -3.14f, -10.06f, 7.14f, -2.86f, 0.68f, 0.34f, 0.28f, MatId.MASONRY)
        brick.addBox(-16.8f, 5.4f, -4.2f, -15.8f, 7.6f, -3.2f, 0.84f, 0.58f, 0.50f, MatId.MASONRY)
        plaster.addBox(-16.90f, 7.56f, -4.30f, -15.70f, 7.72f, -3.10f, 0.88f, 0.85f, 0.79f, MatId.MASONRY)
        solid.addGableRoof(-17.4f, 2.75f, 2.0f, -11.1f, 3.25f, 3.3f, 0.86f, 0.38f, 0.25f, MatId.STANDARD)
        wood.addBox(-15.55f, 3.32f, 2.04f, -13.05f, 3.74f, 2.16f, 0.70f, 0.48f, 0.32f, MatId.WOOD)
        wood.addBox(-15.0f, 0f, 1.94f, -13.6f, 2.35f, 2.08f, 0.68f, 0.48f, 0.34f, MatId.WOOD)
        solid.addBox(-15.08f, 0f, 1.94f, -14.94f, 2.42f, 2.14f, 0.92f, 0.89f, 0.84f, MatId.STANDARD)
        solid.addBox(-13.66f, 0f, 1.94f, -13.52f, 2.42f, 2.14f, 0.92f, 0.89f, 0.84f, MatId.STANDARD)
        solid.addBox(-13.85f, 1.08f, 2.08f, -13.72f, 1.24f, 2.15f, 0.88f, 0.72f, 0.28f, MatId.STANDARD)
        for (wx in listOf(-16.6f, -12.0f)) {
            wood.addBox(wx - 0.88f, 1.22f, 1.94f, wx + 0.88f, 2.52f, 2.08f, 0.95f, 0.92f, 0.86f, MatId.WOOD)
            plaster.addBox(wx - 0.96f, 1.14f, 1.94f, wx + 0.96f, 1.24f, 2.18f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
            solid.addBox(wx - 0.76f, 1.32f, 2.01f, wx + 0.76f, 2.42f, 2.06f, 1.0f, 0.91f, 0.64f, MatId.EMISSIVE)
            wood.addBox(wx - 0.04f, 1.30f, 2.06f, wx + 0.04f, 2.44f, 2.12f, 0.95f, 0.92f, 0.86f, MatId.WOOD)
            wood.addBox(wx - 0.78f, 3.25f, 1.94f, wx + 0.78f, 4.35f, 2.08f, 0.95f, 0.92f, 0.86f, MatId.WOOD)
            plaster.addBox(wx - 0.86f, 3.16f, 1.94f, wx + 0.86f, 3.26f, 2.18f, 0.88f, 0.85f, 0.80f, MatId.MASONRY)
            solid.addBox(wx - 0.66f, 3.35f, 2.01f, wx + 0.66f, 4.25f, 2.06f, 1.0f, 0.91f, 0.64f, MatId.EMISSIVE)
            wood.addBox(wx - 1.15f, 3.25f, 1.98f, wx - 0.80f, 4.35f, 2.10f, 0.22f, 0.48f, 0.44f, MatId.WOOD)
            wood.addBox(wx + 0.80f, 3.25f, 1.98f, wx + 1.15f, 4.35f, 2.10f, 0.22f, 0.48f, 0.44f, MatId.WOOD)
        }
        // Further West Townhouse (X: -27..-19.2)
        brick.addBox(-27.08f, 0f, 1.98f, -19.12f, 0.28f, 2.18f, 0.76f, 0.74f, 0.70f, MatId.MASONRY)
        brick.addBox(-27f, 0f, -7f, -19.2f, 4.5f, 2f, 0.94f, 0.88f, 0.80f, MatId.MASONRY, uvScale = 0.45f)
        plaster.addBox(-27.12f, 0f, 1.88f, -26.86f, 4.52f, 2.20f, 0.89f, 0.86f, 0.80f, MatId.MASONRY)
        plaster.addBox(-19.34f, 0f, 1.88f, -19.08f, 4.52f, 2.20f, 0.89f, 0.86f, 0.80f, MatId.MASONRY)
        plaster.addBox(-27.14f, 2.52f, 1.88f, -19.06f, 2.68f, 2.22f, 0.89f, 0.86f, 0.80f, MatId.MASONRY)
        brick.addGableRoof(-27.4f, 4.5f, -7.4f, -18.8f, 6.3f, 2.4f, 0.68f, 0.50f, 0.42f, MatId.MASONRY, uvScale = 0.4f)
        brick.addBox(-25.8f, 4.9f, -3.5f, -24.9f, 6.9f, -2.6f, 0.74f, 0.54f, 0.46f, MatId.MASONRY)
        wood.addBox(-26.0f, 0f, 1.94f, -24.7f, 2.25f, 2.08f, 0.24f, 0.46f, 0.50f, MatId.WOOD)
        for (wx in listOf(-22.8f, -20.6f)) {
            wood.addBox(wx - 0.72f, 1.15f, 1.94f, wx + 0.72f, 2.35f, 2.08f, 0.94f, 0.91f, 0.85f, MatId.WOOD)
            solid.addBox(wx - 0.62f, 1.25f, 2.01f, wx + 0.62f, 2.25f, 2.06f, 1.0f, 0.90f, 0.62f, MatId.EMISSIVE)
            wood.addBox(wx - 0.04f, 1.25f, 2.05f, wx + 0.04f, 2.27f, 2.11f, 0.94f, 0.91f, 0.85f, MatId.WOOD)
        }
        for (wx in listOf(-25.1f, -21.2f)) {
            wood.addBox(wx - 0.76f, 2.95f, 1.94f, wx + 0.76f, 4.02f, 2.08f, 0.94f, 0.91f, 0.85f, MatId.WOOD)
            solid.addBox(wx - 0.66f, 3.05f, 2.01f, wx + 0.66f, 3.92f, 2.06f, 1.0f, 0.90f, 0.62f, MatId.EMISSIVE)
            wood.addBox(wx - 1.05f, 2.95f, 1.98f, wx - 0.78f, 4.02f, 2.10f, 0.62f, 0.32f, 0.26f, MatId.WOOD)
            wood.addBox(wx + 0.78f, 2.95f, 1.98f, wx + 1.05f, 4.02f, 2.10f, 0.62f, 0.32f, 0.26f, MatId.WOOD)
        }

        // High-Rise City Towers & Urban Apartment Blocks (West & East City Skyline + North Cargo Depots)
        data class CityTowerSpec(
            val x1: Float, val z1: Float, val x2: Float, val z2: Float,
            val floors: Int, val r: Float, val g: Float, val b: Float, val useBrick: Boolean
        )
        val cityTowers = listOf(
            CityTowerSpec(-62.5f, -9.5f, -50.2f, 2.0f, 4, 0.86f, 0.80f, 0.74f, true),
            CityTowerSpec(-62.5f, -19.2f, -49.0f, -11.0f, 3, 0.78f, 0.84f, 0.90f, false),
            CityTowerSpec(-47.5f, -19.2f, -37.2f, -11.0f, 3, 0.90f, 0.85f, 0.78f, true),
            CityTowerSpec(-28.0f, -19.0f, -11.5f, -11.5f, 3, 0.94f, 0.88f, 0.82f, true),
            CityTowerSpec(70.2f, -9.5f, 81.8f, 2.0f, 4, 0.78f, 0.84f, 0.90f, false),
            CityTowerSpec(83.2f, -9.5f, 94.0f, 2.0f, 5, 0.88f, 0.76f, 0.70f, true),
            CityTowerSpec(57.2f, -19.2f, 74.0f, -11.0f, 3, 0.82f, 0.86f, 0.92f, false),
            CityTowerSpec(76.2f, -19.2f, 94.0f, -11.0f, 4, 0.86f, 0.82f, 0.78f, true)
        )
        for (tw in cityTowers) {
            val h = tw.floors * 3.1f + 0.8f
            val midX = (tw.x1 + tw.x2) * 0.5f
            if (tw.useBrick) {
                brick.addBox(tw.x1, 0f, tw.z1, tw.x2, h, tw.z2, tw.r, tw.g, tw.b, MatId.MASONRY, uvScale = 0.4f)
            } else {
                plaster.addBox(tw.x1, 0f, tw.z1, tw.x2, h, tw.z2, tw.r, tw.g, tw.b, MatId.MASONRY, uvScale = 0.4f)
            }
            plaster.addBox(tw.x1 - 0.16f, h - 0.24f, tw.z1 - 0.16f, tw.x2 + 0.16f, h + 0.22f, tw.z2 + 0.16f, 0.86f, 0.84f, 0.80f, MatId.MASONRY)
            solid.addBox(midX - 1.2f, h + 0.22f, (tw.z1 + tw.z2) * 0.5f - 1.0f, midX + 1.2f, h + 1.05f, (tw.z1 + tw.z2) * 0.5f + 1.0f, 0.52f, 0.56f, 0.62f, MatId.STANDARD)
            solid.addBox(midX - 0.9f, 0f, tw.z2 - 0.04f, midX + 0.9f, 2.35f, tw.z2 + 0.08f, 0.24f, 0.34f, 0.46f, MatId.STANDARD)
            solid.addGableRoof(midX - 1.5f, 2.45f, tw.z2, midX + 1.5f, 2.85f, tw.z2 + 1.1f, 0.18f, 0.52f, 0.64f, MatId.STANDARD)
            val spanW = tw.x2 - tw.x1
            val cols = ((spanW - 1.6f) / 2.6f).toInt().coerceIn(2, 4)
            for (fl in 1 until tw.floors) {
                val wy = 1.15f + fl * 3.05f
                for (cIdx in 0 until cols) {
                    val wx = tw.x1 + (cIdx + 0.5f) * (spanW / cols)
                    solid.addBox(wx - 0.58f, wy + 0.10f, tw.z2 - 0.02f, wx + 0.58f, wy + 1.45f, tw.z2 + 0.06f, 1.0f, 0.93f, 0.68f, MatId.EMISSIVE)
                }
            }
        }

        // Waterfront Boardwalk Boutiques & Harbor Pavilions (-60..88)
        val kiosks = listOf(
            Triple(-56f, -47f, floatArrayOf(0.86f, 0.94f, 0.96f)),
            Triple(-26f, -18f, floatArrayOf(0.94f, 0.90f, 0.84f)),
            Triple(-13f, -4f, floatArrayOf(0.84f, 0.94f, 0.98f)),
            Triple(14f, 22f, floatArrayOf(1.0f, 0.90f, 0.84f)),
            Triple(23f, 32f, floatArrayOf(0.90f, 0.96f, 0.84f)),
            Triple(35f, 44f, floatArrayOf(0.88f, 0.94f, 1.00f)),
            Triple(60f, 69f, floatArrayOf(0.96f, 0.92f, 0.82f)),
            Triple(74f, 84f, floatArrayOf(0.86f, 0.92f, 1.00f))
        )
        for ((bx1, bx2, col) in kiosks) {
            val midX = (bx1 + bx2) * 0.5f
            plaster.addBox(bx1 - 0.08f, 0f, 10.82f, bx2 + 0.08f, 0.24f, 13.78f, 0.76f, 0.74f, 0.70f, MatId.MASONRY)
            brick.addBox(bx1, 0.24f, 10.9f, bx2, 3.5f, 13.7f, col[0], col[1], col[2], MatId.MASONRY, uvScale = 0.45f)
            brick.addGableRoof(bx1 - 0.25f, 3.5f, 10.7f, bx2 + 0.25f, 4.8f, 13.9f, 0.78f, 0.52f, 0.46f, MatId.MASONRY, uvScale = 0.4f)
            solid.addBox(bx1 + 1.15f, 1.18f, 10.80f, bx2 - 1.15f, 2.36f, 10.88f, 1.0f, 0.91f, 0.66f, MatId.EMISSIVE)
            solid.addGableRoof(bx1 + 0.7f, 2.55f, 10.0f, bx2 - 0.7f, 2.95f, 10.9f, 0.16f, 0.56f, 0.58f, MatId.STANDARD)
            solid.addBox(midX - 0.10f, 2.38f, 10.32f, midX + 0.10f, 2.56f, 10.52f, 1.0f, 0.92f, 0.68f, MatId.EMISSIVE)
        }

        // ============================================================
        // 7. MEGA METROPOLIS (600m x 340m, X: -275..325, Z: -265..14)
        // ============================================================
        // Single unified base terrain plane well below asphalt (maxY = -0.18 vs asphalt maxY = 0.00) -> ZERO grass bleed!
        grass.addBox(-295f, -0.40f, -280f, 345f, -0.18f, 14f, 0.86f * gR * fR, 0.93f * gG * fG, 0.82f * gB * fB, MatId.GRASS, uvScale = 0.10f)
        // Outer perimeter mountains strictly OUTSIDE the mega metropolis boundaries
        grass.addGableRoof(-310f, -0.2f, -310f, 360f, 22.0f, -268f, 0.72f * fR, 0.85f * fG, 0.68f * fB, MatId.GRASS, uvScale = 0.06f)
        grass.addGableRoof(-310f, -0.2f, -268f, -278f, 14.0f, 12f, 0.76f * fR, 0.88f * fG, 0.72f * fB, MatId.GRASS, uvScale = 0.08f)
        grass.addGableRoof(328f, -0.2f, -268f, 360f, 14.5f, 12f, 0.76f * fR, 0.88f * fG, 0.72f * fB, MatId.GRASS, uvScale = 0.08f)
        // Unified Panoramic South Ocean across the entire 640m coast
        water.addBox(-295f, -0.65f, 13.8f, 345f, -0.32f, 118f, 0.90f * gR, 0.98f * gG, 1f * gB, MatId.WATER, uvScale = 0.14f)

        // Extended Waterfront Sidewalks & South Coast Boulevard across X: -268..318
        tile.addBox(-268f, -0.10f, 2f, -65f, 0.07f, 5.2f, 0.96f * gR, 0.94f * gG, 0.90f * gB, MatId.TILE, uvScale = 0.4f)
        tile.addBox(95f, -0.10f, 2f, 318f, 0.07f, 5.2f, 0.96f * gR, 0.94f * gG, 0.90f * gB, MatId.TILE, uvScale = 0.4f)
        tile.addBox(-268f, -0.10f, 10.6f, -65f, 0.08f, 14.0f, 0.90f * gR, 0.88f * gG, 0.84f * gB, MatId.TILE, uvScale = 0.4f)
        tile.addBox(95f, -0.10f, 10.6f, 318f, 0.08f, 14.0f, 0.90f * gR, 0.88f * gG, 0.84f * gB, MatId.TILE, uvScale = 0.4f)
        asphalt.addBox(-268f, -0.14f, 5.2f, -65f, 0.0f, 10.6f, gR, gG, gB, MatId.MASONRY, uvScale = 0.35f)
        asphalt.addBox(95f, -0.14f, 5.2f, 318f, 0.0f, 10.6f, gR, gG, gB, MatId.MASONRY, uvScale = 0.35f)

        // 5 Additional Mega East-West Avenues across X: -268..318 (elevated at -0.14..0.0 -> zero grass!)
        val ewAvenues = listOf(
            -37.8f to -30.7f,
            -85.8f to -78.2f,
            -135.8f to -129.2f,
            -195.8f to -188.2f,
            -255.8f to -248.2f
        )
        for ((z1, z2) in ewAvenues) {
            asphalt.addBox(-268f, -0.14f, z1, 318f, 0.0f, z2, gR, gG, gB, MatId.MASONRY, uvScale = 0.32f)
            val midZ = (z1 + z2) * 0.5f
            for (sx in -262..310 step 10) {
                solid.addBox(sx.toFloat(), 0.004f, midZ - 0.14f, sx + 3.4f, 0.016f, midZ + 0.14f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
            }
        }
        for (sx in -264..-68 step 8) {
            solid.addBox(sx.toFloat(), 0.004f, 7.76f, sx + 2.8f, 0.016f, 8.04f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
        }
        for (sx in 98..312 step 8) {
            solid.addBox(sx.toFloat(), 0.004f, 7.76f, sx + 2.8f, 0.016f, 8.04f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
        }

        // 7 North-South Mega Boulevards spanning Z: -255.8..10.55
        val fullNsBoulevards = listOf(
            -206.0f to -199.0f,
            -94.8f to -88.2f,
            108.2f to 114.8f,
            184.2f to 191.2f,
            258.2f to 265.2f
        )
        for ((x1, x2) in fullNsBoulevards) {
            asphalt.addBox(x1, -0.14f, -255.8f, x2, 0.0f, 10.55f, gR, gG, gB, MatId.MASONRY, uvScale = 0.32f)
            val midX = (x1 + x2) * 0.5f
            for (sz in -250..4 step 10) {
                solid.addBox(midX - 0.14f, 0.004f, sz.toFloat(), midX + 0.14f, 0.016f, sz + 3.4f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
            }
        }
        // North continuations of Police Ave (-35.6..-30.6) and Dealership Ave (50.6..55.6) from Ring Road northwards
        asphalt.addBox(-35.6f, -0.14f, -255.8f, -30.6f, 0.0f, -24.5f, gR, gG, gB, MatId.MASONRY, uvScale = 0.32f)
        asphalt.addBox(50.6f, -0.14f, -255.8f, 55.6f, 0.0f, -24.5f, gR, gG, gB, MatId.MASONRY, uvScale = 0.32f)
        for (sz in -250..-28 step 10) {
            solid.addBox(-33.24f, 0.004f, sz.toFloat(), -32.96f, 0.016f, sz + 3.4f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
            solid.addBox(52.96f, 0.004f, sz.toFloat(), 53.24f, 0.016f, sz + 3.4f, 0.96f, 0.93f, 0.82f, MatId.STANDARD)
        }

        // District 1: TWIN-RUNWAY INTERNATIONAL AIRPORT & AIR CARGO COMPLEX (X: -262..-96, Z: -186..-38)
        asphalt.addBox(-196f, -0.13f, -64f, -96f, 0.0f, -50f, 0.78f, 0.80f, 0.84f, MatId.MASONRY, uvScale = 0.3f)
        asphalt.addBox(-260f, -0.13f, -124f, -208f, 0.0f, -104f, 0.78f, 0.80f, 0.84f, MatId.MASONRY, uvScale = 0.3f)
        for (rx in -192..-100 step 9) {
            solid.addBox(rx.toFloat(), 0.005f, -57.3f, rx + 4.8f, 0.020f, -56.7f, 1.0f, 0.98f, 0.92f, MatId.EMISSIVE)
            solid.addBox(rx.toFloat(), 0.01f, -63.6f, rx + 0.45f, 0.25f, -63.15f, 0.0f, 0.90f, 1.0f, MatId.EMISSIVE)
            solid.addBox(rx.toFloat(), 0.01f, -50.85f, rx + 0.45f, 0.25f, -50.4f, 0.0f, 0.90f, 1.0f, MatId.EMISSIVE)
        }
        // Main Passenger Terminal Building (-140..-102, Z: -76..-66) & Hangar 2 (-188..-152, Z: -76..-65)
        plaster.addBox(-140f, 0f, -76f, -102f, 7.2f, -66f, 0.92f, 0.95f, 0.98f, MatId.MASONRY, uvScale = 0.35f)
        solid.addBox(-140.4f, 7.2f, -76.4f, -101.6f, 7.9f, -65.2f, 0.14f, 0.48f, 0.68f, MatId.STANDARD)
        solid.addBox(-136f, 1.4f, -66.1f, -106f, 5.4f, -65.9f, 0.45f, 0.86f, 0.98f, MatId.EMISSIVE)
        plaster.addBox(-188f, 0f, -76f, -152f, 8.0f, -65f, 0.80f, 0.85f, 0.90f, MatId.MASONRY)
        solid.addBox(-188.4f, 8.0f, -76.4f, -151.6f, 8.8f, -64.6f, 0.90f, 0.48f, 0.16f, MatId.STANDARD)
        // Tall Air Traffic Control Tower (-140..-128, Z: -50..-40)
        plaster.addBox(-136.5f, 0f, -47.5f, -131.5f, 13.5f, -42.5f, 0.90f, 0.93f, 0.96f, MatId.MASONRY)
        solid.addBox(-138.2f, 13.5f, -49.2f, -129.8f, 16.0f, -40.8f, 0.16f, 0.26f, 0.34f, MatId.STANDARD)
        solid.addBox(-138.3f, 14.0f, -49.3f, -129.7f, 15.3f, -40.7f, 0.25f, 0.92f, 0.98f, MatId.EMISSIVE)

        // District 2: CENTRAL BOTANICAL PARK & SCENIC LAKE (X: -29..48, Z: -74..-42)
        tile.addBox(-29f, -0.10f, -74f, 48f, 0.04f, -42f, 0.90f * gR, 0.94f * gG, 0.88f * gB, MatId.TILE, uvScale = 0.25f)
        brick.addBox(-3.5f, -0.06f, -66.5f, 25.5f, 0.18f, -47.5f, 0.82f, 0.80f, 0.76f, MatId.MASONRY)
        water.addBox(-2f, -0.02f, -65f, 24f, 0.20f, -49f, 0.36f, 0.86f, 0.94f, MatId.WATER, uvScale = 0.25f)
        for ((px, pz) in listOf(-25f to -45f, -20f to -68f, -8f to -44f, 30f to -45f, 38f to -66f, 44f to -48f)) {
            wood.addBox(px - 0.24f, 0f, pz - 0.24f, px + 0.24f, 2.8f, pz + 0.24f, 0.65f, 0.45f, 0.30f, MatId.WOOD)
            grass.addBox(px - 1.7f, 2.6f, pz - 1.7f, px + 1.7f, 4.8f, pz + 1.7f, 0.30f * fR, 0.74f * fG, 0.32f * fB, MatId.GRASS)
            grass.addBox(px - 1.1f, 4.6f, pz - 1.1f, px + 1.1f, 6.0f, pz + 1.1f, 0.38f * fR, 0.82f * fG, 0.38f * fB, MatId.GRASS)
        }

        // District 3: NORTH VILLAS & SUBURBS (Z: -125..-92) + WEST SUBURB VILLAS (-190..-104, Z: -125..-92)
        val villaSpecs = listOf(
            listOf(-26f, -120f, -14f, -102f, 0.96f, 0.90f, 0.84f),
            listOf(-6f, -122f, 6f, -108f, 0.92f, 0.96f, 0.90f),
            listOf(24f, -120f, 40f, -100f, 0.98f, 0.86f, 0.80f),
            listOf(60f, -122f, 80f, -102f, 0.88f, 0.94f, 0.98f),
            listOf(86f, -120f, 102f, -98f, 0.95f, 0.92f, 0.82f),
            listOf(-186f, -120f, -166f, -102f, 0.94f, 0.90f, 0.86f),
            listOf(-150f, -122f, -130f, -102f, 0.90f, 0.96f, 0.92f),
            listOf(-118f, -120f, -102f, -100f, 0.96f, 0.88f, 0.82f)
        )
        for (v in villaSpecs) {
            val vx1 = v[0]; val vz1 = v[1]; val vx2 = v[2]; val vz2 = v[3]
            plaster.addBox(vx1, 0f, vz1, vx2, 5.6f, vz2, v[4], v[5], v[6], MatId.MASONRY, uvScale = 0.4f)
            brick.addGableRoof(vx1 - 0.5f, 5.6f, vz1 - 0.5f, vx2 + 0.5f, 8.1f, vz2 + 0.5f, 0.78f, 0.42f, 0.34f, MatId.MASONRY)
            val mx = (vx1 + vx2) * 0.5f
            solid.addBox(mx - 1.1f, 0f, vz2 - 0.08f, mx + 1.1f, 2.5f, vz2 + 0.10f, 0.45f, 0.30f, 0.22f, MatId.WOOD)
            solid.addBox(vx1 + 1.5f, 3.1f, vz2 - 0.04f, vx2 - 1.5f, 4.6f, vz2 + 0.08f, 1.0f, 0.93f, 0.70f, MatId.EMISSIVE)
        }

        // District 4: LOGISTICS CARGO HUB (X: 56..106, Z: -76..-40) & INDUSTRIAL EAST PORT HUB (X: 196..254, Z: -74..-42)
        asphalt.addBox(56f, -0.12f, -76f, 106f, 0.0f, -40f, 0.88f * gR, 0.90f * gG, 0.92f * gB, MatId.MASONRY)
        plaster.addBox(60f, 0f, -74f, 72f, 6.2f, -59f, 0.82f, 0.86f, 0.90f, MatId.MASONRY)
        solid.addBox(59.6f, 6.2f, -74.4f, 72.4f, 6.8f, -58.6f, 0.16f, 0.52f, 0.62f, MatId.STANDARD)
        plaster.addBox(88f, 0f, -74f, 104f, 7.0f, -44f, 0.86f, 0.84f, 0.80f, MatId.MASONRY)
        solid.addBox(87.6f, 7.0f, -74.4f, 104.4f, 7.6f, -43.6f, 0.90f, 0.44f, 0.14f, MatId.STANDARD)
        solid.addBox(74f, 0f, -72f, 80f, 2.2f, -68f, 0.0f, 0.54f, 0.60f, MatId.STANDARD)
        solid.addBox(81f, 0f, -72f, 86f, 2.2f, -68f, 0.85f, 0.32f, 0.18f, MatId.STANDARD)

        // District 5: DOWNTOWN FINANCIAL SKYSCRAPER METROPOLIS (X: 118..312, Z: -244..-6)
        val skyScrapers = listOf(
            listOf(118f, -26f, 134f, -8f, 24f, 0.72f, 0.86f, 0.94f),
            listOf(142f, -26f, 160f, -6f, 34f, 0.84f, 0.88f, 0.95f),
            listOf(120f, -72f, 136f, -52f, 28f, 0.90f, 0.86f, 0.82f),
            listOf(144f, -72f, 164f, -44f, 44f, 0.76f, 0.84f, 0.94f),
            listOf(120f, -124f, 140f, -100f, 38f, 0.80f, 0.86f, 0.92f),
            listOf(150f, -124f, 174f, -96f, 50f, 0.70f, 0.82f, 0.96f),
            listOf(196f, -26f, 218f, -6f, 32f, 0.86f, 0.84f, 0.90f),
            listOf(228f, -26f, 250f, -6f, 42f, 0.74f, 0.88f, 0.96f),
            listOf(198f, -74f, 222f, -46f, 48f, 0.82f, 0.86f, 0.94f),
            listOf(230f, -74f, 252f, -46f, 36f, 0.90f, 0.84f, 0.78f),
            listOf(198f, -178f, 224f, -146f, 46f, 0.72f, 0.82f, 0.95f),
            listOf(272f, -26f, 298f, -6f, 26f, 0.88f, 0.88f, 0.84f),
            listOf(272f, -74f, 300f, -46f, 30f, 0.78f, 0.86f, 0.92f)
        )
        for (sk in skyScrapers) {
            val sx1 = sk[0]; val sz1 = sk[1]; val sx2 = sk[2]; val sz2 = sk[3]; val sh = sk[4]
            plaster.addBox(sx1, 0f, sz1, sx2, sh, sz2, sk[5], sk[6], sk[7], MatId.TILE, uvScale = 0.3f)
            solid.addBox(sx1 - 0.25f, sh - 0.5f, sz1 - 0.25f, sx2 + 0.25f, sh + 0.45f, sz2 + 0.25f, 0.18f, 0.24f, 0.34f, MatId.STANDARD)
            // Compact vertical luminous strips (half the vertex cost, bold mega-city skyline look!)
            var fy = 4.2f
            while (fy < sh - 2.0f) {
                solid.addBox(sx1 - 0.06f, fy, sz1 + 1.2f, sx2 + 0.06f, fy + 1.15f, sz2 - 1.2f, 0.62f, 0.90f, 1.0f, MatId.EMISSIVE)
                fy += 6.2f
            }
        }

        // District 6: METRO SPORTS STADIUM & UNIVERSITY MEDICAL COMPLEX (X: -194..-38, Z: -242..-142)
        // Metro Stadium (-192..-112, Z: -242..-202)
        brick.addBox(-192f, 0f, -242f, -112f, 9.5f, -234f, 0.84f, 0.86f, 0.90f, MatId.MASONRY)
        brick.addBox(-192f, 0f, -210f, -112f, 9.5f, -202f, 0.84f, 0.86f, 0.90f, MatId.MASONRY)
        brick.addBox(-192f, 0f, -234f, -184f, 9.5f, -210f, 0.84f, 0.86f, 0.90f, MatId.MASONRY)
        brick.addBox(-120f, 0f, -234f, -112f, 9.5f, -210f, 0.84f, 0.86f, 0.90f, MatId.MASONRY)
        grass.addBox(-183f, -0.05f, -233f, -121f, 0.05f, -211f, 0.22f * fR, 0.72f * fG, 0.28f * fB, MatId.GRASS)
        for ((fx, fz) in listOf(-190f to -240f, -114f to -240f, -190f to -204f, -114f to -204f)) {
            solid.addBox(fx - 0.6f, 9.5f, fz - 0.6f, fx + 0.6f, 17.5f, fz + 0.6f, 0.26f, 0.30f, 0.36f, MatId.STANDARD)
            solid.addBox(fx - 1.8f, 16.8f, fz - 1.0f, fx + 1.8f, 18.2f, fz + 1.0f, 1.0f, 0.98f, 0.86f, MatId.EMISSIVE)
        }
        // University & Hospital Complex (-82..-40, Z: -180..-144)
        plaster.addBox(-82f, 0f, -180f, -42f, 11.0f, -150f, 0.94f, 0.97f, 0.99f, MatId.MASONRY, uvScale = 0.35f)
        solid.addBox(-66f, 11.0f, -152f, -58f, 13.6f, -149.4f, 0.92f, 0.24f, 0.24f, MatId.EMISSIVE)
        // North Grand Residential Towers (X: -26..96, Z: -242..-202)
        for ((ax1, az1, ax2, az2, ah) in listOf(
            listOf(-26f, -240f, -4f, -212f, 18f),
            listOf(12f, -240f, 36f, -212f, 22f),
            listOf(62f, -240f, 92f, -210f, 20f),
            listOf(-256f, -76f, -216f, -46f, 14f),
            listOf(-256f, -28f, -214f, -6f, 16f)
        )) {
            plaster.addBox(ax1, 0f, az1, ax2, ah, az2, 0.88f, 0.86f, 0.82f, MatId.MASONRY, uvScale = 0.35f)
            solid.addBox(ax1 - 0.2f, ah - 0.4f, az1 - 0.2f, ax2 + 0.2f, ah + 0.4f, az2 + 0.2f, 0.22f, 0.36f, 0.50f, MatId.STANDARD)
            solid.addBox(ax1 + 2f, ah * 0.45f, az2 - 0.04f, ax2 - 2f, ah * 0.65f, az2 + 0.08f, 1.0f, 0.94f, 0.72f, MatId.EMISSIVE)
        }

        // ============================================================
        // 8. DENSE URBAN INFILL, PAVED CITY PLAZAS & BOULEVARD TREES/LAMPS
        // ============================================================
        // Paved urban district plazas & sidewalks (sits at -0.16..-0.05 above grass -0.18 and below asphalt 0.00)
        tile.addBox(114f, -0.16f, -249f, 317f, -0.05f, 2.0f, 0.88f * gR, 0.89f * gG, 0.90f * gB, MatId.TILE, uvScale = 0.30f)
        tile.addBox(-88f, -0.16f, -249f, 108f, -0.05f, -135f, 0.90f * gR, 0.89f * gG, 0.86f * gB, MatId.TILE, uvScale = 0.30f)
        tile.addBox(-88f, -0.16f, -129f, -35f, -0.05f, -37f, 0.90f * gR, 0.89f * gG, 0.86f * gB, MatId.TILE, uvScale = 0.32f)
        tile.addBox(-267f, -0.16f, -31f, -64f, -0.05f, 2.0f, 0.91f * gR, 0.90f * gG, 0.86f * gB, MatId.TILE, uvScale = 0.32f)
        tile.addBox(-267f, -0.16f, -189f, -95f, -0.05f, -135f, 0.88f * gR, 0.89f * gG, 0.90f * gB, MatId.TILE, uvScale = 0.30f)
        tile.addBox(-267f, -0.16f, -249f, -206f, -0.05f, -195f, 0.88f * gR, 0.89f * gG, 0.90f * gB, MatId.TILE, uvScale = 0.30f)
        tile.addBox(95f, -0.16f, -31f, 108f, -0.05f, 2.0f, 0.91f * gR, 0.90f * gG, 0.86f * gB, MatId.TILE, uvScale = 0.35f)
        // Neighborhood sidewalk strip fronting North Villas / Suburbs (Z: -100..-85)
        tile.addBox(-199f, -0.16f, -99f, 108f, -0.05f, -85.8f, 0.92f * gR, 0.90f * gG, 0.86f * gB, MatId.TILE, uvScale = 0.35f)

        // Render every dense urban block (pre-baked into 72m spatial VBO chunks -> zero per-frame draw cost)
        for ((idx, ub) in DENSE_URBAN_BLOCKS.withIndex()) {
            val h = ub.height
            val cx = (ub.x1 + ub.x2) * 0.5f
            val cz = (ub.z1 + ub.z2) * 0.5f
            val spanX = ub.x2 - ub.x1
            if (ub.isSkyscraper) {
                plaster.addBox(ub.x1, 0f, ub.z1, ub.x2, h, ub.z2, ub.r, ub.g, ub.b, MatId.TILE, uvScale = 0.32f)
                solid.addBox(ub.x1 - 0.28f, h - 0.5f, ub.z1 - 0.28f, ub.x2 + 0.28f, h + 0.45f, ub.z2 + 0.28f, 0.16f, 0.22f, 0.30f, MatId.STANDARD)
                solid.addBox(cx - 2.2f, h + 0.45f, cz - 2.0f, cx + 2.2f, h + 2.4f, cz + 2.0f, 0.24f, 0.30f, 0.38f, MatId.STANDARD)
                var fy = 4.4f
                while (fy < h - 2.2f) {
                    solid.addBox(ub.x1 - 0.06f, fy, ub.z1 + 1.2f, ub.x2 + 0.06f, fy + 1.15f, ub.z2 - 1.2f, 0.65f, 0.92f, 1.0f, MatId.EMISSIVE)
                    fy += 6.0f
                }
            } else {
                if (ub.useBrick) {
                    brick.addBox(ub.x1, 0f, ub.z1, ub.x2, h, ub.z2, ub.r, ub.g, ub.b, MatId.MASONRY, uvScale = 0.38f)
                } else {
                    plaster.addBox(ub.x1, 0f, ub.z1, ub.x2, h, ub.z2, ub.r, ub.g, ub.b, MatId.MASONRY, uvScale = 0.38f)
                }
                plaster.addBox(ub.x1 - 0.22f, h - 0.32f, ub.z1 - 0.22f, ub.x2 + 0.22f, h + 0.24f, ub.z2 + 0.22f, 0.84f, 0.82f, 0.78f, MatId.MASONRY)
                solid.addBox(cx - 1.4f, h + 0.24f, cz - 1.2f, cx + 1.4f, h + 1.1f, cz + 1.2f, 0.42f, 0.46f, 0.52f, MatId.STANDARD)
                var fy = 3.6f
                while (fy < h - 1.6f) {
                    solid.addBox(ub.x1 + 1.4f, fy, ub.z2 - 0.04f, ub.x2 - 1.4f, fy + 1.15f, ub.z2 + 0.07f, 1.0f, 0.93f, 0.70f, MatId.EMISSIVE)
                    solid.addBox(ub.x1 + 1.4f, fy, ub.z1 - 0.07f, ub.x2 - 1.4f, fy + 1.15f, ub.z1 + 0.04f, 1.0f, 0.93f, 0.70f, MatId.EMISSIVE)
                    fy += 3.2f
                }
            }
            if (ub.hasStorefront && spanX >= 6.5f) {
                val awR = if (idx % 3 == 0) 0.14f else if (idx % 3 == 1) 0.86f else 0.24f
                val awG = if (idx % 3 == 0) 0.56f else if (idx % 3 == 1) 0.36f else 0.52f
                val awB = if (idx % 3 == 0) 0.58f else if (idx % 3 == 1) 0.22f else 0.72f
                solid.addBox(ub.x1 + 1.2f, 0.2f, ub.z2 - 0.04f, ub.x2 - 1.2f, 2.55f, ub.z2 + 0.08f, 1.0f, 0.90f, 0.64f, MatId.EMISSIVE)
                solid.addGableRoof(ub.x1 + 0.9f, 2.65f, ub.z2, ub.x2 - 0.9f, 3.15f, ub.z2 + 1.15f, awR, awG, awB, MatId.STANDARD)
            }
        }

        // Boulevard Street Trees & Warm Streetlamps along major avenues (zero runtime CPU cost!)
        fun addStreetTree(tx: Float, tz: Float) {
            wood.addBox(tx - 0.18f, 0f, tz - 0.18f, tx + 0.18f, 2.2f, tz + 0.18f, 0.56f, 0.38f, 0.24f, MatId.WOOD)
            grass.addBox(tx - 1.15f, 2.0f, tz - 1.15f, tx + 1.15f, 3.8f, tz + 1.15f, 0.28f * fR, 0.68f * fG, 0.30f * fB, MatId.GRASS)
        }
        fun addStreetLamp(lx: Float, lz: Float) {
            solid.addBox(lx - 0.08f, 0f, lz - 0.08f, lx + 0.08f, 3.8f, lz + 0.08f, 0.20f, 0.24f, 0.28f, MatId.STANDARD)
            solid.addBox(lx - 0.22f, 3.75f, lz - 0.22f, lx + 0.22f, 4.02f, lz + 0.22f, 1.0f, 0.92f, 0.66f, MatId.EMISSIVE)
        }
        for (bx in -250..300 step 28) {
            // South Waterfront Promenade lamps & trees (skip shop/sandbox/vet/police doors -50..70)
            if (bx < -52 || bx > 72) {
                addStreetLamp(bx.toFloat(), 4.8f)
                addStreetTree(bx + 12f, 3.4f)
            }
            // Avenue 1 & Avenue 2 boulevard lamps + trees
            addStreetLamp(bx.toFloat(), -30.2f)
            addStreetTree(bx + 14f, -38.6f)
            addStreetLamp(bx.toFloat(), -77.7f)
            addStreetTree(bx + 14f, -86.6f)
            if (bx % 56 == 0) {
                addStreetLamp(bx.toFloat(), -128.7f)
                addStreetLamp(bx.toFloat(), -187.7f)
            }
        }
        // Downtown N-S Boulevard streetlamps
        for (bz in -240..-12 step 32) {
            addStreetLamp(107.6f, bz.toFloat())
            addStreetLamp(183.6f, bz.toFloat())
            addStreetLamp(257.6f, bz.toFloat())
        }
        // Central Park benches & extra garden trees
        for ((bx, bz) in listOf(-12f to -45f, 6f to -45f, 22f to -45f, -14f to -69f, 14f to -69f, 34f to -54f)) {
            wood.addBox(bx - 0.9f, 0.42f, bz - 0.35f, bx + 0.9f, 0.54f, bz + 0.35f, 0.72f, 0.48f, 0.28f, MatId.WOOD)
            solid.addBox(bx - 0.85f, 0f, bz - 0.30f, bx - 0.72f, 0.42f, bz + 0.30f, 0.20f, 0.24f, 0.28f, MatId.STANDARD)
            solid.addBox(bx + 0.72f, 0f, bz - 0.30f, bx + 0.85f, 0.42f, bz + 0.30f, 0.20f, 0.24f, 0.28f, MatId.STANDARD)
        }

        // Convert every populated spatial grid cell into its own cullable StaticWorldChunk
        val chunks = ArrayList<StaticWorldChunk>(buckets.size)
        for (bucket in buckets.values) {
            val slotMeshes = LinkedHashMap<TexSlot, PrimitiveMesh>(bucket.map.size)
            for ((slot, acc) in bucket.map) {
                if (acc.vertexCount() > 0) {
                    slotMeshes[slot] = acc.toPrimitiveMesh()
                }
            }
            if (slotMeshes.isNotEmpty()) {
                chunks.add(StaticWorldChunk(bucket.cx, bucket.cz, bucket.radius, slotMeshes))
            }
        }
        return chunks
    }

    fun buildStaticGlassBuffer(): PrimitiveMesh {
        val acc = MeshAccumulator(8000)
        // Ground Floor Windows
        acc.addBox(-8.4f, 1.06f, 1.98f, -1.6f, 2.75f, 2.04f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        acc.addBox(0.35f, 0.95f, 1.98f, 4.15f, 2.95f, 2.04f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        acc.addBox(8.85f, 0.95f, 1.98f, 13.65f, 2.95f, 2.04f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        // Veteriner Kliniği Front Windows
        acc.addBox(35.85f, 1.05f, 1.98f, 38.05f, 2.78f, 2.04f, 0.72f, 0.94f, 0.98f, MatId.GLASS)
        acc.addBox(42.95f, 1.05f, 1.98f, 45.15f, 2.78f, 2.04f, 0.72f, 0.94f, 0.98f, MatId.GLASS)
        // Polis Karakolu Front Windows
        acc.addBox(-47.15f, 1.05f, 1.98f, -44.35f, 2.80f, 2.04f, 0.72f, 0.90f, 0.98f, MatId.GLASS)
        acc.addBox(-39.65f, 1.05f, 1.98f, -37.35f, 2.80f, 2.04f, 0.72f, 0.90f, 0.98f, MatId.GLASS)
        // Oto & Motor Galerisi Showroom Glass Windows
        acc.addBox(57.15f, 0.78f, 1.98f, 59.85f, 2.92f, 2.04f, 0.74f, 0.94f, 0.99f, MatId.GLASS)
        acc.addBox(65.15f, 0.78f, 1.98f, 67.85f, 2.92f, 2.04f, 0.74f, 0.94f, 0.99f, MatId.GLASS)
        // 2nd Floor Panoramic North/East/South Windows
        acc.addBox(-7.5f, 5.05f, -10.16f, -2.5f, 6.95f, -10.10f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        acc.addBox(4.0f, 5.05f, -10.16f, 10.0f, 6.95f, -10.10f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        acc.addBox(13.96f, 5.05f, -7.0f, 14.04f, 6.95f, -1.5f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        acc.addBox(-8.2f, 5.02f, 1.98f, -1.8f, 7.02f, 2.04f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        acc.addBox(8.6f, 5.02f, 1.98f, 12.8f, 7.02f, 2.04f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        // 2nd Floor Open-Air Balcony Terrace Glass Railings
        acc.addBox(-1.95f, 4.14f, 4.46f, 11.95f, 5.08f, 4.52f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        acc.addBox(-1.96f, 4.14f, 2.0f, -1.90f, 5.08f, 4.50f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        acc.addBox(11.90f, 4.14f, 2.0f, 11.96f, 5.08f, 4.50f, 0.72f, 0.92f, 0.98f, MatId.GLASS)
        return acc.toPrimitiveMesh()
    }

    /**
     * Pre-bakes all corner pillars, vertical wire bars, horizontal stabilization rings,
     * 4 diagonal dome ribs, and finial ring for a cage/aviary into ONE VBO draw call!
     */
    fun buildCageWireframe(isAviary: Boolean): PrimitiveMesh {
        val w = if (isAviary) 2.25f else 1.08f
        val h = if (isAviary) 2.25f else 1.18f
        val r = w * 0.46f
        val steps = if (isAviary) 3 else 2
        val acc = MeshAccumulator(6400)
        val signPair = floatArrayOf(-1f, 1f)
        val ringHeights = floatArrayOf(0.32f, 0.66f)

        // Corner pillars
        for (sx in signPair) {
            for (sz in signPair) {
                addWireCylinder(acc, sx * r, h * 0.5f, sz * r, 0.048f, h, 0.048f, slices = 8)
            }
        }
        // Vertical bars
        for (s in -steps + 1 until steps) {
            val offset = (s.toFloat() / steps) * r
            addWireCylinder(acc, offset, h * 0.5f, r, 0.017f, h, 0.017f, slices = 6)
            addWireCylinder(acc, offset, h * 0.5f, -r, 0.017f, h, 0.017f, slices = 6)
            addWireCylinder(acc, r, h * 0.5f, offset, 0.017f, h, 0.017f, slices = 6)
            addWireCylinder(acc, -r, h * 0.5f, offset, 0.017f, h, 0.017f, slices = 6)
        }
        // Horizontal stabilization rings
        for (hy in ringHeights) {
            addWireCylinder(acc, 0f, h * hy, r, 0.018f, w * 0.92f, 0.018f, rzDeg = 90f, slices = 6)
            addWireCylinder(acc, 0f, h * hy, -r, 0.018f, w * 0.92f, 0.018f, rzDeg = 90f, slices = 6)
            addWireCylinder(acc, r, h * hy, 0f, 0.018f, w * 0.92f, 0.018f, rxDeg = 90f, slices = 6)
            addWireCylinder(acc, -r, h * hy, 0f, 0.018f, w * 0.92f, 0.018f, rxDeg = 90f, slices = 6)
        }
        // 4 open wire dome ribs rising from corners to finial ring
        val domeLen = kotlin.math.sqrt((r * r * 2f) + 0.022f)
        for (sx in signPair) {
            for (sz in signPair) {
                val dx = sx * r
                val dz = sz * r
                val ribYaw = Math.toDegrees(kotlin.math.atan2(-dx.toDouble(), -dz.toDouble())).toFloat()
                addWireCylinder(acc, dx * 0.5f, h + 0.07f, dz * 0.5f, 0.024f, domeLen, 0.024f, rxDeg = 76f, ryDeg = ribYaw, slices = 6)
            }
        }
        // Finial ring
        addWireCylinder(acc, 0f, h + 0.14f, 0f, w * 0.22f, 0.06f, w * 0.22f, slices = 10)
        return acc.toPrimitiveMesh()
    }

    private fun addWireCylinder(
        acc: MeshAccumulator,
        cx: Float,
        cy: Float,
        cz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rxDeg: Float = 0f,
        ryDeg: Float = 0f,
        rzDeg: Float = 0f,
        slices: Int = 6
    ) {
        val m = FloatArray(16)
        android.opengl.Matrix.setIdentityM(m, 0)
        android.opengl.Matrix.translateM(m, 0, cx, cy, cz)
        if (ryDeg != 0f) android.opengl.Matrix.rotateM(m, 0, ryDeg, 0f, 1f, 0f)
        if (rxDeg != 0f) android.opengl.Matrix.rotateM(m, 0, rxDeg, 1f, 0f, 0f)
        if (rzDeg != 0f) android.opengl.Matrix.rotateM(m, 0, rzDeg, 0f, 0f, 1f)
        android.opengl.Matrix.scaleM(m, 0, sx, sy, sz)

        val invSx = if (sx != 0f) 1f / sx else 1f
        val invSy = if (sy != 0f) 1f / sy else 1f
        val invSz = if (sz != 0f) 1f / sz else 1f
        fun tx(x: Float, y: Float, z: Float): Float = m[0] * x + m[4] * y + m[8] * z + m[12]
        fun ty(x: Float, y: Float, z: Float): Float = m[1] * x + m[5] * y + m[9] * z + m[13]
        fun tz(x: Float, y: Float, z: Float): Float = m[2] * x + m[6] * y + m[10] * z + m[14]
        fun nx(x: Float, y: Float, z: Float): Float = m[0] * invSx * x + m[4] * invSy * y + m[8] * invSz * z
        fun ny(x: Float, y: Float, z: Float): Float = m[1] * invSx * x + m[5] * invSy * y + m[9] * invSz * z
        fun nz(x: Float, y: Float, z: Float): Float = m[2] * invSx * x + m[6] * invSy * y + m[10] * invSz * z

        for (j in 0 until slices) {
            val lon0 = 2.0 * PI * j / slices
            val lon1 = 2.0 * PI * (j + 1) / slices
            val c0 = cos(lon0).toFloat()
            val s0 = sin(lon0).toFloat()
            val c1 = cos(lon1).toFloat()
            val s1 = sin(lon1).toFloat()
            val x0 = 0.5f * c0; val z0 = 0.5f * s0
            val x1 = 0.5f * c1; val z1 = 0.5f * s1

            val n0x = nx(c0, 0f, s0); val n0y = ny(c0, 0f, s0); val n0z = nz(c0, 0f, s0)
            val n1x = nx(c1, 0f, s1); val n1y = ny(c1, 0f, s1); val n1z = nz(c1, 0f, s1)

            val ax = tx(x0, -0.5f, z0); val ay = ty(x0, -0.5f, z0); val az = tz(x0, -0.5f, z0)
            val bx = tx(x0, 0.5f, z0); val by = ty(x0, 0.5f, z0); val bz = tz(x0, 0.5f, z0)
            val cxp = tx(x1, 0.5f, z1); val cyp = ty(x1, 0.5f, z1); val czp = tz(x1, 0.5f, z1)
            val dx = tx(x1, -0.5f, z1); val dy = ty(x1, -0.5f, z1); val dz = tz(x1, -0.5f, z1)

            acc.addTriFull(ax, ay, az, n0x, n0y, n0z, 0f, 1f, bx, by, bz, n0x, n0y, n0z, 0f, 0f, cxp, cyp, czp, n1x, n1y, n1z, 1f, 0f, 1f, 1f, 1f, 0f)
            acc.addTriFull(ax, ay, az, n0x, n0y, n0z, 0f, 1f, cxp, cyp, czp, n1x, n1y, n1z, 1f, 0f, dx, dy, dz, n1x, n1y, n1z, 1f, 1f, 1f, 1f, 1f, 0f)
        }
    }
}
