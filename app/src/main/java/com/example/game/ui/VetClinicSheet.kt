package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.CreatureEntity
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.DiseaseType
import com.example.game.model.SpeciesCatalog
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import kotlin.math.roundToInt

@Composable
fun VetClinicSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val sickCount = remember(state.creatures) {
        state.creatures.count { it.disease != DiseaseType.NONE }
    }
    val starvingCount = remember(state.creatures) {
        state.creatures.count { it.unfedHours >= 24f }
    }
    val needyCount = remember(state.creatures) {
        state.creatures.count { it.disease != DiseaseType.NONE || it.unfedHours >= 18f || it.health < 85f }
    }
    val sortedPatients = remember(state.creatures) {
        state.creatures.sortedWith(
            compareByDescending<CreatureEntity> { it.disease != DiseaseType.NONE }
                .thenByDescending { it.unfedHours >= 24f }
                .thenBy { it.health }
        )
    }
    val habTitles = remember(state.habitats) {
        state.habitats.associate { it.id to it.title }
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Clinic Header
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
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(LeafEmerald.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            Icons.Rounded.LocalHospital,
                            contentDescription = "Veteriner Kliniği",
                            tint = LeafEmerald,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            "Veteriner Kliniği — Dr. Selin",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "7/24 Kuş & Akvaryum Sağlığı • Altın: ${if (state.player.creativeMode) "∞" else state.player.gold} • İlaç Stoğu: ${state.player.medicineCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_vet_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                }
            }

            // Two-Column Landscape Layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Column: Clinic Overview & Bulk Care Actions
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Klinik Sağlık Özeti", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VetStatChip("Hasta", "$sickCount", if (sickCount > 0) AlertCrimson else LeafEmerald, Modifier.weight(1f))
                                VetStatChip("1+ Gün Aç", "$starvingCount", if (starvingCount > 0) AlertCrimson else HoneyAmber, Modifier.weight(1f))
                                VetStatChip("Toplam Canlı", "${state.creatures.size}", LagoonTeal, Modifier.weight(1f))
                            }

                            Button(
                                onClick = { vm.vetHealAndFeedAll() },
                                enabled = needyCount > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("vet_heal_all_btn")
                            ) {
                                Icon(Icons.Rounded.MedicalServices, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (needyCount > 0) {
                                        "Tüm Hasta/Aç Canlıları İyileştir (${needyCount * 20} Altın)"
                                    } else {
                                        "Acil Hasta veya Aç Canlı Yok"
                                    }
                                )
                            }

                            Button(
                                onClick = { vm.vetVitaminPreventiveCheckup() },
                                enabled = state.creatures.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("vet_vitamin_btn")
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Koruyucu Vitamin Kürü (%100 Sağlık • 30 Altın)")
                            }

                            OutlinedButton(
                                onClick = { vm.buySupplyPack(isMillet = false) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("vet_buy_meds_btn")
                            ) {
                                Icon(Icons.Rounded.Medication, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("+5 İlaç Paketi Al (95 Altın)")
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = LagoonTeal.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Dr. Selin'den Bakım Tavsiyesi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = LagoonTeal)
                            Text(
                                "Temiz kafeslerde ve dengeli akvaryumlarda kuş ve balıklar rastgele hastalanmaz. Sadece 1 tam gün (24 saat) yem verilmediğinde veya su/kafes çok kirlendiğinde sağlıkları yavaş yavaş düşmeye başlar; erken tedavi ile kurtarabilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Right Column: Patient List
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Hasta & Kontrol Listesi (${sortedPatients.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (sortedPatients.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Henüz kliniğe getirilecek kuş veya balığınız yok. Toptancıdan ilk canlılarınızı alıp büyüttüğünüzde buradan muayene ettirebilirsiniz.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        sortedPatients.forEach { c ->
                            VetPatientCard(
                                creature = c,
                                habitatName = habTitles[c.habitatId] ?: "Bilinmeyen Alan",
                                onTreat = { vm.vetTreatCreature(c.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VetStatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun VetPatientCard(
    creature: CreatureEntity,
    habitatName: String,
    onTreat: () -> Unit
) {
    val spTitle = if (creature.kind == CreatureKind.BIRD) {
        SpeciesCatalog.birdById(creature.speciesId).name
    } else {
        SpeciesCatalog.fishById(creature.speciesId).name
    }
    val dotCol = if (creature.kind == CreatureKind.BIRD) {
        SpeciesCatalog.morphById(creature.morphOrVariantId).bodyColor
    } else {
        SpeciesCatalog.variantById(creature.morphOrVariantId).primaryColor
    }
    val needsCare = creature.disease != DiseaseType.NONE || creature.unfedHours >= 18f || creature.health < 90f
    val healthRatio = (creature.health / 100f).coerceIn(0f, 1f)
    val healthCol = when {
        creature.health < 45f -> AlertCrimson
        creature.health < 78f -> HoneyAmber
        else -> LeafEmerald
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(dotCol)
                    )
                    Column {
                        Text("${creature.name} • $spTitle", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(habitatName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    "Sağlık %${creature.health.roundToInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = healthCol
                )
            }

            LinearProgressIndicator(
                progress = { healthRatio },
                color = healthCol,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            if (creature.disease != DiseaseType.NONE) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(15.dp))
                    Text(
                        "Hastalık: ${creature.disease.title} (${creature.disease.symptom})",
                        style = MaterialTheme.typography.labelSmall,
                        color = AlertCrimson,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (creature.unfedHours >= 18f) {
                val msg = if (creature.unfedHours >= 24f) {
                    "${creature.unfedHours.roundToInt()} saattir aç! Yavaş yavaş güç kaybediyor."
                } else {
                    "${creature.unfedHours.roundToInt()} saattir aç (1 gün dolunca sağlığı düşer)."
                }
                Text(msg, style = MaterialTheme.typography.labelSmall, color = AlertCrimson, fontWeight = FontWeight.SemiBold)
            }

            if (needsCare) {
                Button(
                    onClick = onTreat,
                    colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("vet_treat_${creature.id}")
                ) {
                    Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Muayene & İyileştir (25 Altın)")
                }
            }
        }
    }
}
