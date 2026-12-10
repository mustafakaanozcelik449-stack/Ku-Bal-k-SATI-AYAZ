package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun NetCatchMiniGameSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var netX by remember { mutableFloatStateOf(0.5f) }
    var netY by remember { mutableFloatStateOf(0.5f) }
    var fishX by remember { mutableFloatStateOf(0.3f) }
    var fishY by remember { mutableFloatStateOf(0.4f) }
    var fishVx by remember { mutableFloatStateOf(0.45f) }
    var fishVy by remember { mutableFloatStateOf(0.32f) }
    var stamina by remember { mutableFloatStateOf(100f) }
    val targetFish = state.creatures.firstOrNull { it.id == state.netCatchTargetCreatureId }
        ?: state.creatures.firstOrNull { it.kind == CreatureKind.FISH }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            val dist = hypot(netX - fishX, netY - fishY)
            val speedScale = (stamina / 100f).coerceIn(0.25f, 1.1f)
            if (dist < 0.22f) {
                stamina = (stamina - 0.85f).coerceAtLeast(0f)
                // Flee from net!
                fishVx = (fishX - netX) * 2.4f * speedScale
                fishVy = (fishY - netY) * 2.4f * speedScale
            }
            fishX = (fishX + fishVx * 0.016f).coerceIn(0.08f, 0.92f)
            fishY = (fishY + fishVy * 0.016f).coerceIn(0.12f, 0.88f)
            if (fishX <= 0.09f || fishX >= 0.91f) fishVx = -fishVx
            if (fishY <= 0.13f || fishY >= 0.87f) fishVy = -fishVy
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Kepçeyle Balık Yakala!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }
            Text("Parmağınızla kepçeyi sürükleyip balığı yorun ve yakalayın! Enerji: ${stamina.toInt()}%", style = MaterialTheme.typography.bodySmall)
            LinearProgressIndicator(progress = { stamina / 100f }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            netX = (change.position.x / size.width).coerceIn(0.05f, 0.95f)
                            netY = (change.position.y / size.height).coerceIn(0.05f, 0.95f)
                            if (hypot(netX - fishX, netY - fishY) < 0.10f && stamina < 35f && targetFish != null) {
                                vm.completeNetCatch(targetFish.id)
                            }
                        }
                    }
            ) {
                drawRect(Color(0xFF188894), size = size)
                // Target Fish
                val fx = fishX * size.width
                val fy = fishY * size.height
                drawOval(Color(0xFFFF8C42), topLeft = Offset(fx - 18f, fy - 10f), size = Size(36f, 20f))
                // Net Circle
                val nx = netX * size.width
                val ny = netY * size.height
                drawCircle(Color.White.copy(alpha = 0.25f), radius = 34f, center = Offset(nx, ny))
                drawCircle(Color.White, radius = 34f, center = Offset(nx, ny), style = Stroke(width = 4f))
            }

            Button(
                enabled = targetFish != null && hypot(netX - fishX, netY - fishY) < 0.22f,
                onClick = { targetFish?.let { vm.completeNetCatch(it.id) } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Poşetle ve Teslim Et!")
            }
        }
    }
}

@Composable
fun PierFishingSheet(
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var cursor by remember { mutableFloatStateOf(0.5f) }
    var dir by remember { mutableFloatStateOf(1f) }
    var catches by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            cursor += dir * 0.018f
            if (cursor >= 1f) { cursor = 1f; dir = -1f }
            if (cursor <= 0f) { cursor = 0f; dir = 1f }
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Sahil İskelesi — Olta Atma", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }
            Text("İbre yeşil bölgedeyken 'Çek!' butonuna basarak iskeleden altın ve nadir balık yakala! Yakalanan: $catches", style = MaterialTheme.typography.bodyMedium)
            Canvas(modifier = Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(14.dp))) {
                drawRect(Color(0xFF1D2A24), size = size)
                drawRect(LeafEmerald, topLeft = Offset(size.width * 0.38f, 0f), size = Size(size.width * 0.24f, size.height))
                drawRect(HoneyAmber, topLeft = Offset(cursor * size.width - 5f, 0f), size = Size(10f, size.height))
            }
            Button(
                onClick = {
                    if (cursor in 0.36f..0.64f) {
                        catches += 1
                        vm.rewardMiniGame("İskele Balıkçılığı", 65 + Random.nextInt(40), 20)
                    } else {
                        vm.showToast("Balık oltadan kaçtı, tekrar deneyin!")
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("pier_reel_btn")
            ) { Text("Oltayı Çek!") }
        }
    }
}

