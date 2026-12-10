package com.example.game.engine

import android.app.Application
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.SoundEngine
import com.example.game.data.CreatureEntity
import com.example.game.data.EggFryEntity
import com.example.game.data.HabitatEntity
import com.example.game.data.PlayerStateEntity
import com.example.game.data.SandboxTileEntity
import com.example.game.data.WorldRepository
import com.example.game.model.ActiveIntlShipment
import com.example.game.model.ActiveRaceState
import com.example.game.model.ActiveTool
import com.example.game.model.BirdPersonality
import com.example.game.model.BranchWorkerRole
import com.example.game.model.CargoCrateItem
import com.example.game.model.ChainBranchState
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.CityCargoContract
import com.example.game.model.CourierPhase
import com.example.game.model.CourierProfile
import com.example.game.model.CratePayloadKind
import com.example.game.model.CreatureKind
import com.example.game.model.CustomerProfile
import com.example.game.model.DailyQuest
import com.example.game.model.DiseaseType
import com.example.game.model.EscapedThiefCase
import com.example.game.model.GeneticsEngine
import com.example.game.model.HabitatType
import com.example.game.model.HeistTarget
import com.example.game.model.HeistToolType
import com.example.game.model.InternationalTradePartner
import com.example.game.model.PlayableCityDef
import com.example.game.model.PoliceArrestSummary
import com.example.game.model.PoliceOfficerProfile
import com.example.game.model.PolicePhase
import com.example.game.model.RaceCourse
import com.example.game.model.Sex
import com.example.game.model.SpeciesCatalog
import com.example.game.model.StockTicker
import com.example.game.model.TabletOrder
import com.example.game.model.ThiefPhase
import com.example.game.model.ThiefProfile
import com.example.game.model.TurkeyClock
import com.example.game.model.VehicleType
import com.example.game.model.WorldActivitiesCatalog
import com.example.game.model.WorldZone
import com.example.game.net.DailyNatureCard
import com.example.game.net.LiveWeatherInfo
import com.example.game.net.OnlineSpeciesInfo
import com.example.game.net.OnlineSpeciesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class ActivePanel {
    NONE,
    HABITAT_DETAIL,
    AQUA_CHEM,
    GENETICS_LAB,
    PARROT_STUDIO,
    SHOP_CATALOG,
    HAGGLE_COUNTER,
    NET_CATCH_GAME,
    MINI_GAMES,
    ALBUM_ACHIEVEMENTS,
    QUESTS_CALENDAR,
    PIER_FISHING,
    STAFF_UPGRADES,
    CREATURE_TRANSFER,
    VET_CLINIC,
    POLICE_ENCOUNTER,
    COURIER_CODE,
    POLICE_STATION,
    VEHICLE_CARGO,
    GLOBAL_TRADE,
    HEIST_ACTIVITIES,
    WORLD_MAP,
    DELIVERY_VERIFY
}

enum class CrosshairHitKind {
    NONE,
    HABITAT,
    CUSTOMER,
    THIEF,
    POLICE,
    COURIER,
    CARGO_CRATE,
    POLICE_STATION,
    CITY_DEALERSHIP,
    BANK_VAULT,
    TRADE_PORT,
    HELIPAD,
    SKY_TRAVEL_GATE,
    CHAIN_BRANCH,
    CARGO_DROP,
    PARKED_VEHICLE,
    SHOP_SIGN,
    COUNTER,
    TEA_GAZEBO,
    PIER_WATER,
    PIER_BOAT_DOCK,
    SANDBOX_GROUND,
    BED,
    DELIVERY_CRATE,
    VET_CLINIC
}

data class CrosshairTarget(
    val kind: CrosshairHitKind = CrosshairHitKind.NONE,
    val label: String = "",
    val subtitle: String = "",
    val habitatId: Long? = null,
    val crateId: String? = null,
    val gridX: Int = 0,
    val gridZ: Int = 0
)

data class WorldUiState(
    val isReady: Boolean = false,
    val player: PlayerStateEntity = PlayerStateEntity(),
    val habitats: List<HabitatEntity> = emptyList(),
    val creatures: List<CreatureEntity> = emptyList(),
    val eggs: List<EggFryEntity> = emptyList(),
    val tiles: Map<String, SandboxTileEntity> = emptyMap(),
    val activeZone: WorldZone = WorldZone.SHOP,
    // 1st-Person 3D Grounded Camera & Movement
    val playerX: Float = 6.5f,
    val playerFloorY: Float = 0f,
    val playerY: Float = 1.64f,
    val playerZ: Float = -3.5f,
    val walkBobY: Float = 0f,
    val walkSwayX: Float = 0f,
    val isSprinting: Boolean = false,
    val vehicleCockpitView: Boolean = true,
    val vehicleSpeedMps: Float = 0f,
    val vehicleSteerNorm: Float = 0f,
    val toolSwingProgress: Float = 0f,
    val yawDeg: Float = 0f, // Facing -Z directly toward showcase bird cages, aquariums & shop banner
    val pitchDeg: Float = -3f,
    val crosshairTarget: CrosshairTarget = CrosshairTarget(),
    val activeTool: ActiveTool = ActiveTool.INTERACT,
    val selectedBuildItemId: String = "pond_koi",
    val selectedHabitatId: Long? = null,
    val selectedCreatureId: Long? = null,
    val activePanel: ActivePanel = ActivePanel.NONE,
    val activeCustomer: CustomerProfile? = null,
    val activeThief: ThiefProfile? = null,
    val activePolice: PoliceOfficerProfile? = null,
    val lastArrestSummary: PoliceArrestSummary? = null,
    val stolenCreatureStash: CreatureEntity? = null,
    val unboxedCrates: List<CargoCrateItem> = emptyList(),
    val activeCourier: CourierProfile? = null,
    val escapedThiefCases: List<EscapedThiefCase> = emptyList(),
    val availableCargoContracts: List<CityCargoContract> = emptyList(),
    val activeCargoContract: CityCargoContract? = null,
    val incomingOrderAlert: CityCargoContract? = null,
    val mapWaypointX: Float? = null,
    val mapWaypointZ: Float? = null,
    val mapWaypointLabel: String? = null,
    val preferredVehicleFilter: Int = 0,
    val activeShipments: List<ActiveIntlShipment> = emptyList(),
    val chainBranches: List<ChainBranchState> = emptyList(),
    val activeRace: ActiveRaceState? = null,
    val flightAltitudeAdjust: Float = 0f,
    val ambientParrotSpeech: Pair<Long, String>? = null, // habitatId to spoken text
    val netCatchTargetCreatureId: Long? = null,
    val wholesaleTargetHabitatId: Long? = null,
    val onlineSpecies: Map<String, OnlineSpeciesInfo> = emptyMap(),
    val liveWeather: LiveWeatherInfo? = null,
    val dailyNatureCard: DailyNatureCard? = null,
    val pendingCrateRewards: Int = 0,
    val shopRating: Float = 4.5f,
    val toastMessage: String? = null,
    val photoMode: Boolean = false,
    val simTimeSec: Float = 0f,
    val urgentCareCount: Int = 0,
    val vetAlertCount: Int = 0
)

