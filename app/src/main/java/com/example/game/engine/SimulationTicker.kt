package com.example.game.engine

import androidx.compose.ui.graphics.Color
import com.example.game.data.CreatureEntity
import com.example.game.data.EggFryEntity
import com.example.game.data.HabitatEntity
import com.example.game.data.PlayerStateEntity
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.CreatureKind
import com.example.game.model.DiseaseType
import com.example.game.model.FishTemperament
import com.example.game.model.GeneticsEngine
import com.example.game.model.Sex
import com.example.game.model.SpeciesCatalog
import com.example.game.model.TurkeyClock
import com.example.game.model.WorldActivitiesCatalog
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

data class Particle(
    @Volatile var active: Boolean = false,
    var worldX: Float = 0f,
    var worldY: Float = 0f,
    var worldZ: Float = 0f,
    var velX: Float = 0f,
    var velY: Float = 0f,
    var velZ: Float = 0f,
    var life: Float = 0f,
    var maxLife: Float = 1f,
    var color: Color = Color.White,
    var size: Float = 0.08f,
    var kind: Int = 0 // 0=sparkle, 1=heart, 2=bubble, 3=seed, 4=gold
)

class ParticlePool(val capacity: Int = 160) {
    val items = Array(capacity) { Particle() }
    private var cursor = 0

    fun spawn(
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        color: Color,
        size: Float = 0.08f,
        life: Float = 1.0f,
        kind: Int = 0,
        z: Float = 0f,
        vz: Float = 0f
    ) {
        val p = items[cursor]
        cursor = (cursor + 1) % capacity
        p.active = true
        p.worldX = x
        p.worldY = y
        p.worldZ = z
        p.velX = vx
        p.velY = vy
        p.velZ = vz
        p.color = color
        p.size = size
        p.life = life
        p.maxLife = life
        p.kind = kind
    }

    fun spawnBurst3D(
        x: Float,
        y: Float,
        z: Float,
        count: Int,
        color: Color,
        kind: Int = 0,
        size: Float = 0.08f
    ) {
        for (i in 0 until count) {
            val angle = Random.nextFloat() * 6.28318f
            val horiz = 0.25f + Random.nextFloat() * 0.55f
            spawn(
                x = x + (Random.nextFloat() - 0.5f) * 0.35f,
                y = y + Random.nextFloat() * 0.22f,
                z = z + (Random.nextFloat() - 0.5f) * 0.35f,
                vx = kotlin.math.cos(angle) * horiz,
                vy = 0.65f + Random.nextFloat() * 0.75f,
                vz = kotlin.math.sin(angle) * horiz,
                color = color,
                size = size,
                life = 0.75f + Random.nextFloat() * 0.55f,
                kind = kind
            )
        }
    }

    fun step(dt: Float) {
        for (i in items.indices) {
            val p = items[i]
            if (!p.active) continue
            p.worldX += p.velX * dt
            p.worldY += p.velY * dt
            p.worldZ += p.velZ * dt
            p.velY -= 0.45f * dt
            p.life -= dt
            if (p.life <= 0f) {
                p.active = false
            }
        }
    }
}

object SimulationTicker {

    private data class PlantAggregate(
        val nitrateAbsorb: Float,
        val plantO2: Float,
        val hasFloating: Boolean
    )

    private val plantStatsCache = HashMap<String, PlantAggregate>(32)
    private val chainIncomeCache = HashMap<String, Pair<Int, Float>>(16)
    private val WEATHER_POOL = listOf("SUNNY", "SUNNY", "BREEZY", "RAINY")

    fun computeDailyTax(dayCount: Int, habitatCount: Int, creatureCount: Int): Int {
        if (dayCount <= 1 || (creatureCount == 0 && habitatCount <= 2)) return 0
        return (18 + habitatCount * 7 + creatureCount * 4).coerceIn(22, 190)
    }

    fun computeTaxFine(taxDue: Int, overdueDays: Int): Int {
        if (taxDue <= 0) return 0
        val rate = 0.28f + (overdueDays - 1).coerceAtLeast(0) * 0.12f
        return (taxDue * rate).roundToInt().coerceIn(35, 240)
    }