@Composable
fun BirdMiniGamesSheet(
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tab by remember { mutableIntStateOf(0) }
    val titles = listOf("Yem Yakala", "Ötüşü Tekrarla", "Halka Parkuru", "Hafıza Kartı", "Bilgi Yarışması")

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("5 Eğlenceli Mini Oyun", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }

            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                titles.forEachIndexed { i, t ->
                    FilterChip(selected = tab == i, onClick = { tab = i }, label = { Text(t) })
                }
            }

            when (tab) {
                0 -> SeedCatchMiniGame(vm)
                1 -> ChirpRepeatMiniGame(vm)
                2 -> RingFlightMiniGame(vm)
                3 -> MemoryMatchMiniGame(vm)
                4 -> TriviaQuizMiniGame(vm)
            }
        }
    }
}

@Composable
private fun SeedCatchMiniGame(vm: WorldViewModel) {
    var seedX by remember { mutableFloatStateOf(0.5f) }
    var seedY by remember { mutableFloatStateOf(0.1f) }
    var score by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(20L)
            seedY += 0.015f
            if (seedY > 0.95f) {
                seedY = 0.08f
                seedX = 0.15f + Random.nextFloat() * 0.7f
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Düşen altın dal darı tanelerine dokun! Skor: $score/5", fontWeight = FontWeight.Bold)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val tx = offset.x / size.width
                        val ty = offset.y / size.height
                        if (hypot(tx - seedX, ty - seedY) < 0.16f) {
                            score += 1
                            vm.soundEngine.playBirdChirp(2200f)
                            seedY = 0.08f
                            seedX = 0.15f + Random.nextFloat() * 0.7f
                            if (score >= 5) {
                                score = 0
                                vm.rewardMiniGame("Yem Yakala", 85, 25)
                            }
                        }
                    }
                }
        ) {
            drawRect(Color(0xFFFAF0D7), size = size)
            drawCircle(HoneyAmber, radius = 22f, center = Offset(seedX * size.width, seedY * size.height))
        }
    }
}

