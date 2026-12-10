package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.engine.ActivePanel
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.HabitatType
import com.example.game.model.Sex
import com.example.game.model.SpeciesCatalog
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.roundToInt

@Composable
fun ShopCatalogSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val preselectedHab = state.habitats.firstOrNull { it.id == state.wholesaleTargetHabitatId }
    var kindTab by remember(state.wholesaleTargetHabitatId) {
        mutableStateOf(
            if (preselectedHab?.type?.isAquatic == true) CreatureKind.FISH else CreatureKind.BIRD
        )
    }
    var selectedBirdMorph by remember { mutableStateOf(SpeciesCatalog.birdMorphs.first().id) }
    var selectedFishVariant by remember { mutableStateOf(SpeciesCatalog.fishVariants.first().id) }
    var selectedSex by remember { mutableStateOf<Sex?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var birdFilter by remember { mutableStateOf(0) } // 0=Tümü, 1=Başlangıç, 2=Konuşan/Papağan, 3=Ötücü & İspinoz
    var fishFilter by remember { mutableStateOf(0) } // 0=Tümü, 1=Barışçıl, 2=Sürü, 3=Avcı/Bölgeci, 4=Karides & Salyangoz
    val validTargets = state.habitats.filter { it.type.isAquatic == (kindTab == CreatureKind.FISH) }
    var targetHabId by remember(kindTab, validTargets, state.wholesaleTargetHabitatId) {
        val preferred = state.wholesaleTargetHabitatId?.takeIf { hid -> validTargets.any { it.id == hid } }
        mutableStateOf(preferred ?: validTargets.firstOrNull()?.id)
    }
    val selectedTargetHab = validTargets.firstOrNull { it.id == targetHabId }
    val selectedFreeSlots = if (selectedTargetHab != null) {
        (selectedTargetHab.type.capacity - state.creatures.count { it.habitatId == selectedTargetHab.id }).coerceAtLeast(0)
    } else 0

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_shop_hero_1796575141479),
                    contentDescription = "Kuş ve Akvaryum Dükkanı Kataloğu",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = 0.72f), Color.Black.copy(alpha = 0.25f))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text("Toptancı & Kargo Kataloğu", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            "${SpeciesCatalog.birdSpecies.size} Kuş • ${SpeciesCatalog.fishSpecies.size} Balık • ${SpeciesCatalog.birdMorphs.size + SpeciesCatalog.fishVariants.size} Renk & Desen",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            DailyNatureBannerCard(
                card = state.dailyNatureCard,
                onRefresh = { vm.refreshOnlineShowcase() }
            )

            // Supplies row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.buySupplyPack(true) }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("buy_millet_btn")) {
                    Text("+6 Dal Darı (60) [${state.player.milletCount}]")
                }
                OutlinedButton(onClick = { vm.buySupplyPack(false) }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("buy_med_btn")) {
                    Text("+5 İlaç (95) [${state.player.medicineCount}]")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = kindTab == CreatureKind.BIRD,
                    onClick = { kindTab = CreatureKind.BIRD; searchQuery = "" },
                    label = { Text("Kuşlar (${SpeciesCatalog.birdSpecies.size} Tür)") },
                    modifier = Modifier.testTag("shop_tab_bird")
                )
                FilterChip(
                    selected = kindTab == CreatureKind.FISH,
                    onClick = { kindTab = CreatureKind.FISH; searchQuery = "" },
                    label = { Text("Balıklar (${SpeciesCatalog.fishSpecies.size} Tür)") },
                    modifier = Modifier.testTag("shop_tab_fish")
                )
            }

            // Direct Cage / Tank Purchasing Row
            Text("Yeni Kafes / Akvaryum Satın Al & Kur:", style = MaterialTheme.typography.labelLarge)
            val habitatChoices = if (kindTab == CreatureKind.BIRD) {
                listOf(
                    HabitatType.CAGE_DOME,
                    HabitatType.CAGE_BREEDER,
                    HabitatType.CAGE_TROPICAL_PALM,
                    HabitatType.CAGE_FLIGHT,
                    HabitatType.CAGE_WOOD_HOUSE,
                    HabitatType.CAGE_PANORAMA_LOFT,
                    HabitatType.AVIARY_GARDEN
                )
            } else {
                listOf(
                    HabitatType.TANK_STANDARD,
                    HabitatType.TANK_BREEDING,
                    HabitatType.TANK_PALUDARIUM,
                    HabitatType.TANK_AQUASCAPE,
                    HabitatType.TANK_CORAL_REEF,
                    HabitatType.POND_KOI,
                    HabitatType.POND_JAPANESE_GARDEN
                )
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                habitatChoices.forEach { ht ->
                    OutlinedButton(
                        onClick = { vm.buyAndPlaceNewHabitat(ht, state.activeZone) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("+ ${ht.title} (${ht.capacity} yer) • ${ht.price}")
                    }
                }
            }

            Text("Teslimat Alanı:", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                validTargets.forEach { h ->
                    val cnt = state.creatures.count { it.habitatId == h.id }
                    FilterChip(
                        selected = h.id == targetHabId,
                        onClick = { targetHabId = h.id },
                        label = { Text("${h.title} ($cnt/${h.type.capacity})") }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Cinsiyet:", style = MaterialTheme.typography.labelLarge)
                FilterChip(selectedSex == null, { selectedSex = null }, { Text("Rastgele") })
                FilterChip(selectedSex == Sex.MALE, { selectedSex = Sex.MALE }, { Text("Erkek ♂") })
                FilterChip(selectedSex == Sex.FEMALE, { selectedSex = Sex.FEMALE }, { Text("Dişi ♀") })
            }

            Text(
                if (kindTab == CreatureKind.BIRD) "Renk Morfu Seç (${SpeciesCatalog.birdMorphs.size} Çeşit)"
                else "Desen & Yüzgeç Seç (${SpeciesCatalog.fishVariants.size} Çeşit)",
                style = MaterialTheme.typography.labelLarge
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (kindTab == CreatureKind.BIRD) {
                    SpeciesCatalog.birdMorphs.forEach { m ->
                        FilterChip(
                            selected = selectedBirdMorph == m.id,
                            onClick = { selectedBirdMorph = m.id },
                            leadingIcon = { Box(Modifier.size(12.dp).clip(CircleShape).background(m.bodyColor)) },
                            label = { Text(m.name) }
                        )
                    }
                } else {
                    SpeciesCatalog.fishVariants.forEach { v ->
                        FilterChip(
                            selected = selectedFishVariant == v.id,
                            onClick = { selectedFishVariant = v.id },
                            leadingIcon = { Box(Modifier.size(12.dp).clip(CircleShape).background(v.primaryColor)) },
                            label = { Text(v.name) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Tür ara") },
                placeholder = { Text(if (kindTab == CreatureKind.BIRD) "Kuş türü ara (örn. Konur, Jako, Ara)..." else "Balık türü ara (örn. Aksolotl, Gurami)...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("catalog_search_input")
            )

            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (kindTab == CreatureKind.BIRD) {
                    FilterChip(birdFilter == 0, { birdFilter = 0 }, { Text("Tümü") })
                    FilterChip(birdFilter == 1, { birdFilter = 1 }, { Text("Başlangıç (Sv.1-3)") })
                    FilterChip(birdFilter == 2, { birdFilter = 2 }, { Text("Konuşan Papağan") })
                    FilterChip(birdFilter == 3, { birdFilter = 3 }, { Text("İspinoz & Ötücü") })
                } else {
                    FilterChip(fishFilter == 0, { fishFilter = 0 }, { Text("Tümü") })
                    FilterChip(fishFilter == 1, { fishFilter = 1 }, { Text("Barışçıl") })
                    FilterChip(fishFilter == 2, { fishFilter = 2 }, { Text("Sürü Balığı") })
                    FilterChip(fishFilter == 3, { fishFilter = 3 }, { Text("Avcı & Büyük") })
                    FilterChip(fishFilter == 4, { fishFilter = 4 }, { Text("Karides & Salyangoz") })
                }
            }

            if (kindTab == CreatureKind.BIRD) {
                val morph = SpeciesCatalog.morphById(selectedBirdMorph)
                val qTrim = searchQuery.trim().lowercase()
                val filteredBirds = SpeciesCatalog.birdSpecies.filter { sp ->
                    val matchesSearch = qTrim.isEmpty() || sp.name.lowercase().contains(qTrim) || sp.description.lowercase().contains(qTrim)
                    val matchesCat = when (birdFilter) {
                        1 -> sp.unlockLevel <= 3
                        2 -> sp.canTalk
                        3 -> !sp.canTalk
                        else -> true
                    }
                    matchesSearch && matchesCat
                }
                filteredBirds.forEach { sp ->
                    val cost = (sp.basePrice * morph.rarityMultiplier * 0.72f).roundToInt()
                    val pairCost = (cost * 2 * 0.90f).roundToInt()
                    val unlocked = state.player.creativeMode || state.player.level >= sp.unlockLevel
                    val online = state.onlineSpecies[sp.id]
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OnlineSpeciesAvatar(
                                speciesId = sp.id,
                                isFish = false,
                                fallbackColor = morph.bodyColor,
                                onlineSpecies = state.onlineSpecies,
                                onRequestInfo = { vm.loadOnlineSpeciesInfo(it) },
                                size = 54.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${sp.name} • ${morph.name}", fontWeight = FontWeight.Bold)
                                Text(
                                    online?.summaryTr?.takeIf { it.isNotBlank() } ?: sp.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 2
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    enabled = unlocked && targetHabId != null && selectedFreeSlots >= 1,
                                    onClick = {
                                        targetHabId?.let { hid ->
                                            vm.buyWholesaleCreature(CreatureKind.BIRD, sp.id, selectedBirdMorph, hid, forSale = true, forcedSex = selectedSex)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_bird_${sp.id}")
                                ) {
                                    Text(if (!unlocked) "Sv.${sp.unlockLevel}" else if (selectedFreeSlots < 1) "Yer Yok" else "Tek ($cost)")
                                }
                                OutlinedButton(
                                    enabled = unlocked && targetHabId != null && selectedFreeSlots >= 2,
                                    onClick = {
                                        targetHabId?.let { hid ->
                                            vm.buyWholesalePair(CreatureKind.BIRD, sp.id, selectedBirdMorph, hid, forSale = true)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Çift ♂♀ ($pairCost)")
                                }
                            }
                        }
                    }
                }
            } else {
                val variant = SpeciesCatalog.variantById(selectedFishVariant)
                val qTrim = searchQuery.trim().lowercase()
                val filteredFish = SpeciesCatalog.fishSpecies.filter { sp ->
                    val matchesSearch = qTrim.isEmpty() || sp.name.lowercase().contains(qTrim) || sp.description.lowercase().contains(qTrim)
                    val matchesCat = when (fishFilter) {
                        1 -> sp.temperament.name == "PEACEFUL" && !sp.isInvertebrate
                        2 -> sp.temperament.name == "SCHOOLING"
                        3 -> sp.temperament.name == "PREDATOR" || sp.temperament.name == "BETTA_TERRITORIAL" || sp.temperament.name == "NOCTURNAL"
                        4 -> sp.isInvertebrate
                        else -> true
                    }
                    matchesSearch && matchesCat
                }
                filteredFish.forEach { sp ->
                    val cost = (sp.basePrice * variant.rarityMultiplier * 0.72f).roundToInt()
                    val pairCost = (cost * 2 * 0.90f).roundToInt()
                    val unlocked = state.player.creativeMode || state.player.level >= sp.unlockLevel
                    val online = state.onlineSpecies[sp.id]
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OnlineSpeciesAvatar(
                                speciesId = sp.id,
                                isFish = true,
                                fallbackColor = variant.primaryColor,
                                onlineSpecies = state.onlineSpecies,
                                onRequestInfo = { vm.loadOnlineSpeciesInfo(it) },
                                size = 54.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${sp.name} • ${variant.name}", fontWeight = FontWeight.Bold)
                                Text(
                                    online?.summaryTr?.takeIf { it.isNotBlank() }
                                        ?: "${sp.minLiters}L • ${sp.tempMin.toInt()}-${sp.tempMax.toInt()}°C • ${sp.temperament.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 2
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    enabled = unlocked && targetHabId != null && selectedFreeSlots >= 1,
                                    onClick = {
                                        targetHabId?.let { hid ->
                                            vm.buyWholesaleCreature(CreatureKind.FISH, sp.id, selectedFishVariant, hid, forSale = true, forcedSex = selectedSex)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_fish_${sp.id}")
                                ) {
                                    Text(if (!unlocked) "Sv.${sp.unlockLevel}" else if (selectedFreeSlots < 1) "Yer Yok" else "Tek ($cost)")
                                }
                                OutlinedButton(
                                    enabled = unlocked && targetHabId != null && selectedFreeSlots >= 2,
                                    onClick = {
                                        targetHabId?.let { hid ->
                                            vm.buyWholesalePair(CreatureKind.FISH, sp.id, selectedFishVariant, hid, forSale = true)
                                        }
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Çift ♂♀ ($pairCost)")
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
fun HaggleCounterSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val cust = state.activeCustomer
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Müşteri & Pazarlık Tezgâhı", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }

            if (cust == null) {
                Text("Şu an sırada bekleyen müşteri yok. Dükkan vitrininiz doldukça yeni müşteriler gelecektir!", style = MaterialTheme.typography.bodyMedium)
            } else {
                val reqIsFish = cust.requestedKind == CreatureKind.FISH
                val reqSpName = if (reqIsFish) SpeciesCatalog.fishById(cust.requestedSpeciesId).name else SpeciesCatalog.birdById(cust.requestedSpeciesId).name
                val reqFallbackColor = if (reqIsFish) {
                    cust.requestedMorphOrVariantId?.let { SpeciesCatalog.variantById(it).primaryColor }
                        ?: SpeciesCatalog.fishVariants.first().primaryColor
                } else {
                    cust.requestedMorphOrVariantId?.let { SpeciesCatalog.morphById(it).bodyColor }
                        ?: SpeciesCatalog.birdMorphs.first().bodyColor
                }
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OnlineSpeciesAvatar(
                                speciesId = cust.requestedSpeciesId,
                                isFish = reqIsFish,
                                fallbackColor = reqFallbackColor,
                                onlineSpecies = state.onlineSpecies,
                                onRequestInfo = { vm.loadOnlineSpeciesInfo(it) },
                                size = 56.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${cust.archetypeTitle} (${cust.personality.label}) ${if (cust.isVip) "★ VIP" else ""}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("İstediği Tür: $reqSpName", style = MaterialTheme.typography.labelLarge, color = LagoonTeal, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text("\"${cust.dialog}\"", style = MaterialTheme.typography.bodyLarge)
                        Text("Güncel Teklif: ${cust.currentOffer} Altın • Sabır: ${cust.patience.roundToInt()}%", fontWeight = FontWeight.Bold, color = SunlitTerracotta)
                        LinearProgressIndicator(progress = { (cust.patience / cust.maxPatience).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(onClick = { vm.counterOfferCustomer(8) }) { Text("+%8 İste") }
                            OutlinedButton(onClick = { vm.counterOfferCustomer(15) }) { Text("+%15 Zorla") }
                            OutlinedButton(
                                onClick = { vm.dismissCustomerAndCallNext() },
                                modifier = Modifier.testTag("dismiss_customer_btn")
                            ) { Text("Kibarca Reddet / Sıradaki") }
                        }
                    }
                }

                val matching = state.creatures.filter { it.kind == cust.requestedKind && it.speciesId == cust.requestedSpeciesId }
                    .sortedByDescending { it.isOnSale }
                val fallbackPool = if (matching.isNotEmpty()) matching else state.creatures.filter { it.kind == cust.requestedKind }.sortedByDescending { it.isOnSale }

                Text("Teslim Edilecek Canlıyı Seçin", style = MaterialTheme.typography.titleMedium)
                if (fallbackPool.isEmpty()) {
                    Text("Elinizde uygun türde canlı yok! Toptancıdan sipariş edebilirsiniz.", color = AlertCrimson)
                } else {
                    fallbackPool.take(6).forEach { c ->
                        val cSpName = if (c.kind == CreatureKind.FISH) SpeciesCatalog.fishById(c.speciesId).name else SpeciesCatalog.birdById(c.speciesId).name
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${c.name} ($cSpName)", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        if (c.isOnSale) "Vitrin: Satılık" else "Koruma Altında (Damızlık)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (c.isOnSale) LeafEmerald else HoneyAmber
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (c.kind == CreatureKind.FISH) {
                                        OutlinedButton(onClick = { vm.openPanel(ActivePanel.NET_CATCH_GAME) }) { Text("Kepçeyle Yakala") }
                                    }
                                    Button(onClick = { vm.completeSaleToCustomer(c.id) }) {
                                        Text("Sat (${cust.currentOffer})")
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
fun ShopManagementSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val tabletOrder = remember(state.player.tabletOrdersCsv) { vm.parseTabletOrder(state.player.tabletOrdersCsv) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_shop_hero_1796575141479),
                    contentDescription = "Dükkan Yönetim Tableti",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = 0.74f), Color.Black.copy(alpha = 0.28f))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text("Dükkan Yönetimi, Tablet & Personel", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Sabah siparişleri, kira, güvenlik alarmı ve kat büyütme", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            // Live Shop Star Rating, Quick Care & Delivery Crate Row
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dükkan Yıldız Puanı: ★ ${String.format("%.1f", state.shopRating)} / 5.0", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (state.shopRating >= 4.2f) "Müşteri Memnuniyeti Yüksek! Teklifler +%16~25 artıyor."
                                else "Yemlik, su ve temizliği tazeleyerek puanı 4.2★ üstüne çıkarın!",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.quickCareAllHabitats() }, modifier = Modifier.weight(1f)) {
                            Text("Hızlı Dükkan Bakımı")
                        }
                        if (state.pendingCrateRewards > 0) {
                            OutlinedButton(onClick = { vm.openDeliveryCrate() }, modifier = Modifier.weight(1f)) {
                                Text("Kargo Aç (${state.pendingCrateRewards})")
                            }
                        }
                    }
                }
            }

            // Tablet Special Order
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Sabah Tablet Özel Siparişi", style = MaterialTheme.typography.titleMedium)
                    val spName = if (tabletOrder.kind == CreatureKind.BIRD) SpeciesCatalog.birdById(tabletOrder.speciesId).name else SpeciesCatalog.fishById(tabletOrder.speciesId).name
                    Text("${tabletOrder.customerGroup}: ${tabletOrder.count}× $spName", fontWeight = FontWeight.Bold)
                    Text("Ödül: ${tabletOrder.rewardGold} Altın + ${tabletOrder.reputationBonus} İtibar")
                    Button(onClick = { vm.fulfillTabletOrder(tabletOrder) }) { Text("Özel Siparişi Teslim Et") }
                }
            }

            // Rent & Bills
            Surface(shape = RoundedCornerShape(16.dp), color = if (state.player.rentSealed) AlertCrimson.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Kira & Elektrik Faturası", fontWeight = FontWeight.Bold)
                        Text(if (state.player.rentSealed) "MÜHÜRLÜ! Ödeme yapın." else "Güncel Borç: ${state.player.rentDue} Altın", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(onClick = { vm.payRent() }) { Text("Öde (${state.player.rentDue})") }
                }
            }

            // Municipal Tax & Police Fine Office
            val totalTaxDebt = state.player.taxDue + state.player.policeFineDue
            val taxUrgent = state.player.taxOverdueDays >= 2 || state.player.policeFineDue > 0
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (taxUrgent) AlertCrimson.copy(alpha = 0.16f) else if (state.player.taxDue > 0) HoneyAmber.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Maliye & Dükkan Vergisi", fontWeight = FontWeight.Bold)
                        Text(
                            text = buildString {
                                append("Vergi: ${state.player.taxDue} Altın")
                                if (state.player.policeFineDue > 0) append(" + Ceza: ${state.player.policeFineDue} Altın")
                                if (state.player.taxOverdueDays > 0) append(" (${state.player.taxOverdueDays} gün gecikme!)")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (taxUrgent) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Ödenen Vergi: ${state.player.totalTaxesPaid} Altın • Polis Kaydı: ${state.player.jailPenaltyCount}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Button(
                        enabled = totalTaxDebt > 0,
                        onClick = { vm.payAllTaxesAndFines() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (taxUrgent) AlertCrimson else LagoonTeal
                        )
                    ) {
                        Text(if (totalTaxDebt > 0) "Öde ($totalTaxDebt)" else "Güncel ✓")
                    }
                }
            }

            // Shop Open/Close & Security Alarm against Thieves!
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Dükkan Kapısı & Hırsız Güvenliği", style = MaterialTheme.typography.titleMedium)
                    Text("Yakalanan Hırsız: ${state.player.thievesCaught} • Durum: ${if (state.player.shopOpen) "AÇIK (Müşteri ve hırsız gelebilir)" else "KAPALI"}", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.toggleShopOpen() }, modifier = Modifier.weight(1f)) {
                            Text(if (state.player.shopOpen) "Dükkanı Kapat" else "Dükkanı Aç")
                        }
                        OutlinedButton(
                            enabled = !state.player.hasSecurityAlarm,
                            onClick = { vm.buySecurityAlarm() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (state.player.hasSecurityAlarm) "Alarm Aktif ✓" else "Güvenlik Alarmı (350)")
                        }
                    }
                }
            }

            // Staff
            Text("Personel İstihdamı", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !state.player.hasApprentice,
                    onClick = { vm.hireStaff(false) },
                    modifier = Modifier.weight(1f)
                ) { Text(if (state.player.hasApprentice) "Çırak Aktif ✓" else "Çırak Al (480)") }
                Button(
                    enabled = !state.player.hasCashier,
                    onClick = { vm.hireStaff(true) },
                    modifier = Modifier.weight(1f)
                ) { Text(if (state.player.hasCashier) "Kasiyer Aktif ✓" else "Kasiyer Al (650)") }
            }

            // Shop Expansions
            Text("Dükkan Kat & Alan Genişletme", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    enabled = !state.player.backroomUnlocked,
                    onClick = { vm.unlockShopExtension(false) },
                    modifier = Modifier.weight(1f)
                ) { Text(if (state.player.backroomUnlocked) "Arka Oda Açık ✓" else "Arka Vitrin (600)") }
                OutlinedButton(
                    enabled = !state.player.upstairsUnlocked,
                    onClick = { vm.unlockShopExtension(true) },
                    modifier = Modifier.weight(1f)
                ) { Text(if (state.player.upstairsUnlocked) "Üst Kat Açık ✓" else "Üst Kat (900)") }
            }

            // Zincir Market Şubeleri & İşçi Yönetimi
            val totalChainGoldPerMin = com.example.game.model.CityAndChainCatalog.chainBranches.sumOf { def ->
                val st = state.chainBranches.firstOrNull { it.id == def.id } ?: return@sumOf 0
                com.example.game.model.CityAndChainCatalog.branchGoldPerMinute(def, st)
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Zincir Market İmparatorluğu & İşçi İstihdamı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Açık Şube: ${state.chainBranches.size} / ${com.example.game.model.CityAndChainCatalog.chainBranches.size} • Pasif Gelir: +$totalChainGoldPerMin Altın/dk",
                        style = MaterialTheme.typography.labelMedium,
                        color = LeafEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            com.example.game.model.CityAndChainCatalog.chainBranches.forEach { def ->
                val ownedState = state.chainBranches.firstOrNull { it.id == def.id }
                val cityTitle = com.example.game.model.CityAndChainCatalog.cityById(def.cityId).name
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (ownedState != null) LeafEmerald.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${def.name} ($cityTitle)", fontWeight = FontWeight.Bold)
                                Text(def.districtLabel, style = MaterialTheme.typography.labelSmall, color = LagoonTeal)
                                Text(def.description, style = MaterialTheme.typography.bodySmall)
                            }
                            if (ownedState == null) {
                                Button(
                                    enabled = state.player.creativeMode || state.player.gold >= def.purchasePrice,
                                    onClick = { vm.buyChainBranch(def.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                    modifier = Modifier.testTag("buy_branch_${def.id}")
                                ) {
                                    Text(if (state.player.creativeMode) "Aç (∞)" else "Satın Al (${def.purchasePrice})")
                                }
                            } else {
                                val gpm = com.example.game.model.CityAndChainCatalog.branchGoldPerMinute(def, ownedState)
                                val upCost = com.example.game.model.CityAndChainCatalog.branchUpgradeCost(def, ownedState.level)
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Sv.${ownedState.level}/5 • +$gpm Altın/dk", fontWeight = FontWeight.Bold, color = LeafEmerald, style = MaterialTheme.typography.labelMedium)
                                    if (ownedState.level < 5) {
                                        OutlinedButton(
                                            enabled = state.player.creativeMode || state.player.gold >= upCost,
                                            onClick = { vm.upgradeChainBranch(def.id) },
                                            modifier = Modifier.testTag("upgrade_branch_${def.id}")
                                        ) {
                                            Text("Yükselt (${if (state.player.creativeMode) "∞" else upCost})")
                                        }
                                    } else {
                                        Text("Maks. Seviye ✓", style = MaterialTheme.typography.labelSmall, color = HoneyAmber, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (ownedState != null) {
                            Text("Şube İşçileri (Maks. 6 / rol):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                com.example.game.model.BranchWorkerRole.entries.forEach { role ->
                                    val count = ownedState.workers[role] ?: 0
                                    OutlinedButton(
                                        enabled = count < 6 && (state.player.creativeMode || state.player.gold >= role.hireCost),
                                        onClick = { vm.hireBranchWorker(def.id, role) },
                                        modifier = Modifier.testTag("hire_worker_${def.id}_${role.name}")
                                    ) {
                                        Text("${role.title} ($count/6) +${role.passiveGoldPerMin} • ${if (state.player.creativeMode) "∞" else role.hireCost}")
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
fun AlbumAndQuestsSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    isAlbumMode: Boolean,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val unlocked = state.player.albumUnlockedCsv.split(",").filter { it.isNotBlank() }.toSet()
    val quests = vm.parseQuests(state.player.questsStateCsv)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isAlbumMode) "Tür & Mutasyon Albümü" else "Günlük Görevler & 28 Günlük Takvim", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }

            if (isAlbumMode) {
                DailyNatureBannerCard(
                    card = state.dailyNatureCard,
                    onRefresh = { vm.refreshOnlineShowcase() }
                )
                Text("Açılan 7-Gün Sağlıklı Kartlar: ${unlocked.size} / 80+ • Canlı Vikipedi & iNaturalist Ansiklopedisi", style = MaterialTheme.typography.bodyMedium, color = LagoonTeal, fontWeight = FontWeight.Bold)
                Text("Kuş Türleri (${SpeciesCatalog.birdSpecies.size})", style = MaterialTheme.typography.titleMedium)
                SpeciesCatalog.birdSpecies.forEach { sp ->
                    val owned = state.creatures.any { it.speciesId == sp.id }
                    OnlineSpeciesFactCard(
                        speciesId = sp.id,
                        displayTitle = "${sp.name} ${if (owned) "✓ Sende Var" else ""}",
                        isFish = false,
                        fallbackColor = Color(0xFF43A047),
                        onlineSpecies = state.onlineSpecies,
                        onRequestInfo = { vm.loadOnlineSpeciesInfo(it) }
                    )
                }
                Text("Balık & Omurgasız Türleri (${SpeciesCatalog.fishSpecies.size})", style = MaterialTheme.typography.titleMedium)
                SpeciesCatalog.fishSpecies.forEach { sp ->
                    val owned = state.creatures.any { it.speciesId == sp.id }
                    OnlineSpeciesFactCard(
                        speciesId = sp.id,
                        displayTitle = "${sp.name} ${if (owned) "✓ Sende Var" else ""}",
                        isFish = true,
                        fallbackColor = Color(0xFF00ACC1),
                        onlineSpecies = state.onlineSpecies,
                        onRequestInfo = { vm.loadOnlineSpeciesInfo(it) }
                    )
                }
            } else {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("28 Günlük Kasaba Takvimi: Gün ${state.player.calendarDay} / 28", fontWeight = FontWeight.Bold)
                        Text("Haftanın Kuşu: ${SpeciesCatalog.birdById(state.player.weeklyBirdId).name} • Haftanın Balığı: ${SpeciesCatalog.fishById(state.player.weeklyFishId).name}")
                        val weatherLine = state.liveWeather?.let {
                            "Canlı Hava: ${it.labelTr} (${it.tempC.roundToInt()}°C • Nem %${it.humidityPercent} • Rüzgar ${it.windKmh.roundToInt()} km/s)"
                        } ?: "Hava Durumu: ${state.player.weather}"
                        Text("$weatherLine • Çay Bahçesi Bonusu her zaman açık!")
                    }
                }

                quests.forEach { q ->
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(q.title, fontWeight = FontWeight.Bold)
                                Text("${q.progress}/${q.targetCount} • Ödül: ${q.rewardGold} Altın", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                enabled = q.progress >= q.targetCount && !q.claimed,
                                onClick = { vm.claimQuest(q.id) }
                            ) {
                                Text(if (q.claimed) "Alındı" else "Ödülü Al")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PoliceEncounterSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    val arrest = state.lastArrestSummary
    val officer = state.activePolice
    BackHandler {
        if (arrest != null) vm.dismissArrestSummary() else onDismiss()
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 14.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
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
                    .background(
                        Brush.horizontalGradient(
                            if (arrest != null) {
                                listOf(Color(0xFF7B1624), Color(0xFF1A2948))
                            } else {
                                listOf(Color(0xFF0E254D), Color(0xFF1B4F72))
                            }
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (arrest != null) Icons.Rounded.AccountBalance else Icons.Rounded.LocalPolice,
                                contentDescription = null,
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (arrest != null) "KARAKOL & VERGİ CEZA TUTANAĞI" else "MALİYE POLİSİ DENETİMİ",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = arrest?.officerName ?: officer?.let { "${it.officerName} • ${it.rankTitle}" } ?: "Resmi Denetim",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(
                        onClick = { if (arrest != null) vm.dismissArrestSummary() else onDismiss() }
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            if (arrest != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AlertCrimson.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(arrest.message, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("• Ödenmemiş Vergi: ${arrest.taxOwed} Altın")
                        Text("• Kesilen Polis Para Cezası: ${arrest.fineApplied} Altın")
                        Text("• Kasadan Tahsil Edilen: ${arrest.cashSeized} Altın")
                        if (arrest.remainingDebt > 0) {
                            Text("• Kalan Belediye Ceza Borcu: ${arrest.remainingDebt} Altın (Dükkan Yönetiminden ödenebilir)", color = AlertCrimson, fontWeight = FontWeight.Bold)
                        }
                        Text("• İtibar Kaybı: -${arrest.reputationLost} • Dükkan 1 gün kapatıldı, ertesi sabah serbestsiniz.")
                    }
                }
                Button(
                    onClick = { vm.dismissArrestSummary() },
                    modifier = Modifier.fillMaxWidth().testTag("dismiss_arrest_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal)
                ) {
                    Text("Anlaşıldı — Dükkanıma Dön")
                }
            } else if (officer != null) {
                val totalDue = state.player.taxDue + state.player.policeFineDue + officer.fineAmount
                val canAfford = state.player.creativeMode || state.player.gold >= totalDue
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Gerekçe: ${officer.reason}", fontWeight = FontWeight.Bold)
                        Text("• Vergi Borcu: ${state.player.taxDue} Altın")
                        if (state.player.policeFineDue > 0) {
                            Text("• Önceki Ceza Bakiyesi: ${state.player.policeFineDue} Altın")
                        }
                        Text("• Gecikme Para Cezası: +${officer.fineAmount} Altın", color = AlertCrimson, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Toplam Ödeme: $totalDue Altın (Kasanız: ${state.player.gold} Altın)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Button(
                    enabled = canAfford,
                    onClick = { vm.payAllTaxesAndFines() },
                    modifier = Modifier.fillMaxWidth().testTag("pay_police_tax_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald)
                ) {
                    Text(
                        if (canAfford) "Vergi + Para Cezasını Öde ($totalDue Altın)"
                        else "Kasa Yetersiz ($totalDue Altın gerekli)"
                    )
                }
                OutlinedButton(
                    onClick = { vm.executePoliceArrest(autoCaught = false) },
                    modifier = Modifier.fillMaxWidth().testTag("surrender_police_btn")
                ) {
                    Text("Ödeyemiyorum — Polis Cezasını & Karakolu Kabul Et", color = AlertCrimson)
                }
            } else {
                Text("Şu an aktif bir polis denetimi yok. Vergilerinizi Dükkan Yönetimi panelinden ödeyebilirsiniz.")
            }
        }
    }
}

