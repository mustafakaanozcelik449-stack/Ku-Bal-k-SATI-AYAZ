package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.engine.ActivePanel
import com.example.game.engine.WorldViewModel
import com.example.game.model.TurkeyClock
import com.example.game.ui.AlbumAndQuestsSheet
import com.example.game.ui.BirdMiniGamesSheet
import com.example.game.ui.CourierCodeSheet
import com.example.game.ui.DeliveryVerifySheet
import com.example.game.ui.FirstPerson3DView
import com.example.game.ui.GeneticsLabSheet
import com.example.game.ui.GlobalTradeAndFinanceSheet
import com.example.game.ui.HabitatDetailSheet
import com.example.game.ui.HaggleCounterSheet
import com.example.game.ui.HeistAndActivitySheet
import com.example.game.ui.NetCatchMiniGameSheet
import com.example.game.ui.ParrotStudioSheet
import com.example.game.ui.PierFishingSheet
import com.example.game.ui.PoliceEncounterSheet
import com.example.game.ui.PoliceStationComplaintSheet
import com.example.game.ui.ShopCatalogSheet
import com.example.game.ui.ShopManagementSheet
import com.example.game.ui.VehicleAndCargoSheet
import com.example.game.ui.VetClinicSheet
import com.example.game.ui.WorldHudOverlay
import com.example.game.ui.WorldMapSheet
import com.example.ui.theme.KusAkvaTheme

class MainActivity : ComponentActivity() {

    private val worldViewModel: WorldViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }

        setContent {
            val state by worldViewModel.uiState.collectAsStateWithLifecycle()
            val turkeySnap = TurkeyClock.cachedSnapshot()
            val isNight = TurkeyClock.isNight(state.player.timeOfDay, turkeySnap.sunriseHour, turkeySnap.sunsetHour)

            KusAkvaTheme(darkTheme = isNight) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    if (!state.isReady) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else {
                        val stateProvider = remember(worldViewModel) { { worldViewModel.liveRenderState } }
                        val onLookDelta = remember(worldViewModel) { { dYaw: Float, dPitch: Float -> worldViewModel.addLookDelta(dYaw, dPitch) } }
                        val onDismissPanel = remember(worldViewModel) { { worldViewModel.closePanel() } }

                        // Zero-menu direct launch into grounded 1st-Person 3D OpenGL ES world!
                        FirstPerson3DView(
                            stateProvider = stateProvider,
                            particlePool = worldViewModel.particles,
                            onLookDelta = onLookDelta
                        )

                        WorldHudOverlay(
                            state = state,
                            vm = worldViewModel
                        )

                        // Dim scrim when Simulator Tablet panel is open
                        if (state.activePanel != ActivePanel.NONE) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.52f))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = onDismissPanel
                                    )
                            )
                        }

                        // Centered Landscape Simulator Tablet Window
                        AnimatedVisibility(
                            visible = state.activePanel != ActivePanel.NONE,
                            enter = fadeIn() + scaleIn(initialScale = 0.94f),
                            exit = fadeOut() + scaleOut(targetScale = 0.94f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 24.dp, vertical = 14.dp)
                                .fillMaxWidth(0.94f)
                                .widthIn(max = 880.dp)
                                .fillMaxHeight(0.90f)
                        ) {
                            when (state.activePanel) {
                                ActivePanel.HABITAT_DETAIL,
                                ActivePanel.AQUA_CHEM,
                                ActivePanel.CREATURE_TRANSFER -> HabitatDetailSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.GENETICS_LAB -> GeneticsLabSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.PARROT_STUDIO -> ParrotStudioSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.SHOP_CATALOG -> ShopCatalogSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.HAGGLE_COUNTER -> HaggleCounterSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.STAFF_UPGRADES -> ShopManagementSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.ALBUM_ACHIEVEMENTS -> AlbumAndQuestsSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    isAlbumMode = true,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.QUESTS_CALENDAR -> AlbumAndQuestsSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    isAlbumMode = false,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.NET_CATCH_GAME -> NetCatchMiniGameSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.PIER_FISHING -> PierFishingSheet(
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.MINI_GAMES -> BirdMiniGamesSheet(
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.VET_CLINIC -> VetClinicSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.POLICE_ENCOUNTER -> PoliceEncounterSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.COURIER_CODE -> CourierCodeSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.POLICE_STATION -> PoliceStationComplaintSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.VEHICLE_CARGO -> VehicleAndCargoSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.GLOBAL_TRADE -> GlobalTradeAndFinanceSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.HEIST_ACTIVITIES -> HeistAndActivitySheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.WORLD_MAP -> WorldMapSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.DELIVERY_VERIFY -> DeliveryVerifySheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.NONE -> Unit
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        worldViewModel.saveNow()
    }
}
