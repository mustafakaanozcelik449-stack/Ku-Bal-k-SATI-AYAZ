package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.GeneticsEngine
import com.example.game.model.Sex
import com.example.game.model.SpeciesCatalog
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.roundToInt

@Composable
fun GeneticsLabSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var kindFilter by remember { mutableStateOf(CreatureKind.BIRD) }
    val candidates = state.creatures.filter { it.kind == kindFilter && it.growthStage == 2 }
    var parentAId by remember(kindFilter) { mutableStateOf(candidates.firstOrNull { it.sex == Sex.MALE }?.id) }
    var parentBId by remember(kindFilter) { mutableStateOf(candidates.firstOrNull { it.sex == Sex.FEMALE }?.id) }

    val parentA = candidates.firstOrNull { it.id == parentAId }
    val parentB = candidates.firstOrNull { it.id == parentBId }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Genetik & Kuluçka Laboratuvarı", style = MaterialTheme.typography.headlineSmall)
                    Text("Baskın, çekinik, cinsiyete bağlı genler ve DNA testi", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(kindFilter == CreatureKind.BIRD, { kindFilter = CreatureKind.BIRD }, { Text("Kuş Genetiği") })
                FilterChip(kindFilter == CreatureKind.FISH, { kindFilter = CreatureKind.FISH }, { Text("Balık Genetiği") })
            }

            Text("1. Ebeveyn (Erkek ♂)", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                candidates.filter { it.sex == Sex.MALE }.forEach { c ->
                    val sel = c.id == parentAId
                    val col = if (kindFilter == CreatureKind.BIRD) SpeciesCatalog.morphById(c.morphOrVariantId).bodyColor else SpeciesCatalog.variantById(c.morphOrVariantId).primaryColor
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) LagoonTeal.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .border(if (sel) 2.dp else 1.dp, if (sel) LagoonTeal else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                            .clickable { parentAId = c.id }
                            .padding(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OnlineSpeciesAvatar(
                                speciesId = c.speciesId,
                                isFish = c.kind == CreatureKind.FISH,
                                fallbackColor = col,
                                onlineSpecies = state.onlineSpecies,
                                onRequestInfo = { vm.loadOnlineSpeciesInfo(it) },
                                size = 40.dp
                            )
                            Column {
                                Text(c.name, fontWeight = FontWeight.Bold)
                                Text(
                                    if (kindFilter == CreatureKind.BIRD) SpeciesCatalog.morphById(c.morphOrVariantId).name else SpeciesCatalog.variantById(c.morphOrVariantId).name,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                if (!c.dnaTested) {
                                    Text("DNA Testi (75 Altın)", color = SunlitTerracotta, style = MaterialTheme.typography.labelSmall, modifier = Modifier.clickable { vm.runDnaTest(c.id) })
                                }
                            }
                        }
                    }
                }
            }

            Text("2. Ebeveyn (Dişi ♀)", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                candidates.filter { it.sex == Sex.FEMALE }.forEach { c ->
                    val sel = c.id == parentBId
                    val col = if (kindFilter == CreatureKind.BIRD) SpeciesCatalog.morphById(c.morphOrVariantId).bodyColor else SpeciesCatalog.variantById(c.morphOrVariantId).primaryColor
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) SunlitTerracotta.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .border(if (sel) 2.dp else 1.dp, if (sel) SunlitTerracotta else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                            .clickable { parentBId = c.id }
                            .padding(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OnlineSpeciesAvatar(
                                speciesId = c.speciesId,
                                isFish = c.kind == CreatureKind.FISH,
                                fallbackColor = col,
                                onlineSpecies = state.onlineSpecies,
                                onRequestInfo = { vm.loadOnlineSpeciesInfo(it) },
                                size = 40.dp
                            )
                            Column {
                                Text(c.name, fontWeight = FontWeight.Bold)
                                Text(
                                    if (kindFilter == CreatureKind.BIRD) SpeciesCatalog.morphById(c.morphOrVariantId).name else SpeciesCatalog.variantById(c.morphOrVariantId).name,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                if (!c.dnaTested) {
                                    Text("DNA Testi (75 Altın)", color = LagoonTeal, style = MaterialTheme.typography.labelSmall, modifier = Modifier.clickable { vm.runDnaTest(c.id) })
                                }
                            }
                        }
                    }
                }
            }

            if (parentA != null && parentB != null && parentA.speciesId == parentB.speciesId) {
                val preds = if (kindFilter == CreatureKind.BIRD) {
                    GeneticsEngine.predictBirdOffspring(parentA.morphOrVariantId, parentA.carrierGeneId, parentB.morphOrVariantId, parentB.carrierGeneId)
                } else {
                    GeneticsEngine.predictFishOffspring(parentA.morphOrVariantId, parentA.carrierGeneId, parentB.morphOrVariantId, parentB.carrierGeneId)
                }
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Olası Yavru Genotip Tablosu", style = MaterialTheme.typography.titleMedium)
                        preds.take(4).forEach { p ->
                            Text("• ${p.displayName}: %${p.probabilityPercent} ${if (p.isRareMutation) "★ Nadir Mutasyon!" else ""}", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = { vm.startBreedingPair(parentA.id, parentB.id, parentB.habitatId) },
                            modifier = Modifier.fillMaxWidth().testTag("start_breeding_btn")
                        ) {
                            Text("Yuvalıkta Eşleştir & Yumurta Oluştur")
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Olasılık tablosu için aynı türden 1 Erkek ve 1 Dişi seçin.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { vm.openPanel(com.example.game.engine.ActivePanel.SHOP_CATALOG) }) {
                        Text("Toptancıdan Eş / Çift Sipariş Et")
                    }
                }
            }

            Text("Aktif Kuluçka & Yumurtalar (${state.eggs.size})", style = MaterialTheme.typography.titleLarge)
            state.eggs.forEach { egg ->
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${egg.parentNames} • %${egg.progress.roundToInt()}", fontWeight = FontWeight.Bold)
                            Text(
                                text = if (!egg.candled) "Işığa Tutulmadı" else if (egg.fertile) "DOLU" else "BOŞ",
                                color = if (!egg.candled) HoneyAmber else if (egg.fertile) LeafEmerald else Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(progress = { (egg.progress / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
                        if (!egg.candled) {
                            OutlinedButton(onClick = { vm.candleEgg(egg.id) }) { Text("Yumurtayı Işığa Tut (Candling)") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParrotStudioSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val talkers = state.creatures.filter { it.kind == CreatureKind.BIRD && SpeciesCatalog.birdById(it.speciesId).canTalk }
    var selectedId by remember { mutableStateOf(talkers.firstOrNull()?.id) }
    val bird = talkers.firstOrNull { it.id == selectedId }
    var customPhrase by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Konuşan Papağan Eğitim Stüdyosu", style = MaterialTheme.typography.headlineSmall)
                    Text("Önce bağ kurun (%35+), sonra 4-5 aşamalı tekrar seansıyla öğretin!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }

            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                talkers.forEach { b ->
                    FilterChip(
                        selected = b.id == selectedId,
                        onClick = { selectedId = b.id },
                        label = { Text("${b.name} (Bağ %${b.bond.roundToInt()})") }
                    )
                }
            }

            if (bird != null) {
                if (bird.bond < 35f && !state.player.creativeMode) {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Eğitime başlamak için ${bird.name} ile bağınız en az %35 olmalı (Şu an: %${bird.bond.roundToInt()}). Kafesinden okşayın veya dal darı verin!",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Active Multi-Stage Word Training Progress!
                if (bird.trainingTargetWord.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Aktif Eğitim: \"${bird.trainingTargetWord}\" (%${bird.trainingProgress})", style = MaterialTheme.typography.titleMedium)
                            LinearProgressIndicator(
                                progress = { (bird.trainingProgress / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.practiceParrotTrainingStep(bird.id, rhythmMatched = true) },
                                    modifier = Modifier.weight(1f).testTag("practice_parrot_btn")
                                ) {
                                    Text("Sabırla Tekrar Et (+%25)")
                                }
                                OutlinedButton(
                                    onClick = { vm.practiceParrotTrainingStep(bird.id, rhythmMatched = false) }
                                ) {
                                    Text("Hızlı Tekrar (+%15)")
                                }
                            }
                        }
                    }
                }

                Text("Öğretilecek Kelime Seç (Tek Tıkla Öğrenmez, Eğitim Başlatır)", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Merhaba!", "Cici kuş!", bird.name, "Günaydın!", "Fiyuu aşkım!", "Hoş geldiniz!").forEach { phrase ->
                        OutlinedButton(onClick = { vm.beginParrotWordTraining(bird.id, phrase) }) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text(phrase)
                        }
                    }
                }

                OutlinedTextField(
                    value = customPhrase,
                    onValueChange = { customPhrase = it },
                    label = { Text("Kendi Cümleni Yaz") },
                    placeholder = { Text("Örn: Şampiyon Maviş!") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("parrot_phrase_input")
                )
                Button(
                    onClick = {
                        vm.beginParrotWordTraining(bird.id, customPhrase)
                        customPhrase = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("teach_parrot_btn")
                ) {
                    Text("Bu Cümlenin Eğitimini Başlat")
                }

                val learned = bird.learnedWordsCsv.split(",").filter { it.isNotBlank() }
                Text("Tam Öğrendiği Sözler (${learned.size}) — Dokununca Konuşur:", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    learned.forEach { w ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.clickable { vm.soundEngine.speakParrotPhrase(w) }
                        ) {
                            Text(w, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                Text("Konuşabilen türlerden (Muhabbet, Sultan, Jako, Ara, Kakadu, Eklectus) bir kuş edinin!", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
