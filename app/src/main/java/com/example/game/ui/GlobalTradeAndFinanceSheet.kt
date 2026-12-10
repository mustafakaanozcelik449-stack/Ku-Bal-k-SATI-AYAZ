package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.SpeciesCatalog
import com.example.game.model.VehicleType
import com.example.game.model.WorldActivitiesCatalog
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.roundToInt

@Composable
fun GlobalTradeAndFinanceSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tab by remember { mutableIntStateOf(0) }
    var exportCountryCode by remember { mutableStateOf("JP") }

    val ownedVehicles = remember(state.player.ownedVehiclesCsv) {
        WorldViewModel.parseOwnedVehicles(state.player.ownedVehiclesCsv)
    }
    val bestVehicle = remember(state.player.activeVehicle, ownedVehicles) {
        state.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: ownedVehicles.maxByOrNull { it.cargoBonus }
            ?: VehicleType.NONE
    }
    val stocks = remember(state.player.stocksCsv) {
        WorldActivitiesCatalog.parseStocks(state.player.stocksCsv)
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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0E345A), Color(0xFF127C77))))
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
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Dış Ticaret, Şehir Bankası & Borsa",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Nakit: ${state.player.gold} Altın • Banka: ${state.player.bankSavings} • Kredi Borcu: ${state.player.loanDebt}",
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

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text("Ülkeler Arası Ticaret (${state.player.tradeDealsDone})") },
                    leadingIcon = { Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_intl_trade")
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text("Şehir Bankası & Kredi") },
                    leadingIcon = { Icon(Icons.Rounded.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_city_bank")
                )
                FilterChip(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    label = { Text("Canlı Borsa (${stocks.sumOf { it.ownedShares }} Lot)") },
                    leadingIcon = { Icon(Icons.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_stock_market")
                )
            }

            when (tab) {
                0 -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LagoonTeal.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Filo Gücü: ${bestVehicle.title} (${if (bestVehicle.isAircraft) "Hava Kargosu Hız + Prim Aktif!" else "Kara/Liman Taşıması"})",
                                fontWeight = FontWeight.Bold,
                                color = LagoonTeal
                            )
                            Text(
                                text = "Uçak, helikopter veya ağır TIR sahibi olunca ülkeler arası teslimatlar çok daha hızlı ve kârlı olur.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (state.activeShipments.isNotEmpty()) {
                        Text("Yoldaki Uluslararası Sevkiyatlar (${state.activeShipments.size}/4):", fontWeight = FontWeight.Bold)
                        state.activeShipments.forEach { sh ->
                            val frac = (sh.progressSec / sh.totalDurationSec).coerceIn(0f, 1f)
                            val rem = (sh.totalDurationSec - sh.progressSec).coerceAtLeast(0f).roundToInt()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = HoneyAmber.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, HoneyAmber.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(sh.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text("+${sh.expectedPayoutGold} Altın", color = LeafEmerald, fontWeight = FontWeight.Bold)
                                    }
                                    Text("${sh.vehicleUsedTitle} • Varışa ${rem}sn", style = MaterialTheme.typography.bodySmall)
                                    LinearProgressIndicator(
                                        progress = { frac },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                }
                            }
                        }
                    }

                    Text("8 Ticaret Ortağı Ülke (Günlük Kur Değişir):", fontWeight = FontWeight.Bold)
                    WorldActivitiesCatalog.internationalPartners.forEach { partner ->
                        val market = WorldActivitiesCatalog.countryMarketMultiplier(partner.code, state.player.dayCount)
                        val marketPct = ((market - 1f) * 100f).roundToInt()
                        val estGold = WorldActivitiesCatalog.computeIntlProfit(partner, bestVehicle, state.player.dayCount)
                        val estSec = WorldActivitiesCatalog.computeIntlDurationSec(partner, bestVehicle).roundToInt()
                        val canAfford = state.player.gold >= partner.importCostGold || state.player.creativeMode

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
                                    Text("[${partner.code}] ${partner.countryName}", fontWeight = FontWeight.Bold)
                                    Text("${partner.hubCity} • ${partner.exportTitle}", style = MaterialTheme.typography.bodySmall)
                                    val sign = if (marketPct >= 0) "+$marketPct%" else "$marketPct%"
                                    Text(
                                        text = "Kur: $sign • Gümrük %${(partner.customsRate * 100).roundToInt()} • Hava Prim x${partner.airBonusMultiplier}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LagoonTeal
                                    )
                                    Text(
                                        text = "Sermaye: ${partner.importCostGold} Altın → Tahmini: $estGold Altın (${estSec}sn)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LeafEmerald,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    enabled = canAfford && state.activeShipments.size < 4,
                                    onClick = { vm.launchIntlShipment(partner.code) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SunlitTerracotta),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("launch_intl_${partner.code}")
                                ) {
                                    Text("Gönder")
                                }
                            }
                        }
                    }

                    if (state.creatures.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Dükkandan Ülkelere Canlı İhracat Et:", fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WorldActivitiesCatalog.internationalPartners.forEach { p ->
                                FilterChip(
                                    selected = exportCountryCode == p.code,
                                    onClick = { exportCountryCode = p.code },
                                    label = { Text("${p.code} (${if (p.preferredKind == CreatureKind.BIRD) "Kuş" else "Balık"})") }
                                )
                            }
                        }
                        state.creatures.take(8).forEach { cr ->
                            val spName = if (cr.kind == CreatureKind.BIRD) {
                                SpeciesCatalog.birdById(cr.speciesId).name
                            } else {
                                SpeciesCatalog.fishById(cr.speciesId).name
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${cr.name} ($spName)", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = "${if (cr.kind == CreatureKind.BIRD) "Kuş" else "Balık"} • Sağlık %${cr.health.roundToInt()}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { vm.exportCreatureIntl(exportCountryCode, cr.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("$exportCountryCode'ye İhraç Et")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LeafEmerald.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, LeafEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Vadeli Tasarruf Hesabı (+%8 Günlük Faiz)", fontWeight = FontWeight.Bold, color = LeafEmerald)
                            Text("Mevcut Birikim: ${state.player.bankSavings} Altın • Her yeni günde otomatik +%8 faiz eklenir.")
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(onClick = { vm.depositBank(100) }, modifier = Modifier.minimumInteractiveComponentSize().testTag("bank_dep_100")) {
                                    Text("+100 Yatır")
                                }
                                Button(onClick = { vm.depositBank(500) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                    Text("+500 Yatır")
                                }
                                OutlinedButton(onClick = { vm.withdrawBank(100) }, modifier = Modifier.minimumInteractiveComponentSize().testTag("bank_wdr_100")) {
                                    Text("100 Çek")
                                }
                                OutlinedButton(onClick = { vm.withdrawBank(state.player.bankSavings) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                    Text("Tümünü Çek")
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (state.player.loanDebt > 0) AlertCrimson.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val maxDebt = 4000 + state.player.level * 1200
                            Text("Ticari İşletme Kredisi (Günlük %10 Faiz)", fontWeight = FontWeight.Bold)
                            Text("Güncel Borç: ${state.player.loanDebt} / $maxDebt Altın • Filo ve ticaret yatırımları için anında kredi kullan.")
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { vm.takeLoan(500) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("take_loan_500")
                                ) {
                                    Text("500 Altın Kredi Al")
                                }
                                Button(
                                    onClick = { vm.takeLoan(1500) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("1500 Altın Kredi Al")
                                }
                                if (state.player.loanDebt > 0) {
                                    Button(
                                        onClick = { vm.repayLoan(500) },
                                        colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("500 Borç Öde")
                                    }
                                    OutlinedButton(
                                        onClick = { vm.repayLoan(state.player.loanDebt) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("Borcu Kapat")
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    Text(
                        text = "Şehir Menkul Kıymetler Borsası • Fiyatlar her gün değişir, ucuza toplayıp yükselince sat!",
                        style = MaterialTheme.typography.bodySmall
                    )
                    stocks.forEach { st ->
                        val delta = st.price - st.prevPrice
                        val up = delta >= 0
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${st.symbol} • ${st.name}", fontWeight = FontWeight.Bold)
                                        Text("Elindeki Lot: ${st.ownedShares} (Değer: ${st.ownedShares * st.price} Altın)", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(
                                            if (up) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                                            contentDescription = null,
                                            tint = if (up) LeafEmerald else AlertCrimson,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "${st.price} Altın (${if (delta >= 0) "+$delta" else "$delta"})",
                                            color = if (up) LeafEmerald else AlertCrimson,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        enabled = state.player.gold >= st.price || state.player.creativeMode,
                                        onClick = { vm.buyStock(st.symbol, 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_stock_${st.symbol}")
                                    ) {
                                        Text("1 Lot Al (${st.price})")
                                    }
                                    Button(
                                        enabled = state.player.gold >= st.price * 5 || state.player.creativeMode,
                                        onClick = { vm.buyStock(st.symbol, 5) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("5 Lot Al")
                                    }
                                    if (st.ownedShares > 0) {
                                        OutlinedButton(
                                            onClick = { vm.sellStockAll(st.symbol) },
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("sell_stock_${st.symbol}")
                                        ) {
                                            Text("Tümünü Sat (+${st.ownedShares * st.price})")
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