    fun stepMotion60Hz(
        creatures: List<CreatureEntity>,
        habitatsById: Map<Long, HabitatEntity>,
        isNight: Boolean,
        dt: Float
    ): List<CreatureEntity> {
        if (creatures.isEmpty()) return creatures
        val out = ArrayList<CreatureEntity>(creatures.size)
        for (idx in creatures.indices) {
            val c = creatures[idx]
            val hab = habitatsById[c.habitatId]
            val covered = hab?.isCovered == true
            if (c.kind == CreatureKind.BIRD) {
                if (covered || (isNight && !c.isFreeFlying)) {
                    val targetX = 0.34f + (idx % 3) * 0.16f
                    out.add(
                        c.copy(
                            posX = c.posX + (targetX - c.posX) * 0.05f,
                            posY = c.posY + (0.44f - c.posY) * 0.05f,
                            velX = if (abs(c.velX) < 0.005f) 0.005f else c.velX * 0.92f,
                            velY = 0f
                        )
                    )
                } else if (c.isFreeFlying) {
                    var vx = c.velX
                    var vy = c.velY
                    if (hypotVelocity(vx, vy) < 0.08f) {
                        vx = if (idx % 2 == 0) 0.24f else -0.24f
                        vy = 0.10f
                    }
                    var nx = c.posX + vx * dt * 1.35f
                    var ny = c.posY + vy * dt * 1.15f
                    if (nx < 0.14f) { nx = 0.14f; vx = abs(vx) }
                    if (nx > 0.86f) { nx = 0.86f; vx = -abs(vx) }
                    if (ny < 0.24f) { ny = 0.24f; vy = abs(vy) }
                    if (ny > 0.82f) { ny = 0.82f; vy = -abs(vy) }
                    out.add(c.copy(posX = nx, posY = ny, velX = vx, velY = vy))
                } else {
                    var vx = c.velX
                    val vy = c.velY
                    if (abs(vx) < 0.02f) vx = if (idx % 2 == 0) 0.06f else -0.06f
                    if (Random.nextFloat() < 0.004f) {
                        vx = -vx
                    }
                    var nx = c.posX + vx * dt * 0.65f
                    if (nx < 0.18f) { nx = 0.18f; vx = abs(vx) }
                    if (nx > 0.82f) { nx = 0.82f; vx = -abs(vx) }
                    val perchY = 0.44f + ((idx % 2) - 0.5f) * 0.05f
                    val ny = c.posY + (perchY - c.posY) * 0.08f
                    out.add(c.copy(posX = nx, posY = ny, velX = vx, velY = vy * 0.9f))
                }
            } else {
                val sp = SpeciesCatalog.fishById(c.speciesId)
                val speed = when {
                    sp.isInvertebrate -> 0.18f
                    sp.temperament == FishTemperament.NOCTURNAL && !isNight -> 0.14f
                    else -> 0.72f
                }
                var vx = c.velX
                var vy = c.velY
                if (abs(vx) < 0.05f) vx = if (idx % 2 == 0) 0.16f else -0.16f
                var nx = c.posX + vx * dt * speed
                var ny = c.posY + vy * dt * speed
                val minY = if (sp.temperament == FishTemperament.NOCTURNAL || sp.id == "corydoras" || sp.id == "bristlenose" || sp.isInvertebrate) 0.66f else 0.22f
                if (nx < 0.14f) { nx = 0.14f; vx = abs(vx).coerceAtLeast(0.10f) }
                if (nx > 0.86f) { nx = 0.86f; vx = -abs(vx).coerceAtLeast(0.10f) }
                if (ny < minY) { ny = minY; vy = abs(vy) * 0.6f }
                if (ny > 0.82f) { ny = 0.82f; vy = -abs(vy) * 0.6f }
                if (Random.nextFloat() < 0.008f) {
                    vy = (Random.nextFloat() - 0.5f) * 0.14f
                }
                out.add(c.copy(posX = nx, posY = ny, velX = vx, velY = vy))
            }
        }
        return out
    }

    private fun hypotVelocity(vx: Float, vy: Float): Float = kotlin.math.hypot(vx, vy)

    data class BioTickResult(
        val player: PlayerStateEntity,
        val habitats: List<HabitatEntity>,
        val creatures: List<CreatureEntity>,
        val eggs: List<EggFryEntity>,
        val newlyHatchedNames: List<String>,
        val newlyUnlockedAlbumIds: List<String>,
        val deadCreatureIds: List<Long> = emptyList(),
        val alerts: List<String>
    )

