package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import com.example.game.data.CreatureEntity
import com.example.game.data.HabitatEntity
import com.example.game.engine.ActivePanel
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.DiseaseType
import com.example.game.model.FishTemperament
import com.example.game.model.Sex
import com.example.game.model.SpeciesCatalog
import com.example.game.net.OnlineSpeciesInfo
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.roundToInt

@Composable
fun HabitatDetailSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val hab = state.habitats.firstOrNull { it.id == state.selectedHabitatId } ?: return
    val inhabitants = state.creatures.filter { it.habitatId == hab.id }
    var transferringCreatureId by remember { mutableStateOf<Long?>(null) }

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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(hab.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "${hab.type.title} • ${inhabitants.size}/${hab.type.capacity} Canlı • ${hab.zone.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_habitat_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                }
            }

            // 2-Column Landscape Split
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!hab.type.isAquatic) {
                        BirdHabitatControls(hab = hab, vm = vm)
                    } else {
                        AquaticHabitatControls(hab = hab, inhabitants = inhabitants, vm = vm)
                    }

                    // Order & Expansion Quick Actions inside Habitat
                    val freeSlots = (hab.type.capacity - inhabitants.size).coerceAtLeast(0)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (hab.type.isAquatic) "Akvaryum Siparişi ($freeSlots boş yer)"
                                else "Kafes Kapasitesi & Sipariş ($freeSlots boş yer)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                enabled = freeSlots > 0,
                                onClick = { vm.openWholesaleForHabitat(hab.id) },
                                modifier = Modifier.fillMaxWidth().testTag("order_for_habitat_btn")
                            ) {
                                Text(
                                    if (freeSlots > 0) "Bu Alana Canlı / Eş Sipariş Et"
                                    else "Kapasite Dolu (${inhabitants.size}/${hab.type.capacity})"
                                )
                            }
                            if (freeSlots == 0) {
                                val upgradeType = if (hab.type.isAquatic) com.example.game.model.HabitatType.TANK_AQUASCAPE else com.example.game.model.HabitatType.CAGE_FLIGHT
                                OutlinedButton(
                                    onClick = { vm.buyAndPlaceNewHabitat(upgradeType, hab.zone) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Yeni ${upgradeType.title} Kur (${upgradeType.price} Altın)")
                                }
                            }
                        }
                    }

                    // In-Habitat Breeding & Active Eggs
                    val breedingPair = remember(inhabitants) {
                        val males = inhabitants.filter { it.sex == Sex.MALE && it.growthStage >= 1 }
                        val females = inhabitants.filter { it.sex == Sex.FEMALE && it.growthStage >= 1 }
                        males.firstNotNullOfOrNull { m ->
                            females.firstOrNull { f -> f.speciesId == m.speciesId }?.let { f -> m to f }
                        }
                    }
                    val localEggs = state.eggs.filter { it.habitatId == hab.id }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (hab.type.isAquatic) "Üretim & Yavru Kuluçkası" else "Yuvalık & Çiftleştirme",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (breedingPair != null) {
                                val (male, female) = breedingPair
                                Button(
                                    onClick = { vm.startBreedingPair(male.id, female.id, hab.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                    modifier = Modifier.fillMaxWidth().testTag("breed_in_habitat_btn")
                                ) {
                                    Text("Çiftleştir: ${male.name} ♂ × ${female.name} ♀")
                                }
                            } else {
                                Text(
                                    "Çiftleştirme için aynı türden 1 Erkek (♂) ve 1 Dişi (♀) burada olmalı.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (freeSlots > 0) {
                                    OutlinedButton(
                                        onClick = { vm.openWholesaleForHabitat(hab.id) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Toptancıdan Eş / Çift Getirt")
                                    }
                                }
                            }

                            localEggs.forEach { egg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Yumurta (${egg.parentNames})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text("%${egg.progress.roundToInt()}", style = MaterialTheme.typography.labelMedium, color = LagoonTeal, fontWeight = FontWeight.Bold)
                                        }
                                        LinearProgressIndicator(
                                            progress = { (egg.progress / 100f).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                                        )
                                        if (!egg.candled) {
                                            OutlinedButton(onClick = { vm.candleEgg(egg.id) }) {
                                                Text("Işığa Tut (Candling)")
                                            }
                                        } else {
                                            Text(
                                                if (egg.fertile) "Dolu Yumurta — Gelişiyor" else "Boş Yumurta",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (egg.fertile) LeafEmerald else Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val featured = inhabitants.firstOrNull()
                    if (featured != null) {
                        val spTitle = if (featured.kind == CreatureKind.BIRD) SpeciesCatalog.birdById(featured.speciesId).name else SpeciesCatalog.fishById(featured.speciesId).name
                        val spCol = if (featured.kind == CreatureKind.BIRD) SpeciesCatalog.morphById(featured.morphOrVariantId).bodyColor else SpeciesCatalog.variantById(featured.morphOrVariantId).primaryColor
                        OnlineSpeciesFactCard(
                            speciesId = featured.speciesId,
                            displayTitle = spTitle,
                            isFish = featured.kind == CreatureKind.FISH,
                            fallbackColor = spCol,
                            onlineSpecies = state.onlineSpecies,
                            onRequestInfo = { vm.loadOnlineSpeciesInfo(it) }
                        )
                    }

                    Text("İçindeki Canlılar (${inhabitants.size}/${hab.type.capacity})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (inhabitants.isEmpty()) {
                        Text(
                            "Bu yaşam alanı şu an boş. Sol taraftaki 'Canlı / Eş Sipariş Et' düğmesinden kuş veya balık getirebilirsiniz.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        inhabitants.forEach { c ->
                            CreatureCard(
                                creature = c,
                                onlineSpecies = state.onlineSpecies,
                                onRequestInfo = { vm.loadOnlineSpeciesInfo(it) },
                                onPet = { vm.petBird(c.id) },
                                onRing = { newName -> vm.assignBirdRing(c.id, newName) },
                                onTreat = { copper, abx -> vm.treatCreatureDisease(c.id, copper, abx) },
                                onOpenVet = { vm.openPanel(ActivePanel.VET_CLINIC) },
                                onToggleSale = { vm.toggleCreatureOnSale(c.id) },
                                onOpenTransfer = { transferringCreatureId = c.id }
                            )
                        }
                    }

                    // Transfer Target Picker
                    val transferId = transferringCreatureId
                    if (transferId != null) {
                        val targetList = state.habitats.filter { it.id != hab.id && it.type.isAquatic == hab.type.isAquatic }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Nereye Taşınsın / Salınsın?", style = MaterialTheme.typography.titleMedium)
                                targetList.forEach { dest ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                vm.transferCreature(transferId, dest.id, markForSale = dest.zone.name == "SHOP")
                                                transferringCreatureId = null
                                            }
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${dest.title} (${dest.zone.title})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("Seç", color = LagoonTeal, fontWeight = FontWeight.Bold)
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

@Composable
private fun BirdHabitatControls(hab: HabitatEntity, vm: WorldViewModel) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricBar("Kafes Temizliği", hab.cleanliness, LeafEmerald)
            MetricBar("Yemlik Doluluğu", hab.foodLevel, HoneyAmber)
            MetricBar("Suluk Tazeliği", hab.waterFreshness, LagoonTeal)

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { vm.feedBirdsInHabitat(hab.id, false) }) { Text("Yem Doldur") }
                Button(
                    onClick = { vm.feedBirdsInHabitat(hab.id, true) },
                    colors = ButtonDefaults.buttonColors(containerColor = SunlitTerracotta)
                ) { Text("Dal Darı Ver") }
                OutlinedButton(onClick = { vm.refreshBirdWater(hab.id) }) { Text("Su Tazele") }
                OutlinedButton(onClick = { vm.cleanCage(hab.id) }) { Text("Temizle") }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = hab.isCovered,
                    onClick = { vm.toggleCageCover(hab.id) },
                    label = { Text(if (hab.isCovered) "Örtü Kapalı" else "Gece Örtüsü") }
                )
                FilterChip(
                    selected = hab.hasBath,
                    onClick = { vm.toggleHabitatAccessory(hab.id, "bath") },
                    label = { Text("Banyo Kabı") }
                )
                FilterChip(
                    selected = hab.hasCuttlebone,
                    onClick = { vm.toggleHabitatAccessory(hab.id, "cuttlebone") },
                    label = { Text("Kalamar Kemiği") }
                )
                FilterChip(
                    selected = false,
                    onClick = { vm.toggleFreeFlightInHabitat(hab.id) },
                    label = { Text("Uçur / Çağır") }
                )
            }
        }
    }
}

@Composable
private fun AquaticHabitatControls(
    hab: HabitatEntity,
    inhabitants: List<CreatureEntity>,
    vm: WorldViewModel
) {
    // Compatibility alerts!
    val maleBettas = inhabitants.count { it.speciesId == "betta" && it.sex == Sex.MALE }
    val loneTetras = inhabitants.any {
        val sp = SpeciesCatalog.fishById(it.speciesId)
        sp.temperament == FishTemperament.SCHOOLING && inhabitants.count { s -> s.speciesId == it.speciesId } < sp.schoolingMin
    }
    val hasInverts = inhabitants.any { SpeciesCatalog.fishById(it.speciesId).isInvertebrate }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Azot Döngüsü & Su Kimyası", style = MaterialTheme.typography.titleMedium, color = LagoonTeal)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ChemPill("NH₃ Amonyak", String.format("%.2f", hab.ammonia), hab.ammonia > 0.35f)
                ChemPill("NO₂ Nitrit", String.format("%.2f", hab.nitrite), hab.nitrite > 0.25f)
                ChemPill("NO₃ Nitrat", "${hab.nitrate.roundToInt()} ppm", hab.nitrate > 45f)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ChemPill("pH", String.format("%.1f", hab.ph), hab.ph < 6.0f || hab.ph > 8.2f)
                ChemPill("Sıcaklık", "${String.format("%.1f", hab.tempC)}°C", false)
                ChemPill("O₂ Oksijen", "${hab.oxygen.roundToInt()}%", hab.oxygen < 55f)
            }
            MetricBar("Yararlı Filtre Bakterisi", hab.bacteriaLevel, LeafEmerald)
            MetricBar("Cam Yosun Durumu", hab.algaeLevel, if (hab.algaeLevel > 60f) AlertCrimson else HoneyAmber)

            if (maleBettas > 1) {
                Text("Uyarı: Aynı tankta birden fazla erkek Beta kavga ediyor!", color = AlertCrimson, style = MaterialTheme.typography.labelLarge)
            }
            if (loneTetras) {
                Text("Uyarı: Sürü balıkları (Tetra/Corydoras) yalnız kaldığı için stresli!", color = SunlitTerracotta, style = MaterialTheme.typography.labelLarge)
            }
            if (hasInverts) {
                Text("Bilgi: Tankta omurgasız (Karides/Salyangoz) var — Bakır ilacı kullanmayın!", color = LagoonTeal, style = MaterialTheme.typography.labelSmall)
            }

            Text("Isıtıcı Hedef Sıcaklık: ${String.format("%.1f", hab.targetTempC)}°C", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = hab.targetTempC,
                onValueChange = { vm.setTankTargetTemp(hab.id, it) },
                valueRange = 15f..31f
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { vm.feedFishInTank(hab.id) }) {
                    Text("Yemle (${hab.fedTodayCount}/2)")
                }
                Button(
                    onClick = { vm.siphonWaterChange(hab.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal)
                ) { Text("Dip Çekimi") }
                OutlinedButton(onClick = { vm.scrapeAlgaeAndFilter(hab.id) }) { Text("Yosun & Filtre") }
                OutlinedButton(onClick = { vm.openNetCatchForHabitat(hab.id) }) { Text("Kepçe Oyunu") }
            }

            Text("Ekipman & Kurulum", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(hab.hasHeater, { vm.toggleHabitatAccessory(hab.id, "heater") }, { Text("Isıtıcı") })
                FilterChip(hab.hasFilter, { vm.toggleHabitatAccessory(hab.id, "filter") }, { Text("Filtre") })
                FilterChip(hab.hasAirStone, { vm.toggleHabitatAccessory(hab.id, "airstone") }, { Text("Hava Taşı") })
                FilterChip(hab.hasCo2, { vm.toggleHabitatAccessory(hab.id, "co2") }, { Text("CO₂") })
                FilterChip(hab.lightOn, { vm.toggleHabitatAccessory(hab.id, "light") }, { Text("LED Işık") })
            }

            Text("Taban Kumu Seçimi", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("SILICA" to "Silis", "BASALT" to "Bazalt", "SOIL" to "Bitki Toprağı", "GRAVEL" to "Dere Çakılı", "CORAL" to "Mercan").forEach { (id, label) ->
                    FilterChip(
                        selected = hab.substrateType == id,
                        onClick = { vm.setTankSubstrate(hab.id, id) },
                        label = { Text(label) }
                    )
                }
            }

            Text("Canlı Bitki Dik (Nitrat Düşürür + O₂ Üretir)", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SpeciesCatalog.aquaticPlants.forEach { plant ->
                    OutlinedButton(onClick = { vm.addPlantToTank(hab.id, plant.id) }) {
                        Text("${plant.name} (${plant.price})")
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatureCard(
    creature: CreatureEntity,
    onlineSpecies: Map<String, OnlineSpeciesInfo>,
    onRequestInfo: (String) -> Unit,
    onPet: () -> Unit,
    onRing: (String) -> Unit,
    onTreat: (Boolean, Boolean) -> Unit,
    onOpenVet: () -> Unit,
    onToggleSale: () -> Unit,
    onOpenTransfer: () -> Unit
) {
    var renameText by remember(creature.id) { mutableStateOf("") }
    val colorDot = if (creature.kind == CreatureKind.BIRD) {
        SpeciesCatalog.morphById(creature.morphOrVariantId).bodyColor
    } else {
        SpeciesCatalog.variantById(creature.morphOrVariantId).primaryColor
    }
    val spName = if (creature.kind == CreatureKind.BIRD) {
        SpeciesCatalog.birdById(creature.speciesId).name
    } else {
        SpeciesCatalog.fishById(creature.speciesId).name
    }
    val morphName = if (creature.kind == CreatureKind.BIRD) {
        SpeciesCatalog.morphById(creature.morphOrVariantId).name
    } else {
        SpeciesCatalog.variantById(creature.morphOrVariantId).name
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    OnlineSpeciesAvatar(
                        speciesId = creature.speciesId,
                        isFish = creature.kind == CreatureKind.FISH,
                        fallbackColor = colorDot,
                        onlineSpecies = onlineSpecies,
                        onRequestInfo = onRequestInfo,
                        size = 44.dp
                    )
                    Column {
                        Text("${creature.name} (${if (creature.sex == Sex.MALE) "♂" else "♀"})", style = MaterialTheme.typography.titleMedium)
                        Text("$spName • $morphName • ${if (creature.growthStage == 0) "Yavru" else if (creature.growthStage == 1) "Genç" else "Yetişkin"}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                IconButton(onClick = onOpenTransfer) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Taşı")
                }
            }

            if (creature.ringCode.isNotBlank()) {
                Text("Bilezik: ${creature.ringCode} • 7-Gün Sağlıklı Seri: ${String.format("%.1f", creature.healthyStreakDays)}/7 gün", style = MaterialTheme.typography.labelSmall)
            }
            if (creature.dnaTested) {
                val carrierName = if (creature.kind == CreatureKind.BIRD) SpeciesCatalog.morphById(creature.carrierGeneId).name else SpeciesCatalog.variantById(creature.carrierGeneId).name
                Text("DNA Taşıyıcı Geni: $carrierName", style = MaterialTheme.typography.labelSmall, color = LeafEmerald, fontWeight = FontWeight.Bold)
            }
            if (creature.isMolting) {
                Text("Tüy Dökümü Döneminde (Sessiz ve Dinlenmede)", style = MaterialTheme.typography.labelSmall, color = HoneyAmber)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sağlık: ${creature.health.roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                Text("Tokluk: ${creature.hunger.roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                Text("Bağ: ${creature.bond.roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                Text("Mutluluk: ${creature.funScore.roundToInt()}%", style = MaterialTheme.typography.labelSmall)
            }

            FilterChip(
                selected = !creature.isOnSale,
                onClick = onToggleSale,
                label = {
                    Text(if (creature.isOnSale) "Vitrin: Satılık (Dokun: Korumaya Al)" else "Koruma Altında • Damızlık")
                }
            )

            if (creature.unfedHours >= 12f) {
                val warnText = if (creature.unfedHours >= 24f) {
                    "⚠ ${creature.unfedHours.roundToInt()} saattir aç! Yavaşça sağlığını kaybediyor — yem ver veya Veteriner'e götür!"
                } else {
                    "Açlık uyarısı: ${creature.unfedHours.roundToInt()} saattir yem yemedi (24 saat dolunca sağlık düşer)."
                }
                Text(warnText, style = MaterialTheme.typography.labelSmall, color = if (creature.unfedHours >= 24f) AlertCrimson else HoneyAmber, fontWeight = FontWeight.Bold)
            }

            if (creature.disease != DiseaseType.NONE) {
                Surface(shape = RoundedCornerShape(12.dp), color = AlertCrimson.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Hastalık: ${creature.disease.title} (${creature.disease.symptom})", color = AlertCrimson, style = MaterialTheme.typography.labelLarge)
                        Text("Not: ${creature.disease.warningNote}", style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onTreat(false, true) }, colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald)) {
                                Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(creature.disease.treatmentName)
                            }
                            if (creature.kind == CreatureKind.FISH) {
                                OutlinedButton(onClick = { onTreat(true, false) }) {
                                    Text("Bakır İlacı")
                                }
                            }
                        }
                    }
                }
            }

            if (creature.disease != DiseaseType.NONE || creature.unfedHours >= 20f || creature.health < 85f) {
                OutlinedButton(
                    onClick = onOpenVet,
                    modifier = Modifier.fillMaxWidth().testTag("open_vet_from_card_${creature.id}")
                ) {
                    Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = LeafEmerald, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Veteriner Dr. Selin'e Götür")
                }
            }

            if (creature.kind == CreatureKind.BIRD) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onPet) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sev / Öttür")
                    }
                    OutlinedTextField(
                        value = renameText,
                        onValueChange = { renameText = it },
                        placeholder = { Text("Ad / Bilezik") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            onRing(renameText)
                            renameText = ""
                        }
                    ) { Text("Tak") }
                }
            }
        }
    }
}

@Composable
private fun MetricBar(label: String, value: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text("${value.roundToInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = color,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
private fun ChemPill(title: String, value: String, danger: Boolean) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (danger) AlertCrimson.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge, color = if (danger) AlertCrimson else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
        }
    }
}