@Stable
class WorldViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = WorldRepository(application)
    private val onlineRepo = OnlineSpeciesRepository(application)
    val soundEngine = SoundEngine(application)
    val particles = ParticlePool(160)

    private val stateLock = Any()

    @Volatile
    var liveRenderState: WorldUiState = WorldUiState()
        private set

    private val _uiState = MutableStateFlow(WorldUiState())
    val uiState: StateFlow<WorldUiState> = _uiState.asStateFlow()

    private var lastCratesRef: List<CargoCrateItem>? = null
    private var lastEncodedCrates: String = ""
    private var lastCasesRef: List<EscapedThiefCase>? = null
    private var lastEncodedCases: String = ""
    private var lastShipmentsRef: List<ActiveIntlShipment>? = null
    private var lastEncodedShipments: String = ""
    private var lastBranchesRef: List<ChainBranchState>? = null
    private var lastEncodedBranches: String = ""
    private var bioAccumulator = 0f
    private var saveAccumulator = 0f
    private var hudAccumulator = 0f
    private var crosshairAccumulator = 0.12f
    private var creatureMotionAcc = 0.042f
    private var speechTimer = 0f
    private var speechShowTimer = 0f

    private inline fun mutateState(
        syncHud: Boolean = true,
        transform: (WorldUiState) -> WorldUiState
    ): WorldUiState {
        val next = synchronized(stateLock) {
            val prev = liveRenderState
            val updated = transform(prev)
            if (updated.unboxedCrates !== lastCratesRef) {
                lastCratesRef = updated.unboxedCrates
                lastEncodedCrates = encodeCrates(updated.unboxedCrates)
            }
            if (updated.escapedThiefCases !== lastCasesRef) {
                lastCasesRef = updated.escapedThiefCases
                lastEncodedCases = encodeEscapedCases(updated.escapedThiefCases)
            }
            if (updated.activeShipments !== lastShipmentsRef) {
                lastShipmentsRef = updated.activeShipments
                lastEncodedShipments = WorldActivitiesCatalog.encodeShipments(updated.activeShipments)
            }
            if (updated.chainBranches !== lastBranchesRef) {
                lastBranchesRef = updated.chainBranches
                lastEncodedBranches = CityAndChainCatalog.encodeBranches(updated.chainBranches)
            }
            val syncedPlayer = if (
                updated.player.pendingCratesJson != lastEncodedCrates ||
                updated.player.escapedCasesJson != lastEncodedCases ||
                updated.player.intlShipmentsJson != lastEncodedShipments ||
                updated.player.chainBranchesJson != lastEncodedBranches
            ) {
                updated.player.copy(
                    pendingCratesJson = lastEncodedCrates,
                    escapedCasesJson = lastEncodedCases,
                    intlShipmentsJson = lastEncodedShipments,
                    chainBranchesJson = lastEncodedBranches
                )
            } else {
                updated.player
            }
            val urgentCount = if (updated.habitats !== prev.habitats) {
                countUrgentCare(updated.habitats)
            } else {
                updated.urgentCareCount
            }
            val finalized = if (syncedPlayer !== updated.player || urgentCount != updated.urgentCareCount) {
                updated.copy(player = syncedPlayer, urgentCareCount = urgentCount)
            } else {
                updated
            }
            liveRenderState = finalized
            finalized
        }
        if (syncHud) {
            _uiState.value = next
        }
        return next
    }

    @Volatile var moveStickX: Float = 0f
    @Volatile var moveStickY: Float = 0f
    @Volatile var vehicleSteerInput: Float = 0f
    @Volatile var vehicleThrottleInput: Float = 0f

    private var dirtySave = false
    private var velX = 0f
    private var velZ = 0f
    private var signedVehicleSpeed = 0f
    private var smoothSteerNorm = 0f
    private var walkPhase = 0f
    private var lastStepHalf = 0
    private var toolSwing = 0f
    private var thiefCooldownSec = 85f
    private var policeCooldownSec = 0f
    private var incomingOrderTimerSec = 10f
    private var cityArrivalCooldownSec = 0f
    private var cachedHabitatsRef: List<HabitatEntity> = emptyList()
    private var cachedHabitatsMap: Map<Long, HabitatEntity> = emptyMap()
    private var cachedHabMinX = -20f
    private var cachedHabMaxX = 55f
    private var cachedHabMinZ = -25f
    private var cachedHabMaxZ = 15f

    init {
        viewModelScope.launch {
            val loaded = repo.loadOrSeedWorld()
            soundEngine.enabled = loaded.player.soundEnabled

            val nowMs = System.currentTimeMillis()
            val offlineElapsedSec = ((nowMs - loaded.player.lastSavedMs) / 1000f).coerceAtLeast(0f)
            var p = loaded.player
            var h = loaded.habitats
            var c = loaded.creatures
            var e = loaded.eggs
            var initAlertToast: String? = null
            val offlineDeadIds = mutableListOf<Long>()

            if (offlineElapsedSec > 60f && c.isNotEmpty()) {
                val off = SimulationTicker.stepOfflineElapsed(p, h, c, e, nowMs)
                p = off.player
                h = off.habitats
                c = off.creatures
                e = off.eggs
                offlineDeadIds.addAll(off.deadCreatureIds)
                if (off.alerts.isNotEmpty()) {
                    initAlertToast = off.alerts.first()
                }
            } else if (offlineElapsedSec > 10f && c.isNotEmpty()) {
                val brief = SimulationTicker.stepBiology4Hz(p, h, c, e, (offlineElapsedSec * 0.15f).coerceAtMost(15f), nowMs)
                p = brief.player
                h = brief.habitats
                c = brief.creatures
                e = brief.eggs
                offlineDeadIds.addAll(brief.deadCreatureIds)
                if (brief.alerts.isNotEmpty()) {
                    initAlertToast = brief.alerts.first()
                }
            }

            if (offlineDeadIds.isNotEmpty()) {
                repo.creatureDao.deleteByIds(offlineDeadIds)
            }
            if (initAlertToast == null && c.isEmpty()) {
                initAlertToast = "Mütevazı dükkanın hazır! 220 Altınla Toptancıdan ilk kuşunu veya balığını al."
            }

            val trNow = TurkeyClock.snapshot(nowMs)
            p = p.copy(
                timeOfDay = trNow.timeOfDay,
                lastTurkeyDateKey = p.lastTurkeyDateKey.ifBlank { trNow.dateKey }
            )

            val loadedCrates = decodeCrates(p.pendingCratesJson)
            val loadedCases = decodeEscapedCases(p.escapedCasesJson)
            val loadedShipments = WorldActivitiesCatalog.decodeShipments(p.intlShipmentsJson)
            val loadedBranches = CityAndChainCatalog.decodeBranches(p.chainBranchesJson)
            val codeCrate = loadedCrates.firstOrNull { it.needsCourierCode }
            val restoredCourier = if (codeCrate != null) {
                CourierProfile(
                    id = "cour_restore",
                    courierName = "Kurye Emre",
                    worldX = 4.8f,
                    worldZ = -0.5f,
                    phase = CourierPhase.WAITING_CODE,
                    expectedCode = codeCrate.deliveryCode,
                    cratesCount = loadedCrates.size,
                    summaryLabel = codeCrate.label
                )
            } else null

            val initialRating = computeShopRating(h, c)
            mutateState(syncHud = true) {
                it.copy(
                    isReady = true,
                    player = p,
                    habitats = h,
                    creatures = c,
                    eggs = e,
                    tiles = loaded.tiles.associateBy { tile -> tile.key },
                    selectedHabitatId = h.firstOrNull()?.id,
                    shopRating = initialRating,
                    unboxedCrates = loadedCrates,
                    activeCourier = restoredCourier,
                    escapedThiefCases = loadedCases,
                    activeShipments = loadedShipments,
                    chainBranches = loadedBranches,
                    availableCargoContracts = buildCityCargoContracts(p.dayCount, p.cityDeliveriesDone, p.currentCityId),
                    activeCustomer = if (p.shopOpen) spawnCustomer(p, c, initialRating) else null,
                    toastMessage = initAlertToast,
                    urgentCareCount = countUrgentCare(h),
                    vetAlertCount = countVetAlerts(c)
                )
            }
            onlineRepo.prefetchDefaults(c.map { it.speciesId }.distinct())
            viewModelScope.launch {
                onlineRepo.speciesInfoMap.collect { map ->
                    mutateState(syncHud = true) { it.copy(onlineSpecies = map) }
                }
            }
            viewModelScope.launch {
                onlineRepo.liveWeather.collect { w ->
                    if (w != null) {
                        mutateState(syncHud = true) {
                            it.copy(
                                liveWeather = w,
                                player = it.player.copy(weather = w.weatherCode)
                            )
                        }
                    }
                }
            }
            viewModelScope.launch {
                onlineRepo.dailyNatureCard.collect { card ->
                    if (card != null) {
                        mutateState(syncHud = true) { it.copy(dailyNatureCard = card) }
                    }
                }
            }
            startLoops()
        }
    }

    fun loadOnlineSpeciesInfo(speciesId: String) {
        onlineRepo.requestSpeciesInfo(speciesId)
    }

    fun refreshOnlineShowcase() {
        soundEngine.playUiPop()
        onlineRepo.refreshOnlineShowcase()
    }

    private fun startLoops() {
        viewModelScope.launch(Dispatchers.Default) {
            var lastNano = System.nanoTime()
            while (true) {
                delay(16L)
                val nowNano = System.nanoTime()
                val dt = ((nowNano - lastNano) / 1_000_000_000f).coerceIn(0.005f, 0.045f)
                lastNano = nowNano
                stepSimulationFrame(dt)
            }
        }
    }

    private fun stepSimulationFrame(dt: Float) {
        val s = liveRenderState
        if (!s.isReady) return

                // 1. 1st-Person Grounded Walking / Dedicated Vehicle Driving & Flight Physics + Collision
                var px = s.playerX
                var pz = s.playerZ
                var floorY = s.playerFloorY
                var yaw = s.yawDeg
                var activeVehicle = s.player.activeVehicle
                var parkedVehicleType = s.player.parkedVehicleType
                var parkedVehicleX = s.player.parkedVehicleX
                var parkedVehicleZ = s.player.parkedVehicleZ
                var vehicleToast: String? = null
                if (cityArrivalCooldownSec > 0f) {
                    cityArrivalCooldownSec = (cityArrivalCooldownSec - dt).coerceAtLeast(0f)
                }

                val isMounted = activeVehicle != VehicleType.NONE
                val isBoatOnly = isMounted && activeVehicle.isWatercraft && !activeVehicle.isAircraft && activeVehicle.styleTag != "ATV"
                val isAmphibian = activeVehicle == VehicleType.AMPHIBIAN_BUGGY
                val steerNow = if (abs(vehicleSteerInput) > 0.04f) vehicleSteerInput else moveStickX
                val throttleNow = if (abs(vehicleThrottleInput) > 0.04f) vehicleThrottleInput else moveStickY
                val hasInput = if (isMounted) {
                    abs(steerNow) > 0.04f || abs(throttleNow) > 0.04f
                } else {
                    abs(moveStickX) > 0.05f || abs(moveStickY) > 0.05f
                }
                val maxSpeed = when {
                    isMounted -> if (s.isSprinting) activeVehicle.speedMps + 3.2f else activeVehicle.speedMps
                    s.isSprinting -> 7.6f
                    else -> 4.9f
                }

                if (isMounted) {
                    smoothSteerNorm += (steerNow - smoothSteerNorm) * (dt * 11f).coerceIn(0.1f, 0.55f)
                    val targetSpeed = when {
                        throttleNow > 0.04f -> throttleNow * maxSpeed
                        throttleNow < -0.04f -> throttleNow * (maxSpeed * 0.44f)
                        else -> 0f
                    }
                    if (abs(throttleNow) > 0.04f) {
                        val isBraking = (signedVehicleSpeed > 0.4f && throttleNow < -0.04f) ||
                            (signedVehicleSpeed < -0.4f && throttleNow > 0.04f)
                        val accelRate = if (isBraking) 13.5f else if (activeVehicle.isAircraft) 6.5f else 7.8f
                        signedVehicleSpeed += (targetSpeed - signedVehicleSpeed) * (dt * accelRate).coerceIn(0.06f, 0.65f)
                    } else {
                        val coastDamp = kotlin.math.exp(-3.4f * dt).coerceIn(0.4f, 0.98f)
                        signedVehicleSpeed *= coastDamp
                        if (abs(signedVehicleSpeed) < 0.08f) signedVehicleSpeed = 0f
                    }

                    if (abs(steerNow) > 0.04f) {
                        val baseTurnRate = when {
                            activeVehicle.isAircraft -> 66f
                            activeVehicle.isWatercraft -> 64f
                            activeVehicle.styleTag == "SUPERCAR" || activeVehicle.styleTag == "SPORT" -> 86f
                            activeVehicle.styleTag in setOf("BIKE", "SCOOTER", "MOTO", "ATV") -> 96f
                            activeVehicle.styleTag == "TRUCK" -> 62f
                            else -> 76f
                        }
                        val turnAuthority = if (activeVehicle.isAircraft || activeVehicle.isWatercraft) {
                            1.0f
                        } else {
                            (0.32f + 0.68f * (abs(signedVehicleSpeed) / maxSpeed.coerceAtLeast(1f))).coerceIn(0.32f, 1.0f)
                        }
                        val reverseDir = if (signedVehicleSpeed < -0.6f) -1f else 1f
                        yaw = (yaw + steerNow * reverseDir * baseTurnRate * turnAuthority * dt) % 360f
                    }

                    val yawRad = Math.toRadians(yaw.toDouble())
                    val fwdX = sin(yawRad).toFloat()
                    val fwdZ = -cos(yawRad).toFloat()
                    velX = fwdX * signedVehicleSpeed
                    velZ = fwdZ * signedVehicleSpeed
                } else {
                    signedVehicleSpeed = 0f
                    smoothSteerNorm *= kotlin.math.exp(-12f * dt).coerceIn(0.2f, 0.9f)
                    if (hasInput) {
                        val yawRad = Math.toRadians(yaw.toDouble())
                        val fwdX = sin(yawRad).toFloat()
                        val fwdZ = -cos(yawRad).toFloat()
                        val rightX = cos(yawRad).toFloat()
                        val rightZ = sin(yawRad).toFloat()
                        val targetVx = (fwdX * moveStickY + rightX * moveStickX) * maxSpeed
                        val targetVz = (fwdZ * moveStickY + rightZ * moveStickX) * maxSpeed
                        val accel = (dt * 16f).coerceIn(0.15f, 0.65f)
                        velX += (targetVx - velX) * accel
                        velZ += (targetVz - velZ) * accel
                    } else {
                        val damp = kotlin.math.exp(-16f * dt).coerceIn(0.2f, 0.9f)
                        velX *= damp
                        velZ *= damp
                    }
                }

                val speedNow = hypot(velX, velZ)
                var bobY = 0f
                var swayX = 0f
                if (speedNow > 0.14f) {
                    val candX = px + velX * dt
                    val candZ = pz + velZ * dt
                    if (activeVehicle.isAircraft) {
                        px = candX.coerceIn(-1250f, 1250f)
                        pz = candZ.coerceIn(-360f, 1080f)
                    } else if (isBoatOnly) {
                        var movedAny = false
                        val clampedX = candX.coerceIn(-1250f, 1250f)
                        val clampedZ = candZ.coerceIn(-360f, 1080f)
                        if (isWaterNavigable(clampedX, pz)) {
                            px = clampedX
                            movedAny = true
                        } else {
                            velX = 0f
                        }
                        if (isWaterNavigable(px, clampedZ)) {
                            pz = clampedZ
                            movedAny = true
                        } else {
                            velZ = 0f
                        }
                        if (!movedAny) signedVehicleSpeed *= 0.25f
                    } else if (isAmphibian) {
                        var movedAny = false
                        val clampedX = candX.coerceIn(-1250f, 1250f)
                        val clampedZ = candZ.coerceIn(-360f, 1080f)
                        if (isWalkableWithMargin(clampedX, pz, floorY, s.habitats) || isWaterNavigable(clampedX, pz)) {
                            px = clampedX
                            movedAny = true
                        } else {
                            velX = 0f
                        }
                        if (isWalkableWithMargin(px, clampedZ, floorY, s.habitats) || isWaterNavigable(px, clampedZ)) {
                            pz = clampedZ
                            movedAny = true
                        } else {
                            velZ = 0f
                        }
                        if (!movedAny) signedVehicleSpeed *= 0.25f
                    } else {
                        var movedAny = false
                        val allowSwim = !isMounted
                        if (isWalkableWithMargin(candX, pz, floorY, s.habitats) || (allowSwim && isWaterNavigable(candX, pz))) {
                            px = candX.coerceIn(-1250f, 1250f)
                            movedAny = true
                        } else {
                            velX = 0f
                        }
                        if (isWalkableWithMargin(px, candZ, floorY, s.habitats) || (allowSwim && isWaterNavigable(px, candZ))) {
                            pz = candZ.coerceIn(-360f, 1080f)
                            movedAny = true
                        } else {
                            velZ = 0f
                        }
                        if (isMounted && !movedAny) {
                            signedVehicleSpeed *= 0.25f
                        }
                    }

                    if (isMounted) {
                        val waveAmp = if (activeVehicle.isWatercraft && !activeVehicle.isAircraft) 0.045f else 0.0045f
                        val waveFreq = if (activeVehicle.isAircraft) 14f else if (activeVehicle.isWatercraft) 3.4f else 24f
                        bobY = sin(s.simTimeSec * waveFreq) * waveAmp
                        swayX = smoothSteerNorm * 0.014f
                    } else {
                        walkPhase += dt * (if (s.isSprinting) 13.5f else 9.8f) * (speedNow / maxSpeed).coerceIn(0.4f, 1.15f)
                        bobY = sin(walkPhase) * (if (s.isSprinting) 0.045f else 0.030f)
                        swayX = cos(walkPhase * 0.5f) * 0.016f
                        val stepHalf = (walkPhase / PI).toInt()
                        if (stepHalf != lastStepHalf) {
                            lastStepHalf = stepHalf
                            val onBalcony = floorY >= 2.2f && pz > 2.0f
                            soundEngine.playFootstep(outdoor = onBalcony || (floorY < 2.2f && (pz > 2.2f || px > 14f || px < -10f)))
                        }
                    }
                } else {
                    walkPhase = 0f
                    val idleAmp = if (activeVehicle.isWatercraft && !activeVehicle.isAircraft) 0.038f else if (isMounted) 0.002f else 0.007f
                    bobY = sin(s.simTimeSec * 2.1f) * idleAmp
                    swayX = if (isMounted) smoothSteerNorm * 0.008f else 0f
                }

                val onSeaSurface = isWaterNavigable(px, pz) && !isArchitectureWalkable(px, pz, floorY)
                val targetFloorY = if (activeVehicle.isAircraft) {
                    (activeVehicle.flightAltitude + s.flightAltitudeAdjust).coerceIn(0.45f, 36.0f)
                } else if (isBoatOnly || (onSeaSurface && isAmphibian)) {
                    -0.14f + sin(s.simTimeSec * 2.2f) * 0.045f
                } else if (!isMounted && onSeaSurface) {
                    -0.55f + sin(s.simTimeSec * 2.4f) * 0.05f
                } else if (px in 8.45f..13.88f && pz in 0.16f..1.76f) {
                    val sy = stairSurfaceY(px)
                    if (abs(floorY - sy) <= 1.25f) sy else floorY
                } else if (floorY >= 2.20f && px <= 13.9f && pz <= 4.4f) {
                    4.13f
                } else {
                    0f
                }
                floorY += (targetFloorY - floorY) * (dt * (if (activeVehicle.isAircraft) 3.8f else 18f)).coerceIn(0.05f, 1f)
                val isFourWheelCab = activeVehicle.styleTag in FOUR_WHEEL_STYLES
                val py = floorY + when {
                    activeVehicle.isAircraft -> 1.48f
                    isBoatOnly -> 1.45f
                    activeVehicle.styleTag == "SUPERCAR" || activeVehicle.styleTag == "SPORT" -> 1.38f
                    activeVehicle.styleTag == "TRUCK" -> 1.92f
                    isFourWheelCab -> 1.54f
                    else -> 1.64f
                }

                if (toolSwing > 0f) {
                    toolSwing = (toolSwing - dt * 3.8f).coerceAtLeast(0f)
                }

                // 2. Thief 60Hz Movement AI (Can steal Birds/Fish OR proportional Cash)
                var thief = s.activeThief
                if (thief == null && thiefCooldownSec > 0f) {
                    thiefCooldownSec = (thiefCooldownSec - dt).coerceAtLeast(0f)
                }
                var goldDelta = 0
                var thiefToast: String? = null
                var stolenPet: CreatureEntity? = null
                var escapedCreatureIdToDelete: Long? = null
                var clearStash = false
                var escapedNewCase: EscapedThiefCase? = null
                if (thief != null) {
                    val speed = if (s.player.hasSecurityAlarm) 1.50f else 2.15f
                    when (thief.phase) {
                        ThiefPhase.SNEAKING -> {
                            val dx = thief.targetX - thief.worldX
                            val dz = thief.targetZ - thief.worldZ
                            val dist = hypot(dx, dz)
                            val triggerDist = if (thief.isPetThief) 1.15f else 0.70f
                            if (dist < triggerDist) {
                                if (thief.isPetThief) {
                                    val victim = s.creatures.firstOrNull { it.id == thief.targetCreatureId }
                                        ?: s.creatures.firstOrNull { it.habitatId == thief.targetHabitatId }
                                    if (victim != null) {
                                        stolenPet = victim
                                        val kindWord = if (victim.kind == CreatureKind.BIRD) "kuşunu" else "balığını"
                                        thief = thief.copy(
                                            phase = ThiefPhase.FLEEING,
                                            stolenCreatureName = victim.name
                                        )
                                        soundEngine.playThiefAlarm()
                                        thiefToast = "DİKKAT! ${thief.coatColorLabel} giyen hırsız '${victim.name}' $kindWord çalıp ${thief.fleeDirectionLabel} kaçıyor!"
                                    } else {
                                        val stolen = computeCashStealAmount(s.player.gold)
                                        goldDelta = -stolen
                                        thief = thief.copy(
                                            phase = ThiefPhase.FLEEING,
                                            isPetThief = false,
                                            stolenGold = stolen
                                        )
                                        soundEngine.playThiefAlarm()
                                        thiefToast = if (stolen > 0) {
                                            "DİKKAT! ${thief.coatColorLabel} giyen hırsız kasadan $stolen Altın çalıp ${thief.fleeDirectionLabel} kaçıyor!"
                                        } else {
                                            "Hırsız kafeste canlı bulamayıp kaçıyor!"
                                        }
                                    }
                                } else {
                                    val stolen = computeCashStealAmount(s.player.gold)
                                    goldDelta = -stolen
                                    thief = thief.copy(phase = ThiefPhase.FLEEING, stolenGold = stolen)
                                    soundEngine.playThiefAlarm()
                                    thiefToast = if (stolen > 0) {
                                        "DİKKAT! ${thief.coatColorLabel} giyen hırsız kasadan $stolen Altın çalıp ${thief.fleeDirectionLabel} kaçıyor!"
                                    } else {
                                        "Hırsız kasada yeterince para bulamayıp kaçıyor!"
                                    }
                                }
                            } else {
                                thief = thief.copy(
                                    worldX = thief.worldX + (dx / dist) * speed * dt,
                                    worldZ = thief.worldZ + (dz / dist) * speed * dt
                                )
                            }
                        }
                        ThiefPhase.STEALING -> {
                            thief = thief.copy(phase = ThiefPhase.FLEEING)
                        }
                        ThiefPhase.FLEEING -> {
                            val tx = if (thief.worldZ < 2.2f) 6.5f else thief.escapeX
                            val tz = if (thief.worldZ < 2.2f) 5.5f else thief.escapeZ
                            val dx = tx - thief.worldX
                            val dz = tz - thief.worldZ
                            val dist = hypot(dx, dz)
                            if (thief.worldZ >= 2.2f && hypot(thief.escapeX - thief.worldX, thief.escapeZ - thief.worldZ) < 1.1f) {
                                val stashed = s.stolenCreatureStash
                                if (stashed != null) {
                                    escapedCreatureIdToDelete = stashed.id
                                    clearStash = true
                                    escapedNewCase = EscapedThiefCase(
                                        id = "case_${System.currentTimeMillis()}",
                                        thiefName = thief.name,
                                        stolenGold = thief.stolenGold,
                                        stolenCreatureName = stashed.name,
                                        stolenCreatureKind = stashed.kind,
                                        stolenSpeciesId = stashed.speciesId,
                                        stolenMorphOrVariantId = stashed.morphOrVariantId,
                                        targetHabitatId = stashed.habitatId,
                                        coatColorLabel = thief.coatColorLabel,
                                        accessoryLabel = thief.accessoryLabel,
                                        fleeDirectionLabel = thief.fleeDirectionLabel
                                    )
                                    thiefToast = "Hırsız '${thief.stolenCreatureName}' ile kaçtı! Eşkalini hatırla, Polis Karakolundan şikayetçi ol!"
                                } else if (thief.stolenGold > 0) {
                                    escapedNewCase = EscapedThiefCase(
                                        id = "case_${System.currentTimeMillis()}",
                                        thiefName = thief.name,
                                        stolenGold = thief.stolenGold,
                                        coatColorLabel = thief.coatColorLabel,
                                        accessoryLabel = thief.accessoryLabel,
                                        fleeDirectionLabel = thief.fleeDirectionLabel
                                    )
                                    thiefToast = "Hırsız ${thief.stolenGold} Altın ile kaçtı! Polis Karakoluna bilgi ver, yarısını (%50) geri al!"
                                } else {
                                    thiefToast = "Hırsız eli boş kaçtı!"
                                }
                                thief = null
                                thiefCooldownSec = 105f
                            } else {
                                val stepD = dist.coerceAtLeast(0.01f)
                                thief = thief.copy(
                                    worldX = thief.worldX + (dx / stepD) * speed * 1.08f * dt,
                                    worldZ = thief.worldZ + (dz / stepD) * speed * 1.08f * dt
                                )
                            }
                        }
                    }
                }
                if (escapedCreatureIdToDelete != null) {
                    val delId = escapedCreatureIdToDelete
                    viewModelScope.launch(Dispatchers.IO) {
                        repo.creatureDao.deleteById(delId)
                    }
                }

                // 2a. Courier 60Hz Delivery AI
                var courier = s.activeCourier
                var courierToast: String? = null
                var openCourierModal = false
                if (courier != null) {
                    val cSpeed = 2.35f
                    when (courier.phase) {
                        CourierPhase.WALKING_IN -> {
                            val (aimX, aimZ) = if (courier.worldZ > 2.2f) 6.5f to 1.6f else 4.9f to -0.45f
                            val dx = aimX - courier.worldX
                            val dz = aimZ - courier.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            if (courier.worldZ <= 2.2f && hypot(4.9f - courier.worldX, -0.45f - courier.worldZ) < 0.45f) {
                                val needsCode = s.unboxedCrates.any { it.needsCourierCode }
                                if (needsCode) {
                                    courier = courier.copy(phase = CourierPhase.WAITING_CODE, worldX = 4.9f, worldZ = -0.45f)
                                    soundEngine.playUiPop()
                                    courierToast = "${courier.courierName} geldi! Kargo Kodu istiyor (SMS: ${courier.expectedCode}). Kargocuya dokun!"
                                    if (s.activeZone == WorldZone.SHOP && s.activePanel == ActivePanel.NONE) {
                                        openCourierModal = true
                                    }
                                } else {
                                    courier = courier.copy(phase = CourierPhase.WALKING_OUT, worldX = 4.9f, worldZ = -0.45f)
                                    soundEngine.playUiPop()
                                    courierToast = "Kurye koliyi dükkan köşesine bıraktı! Kutuyla konuşup/dokunup aç."
                                }
                            } else {
                                courier = courier.copy(
                                    worldX = courier.worldX + (dx / dist) * cSpeed * dt,
                                    worldZ = courier.worldZ + (dz / dist) * cSpeed * dt
                                )
                            }
                        }
                        CourierPhase.WAITING_CODE -> {
                            if (s.unboxedCrates.none { it.needsCourierCode }) {
                                courier = courier.copy(phase = CourierPhase.WALKING_OUT)
                            }
                        }
                        CourierPhase.WALKING_OUT -> {
                            val (aimX, aimZ) = if (courier.worldZ < 2.2f) 6.5f to 2.5f else 13.5f to 7.4f
                            val dx = aimX - courier.worldX
                            val dz = aimZ - courier.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            if (courier.worldZ >= 2.2f && hypot(13.5f - courier.worldX, 7.4f - courier.worldZ) < 0.9f) {
                                courier = null
                            } else {
                                courier = courier.copy(
                                    worldX = courier.worldX + (dx / dist) * cSpeed * dt,
                                    worldZ = courier.worldZ + (dz / dist) * cSpeed * dt
                                )
                            }
                        }
                    }
                }

                // 2b. Police 60Hz Tax Enforcement & Arrest AI
                var police = s.activePolice
                if (police == null && policeCooldownSec > 0f) {
                    policeCooldownSec = (policeCooldownSec - dt).coerceAtLeast(0f)
                }
                var policeToast: String? = null
                var openPoliceModal = false
                var autoArrest = false
                if (police != null) {
                    if (s.player.creativeMode || (s.player.taxDue <= 0 && s.player.policeFineDue <= 0 && police.phase != PolicePhase.LEAVING)) {
                        police = police.copy(phase = PolicePhase.LEAVING)
                    }
                    val pSpeed = if (police.phase == PolicePhase.ARRESTING) 2.85f else 2.25f
                    val distToPlayer = hypot(px - police.worldX, pz - police.worldZ)
                    when (police.phase) {
                        PolicePhase.APPROACHING -> {
                            val (aimX, aimZ) = if (police.worldZ > 2.2f && pz < 2.2f && abs(police.worldX - 6.5f) > 1.35f) {
                                6.5f to 1.85f
                            } else {
                                px.coerceIn(-8.5f, 44.5f) to pz.coerceIn(-8.5f, 12.2f)
                            }
                            val dx = aimX - police.worldX
                            val dz = aimZ - police.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            if (distToPlayer < 2.25f && floorY < 2.2f) {
                                police = police.copy(phase = PolicePhase.WAITING_CITATIONS, chaseTimerSec = 18f)
                                openPoliceModal = true
                                soundEngine.playPoliceSiren()
                                policeToast = "${police.officerName}: Vergi borcunuz için tutanak ve para cezası kesildi!"
                            } else {
                                police = police.copy(
                                    worldX = police.worldX + (dx / dist) * pSpeed * dt,
                                    worldZ = police.worldZ + (dz / dist) * pSpeed * dt
                                )
                            }
                        }
                        PolicePhase.WAITING_CITATIONS -> {
                            if (s.activePanel != ActivePanel.POLICE_ENCOUNTER) {
                                val rem = police.chaseTimerSec - dt
                                if (distToPlayer > 5.0f || rem <= 0f) {
                                    police = police.copy(phase = PolicePhase.ARRESTING, chaseTimerSec = 15f)
                                    soundEngine.playPoliceSiren()
                                    policeToast = "DUR! ${police.officerName}: Vergi cezasından kaçıyorsunuz — yakalama başladı!"
                                } else {
                                    police = police.copy(chaseTimerSec = rem)
                                }
                            }
                        }
                        PolicePhase.ARRESTING -> {
                            val (aimX, aimZ) = if (police.worldZ > 2.2f && pz < 2.2f && abs(police.worldX - 6.5f) > 1.35f) {
                                6.5f to 1.85f
                            } else {
                                px.coerceIn(-8.5f, 44.5f) to pz.coerceIn(-8.5f, 12.2f)
                            }
                            val dx = aimX - police.worldX
                            val dz = aimZ - police.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            val rem = police.chaseTimerSec - dt
                            if ((distToPlayer < 1.85f && floorY < 2.2f) || rem <= 0f) {
                                autoArrest = true
                            } else {
                                police = police.copy(
                                    worldX = police.worldX + (dx / dist) * pSpeed * dt,
                                    worldZ = police.worldZ + (dz / dist) * pSpeed * dt,
                                    chaseTimerSec = rem
                                )
                            }
                        }
                        PolicePhase.LEAVING -> {
                            val (aimX, aimZ) = if (police.worldZ < 2.15f) 6.5f to 2.5f else 11.4f to 7.4f
                            val dx = aimX - police.worldX
                            val dz = aimZ - police.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            if (police.worldZ >= 2.15f && hypot(11.4f - police.worldX, 7.4f - police.worldZ) < 0.9f) {
                                police = null
                                policeCooldownSec = 65f
                            } else {
                                police = police.copy(
                                    worldX = police.worldX + (dx / dist) * pSpeed * dt,
                                    worldZ = police.worldZ + (dz / dist) * pSpeed * dt
                                )
                            }
                        }
                    }
                }

                // 3. Creature Motion (30Hz accumulated step -> 2x fewer allocations, identical velocity) & 3D Particles
                if (s.habitats !== cachedHabitatsRef) {
                    cachedHabitatsRef = s.habitats
                    cachedHabitatsMap = s.habitats.associateBy { it.id }
                    var minX = 999f; var maxX = -999f; var minZ = 999f; var maxZ = -999f
                    for (h in s.habitats) {
                        val hx = h.gridX.toFloat()
                        val hz = h.gridY.toFloat()
                        if (hx < minX) minX = hx
                        if (hx > maxX) maxX = hx
                        if (hz < minZ) minZ = hz
                        if (hz > maxZ) maxZ = hz
                    }
                    cachedHabMinX = minX - 2.2f
                    cachedHabMaxX = maxX + 2.2f
                    cachedHabMinZ = minZ - 2.2f
                    cachedHabMaxZ = maxZ + 2.2f
                }
                val habMap = cachedHabitatsMap
                val nowClockMs = System.currentTimeMillis()
                val clockSnap = TurkeyClock.cachedSnapshot(nowClockMs)
                val isNight = TurkeyClock.isNight(s.player.timeOfDay, clockSnap.sunriseHour, clockSnap.sunsetHour)
                val nearAnyHabitatForMotion =
                    px >= cachedHabMinX - 24f && px <= cachedHabMaxX + 24f &&
                    pz >= cachedHabMinZ - 24f && pz <= cachedHabMaxZ + 24f
                creatureMotionAcc += dt
                val moved = if (nearAnyHabitatForMotion && creatureMotionAcc >= 0.042f) {
                    val motionDt = creatureMotionAcc
                    creatureMotionAcc = 0f
                    SimulationTicker.stepMotion60Hz(s.creatures, habMap, isNight, motionDt)
                } else {
                    if (!nearAnyHabitatForMotion) creatureMotionAcc = 0f
                    s.creatures
                }
                particles.step(dt)

                // Ambient Parrot Chatter & Realistic Daytime Bird Chirping
                speechTimer += dt
                var speechBubble = s.ambientParrotSpeech
                if (speechBubble != null) {
                    speechShowTimer += dt
                    if (speechShowTimer >= 4.2f) {
                        speechBubble = null
                        speechShowTimer = 0f
                    }
                }
                if (speechTimer > 8.5f) {
                    speechTimer = 0f
                    var talker: CreatureEntity? = null
                    var talkerHits = 0
                    for (cr in moved) {
                        if (cr.kind == CreatureKind.BIRD && cr.learnedWordsCsv.isNotBlank()) {
                            talkerHits++
                            if (Random.nextInt(talkerHits) == 0) talker = cr
                        }
                    }
                    if (talker != null) {
                        val word = talker.learnedWordsCsv.split(",").filter { it.isNotBlank() }.randomOrNull()
                        if (word != null) {
                            speechBubble = talker.habitatId to "${talker.name}: \"$word\""
                            speechShowTimer = 0f
                            val th = habMap[talker.habitatId]
                            if (th != null) {
                                val thY = if (th.zone == WorldZone.UPSTAIRS) 4.13f else 0f
                                if (hypot(px - th.gridX.toFloat(), pz - th.gridY.toFloat()) < 9f && abs(floorY - thY) < 2.2f) {
                                    soundEngine.speakParrotPhrase(word)
                                    particles.spawnBurst3D(th.gridX.toFloat(), thY + 1.65f, th.gridY.toFloat(), 5, Color(0xFFFFD54F), kind = 0)
                                }
                            }
                        }
                    } else if (!isNight) {
                        var singer: CreatureEntity? = null
                        var singerHits = 0
                        for (cr in moved) {
                            if (cr.kind == CreatureKind.BIRD) {
                                val ch = habMap[cr.habitatId] ?: continue
                                if (ch.isCovered) continue
                                val chY = if (ch.zone == WorldZone.UPSTAIRS) 4.13f else 0f
                                if (hypot(px - ch.gridX.toFloat(), pz - ch.gridY.toFloat()) < 9.5f && abs(floorY - chY) < 2.4f) {
                                    singerHits++
                                    if (Random.nextInt(singerHits) == 0) singer = cr
                                }
                            }
                        }
                        if (singer != null) {
                            val sp = SpeciesCatalog.birdById(singer.speciesId)
                            soundEngine.playRealisticBirdCall(sp.id, sp.songPitchHz, ambient = true)
                        }
                    }
                }

                val zone = detectZone(px, pz, floorY, activeVehicle.isAircraft)
                crosshairAccumulator += dt
                val panelClosed = s.activePanel == ActivePanel.NONE
                val nextTarget = if (panelClosed && crosshairAccumulator >= 0.12f) {
                    crosshairAccumulator = 0f
                    computeCrosshairTarget(
                        px, py, pz, yaw, s.pitchDeg,
                        s.habitats, moved, s.activeCustomer, thief, police, courier,
                        s.unboxedCrates, s.activeCargoContract, activeVehicle, parkedVehicleType, parkedVehicleX, parkedVehicleZ,
                        s.player.shopOpen, s.activeTool, s.pendingCrateRewards
                    )
                } else {
                    s.crosshairTarget
                }

                bioAccumulator += dt
                saveAccumulator += dt
                hudAccumulator += dt

                var runBio = false
                if (bioAccumulator >= 0.25f) {
                    bioAccumulator = 0f
                    runBio = true
                }

                // 3b. 60Hz Active Race Waypoint & Countdown Check
                var nextRace = s.activeRace
                var raceGold = 0
                var raceXp = 0
                var raceToast: String? = null
                if (nextRace != null) {
                    val newTimeLeft = nextRace.timeLeftSec - dt
                    val newElapsed = nextRace.elapsedSec + dt
                    if (newTimeLeft <= 0f) {
                        nextRace = null
                        raceToast = "Yarış süresi doldu! Tekrar deneyip ödülü kapabilirsin."
                    } else {
                        val course = WorldActivitiesCatalog.raceCourses.firstOrNull { it.id == nextRace.courseId }
                        val distWp = kotlin.math.sqrt(
                            (nextRace.targetX - px) * (nextRace.targetX - px) +
                                (nextRace.targetY - py) * (nextRace.targetY - py) +
                                (nextRace.targetZ - pz) * (nextRace.targetZ - pz)
                        )
                        val hitRadius = if (nextRace.requiresAircraft) 5.8f else 4.6f
                        if (distWp <= hitRadius) {
                            soundEngine.playCoinChime()
                            particles.spawnBurst3D(nextRace.targetX, nextRace.targetY, nextRace.targetZ, 18, Color(0xFF00E5FF), kind = 0)
                            val nextIdx = nextRace.currentWaypointIndex + 1
                            if (course != null && nextIdx >= course.waypoints.size) {
                                raceGold = course.rewardGold + (newTimeLeft * 8f).roundToInt()
                                raceXp = course.xpReward
                                nextRace = null
                                raceToast = "YARIŞ TAMAMLANDI! ${course.title} -> +$raceGold Altın ve +$raceXp XP!"
                            } else if (course != null) {
                                val wp = course.waypoints[nextIdx]
                                nextRace = nextRace.copy(
                                    currentWaypointIndex = nextIdx,
                                    timeLeftSec = newTimeLeft + 4.0f,
                                    elapsedSec = newElapsed,
                                    targetX = wp.x,
                                    targetY = wp.y,
                                    targetZ = wp.z
                                )
                                raceToast = "Kapı ${nextIdx}/${course.waypoints.size} geçildi! +4 sn bonus"
                            }
                        } else {
                            nextRace = nextRace.copy(timeLeftSec = newTimeLeft, elapsedSec = newElapsed)
                        }
                    }
                }

                // Physical Open-Sea / Airspace City Arrival Check (no teleport buttons!)
                var arrivedCity: PlayableCityDef? = null
                if (cityArrivalCooldownSec <= 0f && (pz > 44f || px < -280f || px > 330f || pz < -275f)) {
                    val currentCity = CityAndChainCatalog.cityById(s.player.currentCityId)
                    val globalX = currentCity.seaWorldX + px
                    val globalZ = currentCity.seaWorldZ + pz
                    arrivedCity = CityAndChainCatalog.playableCities.firstOrNull { cand ->
                        cand.id != currentCity.id &&
                            hypot(globalX - cand.seaWorldX, globalZ - cand.seaWorldZ) <= 125f
                    }
                    if (arrivedCity != null) {
                        cityArrivalCooldownSec = 8f
                        px = arrivedCity.arrivalX
                        pz = arrivedCity.arrivalZ
                        yaw = 0f
                        soundEngine.playCoinChime()
                        vehicleToast = "${arrivedCity.name} (${arrivedCity.countryLabel}) kıyısına ulaştınız! (+%${arrivedCity.marketBonusPct} pazar bonusu)"
                    }
                }

                // Periodic Dynamic Incoming Orders when idle
                var newIncomingOrder: CityCargoContract? = null
                if (s.activeCargoContract == null && s.incomingOrderAlert == null) {
                    incomingOrderTimerSec -= dt
                    if (incomingOrderTimerSec <= 0f) {
                        incomingOrderTimerSec = 26f
                        val pool = s.availableCargoContracts
                        if (pool.isNotEmpty()) {
                            newIncomingOrder = pool.random()
                            soundEngine.playUiPop()
                        }
                    }
                } else {
                    incomingOrderTimerSec = 20f
                }

                val movedAfterTheft = if (stolenPet != null) moved.filterNot { it.id == stolenPet.id } else moved
                val discreteUiChanged =
                    nextTarget != s.crosshairTarget ||
                        zone != s.activeZone ||
                        thiefToast != null ||
                        policeToast != null ||
                        courierToast != null ||
                        vehicleToast != null ||
                        raceToast != null ||
                        arrivedCity != null ||
                        newIncomingOrder != null ||
                        escapedNewCase != null ||
                        courier !== s.activeCourier ||
                        police !== s.activePolice ||
                        openPoliceModal ||
                        openCourierModal ||
                        autoArrest ||
                        goldDelta != 0 ||
                        raceGold != 0 ||
                        stolenPet != null ||
                        clearStash ||
                        speechBubble != s.ambientParrotSpeech ||
                        runBio

                val hudInterval = if (isMounted || nextRace != null) 0.12f else if (hasInput || toolSwing > 0f) 0.24f else 0.45f
                val emitHud = discreteUiChanged || (panelClosed && hudAccumulator >= hudInterval)
                if (emitHud) hudAccumulator = 0f

                val yawDelta = yaw - s.yawDeg
                val pushed = mutateState(syncHud = emitHud) { cur ->
                    val updatedStash = when {
                        clearStash -> null
                        stolenPet != null -> stolenPet
                        else -> cur.stolenCreatureStash
                    }
                    val updatedCasesAfterEscape = if (escapedNewCase != null) {
                        (cur.escapedThiefCases + escapedNewCase).takeLast(8)
                    } else cur.escapedThiefCases
                    val arrivalCityId = arrivedCity?.id ?: cur.player.currentCityId
                    val cityChanged = arrivedCity != null
                    val sameExternalPos = !cityChanged && cur.playerX == s.playerX && cur.playerZ == s.playerZ && cur.playerFloorY == s.playerFloorY
                    val playerChanged = goldDelta != 0 ||
                        raceGold != 0 ||
                        raceXp != 0 ||
                        cityChanged ||
                        (sameExternalPos && (
                            activeVehicle != cur.player.activeVehicle ||
                                parkedVehicleType != cur.player.parkedVehicleType ||
                                (parkedVehicleType != VehicleType.NONE &&
                                    (parkedVehicleX != cur.player.parkedVehicleX || parkedVehicleZ != cur.player.parkedVehicleZ))
                            ))
                    val updatedPlayer = if (playerChanged) {
                        val nextXpAfterRace = cur.player.xp + raceXp
                        cur.player.copy(
                            gold = (cur.player.gold + goldDelta + raceGold).coerceAtLeast(0),
                            xp = nextXpAfterRace,
                            level = (1 + nextXpAfterRace / 180).coerceAtLeast(cur.player.level),
                            currentCityId = arrivalCityId,
                            activeVehicle = if (sameExternalPos || cityChanged) activeVehicle else cur.player.activeVehicle,
                            parkedVehicleType = if (sameExternalPos || cityChanged) parkedVehicleType else cur.player.parkedVehicleType,
                            parkedVehicleX = if (cityChanged) px else if (sameExternalPos) parkedVehicleX else cur.player.parkedVehicleX,
                            parkedVehicleZ = if (cityChanged) pz else if (sameExternalPos) parkedVehicleZ else cur.player.parkedVehicleZ
                        )
                    } else cur.player
                    val refreshedContractsForArrival = arrivedCity?.let {
                        buildCityCargoContracts(updatedPlayer.dayCount, updatedPlayer.cityDeliveriesDone, it.id)
                    } ?: cur.availableCargoContracts
                    var next = cur.copy(
                        playerX = if (sameExternalPos || cityChanged) px else cur.playerX,
                        playerFloorY = if (sameExternalPos || cityChanged) floorY else cur.playerFloorY,
                        playerY = if (sameExternalPos || cityChanged) py else cur.playerY,
                        playerZ = if (sameExternalPos || cityChanged) pz else cur.playerZ,
                        yawDeg = if (cityChanged) 0f else if (sameExternalPos && abs(yawDelta) > 0.0001f) (cur.yawDeg + yawDelta) % 360f else cur.yawDeg,
                        walkBobY = bobY,
                        walkSwayX = swayX,
                        vehicleSpeedMps = signedVehicleSpeed,
                        vehicleSteerNorm = smoothSteerNorm,
                        toolSwingProgress = toolSwing,
                        activeZone = if (sameExternalPos || cityChanged) zone else cur.activeZone,
                        crosshairTarget = nextTarget,
                        creatures = movedAfterTheft,
                        activeThief = thief,
                        activePolice = police,
                        activeCourier = courier,
                        activeRace = nextRace,
                        escapedThiefCases = updatedCasesAfterEscape,
                        availableCargoContracts = refreshedContractsForArrival,
                        activeCargoContract = if (cityChanged) null else cur.activeCargoContract,
                        incomingOrderAlert = newIncomingOrder ?: cur.incomingOrderAlert,
                        mapWaypointX = if (cityChanged) null else cur.mapWaypointX,
                        mapWaypointZ = if (cityChanged) null else cur.mapWaypointZ,
                        mapWaypointLabel = if (cityChanged) null else cur.mapWaypointLabel,
                        activePanel = when {
                            openPoliceModal && cur.activePanel == ActivePanel.NONE -> ActivePanel.POLICE_ENCOUNTER
                            openCourierModal && cur.activePanel == ActivePanel.NONE -> ActivePanel.COURIER_CODE
                            else -> cur.activePanel
                        },
                        stolenCreatureStash = updatedStash,
                        ambientParrotSpeech = speechBubble,
                        player = updatedPlayer,
                        toastMessage = raceToast ?: policeToast ?: courierToast ?: thiefToast ?: vehicleToast ?: cur.toastMessage,
                        simTimeSec = cur.simTimeSec + dt
                    )
                    if (autoArrest) {
                        next = applyPoliceArrestToState(next, autoCaught = true)
                    }
                    if (runBio) {
                        val bio = SimulationTicker.stepBiology4Hz(
                            next.player,
                            next.habitats,
                            next.creatures,
                            next.eggs,
                            dtSec = 0.25f,
                            nowMs = nowClockMs,
                            useRealTurkeyClock = true
                        )
                        if (bio.deadCreatureIds.isNotEmpty()) {
                            val deadCopy = bio.deadCreatureIds.toList()
                            viewModelScope.launch(Dispatchers.IO) {
                                repo.creatureDao.deleteByIds(deadCopy)
                            }
                        }
                        if (bio.newlyHatchedNames.isNotEmpty()) {
                            particles.spawnBurst3D(px, 1.5f, pz - 1.5f, 10, Color(0xFFFFD54F), kind = 0)
                            val remainingIds = bio.eggs.map { it.id }.toSet()
                            val hatchedEggIds = next.eggs.filter { it.id !in remainingIds }.map { it.id }
                            if (hatchedEggIds.isNotEmpty()) {
                                viewModelScope.launch(Dispatchers.IO) {
                                    hatchedEggIds.forEach { eid -> repo.eggFryDao.deleteById(eid) }
                                }
                            }
                        }
                        val rating = computeShopRating(bio.habitats, bio.creatures)
                        val customer = if (bio.player.shopOpen) {
                            next.activeCustomer?.let { cust ->
                                val np = cust.patience - 0.30f
                                if (np <= 0f) null else cust.copy(patience = np)
                            } ?: if (Random.nextFloat() < 0.08f) spawnCustomer(bio.player, bio.creatures, rating) else null
                        } else {
                            null
                        }

                        var spawnedThief = next.activeThief
                        var alarmMsg: String? = null
                        val allowThief = canSpawnThief(
                            shopOpen = bio.player.shopOpen,
                            hasActiveThief = spawnedThief != null,
                            cooldownSec = thiefCooldownSec,
                            dayCount = bio.player.dayCount,
                            gold = bio.player.gold,
                            creatureCount = bio.creatures.size
                        )
                        if (allowThief && Random.nextFloat() < 0.0045f) {
                            val shopCreatures = bio.creatures.filter { c ->
                                habMap[c.habitatId]?.let { it.zone == WorldZone.SHOP || it.zone == WorldZone.ROOM } == true
                            }
                            val cashCap = computeCashStealAmount(bio.player.gold)
                            val stealPet = shopCreatures.isNotEmpty() && (Random.nextFloat() < 0.65f || cashCap <= 0)
                            val coatLabel = THIEF_COATS.random()
                            val accLabel = THIEF_ACCESSORIES.random()
                            val escapeSpec = THIEF_ESCAPES.random()
                            if (stealPet) {
                                val victim = shopCreatures.random()
                                val vHab = habMap[victim.habitatId]
                                if (vHab != null) {
                                    thiefCooldownSec = 105f
                                    spawnedThief = ThiefProfile(
                                        id = "thief_${System.currentTimeMillis()}",
                                        name = THIEF_NAMES.random(),
                                        worldX = 6.5f + (Random.nextFloat() - 0.5f) * 3f,
                                        worldZ = 7.8f,
                                        phase = ThiefPhase.SNEAKING,
                                        stolenGold = 0,
                                        targetLabel = "${victim.name} (${vHab.title})",
                                        alertTimeLeft = 20f,
                                        isPetThief = true,
                                        targetX = vHab.gridX.toFloat(),
                                        targetZ = vHab.gridY.toFloat(),
                                        targetHabitatId = vHab.id,
                                        targetCreatureId = victim.id,
                                        coatColorLabel = coatLabel,
                                        accessoryLabel = accLabel,
                                        fleeDirectionLabel = escapeSpec.first,
                                        escapeX = escapeSpec.second,
                                        escapeZ = escapeSpec.third
                                    )
                                    alarmMsg = if (bio.player.hasSecurityAlarm) {
                                        soundEngine.playThiefAlarm()
                                        "ALARM! $coatLabel ($accLabel) hırsız '${victim.name}' kafesine sızıyor!"
                                    } else {
                                        "Dikkat! $coatLabel giyen şüpheli '${vHab.title}' yanına yaklaşıyor!"
                                    }
                                }
                            } else if (cashCap > 0) {
                                thiefCooldownSec = 105f
                                spawnedThief = ThiefProfile(
                                    id = "thief_${System.currentTimeMillis()}",
                                    name = THIEF_NAMES.random(),
                                    worldX = 6.5f + (Random.nextFloat() - 0.5f) * 3f,
                                    worldZ = 7.8f,
                                    phase = ThiefPhase.SNEAKING,
                                    stolenGold = 0,
                                    targetLabel = "Dükkan Kasası",
                                    alertTimeLeft = 18f,
                                    isPetThief = false,
                                    targetX = 7.0f,
                                    targetZ = -2.2f,
                                    coatColorLabel = coatLabel,
                                    accessoryLabel = accLabel,
                                    fleeDirectionLabel = escapeSpec.first,
                                    escapeX = escapeSpec.second,
                                    escapeZ = escapeSpec.third
                                )
                                alarmMsg = if (bio.player.hasSecurityAlarm) {
                                    soundEngine.playThiefAlarm()
                                    "ALARM ÇALDI! $coatLabel giyen hırsız kasaya sızıyor!"
                                } else {
                                    "Dikkat! Dükkan kapısından $coatLabel giyen şüpheli girdi!"
                                }
                            }
                        }

                        var spawnedPolice = next.activePolice
                        var policeDispatchMsg: String? = null
                        val allowPolice = shouldDispatchPolice(
                            creativeMode = bio.player.creativeMode,
                            taxDue = bio.player.taxDue,
                            taxOverdueDays = bio.player.taxOverdueDays,
                            hasActivePolice = spawnedPolice != null,
                            cooldownSec = policeCooldownSec
                        )
                        if (allowPolice && Random.nextFloat() < 0.08f) {
                            val fine = SimulationTicker.computeTaxFine(bio.player.taxDue, bio.player.taxOverdueDays)
                            val officer = POLICE_OFFICERS.random()
                            spawnedPolice = PoliceOfficerProfile(
                                id = "police_${System.currentTimeMillis()}",
                                officerName = officer,
                                rankTitle = "Maliye & Belediye Polisi",
                                worldX = 9.8f,
                                worldZ = 7.4f,
                                phase = PolicePhase.APPROACHING,
                                taxDueAtDispatch = bio.player.taxDue,
                                fineAmount = fine,
                                chaseTimerSec = 20f,
                                reason = "${bio.player.taxOverdueDays} gündür ödenmeyen ${bio.player.taxDue} Altın vergi borcu"
                            )
                            soundEngine.playPoliceSiren()
                            policeDispatchMsg = "POLİS DEVRIYESI GELDİ! $officer vergi borcu (${bio.player.taxDue}) + $fine Altın ceza kesiyor!"
                        }

                        val (progressedCases, capturedNotice) = stepPoliceCases4Hz(next.escapedThiefCases, 0.25f)

                        // Progress international cargo shipments every 0.25s
                        var shipmentGold = 0
                        var shipmentXp = 0
                        var shipmentDoneCount = 0
                        var shipmentToast: String? = null
                        val updatedShipments = if (next.activeShipments.isNotEmpty()) {
                            buildList {
                                for (sh in next.activeShipments) {
                                    val np = sh.progressSec + 0.25f
                                    if (np >= sh.totalDurationSec) {
                                        shipmentGold += sh.expectedPayoutGold
                                        shipmentXp += sh.xpReward
                                        shipmentDoneCount++
                                        shipmentToast = "DIŞ TİCARET TESLİMATI (${sh.countryCode}): +${sh.expectedPayoutGold} Altın kâr!"
                                        soundEngine.playCoinChime()
                                    } else {
                                        add(sh.copy(progressSec = np))
                                    }
                                }
                            }
                        } else next.activeShipments

                        // High wanted stars can also trigger a police patrol encounter when on the ground
                        if (spawnedPolice == null && bio.player.wantedLevel >= 3 && policeCooldownSec <= 0f &&
                            !bio.player.creativeMode && !activeVehicle.isAircraft && Random.nextFloat() < 0.05f
                        ) {
                            val bountyFine = bio.player.wantedLevel * 140
                            spawnedPolice = PoliceOfficerProfile(
                                id = "police_wanted_${System.currentTimeMillis()}",
                                officerName = "Komiser Kaya",
                                rankTitle = "Asayiş & Narkotik Timi",
                                worldX = (px + 11f).coerceIn(-52f, 84f),
                                worldZ = 7.4f,
                                phase = PolicePhase.APPROACHING,
                                taxDueAtDispatch = 0,
                                fineAmount = bountyFine,
                                chaseTimerSec = 18f,
                                reason = "Soygun Aranması (${bio.player.wantedLevel} Yıldız)"
                            )
                            soundEngine.playPoliceSiren()
                            policeDispatchMsg = "ARANMA ALARMI (${bio.player.wantedLevel}⭐): Polis devriyesi seni arıyor!"
                        }

                        val toast = when {
                            shipmentToast != null -> shipmentToast
                            capturedNotice != null -> capturedNotice
                            policeDispatchMsg != null -> policeDispatchMsg
                            alarmMsg != null -> alarmMsg
                            bio.newlyHatchedNames.isNotEmpty() -> "Yumurtadan çıktı: ${bio.newlyHatchedNames.first()}!"
                            bio.newlyUnlockedAlbumIds.isNotEmpty() -> "Yeni Albüm Kartı Açıldı!"
                            bio.alerts.isNotEmpty() -> bio.alerts.first()
                            else -> next.toastMessage
                        }
                        dirtySave = true
                        val totalBioXp = bio.player.xp + shipmentXp
                        next = next.copy(
                            player = bio.player.copy(
                                gold = bio.player.gold + shipmentGold,
                                xp = totalBioXp,
                                level = (1 + totalBioXp / 180).coerceAtLeast(bio.player.level),
                                tradeDealsDone = bio.player.tradeDealsDone + shipmentDoneCount
                            ),
                            habitats = bio.habitats,
                            creatures = bio.creatures,
                            eggs = bio.eggs,
                            shopRating = rating,
                            activeCustomer = customer,
                            activeThief = spawnedThief,
                            activePolice = spawnedPolice,
                            escapedThiefCases = progressedCases,
                            activeShipments = updatedShipments,
                            toastMessage = toast,
                            urgentCareCount = countUrgentCare(bio.habitats),
                            vetAlertCount = countVetAlerts(bio.creatures)
                        )
                    }
                    next
                }

        if (saveAccumulator >= 14.0f && dirtySave) {
            saveAccumulator = 0f
            dirtySave = false
            persistSnapshot(pushed)
        }
    }

    private fun stairSurfaceY(x: Float): Float = (((x - 8.60f) / 4.00f).coerceIn(0f, 1f)) * 4.12f

    private fun isStreetMarginSafe(x: Float, z: Float, floorY: Float): Boolean {
        if (floorY >= 2.20f) return false
        if (x in cachedHabMinX..cachedHabMaxX && z in cachedHabMinZ..cachedHabMaxZ) return false
        return (x in -267.5f..317.5f && (
            (z in 5.48f..10.32f) ||
                (z in -37.55f..-30.95f) ||
                (z in -85.55f..-78.45f) ||
                (z in -135.55f..-129.45f) ||
                (z in -195.55f..-188.45f) ||
                (z in -255.55f..-248.45f)
            )) ||
            (z in -255.55f..10.32f && (
                (x in -205.75f..-199.25f) ||
                    (x in -94.55f..-88.45f) ||
                    (x in 108.45f..114.55f) ||
                    (x in 184.45f..190.95f) ||
                    (x in 258.45f..264.95f)
                ))
    }

    private fun isWalkableWithMargin(x: Float, z: Float, floorY: Float, habitats: List<HabitatEntity>): Boolean {
        if (isStreetMarginSafe(x, z, floorY)) return true
        val m = 0.22f
        if (!isArchitectureWalkable(x, z, floorY) ||
            !isArchitectureWalkable(x + m, z, floorY) ||
            !isArchitectureWalkable(x - m, z, floorY) ||
            !isArchitectureWalkable(x, z + m, floorY) ||
            !isArchitectureWalkable(x, z - m, floorY)
        ) {
            return false
        }
        if (x < cachedHabMinX || x > cachedHabMaxX || z < cachedHabMinZ || z > cachedHabMaxZ) {
            return true
        }
        val onUpstairs = floorY >= 2.20f
        for (h in habitats) {
            if (onUpstairs != (h.zone == WorldZone.UPSTAIRS)) continue
            val isLarge = h.type.name.startsWith("AVIARY") || h.type.name.startsWith("POND")
            val rad = (if (isLarge) 1.30f else 0.72f) + m
            if (abs(x - h.gridX.toFloat()) < rad && abs(z - h.gridY.toFloat()) < rad) {
                return false
            }
        }
        return true
    }

    private fun isWalkable(x: Float, z: Float, floorY: Float, habitats: List<HabitatEntity>): Boolean {
        if (!isArchitectureWalkable(x, z, floorY)) return false
        if (x < cachedHabMinX || x > cachedHabMaxX || z < cachedHabMinZ || z > cachedHabMaxZ) {
            return true
        }
        val onUpstairs = floorY >= 2.20f
        for (h in habitats) {
            if (onUpstairs != (h.zone == WorldZone.UPSTAIRS)) continue
            val isLarge = h.type.name.startsWith("AVIARY") || h.type.name.startsWith("POND")
            val rad = if (isLarge) 1.30f else 0.72f
            if (abs(x - h.gridX.toFloat()) < rad && abs(z - h.gridY.toFloat()) < rad) {
                return false
            }
        }
        return true
    }

    private fun isArchitectureWalkable(x: Float, z: Float, floorY: Float): Boolean {
        // Staircase & Top Landing Box (shared bridge between Ground Floor and 2nd Floor)
        if (x in 8.45f..13.88f && z in 0.12f..1.80f) {
            if (z !in 0.22f..1.70f) return false
            val sy = stairSurfaceY(x)
            return abs(floorY - sy) <= 0.95f
        }

        // 2nd Floor Loft + Open-Air Terrace Balcony
        if (floorY >= 2.20f) {
            val inLoft = x in -9.55f..13.55f && z in -9.55f..1.85f
            val inBalcony = x in -1.75f..11.75f && z in 1.80f..4.25f
            if (!inLoft && !inBalcony) return false
            if (z in 1.72f..2.26f && (x < 3.55f || x > 7.25f)) return false
            if (x in 8.32f..12.60f && z in -0.04f..1.85f) return false
            if (x in -8.95f..-4.05f && z in -8.75f..-7.25f) return false
            if (x in -8.95f..-7.35f && z in -7.25f..-4.45f) return false
            if (x in -6.75f..-4.65f && z in -6.45f..-4.95f) return false
            if (x in 0.25f..1.75f && z in 2.70f..4.00f) return false
            if (x in 8.85f..11.55f && z in 3.70f..4.45f) return false
            return true
        }

        // Mega Metropolis 600m x 340m Grid Bounds (X: -268..318, Z: -260..29.6)
        if (x < -268f || x > 318f || z < -260f || z > 29.6f) return false
        if (z > 13.5f && !((z <= 29.6f && x in 4.45f..8.55f) || (z in 27.6f..29.6f && x in 1.5f..11.5f))) return false

        // O(1) Fast-Path: All 6 Mega E-W Avenues + 7 N-S Boulevards + Twin Airport Runways
        if ((z in 5.25f..10.55f) ||
            (z in -37.8f..-30.7f) ||
            (z in -85.8f..-78.2f) ||
            (z in -135.8f..-129.2f) ||
            (z in -195.8f..-188.2f) ||
            (z in -255.8f..-248.2f) ||
            (z in -24.5f..-20.2f && x in -88.2f..108.2f) ||
            (x in -206.0f..-199.0f && z in -255.8f..10.55f) ||
            (x in -94.8f..-88.2f && z in -255.8f..10.55f) ||
            (x in -35.6f..-30.6f && z in -255.8f..5.25f) ||
            (x in 50.6f..55.6f && z in -255.8f..5.25f) ||
            (x in 108.2f..114.8f && z in -255.8f..10.55f) ||
            (x in 184.2f..191.2f && z in -255.8f..10.55f) ||
            (x in 258.2f..265.2f && z in -255.8f..10.55f) ||
            (x in -196.0f..-96.0f && z in -64.0f..-50.0f) ||
            (x in -260.0f..-208.0f && z in -124.0f..-104.0f)
        ) {
            return true
        }

        // O(1) 64m Spatial Grid Check for Mega-City Skyscrapers, Stadium, Hospital, Villas, Airport & Hubs
        if (hasCityBlockCollision(x, z)) return false

        // Personal Room & Pet Shop Walls + North Sandbox Perimeter Fence (gate open at X=19..27)
        if (x in -10.3f..14.1f && z in -10.4f..-9.45f) return false
        if (x in -10.3f..-9.55f && z in -10.0f..2.2f) return false
        if (x in -10.0f..-7.65f && z in -10.0f..-7.25f) return false
        if (x in -10.0f..-7.45f && z in -3.45f..-1.35f) return false
        if (x in -10.0f..14.0f && z in -10.4f..-9.05f && (x in 0.9f..4.6f || x in 9.4f..13.3f)) return false
        if (abs(x - 0f) < 0.45f && z in -10.0f..2.2f && (z < -5.5f || z > -1.5f)) return false
        if (abs(x - 14f) < 0.45f && z in -10.0f..2.2f && (z < -5.5f || z > -1.5f)) return false
        if (abs(z - 2f) < 0.45f && x in -10.2f..14.0f && (x < 4.75f || x > 8.25f)) return false
        if (x in 5.45f..8.55f && z in -2.70f..-1.20f) return false
        if (x in 14.0f..50.0f && z in -20.2f..-19.7f && x !in 19.0f..27.0f) return false
        if (x in 49.65f..50.25f && z in -20.0f..2.2f) return false

        // Veteriner Kliniği Walls (X: 35..46, Z: -7.5..2.0, Door X: 38.55..42.45) & Exam Counter
        if (x in 34.7f..46.3f && z in -7.8f..-7.2f) return false
        if (x in 34.7f..35.3f && z in -7.5f..2.2f) return false
        if (x in 45.7f..46.3f && z in -7.5f..2.2f) return false
        if (z in 1.75f..2.25f && x in 34.7f..46.3f && (x < 38.55f || x > 42.45f)) return false
        if (x in 39.2f..41.8f && z in -4.35f..-2.95f) return false

        // Polis Karakolu Walls (X: -48..-36.5, Z: -7.5..2.0, Door X: -43.5..-40.5) & Reception Desk
        if (x in -48.3f..-36.3f && z in -7.8f..-7.2f) return false
        if (x in -48.3f..-47.7f && z in -7.5f..2.2f) return false
        if (x in -36.8f..-36.3f && z in -7.5f..2.2f) return false
        if (z in 1.75f..2.25f && x in -48.3f..-36.3f && (x < -43.45f || x > -40.55f)) return false
        if (x in -43.7f..-40.3f && z in -4.5f..-3.1f) return false

        // Şehir Oto & Motor Galerisi Walls (X: 56.5..68.5, Z: -7.5..2.0, Door X: 60.5..64.5) & Desk
        if (x in 56.3f..68.7f && z in -7.8f..-7.2f) return false
        if (x in 56.3f..56.8f && z in -7.5f..2.2f) return false
        if (x in 68.2f..68.7f && z in -7.5f..2.2f) return false
        if (z in 1.75f..2.25f && x in 56.3f..68.7f && (x < 60.55f || x > 64.45f)) return false
        if (x in 60.7f..64.3f && z in -4.5f..-3.1f) return false

        return true
    }

    private fun isWaterNavigable(x: Float, z: Float): Boolean {
        val inOceanCoast = z >= 14.3f || x <= -276f || x >= 326f || z <= -272f
        if (!inOceanCoast) return false
        // Avoid pier solid wooden planks & T-head dock
        if (x in 3.8f..9.2f && z in 13.8f..30.2f) return false
        if (x in 1.0f..12.0f && z in 27.1f..30.2f) return false
        // Avoid lighthouse rocky headland (-28..-20, 28..36)
        if (x in -28.6f..-19.4f && z in 27.4f..36.6f) return false
        return true
    }

    private fun isInsideSmallBuildingRoom(x: Float, z: Float, floorY: Float): Boolean {
        if (floorY >= 2.2f) return false
        return (x in -10.3f..14.1f && z in -10.3f..2.2f) ||
            (x in 34.7f..46.3f && z in -7.7f..2.2f) ||
            (x in -48.3f..-36.3f && z in -7.7f..2.2f) ||
            (x in 56.3f..68.7f && z in -7.7f..2.2f)
    }

    private fun isOutdoorsForVehicle(x: Float, z: Float, floorY: Float): Boolean {
        if (floorY >= 1.0f) return false
        if (z > 2.25f || z < -8.5f) return true
        if (x in 14.3f..34.7f && z >= -19.8f) return true
        if (x in 46.3f..56.3f) return true
        if (x in -36.3f..-27.3f) return true
        if (x < -48.3f || x > 68.7f) return true
        return false
    }

    private fun detectZone(
        x: Float,
        z: Float,
        floorY: Float = liveRenderState.playerFloorY,
        isAircraft: Boolean = liveRenderState.player.activeVehicle.isAircraft
    ): WorldZone = when {
        z > 34f || x < -278f || x > 328f || z < -274f -> WorldZone.OPEN_SEA
        x <= -95f && z in -132f..-34f -> WorldZone.CITY_AIRPORT
        isAircraft && floorY >= 3.2f -> WorldZone.AIRPORT_HELIPAD
        floorY >= 2.20f -> WorldZone.UPSTAIRS
        z > 13.5f -> WorldZone.PIER
        z <= -84f -> WorldZone.NORTH_VILLAS
        z in -78f..-36f && x in -34f..50f -> WorldZone.CENTRAL_PARK
        z in -78f..-36f && x in 56f..112f -> WorldZone.LOGISTICS_HUB
        x >= 112f -> WorldZone.EAST_PLAZA
        x in -36.0f..-28.0f && z in 1.0f..11.5f -> if (z < 6.0f) WorldZone.BANK_PLAZA else WorldZone.AIRPORT_HELIPAD
        x in 46.5f..54.5f && z in 7.0f..13.5f -> WorldZone.TRADE_PORT
        x in -48.2f..-36.3f && z in -7.6f..2.3f -> WorldZone.POLICE_STATION
        x in 56.3f..68.7f && z in -7.6f..2.3f -> WorldZone.CITY_CENTER
        x in 34.8f..46.2f && z in -7.6f..2.3f -> WorldZone.VET_CLINIC
        z > 2.2f || z < -20.0f || x < -10.2f || x > 50.0f -> WorldZone.STREET
        x < 0f -> WorldZone.ROOM
        x < 14f -> WorldZone.SHOP
        else -> WorldZone.SANDBOX
    }

    private fun computeCrosshairTarget(
        px: Float,
        py: Float,
        pz: Float,
        yawDeg: Float,
        pitchDeg: Float,
        habitats: List<HabitatEntity>,
        creatures: List<CreatureEntity>,
        customer: CustomerProfile?,
        thief: ThiefProfile?,
        police: PoliceOfficerProfile?,
        courier: CourierProfile?,
        unboxedCrates: List<CargoCrateItem>,
        activeContract: CityCargoContract?,
        activeVehicle: VehicleType,
        parkedVehicleType: VehicleType,
        parkedVehicleX: Float,
        parkedVehicleZ: Float,
        shopOpen: Boolean,
        tool: ActiveTool,
        pendingCrateRewards: Int
    ): CrosshairTarget {
        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val dx = (sin(yawRad) * cos(pitchRad)).toFloat()
        val dy = sin(pitchRad).toFloat()
        val dz = (-cos(yawRad) * cos(pitchRad)).toFloat()
        val onGroundFloor = py < 3.4f

        // 1. Check Thief first (ground floor/street, high priority, up to 6.0m!)
        if (thief != null && onGroundFloor) {
            val tx = thief.worldX - px
            val tz = thief.worldZ - pz
            val dist = hypot(tx, tz)
            val dot = (tx * dx + tz * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 6.0f && dot > 0.70f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.THIEF,
                    label = "HIRSIZ (${thief.name})",
                    subtitle = "${thief.coatColorLabel} • ${dist.roundToInt()}m • Dokunarak yakala!"
                )
            }
        }

        // 1b. Check Police Officer (tax enforcement & citations)
        if (police != null && police.phase != PolicePhase.LEAVING && onGroundFloor) {
            val polX = police.worldX - px
            val polZ = police.worldZ - pz
            val dist = hypot(polX, polZ)
            val dot = (polX * dx + polZ * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 6.0f && dot > 0.70f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.POLICE,
                    label = "${police.rankTitle}: ${police.officerName}",
                    subtitle = "Vergi & Ceza Tutanağı (${police.taxDueAtDispatch + police.fineAmount} Altın) • Dokun!"
                )
            }
        }

        // 1c. Check Courier NPC (asking for 4-digit delivery code)
        if (courier != null && courier.phase != CourierPhase.WALKING_OUT && onGroundFloor) {
            val cx = courier.worldX - px
            val cz = courier.worldZ - pz
            val dist = hypot(cx, cz)
            val dot = (cx * dx + cz * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 5.0f && dot > 0.72f) {
                val sub = if (courier.phase == CourierPhase.WAITING_CODE) {
                    "Kargo Kodu istiyor (SMS: ${courier.expectedCode}) • Dokun & Kodu Ver!"
                } else {
                    "${courier.summaryLabel} teslimatı getiriyor..."
                }
                return CrosshairTarget(
                    kind = CrosshairHitKind.COURIER,
                    label = courier.courierName,
                    subtitle = sub
                )
            }
        }

        // 1d. Active City Cargo Drop Recipient / Scammer Encounter
        if (activeContract != null && onGroundFloor) {
            val bx = activeContract.targetX - px
            val bz = activeContract.targetZ - pz
            val dist = hypot(bx, bz)
            val dot = (bx * dx + bz * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 7.5f && dot > 0.60f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.CARGO_DROP,
                    label = "Sipariş ${activeContract.orderNumber}: ${activeContract.recipientName}",
                    subtitle = "Kod (${activeContract.deliveryCode}) sor & doğrula — Dokun!"
                )
            }
        }

        // 2. Check Shop Customer (at ground counter X=6.8, Z=-0.6)
        if (customer != null && onGroundFloor) {
            val cx = 6.8f - px
            val cz = -0.6f - pz
            val dist = hypot(cx, cz)
            val dot = (cx * dx + cz * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 4.5f && dot > 0.76f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.CUSTOMER,
                    label = "Müşteri: ${customer.archetypeTitle}",
                    subtitle = "Teklif: ${customer.currentOffer} Altın • Sabır %${customer.patience.roundToInt()}"
                )
            }
        }

        // 3. Physical Cargo Crates in Shop (Must open crate to unpack animals/cages/supplies!)
        if (onGroundFloor && unboxedCrates.isNotEmpty()) {
            var bestCrate: CargoCrateItem? = null
            var bestCrateDist = 4.2f
            for (crate in unboxedCrates) {
                val crx = crate.worldX - px
                val crz = crate.worldZ - pz
                val d = hypot(crx, crz)
                if (d < bestCrateDist) {
                    val dot = (crx * dx + crz * dz) / d.coerceAtLeast(0.01f)
                    if (dot > 0.72f) {
                        bestCrateDist = d
                        bestCrate = crate
                    }
                }
            }
            if (bestCrate != null) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.CARGO_CRATE,
                    label = "Kargo Kutusu: ${bestCrate.label}",
                    subtitle = if (bestCrate.needsCourierCode) {
                        "Kargocuya Kodu (${bestCrate.deliveryCode}) verince açılır!"
                    } else {
                        "Dokunarak kutuyu aç ve içeriği yerleştir!"
                    },
                    crateId = bestCrate.id
                )
            }
        }

        // 3b. Ground floor stations & city desks
        if (onGroundFloor) {
            if (pendingCrateRewards > 0) {
                val crx = 4.5f - px
                val crz = -2.0f - pz
                val crDist = hypot(crx, crz)
                if (crDist < 3.8f && (crx * dx + crz * dz) / crDist.coerceAtLeast(0.01f) > 0.74f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.DELIVERY_CRATE,
                        label = "Toptancı Bonus Kolisi ($pendingCrateRewards)",
                        subtitle = "Açarak bonus Dal Darı, İlaç ve Altın al!"
                    )
                }
            }

            // Parked Vehicle outdoors
            if (activeVehicle == VehicleType.NONE && parkedVehicleType != VehicleType.NONE) {
                val pvx = parkedVehicleX - px
                val pvz = parkedVehicleZ - pz
                val pvDist = hypot(pvx, pvz)
                if (pvDist < 4.8f && (pvx * dx + pvz * dz) / pvDist.coerceAtLeast(0.01f) > 0.72f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.PARKED_VEHICLE,
                        label = parkedVehicleType.title,
                        subtitle = "Dokunarak araca bin (${parkedVehicleType.speedMps.roundToInt()} m/s)"
                    )
                }
            }

            // Polis Karakolu Desk (X=-42.0, Z=-3.6)
            val psx = -42.0f - px
            val psz = -3.6f - pz
            val psDist = hypot(psx, psz)
            if (psDist < 5.2f && (psx * dx + psz * dz) / psDist.coerceAtLeast(0.01f) > 0.70f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.POLICE_STATION,
                    label = "Polis Karakolu: Komiser Kaya",
                    subtitle = "Hırsız şikayeti yap, bilgi ver & %50 geri ödeme al"
                )
            }

            // Oto, Motor, Tekne & Hava Aracı Galerisi Desk (X=62.5, Z=-3.6)
            val cdx = 62.5f - px
            val cdz = -3.6f - pz
            val cdDist = hypot(cdx, cdz)
            if (cdDist < 5.4f && (cdx * dx + cdz * dz) / cdDist.coerceAtLeast(0.01f) > 0.70f) {
                val totalV = VehicleType.entries.count { it != VehicleType.NONE }
                return CrosshairTarget(
                    kind = CrosshairHitKind.CITY_DEALERSHIP,
                    label = "Oto, Tekne & Hava Aracı Galerisi",
                    subtitle = "$totalV Araç (Tekne, Uçak, Helikopter dahil) & Kargo"
                )
            }

            // Şehir Bankası & Borsa & Soygun Kasası (X=-32.0, Z=-1.5)
            val bkx = -32.0f - px
            val bkz = -1.5f - pz
            val bkDist = hypot(bkx, bkz)
            if (bkDist < 5.8f && (bkx * dx + bkz * dz) / bkDist.coerceAtLeast(0.01f) > 0.68f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.BANK_VAULT,
                    label = "Şehir Bankası & Kuyumcu Kasası",
                    subtitle = "Banka/Borsa veya Gece Soygun Operasyonu!"
                )
            }

            // Uluslararası Dış Ticaret Limanı (X=49.5, Z=12.0)
            val tpx = 49.5f - px
            val tpz = 12.0f - pz
            val tpDist = hypot(tpx, tpz)
            if (tpDist < 5.8f && (tpx * dx + tpz * dz) / tpDist.coerceAtLeast(0.01f) > 0.68f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.TRADE_PORT,
                    label = "Uluslararası Ticaret & Gümrük Limanı",
                    subtitle = "8 Ülke ile İhracat/İthalat & Hisse Borsası"
                )
            }

            // Havaalanı Helipad Pisti (X=-32.5, Z=12.0)
            val hpx = -32.5f - px
            val hpz = 12.0f - pz
            val hpDist = hypot(hpx, hpz)
            if (hpDist < 5.8f && (hpx * dx + hpz * dz) / hpDist.coerceAtLeast(0.01f) > 0.68f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.HELIPAD,
                    label = "Şehir Helipad & Uçuş Pisti",
                    subtitle = "Hava Araçları & Gökyüzü Halkası Yarışları"
                )
            }

            // Uluslararası Havalimanı Terminali (X=-112.0, Z=-57.0)
            val apx = -112.0f - px
            val apz = -57.0f - pz
            val apDist = hypot(apx, apz)
            if (apDist < 12.0f && (apx * dx + apz * dz) / apDist.coerceAtLeast(0.01f) > 0.65f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.SKY_TRAVEL_GATE,
                    label = "Uluslararası Havalimanı & Rota Haritası",
                    subtitle = "Haritayı açıp denizaşırı şehirlere uçuş rotası çiz!"
                )
            }

            // Zincir Market Şube Noktaları (Merkez veya diğer şehirler)
            val curCity = liveRenderState.player.currentCityId
            for (br in CityAndChainCatalog.chainBranches) {
                if (br.cityId != curCity) continue
                val bx = br.worldX - px
                val bz = br.worldZ - pz
                val bDist = hypot(bx, bz)
                if (bDist < 7.2f && (bx * dx + bz * dz) / bDist.coerceAtLeast(0.01f) > 0.68f) {
                    val owned = liveRenderState.chainBranches.any { it.id == br.id }
                    return CrosshairTarget(
                        kind = CrosshairHitKind.CHAIN_BRANCH,
                        label = br.name,
                        subtitle = if (owned) "Şuben açık • İşçi al & gelir topla" else "Satılık Şube (${br.purchasePrice} Altın) • Dokun!"
                    )
                }
            }

            val sx = 4.2f - px
            val sz = 1.7f - pz
            val sDist = hypot(sx, sz)
            if (sDist < 4.0f && (sx * dx + sz * dz) / sDist.coerceAtLeast(0.01f) > 0.76f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.SHOP_SIGN,
                    label = "Dükkan Tabelası: ${if (shopOpen) "AÇIK" else "KAPALI"}",
                    subtitle = "Dokunarak kapıyı aç/kapat"
                )
            }

            val kx = 7.0f - px
            val kz = -2.0f - pz
            val kDist = hypot(kx, kz)
            if (kDist < 4.0f && (kx * dx + kz * dz) / kDist.coerceAtLeast(0.01f) > 0.76f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.COUNTER,
                    label = "Kasa & Yönetim Tableti",
                    subtitle = "Vergi, kira, personel ve güvenlik alarmı"
                )
            }
        }

        // 5. Check 3D Habitats (Floor-filtered 3D distance & dot product)
        var bestHab: HabitatEntity? = null
        var bestDist = 5.5f
        for (h in habitats) {
            val habBaseY = if (h.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            val hy = (habBaseY + 1.15f) - py
            if (abs(hy) > 2.8f) continue
            val hx = h.gridX.toFloat() - px
            val hz = h.gridY.toFloat() - pz
            val d = kotlin.math.sqrt(hx * hx + hy * hy + hz * hz)
            if (d < bestDist) {
                val dot = (hx * dx + hy * dy + hz * dz) / d.coerceAtLeast(0.01f)
                if (dot > 0.78f) {
                    bestDist = d
                    bestHab = h
                }
            }
        }
        if (bestHab != null) {
            val count = creatures.count { it.habitatId == bestHab.id }
            val sub = if (bestHab.type.isAquatic) {
                "$count/${bestHab.type.capacity} Balık • ${String.format("%.1f", bestHab.tempC)}°C • NH₃ ${String.format("%.2f", bestHab.ammonia)}"
            } else {
                "$count/${bestHab.type.capacity} Kuş • Yem %${bestHab.foodLevel.roundToInt()} • Temiz %${bestHab.cleanliness.roundToInt()}"
            }
            return CrosshairTarget(
                kind = CrosshairHitKind.HABITAT,
                label = bestHab.title,
                subtitle = sub,
                habitatId = bestHab.id
            )
        }

        // 5b. Check Personal Bed at (-8.8, -8.6) on ground floor
        if (onGroundFloor) {
            val bx = -8.8f - px
            val bz = -8.6f - pz
            val bDist = hypot(bx, bz)
            if (bDist < 4.0f && (bx * dx + bz * dz) / bDist.coerceAtLeast(0.01f) > 0.76f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.BED,
                    label = "Kişisel Yatak",
                    subtitle = "Uyu, sabahı aç ve yumurtaları hızlandır"
                )
            }

            // 6. Check Tea Gazebos at (1, 11) and (24, -1)
            for (gIdx in 0 until 2) {
                val tx = TEA_GAZEBO_X[gIdx] - px
                val tz = TEA_GAZEBO_Z[gIdx] - pz
                val tDist = hypot(tx, tz)
                if (tDist < 4.5f && (tx * dx + tz * dz) / tDist.coerceAtLeast(0.01f) > 0.76f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.TEA_GAZEBO,
                        label = "Mahalle Çay Çardağı",
                        subtitle = "Dinlen, neşelen ve +1 İtibar kazan"
                    )
                }
            }

            // 6b. Check Veterinarian Dr. Selin & Clinic Counter (X=40.5, Z=-3.5)
            val vx = 40.5f - px
            val vz = -3.5f - pz
            val vDist = hypot(vx, vz)
            if (vDist < 5.0f && (vx * dx + vz * dz) / vDist.coerceAtLeast(0.01f) > 0.72f) {
                val sickOrStarving = creatures.count { it.disease != DiseaseType.NONE || it.unfedHours >= 20f || it.health < 85f }
                return CrosshairTarget(
                    kind = CrosshairHitKind.VET_CLINIC,
                    label = "Veteriner Dr. Selin",
                    subtitle = if (sickOrStarving > 0) "$sickOrStarving canlı muayene/tedavi bekliyor!" else "Klinik muayene, vitamin ve ilaç"
                )
            }

            // 7. Check Pier Boats & Water
            val dockBoatDist = hypot(px - 10.5f, pz - 25.0f)
            if (pz > 16.0f && dockBoatDist < 11.5f && dx > -0.15f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.PIER_BOAT_DOCK,
                    label = "İskele Tekne Rıhtımı",
                    subtitle = "Tekne / Yat al veya hemen denize açıl!"
                )
            }
            if (pz > 13.0f && dz > 0.15f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.PIER_WATER,
                    label = "Sahil İskelesi",
                    subtitle = "Oltanı atıp nadir balık ve altın yakala"
                )
            }

            // 8. Ground raycast for Sandbox Building
            if (tool == ActiveTool.BUILD_MODE && dy < -0.05f) {
                val t = (-py / dy).coerceIn(1.5f, 11.0f)
                val gx = (px + dx * t).roundToInt().coerceIn(-27, 48)
                val gz = (pz + dz * t).roundToInt().coerceIn(-19, 12)
                return CrosshairTarget(
                    kind = CrosshairHitKind.SANDBOX_GROUND,
                    label = "İnşa Konumu ($gx, $gz)",
                    subtitle = SpeciesCatalog.sandboxById(liveRenderState.selectedBuildItemId)?.name ?: "Yapı",
                    gridX = gx,
                    gridZ = gz
                )
            }
        }

        return CrosshairTarget()
    }

    fun setMoveJoystick(x: Float, y: Float) {
        moveStickX = x.coerceIn(-1f, 1f)
        moveStickY = y.coerceIn(-1f, 1f)
    }

    fun setVehicleSteer(steer: Float) {
        vehicleSteerInput = steer.coerceIn(-1f, 1f)
    }

    fun setVehicleThrottle(throttle: Float) {
        vehicleThrottleInput = throttle.coerceIn(-1f, 1f)
    }

    fun toggleVehicleCamera() {
        soundEngine.playUiPop()
        mutateState { st ->
            val nextCockpit = !st.vehicleCockpitView
            st.copy(
                vehicleCockpitView = nextCockpit,
                toastMessage = if (nextCockpit) "İç Kokpit Kamerası" else "3. Şahıs Dış Araç Kamerası"
            )
        }
    }

    fun honkVehicleHorn() {
        val v = liveRenderState.player.activeVehicle
        soundEngine.playVehicleHorn(
            isAircraft = v.isAircraft,
            isBoat = v.isWatercraft && !v.isAircraft
        )
    }

    fun toggleSprint() {
        soundEngine.playUiPop()
        mutateState { it.copy(isSprinting = !it.isSprinting) }
    }

    fun addLookDelta(dYawDeg: Float, dPitchDeg: Float) {
        mutateState(syncHud = false) { st ->
            st.copy(
                yawDeg = (st.yawDeg + dYawDeg) % 360f,
                pitchDeg = (st.pitchDeg + dPitchDeg).coerceIn(-42f, 45f)
            )
        }
    }

    fun triggerCrosshairAction() {
        toolSwing = 1.0f
        val s = liveRenderState
        val target = s.crosshairTarget
        when (target.kind) {
            CrosshairHitKind.THIEF -> catchActiveThief()
            CrosshairHitKind.POLICE -> openPanel(ActivePanel.POLICE_ENCOUNTER)
            CrosshairHitKind.COURIER -> openPanel(ActivePanel.COURIER_CODE)
            CrosshairHitKind.CARGO_CRATE -> target.crateId?.let { unpackCargoCrate(it) }
            CrosshairHitKind.POLICE_STATION -> openPanel(ActivePanel.POLICE_STATION)
            CrosshairHitKind.CITY_DEALERSHIP -> openPanel(ActivePanel.VEHICLE_CARGO)
            CrosshairHitKind.BANK_VAULT -> openPanel(ActivePanel.HEIST_ACTIVITIES)
            CrosshairHitKind.TRADE_PORT -> openPanel(ActivePanel.GLOBAL_TRADE)
            CrosshairHitKind.HELIPAD -> openPanel(ActivePanel.VEHICLE_CARGO)
            CrosshairHitKind.SKY_TRAVEL_GATE -> openPanel(ActivePanel.WORLD_MAP)
            CrosshairHitKind.CHAIN_BRANCH -> openPanel(ActivePanel.STAFF_UPGRADES)
            CrosshairHitKind.CARGO_DROP -> openDeliveryVerify()
            CrosshairHitKind.PARKED_VEHICLE -> toggleMountVehicle()
            CrosshairHitKind.CUSTOMER -> openPanel(ActivePanel.HAGGLE_COUNTER)
            CrosshairHitKind.DELIVERY_CRATE -> openDeliveryCrate()
            CrosshairHitKind.SHOP_SIGN -> toggleShopOpen()
            CrosshairHitKind.COUNTER -> openPanel(ActivePanel.STAFF_UPGRADES)
            CrosshairHitKind.BED -> sleepInBed()
            CrosshairHitKind.TEA_GAZEBO -> restAtTeaGarden()
            CrosshairHitKind.PIER_WATER -> openPanel(ActivePanel.PIER_FISHING)
            CrosshairHitKind.PIER_BOAT_DOCK -> openBoatDealership()
            CrosshairHitKind.VET_CLINIC -> openPanel(ActivePanel.VET_CLINIC)
            CrosshairHitKind.HABITAT -> {
                val hab = s.habitats.firstOrNull { it.id == target.habitatId }
                if (hab != null) applyToolOnHabitat(hab)
            }
            CrosshairHitKind.SANDBOX_GROUND -> {
                if (s.activeTool == ActiveTool.BUILD_MODE) {
                    placeSandboxItemAt(target.gridX, target.gridZ, s.selectedBuildItemId)
                }
            }
            CrosshairHitKind.NONE -> {
                if (s.activeTool == ActiveTool.BUILD_MODE) {
                    val yawRad = Math.toRadians(s.yawDeg.toDouble())
                    val gx = (s.playerX + sin(yawRad) * 3.5).roundToInt().coerceIn(-27, 48)
                    val gz = (s.playerZ - cos(yawRad) * 3.5).roundToInt().coerceIn(-19, 12)
                    placeSandboxItemAt(gx, gz, s.selectedBuildItemId)
                }
            }
        }
    }

    fun openDeliveryCrate() {
        val pending = liveRenderState.pendingCrateRewards
        if (pending <= 0) {
            showToast("Şu an açılacak kargo kolisi yok. Toptancıdan sipariş verin!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(4.5f, 1.0f, -2.0f, 16, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val p = st.player
            val nextXp = p.xp + 20
            st.copy(
                pendingCrateRewards = (st.pendingCrateRewards - 1).coerceAtLeast(0),
                player = p.copy(
                    milletCount = p.milletCount + 2,
                    medicineCount = p.medicineCount + 1,
                    gold = p.gold + 45,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(p.level)
                ),
                toastMessage = "Kargo kolisi açıldı! +2 Dal Darı, +1 İlaç ve +45 Altın iade bonusu!"
            )
        }
        dirtySave = true
    }

    fun quickCareAllHabitats() {
        val s = liveRenderState
        if (s.habitats.isEmpty()) return
        soundEngine.playWaterSplash()
        var caredCount = 0
        val updatedHabitats = s.habitats.map { h ->
            if (h.type.isAquatic) {
                if (h.algaeLevel > 10f || h.ammonia > 0.25f || h.waterFillPercent < 98f) {
                    caredCount++
                    h.copy(
                        algaeLevel = 0f,
                        filterDirtiness = 5f,
                        ammonia = h.ammonia * 0.65f,
                        nitrite = h.nitrite * 0.65f,
                        nitrate = h.nitrate * 0.70f,
                        waterFillPercent = 100f,
                        oxygen = (h.oxygen + 12f).coerceAtMost(100f)
                    )
                } else h
            } else {
                if (h.foodLevel < 90f || h.waterFreshness < 90f || h.cleanliness < 90f) {
                    caredCount++
                    h.copy(foodLevel = 100f, waterFreshness = 100f, cleanliness = 100f)
                } else h
            }
        }
        val nowMs = System.currentTimeMillis()
        val updatedCreatures = s.creatures.map { cr ->
            cr.copy(
                hunger = (cr.hunger + 35f).coerceAtMost(100f),
                thirst = 100f,
                lastFedMs = nowMs,
                unfedHours = 0f
            )
        }
        val nextRating = computeShopRating(updatedHabitats, updatedCreatures)
        mutateState { st ->
            val p = st.player
            val xpGain = (caredCount * 8).coerceAtLeast(10)
            st.copy(
                habitats = updatedHabitats,
                creatures = updatedCreatures,
                shopRating = nextRating,
                player = p.copy(
                    xp = p.xp + xpGain,
                    reputation = p.reputation + if (caredCount > 0) 1 else 0
                ),
                toastMessage = if (caredCount > 0) {
                    "Hızlı Dükkan Bakımı tamamlandı ($caredCount alan tazelendi, Puan: ★ ${String.format("%.1f", nextRating)})!"
                } else {
                    "Tüm kafesler ve akvaryumlar zaten pırıl pırıl!"
                }
            )
        }
        advanceQuest("feed", 1)
        advanceQuest("clean", 1)
        dirtySave = true
    }

    fun openNetCatchForHabitat(habitatId: Long) {
        val s = liveRenderState
        val firstFish = s.creatures.firstOrNull { it.habitatId == habitatId && it.kind == CreatureKind.FISH }
        if (firstFish == null) {
            showToast("Bu akvaryumda kepçeyle yakalanacak balık yok!")
            return
        }
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                selectedHabitatId = habitatId,
                netCatchTargetCreatureId = firstFish.id,
                activePanel = ActivePanel.NET_CATCH_GAME
            )
        }
    }

    fun sleepInBed() {
        soundEngine.playUiPop()
        particles.spawnBurst3D(-8.8f, 1.1f, -8.6f, 12, Color(0xFF90CAF9), kind = 0)
        val trNow = TurkeyClock.snapshot(System.currentTimeMillis())
        mutateState { st ->
            val p = st.player
            val nextDay = p.dayCount + 1
            var nextTaxDue = p.taxDue
            var nextOverdue = p.taxOverdueDays
            if (!p.creativeMode) {
                if (nextTaxDue > 0) nextOverdue += 1
                nextTaxDue += SimulationTicker.computeDailyTax(nextDay, st.habitats.size, st.creatures.size)
            }
            val msg = if (!p.creativeMode && nextTaxDue > 0 && nextOverdue >= 2) {
                "Dinlendiniz! Türkiye Saati: ${trNow.formattedTime} (${trNow.season.title}) • DİKKAT: $nextTaxDue Altın vergi borcu!"
            } else {
                "Dinlendiniz! Canlılar %100 dinlendi, yumurtalar hızlandı (TR ${trNow.formattedTime} • ${trNow.season.title})."
            }
            st.copy(
                player = p.copy(
                    dayCount = nextDay,
                    calendarDay = ((p.calendarDay) % 28) + 1,
                    timeOfDay = trNow.timeOfDay,
                    lastTurkeyDateKey = trNow.dateKey,
                    xp = p.xp + 20,
                    taxDue = nextTaxDue,
                    taxOverdueDays = nextOverdue
                ),
                creatures = st.creatures.map { it.copy(rest = 100f) },
                eggs = st.eggs.map { if (it.fertile) it.copy(progress = (it.progress + 12f).coerceAtMost(99f)) else it },
                toastMessage = msg
            )
        }
        dirtySave = true
    }

    fun catchActiveThief() {
        val thief = liveRenderState.activeThief ?: return
        val dist = hypot(thief.worldX - liveRenderState.playerX, thief.worldZ - liveRenderState.playerZ)
        if (dist > 6.5f) {
            showToast("Hırsıza biraz daha yaklaşın!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(thief.worldX, 1.3f, thief.worldZ, 14, Color(0xFFFFD54F), kind = 4)
        thiefCooldownSec = 110f
        val reward = thief.stolenGold + 150
        mutateState { st ->
            val rescued = st.stolenCreatureStash
            val restoredCreatures = if (rescued != null && st.creatures.none { it.id == rescued.id }) {
                st.creatures + rescued.copy(posX = 0.5f, posY = 0.5f)
            } else {
                st.creatures
            }
            val msg = if (rescued != null) {
                "HIRSIZ YAKALANDI! '${rescued.name}' kurtarıldı ve +150 Altın ödül kazandın!"
            } else {
                "HIRSIZ YAKALANDI! Çalınan altınlar + 150 Altın ödül alındı!"
            }
            st.copy(
                activeThief = null,
                stolenCreatureStash = null,
                creatures = restoredCreatures,
                player = st.player.copy(
                    gold = st.player.gold + reward,
                    reputation = st.player.reputation + 5,
                    xp = st.player.xp + 45,
                    thievesCaught = st.player.thievesCaught + 1
                ),
                toastMessage = msg
            )
        }
        dirtySave = true
    }

    fun toggleShopOpen() {
        soundEngine.playUiPop()
        mutateState { st ->
            val next = !st.player.shopOpen
            val msg = when {
                !next -> "Dükkan KAPATILDI! Huzurlu bakım zamanı."
                st.creatures.isEmpty() -> "Dükkan AÇILDI! Şimdi Toptancıdan ilk kuş veya balığını al!"
                else -> "Dükkan AÇILDI! Müşteriler bekleniyor."
            }
            st.copy(
                player = st.player.copy(shopOpen = next),
                activeCustomer = if (next) st.activeCustomer ?: spawnCustomer(st.player, st.creatures, st.shopRating) else null,
                toastMessage = msg
            )
        }
        dirtySave = true
    }

    fun buySecurityAlarm() {
        val s = liveRenderState
        val cost = 350
        if (s.player.hasSecurityAlarm) return
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Güvenlik alarmı için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    hasSecurityAlarm = true
                ),
                toastMessage = "Güvenlik Alarmı kuruldu! Hırsız girince anında uyarır ve yavaşlatır."
            )
        }
        dirtySave = true
    }

    private fun persistSnapshot(state: WorldUiState) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.saveWorldSnapshot(state.player, state.habitats, state.creatures, state.eggs)
        }
    }

    fun saveNow() {
        persistSnapshot(liveRenderState)
    }

    override fun onCleared() {
        saveNow()
        soundEngine.shutdown()
        super.onCleared()
    }

    fun clearToast() {
        mutateState { it.copy(toastMessage = null) }
    }

    fun showToast(msg: String) {
        mutateState { it.copy(toastMessage = msg) }
    }

    fun jumpToZone(zone: WorldZone) {
        soundEngine.playUiPop()
        val floorY = if (zone == WorldZone.UPSTAIRS) 4.13f else 0f
        val yaw = when (zone) {
            WorldZone.ROOM -> 0f
            WorldZone.SHOP -> 0f
            WorldZone.UPSTAIRS -> -90f
            WorldZone.STREET -> 180f
            WorldZone.SANDBOX -> 0f
            WorldZone.VET_CLINIC -> 0f
            WorldZone.POLICE_STATION -> 0f
            WorldZone.CITY_CENTER -> 0f
            WorldZone.BANK_PLAZA -> 0f
            WorldZone.TRADE_PORT -> 180f
            WorldZone.AIRPORT_HELIPAD -> 180f
            WorldZone.CITY_AIRPORT -> 90f
            WorldZone.CENTRAL_PARK -> 0f
            WorldZone.NORTH_VILLAS -> 0f
            WorldZone.LOGISTICS_HUB -> 180f
            WorldZone.EAST_PLAZA -> -90f
            WorldZone.PIER -> 180f
            WorldZone.OPEN_SEA -> 180f
        }
        mutateState { st ->
            val v = st.player.activeVehicle
            val dismountOutside = v != VehicleType.NONE && isInsideSmallBuildingRoom(zone.worldX, zone.worldZ, floorY)
            val targetFlightY = if (v.isAircraft && !dismountOutside) (v.flightAltitude + st.flightAltitudeAdjust) else floorY
            st.copy(
                activeZone = zone,
                playerX = zone.worldX,
                playerFloorY = targetFlightY,
                playerY = targetFlightY + 1.64f,
                playerZ = zone.worldZ,
                yawDeg = yaw,
                pitchDeg = -4f,
                activePanel = ActivePanel.NONE,
                player = if (dismountOutside) {
                    st.player.copy(
                        activeVehicle = VehicleType.NONE,
                        parkedVehicleType = v,
                        parkedVehicleX = zone.worldX,
                        parkedVehicleZ = 4.2f
                    )
                } else st.player
            )
        }
    }

    fun selectTool(tool: ActiveTool) {
        soundEngine.playUiPop()
        mutateState { it.copy(activeTool = tool) }
    }

    fun selectBuildItem(itemId: String) {
        soundEngine.playUiPop()
        mutateState { it.copy(selectedBuildItemId = itemId, activeTool = ActiveTool.BUILD_MODE) }
    }

    fun openPanel(panel: ActivePanel) {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                activePanel = panel,
                preferredVehicleFilter = if (panel == ActivePanel.VEHICLE_CARGO) it.preferredVehicleFilter else 0,
                wholesaleTargetHabitatId = if (panel == ActivePanel.SHOP_CATALOG) it.wholesaleTargetHabitatId else null
            )
        }
    }

    fun openBoatDealership() {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                activePanel = ActivePanel.VEHICLE_CARGO,
                preferredVehicleFilter = 4
            )
        }
    }

    fun setVehicleFilter(filterIdx: Int) {
        mutateState { it.copy(preferredVehicleFilter = filterIdx) }
    }

    fun setMapWaypoint(x: Float?, z: Float?, label: String?) {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                mapWaypointX = x,
                mapWaypointZ = z,
                mapWaypointLabel = label,
                toastMessage = if (label != null) "Rota işaretlendi: $label (Pusula ve haritadan takip et)" else "Rota işareti temizlendi."
            )
        }
    }

    fun openWholesaleForHabitat(habitatId: Long) {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                selectedHabitatId = habitatId,
                wholesaleTargetHabitatId = habitatId,
                activePanel = ActivePanel.SHOP_CATALOG
            )
        }
    }

    fun closePanel() {
        mutateState { it.copy(activePanel = ActivePanel.NONE, wholesaleTargetHabitatId = null) }
    }

    fun togglePhotoMode() {
        mutateState { it.copy(photoMode = !it.photoMode) }
    }

    fun toggleSound() {
        val next = !liveRenderState.player.soundEnabled
        soundEngine.enabled = next
        mutateState { it.copy(player = it.player.copy(soundEnabled = next)) }
        dirtySave = true
    }

    fun toggleCreativeMode() {
        val next = !liveRenderState.player.creativeMode
        mutateState {
            it.copy(
                player = it.player.copy(creativeMode = next),
                toastMessage = if (next) "Yaratıcı Mod Açık: Sınırsız İnşa & Katalog!" else "Normal Ekonomi Moduna Dönüldü"
            )
        }
        dirtySave = true
    }

    fun applyToolOnHabitat(habitat: HabitatEntity) {
        val s = liveRenderState
        val firstCreature = s.creatures.firstOrNull { it.habitatId == habitat.id }
        when (s.activeTool) {
            ActiveTool.INTERACT -> {
                soundEngine.playUiPop()
                if (!habitat.type.isAquatic && firstCreature != null) {
                    val sp = SpeciesCatalog.birdById(firstCreature.speciesId)
                    soundEngine.playRealisticBirdCall(sp.id, sp.songPitchHz)
                } else {
                    soundEngine.playWaterSplash()
                }
                mutateState {
                    it.copy(
                        selectedHabitatId = habitat.id,
                        selectedCreatureId = firstCreature?.id,
                        activePanel = ActivePanel.HABITAT_DETAIL
                    )
                }
            }
            ActiveTool.FEED_BIRD -> feedBirdsInHabitat(habitat.id, useMillet = false)
            ActiveTool.WATER_BIRD -> refreshBirdWater(habitat.id)
            ActiveTool.CLEAN_CAGE -> cleanCage(habitat.id)
            ActiveTool.COVER_CAGE -> toggleCageCover(habitat.id)
            ActiveTool.FREE_FLIGHT -> toggleFreeFlightInHabitat(habitat.id)
            ActiveTool.FEED_FISH -> feedFishInTank(habitat.id)
            ActiveTool.SIPHON_TANK -> siphonWaterChange(habitat.id)
            ActiveTool.ALGAE_SCRAPE -> scrapeAlgaeAndFilter(habitat.id)
            ActiveTool.NET_CATCH -> {
                if (habitat.type.isAquatic && firstCreature != null) {
                    mutateState {
                        it.copy(
                            selectedHabitatId = habitat.id,
                            netCatchTargetCreatureId = firstCreature.id,
                            activePanel = ActivePanel.NET_CATCH_GAME
                        )
                    }
                } else {
                    showToast("Kepçe sadece balık akvaryumlarında veya göletlerde kullanılır!")
                }
            }
            ActiveTool.TREAT_VET -> {
                if (firstCreature != null) {
                    treatCreatureDisease(firstCreature.id, useCopper = false, useAntibiotic = true)
                }
            }
            ActiveTool.BUILD_MODE -> Unit
        }
    }

    fun feedBirdsInHabitat(habitatId: Long, useMillet: Boolean) {
        val s = liveRenderState
        if (useMillet && s.player.milletCount <= 0 && !s.player.creativeMode) {
            showToast("Dal darı kalmadı! Toptancıdan sipariş edebilirsiniz.")
            return
        }
        val hab = liveRenderState.habitats.firstOrNull { it.id == habitatId }
        if (hab != null) {
            val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.45f, hab.gridY.toFloat(), 8, Color(0xFFFFD54F), kind = 3)
        }
        val firstBird = s.creatures.firstOrNull { it.habitatId == habitatId && it.kind == CreatureKind.BIRD }
        val feedSp = firstBird?.let { SpeciesCatalog.birdById(it.speciesId) }
        soundEngine.playRealisticBirdCall(feedSp?.id ?: "budgie", feedSp?.songPitchHz ?: 2200f)
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    milletCount = if (useMillet && !st.player.creativeMode) (st.player.milletCount - 1).coerceAtLeast(0) else st.player.milletCount,
                    xp = st.player.xp + 8
                ),
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(foodLevel = 100f) else it },
                creatures = st.creatures.map {
                    if (it.habitatId == habitatId && it.kind == CreatureKind.BIRD) {
                        it.copy(
                            hunger = (it.hunger + if (useMillet) 45f else 35f).coerceAtMost(100f),
                            bond = (it.bond + if (useMillet) 8f else 2f).coerceAtMost(100f),
                            funScore = (it.funScore + 10f).coerceAtMost(100f),
                            lastFedMs = nowMs,
                            unfedHours = 0f
                        )
                    } else it
                },
                toastMessage = if (useMillet) "Elden dal darı verildi! Bağ güçlendi." else "Kuş yemliği dolduruldu."
            )
        }
        advanceQuest("feed", 1)
        dirtySave = true
    }

    fun refreshBirdWater(habitatId: Long) {
        soundEngine.playWaterSplash()
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(waterFreshness = 100f) else it },
                creatures = st.creatures.map {
                    if (it.habitatId == habitatId && it.kind == CreatureKind.BIRD) it.copy(thirst = 100f) else it
                },
                toastMessage = "Suluklar taze suyla yenilendi."
            )
        }
        dirtySave = true
    }

    fun cleanCage(habitatId: Long) {
        soundEngine.playUiPop()
        liveRenderState.habitats.firstOrNull { it.id == habitatId }?.let { hab ->
            val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.35f, hab.gridY.toFloat(), 10, Color(0xFF81C784), kind = 0)
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(xp = st.player.xp + 10),
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(cleanliness = 100f) else it },
                toastMessage = "Kafes tabanı tertemiz temizlendi!"
            )
        }
        advanceQuest("clean", 1)
        dirtySave = true
    }

    fun toggleCageCover(habitatId: Long) {
        soundEngine.playUiPop()
        mutateState { st ->
            val hab = st.habitats.firstOrNull { it.id == habitatId } ?: return@mutateState st
            val nextCovered = !hab.isCovered
            st.copy(
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(isCovered = nextCovered) else it },
                toastMessage = if (nextCovered) "Gece örtüsü örtüldü, kuşlar dinleniyor." else "Gece örtüsü açıldı, günaydın!"
            )
        }
        dirtySave = true
    }

    fun toggleFreeFlightInHabitat(habitatId: Long) {
        val flyer = liveRenderState.creatures.firstOrNull { it.habitatId == habitatId && it.kind == CreatureKind.BIRD }
        val flySp = flyer?.let { SpeciesCatalog.birdById(it.speciesId) }
        soundEngine.playRealisticBirdCall(flySp?.id ?: "cockatiel", flySp?.songPitchHz ?: 2000f)
        mutateState { st ->
            val hasFlying = st.creatures.any { it.habitatId == habitatId && it.isFreeFlying }
            val nextFly = !hasFlying
            st.copy(
                creatures = st.creatures.map {
                    if (it.habitatId == habitatId && it.kind == CreatureKind.BIRD) {
                        it.copy(
                            isFreeFlying = nextFly,
                            funScore = (it.funScore + 16f).coerceAtMost(100f),
                            bond = (it.bond + 4f).coerceAtMost(100f)
                        )
                    } else it
                },
                toastMessage = if (nextFly) "Kafes kapısı açıldı! Kuşlar özgürce uçuyor." else "Kuşlar çağrınızla tüneğe geri döndü."
            )
        }
        dirtySave = true
    }

    fun petBird(creatureId: Long) {
        val c = liveRenderState.creatures.firstOrNull { it.id == creatureId } ?: return
        val sp = SpeciesCatalog.birdById(c.speciesId)
        soundEngine.playRealisticBirdCall(sp.id, sp.songPitchHz)
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) {
                        it.copy(
                            bond = (it.bond + 7f).coerceAtMost(100f),
                            social = (it.social + 15f).coerceAtMost(100f),
                            funScore = (it.funScore + 12f).coerceAtMost(100f)
                        )
                    } else it
                },
                toastMessage = "${c.name} okşanmaktan çok mutlu oldu!"
            )
        }
        dirtySave = true
    }

    fun toggleHabitatAccessory(habitatId: Long, accessory: String) {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { h ->
                    if (h.id != habitatId) h else when (accessory) {
                        "bath" -> h.copy(hasBath = !h.hasBath)
                        "cuttlebone" -> h.copy(hasCuttlebone = !h.hasCuttlebone)
                        "heater" -> h.copy(hasHeater = !h.hasHeater)
                        "filter" -> h.copy(hasFilter = !h.hasFilter)
                        "airstone" -> h.copy(hasAirStone = !h.hasAirStone)
                        "co2" -> h.copy(hasCo2 = !h.hasCo2)
                        "light" -> h.copy(lightOn = !h.lightOn)
                        else -> h
                    }
                }
            )
        }
        dirtySave = true
    }

    fun setTankTargetTemp(habitatId: Long, tempC: Float) {
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map {
                    if (it.id == habitatId) it.copy(targetTempC = tempC.coerceIn(14f, 32f)) else it
                }
            )
        }
        dirtySave = true
    }

    fun setTankSubstrate(habitatId: Long, substrate: String) {
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(substrateType = substrate) else it },
                toastMessage = "Taban kumu güncellendi: $substrate"
            )
        }
        dirtySave = true
    }

    fun addPlantToTank(habitatId: Long, plantId: String) {
        val plant = SpeciesCatalog.plantById(plantId) ?: return
        val s = liveRenderState
        if (s.player.gold < plant.price && !s.player.creativeMode) {
            showToast("Yeterli altın yok (${plant.price} Altın).")
            return
        }
        soundEngine.playWaterSplash()
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = if (st.player.creativeMode) st.player.gold else st.player.gold - plant.price),
                habitats = st.habitats.map { h ->
                    if (h.id != habitatId) h else {
                        val list = h.plantsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
                        list.add(plantId)
                        h.copy(plantsCsv = list.joinToString(","))
                    }
                },
                toastMessage = "${plant.name} akvaryuma dikildi!"
            )
        }
        dirtySave = true
    }

    fun feedFishInTank(habitatId: Long) {
        val s = liveRenderState
        val hab = s.habitats.firstOrNull { it.id == habitatId } ?: return
        val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
        particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.55f, hab.gridY.toFloat(), 10, Color(0xFF4DD0E1), kind = 2)
        soundEngine.playWaterSplash()
        val nextCount = hab.fedTodayCount + 1
        val overfed = nextCount > 2
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { h ->
                    if (h.id == habitatId) {
                        h.copy(
                            fedTodayCount = nextCount,
                            foodLevel = 100f,
                            ammonia = if (overfed) (h.ammonia + 0.65f).coerceAtMost(8f) else h.ammonia
                        )
                    } else h
                },
                creatures = st.creatures.map {
                    if (it.habitatId == habitatId && it.kind == CreatureKind.FISH) {
                        it.copy(
                            hunger = (it.hunger + 42f).coerceAtMost(100f),
                            lastFedMs = nowMs,
                            unfedHours = 0f
                        )
                    } else it
                },
                toastMessage = if (overfed) {
                    "Uyarı: Günde 2'den fazla yem amonyağı yükseltti!"
                } else {
                    "Balıklar beslendi ($nextCount/2 günlük ideal öğün)."
                }
            )
        }
        advanceQuest("feed", 1)
        dirtySave = true
    }

    fun siphonWaterChange(habitatId: Long) {
        soundEngine.playWaterSplash()
        liveRenderState.habitats.firstOrNull { it.id == habitatId }?.let { hab ->
            val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.45f, hab.gridY.toFloat(), 12, Color(0xFF80DEEA), kind = 2)
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(xp = st.player.xp + 12),
                habitats = st.habitats.map { h ->
                    if (h.id != habitatId) h else h.copy(
                        ammonia = h.ammonia * 0.60f,
                        nitrite = h.nitrite * 0.60f,
                        nitrate = h.nitrate * 0.65f,
                        waterFillPercent = 100f,
                        oxygen = (h.oxygen + 12f).coerceAtMost(100f)
                    )
                },
                toastMessage = "Dip çekimi ve %35 taze su değişimi yapıldı!"
            )
        }
        advanceQuest("clean", 1)
        dirtySave = true
    }

    fun scrapeAlgaeAndFilter(habitatId: Long) {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { h ->
                    if (h.id != habitatId) h else h.copy(
                        algaeLevel = 0f,
                        filterDirtiness = 5f
                    )
                },
                toastMessage = "Cam yosunları kazındı ve filtre süngeri akvaryum suyuyla yıkandı!"
            )
        }
        dirtySave = true
    }

    fun treatCreatureDisease(creatureId: Long, useCopper: Boolean, useAntibiotic: Boolean) {
        val s = liveRenderState
        val c = s.creatures.firstOrNull { it.id == creatureId } ?: return
        if (s.player.medicineCount <= 0 && !s.player.creativeMode) {
            showToast("İlaç stoğunuz bitti! Toptancıdan ilaç alın.")
            return
        }
        val hab = s.habitats.firstOrNull { it.id == c.habitatId }
        val copperKillsInverts = useCopper && hab != null && s.creatures.any {
            it.habitatId == hab.id && it.kind == CreatureKind.FISH && SpeciesCatalog.fishById(it.speciesId).isInvertebrate
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    medicineCount = if (st.player.creativeMode) st.player.medicineCount else (st.player.medicineCount - 1).coerceAtLeast(0),
                    xp = st.player.xp + 15
                ),
                habitats = st.habitats.map { h ->
                    if (h.id == c.habitatId && useAntibiotic && h.type.isAquatic) {
                        h.copy(bacteriaLevel = (h.bacteriaLevel * 0.68f).coerceAtLeast(10f))
                    } else h
                },
                creatures = st.creatures.map { cr ->
                    when {
                        cr.id == creatureId -> cr.copy(disease = DiseaseType.NONE, health = 95f)
                        copperKillsInverts && cr.habitatId == c.habitatId && cr.kind == CreatureKind.FISH &&
                            SpeciesCatalog.fishById(cr.speciesId).isInvertebrate ->
                            cr.copy(health = (cr.health - 45f).coerceAtLeast(5f))
                        else -> cr
                    }
                },
                toastMessage = when {
                    copperKillsInverts -> "Tedavi uygulandı ama bakır omurgasızları (karides/salyangoz) çok sarstı!"
                    useAntibiotic && c.kind == CreatureKind.FISH -> "Antibiyotik uygulandı (filtre bakterileri biraz azaldı)."
                    else -> "${c.name} tedavi edildi ve sağlığına kavuştu!"
                }
            )
        }
        dirtySave = true
    }

    fun vetTreatCreature(creatureId: Long) {
        val s = liveRenderState
        val c = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val cost = 25
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Veteriner muayenesi için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(40.5f, 1.35f, -3.5f, 12, Color(0xFF4CAF50), kind = 1)
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    xp = st.player.xp + 18,
                    reputation = st.player.reputation + 1
                ),
                creatures = st.creatures.map { cr ->
                    if (cr.id == creatureId) {
                        cr.copy(
                            disease = DiseaseType.NONE,
                            health = (cr.health + 48f).coerceIn(90f, 100f),
                            hunger = maxOf(cr.hunger, 82f),
                            thirst = 100f,
                            lastFedMs = nowMs,
                            unfedHours = 0f
                        )
                    } else cr
                },
                toastMessage = "Dr. Selin ${c.name} için tedavi ve vitamin serumunu uyguladı!"
            )
        }
        dirtySave = true
    }

    fun vetHealAndFeedAll() {
        val s = liveRenderState
        val needy = s.creatures.filter { it.disease != DiseaseType.NONE || it.unfedHours >= 18f || it.health < 85f }
        if (needy.isEmpty()) {
            showToast("Tüm hayvanların sağlıklı ve tok! Hasta veya aç canlı bulunmuyor.")
            return
        }
        val totalCost = needy.size * 20
        if (s.player.gold < totalCost && !s.player.creativeMode) {
            showToast("Toplu klinik tedavi için $totalCost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(40.5f, 1.4f, -3.5f, 16, Color(0xFF26D07C), kind = 1)
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - totalCost,
                    xp = st.player.xp + needy.size * 12,
                    reputation = st.player.reputation + 2
                ),
                habitats = st.habitats.map { h -> h.copy(foodLevel = maxOf(h.foodLevel, 70f)) },
                creatures = st.creatures.map { cr ->
                    if (cr.disease != DiseaseType.NONE || cr.unfedHours >= 18f || cr.health < 85f) {
                        cr.copy(
                            disease = DiseaseType.NONE,
                            health = 98f,
                            hunger = maxOf(cr.hunger, 85f),
                            thirst = 100f,
                            lastFedMs = nowMs,
                            unfedHours = 0f
                        )
                    } else cr
                },
                toastMessage = "Toplu tedavi tamamlandı! ${needy.size} canlı sağlığına kavuştu."
            )
        }
        dirtySave = true
    }

    fun vetVitaminPreventiveCheckup() {
        val s = liveRenderState
        if (s.creatures.isEmpty()) {
            showToast("Muayene edilecek canlı yok. Önce Toptancıdan kuş veya balık alın!")
            return
        }
        val cost = 30
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Koruyucu vitamin kürü için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    xp = st.player.xp + 20,
                    reputation = st.player.reputation + 2
                ),
                creatures = st.creatures.map { cr ->
                    cr.copy(
                        health = 100f,
                        bond = (cr.bond + 6f).coerceAtMost(100f),
                        hunger = (cr.hunger + 20f).coerceAtMost(100f),
                        lastFedMs = nowMs,
                        unfedHours = 0f
                    )
                },
                toastMessage = "Tüm sürün koruyucu vitamin & sağlık kontrolünden geçti (%100 Sağlık)!"
            )
        }
        dirtySave = true
    }

    fun runDnaTest(creatureId: Long) {
        val s = liveRenderState
        val cost = 75
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("DNA Testi için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost),
                creatures = st.creatures.map { if (it.id == creatureId) it.copy(dnaTested = true) else it },
                toastMessage = "DNA Testi tamamlandı! Gizli taşıyıcı gen açığa çıkarıldı."
            )
        }
        dirtySave = true
    }

    fun startBreedingPair(parentAId: Long, parentBId: Long, targetHabitatId: Long) {
        val s = liveRenderState
        val a = s.creatures.firstOrNull { it.id == parentAId } ?: return
        val b = s.creatures.firstOrNull { it.id == parentBId } ?: return
        if (a.speciesId != b.speciesId || a.sex == b.sex) {
            showToast("Çiftleştirme için aynı türden 1 Erkek ve 1 Dişi seçmelisiniz!")
            return
        }
        soundEngine.playCoinChime()
        s.habitats.firstOrNull { it.id == targetHabitatId }?.let { hab ->
            val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.55f, hab.gridY.toFloat(), 12, Color(0xFFF48FB1), kind = 1)
        }
        val (childMorph, childCarrier) = if (a.kind == CreatureKind.BIRD) {
            GeneticsEngine.rollBirdOffspring(a.morphOrVariantId, a.carrierGeneId, b.morphOrVariantId, b.carrierGeneId)
        } else {
            GeneticsEngine.rollFishOffspring(a.morphOrVariantId, a.carrierGeneId, b.morphOrVariantId, b.carrierGeneId)
        }
        val newEgg = EggFryEntity(
            id = System.currentTimeMillis(),
            habitatId = targetHabitatId,
            kind = a.kind,
            speciesId = a.speciesId,
            morphOrVariantId = childMorph,
            carrierGeneId = childCarrier,
            progress = 5f,
            candled = false,
            fertile = Random.nextFloat() < 0.92f,
            parentNames = "${a.name} × ${b.name}",
            idealTempC = if (a.kind == CreatureKind.BIRD) 37.2f else 26.0f
        )
        viewModelScope.launch(Dispatchers.IO) {
            val savedId = repo.eggFryDao.upsert(newEgg.copy(id = 0L))
            mutateState { st ->
                st.copy(
                    eggs = st.eggs + newEgg.copy(id = savedId),
                    player = st.player.copy(xp = st.player.xp + 25),
                    toastMessage = "${a.name} & ${b.name} eşleşti! Yuvalıkta yeni yumurta oluştu."
                )
            }
        }
    }

    fun candleEgg(eggId: Long) {
        soundEngine.playUiPop()
        mutateState { st ->
            val target = st.eggs.firstOrNull { it.id == eggId } ?: return@mutateState st
            st.copy(
                eggs = st.eggs.map { if (it.id == eggId) it.copy(candled = true) else it },
                toastMessage = if (target.fertile) "Işığa tutuldu: Yumurta DOLU, damarlanma görülüyor!" else "Işığa tutuldu: Yumurta boş çıktı."
            )
        }
        dirtySave = true
    }

    fun assignBirdRing(creatureId: Long, customName: String) {
        val code = "TR-${Random.nextInt(1000, 9999)}"
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) it.copy(
                        ringCode = if (it.ringCode.isBlank()) code else it.ringCode,
                        name = customName.ifBlank { it.name }
                    ) else it
                },
                toastMessage = "Bilezik takıldı ve isim güncellendi ($code)!"
            )
        }
        dirtySave = true
    }

    /**
     * Multi-stage realistic Parrot Speech Training:
     * Requires Bond >= 35% (unless Creative Mode), starts a target word, and advances +20% per focused practice step!
     */
    fun beginParrotWordTraining(creatureId: Long, phrase: String) {
        val clean = phrase.trim()
        if (clean.isEmpty()) return
        val bird = liveRenderState.creatures.firstOrNull { it.id == creatureId } ?: return
        if (bird.bond < 35f && !liveRenderState.player.creativeMode) {
            showToast("${bird.name} konuşma eğitimi için önce Bağ >= %35 olmalı (Şu an: ${bird.bond.roundToInt()}%). Okşayın veya dal darı verin!")
            return
        }
        val bSp = SpeciesCatalog.birdById(bird.speciesId)
        soundEngine.playRealisticBirdCall(bSp.id, bSp.songPitchHz)
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) it.copy(trainingTargetWord = clean, trainingProgress = 0) else it
                },
                toastMessage = "Eğitim başladı: \"$clean\" — Tekrar seanslarıyla %100'e çıkarın!"
            )
        }
        dirtySave = true
    }

    fun practiceParrotTrainingStep(creatureId: Long, rhythmMatched: Boolean) {
        val bird = liveRenderState.creatures.firstOrNull { it.id == creatureId } ?: return
        val target = bird.trainingTargetWord
        if (target.isBlank()) return

        val gain = if (rhythmMatched) 25 else 15
        val nextProg = (bird.trainingProgress + gain).coerceAtMost(100)
        if (nextProg < 100) {
            // Partial mimic chirp — bird hasn't mastered the word yet!
            val sp = SpeciesCatalog.birdById(bird.speciesId)
            soundEngine.playRealisticBirdCall(sp.id, sp.songPitchHz * (0.9f + nextProg / 400f))
            mutateState { st ->
                st.copy(
                    creatures = st.creatures.map {
                        if (it.id == creatureId) it.copy(
                            trainingProgress = nextProg,
                            bond = (it.bond + 3f).coerceAtMost(100f)
                        ) else it
                    },
                    toastMessage = "${bird.name} kelimeyi taklit etmeye çalışıyor... (%$nextProg)"
                )
            }
        } else {
            // Mastered! Now bird actually learns and speaks the full phrase!
            soundEngine.speakParrotPhrase(target)
            mutateState { st ->
                st.copy(
                    player = st.player.copy(xp = st.player.xp + 35),
                    creatures = st.creatures.map { c ->
                        if (c.id != creatureId) c else {
                            val words = c.learnedWordsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
                            if (!words.contains(target)) words.add(target)
                            c.copy(
                                learnedWordsCsv = words.joinToString(","),
                                trainingTargetWord = "",
                                trainingProgress = 0,
                                bond = (c.bond + 10f).coerceAtMost(100f)
                            )
                        }
                    },
                    ambientParrotSpeech = bird.habitatId to "${bird.name}: \"$target\"",
                    toastMessage = "BAŞARI! ${bird.name} \"$target\" sözünü tamamen öğrendi ve söyledi!"
                )
            }
        }
        dirtySave = true
    }

    fun transferCreature(creatureId: Long, targetHabitatId: Long, markForSale: Boolean) {
        val s = liveRenderState
        val targetHab = s.habitats.firstOrNull { it.id == targetHabitatId } ?: return
        val creature = s.creatures.firstOrNull { it.id == creatureId } ?: return
        if ((creature.kind == CreatureKind.FISH) != targetHab.type.isAquatic) {
            showToast("Kuşlar kafes/voliyere, balıklar ise akvaryum/gölete taşınabilir!")
            return
        }
        val countInTarget = s.creatures.count { it.habitatId == targetHabitatId }
        if (countInTarget >= targetHab.type.capacity) {
            showToast("${targetHab.title} kapasitesi dolu!")
            return
        }
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) {
                        it.copy(
                            habitatId = targetHabitatId,
                            isOnSale = markForSale,
                            isFreeFlying = targetHab.type == HabitatType.AVIARY_GARDEN || targetHab.type == HabitatType.AVIARY_INDOOR
                        )
                    } else it
                },
                toastMessage = "${creature.name}, ${targetHab.title} alanına taşındı!"
            )
        }
        dirtySave = true
    }

    fun toggleCreatureOnSale(creatureId: Long) {
        soundEngine.playUiPop()
        var nowOnSale = true
        var targetName = ""
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) {
                        nowOnSale = !it.isOnSale
                        targetName = it.name
                        it.copy(isOnSale = nowOnSale)
                    } else it
                },
                toastMessage = if (targetName.isNotBlank()) {
                    if (nowOnSale) "$targetName satış vitrinine açıldı."
                    else "$targetName koruma altına alındı (damızlık/özel)."
                } else st.toastMessage
            )
        }
        dirtySave = true
    }

    fun buyWholesaleCreature(
        kind: CreatureKind,
        speciesId: String,
        morphOrVariantId: String,
        targetHabitatId: Long,
        forSale: Boolean,
        forcedSex: Sex? = null
    ) {
        val s = liveRenderState
        val hab = s.habitats.firstOrNull { it.id == targetHabitatId } ?: return
        val pendingForHab = s.unboxedCrates.sumOf {
            if (it.targetHabitatId == targetHabitatId) when (it.payloadKind) {
                CratePayloadKind.CREATURE -> 1
                CratePayloadKind.PAIR -> 2
                else -> 0
            } else 0
        }
        val count = s.creatures.count { it.habitatId == targetHabitatId } + pendingForHab
        if (count >= hab.type.capacity) {
            showToast("${hab.title} kapasitesi dolu (${count}/${hab.type.capacity})! Yeni kafes veya voliyer alın.")
            return
        }
        val price = if (kind == CreatureKind.BIRD) {
            val sp = SpeciesCatalog.birdById(speciesId)
            val m = SpeciesCatalog.morphById(morphOrVariantId)
            (sp.basePrice * m.rarityMultiplier * 0.72f).roundToInt()
        } else {
            val sp = SpeciesCatalog.fishById(speciesId)
            val v = SpeciesCatalog.variantById(morphOrVariantId)
            (sp.basePrice * v.rarityMultiplier * 0.72f).roundToInt()
        }

        if (s.player.gold < price && !s.player.creativeMode) {
            showToast("Toptancı siparişi için $price Altın gerekli.")
            return
        }

        val speciesLabel = if (kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(speciesId).name
        } else {
            SpeciesCatalog.fishById(speciesId).name
        }
        val slotIdx = s.unboxedCrates.size
        val crate = createQueuedCrate(
            existing = s.unboxedCrates,
            activeCourier = s.activeCourier,
            label = "$speciesLabel Taşıma Kutusu",
            payloadKind = CratePayloadKind.CREATURE,
            kind = kind,
            speciesId = speciesId,
            morphOrVariantId = morphOrVariantId,
            targetHabitatId = targetHabitatId,
            forSale = forSale,
            forcedSex = forcedSex,
            slotIdx = slotIdx
        )
        soundEngine.playCoinChime()
        onlineRepo.requestSpeciesInfo(speciesId)
        enqueueCrateAndSpawnCourier(
            cost = price,
            crate = crate,
            toastIfCode = "Sipariş verildi! Kurye kapıya geliyor — SMS Kodu (${crate.deliveryCode}) isteyecek!",
            toastIfDirect = "Sipariş verildi! Kurye ${crate.label} kolisini dükkan köşesine bırakıyor."
        )
    }

    fun buyWholesalePair(
        kind: CreatureKind,
        speciesId: String,
        morphOrVariantId: String,
        targetHabitatId: Long,
        forSale: Boolean
    ) {
        val s = liveRenderState
        val hab = s.habitats.firstOrNull { it.id == targetHabitatId } ?: return
        val pendingForHab = s.unboxedCrates.sumOf {
            if (it.targetHabitatId == targetHabitatId) when (it.payloadKind) {
                CratePayloadKind.CREATURE -> 1
                CratePayloadKind.PAIR -> 2
                else -> 0
            } else 0
        }
        val count = s.creatures.count { it.habitatId == targetHabitatId } + pendingForHab
        if (count + 2 > hab.type.capacity) {
            showToast("Damızlık çift için ${hab.title} içinde en az 2 boş yer olmalı (${count}/${hab.type.capacity})!")
            return
        }
        val unitPrice = if (kind == CreatureKind.BIRD) {
            val sp = SpeciesCatalog.birdById(speciesId)
            val m = SpeciesCatalog.morphById(morphOrVariantId)
            (sp.basePrice * m.rarityMultiplier * 0.72f).roundToInt()
        } else {
            val sp = SpeciesCatalog.fishById(speciesId)
            val v = SpeciesCatalog.variantById(morphOrVariantId)
            (sp.basePrice * v.rarityMultiplier * 0.72f).roundToInt()
        }
        val pairPrice = (unitPrice * 2 * 0.90f).roundToInt()
        if (s.player.gold < pairPrice && !s.player.creativeMode) {
            showToast("Çift siparişi için $pairPrice Altın gerekli.")
            return
        }

        val speciesLabel = if (kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(speciesId).name
        } else {
            SpeciesCatalog.fishById(speciesId).name
        }
        val crate = createQueuedCrate(
            existing = s.unboxedCrates,
            activeCourier = s.activeCourier,
            label = "$speciesLabel Çift (1♂+1♀) Kutusu",
            payloadKind = CratePayloadKind.PAIR,
            kind = kind,
            speciesId = speciesId,
            morphOrVariantId = morphOrVariantId,
            targetHabitatId = targetHabitatId,
            forSale = forSale,
            slotIdx = s.unboxedCrates.size
        )
        soundEngine.playCoinChime()
        onlineRepo.requestSpeciesInfo(speciesId)
        enqueueCrateAndSpawnCourier(
            cost = pairPrice,
            crate = crate,
            toastIfCode = "Üretim çifti kargoya verildi! Kurye SMS Kodu (${crate.deliveryCode}) isteyecek!",
            toastIfDirect = "Üretim çifti kutusu yola çıktı! Kurye bırakınca kutuyu aç."
        )
    }

    fun buyAndPlaceNewHabitat(type: HabitatType, zone: WorldZone = liveRenderState.activeZone) {
        val s = liveRenderState
        val cost = type.price
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("${type.title} için $cost Altın gerekiyor.")
            return
        }
        val effectiveZone = if (
            zone == WorldZone.STREET || zone == WorldZone.PIER ||
            zone == WorldZone.VET_CLINIC || zone == WorldZone.POLICE_STATION || zone == WorldZone.CITY_CENTER
        ) WorldZone.SHOP else zone
        val crate = createQueuedCrate(
            existing = s.unboxedCrates,
            activeCourier = s.activeCourier,
            label = "${type.title} Kolisi",
            payloadKind = CratePayloadKind.HABITAT,
            habitatType = type,
            targetZone = effectiveZone,
            slotIdx = s.unboxedCrates.size
        )
        soundEngine.playCoinChime()
        enqueueCrateAndSpawnCourier(
            cost = cost,
            crate = crate,
            toastIfCode = "${type.title} siparişi yola çıktı! Kurye Kargo Kodu (${crate.deliveryCode}) soracak.",
            toastIfDirect = "${type.title} kolisi yola çıktı! Dükkan içinde kutuyu açınca kurulacak."
        )
    }

    fun buySupplyPack(isMillet: Boolean) {
        val s = liveRenderState
        val cost = if (isMillet) 60 else 95
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Yeterli altın yok ($cost Altın).")
            return
        }
        val crate = createQueuedCrate(
            existing = s.unboxedCrates,
            activeCourier = s.activeCourier,
            label = if (isMillet) "6x Dal Darı Paketi" else "5x İlaç & Vitamin Kolisi",
            payloadKind = if (isMillet) CratePayloadKind.SUPPLY_MILLET else CratePayloadKind.SUPPLY_MED,
            slotIdx = s.unboxedCrates.size
        )
        soundEngine.playCoinChime()
        enqueueCrateAndSpawnCourier(
            cost = cost,
            crate = crate,
            toastIfCode = "${crate.label} kargoya verildi! Kurye Kodu: ${crate.deliveryCode}.",
            toastIfDirect = "${crate.label} yola çıktı! Teslim edilince kutuyu aç."
        )
    }

    private fun createQueuedCrate(
        existing: List<CargoCrateItem>,
        activeCourier: CourierProfile?,
        label: String,
        payloadKind: CratePayloadKind,
        kind: CreatureKind = CreatureKind.BIRD,
        speciesId: String = "",
        morphOrVariantId: String = "",
        targetHabitatId: Long = 0L,
        forSale: Boolean = true,
        forcedSex: Sex? = null,
        habitatType: HabitatType? = null,
        targetZone: WorldZone = WorldZone.SHOP,
        slotIdx: Int = 0
    ): CargoCrateItem {
        val code = activeCourier?.expectedCode
            ?: existing.firstOrNull { it.needsCourierCode }?.deliveryCode
            ?: Random.nextInt(1000, 9999).toString()
        val needsCode = activeCourier?.phase == CourierPhase.WAITING_CODE ||
            existing.any { it.needsCourierCode } ||
            Random.nextFloat() < 0.55f
        val wx = 3.55f + (slotIdx % 3) * 0.72f
        val wz = -1.65f + (slotIdx / 3) * 0.68f
        return CargoCrateItem(
            id = "cr_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            label = label,
            payloadKind = payloadKind,
            deliveryCode = code,
            kind = kind,
            speciesId = speciesId,
            morphOrVariantId = morphOrVariantId,
            targetHabitatId = targetHabitatId,
            forSale = forSale,
            forcedSex = forcedSex,
            habitatType = habitatType,
            targetZone = targetZone,
            worldX = wx,
            worldZ = wz.coerceAtMost(-0.4f),
            needsCourierCode = needsCode
        )
    }

    private fun enqueueCrateAndSpawnCourier(
        cost: Int,
        crate: CargoCrateItem,
        toastIfCode: String,
        toastIfDirect: String
    ) {
        mutateState { st ->
            val updatedCrates = st.unboxedCrates + crate
            val nextCourier = st.activeCourier?.copy(
                cratesCount = updatedCrates.size,
                summaryLabel = crate.label
            ) ?: CourierProfile(
                id = "cour_${System.currentTimeMillis()}",
                courierName = listOf("Kurye Emre", "Kurye Burak", "Kurye Deniz").random(),
                worldX = 8.4f,
                worldZ = 7.4f,
                phase = CourierPhase.WALKING_IN,
                expectedCode = crate.deliveryCode,
                cratesCount = updatedCrates.size,
                summaryLabel = crate.label
            )
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else (st.player.gold - cost).coerceAtLeast(0),
                    xp = st.player.xp + 6
                ),
                unboxedCrates = updatedCrates,
                activeCourier = nextCourier,
                toastMessage = if (crate.needsCourierCode) toastIfCode else toastIfDirect
            )
        }
        dirtySave = true
    }

    fun verifyCourierCode(inputCode: String) {
        val clean = inputCode.trim()
        val s = liveRenderState
        val expected = s.activeCourier?.expectedCode
            ?: s.unboxedCrates.firstOrNull { it.needsCourierCode }?.deliveryCode
        if (expected == null) {
            closePanel()
            return
        }
        if (clean != expected) {
            showToast("Kargo kodu hatalı! Telefondaki SMS Kodu: $expected")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(4.4f, 1.0f, -1.6f, 14, Color(0xFF4CAF50), kind = 0)
        mutateState { st ->
            st.copy(
                unboxedCrates = st.unboxedCrates.map { it.copy(needsCourierCode = false) },
                activeCourier = st.activeCourier?.copy(phase = CourierPhase.WALKING_OUT),
                activePanel = ActivePanel.NONE,
                toastMessage = "Kargo Kodu doğrulandı! Kutular dükkana bırakıldı — şimdi kutulara dokunup aç!"
            )
        }
        dirtySave = true
    }

    fun unpackCargoCrate(crateId: String) {
        val s = liveRenderState
        val crate = s.unboxedCrates.firstOrNull { it.id == crateId } ?: return
        if (crate.needsCourierCode) {
            openPanel(ActivePanel.COURIER_CODE)
            showToast("Önce Kargocuya 4 haneli Kargo Kodunu (${crate.deliveryCode}) söylemelisin!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(crate.worldX, 0.8f, crate.worldZ, 18, Color(0xFFFFD54F), kind = 4)

        when (crate.payloadKind) {
            CratePayloadKind.SUPPLY_MILLET, CratePayloadKind.SUPPLY_MED -> {
                val isMillet = crate.payloadKind == CratePayloadKind.SUPPLY_MILLET
                mutateState { st ->
                    st.copy(
                        unboxedCrates = st.unboxedCrates.filterNot { it.id == crateId },
                        player = st.player.copy(
                            milletCount = if (isMillet) st.player.milletCount + 6 else st.player.milletCount,
                            medicineCount = if (!isMillet) st.player.medicineCount + 5 else st.player.medicineCount,
                            xp = st.player.xp + 14
                        ),
                        toastMessage = if (isMillet) "Kutu açıldı: +6 Dal Darı stoğa eklendi!" else "Kutu açıldı: +5 İlaç & Vitamin stoğa eklendi!"
                    )
                }
                dirtySave = true
            }
            CratePayloadKind.HABITAT -> {
                val type = crate.habitatType ?: HabitatType.CAGE_STARTER
                val occupied = s.habitats.filter { it.zone == crate.targetZone }.map { it.gridX to it.gridY }.toSet()
                val spot = pickFreeHabitatSpot(crate.targetZone, occupied, s.habitats.size)
                val newHab = HabitatEntity(
                    zone = crate.targetZone,
                    type = type,
                    title = "${type.title} #${s.habitats.size + 1}",
                    gridX = spot.first,
                    gridY = spot.second,
                    hasHeater = type.isAquatic && !type.name.startsWith("POND_"),
                    plantsCsv = if (type.isAquatic) "anubias,java_fern" else ""
                )
                viewModelScope.launch(Dispatchers.IO) {
                    val hid = repo.habitatDao.upsert(newHab)
                    mutateState { st ->
                        val updatedHabitats = st.habitats + newHab.copy(id = hid)
                        st.copy(
                            unboxedCrates = st.unboxedCrates.filterNot { it.id == crateId },
                            habitats = updatedHabitats,
                            selectedHabitatId = hid,
                            player = st.player.copy(xp = st.player.xp + 20),
                            shopRating = computeShopRating(updatedHabitats, st.creatures),
                            toastMessage = "Kutu açıldı ve kuruldu: ${newHab.title}!"
                        )
                    }
                    dirtySave = true
                }
            }
            CratePayloadKind.CREATURE -> {
                val hab = s.habitats.firstOrNull { it.id == crate.targetHabitatId } ?: s.habitats.firstOrNull {
                    it.type.isAquatic == (crate.kind == CreatureKind.FISH)
                } ?: return
                val price = if (crate.kind == CreatureKind.BIRD) {
                    (SpeciesCatalog.birdById(crate.speciesId).basePrice * SpeciesCatalog.morphById(crate.morphOrVariantId).rarityMultiplier * 0.72f).roundToInt()
                } else {
                    (SpeciesCatalog.fishById(crate.speciesId).basePrice * SpeciesCatalog.variantById(crate.morphOrVariantId).rarityMultiplier * 0.72f).roundToInt()
                }
                val chosenSex = crate.forcedSex ?: if (Random.nextBoolean()) Sex.MALE else Sex.FEMALE
                val name = if (crate.kind == CreatureKind.BIRD) {
                    "${SpeciesCatalog.birdById(crate.speciesId).name.split(" ").first()} #${Random.nextInt(10, 99)}"
                } else {
                    "${SpeciesCatalog.fishById(crate.speciesId).name.split(" ").first()} #${Random.nextInt(10, 99)}"
                }
                val newEntity = CreatureEntity(
                    habitatId = hab.id,
                    kind = crate.kind,
                    speciesId = crate.speciesId,
                    morphOrVariantId = crate.morphOrVariantId,
                    carrierGeneId = crate.morphOrVariantId,
                    name = name,
                    ringCode = if (crate.kind == CreatureKind.BIRD) "WS-${Random.nextInt(100, 999)}" else "",
                    sex = chosenSex,
                    personality = BirdPersonality.entries.random(),
                    isOnSale = crate.forSale,
                    salePrice = (price * 1.48f).roundToInt(),
                    isFreeFlying = hab.type == HabitatType.AVIARY_GARDEN || hab.type == HabitatType.AVIARY_INDOOR,
                    posX = 0.25f + Random.nextFloat() * 0.5f,
                    posY = 0.30f + Random.nextFloat() * 0.4f
                )
                viewModelScope.launch(Dispatchers.IO) {
                    val id = repo.creatureDao.upsert(newEntity)
                    onlineRepo.requestSpeciesInfo(crate.speciesId)
                    mutateState { st ->
                        val updatedCreatures = st.creatures + newEntity.copy(id = id)
                        st.copy(
                            unboxedCrates = st.unboxedCrates.filterNot { it.id == crateId },
                            creatures = updatedCreatures,
                            player = st.player.copy(xp = st.player.xp + 14),
                            shopRating = computeShopRating(st.habitats, updatedCreatures),
                            toastMessage = "Kutu açıldı: $name, ${hab.title} içine yerleştirildi!"
                        )
                    }
                    dirtySave = true
                }
            }
            CratePayloadKind.PAIR -> {
                val hab = s.habitats.firstOrNull { it.id == crate.targetHabitatId } ?: s.habitats.firstOrNull {
                    it.type.isAquatic == (crate.kind == CreatureKind.FISH)
                } ?: return
                val unitPrice = if (crate.kind == CreatureKind.BIRD) {
                    (SpeciesCatalog.birdById(crate.speciesId).basePrice * SpeciesCatalog.morphById(crate.morphOrVariantId).rarityMultiplier * 0.72f).roundToInt()
                } else {
                    (SpeciesCatalog.fishById(crate.speciesId).basePrice * SpeciesCatalog.variantById(crate.morphOrVariantId).rarityMultiplier * 0.72f).roundToInt()
                }
                val prefix = if (crate.kind == CreatureKind.BIRD) {
                    SpeciesCatalog.birdById(crate.speciesId).name.split(" ").first()
                } else {
                    SpeciesCatalog.fishById(crate.speciesId).name.split(" ").first()
                }
                val freeFly = hab.type == HabitatType.AVIARY_GARDEN || hab.type == HabitatType.AVIARY_INDOOR
                val male = CreatureEntity(
                    habitatId = hab.id,
                    kind = crate.kind,
                    speciesId = crate.speciesId,
                    morphOrVariantId = crate.morphOrVariantId,
                    carrierGeneId = crate.morphOrVariantId,
                    name = "$prefix ♂#${Random.nextInt(10, 99)}",
                    ringCode = if (crate.kind == CreatureKind.BIRD) "PR-${Random.nextInt(100, 999)}" else "",
                    sex = Sex.MALE,
                    personality = BirdPersonality.entries.random(),
                    isOnSale = crate.forSale,
                    salePrice = (unitPrice * 1.48f).roundToInt(),
                    isFreeFlying = freeFly,
                    posX = 0.28f,
                    posY = 0.42f
                )
                val female = CreatureEntity(
                    habitatId = hab.id,
                    kind = crate.kind,
                    speciesId = crate.speciesId,
                    morphOrVariantId = crate.morphOrVariantId,
                    carrierGeneId = crate.morphOrVariantId,
                    name = "$prefix ♀#${Random.nextInt(10, 99)}",
                    ringCode = if (crate.kind == CreatureKind.BIRD) "PR-${Random.nextInt(100, 999)}" else "",
                    sex = Sex.FEMALE,
                    personality = BirdPersonality.entries.random(),
                    isOnSale = crate.forSale,
                    salePrice = (unitPrice * 1.48f).roundToInt(),
                    isFreeFlying = freeFly,
                    posX = 0.68f,
                    posY = 0.44f
                )
                viewModelScope.launch(Dispatchers.IO) {
                    val mid = repo.creatureDao.upsert(male)
                    val fid = repo.creatureDao.upsert(female)
                    onlineRepo.requestSpeciesInfo(crate.speciesId)
                    mutateState { st ->
                        val updatedCreatures = st.creatures + male.copy(id = mid) + female.copy(id = fid)
                        st.copy(
                            unboxedCrates = st.unboxedCrates.filterNot { it.id == crateId },
                            creatures = updatedCreatures,
                            player = st.player.copy(xp = st.player.xp + 24),
                            shopRating = computeShopRating(st.habitats, updatedCreatures),
                            toastMessage = "Çift kutusu açıldı: ${male.name} & ${female.name} -> ${hab.title}!"
                        )
                    }
                    dirtySave = true
                }
            }
        }
    }

    private fun pickFreeHabitatSpot(zone: WorldZone, occupied: Set<Pair<Int, Int>>, indexSeed: Int): Pair<Int, Int> {
        val candidates = when (zone) {
            WorldZone.ROOM -> listOf(-8 to -7, -6 to -7, -4 to -7, -2 to -7, -8 to -4, -3 to -4)
            WorldZone.UPSTAIRS -> listOf(2 to -7, 8 to -7, 2 to -3, 7 to -3, -2 to -4)
            WorldZone.SANDBOX -> listOf(18 to -14, 22 to -14, 26 to -14, 30 to -14, 18 to -7, 22 to -7, 26 to -7, 30 to -7, 38 to -14, 43 to -14)
            else -> listOf(3 to -8, 6 to -8, 9 to -8, 12 to -8, 3 to -6, 10 to -6, 2 to -2, 11 to -2)
        }
        val fallbackRing = when (zone) {
            WorldZone.ROOM -> listOf(-7 to -5, -5 to -5, -3 to -5, -6 to -3, -4 to -3)
            WorldZone.UPSTAIRS -> listOf(4 to -7, 6 to -7, 4 to -5, 6 to -5, 0 to -3)
            WorldZone.SANDBOX -> listOf(19 to -11, 24 to -11, 28 to -11, 19 to -4, 24 to -4, 28 to -4)
            else -> listOf(4 to -7, 7 to -7, 10 to -7, 4 to -4, 9 to -4, 2 to -5)
        }
        return candidates.firstOrNull { it !in occupied }
            ?: fallbackRing.firstOrNull { it !in occupied }
            ?: fallbackRing[indexSeed % fallbackRing.size]
    }

    // ============================================================
    // VEHICLES & DISTANT CITY CARGO DELIVERIES
    // ============================================================

    fun buyVehicle(type: VehicleType) {
        if (type == VehicleType.NONE) return
        val s = liveRenderState
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        if (type in owned) {
            selectOrMountVehicle(type)
            return
        }
        if (s.player.level < type.minLevel && !s.player.creativeMode) {
            showToast("${type.title} için Seviye ${type.minLevel} gerekiyor!")
            return
        }
        if (s.player.gold < type.price && !s.player.creativeMode) {
            showToast("${type.title} için ${type.price} Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        val nextOwned = (owned + type).distinct().joinToString(",") { it.name }
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - type.price,
                    ownedVehiclesCsv = nextOwned,
                    xp = st.player.xp + 30
                )
            )
        }
        selectOrMountVehicle(type)
        dirtySave = true
    }

    fun selectOrMountVehicle(type: VehicleType) {
        val s = liveRenderState
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        if (type != VehicleType.NONE && type !in owned && !s.player.creativeMode) return
        soundEngine.playUiPop()
        if (type == VehicleType.NONE) {
            vehicleSteerInput = 0f
            vehicleThrottleInput = 0f
            signedVehicleSpeed = 0f
        }
        mutateState { st ->
            if (type == VehicleType.NONE) {
                val cur = st.player.activeVehicle
                val inOpenWater = isWaterNavigable(st.playerX, st.playerZ) && !isArchitectureWalkable(st.playerX, st.playerZ, 0f)
                val nearPier = hypot(st.playerX - 6.5f, st.playerZ - 29.0f) < 12f
                val stepX = if (inOpenWater && nearPier) 6.5f else st.playerX
                val stepZ = if (inOpenWater && nearPier) 28.4f else st.playerZ
                val stepFloor = if (cur.isAircraft) 0f else if (inOpenWater && !nearPier) -0.55f else 0f
                st.copy(
                    playerX = stepX,
                    playerZ = stepZ,
                    playerFloorY = stepFloor,
                    playerY = stepFloor + 1.64f,
                    vehicleSpeedMps = 0f,
                    vehicleSteerNorm = 0f,
                    player = st.player.copy(
                        activeVehicle = VehicleType.NONE,
                        parkedVehicleType = if (cur != VehicleType.NONE) cur else st.player.parkedVehicleType,
                        parkedVehicleX = if (cur != VehicleType.NONE) st.playerX else st.player.parkedVehicleX,
                        parkedVehicleZ = if (cur != VehicleType.NONE) st.playerZ else st.player.parkedVehicleZ
                    ),
                    toastMessage = if (inOpenWater && !nearPier) "Denize atladın — yüzerek veya 'Bin' ile tekneye dönebilirsin!" else "Yaya moda geçildi."
                )
            } else {
                val isBoatOnly = type.isWatercraft && !type.isAircraft && type.styleTag != "ATV"
                val onWaterNow = isWaterNavigable(st.playerX, st.playerZ)
                val inRoom = isInsideSmallBuildingRoom(st.playerX, st.playerZ, st.playerFloorY)
                val spawnX: Float
                val spawnZ: Float
                val spawnFloorY: Float
                val spawnYaw: Float
                when {
                    isBoatOnly && !onWaterNow -> {
                        spawnX = 12.6f
                        spawnZ = 24.5f
                        spawnFloorY = -0.14f
                        spawnYaw = 180f
                    }
                    type.isAircraft -> {
                        spawnX = st.playerX
                        spawnZ = if (inRoom) 4.5f else st.playerZ
                        spawnFloorY = (type.flightAltitude + st.flightAltitudeAdjust).coerceAtLeast(3.6f)
                        spawnYaw = st.yawDeg
                    }
                    inRoom -> {
                        spawnX = st.playerX
                        spawnZ = 3.8f
                        spawnFloorY = 0f
                        spawnYaw = st.yawDeg
                    }
                    else -> {
                        spawnX = st.playerX
                        spawnZ = st.playerZ
                        spawnFloorY = if (onWaterNow) -0.14f else 0f
                        spawnYaw = st.yawDeg
                    }
                }
                val actionMsg = when {
                    type.isAircraft -> "${type.title} ile havalandın! İstediğin yere ve denizin üzerine uçabilirsin."
                    type.isWatercraft -> "${type.title} suya indi! Dümeni çevirip açık denize açıl!"
                    else -> "${type.title} sürüşe hazır!"
                }
                st.copy(
                    playerX = spawnX,
                    playerZ = spawnZ,
                    playerFloorY = spawnFloorY,
                    playerY = spawnFloorY + 1.54f,
                    yawDeg = spawnYaw,
                    activePanel = ActivePanel.NONE,
                    player = st.player.copy(
                        activeVehicle = type,
                        parkedVehicleType = type,
                        parkedVehicleX = spawnX,
                        parkedVehicleZ = spawnZ
                    ),
                    toastMessage = actionMsg
                )
            }
        }
        dirtySave = true
    }

    fun toggleMountVehicle() {
        val s = liveRenderState
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val candidate = s.player.parkedVehicleType.takeIf { it != VehicleType.NONE }
            ?: owned.lastOrNull()
        if (candidate == null && !s.player.creativeMode) {
            openPanel(ActivePanel.VEHICLE_CARGO)
            showToast("Henüz aracın yok — Oto, Tekne & Uçak Galerisinden alabilirsin!")
            return
        }
        if (s.player.activeVehicle != VehicleType.NONE) {
            selectOrMountVehicle(VehicleType.NONE)
            return
        }
        selectOrMountVehicle(candidate ?: VehicleType.SCOOTER)
    }

    fun acceptIncomingOrder() {
        val s = liveRenderState
        val order = s.incomingOrderAlert ?: return
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                activeCargoContract = order,
                incomingOrderAlert = null,
                mapWaypointX = order.targetX,
                mapWaypointZ = order.targetZ,
                mapWaypointLabel = "${order.recipientName} (${order.orderNumber})",
                toastMessage = "Sipariş ${order.orderNumber} kabul edildi! Kod: ${order.deliveryCode} — Hedefe git!"
            )
        }
    }

    fun dismissIncomingOrder() {
        mutateState { it.copy(incomingOrderAlert = null) }
    }

    fun acceptCityCargo(contractId: String) {
        val s = liveRenderState
        val chosen = s.availableCargoContracts.firstOrNull { it.id == contractId } ?: return
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                activeCargoContract = chosen,
                incomingOrderAlert = null,
                mapWaypointX = chosen.targetX,
                mapWaypointZ = chosen.targetZ,
                mapWaypointLabel = "${chosen.recipientName} (${chosen.orderNumber})",
                activePanel = ActivePanel.NONE,
                toastMessage = "Sipariş ${chosen.orderNumber} alındı! Teslimat Kodu: ${chosen.deliveryCode} (${chosen.distanceMeters}m)"
            )
        }
    }

    fun openDeliveryVerify() {
        val s = liveRenderState
        val contract = s.activeCargoContract ?: return
        val dist = hypot(contract.targetX - s.playerX, contract.targetZ - s.playerZ)
        if (dist > 9.5f) {
            showToast("Teslimat noktasına yaklaşın (${dist.roundToInt()}m kaldı)!")
            return
        }
        openPanel(ActivePanel.DELIVERY_VERIFY)
    }

    fun reportScammerAtDropoff() {
        val s = liveRenderState
        val contract = s.activeCargoContract ?: return
        if (!contract.hasScammer || contract.scammerExposed) return
        soundEngine.playCoinChime()
        particles.spawnBurst3D(
            contract.targetX + contract.scammerOffsetX,
            1.4f,
            contract.targetZ + contract.scammerOffsetZ,
            16,
            Color(0xFF42A5F5),
            kind = 0
        )
        mutateState { st ->
            val nextXp = st.player.xp + 25
            st.copy(
                activeCargoContract = contract.copy(scammerExposed = true),
                player = st.player.copy(
                    gold = st.player.gold + 50,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 1
                ),
                toastMessage = "Dolandırıcı ${contract.scammerName} yakalanıp kovuldu! +50 Altın uyanıklık ödülü!"
            )
        }
        dirtySave = true
    }

    fun verifyCargoDelivery(choseRealCustomer: Boolean) {
        val s = liveRenderState
        val contract = s.activeCargoContract ?: return
        val dist = hypot(contract.targetX - s.playerX, contract.targetZ - s.playerZ)
        if (dist > 10.5f) {
            showToast("Teslimat noktasına yaklaşın (${dist.roundToInt()}m kaldı)!")
            return
        }
        if (!choseRealCustomer) {
            soundEngine.playThiefAlarm()
            mutateState { st ->
                val nextDone = st.player.cityDeliveriesDone
                st.copy(
                    player = st.player.copy(
                        reputation = (st.player.reputation - 3).coerceAtLeast(0)
                    ),
                    activeCargoContract = null,
                    activePanel = ActivePanel.NONE,
                    mapWaypointX = null,
                    mapWaypointZ = null,
                    mapWaypointLabel = null,
                    availableCargoContracts = buildCityCargoContracts(st.player.dayCount, nextDone + 1, st.player.currentCityId),
                    toastMessage = "EYVAH! Kodu kontrol etmeden dolandırıcı ${contract.scammerName}'ya verdin — paketi alıp kaçtı! (-3 İtibar)"
                )
            }
            dirtySave = true
            return
        }
        val activeVeh = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: s.player.parkedVehicleType.takeIf { hypot(s.playerX - s.player.parkedVehicleX, s.playerZ - s.player.parkedVehicleZ) < 16f }
            ?: VehicleType.NONE
        val scamBonus = if (contract.hasScammer) 65 else 0
        val finalReward = computeCargoContractPayout(contract.baseRewardGold, activeVeh) + scamBonus
        soundEngine.playCoinChime()
        particles.spawnBurst3D(contract.targetX, 1.3f, contract.targetZ, 22, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val nextDone = st.player.cityDeliveriesDone + 1
            val nextXp = st.player.xp + contract.xpReward
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + finalReward,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 3,
                    cityDeliveriesDone = nextDone
                ),
                activeCargoContract = null,
                activePanel = ActivePanel.NONE,
                mapWaypointX = null,
                mapWaypointZ = null,
                mapWaypointLabel = null,
                availableCargoContracts = buildCityCargoContracts(st.player.dayCount, nextDone, st.player.currentCityId),
                toastMessage = if (contract.hasScammer) {
                    "Kod doğrulandı (${contract.deliveryCode})! Gerçek alıcı ${contract.recipientName} aldı: +$finalReward Altın!"
                } else {
                    "Sipariş ${contract.orderNumber} teslim edildi (${contract.recipientName})! +$finalReward Altın!"
                }
            )
        }
        dirtySave = true
    }

    fun completeCityCargoDelivery() {
        openDeliveryVerify()
    }

    // ============================================================
    // POLICE STATION: WITNESS REPORT, DELAYED SEARCH & 50% RECOVERY
    // ============================================================

    fun submitThiefComplaint(
        caseId: String,
        coatGuess: String,
        accessoryGuess: String,
        directionGuess: String
    ) {
        val s = liveRenderState
        val target = s.escapedThiefCases.firstOrNull { it.id == caseId } ?: return
        val accuracy = computeClueAccuracy(target, coatGuess, accessoryGuess, directionGuess)
        val searchSec = computePoliceSearchSeconds(accuracy)
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                escapedThiefCases = st.escapedThiefCases.map {
                    if (it.id == caseId) it.copy(
                        reportedToPolice = true,
                        clueAccuracy = accuracy,
                        searchProgress = 0.04f
                    ) else it
                },
                toastMessage = "Şikayet alındı ($accuracy/3 doğru eşkal). Polis yaklaşık ${searchSec.roundToInt()}sn arama başlatıyor!"
            )
        }
        dirtySave = true
    }

    fun claimPoliceRecovery(caseId: String) {
        val s = liveRenderState
        val target = s.escapedThiefCases.firstOrNull { it.id == caseId } ?: return
        if (!target.capturedByPolice || target.claimedReward) {
            showToast("Polis henüz bu hırsızı yakalamadı! Aramayı takip edin.")
            return
        }
        val refundGold = computePoliceRecoveryGold(target.stolenGold)
        soundEngine.playCoinChime()
        particles.spawnBurst3D(-42.0f, 1.3f, -3.6f, 16, Color(0xFFFFD54F), kind = 4)

        if (target.stolenCreatureName.isNotBlank() && target.stolenSpeciesId.isNotBlank()) {
            val compatHab = s.habitats.firstOrNull { it.id == target.targetHabitatId }
                ?: s.habitats.firstOrNull { it.type.isAquatic == (target.stolenCreatureKind == CreatureKind.FISH) }
            if (compatHab != null) {
                val restored = CreatureEntity(
                    habitatId = compatHab.id,
                    kind = target.stolenCreatureKind,
                    speciesId = target.stolenSpeciesId,
                    morphOrVariantId = target.stolenMorphOrVariantId.ifBlank { "wild_green" },
                    carrierGeneId = target.stolenMorphOrVariantId.ifBlank { "wild_green" },
                    name = target.stolenCreatureName,
                    sex = Sex.FEMALE,
                    isOnSale = true
                )
                viewModelScope.launch(Dispatchers.IO) {
                    val rid = repo.creatureDao.upsert(restored)
                    mutateState { st ->
                        st.copy(
                            creatures = st.creatures + restored.copy(id = rid),
                            player = st.player.copy(gold = st.player.gold + refundGold, xp = st.player.xp + 25),
                            escapedThiefCases = st.escapedThiefCases.map {
                                if (it.id == caseId) it.copy(claimedReward = true) else it
                            },
                            toastMessage = "Polis '${target.stolenCreatureName}' ve $refundGold Altın (%50 pay) teslim etti!"
                        )
                    }
                    dirtySave = true
                }
                return
            }
        }

        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = st.player.gold + refundGold, xp = st.player.xp + 25),
                escapedThiefCases = st.escapedThiefCases.map {
                    if (it.id == caseId) it.copy(claimedReward = true) else it
                },
                toastMessage = if (refundGold > 0) {
                    "Polis hırsızdan ele geçirilen paranın yarısını ($refundGold Altın / %50) teslim etti!"
                } else {
                    "Polis dosyayı kapattı!"
                }
            )
        }
        dirtySave = true
    }

    fun placeSandboxItemAt(gridX: Int, gridZ: Int, itemId: String) {
        val s = liveRenderState
        val item = SpeciesCatalog.sandboxById(itemId) ?: return
        if (s.player.gold < item.price && !s.player.creativeMode) {
            showToast("${item.name} için ${item.price} Altın gerekiyor.")
            return
        }
        val zone = detectZone(gridX.toFloat(), gridZ.toFloat())
        val key = "$gridX,$gridZ"
        val tile = SandboxTileEntity(key = key, gridX = gridX, gridY = gridZ, zone = zone, itemId = itemId)

        viewModelScope.launch(Dispatchers.IO) {
            repo.sandboxDao.upsert(tile)
            var createdHab: HabitatEntity? = null
            if (item.createsHabitatType != null) {
                val hab = HabitatEntity(
                    zone = zone,
                    type = item.createsHabitatType,
                    title = item.name,
                    gridX = gridX,
                    gridY = gridZ,
                    hasHeater = item.createsHabitatType.isAquatic && !item.createsHabitatType.name.startsWith("POND_"),
                    plantsCsv = if (item.createsHabitatType.isAquatic) "red_lotus,hornwort" else ""
                )
                val hid = repo.habitatDao.upsert(hab)
                createdHab = hab.copy(id = hid)
            }

            soundEngine.playUiPop()

            mutateState { st ->
                val newXp = st.player.xp + 15
                val newLevel = 1 + (newXp / 180)
                st.copy(
                    player = st.player.copy(
                        gold = if (st.player.creativeMode) st.player.gold else st.player.gold - item.price,
                        xp = newXp,
                        level = newLevel.coerceAtLeast(st.player.level),
                        reputation = st.player.reputation + item.ecoBonus,
                        shopThemeId = if (item.category.name == "SHOP_THEME") item.id else st.player.shopThemeId
                    ),
                    tiles = st.tiles + (key to tile),
                    habitats = if (createdHab != null) st.habitats + createdHab else st.habitats,
                    toastMessage = "${item.name} 3D dünyaya yerleştirildi!"
                )
            }
        }
    }

    fun counterOfferCustomer(deltaPercent: Int) {
        val cust = liveRenderState.activeCustomer ?: return
        val nextOffer = (cust.currentOffer * (1f + deltaPercent / 100f)).roundToInt()
        val patienceLoss = if (deltaPercent > 12) 32f else 18f
        val newPatience = cust.patience - patienceLoss
        if (newPatience <= 0f || nextOffer > cust.maxBudget * 1.15f) {
            mutateState {
                it.copy(
                    activeCustomer = null,
                    activePanel = ActivePanel.NONE,
                    toastMessage = "${cust.archetypeTitle} fiyatı yüksek bulup dükkandan ayrıldı!"
                )
            }
        } else {
            soundEngine.playUiPop()
            val acceptedOffer = nextOffer.coerceAtMost(cust.maxBudget)
            mutateState {
                it.copy(
                    activeCustomer = cust.copy(
                        currentOffer = acceptedOffer,
                        patience = newPatience,
                        dialog = "Pekala, $acceptedOffer Altına anlaşabiliriz!"
                    )
                )
            }
        }
    }

    fun dismissCustomerAndCallNext() {
        val s = liveRenderState
        val oldCust = s.activeCustomer ?: return
        soundEngine.playUiPop()
        val nextCust = if (s.player.shopOpen) spawnCustomer(s.player, s.creatures, s.shopRating) else null
        mutateState {
            it.copy(
                activeCustomer = nextCust,
                activePanel = if (nextCust != null) ActivePanel.HAGGLE_COUNTER else ActivePanel.NONE,
                toastMessage = if (nextCust != null) {
                    "${oldCust.archetypeTitle} uğurlandı. Yeni müşteri: ${nextCust.archetypeTitle}!"
                } else {
                    "${oldCust.archetypeTitle} kibarca uğurlandı."
                }
            )
        }
    }

    fun completeSaleToCustomer(creatureId: Long) {
        val s = liveRenderState
        val cust = s.activeCustomer ?: return
        val creature = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val price = cust.currentOffer
        soundEngine.playCoinChime()
        particles.spawnBurst3D(6.8f, 1.45f, -0.8f, 14, Color(0xFFFFD54F), kind = 4)

        viewModelScope.launch(Dispatchers.IO) {
            repo.creatureDao.deleteById(creatureId)
            mutateState { st ->
                val newXp = st.player.xp + 35
                val newLevel = 1 + (newXp / 180)
                st.copy(
                    creatures = st.creatures.filterNot { it.id == creatureId },
                    player = st.player.copy(
                        gold = st.player.gold + price,
                        xp = newXp,
                        level = newLevel.coerceAtLeast(st.player.level),
                        reputation = st.player.reputation + if (cust.isVip) 5 else 2
                    ),
                    activeCustomer = null,
                    activePanel = ActivePanel.NONE,
                    toastMessage = "${creature.name} satıldı! +$price Altın kazanıldı."
                )
            }
            advanceQuest("sell", 1)
        }
    }

    fun completeNetCatch(creatureId: Long) {
        val s = liveRenderState
        val cust = s.activeCustomer
        if (cust != null && cust.requestedKind == CreatureKind.FISH) {
            completeSaleToCustomer(creatureId)
        } else {
            soundEngine.playWaterSplash()
            mutateState {
                it.copy(
                    activePanel = ActivePanel.NONE,
                    player = it.player.copy(gold = it.player.gold + 45, xp = it.player.xp + 20),
                    toastMessage = "Balık başarıyla kepçeyle yakalandı! (+45 Altın)"
                )
            }
        }
    }

    fun fulfillTabletOrder(order: TabletOrder) {
        val s = liveRenderState
        val matching = s.creatures.filter { it.kind == order.kind && it.speciesId == order.speciesId }
        if (matching.size < order.count) {
            showToast("Bu sipariş için elinizde ${order.count} adet olmalı (Şu an: ${matching.size}).")
            return
        }
        val toDeliver = matching.take(order.count)
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) {
            toDeliver.forEach { repo.creatureDao.deleteById(it.id) }
            val nextOrder = generateTabletOrder(s.player.dayCount)
            val newOrderStr = "${nextOrder.customerGroup}|${nextOrder.kind.name}|${nextOrder.speciesId}|${nextOrder.count}|${nextOrder.rewardGold}|${nextOrder.reputationBonus}"
            mutateState { st ->
                st.copy(
                    creatures = st.creatures.filterNot { c -> toDeliver.any { it.id == c.id } },
                    player = st.player.copy(
                        gold = st.player.gold + order.rewardGold,
                        reputation = st.player.reputation + order.reputationBonus,
                        xp = st.player.xp + 50,
                        tabletOrdersCsv = newOrderStr
                    ),
                    toastMessage = "Özel tablet siparişi teslim edildi! +${order.rewardGold} Altın!"
                )
            }
        }
    }

    fun payRent() {
        val s = liveRenderState
        val due = s.player.rentDue
        if (due <= 0) {
            showToast("Ödenmemiş kira veya fatura borcunuz yok!")
            return
        }
        if (s.player.gold < due && !s.player.creativeMode) {
            showToast("Kira ödemek için $due Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - due,
                    rentDue = 0,
                    rentSealed = false
                ),
                toastMessage = "Kira ve faturalar ödendi! Tüm dükkan alanları açık."
            )
        }
        dirtySave = true
    }

    fun payAllTaxesAndFines() {
        val s = liveRenderState
        val p = s.player
        val officerFine = s.activePolice?.fineAmount ?: 0
        val total = p.taxDue + p.policeFineDue + officerFine
        if (total <= 0) {
            showToast("Ödenmemiş vergi veya polis cezası borcunuz yok!")
            return
        }
        if (p.gold < total && !p.creativeMode) {
            showToast("Vergi ve cezayı ödemek için $total Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        policeCooldownSec = 65f
        mutateState { st ->
            val sp = st.player
            val fineNow = st.activePolice?.fineAmount ?: 0
            val dueNow = sp.taxDue + sp.policeFineDue + fineNow
            val leavingPolice = st.activePolice?.copy(phase = PolicePhase.LEAVING)
            st.copy(
                player = sp.copy(
                    gold = if (sp.creativeMode) sp.gold else (sp.gold - dueNow).coerceAtLeast(0),
                    taxDue = 0,
                    taxOverdueDays = 0,
                    policeFineDue = 0,
                    wantedLevel = 0,
                    totalTaxesPaid = sp.totalTaxesPaid + dueNow
                ),
                activePolice = leavingPolice,
                lastArrestSummary = null,
                activePanel = if (st.activePanel == ActivePanel.POLICE_ENCOUNTER) ActivePanel.NONE else st.activePanel,
                toastMessage = if (leavingPolice != null) {
                    "Vergi + ceza ($dueNow Altın) ödendi! Polis memuru teşekkür edip devriyeye döndü."
                } else {
                    "Vergi borcu ($dueNow Altın) ödendi! Maliye siciliniz tertemiz."
                }
            )
        }
        dirtySave = true
    }

    fun executePoliceArrest(autoCaught: Boolean = false) {
        soundEngine.playPoliceSiren()
        policeCooldownSec = 75f
        mutateState { st -> applyPoliceArrestToState(st, autoCaught) }
        dirtySave = true
    }

    fun dismissArrestSummary() {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                lastArrestSummary = null,
                activePanel = ActivePanel.NONE
            )
        }
    }

    private fun applyPoliceArrestToState(st: WorldUiState, autoCaught: Boolean): WorldUiState {
        val p = st.player
        val officer = st.activePolice
        val officerName = officer?.officerName ?: "Komiser Kaya"
        val taxOwed = p.taxDue
        val fine = officer?.fineAmount ?: SimulationTicker.computeTaxFine(taxOwed, p.taxOverdueDays)
        val totalDebt = taxOwed + p.policeFineDue + fine
        val seized = (p.gold - 35).coerceAtLeast(0).coerceAtMost(totalDebt)
        val remaining = (totalDebt - seized).coerceAtLeast(0)
        val repLoss = 4
        val nextDay = p.dayCount + 1
        val summary = PoliceArrestSummary(
            officerName = officerName,
            taxOwed = taxOwed,
            fineApplied = fine,
            cashSeized = seized,
            remainingDebt = remaining,
            reputationLost = repLoss,
            message = if (autoCaught) {
                "$officerName sizi yakalayıp karakola götürdü! Vergi + $fine Altın para cezası kesildi, $seized Altın kasadan haczedildi ve dükkan 1 gün kapatıldı."
            } else {
                "Vergi borcu ödenemediği için $officerName sizi karakola götürdü! $fine Altın para cezası yazıldı ve dükkan 1 gün kapatıldı."
            }
        )
        policeCooldownSec = 75f
        return st.copy(
            player = p.copy(
                gold = (p.gold - seized).coerceAtLeast(0),
                reputation = (p.reputation - repLoss).coerceAtLeast(0),
                taxDue = 0,
                taxOverdueDays = 0,
                policeFineDue = remaining,
                wantedLevel = 0,
                jailPenaltyCount = p.jailPenaltyCount + 1,
                shopOpen = false,
                dayCount = nextDay,
                calendarDay = ((p.calendarDay) % 28) + 1,
                timeOfDay = 0.28f
            ),
            activePolice = null,
            activeCustomer = null,
            lastArrestSummary = summary,
            activePanel = ActivePanel.POLICE_ENCOUNTER,
            playerX = -5.0f,
            playerFloorY = 0f,
            playerY = 1.64f,
            playerZ = -5.0f,
            toastMessage = "KARAKOL TUTANAĞI: $fine Altın para cezası kesildi, $seized Altın tahsil edildi!"
        )
    }

    fun hireStaff(isCashier: Boolean) {
        val s = liveRenderState
        val cost = if (isCashier) 650 else 480
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("İşe alım için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    hasCashier = if (isCashier) true else st.player.hasCashier,
                    hasApprentice = if (!isCashier) true else st.player.hasApprentice
                ),
                toastMessage = if (isCashier) "Kasiyer işe alındı! Otomatik satış desteği aktif." else "Çırak işe alındı! Kafes ve cam temizliğine yardım ediyor."
            )
        }
        dirtySave = true
    }

    fun unlockShopExtension(upstairs: Boolean) {
        val s = liveRenderState
        val cost = if (upstairs) 900 else 600
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Genişletme için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) {
            val newHab = if (upstairs) {
                HabitatEntity(
                    zone = WorldZone.UPSTAIRS,
                    type = HabitatType.AVIARY_INDOOR,
                    title = "2. Kat Egzotik Voliyer",
                    gridX = 1,
                    gridY = -6
                )
            } else {
                HabitatEntity(
                    zone = WorldZone.SHOP,
                    type = HabitatType.TANK_SHOWCASE,
                    title = "Arka Oda Dev Vitrini",
                    gridX = 2,
                    gridY = -3,
                    plantsCsv = "amazon_sword,anubias"
                )
            }
            val hid = repo.habitatDao.upsert(newHab)
            mutateState { st ->
                st.copy(
                    player = st.player.copy(
                        gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                        upstairsUnlocked = if (upstairs) true else st.player.upstairsUnlocked,
                        backroomUnlocked = if (!upstairs) true else st.player.backroomUnlocked
                    ),
                    habitats = st.habitats + newHab.copy(id = hid),
                    toastMessage = if (upstairs) "Üst Kat Papağan Voliyeri açıldı!" else "Arka Oda Dev Vitrini açıldı!"
                )
            }
        }
    }

    fun restAtTeaGarden() {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                player = st.player.copy(xp = st.player.xp + 20, reputation = st.player.reputation + 1),
                creatures = st.creatures.map { it.copy(rest = 100f, funScore = (it.funScore + 15f).coerceAtMost(100f)) },
                toastMessage = "Çay bahçesinde dinlendiniz! Tüm kuşlar ve canlılar neşelendi."
            )
        }
        dirtySave = true
    }

    fun rewardMiniGame(title: String, goldEarned: Int, xpEarned: Int) {
        soundEngine.playCoinChime()
        mutateState { st ->
            val newXp = st.player.xp + xpEarned
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + goldEarned,
                    xp = newXp,
                    level = (1 + newXp / 180).coerceAtLeast(st.player.level)
                ),
                toastMessage = "$title tamamlandı! +$goldEarned Altın, +$xpEarned XP"
            )
        }
        dirtySave = true
    }

    fun parseQuests(csv: String): List<DailyQuest> {
        return csv.split(",").mapNotNull { token ->
            val parts = token.split(":")
            if (parts.size < 3) return@mapNotNull null
            val id = parts[0]
            val progParts = parts[1].split("/")
            val p = progParts.getOrNull(0)?.toIntOrNull() ?: 0
            val t = progParts.getOrNull(1)?.toIntOrNull() ?: 5
            val r = parts[2].toIntOrNull() ?: 100
            val claimed = parts.getOrNull(3) == "1"
            val title = when (id) {
                "feed" -> "Kuş ve Balıkları Besle"
                "clean" -> "Kafes veya Akvaryum Temizle"
                "sell" -> "Müşteriye Canlı Satışı Yap"
                else -> "Günlük Bakım"
            }
            DailyQuest(id, title, t, p, r, claimed)
        }
    }

    private fun advanceQuest(questId: String, amount: Int) {
        var completedTitle: String? = null
        mutateState { st ->
            val updated = parseQuests(st.player.questsStateCsv).joinToString(",") { q ->
                val nextP = if (q.id == questId) (q.progress + amount).coerceAtMost(q.targetCount) else q.progress
                if (q.id == questId && q.progress < q.targetCount && nextP >= q.targetCount && !q.claimed) {
                    completedTitle = q.title
                }
                "${q.id}:$nextP/${q.targetCount}:${q.rewardGold}:${if (q.claimed) "1" else "0"}"
            }
            st.copy(
                player = st.player.copy(questsStateCsv = updated),
                toastMessage = completedTitle?.let { "Görev tamamlandı: $it! Menü > Görev'den ödülünü al." } ?: st.toastMessage
            )
        }
    }

    fun claimQuest(questId: String) {
        val s = liveRenderState
        val quests = parseQuests(s.player.questsStateCsv)
        val q = quests.firstOrNull { it.id == questId } ?: return
        if (q.progress < q.targetCount || q.claimed) return
        soundEngine.playCoinChime()
        val updatedCsv = quests.joinToString(",") { item ->
            val cl = if (item.id == questId) true else item.claimed
            "${item.id}:${item.progress}/${item.targetCount}:${item.rewardGold}:${if (cl) "1" else "0"}"
        }
        mutateState {
            it.copy(
                player = it.player.copy(
                    gold = it.player.gold + q.rewardGold,
                    questsStateCsv = updatedCsv
                ),
                toastMessage = "Görev ödülü alındı: +${q.rewardGold} Altın!"
            )
        }
        dirtySave = true
    }

    fun parseTabletOrder(csv: String): TabletOrder {
        val parts = csv.split("|")
        return TabletOrder(
            id = "tab_1",
            customerGroup = parts.getOrNull(0) ?: "Anaokulu Grubu",
            kind = runCatching { CreatureKind.valueOf(parts.getOrNull(1) ?: "BIRD") }.getOrDefault(CreatureKind.BIRD),
            speciesId = parts.getOrNull(2) ?: "budgie",
            count = parts.getOrNull(3)?.toIntOrNull() ?: 2,
            rewardGold = parts.getOrNull(4)?.toIntOrNull() ?: 290,
            reputationBonus = parts.getOrNull(5)?.toIntOrNull() ?: 2,
            expiresOnDay = liveRenderState.player.dayCount + 2
        )
    }

    private fun generateTabletOrder(day: Int): TabletOrder {
        val isBird = day % 2 == 0
        val groups = listOf(
            "Mahalle İlkokulu",
            "Sahil Oteli Akvaryumu",
            "Botanik Kafe Terası",
            "Şehir Bilim Müzesi",
            "Egzotik Kuş & Doğa Derneği",
            "Belediye Kültür Parkı"
        )
        val group = groups[(day + Random.nextInt(groups.size)) % groups.size]
        return if (isBird) {
            val sp = SpeciesCatalog.birdSpecies.take(16).random()
            TabletOrder("tab_$day", group, CreatureKind.BIRD, sp.id, 2, (sp.basePrice * 2.8f).roundToInt(), 3, day + 2)
        } else {
            val sp = SpeciesCatalog.fishSpecies.take(20).random()
            TabletOrder("tab_$day", group, CreatureKind.FISH, sp.id, 2, (sp.basePrice * 2.8f).roundToInt(), 3, day + 2)
        }
    }

    private fun spawnCustomer(
        player: PlayerStateEntity,
        creatures: List<CreatureEntity>,
        shopRating: Float = 4.5f
    ): CustomerProfile? {
        val shopStock = creatures.filter { it.isOnSale }
        val pool = if (shopStock.isNotEmpty()) shopStock else creatures
        if (pool.isEmpty()) return null
        val target = pool.random()
        val archetypes = listOf(
            "Meraklı Öğrenci" to false,
            "Genç Aile" to false,
            "Emekli Kanarya Sever" to false,
            "Şehir Fotoğrafçısı" to false,
            "Kafe Sahibi" to false,
            "Biyoloji Öğretmeni" to false,
            "Nadir Renk Koleksiyoncusu" to true,
            "Akvaryum Uzmanı" to true,
            "Egzotik Tür Meraklısı" to true,
            "Denizcilik Kulübü Üyesi" to true
        )
        val (title, vip) = archetypes.random()
        val spName = if (target.kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(target.speciesId).name
        } else {
            SpeciesCatalog.fishById(target.speciesId).name
        }
        val baseVal = if (target.kind == CreatureKind.BIRD) {
            (SpeciesCatalog.birdById(target.speciesId).basePrice * SpeciesCatalog.morphById(target.morphOrVariantId).rarityMultiplier).roundToInt()
        } else {
            (SpeciesCatalog.fishById(target.speciesId).basePrice * SpeciesCatalog.variantById(target.morphOrVariantId).rarityMultiplier).roundToInt()
        }
        val ratingMult = when {
            shopRating >= 4.5f -> 1.25f
            shopRating >= 4.2f -> 1.16f
            shopRating >= 3.5f -> 1.0f
            else -> 0.88f
        }
        val offer = (baseVal * (if (vip) 1.35f else 1.15f) * ratingMult).roundToInt()
        return CustomerProfile(
            id = "cust_${System.currentTimeMillis()}",
            archetypeTitle = title,
            personality = BirdPersonality.entries.random(),
            requestedKind = target.kind,
            requestedSpeciesId = target.speciesId,
            requestedMorphOrVariantId = target.morphOrVariantId,
            maxBudget = (offer * 1.32f).roundToInt(),
            currentOffer = offer,
            patience = 100f,
            maxPatience = 100f,
            isVip = vip,
            dialog = if (shopRating >= 4.2f) {
                "Merhaba! Pırıl pırıl dükkanınız için güzel bir $spName arıyorum, $offer Altın teklif ediyorum."
            } else {
                "Merhaba! Güzel bir $spName arıyorum, $offer Altın teklif ediyorum."
            }
        )
    }

    // ============================================================
    // AIRCRAFT FLIGHT CONTROLS & 3D TIME-TRIAL / SKY-RING RACES
    // ============================================================

    fun adjustFlightAltitude(delta: Float) {
        val s = liveRenderState
        if (!s.player.activeVehicle.isAircraft) return
        mutateState { st ->
            st.copy(flightAltitudeAdjust = (st.flightAltitudeAdjust + delta).coerceIn(-10.0f, 22.0f))
        }
    }

    fun startRace(courseId: String) {
        val s = liveRenderState
        val course = WorldActivitiesCatalog.raceCourses.firstOrNull { it.id == courseId } ?: return
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val curVeh = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: s.player.parkedVehicleType.takeIf { it != VehicleType.NONE }
            ?: owned.lastOrNull()
            ?: VehicleType.NONE
        if (course.requiresAircraft && !curVeh.isAircraft && !s.player.creativeMode) {
            showToast("Gökyüzü yarışı için bir Hava Aracı (Drone/Helikopter/Uçak) seçmelisin!")
            return
        }
        val useVeh = when {
            course.requiresAircraft && curVeh.isAircraft -> curVeh
            course.requiresAircraft && s.player.creativeMode -> VehicleType.ROBINSON_HELI
            !course.requiresAircraft && curVeh != VehicleType.NONE && !curVeh.isAircraft -> curVeh
            else -> owned.firstOrNull { !it.isAircraft } ?: VehicleType.SCOOTER
        }
        val firstWp = course.waypoints.first()
        val startX = if (course.requiresAircraft) -32.5f else 6.5f
        val startZ = if (course.requiresAircraft) 8.2f else 7.6f
        val startFloor = if (useVeh.isAircraft) useVeh.flightAltitude else 0f
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                activePanel = ActivePanel.NONE,
                playerX = startX,
                playerZ = startZ,
                playerFloorY = startFloor,
                playerY = startFloor + 1.56f,
                yawDeg = if (course.requiresAircraft) 90f else 90f,
                player = st.player.copy(activeVehicle = useVeh, parkedVehicleType = useVeh),
                activeRace = ActiveRaceState(
                    courseId = course.id,
                    title = course.title,
                    requiresAircraft = course.requiresAircraft,
                    currentWaypointIndex = 0,
                    totalWaypoints = course.waypoints.size,
                    timeLeftSec = course.timeLimitSec,
                    elapsedSec = 0f,
                    targetX = firstWp.x,
                    targetY = firstWp.y,
                    targetZ = firstWp.z
                ),
                toastMessage = "YARIŞ BAŞLADI: ${course.title}! Işıklı kapılara sür/uç!"
            )
        }
    }

    fun cancelRace() {
        mutateState { it.copy(activeRace = null, toastMessage = "Yarış iptal edildi.") }
    }

    // ============================================================
    // INTERNATIONAL TRADE, BANKING & STOCK MARKET
    // ============================================================

    fun launchIntlShipment(countryCode: String) {
        val s = liveRenderState
        val partner = WorldActivitiesCatalog.internationalPartners.firstOrNull { it.code == countryCode } ?: return
        if (s.activeShipments.size >= 4) {
            showToast("Aynı anda en fazla 4 uluslararası sevkiyat aktif olabilir!")
            return
        }
        val cost = partner.importCostGold
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("${partner.countryName} sevkiyatı için $cost Altın sermaye gerekiyor!")
            return
        }
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val bestVeh = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: owned.maxByOrNull { it.cargoBonus }
            ?: VehicleType.NONE
        val payout = WorldActivitiesCatalog.computeIntlProfit(partner, bestVeh, s.player.dayCount)
        val duration = WorldActivitiesCatalog.computeIntlDurationSec(partner, bestVeh)
        val shipment = ActiveIntlShipment(
            id = "intl_${System.currentTimeMillis()}_${partner.code}",
            countryCode = partner.code,
            title = "${partner.countryName}: ${partner.exportTitle}",
            investedGold = cost,
            expectedPayoutGold = payout,
            vehicleUsedTitle = if (bestVeh != VehicleType.NONE) bestVeh.title else "Ticaret Gemisi",
            progressSec = 0f,
            totalDurationSec = duration,
            xpReward = 26 + (cost / 40)
        )
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost
                ),
                activeShipments = st.activeShipments + shipment,
                toastMessage = "${partner.hubCity} sevkiyatı yola çıktı (${duration.roundToInt()}sn • Tahmini +$payout Altın)!"
            )
        }
        dirtySave = true
    }

    fun exportCreatureIntl(countryCode: String, creatureId: Long) {
        val s = liveRenderState
        val partner = WorldActivitiesCatalog.internationalPartners.firstOrNull { it.code == countryCode } ?: return
        val cr = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val basePrice = if (cr.kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(cr.speciesId).basePrice * SpeciesCatalog.morphById(cr.morphOrVariantId).rarityMultiplier
        } else {
            SpeciesCatalog.fishById(cr.speciesId).basePrice * SpeciesCatalog.variantById(cr.morphOrVariantId).rarityMultiplier
        }
        val matchBonus = if (cr.kind == partner.preferredKind) 1.38f else 1.05f
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val bestAir = owned.filter { it.isAircraft }.maxByOrNull { it.cargoBonus }
        val vehMult = if (bestAir != null) 1.35f else 1.0f
        val market = WorldActivitiesCatalog.countryMarketMultiplier(partner.code, s.player.dayCount)
        val finalGold = (basePrice * matchBonus * vehMult * market).roundToInt().coerceAtLeast(110)

        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) { repo.creatureDao.deleteById(cr.id) }
        mutateState { st ->
            val nextXp = st.player.xp + 34
            st.copy(
                creatures = st.creatures.filterNot { it.id == cr.id },
                player = st.player.copy(
                    gold = st.player.gold + finalGold,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 2,
                    tradeDealsDone = st.player.tradeDealsDone + 1
                ),
                toastMessage = "${cr.name} -> ${partner.countryName} ihracatı tamamlandı! +$finalGold Altın!"
            )
        }
        dirtySave = true
    }

    fun depositBank(amount: Int) {
        val s = liveRenderState
        val amt = amount.coerceAtMost(s.player.gold)
        if (amt <= 0) {
            showToast("Yatırılacak yeterli nakit yok!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold - amt,
                    bankSavings = st.player.bankSavings + amt
                ),
                toastMessage = "$amt Altın bankaya yatırıldı (Günlük +%8 faiz işliyor)."
            )
        }
        dirtySave = true
    }

    fun withdrawBank(amount: Int) {
        val s = liveRenderState
        val amt = amount.coerceAtMost(s.player.bankSavings)
        if (amt <= 0) {
            showToast("Banka hesabında bakiye yok!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + amt,
                    bankSavings = st.player.bankSavings - amt
                ),
                toastMessage = "$amt Altın banka hesabından çekildi."
            )
        }
        dirtySave = true
    }

    fun takeLoan(amount: Int) {
        val s = liveRenderState
        val maxDebt = 4000 + s.player.level * 1200
        if (s.player.loanDebt + amount > maxDebt) {
            showToast("Kredi limitiniz dolu (Maks: $maxDebt Altın)!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + amount,
                    loanDebt = st.player.loanDebt + amount
                ),
                toastMessage = "$amount Altın ticari kredi alındı! (Günlük %10 faiz işler)"
            )
        }
        dirtySave = true
    }

    fun repayLoan(amount: Int) {
        val s = liveRenderState
        val pay = minOf(amount, s.player.loanDebt, s.player.gold)
        if (pay <= 0) {
            showToast("Ödenecek kredi veya yeterli altın yok!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold - pay,
                    loanDebt = (st.player.loanDebt - pay).coerceAtLeast(0)
                ),
                toastMessage = "$pay Altın kredi borcu ödendi!"
            )
        }
        dirtySave = true
    }

    fun buyStock(symbol: String, qty: Int) {
        val s = liveRenderState
        val list = WorldActivitiesCatalog.parseStocks(s.player.stocksCsv)
        val target = list.firstOrNull { it.symbol == symbol } ?: return
        val cost = target.price * qty
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("$qty lot ${target.symbol} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        val updated = list.map {
            if (it.symbol == symbol) it.copy(ownedShares = it.ownedShares + qty) else it
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    stocksCsv = WorldActivitiesCatalog.encodeStocks(updated)
                ),
                toastMessage = "$qty adet ${target.name} hissesi alındı (-$cost Altın)."
            )
        }
        dirtySave = true
    }

    fun sellStockAll(symbol: String) {
        val s = liveRenderState
        val list = WorldActivitiesCatalog.parseStocks(s.player.stocksCsv)
        val target = list.firstOrNull { it.symbol == symbol } ?: return
        if (target.ownedShares <= 0) return
        val revenue = target.price * target.ownedShares
        soundEngine.playCoinChime()
        val updated = list.map {
            if (it.symbol == symbol) it.copy(ownedShares = 0) else it
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + revenue,
                    stocksCsv = WorldActivitiesCatalog.encodeStocks(updated)
                ),
                toastMessage = "${target.ownedShares} adet ${target.symbol} satıldı (+$revenue Altın)!"
            )
        }
        dirtySave = true
    }

    // ============================================================
    // HEIST OPERATIONS, WANTED LEVEL, PET CONTEST & VIP AUCTION
    // ============================================================

    fun buyHeistTool(tool: HeistToolType) {
        val s = liveRenderState
        val owned = s.player.ownedToolsCsv.split(",").filter { it.isNotBlank() }.toSet()
        if (tool.name in owned) return
        if (s.player.gold < tool.price && !s.player.creativeMode) {
            showToast("${tool.title} için ${tool.price} Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        val nextCsv = (owned + tool.name).joinToString(",")
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - tool.price,
                    ownedToolsCsv = nextCsv
                ),
                toastMessage = "${tool.title} alındı! Soygun kasa şansı & gizlilik arttı."
            )
        }
        dirtySave = true
    }

    fun completeHeist(targetId: String, perfectPins: Boolean) {
        val s = liveRenderState
        val target = WorldActivitiesCatalog.heistTargets.firstOrNull { it.id == targetId } ?: return
        val ownedTools = s.player.ownedToolsCsv.split(",").filter { it.isNotBlank() }.toSet()
        val hasThermite = HeistToolType.THERMITE.name in ownedTools
        val hasJammer = HeistToolType.JAMMER.name in ownedTools
        val ownedVeh = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val getaway = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: ownedVeh.maxByOrNull { it.speedMps }
            ?: VehicleType.NONE

        val speedBonus = (getaway.speedMps / 25f).coerceIn(0f, 0.35f)
        val thermiteMult = if (hasThermite) 1.22f else 1.0f
        val perfectMult = if (perfectPins) 1.25f else 1.0f
        val baseLoot = Random.nextInt(target.minLootGold, target.maxLootGold + 1)
        val finalLoot = (baseLoot * (1f + speedBonus) * thermiteMult * perfectMult).roundToInt()

        val starGain = if (hasJammer && target.wantedStarsAdd > 1) target.wantedStarsAdd - 1 else target.wantedStarsAdd
        val newWanted = (s.player.wantedLevel + starGain).coerceIn(0, 5)

        val bonusCrates = if (target.grantsExoticCrate) {
            val isBird = Random.nextBoolean()
            val exoticSpecies = if (isBird) {
                listOf("sun_conure", "lorikeet", "african_grey", "cockatoo", "scarlet_macaw").random()
            } else {
                listOf("axolotl", "discus", "flowerhorn", "koi", "arowana").random()
            }
            val morphOrVar = if (isBird) SpeciesCatalog.birdMorphs.random().id else SpeciesCatalog.fishVariants.random().id
            val label = if (isBird) SpeciesCatalog.birdById(exoticSpecies).name else SpeciesCatalog.fishById(exoticSpecies).name
            listOf(
                CargoCrateItem(
                    id = "heist_crate_${System.currentTimeMillis()}",
                    label = "Ganimet: $label",
                    payloadKind = CratePayloadKind.CREATURE,
                    deliveryCode = "0000",
                    kind = if (isBird) CreatureKind.BIRD else CreatureKind.FISH,
                    speciesId = exoticSpecies,
                    morphOrVariantId = morphOrVar,
                    targetHabitatId = 0L,
                    forSale = true,
                    targetZone = WorldZone.SHOP,
                    worldX = 3.2f + Random.nextFloat() * 3.0f,
                    worldZ = -1.6f,
                    needsCourierCode = false
                )
            )
        } else emptyList()

        soundEngine.playCoinChime()
        particles.spawnBurst3D(s.playerX, s.playerFloorY + 1.4f, s.playerZ, 20, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val nextXp = st.player.xp + 55
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + finalLoot,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    wantedLevel = newWanted,
                    heistsCompleted = st.player.heistsCompleted + 1
                ),
                unboxedCrates = st.unboxedCrates + bonusCrates,
                toastMessage = buildString {
                    append("SOYGUN BAŞARILI! +$finalLoot Altın ganimet (${getaway.title} kaçışı)")
                    if (bonusCrates.isNotEmpty()) append(" + Dükkanda 1 Egzotik Kutu!")
                    append(" • Aranma: ${newWanted}⭐")
                }
            )
        }
        dirtySave = true
    }

    fun failHeist(targetId: String) {
        val s = liveRenderState
        val target = WorldActivitiesCatalog.heistTargets.firstOrNull { it.id == targetId } ?: return
        soundEngine.playPoliceSiren()
        val nextWanted = (s.player.wantedLevel + target.wantedStarsAdd).coerceIn(1, 5)
        val fine = (target.minLootGold * 0.25f).roundToInt().coerceAtLeast(90)
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    wantedLevel = nextWanted,
                    policeFineDue = st.player.policeFineDue + fine
                ),
                toastMessage = "ALARM ÇALDI! Soygun başarısız — +$fine Altın ceza ve ${nextWanted}⭐ Aranma!"
            )
        }
        dirtySave = true
    }

    fun payWantedBail() {
        val s = liveRenderState
        val stars = s.player.wantedLevel
        if (stars <= 0) {
            showToast("Şu anda polis tarafından aranmıyorsun!")
            return
        }
        val bailCost = stars * 180
        if (s.player.gold < bailCost && !s.player.creativeMode) {
            showToast("Kefaletle sicil temizlemek için $bailCost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        policeCooldownSec = 60f
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - bailCost,
                    wantedLevel = 0
                ),
                activePolice = st.activePolice?.copy(phase = PolicePhase.LEAVING),
                toastMessage = "Kefalet ödendi ($bailCost Altın)! Aranma yıldızları temizlendi."
            )
        }
        dirtySave = true
    }

    fun enterPetContest(creatureId: Long) {
        val s = liveRenderState
        val cr = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val entryFee = 50
        if (s.player.gold < entryFee && !s.player.creativeMode) {
            showToast("Yarışma katılım ücreti $entryFee Altın!")
            return
        }
        val rarity = if (cr.kind == CreatureKind.BIRD) {
            SpeciesCatalog.morphById(cr.morphOrVariantId).rarityMultiplier
        } else {
            SpeciesCatalog.variantById(cr.morphOrVariantId).rarityMultiplier
        }
        val talkBonus = if (cr.kind == CreatureKind.BIRD && cr.learnedWordsCsv.isNotBlank()) 16 else 0
        val score = (cr.health * 0.35f + cr.bond * 0.30f + cr.careScore * 0.25f + rarity * 12f + talkBonus).roundToInt()
        val prize = when {
            score >= 95 -> 420
            score >= 78 -> 240
            score >= 60 -> 130
            else -> 65
        }
        val rank = when {
            score >= 95 -> "ALTIN KUPA (1.)"
            score >= 78 -> "GÜMÜŞ MADALYA (2.)"
            score >= 60 -> "BRONZ ÖDÜL (3.)"
            else -> "Mansiyon Ödülü"
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextXp = st.player.xp + 30
            st.copy(
                player = st.player.copy(
                    gold = (if (st.player.creativeMode) st.player.gold else st.player.gold - entryFee) + prize,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 2
                ),
                toastMessage = "${cr.name} ($score puan) -> $rank! +$prize Altın ödül kazandın!"
            )
        }
        dirtySave = true
    }

    fun runVipAuction(creatureId: Long) {
        val s = liveRenderState
        val cr = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val baseVal = if (cr.kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(cr.speciesId).basePrice * SpeciesCatalog.morphById(cr.morphOrVariantId).rarityMultiplier
        } else {
            SpeciesCatalog.fishById(cr.speciesId).basePrice * SpeciesCatalog.variantById(cr.morphOrVariantId).rarityMultiplier
        }
        val repBoost = 1.0f + (s.player.reputation / 120f).coerceIn(0f, 0.35f)
        val auctionRoll = 1.42f + Random.nextFloat() * 0.72f
        val finalBid = (baseVal * repBoost * auctionRoll).roundToInt().coerceAtLeast(140)
        val buyerName = AUCTION_BUYERS.random()
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) { repo.creatureDao.deleteById(cr.id) }
        mutateState { st ->
            val nextXp = st.player.xp + 40
            st.copy(
                creatures = st.creatures.filterNot { it.id == cr.id },
                player = st.player.copy(
                    gold = st.player.gold + finalBid,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 3
                ),
                toastMessage = "MÜZAYEDE SATILDI! $buyerName '${cr.name}' için $finalBid Altın ödedi!"
            )
        }
        dirtySave = true
    }

    // ============================================================
    // OPEN-SEA TRAVEL TO PLAYABLE CITIES & CHAIN MARKET EMPIRE
    // ============================================================

    fun buyChainBranch(branchId: String) {
        val s = liveRenderState
        val def = CityAndChainCatalog.branchById(branchId) ?: return
        if (s.chainBranches.any { it.id == branchId }) {
            showToast("${def.name} şubesine zaten sahipsin!")
            return
        }
        if (s.player.gold < def.purchasePrice && !s.player.creativeMode) {
            showToast("${def.name} açılışı için ${def.purchasePrice} Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextXp = st.player.xp + 75
            val newList = st.chainBranches + ChainBranchState(id = branchId, level = 1)
            st.copy(
                chainBranches = newList,
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - def.purchasePrice,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 8
                ),
                toastMessage = "YENİ ZİNCİR ŞUBE AÇILDI: ${def.name}! Şimdi işçi alarak pasif gelirini büyüt!"
            )
        }
        dirtySave = true
    }

    fun hireBranchWorker(branchId: String, role: BranchWorkerRole) {
        val s = liveRenderState
        val branchDef = CityAndChainCatalog.branchById(branchId) ?: return
        val stBranch = s.chainBranches.firstOrNull { it.id == branchId }
        if (stBranch == null) {
            showToast("İşçi almak için önce ${branchDef.name} şubesini satın alın!")
            return
        }
        val curCount = stBranch.workers[role] ?: 0
        if (curCount >= 6) {
            showToast("Bu şubede maksimum 6 ${role.title} çalıştırılabilir!")
            return
        }
        if (s.player.gold < role.hireCost && !s.player.creativeMode) {
            showToast("${role.title} işe almak için ${role.hireCost} Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val updatedBranches = st.chainBranches.map { b ->
                if (b.id == branchId) {
                    val m = b.workers.toMutableMap()
                    m[role] = curCount + 1
                    b.copy(workers = m)
                } else b
            }
            st.copy(
                chainBranches = updatedBranches,
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - role.hireCost,
                    xp = st.player.xp + 22,
                    reputation = st.player.reputation + 2
                ),
                toastMessage = "${branchDef.name} şubesine ${role.title} alındı! (+${role.passiveGoldPerMin} Altın/dk)"
            )
        }
        dirtySave = true
    }

    fun upgradeChainBranch(branchId: String) {
        val s = liveRenderState
        val def = CityAndChainCatalog.branchById(branchId) ?: return
        val stBranch = s.chainBranches.firstOrNull { it.id == branchId } ?: return
        if (stBranch.level >= 5) {
            showToast("${def.name} zaten maksimum Seviye 5!")
            return
        }
        val cost = CityAndChainCatalog.branchUpgradeCost(def, stBranch.level)
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Şube yükseltmesi için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        val nextLv = stBranch.level + 1
        mutateState { st ->
            val updated = st.chainBranches.map {
                if (it.id == branchId) it.copy(level = nextLv) else it
            }
            st.copy(
                chainBranches = updated,
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    xp = st.player.xp + 40,
                    reputation = st.player.reputation + 4
                ),
                toastMessage = "${def.name} Seviye $nextLv oldu! Pasif geliri %35 arttı!"
            )
        }
        dirtySave = true
    }

    companion object {
        private val FOUR_WHEEL_STYLES = setOf("SEDAN", "SUV", "SPORT", "SUPERCAR", "PICKUP", "VAN", "TRUCK")
        private val THIEF_COATS = listOf("Siyah Mont", "Kırmızı Ceket", "Lacivert Parka", "Yeşil Kapüşonlu")
        private val THIEF_ACCESSORIES = listOf("Siyah Göz Maskesi", "Bere Şapka", "Güneş Gözlüğü", "Sırt Çantası")
        private val THIEF_ESCAPES = listOf(
            Triple("Sahil İskelesi Yönü", 6.5f, 13.0f),
            Triple("Batı Karakol Bulvarı", -28.0f, 8.2f),
            Triple("Doğu Oto Galeri Yönü", 54.0f, 8.2f)
        )
        private val THIEF_NAMES = listOf("Kurnaz Tilki", "Gölge Maske", "Hızlı Cepçi", "Kafes Hırsızı")
        private val POLICE_OFFICERS = listOf("Komiser Kaya", "Memur Demir", "Müfettiş Aras")
        private val AUCTION_BUYERS = listOf("Dubai Koleksiyoneri", "Tokyo Koi Vakfı", "Londra Kuş Derneği", "VIP Milyoner")

        /**
         * All solid building AABBs [minX, maxX, minZ, maxZ, ...] across the 600m x 340m Mega Metropolis,
         * indexed at init into a 64m spatial hash grid (CITY_GRID) for O(1) collision checks.
         */
        private val SOLID_CITY_BLOCKS = floatArrayOf(
            // Core inner avenues towers & townhouses
            -62.8f, -50.0f, -9.8f, 2.2f,
            -62.8f, -48.8f, -19.5f, -10.8f,
            -47.8f, -37.0f, -19.5f, -10.8f,
            -28.2f, -11.3f, -19.3f, -11.2f,
            70.0f, 82.0f, -9.8f, 2.2f,
            83.0f, 94.2f, -9.8f, 2.2f,
            57.0f, 74.2f, -19.5f, -10.8f,
            76.0f, 94.2f, -19.5f, -10.8f,
            -27.2f, -19.0f, -7.2f, 2.2f,
            -18.2f, -10.3f, -8.2f, 2.2f,
            // Waterfront boardwalk kiosks
            -56.2f, -46.8f, 10.65f, 14.0f,
            -26.2f, -17.8f, 10.65f, 14.0f,
            -13.3f, -3.8f, 10.65f, 14.0f,
            13.8f, 22.2f, 10.65f, 14.0f,
            22.8f, 32.2f, 10.65f, 14.0f,
            34.8f, 44.2f, 10.65f, 14.0f,
            59.8f, 69.2f, 10.65f, 14.0f,
            73.8f, 84.2f, 10.65f, 14.0f,
            // Airport Terminal, Hangar 2 & Control Tower
            -140f, -102f, -76f, -66f,
            -188f, -152f, -76f, -65f,
            -140f, -128f, -50f, -40f,
            // Central Park Lake Basin
            -2f, 24f, -65f, -49f,
            // Logistics Hub Warehouses
            60f, 72f, -74f, -59f,
            88f, 104f, -74f, -44f,
            // North & West Suburb Villas
            -26f, -14f, -120f, -102f,
            -6f, 6f, -122f, -108f,
            24f, 40f, -120f, -100f,
            60f, 80f, -122f, -102f,
            86f, 102f, -120f, -98f,
            -186f, -166f, -120f, -102f,
            -150f, -130f, -122f, -102f,
            -118f, -102f, -120f, -100f,
            // Downtown Financial Skyscrapers (X: 118..300)
            118f, 134f, -26f, -8f,
            142f, 160f, -26f, -6f,
            120f, 136f, -72f, -52f,
            144f, 164f, -72f, -44f,
            120f, 140f, -124f, -100f,
            150f, 174f, -124f, -96f,
            196f, 218f, -26f, -6f,
            228f, 250f, -26f, -6f,
            198f, 222f, -74f, -46f,
            230f, 252f, -74f, -46f,
            198f, 224f, -178f, -146f,
            272f, 298f, -26f, -6f,
            272f, 300f, -74f, -46f,
            // Metro Sports Stadium stands (field inside -183..-121 x -233..-211 remains playable!)
            -192f, -112f, -242f, -234f,
            -192f, -112f, -210f, -202f,
            -192f, -184f, -234f, -210f,
            -120f, -112f, -234f, -210f,
            // University & Hospital Complex + North Grand Towers
            -82f, -42f, -180f, -150f,
            -26f, -4f, -240f, -212f,
            12f, 36f, -240f, -212f,
            62f, 92f, -240f, -210f,
            -256f, -216f, -76f, -46f,
            -256f, -214f, -28f, -6f
        )

        private const val GRID_MIN_X = -280f
        private const val GRID_MIN_Z = -280f
        private const val GRID_CELL_SIZE = 64f
        private const val GRID_COLS = 10
        private const val GRID_ROWS = 5

        private val CITY_SPATIAL_BUCKETS: Array<FloatArray> = run {
            val collectors = Array(GRID_COLS * GRID_ROWS) { ArrayList<Float>(16) }
            fun insertBox(x1: Float, x2: Float, z1: Float, z2: Float) {
                val c0 = ((x1 - GRID_MIN_X) / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_COLS - 1)
                val c1 = ((x2 - GRID_MIN_X) / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_COLS - 1)
                val r0 = ((z1 - GRID_MIN_Z) / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_ROWS - 1)
                val r1 = ((z2 - GRID_MIN_Z) / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_ROWS - 1)
                for (r in r0..r1) {
                    for (c in c0..c1) {
                        val b = collectors[r * GRID_COLS + c]
                        b.add(x1); b.add(x2); b.add(z1); b.add(z2)
                    }
                }
            }
            var i = 0
            while (i < SOLID_CITY_BLOCKS.size) {
                insertBox(
                    SOLID_CITY_BLOCKS[i],
                    SOLID_CITY_BLOCKS[i + 1],
                    SOLID_CITY_BLOCKS[i + 2],
                    SOLID_CITY_BLOCKS[i + 3]
                )
                i += 4
            }
            for (ub in com.example.game.render3d.World3DMeshBuilder.DENSE_URBAN_BLOCKS) {
                insertBox(ub.x1 - 0.15f, ub.x2 + 0.15f, ub.z1 - 0.15f, ub.z2 + 0.15f)
            }
            Array(collectors.size) { idx -> collectors[idx].toFloatArray() }
        }

        fun hasCityBlockCollision(x: Float, z: Float): Boolean {
            val col = ((x - GRID_MIN_X) / GRID_CELL_SIZE).toInt()
            val row = ((z - GRID_MIN_Z) / GRID_CELL_SIZE).toInt()
            if (col !in 0 until GRID_COLS || row !in 0 until GRID_ROWS) return false
            val bucket = CITY_SPATIAL_BUCKETS[row * GRID_COLS + col]
            var i = 0
            val len = bucket.size
            while (i < len) {
                if (x >= bucket[i] &&
                    x <= bucket[i + 1] &&
                    z >= bucket[i + 2] &&
                    z <= bucket[i + 3]
                ) {
                    return true
                }
                i += 4
            }
            return false
        }

        fun computeShopRating(
            habitats: List<HabitatEntity>,
            creatures: List<CreatureEntity>
        ): Float {
            if (habitats.isEmpty()) return 3.0f
            var totalScore = 0f
            habitats.forEach { h ->
                val habScore = if (h.type.isAquatic) {
                    val toxicPenalty = ((h.ammonia * 22f) + (h.nitrite * 28f) + (h.algaeLevel * 0.45f)).coerceIn(0f, 60f)
                    val o2Bonus = (h.oxygen - 50f).coerceIn(-15f, 15f)
                    (85f + o2Bonus - toxicPenalty).coerceIn(15f, 100f)
                } else {
                    ((h.foodLevel * 0.30f) + (h.waterFreshness * 0.35f) + (h.cleanliness * 0.35f)).coerceIn(15f, 100f)
                }
                totalScore += habScore
            }
            val avgCare = totalScore / habitats.size
            val distinctSpecies = creatures.map { it.speciesId }.distinct().size
            val diversityBonus = (distinctSpecies * 0.08f).coerceAtMost(0.45f)
            val avgHealth = if (creatures.isNotEmpty()) {
                creatures.map { it.health }.average().toFloat() / 100f
            } else 0.8f
            val rawStars = 2.0f + (avgCare / 100f) * 2.15f + diversityBonus + avgHealth * 0.4f
            return ((rawStars * 10f).roundToInt() / 10f).coerceIn(1.0f, 5.0f)
        }

        fun canSpawnThief(
            shopOpen: Boolean,
            hasActiveThief: Boolean,
            cooldownSec: Float,
            dayCount: Int,
            gold: Int,
            creatureCount: Int
        ): Boolean {
            if (!shopOpen || hasActiveThief || cooldownSec > 0f) return false
            if (creatureCount < 2) return false
            return dayCount >= 2 || gold >= 380 || creatureCount >= 3
        }

        fun computeCashStealAmount(gold: Int): Int {
            if (gold < 180) return 0
            val fairCut = (gold * 0.20f).roundToInt().coerceIn(30, 110)
            return fairCut.coerceAtMost((gold - 90).coerceAtLeast(0))
        }

        fun shouldDispatchPolice(
            creativeMode: Boolean,
            taxDue: Int,
            taxOverdueDays: Int,
            hasActivePolice: Boolean,
            cooldownSec: Float
        ): Boolean {
            if (creativeMode || hasActivePolice || cooldownSec > 0f) return false
            return taxDue > 0 && taxOverdueDays >= 2
        }

        fun parseOwnedVehicles(csv: String): List<VehicleType> =
            csv.split(",")
                .mapNotNull { token -> runCatching { VehicleType.valueOf(token.trim()) }.getOrNull() }
                .filter { it != VehicleType.NONE }

        fun buildCityCargoContracts(
            day: Int,
            deliveriesDone: Int,
            cityId: String = "MERKEZ"
        ): List<CityCargoContract> {
            val cityMult = CityAndChainCatalog.cityById(cityId).cargoBonusMultiplier
            val baseScale = (1.0f + (day.coerceAtLeast(1) - 1) * 0.08f + deliveriesDone * 0.03f) * cityMult
            val scammerNames = listOf("Serkan K.", "Tolga B.", "Cemil Y.", "Hakan D.", "Murat S.", "Ferhat E.")
            val rawSpecs = listOf(
                Triple("cargo_nw_$deliveriesDone", "Kuzeybatı Lojistik Yem Teslimatı", "Kuzeybatı Pet Depo") to Triple("Kuzeybatı Çevre Yolu (-57, -21)", -57.0f to -21.2f, 95 to 28),
                Triple("cargo_airport_$deliveriesDone", "Havalimanı VIP Canlı Kargo Sandığı", "Havalimanı Kargo Terminali") to Triple("Batı Havalimanı (-96, -57)", -96.0f to -57.0f, 210 to 55),
                Triple("cargo_park_$deliveriesDone", "Merkez Göl Parkı Kuş Yemi İstasyonu", "Merkez Park Kuş Evi") to Triple("Merkez Göl Parkı (10, -40)", 10.0f to -40.0f, 128 to 34),
                Triple("cargo_villas_$deliveriesDone", "Kuzey Villalar Özel Akvaryum Seti", "Kuzey Villa Sitesi") to Triple("Kuzey Villa Mahallesi (14, -104)", 14.0f to -104.0f, 245 to 62),
                Triple("cargo_stadium_$deliveriesDone", "Metro Stadyumu Maskot Kuş Yemleri", "Metro Stadyum Yönetimi") to Triple("Metro Stadyumu (-150, -192)", -150.0f to -192.0f, 325 to 82),
                Triple("cargo_east_plaza_$deliveriesDone", "Doğu Gökdelen Meydanı VIP Kafes", "Skyline Holding") to Triple("Doğu Gökdelen Plaza (188, -34)", 188.0f to -34.0f, 310 to 78),
                Triple("cargo_hospital_$deliveriesDone", "Üniversite Hastanesi Terapi Akvaryumu", "Üniversite Tıp Merkezi") to Triple("Üniversite Hastanesi (-33, -162)", -33.0f to -162.0f, 285 to 72),
                Triple("cargo_marina_$deliveriesDone", "Doğu Sahil Yat Kulübü Mercan Tuzu", "Mavi Kıyı Marina") to Triple("Doğu Sahil Rıhtımı (260, 8)", 260.0f to 8.0f, 340 to 86),
                Triple("cargo_gal_$deliveriesDone", "Oto Galeri Özel Yedek Parça Kolisi", "Usta Kemal Servis") to Triple("Şehir Oto Galerisi (64, 7)", 64.0f to 7.4f, 108 to 30),
                Triple("cargo_west_villas_$deliveriesDone", "Batı Havalimanı Villaları Kuş Evi", "Batı Villa Sitesi") to Triple("Batı Villalar (-202, -82)", -202.0f to -82.0f, 295 to 74),
                Triple("cargo_north_ring_$deliveriesDone", "Kuzey Çevre Yolu Tropikal Sevkiyat", "Kuzey Kargo İstasyonu") to Triple("Kuzey Çevre Bulvarı (-33, -82)", -33.0f to -82.0f, 188 to 45),
                Triple("cargo_hub_$deliveriesDone", "Lojistik Merkezi Paletli Dal Darı", "Doğu Lojistik Hub") to Triple("Lojistik Merkezi (80, -55)", 80.0f to -55.0f, 195 to 48)
            )
            val masterPool = rawSpecs.mapIndexed { idx, (head, tail) ->
                val (id, title, recipient) = head
                val (zoneLabel, pos, rewardPair) = tail
                val (baseGold, xp) = rewardPair
                val seed = day * 131 + deliveriesDone * 47 + idx * 19 + cityId.hashCode().let { kotlin.math.abs(it) % 97 }
                val codeInt = 1000 + (seed * 73) % 8999
                val realCode = codeInt.toString()
                val orderNum = "#${2100 + (seed * 29) % 7800}"
                val spawnScam = (seed % 3 != 0) // ~67% orders test vigilance against scammers!
                val swappedChar = (((realCode[2] - '0') + 3) % 10).digitToChar()
                val wrongCode = "${realCode[0]}${realCode[1]}$swappedChar${realCode[3]}"
                val scamName = scammerNames[idx % scammerNames.size]
                val scamPitch = when (seed % 3) {
                    0 -> "Sipariş benim! Telefonum kapandı, acelem var kodu sormadan ver bahşiş bırakayım!"
                    1 -> "Evet $recipient adına ben geldim! Teslimat kodum $wrongCode — hadi hızlıca ver!"
                    else -> "Kardeşiyim ben, kodu $wrongCode olarak söylemişti sanki. Paket benim, uzatma!"
                }
                CityCargoContract(
                    id = id,
                    title = title,
                    recipientName = recipient,
                    targetZoneLabel = zoneLabel,
                    targetX = pos.first,
                    targetZ = pos.second,
                    baseRewardGold = (baseGold * baseScale).roundToInt(),
                    xpReward = xp,
                    distanceMeters = hypot(pos.first - 6.5f, pos.second - 2f).roundToInt().coerceAtLeast(45),
                    orderNumber = orderNum,
                    deliveryCode = realCode,
                    hasScammer = spawnScam,
                    scammerName = scamName,
                    scammerClaimCode = if (seed % 3 == 0) "KOD YOK" else wrongCode,
                    scammerPitch = scamPitch,
                    realCustomerPitch = "Merhaba, $recipient yetkilisiyim. Sipariş $orderNum teslimat kodum: $realCode.",
                    scammerOffsetX = if (idx % 2 == 0) 2.2f else -2.2f,
                    scammerOffsetZ = 0.7f,
                    realPersonIsFirst = (seed % 2 == 0)
                )
            }
            val startIdx = (deliveriesDone + day.coerceAtLeast(1) - 1) % masterPool.size
            return List(4) { i -> masterPool[(startIdx + i * 3) % masterPool.size] }
        }

        fun computeCargoContractPayout(baseRewardGold: Int, vehicle: VehicleType): Int =
            (baseRewardGold * vehicle.cargoBonus).roundToInt()

        fun computeClueAccuracy(
            target: EscapedThiefCase,
            coatGuess: String,
            accessoryGuess: String,
            directionGuess: String
        ): Int {
            var hits = 0
            if (coatGuess == target.coatColorLabel) hits++
            if (accessoryGuess == target.accessoryLabel) hits++
            if (directionGuess == target.fleeDirectionLabel) hits++
            return hits
        }

        fun computePoliceSearchSeconds(clueAccuracy: Int): Float = when (clueAccuracy.coerceIn(0, 3)) {
            3 -> 32f
            2 -> 42f
            1 -> 54f
            else -> 68f
        }

        fun computePoliceRecoveryGold(stolenGold: Int): Int =
            (stolenGold / 2).coerceAtLeast(0)

        fun stepPoliceCases4Hz(
            cases: List<EscapedThiefCase>,
            dtSec: Float
        ): Pair<List<EscapedThiefCase>, String?> {
            if (cases.isEmpty()) return cases to null
            var notice: String? = null
            val updated = cases.map { c ->
                if (!c.reportedToPolice || c.capturedByPolice || c.claimedReward) {
                    c
                } else {
                    val totalSec = computePoliceSearchSeconds(c.clueAccuracy)
                    val nextProg = (c.searchProgress + dtSec / totalSec).coerceIn(0f, 1f)
                    if (nextProg >= 1f) {
                        val half = computePoliceRecoveryGold(c.stolenGold)
                        notice = "MÜJDE! Polis '${c.thiefName}' hırsızını yakaladı! Karakoldan $half Altın (%50) al!"
                        c.copy(searchProgress = 1f, capturedByPolice = true)
                    } else {
                        c.copy(searchProgress = nextProg)
                    }
                }
            }
            return updated to notice
        }

        fun encodeCrates(crates: List<CargoCrateItem>): String =
            crates.joinToString(";;") { c ->
                listOf(
                    c.id,
                    c.label.replace("|", " ").replace(";", " "),
                    c.payloadKind.name,
                    c.deliveryCode,
                    c.kind.name,
                    c.speciesId,
                    c.morphOrVariantId,
                    c.targetHabitatId.toString(),
                    if (c.forSale) "1" else "0",
                    c.forcedSex?.name ?: "",
                    c.habitatType?.name ?: "",
                    c.targetZone.name,
                    c.worldX.toString(),
                    c.worldZ.toString(),
                    if (c.needsCourierCode) "1" else "0"
                ).joinToString("|")
            }

        fun decodeCrates(raw: String): List<CargoCrateItem> {
            if (raw.isBlank()) return emptyList()
            return raw.split(";;").mapNotNull { row ->
                val p = row.split("|")
                if (p.size < 15) return@mapNotNull null
                runCatching {
                    CargoCrateItem(
                        id = p[0],
                        label = p[1],
                        payloadKind = CratePayloadKind.valueOf(p[2]),
                        deliveryCode = p[3],
                        kind = CreatureKind.valueOf(p[4]),
                        speciesId = p[5],
                        morphOrVariantId = p[6],
                        targetHabitatId = p[7].toLongOrNull() ?: 0L,
                        forSale = p[8] == "1",
                        forcedSex = p[9].takeIf { it.isNotBlank() }?.let { Sex.valueOf(it) },
                        habitatType = p[10].takeIf { it.isNotBlank() }?.let { HabitatType.valueOf(it) },
                        targetZone = WorldZone.valueOf(p[11]),
                        worldX = p[12].toFloatOrNull() ?: 4.5f,
                        worldZ = p[13].toFloatOrNull() ?: -1.6f,
                        needsCourierCode = p[14] == "1"
                    )
                }.getOrNull()
            }
        }

        fun encodeEscapedCases(cases: List<EscapedThiefCase>): String =
            cases.joinToString(";;") { c ->
                listOf(
                    c.id,
                    c.thiefName.replace("|", " ").replace(";", " "),
                    c.stolenGold.toString(),
                    c.stolenCreatureName.replace("|", " ").replace(";", " "),
                    c.stolenCreatureKind.name,
                    c.stolenSpeciesId,
                    c.stolenMorphOrVariantId,
                    c.targetHabitatId.toString(),
                    c.coatColorLabel,
                    c.accessoryLabel,
                    c.fleeDirectionLabel,
                    if (c.reportedToPolice) "1" else "0",
                    c.clueAccuracy.toString(),
                    c.searchProgress.toString(),
                    if (c.capturedByPolice) "1" else "0",
                    if (c.claimedReward) "1" else "0"
                ).joinToString("|")
            }

        fun decodeEscapedCases(raw: String): List<EscapedThiefCase> {
            if (raw.isBlank()) return emptyList()
            return raw.split(";;").mapNotNull { row ->
                val p = row.split("|")
                if (p.size < 16) return@mapNotNull null
                runCatching {
                    EscapedThiefCase(
                        id = p[0],
                        thiefName = p[1],
                        stolenGold = p[2].toIntOrNull() ?: 0,
                        stolenCreatureName = p[3],
                        stolenCreatureKind = CreatureKind.valueOf(p[4]),
                        stolenSpeciesId = p[5],
                        stolenMorphOrVariantId = p[6],
                        targetHabitatId = p[7].toLongOrNull() ?: 0L,
                        coatColorLabel = p[8],
                        accessoryLabel = p[9],
                        fleeDirectionLabel = p[10],
                        reportedToPolice = p[11] == "1",
                        clueAccuracy = p[12].toIntOrNull() ?: 0,
                        searchProgress = p[13].toFloatOrNull() ?: 0f,
                        capturedByPolice = p[14] == "1",
                        claimedReward = p[15] == "1"
                    )
                }.getOrNull()
            }
        }

        private val TEA_GAZEBO_X = floatArrayOf(1f, 24f)
        private val TEA_GAZEBO_Z = floatArrayOf(11f, -1f)

        fun countUrgentCare(habitats: List<HabitatEntity>): Int {
            var count = 0
            for (h in habitats) {
                val urgent = if (h.type.isAquatic) {
                    h.ammonia > 0.35f || h.nitrite > 0.25f || h.algaeLevel > 60f || h.oxygen < 55f
                } else {
                    h.foodLevel < 30f || h.waterFreshness < 30f || h.cleanliness < 35f
                }
                if (urgent) count++
            }
            return count
        }

        fun countVetAlerts(creatures: List<CreatureEntity>): Int {
            var count = 0
            for (c in creatures) {
                if (c.disease != DiseaseType.NONE || c.unfedHours >= 20f || c.health < 85f) count++
            }
            return count
        }
    }
}