    /**
     * Applies real-world offline elapsed time cleanly:
     * - Food & cage/water supplies deplete over real hours.
     * - No random diseases if habitat care was good.
     * - After >= 24 real hours without food, health drops gradually (not instantaneously),
     *   and creatures die only if starvation/disease lowers health all the way to 0.
     */
    fun stepOfflineElapsed(
        player: PlayerStateEntity,
        habitats: List<HabitatEntity>,
        creatures: List<CreatureEntity>,
        eggs: List<EggFryEntity>,
        nowMs: Long = System.currentTimeMillis()
    ): BioTickResult {
        val elapsedHours = ((nowMs - player.lastSavedMs).coerceAtLeast(0L) / 3_600_000f)
        if (elapsedHours <= 0.01f) {
            return BioTickResult(player, habitats, creatures, eggs, emptyList(), emptyList(), emptyList(), emptyList())
        }

        val alerts = mutableListOf<String>()
        val deadIds = mutableListOf<Long>()
        val byHab = creatures.groupBy { it.habitatId }

        val updatedHabitats = habitats.map { h ->
            val cnt = byHab[h.id]?.size ?: 0
            val occScale = if (cnt == 0) 0.08f else (0.55f + cnt * 0.25f)
            if (!h.type.isAquatic) {
                val foodLoss = elapsedHours * 5.2f * occScale
                val waterLoss = elapsedHours * 4.5f * occScale
                val cleanLoss = elapsedHours * 4.2f * occScale
                h.copy(
                    foodLevel = (h.foodLevel - foodLoss).coerceIn(0f, 100f),
                    waterFreshness = (h.waterFreshness - waterLoss).coerceIn(0f, 100f),
                    cleanliness = (h.cleanliness - cleanLoss).coerceIn(0f, 100f)
                )
            } else {
                val foodLoss = elapsedHours * 4.8f * occScale
                val algaeGain = if (cnt > 0) elapsedHours * 1.4f else elapsedHours * 0.3f
                h.copy(
                    foodLevel = (h.foodLevel - foodLoss).coerceIn(0f, 100f),
                    algaeLevel = (h.algaeLevel + algaeGain).coerceIn(0f, 100f),
                    ammonia = (h.ammonia + cnt * elapsedHours * 0.018f).coerceIn(0f, 4.5f)
                )
            }
        }
        val habMap = updatedHabitats.associateBy { it.id }

        val surviving = mutableListOf<CreatureEntity>()
        for (c in creatures) {
            val hab = habMap[c.habitatId]
            val hoursSinceFed = ((nowMs - c.lastFedMs).coerceAtLeast(0L) / 3_600_000f)
            val hadAvailableFood = (hab?.foodLevel ?: 0f) > 5f
            var unfedHours = c.unfedHours
            var hunger = c.hunger
            var health = c.health
            var disease = c.disease
            var lastFed = c.lastFedMs

            if (hadAvailableFood && hoursSinceFed < 18f) {
                unfedHours = 0f
                lastFed = nowMs
                hunger = (hunger - elapsedHours * 2.2f).coerceIn(35f, 100f)
            } else {
                val totalUnfed = maxOf(unfedHours + elapsedHours, hoursSinceFed)
                unfedHours = totalUnfed
                hunger = (hunger - elapsedHours * 7.5f).coerceIn(0f, 100f)
                if (totalUnfed >= 24f) {
                    val starvingHours = totalUnfed - 24f
                    health = (health - starvingHours * 1.75f).coerceIn(0f, 100f)
                    if (disease == DiseaseType.NONE && totalUnfed >= 28f) {
                        disease = if (c.kind == CreatureKind.BIRD) DiseaseType.BIRD_DIGESTIVE else DiseaseType.FISH_FIN_ROT
                    }
                }
            }

            if (disease != DiseaseType.NONE) {
                health = (health - elapsedHours * 1.25f).coerceIn(0f, 100f)
            }

            if (health <= 0f) {
                deadIds.add(c.id)
                alerts.add("💔 ${c.name} uzun süre yemsiz/tedavisiz kaldığı için öldü.")
            } else {
                if (unfedHours >= 24f) {
                    alerts.add("${c.name} 1 gündür aç! Yavaş yavaş sağlığını kaybediyor.")
                } else if (disease != DiseaseType.NONE) {
                    alerts.add("${c.name} hasta (${disease.title}) — Veteriner veya ilaç bekliyor.")
                }
                surviving.add(
                    c.copy(
                        hunger = hunger,
                        health = health,
                        disease = disease,
                        lastFedMs = lastFed,
                        unfedHours = unfedHours
                    )
                )
            }
        }

        return BioTickResult(
            player = player,
            habitats = updatedHabitats,
            creatures = surviving,
            eggs = eggs,
            newlyHatchedNames = emptyList(),
            newlyUnlockedAlbumIds = emptyList(),
            deadCreatureIds = deadIds,
            alerts = alerts
        )
    }