@Composable
private fun ChirpRepeatMiniGame(vm: WorldViewModel) {
    val notes = listOf("Do (1600Hz)" to 1600f, "Mi (1950Hz)" to 1950f, "Sol (2300Hz)" to 2300f)
    var targetIndex by remember { mutableIntStateOf(Random.nextInt(3)) }
    var streak by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Kuşun öttüğü notayı dinle ve aynısını çal! Seri: $streak/3", fontWeight = FontWeight.Bold)
        Button(onClick = { vm.soundEngine.playBirdChirp(notes[targetIndex].second) }) {
            Text("Ötüşü Dinle")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            notes.forEachIndexed { idx, (label, hz) ->
                OutlinedButton(
                    onClick = {
                        vm.soundEngine.playBirdChirp(hz)
                        if (idx == targetIndex) {
                            streak += 1
                            targetIndex = Random.nextInt(3)
                            if (streak >= 3) {
                                streak = 0
                                vm.rewardMiniGame("Ötüşü Tekrarla", 95, 30)
                            }
                        } else {
                            streak = 0
                            vm.showToast("Yanlış nota, tekrar dinleyin!")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(label) }
            }
        }
    }
}

@Composable
private fun RingFlightMiniGame(vm: WorldViewModel) {
    var birdY by remember { mutableFloatStateOf(0.5f) }
    var ringX by remember { mutableFloatStateOf(0.9f) }
    var ringY by remember { mutableFloatStateOf(0.45f) }
    var passed by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(20L)
            birdY = (birdY + 0.012f).coerceIn(0.1f, 0.9f)
            ringX -= 0.016f
            if (ringX < 0.08f) {
                if (kotlin.math.abs(birdY - ringY) < 0.20f) {
                    passed += 1
                    vm.soundEngine.playBirdChirp(2100f)
                    if (passed >= 4) {
                        passed = 0
                        vm.rewardMiniGame("Halka Parkuru", 110, 35)
                    }
                }
                ringX = 0.92f
                ringY = 0.25f + Random.nextFloat() * 0.5f
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Dokunarak kuşu yükselt ve halkalardan geçir! Geçilen: $passed/4", fontWeight = FontWeight.Bold)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { birdY = (birdY - 0.18f).coerceAtLeast(0.1f) }
        ) {
            drawRect(Color(0xFFCDEEE5), size = size)
            drawCircle(SunlitTerracotta, radius = 26f, center = Offset(ringX * size.width, ringY * size.height), style = Stroke(width = 6f))
            drawCircle(LagoonTeal, radius = 14f, center = Offset(size.width * 0.22f, birdY * size.height))
        }
    }
}

@Composable
private fun MemoryMatchMiniGame(vm: WorldViewModel) {
    val symbols = remember { listOf("Kuş", "Koi", "Yumurta", "Kuş", "Koi", "Yumurta").shuffled() }
    var opened by remember { mutableStateOf(setOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Eşleşen kartları bul! (${matched.size}/6)", fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            symbols.forEachIndexed { idx, sym ->
                val vis = opened.contains(idx) || matched.contains(idx)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (matched.contains(idx)) LeafEmerald else if (vis) HoneyAmber else LagoonTeal,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable {
                            if (matched.contains(idx) || opened.contains(idx)) return@clickable
                            val next = opened + idx
                            if (next.size == 2) {
                                val list = next.toList()
                                if (symbols[list[0]] == symbols[list[1]]) {
                                    val newM = matched + next
                                    matched = newM
                                    opened = emptySet()
                                    if (newM.size == 6) {
                                        matched = emptySet()
                                        vm.rewardMiniGame("Hafıza Kartları", 90, 25)
                                    }
                                } else {
                                    opened = setOf(idx)
                                }
                            } else {
                                opened = next
                            }
                        }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(if (vis) sym else "?", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TriviaQuizMiniGame(vm: WorldViewModel) {
    val questions = remember {
        listOf(
            Triple("Akvaryum azot döngüsünde amonyağı önce neye dönüştürürüz?", listOf("Nitrit (NO₂)", "Oksijen", "Klor"), 0),
            Triple("Hangi ilaç akvaryumdaki karides ve salyangozlar için ölümcüldür?", listOf("Bakır İlacı", "Vitamin", "Su Düzenleyici"), 0),
            Triple("Hangi kuş türü tüy dökümünde doğal olarak sessizleşir?", listOf("Kanarya", "Koi", "Beta"), 0),
            Triple("Hangi balık türünün iki erkeği aynı tankta kavga eder?", listOf("Beta", "Neon Tetra", "Corydoras"), 0)
        )
    }
    var qIdx by remember { mutableIntStateOf(0) }
    val (qText, opts, correct) = questions[qIdx]

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(qText, style = MaterialTheme.typography.titleMedium)
        opts.forEachIndexed { i, opt ->
            OutlinedButton(
                onClick = {
                    if (i == correct) {
                        vm.rewardMiniGame("Bilgi Yarışması", 75, 25)
                        qIdx = (qIdx + 1) % questions.size
                    } else {
                        vm.showToast("Yanlış cevap, tekrar deneyin!")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(opt) }
        }
    }
}
