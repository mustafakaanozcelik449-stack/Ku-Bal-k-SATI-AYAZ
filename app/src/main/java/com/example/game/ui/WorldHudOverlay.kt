package com.example.game.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phishing
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.HabitatEntity
import com.example.game.engine.ActivePanel
import com.example.game.engine.CrosshairHitKind
import com.example.game.engine.CrosshairTarget
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.ActiveTool
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.CityCargoContract
import com.example.game.model.CourierPhase
import com.example.game.model.SandboxCategory
import com.example.game.model.SpeciesCatalog
import com.example.game.model.ThiefProfile
import com.example.game.model.TurkeyClock
import com.example.game.model.VehicleType
import com.example.game.model.WorldZone
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private val HudGlassBg = Color(0xCC111C1A)
private val HudGlassPanelBg = Color(0xE613211E)
private val HudGlassBorder = Color(0x36FFFFFF)
private val COMPASS_CARDINALS = listOf(0f to "K", 90f to "D", 180f to "G", -90f to "B")
private val TOOL_DRAWER_ROWS = ActiveTool.entries.chunked(6)
private val BrushUrgent = Brush.linearGradient(listOf(AlertCrimson, Color(0xFF932B1D)))
private val BrushPolice = Brush.linearGradient(listOf(Color(0xFF1565C0), Color(0xFF0D2857)))
private val BrushCargo = Brush.linearGradient(listOf(HoneyAmber, SunlitTerracotta))
private val BrushVet = Brush.linearGradient(listOf(LeafEmerald, LagoonTeal))
private val BrushDefault = Brush.linearGradient(listOf(Color(0xFF1EA896), LagoonTeal))

@Composable
fun WorldHudOverlay(
    state: WorldUiState,
    vm: WorldViewModel,
    modifier: Modifier = Modifier
) {
    var selectedBuildCategory by remember { mutableStateOf(SandboxCategory.WATER) }
    var showZoneMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showToolDrawer by remember { mutableStateOf(false) }
    val readyQuestCount = remember(state.player.questsStateCsv) {
        vm.parseQuests(state.player.questsStateCsv).count { it.progress >= it.targetCount && !it.claimed }
    }
    val ownedVehicles = remember(state.player.ownedVehiclesCsv) {
        WorldViewModel.parseOwnedVehicles(state.player.ownedVehiclesCsv)
    }
    val policeActionCount = remember(state.escapedThiefCases) {
        state.escapedThiefCases.count { (!it.reportedToPolice || (it.capturedByPolice && !it.claimedReward)) && !it.claimedReward }
    }
    val hasCapturedPoliceReward = remember(state.escapedThiefCases) {
        state.escapedThiefCases.any { it.capturedByPolice && !it.claimedReward }
    }
    val capturedCaseGold = remember(state.escapedThiefCases) {
        state.escapedThiefCases.firstOrNull { it.capturedByPolice && !it.claimedReward }?.stolenGold
    }
    val onJoystickMove = remember(vm) { { x: Float, y: Float -> vm.setMoveJoystick(x, y) } }
    val onToggleShopOpen = remember(vm) { { vm.toggleShopOpen() } }
    val onToggleZoneMenu = remember { { showZoneMenu = !showZoneMenu; if (showZoneMenu) showMoreMenu = false } }
    val onToggleMoreMenu = remember { { showMoreMenu = !showMoreMenu; if (showMoreMenu) showZoneMenu = false } }
    val onCloseTopMenus = remember { { showMoreMenu = false; showZoneMenu = false } }
    val onCloseMoreMenu = remember { { showMoreMenu = false } }
    val onSelectZone = remember(vm) { { zone: WorldZone -> showZoneMenu = false; vm.jumpToZone(zone) } }
    val onSelectBuildCategory = remember { { cat: SandboxCategory -> selectedBuildCategory = cat } }
    val onToggleToolDrawer = remember { { showToolDrawer = !showToolDrawer } }
    val onCloseToolDrawer = remember { { showToolDrawer = false } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.displayCutout)
    ) {
        if (state.photoMode) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = HudGlassBg,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .border(1.dp, HudGlassBorder, RoundedCornerShape(20.dp))
                    .clickable { vm.togglePhotoMode() }
                    .minimumInteractiveComponentSize()
                    .testTag("exit_photo_mode_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = "Fotoğraf Modundan Çık", tint = LagoonTeal)
                    Spacer(Modifier.width(6.dp))
                    Text("HUD'u Göster", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
            return@Box
        }

        // ============================================================
        // 1. CENTER SIMULATOR RETICLE, TARGET PILL & 1-TAP CARE CHIPS
        // ============================================================
        val hit = state.crosshairTarget
        val targetHabitat = remember(hit.kind, hit.habitatId, state.habitats) {
            if (hit.kind == CrosshairHitKind.HABITAT && hit.habitatId != null) {
                state.habitats.firstOrNull { it.id == hit.habitatId }
            } else {
                null
            }
        }
        CenterReticleOverlay(
            hit = hit,
            targetHabitat = targetHabitat,
            vm = vm,
            modifier = Modifier.align(Alignment.Center)
        )

        // ============================================================
        // 2. CLEAN TOP SIMULATOR BAR (Stats + Zone Dropdown + Action Pills)
        // ============================================================
        val timeOfDay = state.player.timeOfDay
        val turkeyInfo = TurkeyClock.cachedSnapshot()
        val isNight = TurkeyClock.isNight(timeOfDay, turkeyInfo.sunriseHour, turkeyInfo.sunsetHour)
        val totalMinutes = (timeOfDay * 1440f).roundToInt().coerceIn(0, 1439)
        val tempC = state.liveWeather?.tempC?.roundToInt() ?: turkeyInfo.season.defaultTempC
        val currentCityName = CityAndChainCatalog.cityById(state.player.currentCityId).name

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopLeftTelemetryRow(
                    gold = state.player.gold,
                    creativeMode = state.player.creativeMode,
                    level = state.player.level,
                    reputation = state.player.reputation,
                    shopRating = state.shopRating,
                    dayCount = state.player.dayCount,
                    totalMinutes = totalMinutes,
                    isNight = isNight,
                    tempC = tempC,
                    seasonTitle = turkeyInfo.season.title,
                    cityName = currentCityName,
                    shopOpen = state.player.shopOpen,
                    activeZone = state.activeZone,
                    showZoneMenu = showZoneMenu,
                    onToggleShopOpen = onToggleShopOpen,
                    onToggleZoneMenu = onToggleZoneMenu
                )

                val codeWaiting = state.activeCourier?.phase == CourierPhase.WAITING_CODE || state.unboxedCrates.any { it.needsCourierCode }
                TopActionPillsRow(
                    codeWaiting = codeWaiting,
                    unboxedCratesCount = state.unboxedCrates.size,
                    policeActionCount = policeActionCount,
                    activeZone = state.activeZone,
                    hasOwnedVehicles = ownedVehicles.isNotEmpty(),
                    hasActiveCargo = state.activeCargoContract != null,
                    vetAlertCount = state.vetAlertCount,
                    hasActiveCustomer = state.activeCustomer != null,
                    urgentCareCount = state.urgentCareCount,
                    pendingCrateRewards = state.pendingCrateRewards,
                    hasTaxBadge = state.player.taxOverdueDays >= 1 || state.player.policeFineDue > 0,
                    showMoreMenu = showMoreMenu,
                    readyQuestCount = readyQuestCount,
                    onCloseMenus = onCloseTopMenus,
                    onToggleMoreMenu = onToggleMoreMenu,
                    vm = vm
                )
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val activeContract = state.activeCargoContract
                CompassStrip(
                    yawDeg = state.yawDeg,
                    playerX = state.playerX,
                    playerZ = state.playerZ,
                    hasCustomer = state.activeCustomer != null,
                    hasCrate = state.pendingCrateRewards > 0 || state.unboxedCrates.isNotEmpty(),
                    thiefX = state.activeThief?.worldX,
                    thiefZ = state.activeThief?.worldZ,
                    cargoX = activeContract?.targetX,
                    cargoZ = activeContract?.targetZ,
                    waypointX = state.mapWaypointX,
                    waypointZ = state.mapWaypointZ,
                    policeStationAlert = hasCapturedPoliceReward
                )
            }

            Box(modifier = Modifier.padding(start = 124.dp)) {
                ZoneMenuDrawer(
                    visible = showZoneMenu,
                    activeZone = state.activeZone,
                    onSelectZone = onSelectZone
                )
            }

            MoreMenuDrawer(
                visible = showMoreMenu,
                activeShipmentsCount = state.activeShipments.size,
                wantedLevel = state.player.wantedLevel,
                policeActionCount = policeActionCount,
                vetAlertCount = state.vetAlertCount,
                readyQuestCount = readyQuestCount,
                creativeMode = state.player.creativeMode,
                soundEnabled = state.player.soundEnabled,
                onCloseMenu = onCloseMoreMenu,
                vm = vm
            )

            val activeRace = state.activeRace
            val activeCargo = state.activeCargoContract
            val cargoRemDistMeters = activeCargo?.let {
                hypot(it.targetX - state.playerX, it.targetZ - state.playerZ).roundToInt()
            }
            val activeCour = state.activeCourier
            val courierWaitingName = if (activeCour != null && activeCour.phase == CourierPhase.WAITING_CODE) activeCour.courierName else null
            val courierExpectedCode = if (activeCour != null && activeCour.phase == CourierPhase.WAITING_CODE) activeCour.expectedCode else ""
            val activePol = state.activePolice
            val overdueTaxTotal = state.player.taxDue + state.player.policeFineDue

            ActiveBannersRow(
                incomingOrderAlert = state.incomingOrderAlert,
                activeRaceTitle = activeRace?.title,
                activeRaceWaypoint = activeRace?.currentWaypointIndex ?: 0,
                activeRaceTotalWaypoints = activeRace?.totalWaypoints ?: 0,
                activeRaceTimeLeftSec = activeRace?.timeLeftSec?.roundToInt() ?: 0,
                wantedLevel = state.player.wantedLevel,
                activeShipmentsCount = state.activeShipments.size,
                activeCargoContract = activeCargo,
                cargoRemDistMeters = cargoRemDistMeters ?: 0,
                courierWaitingName = courierWaitingName,
                courierExpectedCode = courierExpectedCode,
                capturedCaseGold = capturedCaseGold,
                policeOfficerName = activePol?.officerName,
                policeTotalFine = if (activePol != null) state.player.taxDue + state.player.policeFineDue + activePol.fineAmount else 0,
                overdueTaxTotal = overdueTaxTotal,
                taxOverdueDays = state.player.taxOverdueDays,
                showTaxWarning = activePol == null && overdueTaxTotal > 0 && (state.player.taxOverdueDays >= 1 || state.player.policeFineDue > 0),
                activeThief = state.activeThief,
                ambientParrotText = state.ambientParrotSpeech?.second,
                toastMessage = state.toastMessage,
                vm = vm
            )
        }

        // Compact Expandable Top-Left Minimap (Tap to open Full Interactive Sea & City Map)
        CompactMinimapCard(
            state = state,
            onClick = { vm.openPanel(ActivePanel.WORLD_MAP) },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 56.dp, start = 12.dp)
        )

        // ============================================================
        // 3. CLEAN BOTTOM CONTROLS (Walking Joystick OR Vehicle Driving HUD)
        // ============================================================
        val activeVehicle = state.player.activeVehicle
        val isMounted = activeVehicle != VehicleType.NONE
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            if (isMounted) {
                VehicleDrivingLeftCluster(
                    vehicle = activeVehicle,
                    vm = vm
                )
                VehicleDrivingRightCluster(
                    vehicle = activeVehicle,
                    speedMps = state.vehicleSpeedMps,
                    altitudeMeters = state.playerFloorY.roundToInt(),
                    cockpitView = state.vehicleCockpitView,
                    hit = hit,
                    vm = vm
                )
            } else {
                BottomLeftThumbCluster(
                    isSprinting = state.isSprinting,
                    hasVehicleAccess = ownedVehicles.isNotEmpty() || state.player.creativeMode,
                    isMounted = false,
                    isAircraftOrParkedAircraft = state.player.parkedVehicleType.isAircraft,
                    isWatercraftParked = state.player.parkedVehicleType.isWatercraft && !state.player.parkedVehicleType.isAircraft,
                    isActiveAircraft = false,
                    onMove = onJoystickMove,
                    vm = vm
                )

                BottomRightThumbCluster(
                    activeTool = state.activeTool,
                    selectedBuildItemId = state.selectedBuildItemId,
                    creativeMode = state.player.creativeMode,
                    selectedBuildCategory = selectedBuildCategory,
                    onSelectBuildCategory = onSelectBuildCategory,
                    showToolDrawer = showToolDrawer,
                    onToggleToolDrawer = onToggleToolDrawer,
                    onCloseToolDrawer = onCloseToolDrawer,
                    hit = hit,
                    hasActiveThief = state.activeThief != null,
                    shopOpen = state.player.shopOpen,
                    vm = vm
                )
            }
        }
    }
}

