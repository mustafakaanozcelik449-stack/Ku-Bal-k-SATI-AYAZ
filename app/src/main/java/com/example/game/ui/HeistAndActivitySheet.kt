package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.HeistTarget
import com.example.game.model.HeistToolType
import com.example.game.model.SpeciesCatalog
import com.example.game.model.VehicleType
import com.example.game.model.WorldActivitiesCatalog
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun HeistAndActivitySheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tab by remember { mutableIntStateOf(0) }
    var activeHeist by remember { mutableStateOf<HeistTarget?>(null) }
    var crackedPins by remember { mutableIntStateOf(0) }
    var strikes by remember { mutableIntStateOf(0) }
    var sweetCenter by remember { mutableFloatStateOf(0.52f) }
    var cursorPos by remember { mutableFloatStateOf(0.15f) }

    val ownedTools = remember(state.player.ownedToolsCsv) {
        state.player.ownedToolsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    val ownedVehicles = remember(state.player.ownedVehiclesCsv) {
        WorldViewModel.parseOwnedVehicles(state.player.ownedVehiclesCsv)
    }
    val getawayVehicle = state.player.activeVehicle.takeIf { it != VehicleType.NONE }
        ?: ownedVehicles.maxByOrNull { it.speedMps }
        ?: VehicleType.NONE

    val toolLockBonus = remember(ownedTools) {
        HeistToolType.entries.filter { it.name in ownedTools }.sumOf { it.lockBonus.toDouble() }.toFloat()
    }

    LaunchedEffect(activeHeist?.id, crackedPins) {
        if (activeHeist != null) {
            var dir = 1f
            while (activeHeist != null) {
                val speed = 0.022f + crackedPins * 0.005f
                cursorPos += dir * speed
                if (cursorPos >= 0.96f) {
                    cursorPos = 0.96f
                    dir = -1f
                } else if (cursorPos <= 0.04f) {
                    cursorPos = 0.04f
                    dir = 1f
                }
                delay(16L)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF2B102F), Color(0xFF7A1C32))))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Soygun, Hava Yarışı & Şehir Kulübü",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Aranma: ${state.player.wantedLevel}⭐ • Soygun: ${state.player.heistsCompleted} • Kaçış Aracı: ${getawayVehicle.title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            if (state.player.wantedLevel > 0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AlertCrimson.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AlertCrimson, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyAmber)
                            Text(
                                text = "Polis Aranması: ${state.player.wantedLevel}/5 ⭐ (Yakalama devriyesi aktif!)",
                                color = AlertCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { vm.payWantedBail() },
                            colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pay_bail_btn")
                        ) {
                            Text("Kefalet (${state.player.wantedLevel * 180})")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text("Soygun & Ekipman") },
                    leadingIcon = { Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_heist")
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text("Kara & Gökyüzü Yarışı") },
                    leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_races")
                )
                FilterChip(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    label = { Text("Yarışma & VIP Müzayede") },
                    leadingIcon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_contests")
                )
            }

            when (tab) {
                0 -> {
                    val running = activeHeist
                    if (running != null) {
                        val effectiveWidth = (running.sweetSpotWidth + toolLockBonus * 0.45f).coerceIn(0.14f, 0.56f)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF17202A),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, HoneyAmber, RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("KASA KİLİT OPERASYONU: ${running.title}", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("Pim: $crackedPins/${running.pinsRequired}", color = HoneyAmber, fontWeight = FontWeight.ExtraBold)
                                }
                                Text(
                                    text = "Yeşil alana gelince 'PİMİ KİLİTLE' tuşuna bas! (Hata: $strikes/3)",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF263238))
                                ) {
                                    val zoneStartFrac = (sweetCenter - effectiveWidth / 2f).coerceIn(0f, 1f - effectiveWidth)
                                    val barW = maxWidth
                                    Box(
                                        modifier = Modifier
                                            .offset { IntOffset((zoneStartFrac * barW.toPx()).roundToInt(), 0) }
                                            .width(barW * effectiveWidth)
                                            .fillMaxHeight()
                                            .background(LeafEmerald.copy(alpha = 0.78f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .offset { IntOffset(((cursorPos * barW.toPx()) - 6).roundToInt().coerceAtLeast(0), 0) }
                                            .width(12.dp)
                                            .fillMaxHeight()
                                            .background(HoneyAmber, RoundedCornerShape(4.dp))
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val hit = abs(cursorPos - sweetCenter) <= effectiveWidth / 2f
                                            if (hit) {
                                                val nextPins = crackedPins + 1
                                                if (nextPins >= running.pinsRequired) {
                                                    vm.completeHeist(running.id, perfectPins = strikes == 0)
                                                    activeHeist = null
                                                    crackedPins = 0
                                                    strikes = 0
                                                } else {
                                                    crackedPins = nextPins
                                                    sweetCenter = (0.24f + ((nextPins * 37) % 52) / 100f)
                                                }
                                            } else {
                                                val nextStrikes = strikes + 1
                                                if (nextStrikes >= 3) {
                                                    vm.failHeist(running.id)
                                                    activeHeist = null
                                                    crackedPins = 0
                                                    strikes = 0
                                                } else {
                                                    strikes = nextStrikes
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("lockpick_hit_btn")
                                    ) {
                                        Text("PİMİ KİLİTLE!")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            activeHeist = null
                                            crackedPins = 0
                                            strikes = 0
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Vazgeç", color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    Text("Soygun Ekipmanları (Kalıcı Geliştirme):", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeistToolType.entries.forEach { tool ->
                            val has = tool.name in ownedTools
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (has) LeafEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .width(220.dp)
                                    .border(1.dp, if (has) LeafEmerald else Color.Transparent, RoundedCornerShape(14.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(tool.title, fontWeight = FontWeight.Bold)
                                    Text(tool.description, style = MaterialTheme.typography.bodySmall)
                                    Button(
                                        enabled = !has && (state.player.gold >= tool.price || state.player.creativeMode),
                                        onClick = { vm.buyHeistTool(tool) },
                                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                    ) {
                                        Text(if (has) "Sahipsin" else "${tool.price} Altın Al")
                                    }
                                }
                            }
                        }
                    }

                    Text("Şehir Soygun Hedefleri:", fontWeight = FontWeight.Bold)
                    WorldActivitiesCatalog.heistTargets.forEach { target ->
                        val levelOk = state.player.level >= target.minLevel || state.player.creativeMode
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${target.title} (Sv.${target.minLevel}+)", fontWeight = FontWeight.Bold)
                                    Text("${target.locationLabel} • ${target.riskLabel} (+${target.wantedStarsAdd}⭐)", style = MaterialTheme.typography.bodySmall)
                                    Text(target.description, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = "Ganimet: ${target.minLootGold}–${target.maxLootGold} Altın${if (target.grantsExoticCrate) " + Egzotik Kutu!" else ""}",
                                        color = HoneyAmber,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                Button(
                                    enabled = levelOk && activeHeist == null,
                                    onClick = {
                                        activeHeist = target
                                        crackedPins = 0
                                        strikes = 0
                                        sweetCenter = 0.50f
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("start_heist_${target.id}")
                                ) {
                                    Text("Başlat")
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Text(
                        text = "3D Işıklı Kapılardan Geç! Süre bitmeden tüm kapıları tamamlayıp büyük ödülü kazan.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    WorldActivitiesCatalog.raceCourses.forEach { course ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(
                                            if (course.requiresAircraft) Icons.Rounded.Flight else Icons.Rounded.Flag,
                                            contentDescription = null,
                                            tint = if (course.requiresAircraft) LagoonTeal else HoneyAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(course.title, fontWeight = FontWeight.Bold)
                                    }
                                    Text(course.description, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = "${course.waypoints.size} Kapı • ${course.timeLimitSec.roundToInt()}sn Süre • Ödül: +${course.rewardGold} Altın & +${course.xpReward} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LeafEmerald,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    onClick = { vm.startRace(course.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("start_race_${course.id}")
                                ) {
                                    Text("Yarışa Başla")
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (state.creatures.isEmpty()) {
                        Text("Yarışmaya sokacak veya açık artırmaya çıkaracak canlı yok. Önce dükkana kuş veya balık al!")
                    } else {
                        Text("Kuş & Balık Güzellik Yarışması (50 Altın) veya VIP Açık Artırma Evi:", fontWeight = FontWeight.Bold)
                        state.creatures.forEach { cr ->
                            val spName = if (cr.kind == CreatureKind.BIRD) {
                                SpeciesCatalog.birdById(cr.speciesId).name
                            } else {
                                SpeciesCatalog.fishById(cr.speciesId).name
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${cr.name} ($spName)", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Sağlık %${cr.health.roundToInt()} • Bağ %${cr.bond.roundToInt()} • Bakım ${cr.careScore.roundToInt()}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { vm.enterPetContest(cr.id) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Yarışma")
                                        }
                                        Button(
                                            onClick = { vm.runVipAuction(cr.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SunlitTerracotta),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Müzayede")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