    fun stepBiology4Hz(
        player: PlayerStateEntity,
        habitats: List<HabitatEntity>,
        creatures: List<CreatureEntity>,
        eggs: List<EggFryEntity>,
        dtSec: Float = 0.25f,
        nowMs: Long = System.currentTimeMillis(),
        useRealTurkeyClock: Boolean = false
    ): BioTickResult {
        val alerts = mutableListOf<String>()
        val hatchedNames = mutableListOf<String>()
        val deadIds = mutableListOf<Long>()
        var unlockedAlbums: MutableSet<String>? = null
        val newlyUnlocked = mutableListOf<String>()

        var newDay = player.dayCount
        var newCalDay = player.calendarDay
        var newWeather = player.weather
        var newRentDue = player.rentDue
        var newRentSealed = player.rentSealed
        var newTaxDue = player.taxDue
        var newTaxOverdueDays = player.taxOverdueDays
        var newGold = player.gold
        var newRep = player.reputation
        var newBankSavings = player.bankSavings
        var newLoanDebt = player.loanDebt
        var newStocksCsv = player.stocksCsv
        var newQuestsCsv = player.questsStateCsv

        val trInfo = if (useRealTurkeyClock) TurkeyClock.snapshot(nowMs) else null
        var newTurkeyDateKey = player.lastTurkeyDateKey
        var newTime: Float
        val dtGameHours: Float
        val rolledOver: Boolean
        val isNight: Boolean

        if (trInfo != null) {
            newTime = trInfo.timeOfDay
            dtGameHours = dtSec / 3600f
            isNight = trInfo.isNight
            if (newTurkeyDateKey.isBlank()) {
                newTurkeyDateKey = trInfo.dateKey
                rolledOver = false
            } else if (newTurkeyDateKey != trInfo.dateKey) {
                newTurkeyDateKey = trInfo.dateKey
                rolledOver = true
            } else {
                rolledOver = false
            }
        } else {
            // Fast simulation cycle for unit tests / non-Turkey mode (~120s per day)
            newTime = player.timeOfDay + (dtSec / 120f)
            dtGameHours = (dtSec / 120f) * 24f
            if (newTime >= 1.0f) {
                newTime -= 1.0f
                rolledOver = true
            } else {
                rolledOver = false
            }
            isNight = newTime < 0.22f || newTime > 0.80f
        }

        if (rolledOver) {
            newDay += 1
            newCalDay = ((newCalDay) % 28) + 1
            newWeather = WEATHER_POOL.random()
            val feedTarget = 3 + (newDay % 3)
            val cleanTarget = 2 + (newDay % 2)
            val sellTarget = 1 + (newDay % 2)
            newQuestsCsv = "feed:0/$feedTarget:${80 + feedTarget * 15}:0,clean:0/$cleanTarget:${90 + cleanTarget * 20}:0,sell:0/$sellTarget:${130 + sellTarget * 35}:0"
            alerts.add("Gün $newDay başladı! Yeni günlük görevler yenilendi.")
            // Daily bank savings interest (+8%), loan interest (+10%) & stock market fluctuations
            if (newBankSavings > 0) {
                val interest = (newBankSavings * 0.08f).roundToInt().coerceAtLeast(1)
                newBankSavings += interest
                alerts.add("Banka Mevduat Faizi: +$interest Altın hesabına eklendi!")
            }
            if (newLoanDebt > 0) {
                val loanInt = (newLoanDebt * 0.10f).roundToInt().coerceAtLeast(5)
                newLoanDebt += loanInt
            }
            newStocksCsv = WorldActivitiesCatalog.rollDailyStocksCsv(newStocksCsv, newDay)
            // Daily rent & utility bill (gentle for humble start)
            val bill = 25 + (habitats.size * 10)
            newRentDue += bill
            if (newRentDue >= 450 && !player.creativeMode) {
                newRentSealed = true
                alerts.add("Kira borcu birikti! Dükkan uzantısı mühürlenebilir.")
            }
            if (!player.creativeMode) {
                if (newTaxDue > 0) {
                    newTaxOverdueDays += 1
                }
                val dailyTax = computeDailyTax(newDay, habitats.size, creatures.size)
                newTaxDue += dailyTax
                if (newTaxDue > 0 && newTaxOverdueDays >= 2) {
                    alerts.add("VERGİ İHBARI: $newTaxDue Altın vergi $newTaxOverdueDays gündür ödenmedi! Polis devriyesi yolda!")
                } else if (dailyTax > 0) {
                    alerts.add("Gün $newDay dükkan vergisi (+$dailyTax Altın) eklendi. Toplam: $newTaxDue Altın.")
                }
            }
        }

        // Group creatures by habitat once
        val byHabitat = creatures.groupBy { it.habitatId }

        // 1. Update Habitats (Nitrogen Cycle, Temperature, Oxygen, Cleanliness, Feeding reserves, Apprentice)
        val updatedHabitats = habitats.map { h ->
            val inhabitants = byHabitat[h.id].orEmpty()
            val hasPets = inhabitants.isNotEmpty()
            if (!h.type.isAquatic) {
                val birdDrain = if (hasPets) (0.045f + inhabitants.size * 0.022f) * dtSec else 0.002f * dtSec
                var clean = (h.cleanliness - birdDrain * 1.4f).coerceIn(0f, 100f)
                var food = (h.foodLevel - birdDrain * 2.1f).coerceIn(0f, 100f)
                var water = (h.waterFreshness - birdDrain * 1.5f).coerceIn(0f, 100f)
                if (player.hasApprentice && hasPets) {
                    if (clean < 55f) clean = (clean + 18f).coerceAtMost(100f)
                    if (food < 45f) food = (food + 24f).coerceAtMost(100f)
                    if (water < 45f) water = (water + 24f).coerceAtMost(100f)
                }
                h.copy(cleanliness = clean, foodLevel = food, waterFreshness = water)
            } else {
                // Realistic Nitrogen Cycle + Fish Feed Drain (cached plant stats -> zero per-tick allocations)
                val plantAgg = plantStatsCache.getOrPut(h.plantsCsv) {
                    var absorb = 0f
                    var o2 = 0f
                    var floating = false
                    if (h.plantsCsv.isNotBlank()) {
                        for (token in h.plantsCsv.split(",")) {
                            val id = token.trim()
                            if (id.isNotEmpty()) {
                                val p = SpeciesCatalog.plantById(id) ?: continue
                                absorb += p.nitrateAbsorbRate
                                o2 += p.oxygenBoost
                                if (p.isFloating) floating = true
                            }
                        }
                    }
                    PlantAggregate(absorb, o2, floating)
                }
                val nitrateAbsorb = plantAgg.nitrateAbsorb
                val plantO2 = plantAgg.plantO2
                val hasFloating = plantAgg.hasFloating

                val ambientTemp = if (trInfo != null) {
                    if (isNight) (trInfo.season.defaultTempC + 6f).coerceIn(18f, 24f)
                    else (trInfo.season.defaultTempC + 9f).coerceIn(20f, 27f)
                } else {
                    if (isNight) 20.0f else 22.5f
                }
                val targetT = if (h.hasHeater) h.targetTempC else ambientTemp
                val newTemp = h.tempC + (targetT - h.tempC) * 0.04f * dtSec

                val filterEff = if (h.hasFilter) (1f - h.filterDirtiness / 140f).coerceIn(0.2f, 1f) else 0.1f
                val airBoost = if (h.hasAirStone) 0.45f else 0f
                val tempO2Penalty = ((newTemp - 24f).coerceAtLeast(0f)) * 1.2f
                val newOxygen = (h.oxygen + (airBoost + plantO2 * 0.25f - inhabitants.size * 0.05f - tempO2Penalty * 0.05f) * dtSec)
                    .coerceIn(20f, 100f)

                val bactDelta = if (newTemp in 20f..30f && newOxygen > 55f && h.hasFilter) 0.12f else -0.15f
                val newBacteria = (h.bacteriaLevel + bactDelta * dtSec).coerceIn(5f, 100f)

                val bioLoad = inhabitants.size * 0.012f
                val ammoniaProd = bioLoad * (if (h.fedTodayCount > 2) 2.2f else 1.0f)
                val ammoniaConverted = (h.ammonia * (newBacteria / 100f) * filterEff * 0.35f).coerceAtMost(h.ammonia)
                val newAmmonia = (h.ammonia + ammoniaProd * dtSec - ammoniaConverted * dtSec).coerceIn(0f, 8f)

                val nitriteConverted = (h.nitrite * (newBacteria / 100f) * filterEff * 0.30f).coerceAtMost(h.nitrite)
                val newNitrite = (h.nitrite + ammoniaConverted * dtSec - nitriteConverted * dtSec).coerceIn(0f, 8f)

                val newNitrate = (h.nitrate + nitriteConverted * 1.2f * dtSec - nitrateAbsorb * 0.04f * dtSec)
                    .coerceIn(0f, 120f)

                val lightFactor = if (h.lightOn && !hasFloating) 0.14f else if (h.lightOn) 0.06f else -0.02f
                var newAlgae = (h.algaeLevel + (lightFactor + newNitrate * 0.002f) * dtSec).coerceIn(0f, 100f)
                var newFilterDirt = (h.filterDirtiness + inhabitants.size * 0.025f * dtSec).coerceIn(0f, 100f)
                var newPh = h.ph + (if (h.hasCo2) -0.01f else 0.002f) * dtSec
                newPh = newPh.coerceIn(5.6f, 8.5f)

                var tankFood = if (hasPets) {
                    (h.foodLevel - (0.04f + inhabitants.size * 0.02f) * 2.0f * dtSec).coerceIn(0f, 100f)
                } else {
                    h.foodLevel
                }

                if (player.hasApprentice && hasPets) {
                    if (newAlgae > 65f) newAlgae -= 20f
                    if (tankFood < 40f) tankFood = (tankFood + 25f).coerceAtMost(100f)
                }

                h.copy(
                    tempC = newTemp,
                    oxygen = newOxygen,
                    bacteriaLevel = newBacteria,
                    ammonia = newAmmonia,
                    nitrite = newNitrite,
                    nitrate = newNitrate,
                    algaeLevel = newAlgae,
                    filterDirtiness = newFilterDirt,
                    ph = newPh,
                    foodLevel = tankFood,
                    fedTodayCount = if (newDay != h.lastFedDay) 0 else h.fedTodayCount,
                    lastFedDay = newDay
                )
            }
        }
        val habMap = updatedHabitats.associateBy { it.id }

        // 2. Update Creatures (Care-Driven Diseases ONLY, 1-Day Starvation & Gradual Decline)
        val extraFryEggs = mutableListOf<EggFryEntity>()
        val updatedCreatures = ArrayList<CreatureEntity>(creatures.size)

        for (c in creatures) {
            val hab = habMap[c.habitatId]
            if (hab == null) {
                updatedCreatures.add(c)
                continue
            }
            val siblings = byHabitat[c.habitatId].orEmpty()
            val hasFood = hab.foodLevel > 5f

            var hunger = c.hunger
            var lastFedMs = c.lastFedMs
            var unfedHours = c.unfedHours
            val realHoursWithoutFood = ((nowMs - c.lastFedMs).coerceAtLeast(0L) / 3_600_000f)

            if (hasFood) {
                // Habitat feeder still has food -> nourish smoothly and reset starvation counter
                hunger = (hunger + 0.65f * dtSec).coerceAtMost(100f)
                unfedHours = 0f
                lastFedMs = nowMs
            } else {
                // Feeder/tank food is empty -> hunger drops, and once hungry unfedHours rises
                hunger = (hunger - 0.55f * dtSec).coerceIn(0f, 100f)
                if (hunger <= 10f) {
                    val wasUnder24 = unfedHours < 24f
                    unfedHours = maxOf(unfedHours + dtGameHours, if (realHoursWithoutFood >= 24f) realHoursWithoutFood else 0f)
                    if (wasUnder24 && unfedHours >= 24f) {
                        alerts.add("UYARI: ${c.name} 1 gündür yemsiz! Yavaş yavaş güçten düşüyor, yem verin!")
                    }
                }
            }

            var thirst = if (c.kind == CreatureKind.BIRD) {
                if (hab.waterFreshness > 5f) (c.thirst + 0.65f * dtSec).coerceAtMost(100f)
                else (c.thirst - 0.25f * dtSec).coerceIn(0f, 100f)
            } else 100f

            var rest = c.rest
            var social = c.social
            var funScore = (c.funScore - 0.08f * dtSec).coerceIn(0f, 100f)
            var careScore = c.careScore
            var health = c.health
            var disease = c.disease

            if (c.kind == CreatureKind.BIRD) {
                val sp = SpeciesCatalog.birdById(c.speciesId)
                rest = if (isNight || hab.isCovered) (rest + 0.6f * dtSec).coerceAtMost(100f) else (rest - 0.08f * dtSec).coerceIn(0f, 100f)
                val birdFriends = siblings.count { it.kind == CreatureKind.BIRD && it.id != c.id }
                social = if (birdFriends > 0 || c.bond > 50f) (social + 0.15f * dtSec).coerceAtMost(100f) else (social - 0.12f * dtSec).coerceIn(0f, 100f)
                if (hab.toysCsv.isNotBlank()) funScore = (funScore + 0.12f * dtSec).coerceAtMost(100f)
                careScore = ((hab.cleanliness + (if (hab.hasBath) 100f else 65f) + (if (hab.hasCuttlebone) 100f else 70f)) / 3f)

                // Strictly care-driven illness — ZERO random disease when habitat is clean & watered & fed
                if (disease == DiseaseType.NONE) {
                    val dirtyNeglect = hab.cleanliness < 18f
                    val staleWaterNeglect = hab.waterFreshness < 15f
                    val starvationNeglect = unfedHours >= 22f
                    val coldNightNeglect = isNight && !hab.isCovered && hab.cleanliness < 32f
                    if (dirtyNeglect || staleWaterNeglect || starvationNeglect || coldNightNeglect) {
                        disease = when {
                            staleWaterNeglect || starvationNeglect -> DiseaseType.BIRD_DIGESTIVE
                            dirtyNeglect -> DiseaseType.BIRD_MITES
                            else -> DiseaseType.BIRD_COLD
                        }
                        alerts.add("Bakımsızlık uyarısı: ${c.name} (${sp.name}) hastalandı -> ${disease.title}")
                    }
                } else if (hab.cleanliness > 55f && hab.waterFreshness > 55f && unfedHours < 12f && thirst > 60f) {
                    // Clean water & food slow the damage, though real cure still comes from medicine or Vet
                }

                if (disease == DiseaseType.NONE && hasFood && hab.cleanliness > 35f && hab.waterFreshness > 35f) {
                    health = (health + 0.25f * dtSec).coerceAtMost(100f)
                }
            } else {
                val sp = SpeciesCatalog.fishById(c.speciesId)
                val sameSpeciesCount = siblings.count { it.speciesId == c.speciesId }
                if (sameSpeciesCount < sp.schoolingMin) {
                    social = (social - 0.35f * dtSec).coerceIn(0f, 100f)
                } else {
                    social = (social + 0.25f * dtSec).coerceAtMost(100f)
                }
                val fightingMaleBettas = sp.temperament == FishTemperament.BETTA_TERRITORIAL &&
                    c.sex == Sex.MALE &&
                    siblings.count { it.speciesId == c.speciesId && it.sex == Sex.MALE } > 1
                if (fightingMaleBettas) {
                    health = (health - 0.65f * dtSec).coerceAtLeast(0f)
                }
                val tempOk = hab.tempC in (sp.tempMin - 1.5f)..(sp.tempMax + 1.5f)
                val phOk = hab.ph in (sp.phMin - 0.3f)..(sp.phMax + 0.3f)
                val toxPenalty = (hab.ammonia * 1.4f) + (hab.nitrite * 1.6f) + (if (hab.oxygen < 48f) 1.2f else 0f)
                val severeWaterNeglect = !tempOk || !phOk || hab.ammonia >= 0.65f || hab.nitrite >= 0.45f || hab.algaeLevel >= 86f
                val starvationNeglect = unfedHours >= 22f

                // Strictly care-driven illness — ZERO random sickness in healthy water!
                if (severeWaterNeglect || toxPenalty > 0.85f || starvationNeglect) {
                    val dmg = ((toxPenalty * 0.18f) + if (!tempOk || !phOk) 0.20f else 0f) * dtSec
                    health = (health - dmg).coerceAtLeast(0f)
                    if (disease == DiseaseType.NONE && (hab.ammonia >= 0.70f || hab.nitrite >= 0.50f || !tempOk || hab.algaeLevel >= 88f || starvationNeglect)) {
                        disease = when {
                            !tempOk -> DiseaseType.FISH_ICH
                            hab.algaeLevel >= 88f -> DiseaseType.FISH_VELVET
                            hab.nitrite >= 0.50f -> DiseaseType.FISH_COLUMNARIS
                            else -> DiseaseType.FISH_FIN_ROT
                        }
                        alerts.add("Bakım uyarısı: ${c.name} tankında hastalık oluştu -> ${disease.title}")
                    }
                } else if (disease == DiseaseType.NONE && hasFood && !fightingMaleBettas) {
                    health = (health + 0.25f * dtSec).coerceAtMost(100f)
                }

                // Livebearer automatic fry chance when healthy & happy!
                if (sp.isLivebearer && c.sex == Sex.FEMALE && c.growthStage == 2 && health > 85f &&
                    hab.ammonia < 0.2f && siblings.size < hab.type.capacity &&
                    siblings.any { it.speciesId == c.speciesId && it.sex == Sex.MALE } &&
                    eggs.none { it.habitatId == hab.id } &&
                    Random.nextFloat() < 0.0025f
                ) {
                    val mate = siblings.first { it.speciesId == c.speciesId && it.sex == Sex.MALE }
                    val (childVar, childCarrier) = GeneticsEngine.rollFishOffspring(
                        c.morphOrVariantId, c.carrierGeneId, mate.morphOrVariantId, mate.carrierGeneId
                    )
                    extraFryEggs.add(
                        EggFryEntity(
                            habitatId = hab.id,
                            kind = CreatureKind.FISH,
                            speciesId = c.speciesId,
                            morphOrVariantId = childVar,
                            carrierGeneId = childCarrier,
                            progress = 40f,
                            candled = true,
                            fertile = true,
                            parentNames = "${c.name} × ${mate.name}",
                            idealTempC = (sp.tempMin + sp.tempMax) / 2f
                        )
                    )
                }
            }

            // Gradual health decline from 1-day+ starvation or untreated illness (NOT instant death!)
            if (unfedHours >= 24f) {
                health = (health - 0.34f * dtSec).coerceAtLeast(0f)
            }
            if (disease != DiseaseType.NONE) {
                health = (health - 0.32f * dtSec).coerceAtLeast(0f)
            }

            if (health <= 0f) {
                deadIds.add(c.id)
                alerts.add("💔 ${c.name} uzun süren açlık/tedavisiz hastalık nedeniyle yaşamını yitirdi.")
                continue
            }

            val agePlus = dtSec / 120f
            val newAge = c.ageDays + agePlus
            val newStage = when {
                newAge < 1.2f -> 0
                newAge < 2.5f -> 1
                else -> 2
            }
            val newStreak = if (health >= 78f) c.healthyStreakDays + agePlus else 0f
            if (newStreak >= 7f) {
                val set = unlockedAlbums ?: player.albumUnlockedCsv.split(",").filter { it.isNotBlank() }.toMutableSet().also {
                    unlockedAlbums = it
                }
                val albumKey = "${c.kind.name}:${c.speciesId}:${c.morphOrVariantId}"
                if (set.add(albumKey)) {
                    newlyUnlocked.add(albumKey)
                }
            }

            updatedCreatures.add(
                c.copy(
                    hunger = hunger,
                    thirst = thirst,
                    rest = rest,
                    social = social,
                    funScore = funScore,
                    careScore = careScore,
                    health = health,
                    disease = disease,
                    ageDays = newAge,
                    growthStage = newStage,
                    healthyStreakDays = newStreak,
                    isMolting = c.speciesId == "canary" && (newDay % 9 == 0),
                    lastFedMs = lastFedMs,
                    unfedHours = unfedHours
                )
            )
        }

        // 3. Advance Eggs & Fry Incubation
        val hatchedCreatures = mutableListOf<CreatureEntity>()
        val remainingEggs = mutableListOf<EggFryEntity>()
        val allEggs = if (extraFryEggs.isEmpty()) eggs else eggs + extraFryEggs
        for (egg in allEggs) {
            if (!egg.fertile) {
                remainingEggs.add(egg)
                continue
            }
            val hab = habMap[egg.habitatId]
            val speedBonus = if (hab != null && hab.type.isAquatic) {
                val diff = abs(hab.tempC - egg.idealTempC)
                if (diff < 2.5f) 1.5f else 0.7f
            } else 1.3f

            val nextProg = egg.progress + 1.8f * speedBonus * dtSec
            if (nextProg >= 100f) {
                val babyName = if (egg.kind == CreatureKind.BIRD) {
                    val sp = SpeciesCatalog.birdById(egg.speciesId)
                    "${sp.name.split(" ").first()} Yavru"
                } else {
                    val sp = SpeciesCatalog.fishById(egg.speciesId)
                    "${sp.name.split(" ").first()} Yavru"
                }
                hatchedNames.add(babyName)
                hatchedCreatures.add(
                    CreatureEntity(
                        habitatId = egg.habitatId,
                        kind = egg.kind,
                        speciesId = egg.speciesId,
                        morphOrVariantId = egg.morphOrVariantId,
                        carrierGeneId = egg.carrierGeneId,
                        name = babyName,
                        ringCode = if (egg.kind == CreatureKind.BIRD) "TR-${Random.nextInt(100, 999)}" else "",
                        sex = if (Random.nextBoolean()) Sex.MALE else Sex.FEMALE,
                        ageDays = 0.2f,
                        growthStage = 0,
                        bond = 40f,
                        posX = 0.45f + Random.nextFloat() * 0.1f,
                        posY = 0.50f,
                        lastFedMs = nowMs,
                        unfedHours = 0f
                    )
                )
                newRep += 2
            } else {
                remainingEggs.add(egg.copy(progress = nextProg))
            }
        }

        // Cashier passive income only if hired and shop actually has livestock for sale
        if (player.hasCashier && updatedCreatures.any { it.isOnSale } && Random.nextFloat() < 0.008f) {
            newGold += 18
        }

        // Chain Market & Worker passive revenue across districts & cities
        if (player.chainBranchesJson.isNotBlank()) {
            val (goldPerMin, repChance) = chainIncomeCache.getOrPut(player.chainBranchesJson) {
                val list = CityAndChainCatalog.decodeBranches(player.chainBranchesJson)
                var totalGpm = 0
                var totalRep = 0f
                for (st in list) {
                    val def = CityAndChainCatalog.branchById(st.id) ?: continue
                    totalGpm += CityAndChainCatalog.branchGoldPerMinute(def, st)
                    totalRep += st.workers.entries.sumOf { (role, cnt) -> (role.repPerTick * cnt).toDouble() }.toFloat()
                }
                totalGpm to totalRep
            }
            if (goldPerMin > 0) {
                val expected = goldPerMin * (dtSec / 60f)
                val whole = expected.toInt()
                val frac = expected - whole
                val bonus = if (Random.nextFloat() < frac) 1 else 0
                newGold += whole + bonus
            }
            if (repChance > 0f && Random.nextFloat() < repChance * dtSec * 0.06f) {
                newRep += 1
            }
        }

        val updatedPlayer = player.copy(
            gold = newGold,
            reputation = newRep,
            dayCount = newDay,
            calendarDay = newCalDay,
            timeOfDay = newTime,
            lastTurkeyDateKey = newTurkeyDateKey,
            weather = newWeather,
            rentDue = newRentDue,
            rentSealed = newRentSealed,
            taxDue = newTaxDue,
            taxOverdueDays = newTaxOverdueDays,
            bankSavings = newBankSavings,
            loanDebt = newLoanDebt,
            stocksCsv = newStocksCsv,
            questsStateCsv = newQuestsCsv,
            albumUnlockedCsv = if (newlyUnlocked.isNotEmpty() && unlockedAlbums != null) {
                unlockedAlbums?.joinToString(",") ?: player.albumUnlockedCsv
            } else {
                player.albumUnlockedCsv
            }
        )

        return BioTickResult(
            player = updatedPlayer,
            habitats = updatedHabitats,
            creatures = if (hatchedCreatures.isEmpty()) updatedCreatures else updatedCreatures + hatchedCreatures,
            eggs = remainingEggs,
            newlyHatchedNames = hatchedNames,
            newlyUnlockedAlbumIds = newlyUnlocked,
            deadCreatureIds = deadIds,
            alerts = alerts
        )
    }
}