@Composable
private fun CenterReticleOverlay(
    hit: CrosshairTarget,
    targetHabitat: HabitatEntity?,
    vm: WorldViewModel,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        val reticleColor = when (hit.kind) {
            CrosshairHitKind.THIEF -> AlertCrimson
            CrosshairHitKind.POLICE -> Color(0xFF42A5F5)
            CrosshairHitKind.NONE -> Color.White.copy(alpha = 0.78f)
            else -> HoneyAmber
        }
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(if (hit.kind != CrosshairHitKind.NONE) 13.dp else 7.dp)
                .border(1.8.dp, reticleColor, CircleShape)
                .background(reticleColor.copy(alpha = 0.30f), CircleShape)
        )
        if (hit.kind != CrosshairHitKind.NONE && hit.label.isNotBlank()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 54.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = when (hit.kind) {
                        CrosshairHitKind.THIEF -> AlertCrimson.copy(alpha = 0.94f)
                        CrosshairHitKind.POLICE -> Color(0xEE102E63)
                        else -> HudGlassBg
                    },
                    modifier = Modifier
                        .widthIn(max = 310.dp)
                        .border(
                            1.dp,
                            if (hit.kind == CrosshairHitKind.THIEF || hit.kind == CrosshairHitKind.POLICE) Color.White else reticleColor.copy(alpha = 0.6f),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { vm.triggerCrosshairAction() }
                        .testTag("crosshair_target_pill")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = hit.label,
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hit.subtitle.isNotBlank()) {
                            Text(
                                text = hit.subtitle,
                                color = Color.White.copy(alpha = 0.86f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (hit.kind == CrosshairHitKind.HABITAT && targetHabitat != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContextChip(
                            icon = Icons.Rounded.Visibility,
                            label = "İncele",
                            tint = LagoonTeal
                        ) {
                            vm.selectTool(ActiveTool.INTERACT)
                            vm.applyToolOnHabitat(targetHabitat)
                        }
                        ContextChip(
                            icon = Icons.Rounded.Restaurant,
                            label = "Yemle",
                            tint = HoneyAmber
                        ) {
                            if (targetHabitat.type.isAquatic) vm.feedFishInTank(targetHabitat.id)
                            else vm.feedBirdsInHabitat(targetHabitat.id, useMillet = false)
                        }
                        ContextChip(
                            icon = Icons.Rounded.CleaningServices,
                            label = if (targetHabitat.type.isAquatic) "Dip Çek" else "Temizle",
                            tint = LeafEmerald
                        ) {
                            if (targetHabitat.type.isAquatic) vm.siphonWaterChange(targetHabitat.id)
                            else vm.cleanCage(targetHabitat.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopLeftTelemetryRow(
    gold: Int,
    creativeMode: Boolean,
    level: Int,
    reputation: Int,
    shopRating: Float,
    dayCount: Int,
    totalMinutes: Int,
    isNight: Boolean,
    tempC: Int?,
    seasonTitle: String,
    cityName: String,
    shopOpen: Boolean,
    activeZone: WorldZone,
    showZoneMenu: Boolean,
    onToggleShopOpen: () -> Unit,
    onToggleZoneMenu: () -> Unit
) {
    val ratingText = remember(shopRating) { String.format("★%.1f", shopRating) }
    val clockStr = remember(dayCount, totalMinutes, tempC, seasonTitle, cityName) {
        val tempSuffix = if (tempC != null) " • ${tempC}°C" else ""
        String.format("G%d • TR %02d:%02d (%s)%s • %s", dayCount, (totalMinutes / 60) % 24, totalMinutes % 60, seasonTitle, tempSuffix, cityName)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HudGlassBg,
            modifier = Modifier.border(1.dp, HudGlassBorder, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HudStatPill(Icons.Rounded.MonetizationOn, HoneyAmber, if (creativeMode) "∞" else "$gold")
                HudStatPill(Icons.Rounded.Star, SunlitTerracotta, "Sv.$level")
                HudStatPill(Icons.Rounded.Favorite, LeafEmerald, "$reputation")
                HudStatPill(Icons.Rounded.Storefront, Color(0xFFFFD54F), ratingText)
                HudStatPill(
                    icon = if (isNight) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
                    tint = if (isNight) Color(0xFF90CAF9) else HoneyAmber,
                    text = clockStr
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (shopOpen) LeafEmerald else AlertCrimson,
            modifier = Modifier
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleShopOpen)
                .minimumInteractiveComponentSize()
                .testTag("shop_open_toggle")
        ) {
            Text(
                text = if (shopOpen) "AÇIK" else "KAPALI",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (showZoneMenu) LagoonTeal else HudGlassBg,
            modifier = Modifier
                .border(1.dp, HudGlassBorder, RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleZoneMenu)
                .minimumInteractiveComponentSize()
                .testTag("zone_dropdown_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.Place, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(16.dp))
                Text(
                    text = activeZone.title,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Icon(Icons.Rounded.ExpandMore, contentDescription = "Bölge Seç", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun TopActionPillsRow(
    codeWaiting: Boolean,
    unboxedCratesCount: Int,
    policeActionCount: Int,
    activeZone: WorldZone,
    hasOwnedVehicles: Boolean,
    hasActiveCargo: Boolean,
    vetAlertCount: Int,
    hasActiveCustomer: Boolean,
    urgentCareCount: Int,
    pendingCrateRewards: Int,
    hasTaxBadge: Boolean,
    showMoreMenu: Boolean,
    readyQuestCount: Int,
    onCloseMenus: () -> Unit,
    onToggleMoreMenu: () -> Unit,
    vm: WorldViewModel
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (codeWaiting || unboxedCratesCount > 0) {
            TopActionPill(
                icon = Icons.Rounded.Inventory2,
                label = if (codeWaiting) "Kargo Kodu" else "Kutular",
                tint = SunlitTerracotta,
                highlighted = codeWaiting,
                badgeCount = unboxedCratesCount,
                tag = "courier_top_btn"
            ) {
                onCloseMenus()
                vm.openPanel(ActivePanel.COURIER_CODE)
            }
        }
        if (policeActionCount > 0 || activeZone == WorldZone.POLICE_STATION) {
            TopActionPill(
                icon = Icons.Rounded.LocalPolice,
                label = "Karakol",
                tint = Color(0xFF64B5F6),
                highlighted = policeActionCount > 0,
                badgeCount = policeActionCount,
                tag = "police_station_btn"
            ) {
                onCloseMenus()
                vm.openPanel(ActivePanel.POLICE_STATION)
            }
        }
        if (hasOwnedVehicles || hasActiveCargo || activeZone == WorldZone.CITY_CENTER) {
            TopActionPill(
                icon = Icons.Rounded.LocalShipping,
                label = "Araç/Kargo",
                tint = HoneyAmber,
                highlighted = hasActiveCargo,
                tag = "vehicle_cargo_btn"
            ) {
                onCloseMenus()
                vm.openPanel(ActivePanel.VEHICLE_CARGO)
            }
        }
        if (vetAlertCount > 0 || activeZone == WorldZone.VET_CLINIC) {
            TopActionPill(
                icon = Icons.Rounded.LocalHospital,
                label = "Veteriner",
                tint = LeafEmerald,
                highlighted = vetAlertCount > 0,
                badgeCount = vetAlertCount,
                tag = "vet_clinic_btn"
            ) {
                onCloseMenus()
                vm.openPanel(ActivePanel.VET_CLINIC)
            }
        }
        if (hasActiveCustomer) {
            TopActionPill(
                icon = Icons.Rounded.Face,
                label = "Müşteri",
                tint = SunlitTerracotta,
                highlighted = true,
                tag = "customer_haggle_btn"
            ) {
                onCloseMenus()
                vm.openPanel(ActivePanel.HAGGLE_COUNTER)
            }
        }
        TopActionPill(
            icon = Icons.Rounded.ShoppingBag,
            label = "Toptancı",
            tint = Color(0xFF47C5CA),
            tag = "catalog_btn"
        ) {
            onCloseMenus()
            vm.openPanel(ActivePanel.SHOP_CATALOG)
        }
        val taxBadge = if (hasTaxBadge) 1 else 0
        TopActionPill(
            icon = Icons.Rounded.Storefront,
            label = "Dükkan",
            tint = HoneyAmber,
            highlighted = urgentCareCount > 0 || pendingCrateRewards > 0 || taxBadge > 0,
            badgeCount = urgentCareCount + pendingCrateRewards + taxBadge,
            tag = "shop_mgr_btn"
        ) {
            onCloseMenus()
            vm.openPanel(ActivePanel.STAFF_UPGRADES)
        }
        TopActionPill(
            icon = Icons.Rounded.Biotech,
            label = "Üretim",
            tint = LeafEmerald,
            tag = "genetics_btn"
        ) {
            onCloseMenus()
            vm.openPanel(ActivePanel.GENETICS_LAB)
        }
        TopActionPill(
            icon = Icons.Rounded.Menu,
            label = "Menü",
            tint = Color.White,
            highlighted = showMoreMenu || readyQuestCount > 0,
            badgeCount = readyQuestCount,
            tag = "hud_more_menu_btn",
            onClick = onToggleMoreMenu
        )
    }
}

@Composable
private fun ZoneMenuDrawer(
    visible: Boolean,
    activeZone: WorldZone,
    onSelectZone: (WorldZone) -> Unit
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HudGlassPanelBg,
            modifier = Modifier.border(1.dp, HudGlassBorder, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorldZone.entries.forEach { zone ->
                    val selected = activeZone == zone
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) LagoonTeal else Color(0x22FFFFFF),
                        modifier = Modifier
                            .border(1.dp, if (selected) HoneyAmber else HudGlassBorder, RoundedCornerShape(12.dp))
                            .clickable { onSelectZone(zone) }
                            .minimumInteractiveComponentSize()
                            .testTag("zone_${zone.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Place, contentDescription = null, tint = if (selected) HoneyAmber else Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                            Text(
                                text = zone.title,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreMenuDrawer(
    visible: Boolean,
    activeShipmentsCount: Int,
    wantedLevel: Int,
    policeActionCount: Int,
    vetAlertCount: Int,
    readyQuestCount: Int,
    creativeMode: Boolean,
    soundEnabled: Boolean,
    onCloseMenu: () -> Unit,
    vm: WorldViewModel
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HudGlassPanelBg,
                modifier = Modifier.border(1.dp, HudGlassBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MenuDrawerChip(Icons.Rounded.Map, "Harita & Deniz", Color(0xFF00E5FF), tag = "menu_world_map_btn") {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.WORLD_MAP)
                    }
                    MenuDrawerChip(Icons.Rounded.Storefront, "Zincir Market", HoneyAmber, tag = "menu_chain_market_btn") {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.STAFF_UPGRADES)
                    }
                    MenuDrawerChip(Icons.Rounded.LocalShipping, "Galeri & Filo", HoneyAmber, tag = "menu_vehicle_btn") {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.VEHICLE_CARGO)
                    }
                    MenuDrawerChip(
                        icon = Icons.Rounded.Public,
                        label = "Dış Ticaret",
                        tint = Color(0xFF4DD0E1),
                        highlighted = activeShipmentsCount > 0,
                        badgeCount = activeShipmentsCount,
                        tag = "menu_global_trade_btn"
                    ) {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.GLOBAL_TRADE)
                    }
                    MenuDrawerChip(
                        icon = Icons.Rounded.Security,
                        label = "Soygun & Yarış",
                        tint = AlertCrimson,
                        highlighted = wantedLevel > 0,
                        badgeCount = wantedLevel,
                        tag = "menu_heist_btn"
                    ) {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.HEIST_ACTIVITIES)
                    }
                    MenuDrawerChip(
                        icon = Icons.Rounded.LocalPolice,
                        label = "Karakol",
                        tint = Color(0xFF64B5F6),
                        highlighted = policeActionCount > 0,
                        badgeCount = policeActionCount,
                        tag = "menu_police_station_btn"
                    ) {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.POLICE_STATION)
                    }
                    MenuDrawerChip(
                        icon = Icons.Rounded.LocalHospital,
                        label = "Veteriner",
                        tint = LeafEmerald,
                        highlighted = vetAlertCount > 0,
                        badgeCount = vetAlertCount,
                        tag = "menu_vet_btn"
                    ) {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.VET_CLINIC)
                    }
                    MenuDrawerChip(Icons.Rounded.RecordVoiceOver, "Papağan", SunlitTerracotta, tag = "parrot_btn") {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.PARROT_STUDIO)
                    }
                    MenuDrawerChip(Icons.Rounded.Games, "Oyunlar", HoneyAmber, tag = "minigames_btn") {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.MINI_GAMES)
                    }
                    MenuDrawerChip(Icons.Rounded.CollectionsBookmark, "Albüm", Color(0xFF80DEEA), tag = "album_btn") {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.ALBUM_ACHIEVEMENTS)
                    }
                    MenuDrawerChip(
                        icon = Icons.Rounded.TaskAlt,
                        label = "Görev",
                        tint = LeafEmerald,
                        highlighted = readyQuestCount > 0,
                        badgeCount = readyQuestCount,
                        tag = "quests_btn"
                    ) {
                        onCloseMenu()
                        vm.openPanel(ActivePanel.QUESTS_CALENDAR)
                    }
                    MenuDrawerChip(
                        icon = Icons.Rounded.AutoAwesome,
                        label = if (creativeMode) "Yaratıcı: Açık" else "Yaratıcı",
                        tint = if (creativeMode) HoneyAmber else Color.White.copy(alpha = 0.75f),
                        highlighted = creativeMode,
                        tag = "creative_mode_toggle"
                    ) { vm.toggleCreativeMode() }
                    MenuDrawerChip(
                        icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        label = if (soundEnabled) "Ses Açık" else "Sessiz",
                        tint = Color.White,
                        tag = "sound_toggle_btn"
                    ) { vm.toggleSound() }
                    MenuDrawerChip(
                        icon = Icons.Rounded.CameraAlt,
                        label = "Fotoğraf",
                        tint = LagoonTeal,
                        tag = "photo_mode_btn"
                    ) {
                        onCloseMenu()
                        vm.togglePhotoMode()
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveBannersRow(
    incomingOrderAlert: CityCargoContract?,
    activeRaceTitle: String?,
    activeRaceWaypoint: Int,
    activeRaceTotalWaypoints: Int,
    activeRaceTimeLeftSec: Int,
    wantedLevel: Int,
    activeShipmentsCount: Int,
    activeCargoContract: CityCargoContract?,
    cargoRemDistMeters: Int,
    courierWaitingName: String?,
    courierExpectedCode: String,
    capturedCaseGold: Int?,
    policeOfficerName: String?,
    policeTotalFine: Int,
    overdueTaxTotal: Int,
    taxOverdueDays: Int,
    showTaxWarning: Boolean,
    activeThief: ThiefProfile?,
    ambientParrotText: String?,
    toastMessage: String?,
    vm: WorldViewModel
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 124.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        AnimatedVisibility(visible = incomingOrderAlert != null) {
            if (incomingOrderAlert != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xEE183C52),
                    modifier = Modifier
                        .border(1.5.dp, Color(0xFF00E5FF), RoundedCornerShape(14.dp))
                        .testTag("incoming_order_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Yeni Sipariş ${incomingOrderAlert.orderNumber}: ${incomingOrderAlert.recipientName} (+${incomingOrderAlert.baseRewardGold} Altın)",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LeafEmerald,
                            modifier = Modifier
                                .clickable { vm.acceptIncomingOrder() }
                                .testTag("accept_incoming_order_btn")
                        ) {
                            Text(
                                text = "Kabul Et",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0x44FFFFFF),
                            modifier = Modifier
                                .clickable { vm.dismissIncomingOrder() }
                                .testTag("dismiss_incoming_order_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Reddet", tint = Color.White, modifier = Modifier.padding(4.dp).size(14.dp))
                        }
                    }
                }
            }
        }
        AnimatedVisibility(visible = activeRaceTitle != null) {
            if (activeRaceTitle != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xEE004D61),
                    modifier = Modifier
                        .border(1.5.dp, Color(0xFF00E5FF), RoundedCornerShape(14.dp))
                        .clickable { vm.cancelRace() }
                        .testTag("active_race_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(16.dp))
                        Text(
                            text = "$activeRaceTitle • Kapı ${activeRaceWaypoint + 1}/$activeRaceTotalWaypoints • ${activeRaceTimeLeftSec}sn (İptal)",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = wantedLevel > 0) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AlertCrimson,
                modifier = Modifier
                    .border(1.dp, HoneyAmber, RoundedCornerShape(14.dp))
                    .clickable { vm.openPanel(ActivePanel.HEIST_ACTIVITIES) }
                    .testTag("wanted_stars_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(16.dp))
                    Text(
                        text = "ARANMA: ${wantedLevel}⭐ (Kefalet/Soygun)",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        AnimatedVisibility(visible = activeShipmentsCount > 0) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xDE0E345A),
                modifier = Modifier
                    .border(1.dp, Color(0xFF4DD0E1), RoundedCornerShape(14.dp))
                    .clickable { vm.openPanel(ActivePanel.GLOBAL_TRADE) }
                    .testTag("active_shipments_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF4DD0E1), modifier = Modifier.size(16.dp))
                    Text(
                        text = "$activeShipmentsCount Uluslararası Sevkiyat Yolda",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        AnimatedVisibility(visible = activeCargoContract != null) {
            if (activeCargoContract != null) {
                val atDropoff = cargoRemDistMeters <= 9
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (atDropoff) Color(0xEE146B48) else Color(0xDE165947),
                    modifier = Modifier
                        .border(if (atDropoff) 1.5.dp else 1.dp, if (atDropoff) LeafEmerald else HoneyAmber.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                        .clickable {
                            if (atDropoff) vm.openDeliveryVerify()
                            else vm.openPanel(ActivePanel.WORLD_MAP)
                        }
                        .testTag("active_cargo_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            if (atDropoff) Icons.Rounded.VerifiedUser else Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            tint = HoneyAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (atDropoff) {
                                "${activeCargoContract.orderNumber} • Kod: ${activeCargoContract.deliveryCode} — Doğrula & Teslim Et!"
                            } else {
                                "${activeCargoContract.orderNumber} • Kod: ${activeCargoContract.deliveryCode} • ${activeCargoContract.recipientName} (${cargoRemDistMeters}m)"
                            },
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = courierWaitingName != null) {
            if (courierWaitingName != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xEE8A4600),
                    modifier = Modifier
                        .border(1.dp, HoneyAmber, RoundedCornerShape(14.dp))
                        .clickable { vm.openPanel(ActivePanel.COURIER_CODE) }
                        .testTag("courier_code_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text(
                            text = "$courierWaitingName Kargo Kodu istiyor (SMS: $courierExpectedCode) — Dokun!",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = capturedCaseGold != null) {
            if (capturedCaseGold != null) {
                val halfRefund = WorldViewModel.computePoliceRecoveryGold(capturedCaseGold)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xEE134B70),
                    modifier = Modifier
                        .border(1.dp, LeafEmerald, RoundedCornerShape(14.dp))
                        .clickable { vm.openPanel(ActivePanel.POLICE_STATION) }
                        .testTag("police_recovery_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.LocalPolice, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                        Text(
                            text = "Polis Hırsızı Yakaladı! Karakoldan +$halfRefund Altın (%50) Al!",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = policeOfficerName != null) {
            if (policeOfficerName != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xEE10306B),
                    modifier = Modifier
                        .border(1.5.dp, Color(0xFFFF5252), RoundedCornerShape(14.dp))
                        .clickable { vm.openPanel(ActivePanel.POLICE_ENCOUNTER) }
                        .testTag("police_alert_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.LocalPolice, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                        Text(
                            text = "POLİS ($policeOfficerName): Vergi + Ceza $policeTotalFine Altın! Öde veya Tutanak için dokun!",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = showTaxWarning) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (taxOverdueDays >= 2) AlertCrimson else Color(0xDE8A5A00),
                modifier = Modifier
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .clickable { vm.openPanel(ActivePanel.STAFF_UPGRADES) }
                    .testTag("tax_warning_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Vergi/Ceza: $overdueTaxTotal Altın (${taxOverdueDays}g gecikme) — Öde",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        AnimatedVisibility(visible = activeThief != null) {
            if (activeThief != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AlertCrimson,
                    modifier = Modifier
                        .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .clickable { vm.catchActiveThief() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        val thiefBanner = when {
                            activeThief.stolenCreatureName.isNotBlank() ->
                                "HIRSIZ: ${activeThief.name} '${activeThief.stolenCreatureName}' ile kaçıyor! YAKALA!"
                            activeThief.stolenGold > 0 ->
                                "HIRSIZ: ${activeThief.name} ${activeThief.stolenGold} Altın çaldı! YAKALA!"
                            activeThief.isPetThief ->
                                "HIRSIZ: ${activeThief.name} → ${activeThief.targetLabel} hedefine gidiyor! YAKALA!"
                            else ->
                                "HIRSIZ: ${activeThief.name} kasaya sızıyor! Yanına koşup YAKALA!"
                        }
                        Text(thiefBanner, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        AnimatedVisibility(visible = ambientParrotText != null) {
            if (ambientParrotText != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HudGlassBg,
                    modifier = Modifier.border(1.dp, SunlitTerracotta.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = SunlitTerracotta, modifier = Modifier.size(15.dp))
                        Text(ambientParrotText, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        AnimatedVisibility(visible = toastMessage != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xDE105960),
                modifier = Modifier
                    .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(14.dp))
                    .clickable { vm.clearToast() }
            ) {
                Text(
                    text = toastMessage.orEmpty(),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BottomLeftThumbCluster(
    isSprinting: Boolean,
    hasVehicleAccess: Boolean,
    isMounted: Boolean,
    isAircraftOrParkedAircraft: Boolean,
    isWatercraftParked: Boolean,
    isActiveAircraft: Boolean,
    onMove: (Float, Float) -> Unit,
    vm: WorldViewModel
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        VirtualWalkJoystick(onMove = onMove)
        Surface(
            shape = CircleShape,
            color = if (isSprinting) HoneyAmber else HudGlassBg,
            modifier = Modifier
                .size(48.dp)
                .border(1.5.dp, if (isSprinting) Color.White else HudGlassBorder, CircleShape)
                .clickable { vm.toggleSprint() }
                .testTag("sprint_toggle_btn")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.DirectionsRun,
                    contentDescription = "Koş",
                    tint = if (isSprinting) Color(0xFF1A1E1C) else Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    "Koş",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSprinting) Color(0xFF1A1E1C) else Color.White
                )
            }
        }

        if (hasVehicleAccess) {
            Surface(
                shape = CircleShape,
                color = if (isMounted) LagoonTeal else HudGlassBg,
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, if (isMounted) HoneyAmber else HudGlassBorder, CircleShape)
                    .clickable { vm.toggleMountVehicle() }
                    .testTag("vehicle_mount_toggle_btn")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        when {
                            isAircraftOrParkedAircraft -> Icons.Rounded.Flight
                            isWatercraftParked -> Icons.Rounded.DirectionsBoat
                            else -> Icons.Rounded.TwoWheeler
                        },
                        contentDescription = if (isMounted) "Araçtan İn" else "Araca Bin",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        if (isMounted) "İn" else "Sür",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        if (isActiveAircraft) {
            Surface(
                shape = CircleShape,
                color = HudGlassBg,
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, Color(0xFF00E5FF), CircleShape)
                    .clickable { vm.adjustFlightAltitude(1.5f) }
                    .testTag("aircraft_climb_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Yüksel", tint = Color(0xFF00E5FF), modifier = Modifier.size(19.dp))
                    Text("Yüksel", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Surface(
                shape = CircleShape,
                color = HudGlassBg,
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, HoneyAmber, CircleShape)
                    .clickable { vm.adjustFlightAltitude(-1.5f) }
                    .testTag("aircraft_descend_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Alçal", tint = HoneyAmber, modifier = Modifier.size(19.dp))
                    Text("Alçal", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun BottomRightThumbCluster(
    activeTool: ActiveTool,
    selectedBuildItemId: String,
    creativeMode: Boolean,
    selectedBuildCategory: SandboxCategory,
    onSelectBuildCategory: (SandboxCategory) -> Unit,
    showToolDrawer: Boolean,
    onToggleToolDrawer: () -> Unit,
    onCloseToolDrawer: () -> Unit,
    hit: CrosshairTarget,
    hasActiveThief: Boolean,
    shopOpen: Boolean,
    vm: WorldViewModel
) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = activeTool == ActiveTool.BUILD_MODE,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val categoryItems = remember(selectedBuildCategory) {
                SpeciesCatalog.sandboxItems.filter { it.category == selectedBuildCategory }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HudGlassPanelBg,
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .border(1.dp, HudGlassBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SandboxCategory.entries.forEach { cat ->
                                val sel = selectedBuildCategory == cat
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel) LagoonTeal else Color(0x33FFFFFF),
                                    modifier = Modifier.clickable { onSelectBuildCategory(cat) }
                                ) {
                                    Text(cat.title, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(0x33FFFFFF),
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(26.dp)
                                .clickable { vm.selectTool(ActiveTool.INTERACT) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, contentDescription = "İnşayı Kapat", tint = Color.White, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categoryItems.forEach { item ->
                            val selected = selectedBuildItemId == item.id
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) LagoonTeal.copy(alpha = 0.35f) else Color(0x22FFFFFF),
                                modifier = Modifier
                                    .border(if (selected) 1.5.dp else 1.dp, if (selected) HoneyAmber else HudGlassBorder, RoundedCornerShape(10.dp))
                                    .clickable { vm.selectBuildItem(item.id) }
                                    .testTag("build_item_${item.id}")
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(item.primaryColor))
                                    Text("${item.name} (${if (creativeMode) "∞" else item.price})", color = Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showToolDrawer,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = HudGlassPanelBg,
                modifier = Modifier
                    .widthIn(max = 390.dp)
                    .border(1.dp, HudGlassBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Araç Seç",
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0x29FFFFFF))
                                .clickable(onClick = onCloseToolDrawer)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                    TOOL_DRAWER_ROWS.forEach { rowTools ->
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            rowTools.forEach { tool ->
                                val active = activeTool == tool
                                Box(
                                    modifier = Modifier
                                        .width(58.dp)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (active) LagoonTeal else Color(0x22FFFFFF))
                                        .border(if (active) 1.5.dp else 1.dp, if (active) HoneyAmber else HudGlassBorder, RoundedCornerShape(11.dp))
                                        .clickable {
                                            vm.selectTool(tool)
                                            onCloseToolDrawer()
                                        }
                                        .testTag("tool_${tool.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            toolIcon(tool),
                                            contentDescription = tool.title,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.height(1.dp))
                                        Text(
                                            text = toolShortLabel(tool),
                                            color = Color.White.copy(alpha = if (active) 1f else 0.85f),
                                            fontSize = 9.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Clip
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (showToolDrawer || activeTool != ActiveTool.INTERACT) LagoonTeal.copy(alpha = 0.88f) else HudGlassBg,
                modifier = Modifier
                    .border(
                        1.5.dp,
                        if (showToolDrawer) HoneyAmber else HudGlassBorder,
                        RoundedCornerShape(16.dp)
                    )
                    .clickable(onClick = onToggleToolDrawer)
                    .minimumInteractiveComponentSize()
                    .testTag("tool_drawer_toggle_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        toolIcon(activeTool),
                        contentDescription = activeTool.title,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = toolShortLabel(activeTool),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Icon(
                        Icons.Rounded.ExpandMore,
                        contentDescription = "Araç Menüsü",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(if (showToolDrawer) 0f else 180f)
                    )
                }
            }

            val actionVerb = when (hit.kind) {
                CrosshairHitKind.THIEF -> "YAKALA!"
                CrosshairHitKind.POLICE -> "POLİS"
                CrosshairHitKind.COURIER -> "KOD VER"
                CrosshairHitKind.CARGO_CRATE -> "KUTU AÇ"
                CrosshairHitKind.POLICE_STATION -> "KARAKOL"
                CrosshairHitKind.CITY_DEALERSHIP -> "GALERİ"
                CrosshairHitKind.BANK_VAULT -> "BANKA"
                CrosshairHitKind.TRADE_PORT -> "LİMAN"
                CrosshairHitKind.HELIPAD -> "HELİPAD"
                CrosshairHitKind.PIER_BOAT_DOCK -> "TEKNELER"
                CrosshairHitKind.SKY_TRAVEL_GATE -> "HARİTA"
                CrosshairHitKind.CHAIN_BRANCH -> "ŞUBE YÖNET"
                CrosshairHitKind.CARGO_DROP -> "KOD SOR"
                CrosshairHitKind.PARKED_VEHICLE -> "ARACA BİN"
                CrosshairHitKind.CUSTOMER -> "PAZARLIK"
                CrosshairHitKind.DELIVERY_CRATE -> "KOLİ AÇ"
                CrosshairHitKind.SHOP_SIGN -> if (shopOpen) "KAPAT" else "AÇ"
                CrosshairHitKind.COUNTER -> "KASA"
                CrosshairHitKind.PIER_WATER -> "OLTA AT"
                CrosshairHitKind.HABITAT -> toolShortLabel(activeTool).uppercase()
                CrosshairHitKind.SANDBOX_GROUND -> "İNŞA ET"
                CrosshairHitKind.TEA_GAZEBO -> "ÇAY İÇ"
                CrosshairHitKind.BED -> "UYU"
                CrosshairHitKind.VET_CLINIC -> "KLİNİK"
                CrosshairHitKind.NONE -> if (activeTool == ActiveTool.BUILD_MODE) "İNŞA ET" else "ETKİLEŞ"
            }
            val isUrgent = hit.kind == CrosshairHitKind.THIEF || hasActiveThief
            val btnBrush = if (isUrgent) {
                BrushUrgent
            } else if (hit.kind == CrosshairHitKind.POLICE || hit.kind == CrosshairHitKind.POLICE_STATION) {
                BrushPolice
            } else if (hit.kind == CrosshairHitKind.DELIVERY_CRATE || hit.kind == CrosshairHitKind.CARGO_CRATE || hit.kind == CrosshairHitKind.COURIER || hit.kind == CrosshairHitKind.CARGO_DROP) {
                BrushCargo
            } else if (hit.kind == CrosshairHitKind.VET_CLINIC) {
                BrushVet
            } else {
                BrushDefault
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(btnBrush)
                    .border(2.5.dp, Color.White.copy(alpha = 0.80f), CircleShape)
                    .clickable { vm.triggerCrosshairAction() }
                    .testTag("fps_interact_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = when {
                            isUrgent -> Icons.Rounded.Security
                            hit.kind == CrosshairHitKind.POLICE || hit.kind == CrosshairHitKind.POLICE_STATION -> Icons.Rounded.LocalPolice
                            hit.kind == CrosshairHitKind.DELIVERY_CRATE || hit.kind == CrosshairHitKind.CARGO_CRATE -> Icons.Rounded.Inventory2
                            hit.kind == CrosshairHitKind.COURIER || hit.kind == CrosshairHitKind.CARGO_DROP -> Icons.Rounded.VerifiedUser
                            hit.kind == CrosshairHitKind.CITY_DEALERSHIP || hit.kind == CrosshairHitKind.PARKED_VEHICLE -> Icons.Rounded.TwoWheeler
                            hit.kind == CrosshairHitKind.PIER_BOAT_DOCK -> Icons.Rounded.DirectionsBoat
                            hit.kind == CrosshairHitKind.SKY_TRAVEL_GATE -> Icons.Rounded.Map
                            hit.kind == CrosshairHitKind.BANK_VAULT -> Icons.Rounded.AccountBalance
                            hit.kind == CrosshairHitKind.TRADE_PORT -> Icons.Rounded.Public
                            hit.kind == CrosshairHitKind.HELIPAD -> Icons.Rounded.Flight
                            hit.kind == CrosshairHitKind.BED -> Icons.Rounded.NightsStay
                            hit.kind == CrosshairHitKind.VET_CLINIC -> Icons.Rounded.LocalHospital
                            else -> toolIcon(activeTool)
                        },
                        contentDescription = actionVerb,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = actionVerb,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun VehicleDrivingLeftCluster(
    vehicle: VehicleType,
    vm: WorldViewModel
) {
    val isAircraft = vehicle.isAircraft
    val isBoat = vehicle.isWatercraft && !isAircraft
    DisposableEffect(Unit) {
        onDispose { vm.setVehicleSteer(0f) }
    }
    var leftPressed by remember { mutableStateOf(false) }
    var rightPressed by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        if (isAircraft) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = HudGlassBg,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.5.dp, Color(0xFF00E5FF), CircleShape)
                        .clickable { vm.adjustFlightAltitude(1.5f) }
                        .testTag("aircraft_climb_btn")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Yüksel", tint = Color(0xFF00E5FF), modifier = Modifier.size(19.dp))
                        Text("Yüksel", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = HudGlassBg,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.5.dp, HoneyAmber, CircleShape)
                        .clickable { vm.adjustFlightAltitude(-1.5f) }
                        .testTag("aircraft_descend_btn")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Alçal", tint = HoneyAmber, modifier = Modifier.size(19.dp))
                        Text("Alçal", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 64.dp, height = 58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (leftPressed) LagoonTeal else HudGlassBg)
                    .border(1.8.dp, if (leftPressed) HoneyAmber else HudGlassBorder, RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            leftPressed = true
                            vm.setVehicleSteer(-1f)
                            waitForUpOrCancellation()
                            leftPressed = false
                            vm.setVehicleSteer(if (rightPressed) 1f else 0f)
                        }
                    }
                    .testTag("steer_left_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Sola Dön",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Text("SOL", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 64.dp, height = 58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (rightPressed) LagoonTeal else HudGlassBg)
                    .border(1.8.dp, if (rightPressed) HoneyAmber else HudGlassBorder, RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            rightPressed = true
                            vm.setVehicleSteer(1f)
                            waitForUpOrCancellation()
                            rightPressed = false
                            vm.setVehicleSteer(if (leftPressed) -1f else 0f)
                        }
                    }
                    .testTag("steer_right_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Sağa Dön",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Text("SAĞ", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xCC932B1D),
                modifier = Modifier
                    .size(width = 52.dp, height = 58.dp)
                    .border(1.5.dp, HoneyAmber, RoundedCornerShape(16.dp))
                    .clickable { vm.toggleMountVehicle() }
                    .testTag("vehicle_mount_toggle_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(
                        when {
                            isAircraft -> Icons.Rounded.Flight
                            isBoat -> Icons.Rounded.DirectionsBoat
                            else -> Icons.Rounded.DirectionsCar
                        },
                        contentDescription = "Araçtan İn",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text("İN", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun VehicleDrivingRightCluster(
    vehicle: VehicleType,
    speedMps: Float,
    altitudeMeters: Int,
    cockpitView: Boolean,
    hit: CrosshairTarget,
    vm: WorldViewModel
) {
    DisposableEffect(Unit) {
        onDispose { vm.setVehicleThrottle(0f) }
    }
    var gasPressed by remember { mutableStateOf(false) }
    var brakePressed by remember { mutableStateOf(false) }
    val kmh = abs(speedMps * 3.6f).roundToInt()
    val gearLabel = when {
        speedMps < -0.45f -> "R"
        abs(speedMps) < 0.35f -> "P"
        else -> "D"
    }
    val gearTint = when (gearLabel) {
        "R" -> AlertCrimson
        "P" -> HoneyAmber
        else -> LeafEmerald
    }

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hit.kind != CrosshairHitKind.NONE) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HoneyAmber,
                    modifier = Modifier
                        .height(48.dp)
                        .border(1.5.dp, Color.White, RoundedCornerShape(14.dp))
                        .clickable { vm.triggerCrosshairAction() }
                        .testTag("fps_interact_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = "Etkileş", tint = Color(0xFF1A1E1C), modifier = Modifier.size(18.dp))
                        Text("Etkileş", color = Color(0xFF1A1E1C), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HudGlassBg,
                modifier = Modifier
                    .height(48.dp)
                    .border(1.2.dp, HudGlassBorder, RoundedCornerShape(14.dp))
                    .clickable { vm.honkVehicleHorn() }
                    .testTag("vehicle_horn_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = "Korna", tint = HoneyAmber, modifier = Modifier.size(18.dp))
                    Text("Korna", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (cockpitView) LagoonTeal.copy(alpha = 0.88f) else HudGlassBg,
                modifier = Modifier
                    .height(48.dp)
                    .border(1.2.dp, if (cockpitView) HoneyAmber else HudGlassBorder, RoundedCornerShape(14.dp))
                    .clickable { vm.toggleVehicleCamera() }
                    .testTag("vehicle_camera_toggle_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = "Kamera Değiştir", tint = Color.White, modifier = Modifier.size(18.dp))
                    Text(if (cockpitView) "Kokpit" else "Dış Cam", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HudGlassPanelBg,
                modifier = Modifier
                    .height(48.dp)
                    .border(1.2.dp, HudGlassBorder, RoundedCornerShape(14.dp))
                    .testTag("vehicle_speedometer_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(gearTint)
                    ) {
                        Text(gearLabel, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                    Text(
                        text = if (vehicle.isAircraft) "$kmh km/h • ${altitudeMeters}m" else "$kmh km/h",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 72.dp, height = 58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (brakePressed) AlertCrimson else Color(0xCC7A1F18))
                    .border(1.8.dp, if (brakePressed) Color.White else HoneyAmber, RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            brakePressed = true
                            vm.setVehicleThrottle(-1f)
                            waitForUpOrCancellation()
                            brakePressed = false
                            vm.setVehicleThrottle(if (gasPressed) 1f else 0f)
                        }
                    }
                    .testTag("throttle_brake_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Fren ve Geri", tint = Color.White, modifier = Modifier.size(20.dp))
                    Text("FREN/GERİ", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 76.dp, height = 72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (gasPressed) LeafEmerald else LagoonTeal)
                    .border(2.2.dp, if (gasPressed) HoneyAmber else Color.White.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            gasPressed = true
                            vm.setVehicleThrottle(1f)
                            waitForUpOrCancellation()
                            gasPressed = false
                            vm.setVehicleThrottle(if (brakePressed) -1f else 0f)
                        }
                    }
                    .testTag("throttle_gas_btn")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Gaz", tint = Color.White, modifier = Modifier.size(26.dp))
                    Text("GAZ", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun VirtualWalkJoystick(
    onMove: (Float, Float) -> Unit
) {
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    val maxRadiusPx = 62f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(Color(0x660E1816))
            .border(1.5.dp, Color.White.copy(alpha = 0.42f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    var nx = knobX + dragAmount.x
                    var ny = knobY + dragAmount.y
                    val dist = hypot(nx, ny)
                    if (dist > maxRadiusPx) {
                        nx = nx / dist * maxRadiusPx
                        ny = ny / dist * maxRadiusPx
                    }
                    knobX = nx
                    knobY = ny
                    onMove(nx / maxRadiusPx, -ny / maxRadiusPx)
                }
            }
            .testTag("walk_joystick")
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.88f))
                .border(2.dp, LagoonTeal, CircleShape)
        )
    }
}

@Composable
private fun HudStatPill(icon: ImageVector, tint: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Text(text, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun CompactMinimapCard(
    state: WorldUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val curCity = CityAndChainCatalog.cityById(state.player.currentCityId)
    val inOpenSea = state.playerZ > 45f || state.playerX < -280f || state.playerX > 330f || state.playerZ < -275f
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = HudGlassBg,
        modifier = modifier
            .size(width = 114.dp, height = 98.dp)
            .border(1.5.dp, Color(0x8800E5FF), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("hud_minimap_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(color = Color(0xFF0A2C46), size = size)

                if (inOpenSea) {
                    // Ocean-scale mini radar showing all coastal cities & player route
                    val globalX = curCity.seaWorldX + state.playerX
                    val globalZ = curCity.seaWorldZ + state.playerZ
                    val scale = minOf(w, h) / 1850f
                    val cx = w * 0.5f
                    val cy = h * 0.48f

                    fun toScreen(gx: Float, gz: Float): Offset = Offset(
                        (cx + gx * scale).coerceIn(6f, w - 6f),
                        (cy + (gz - 280f) * scale).coerceIn(6f, h - 6f)
                    )

                    val pPt = toScreen(globalX, globalZ)
                    val wpX = state.mapWaypointX
                    val wpZ = state.mapWaypointZ
                    if (wpX != null && wpZ != null) {
                        val wPt = toScreen(curCity.seaWorldX + wpX, curCity.seaWorldZ + wpZ)
                        drawLine(
                            color = Color(0xFF00E5FF),
                            start = pPt,
                            end = wPt,
                            strokeWidth = 2.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                        )
                        drawCircle(color = Color(0xFF00E5FF), radius = 4.5f, center = wPt)
                    }
                    for (city in CityAndChainCatalog.playableCities) {
                        val pt = toScreen(city.seaWorldX, city.seaWorldZ)
                        val isHere = city.id == curCity.id
                        val pinCol = when {
                            isHere -> HoneyAmber
                            city.id == "TOKYO" -> Color(0xFFE040FB)
                            city.id == "DUBAI" -> Color(0xFFFFD54F)
                            city.id == "MIAMI" -> Color(0xFF26D07C)
                            else -> Color(0xFF00E5FF)
                        }
                        drawCircle(
                            color = pinCol,
                            radius = if (isHere) 5.5f else 4.5f,
                            center = pt
                        )
                    }
                    // Player heading arrow
                    val rad = Math.toRadians(state.yawDeg.toDouble())
                    val hx = sin(rad).toFloat()
                    val hy = -cos(rad).toFloat()
                    drawCircle(color = Color.White, radius = 4.5f, center = pPt)
                    drawLine(
                        color = Color(0xFFFFD54F),
                        start = pPt,
                        end = Offset(pPt.x + hx * 11f, pPt.y + hy * 11f),
                        strokeWidth = 2.5f
                    )
                } else {
                    // Local City + Coastline view centered around Metropolis
                    val px = state.playerX
                    val pz = state.playerZ
                    val span = 180f
                    fun toLocal(wx: Float, wz: Float): Offset = Offset(
                        ((wx - (px - span * 0.5f)) / span) * w,
                        ((wz - (pz - span * 0.5f)) / span) * h
                    )
                    // Land block (-295..345, -280..13.8)
                    val landTL = toLocal(-295f, -280f)
                    val landBR = toLocal(345f, 13.8f)
                    drawRect(
                        color = Color(0xFF285038),
                        topLeft = landTL,
                        size = Size((landBR.x - landTL.x).coerceAtLeast(0f), (landBR.y - landTL.y).coerceAtLeast(0f))
                    )
                    // Main Coast Boulevard & Pier
                    val roadL = toLocal(-260f, 6f)
                    val roadR = toLocal(300f, 9f)
                    drawRect(
                        color = Color(0xFF546E7A),
                        topLeft = roadL,
                        size = Size((roadR.x - roadL.x).coerceAtLeast(1f), 4f)
                    )
                    val pierTop = toLocal(5.5f, 13.8f)
                    drawRect(color = Color(0xFFA0744F), topLeft = pierTop, size = Size(6f, 12f))

                    // Landmarks: Shop, Boat Dock, Dealership, Airport
                    drawCircle(color = LeafEmerald, radius = 4f, center = toLocal(4f, -3f))
                    drawCircle(color = Color(0xFF00E5FF), radius = 3.5f, center = toLocal(12.6f, 24.5f))
                    drawCircle(color = HoneyAmber, radius = 3.5f, center = toLocal(62.5f, -3.5f))
                    drawCircle(color = Color(0xFF90CAF9), radius = 3.5f, center = toLocal(-112f, -57f))

                    val cargo = state.activeCargoContract
                    val pCenter = toLocal(px, pz)
                    if (cargo != null) {
                        val cPt = toLocal(cargo.targetX, cargo.targetZ)
                        drawLine(Color(0xFF26D07C), pCenter, cPt, strokeWidth = 1.6f)
                        drawCircle(color = Color(0xFF26D07C), radius = 4.5f, center = cPt)
                    }
                    val wpX = state.mapWaypointX
                    val wpZ = state.mapWaypointZ
                    if (wpX != null && wpZ != null) {
                        val wPt = toLocal(wpX, wpZ)
                        drawLine(
                            color = Color(0xFF00E5FF),
                            start = pCenter,
                            end = wPt,
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f)
                        )
                        drawCircle(color = Color(0xFF00E5FF), radius = 4f, center = wPt)
                    }
                    // Player indicator & FOV cone
                    val rad = Math.toRadians(state.yawDeg.toDouble())
                    val hx = sin(rad).toFloat()
                    val hy = -cos(rad).toFloat()
                    val head = Offset(pCenter.x + hx * 11f, pCenter.y + hy * 11f)
                    drawLine(color = Color(0xFFFFD54F), start = pCenter, end = head, strokeWidth = 2.6f)
                    drawCircle(color = Color.White, radius = 4.2f, center = pCenter)
                }
            }
            Surface(
                shape = RoundedCornerShape(topStart = 8.dp),
                color = Color(0xCC0D1B2A),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Text(
                    text = if (inOpenSea) "Deniz ⤢" else "Harita ⤢",
                    color = Color(0xFF00E5FF),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun CompassStrip(
    yawDeg: Float,
    playerX: Float,
    playerZ: Float,
    hasCustomer: Boolean,
    hasCrate: Boolean,
    thiefX: Float?,
    thiefZ: Float?,
    cargoX: Float? = null,
    cargoZ: Float? = null,
    waypointX: Float? = null,
    waypointZ: Float? = null,
    policeStationAlert: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xA6111C1A),
        modifier = Modifier
            .width(196.dp)
            .height(24.dp)
            .border(1.dp, HudGlassBorder, RoundedCornerShape(12.dp))
            .testTag("hud_compass_strip")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
            COMPASS_CARDINALS.forEach { (deg, label) ->
                val diff = normalizeCompassAngle(deg - yawDeg)
                if (abs(diff) <= 72f) {
                    val xOff = (diff / 72f) * 82f
                    Text(
                        text = label,
                        color = if (label == "K") HoneyAmber else Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.offset { IntOffset(xOff.roundToInt(), 0) }
                    )
                }
            }
            if (hasCrate) {
                val crateBearing = Math.toDegrees(atan2((4.5f - playerX).toDouble(), -((-2.0f) - playerZ).toDouble())).toFloat()
                val diff = normalizeCompassAngle(crateBearing - yawDeg).coerceIn(-72f, 72f)
                val xOff = (diff / 72f) * 82f
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xOff.roundToInt(), 5) }
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(HoneyAmber)
                )
            }
            if (hasCustomer) {
                val custBearing = Math.toDegrees(atan2((6.8f - playerX).toDouble(), -((-0.6f) - playerZ).toDouble())).toFloat()
                val diff = normalizeCompassAngle(custBearing - yawDeg).coerceIn(-72f, 72f)
                val xOff = (diff / 72f) * 82f
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xOff.roundToInt(), -5) }
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(SunlitTerracotta)
                )
            }
            if (cargoX != null && cargoZ != null) {
                val cBearing = Math.toDegrees(atan2((cargoX - playerX).toDouble(), -(cargoZ - playerZ).toDouble())).toFloat()
                val diff = normalizeCompassAngle(cBearing - yawDeg).coerceIn(-72f, 72f)
                val xOff = (diff / 72f) * 82f
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xOff.roundToInt(), 0) }
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(LeafEmerald)
                        .border(1.dp, Color.White, CircleShape)
                )
            }
            if (waypointX != null && waypointZ != null) {
                val wBearing = Math.toDegrees(atan2((waypointX - playerX).toDouble(), -(waypointZ - playerZ).toDouble())).toFloat()
                val diff = normalizeCompassAngle(wBearing - yawDeg).coerceIn(-72f, 72f)
                val xOff = (diff / 72f) * 82f
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xOff.roundToInt(), -4) }
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E5FF))
                        .border(1.dp, Color.White, CircleShape)
                )
            }
            if (policeStationAlert) {
                val pBearing = Math.toDegrees(atan2((-42.0f - playerX).toDouble(), -((-3.6f) - playerZ).toDouble())).toFloat()
                val diff = normalizeCompassAngle(pBearing - yawDeg).coerceIn(-72f, 72f)
                val xOff = (diff / 72f) * 82f
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xOff.roundToInt(), 4) }
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF42A5F5))
                )
            }
            if (thiefX != null && thiefZ != null) {
                val thiefBearing = Math.toDegrees(atan2((thiefX - playerX).toDouble(), -(thiefZ - playerZ).toDouble())).toFloat()
                val diff = normalizeCompassAngle(thiefBearing - yawDeg).coerceIn(-72f, 72f)
                val xOff = (diff / 72f) * 82f
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xOff.roundToInt(), 0) }
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AlertCrimson)
                        .border(1.dp, Color.White, CircleShape)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(2.dp)
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.75f))
            )
        }
    }
}

private fun normalizeCompassAngle(angleDeg: Float): Float {
    var d = angleDeg % 360f
    if (d > 180f) d -= 360f
    if (d < -180f) d += 360f
    return d
}

@Composable
private fun TopActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    highlighted: Boolean = false,
    badgeCount: Int = 0,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) tint.copy(alpha = 0.30f) else HudGlassBg,
        modifier = Modifier
            .border(1.dp, if (highlighted) tint else HudGlassBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(17.dp))
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            if (badgeCount > 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(17.dp)
                        .clip(CircleShape)
                        .background(AlertCrimson)
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else "$badgeCount",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuDrawerChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    highlighted: Boolean = false,
    badgeCount: Int = 0,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) tint.copy(alpha = 0.28f) else Color(0x22FFFFFF),
        modifier = Modifier
            .border(1.dp, if (highlighted) tint else HudGlassBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, maxLines = 1)
            if (badgeCount > 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(LeafEmerald)
                ) {
                    Text(
                        text = "$badgeCount",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = HudGlassBg,
        modifier = Modifier
            .border(1.dp, tint.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(14.dp))
            Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

private fun toolShortLabel(tool: ActiveTool): String = when (tool) {
    ActiveTool.INTERACT -> "İncele"
    ActiveTool.FEED_BIRD -> "Kuş Yem"
    ActiveTool.WATER_BIRD -> "Suluk"
    ActiveTool.CLEAN_CAGE -> "Temizle"
    ActiveTool.COVER_CAGE -> "Örtü"
    ActiveTool.FREE_FLIGHT -> "Uçur"
    ActiveTool.FEED_FISH -> "Balık Yem"
    ActiveTool.SIPHON_TANK -> "Dip Çek"
    ActiveTool.ALGAE_SCRAPE -> "Yosun"
    ActiveTool.NET_CATCH -> "Kepçe"
    ActiveTool.TREAT_VET -> "Tedavi"
    ActiveTool.BUILD_MODE -> "İnşa"
}

private fun toolIcon(tool: ActiveTool): ImageVector = when (tool) {
    ActiveTool.INTERACT -> Icons.Rounded.TouchApp
    ActiveTool.FEED_BIRD -> Icons.Rounded.Restaurant
    ActiveTool.WATER_BIRD -> Icons.Rounded.WaterDrop
    ActiveTool.CLEAN_CAGE -> Icons.Rounded.CleaningServices
    ActiveTool.COVER_CAGE -> Icons.Rounded.NightsStay
    ActiveTool.FREE_FLIGHT -> Icons.Rounded.Flight
    ActiveTool.FEED_FISH -> Icons.Rounded.Restaurant
    ActiveTool.SIPHON_TANK -> Icons.Rounded.Science
    ActiveTool.ALGAE_SCRAPE -> Icons.Rounded.Construction
    ActiveTool.NET_CATCH -> Icons.Rounded.Phishing
    ActiveTool.TREAT_VET -> Icons.Rounded.LocalHospital
    ActiveTool.BUILD_MODE -> Icons.Rounded.Build
}
