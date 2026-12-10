package com.example.game.model

import kotlin.math.roundToInt

object CityAndChainCatalog {

    val playableCities: List<PlayableCityDef> = listOf(
        PlayableCityDef(
            id = "MERKEZ",
            name = "Marmara Merkez",
            countryLabel = "Türkiye",
            climateLabel = "Mevsimsel Sahil",
            marketBonusPct = 0,
            cargoBonusMultiplier = 1.0f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.0f,
            skyTintG = 1.0f,
            skyTintB = 1.0f,
            groundTintR = 1.0f,
            groundTintG = 1.0f,
            groundTintB = 1.0f,
            description = "Ana dükkanının, polis karakolunun ve uluslararası havalimanının yer aldığı başkent bölgesi.",
            seaWorldX = 0f,
            seaWorldZ = 0f
        ),
        PlayableCityDef(
            id = "IZMIR",
            name = "İzmir Kordon",
            countryLabel = "Türkiye (Ege)",
            climateLabel = "Ilıman Ege Esintisi",
            marketBonusPct = 22,
            cargoBonusMultiplier = 1.22f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.96f,
            skyTintG = 1.04f,
            skyTintB = 1.08f,
            groundTintR = 1.04f,
            groundTintG = 1.01f,
            groundTintB = 0.92f,
            description = "Ege'nin kuş pazarı merkezi. Ötücü kuş ve kargo sözleşmelerinde +%22 ekstra kazanç.",
            seaWorldX = -380f,
            seaWorldZ = 340f
        ),
        PlayableCityDef(
            id = "ANTALYA",
            name = "Antalya Tropik",
            countryLabel = "Türkiye (Akdeniz)",
            climateLabel = "Güneşli Tropikal",
            marketBonusPct = 35,
            cargoBonusMultiplier = 1.35f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.06f,
            skyTintG = 1.02f,
            skyTintB = 0.94f,
            groundTintR = 1.08f,
            groundTintG = 1.02f,
            groundTintB = 0.85f,
            description = "Tropikal papağan ve mercan akvaryumu turistlerinin akın ettiği güney kıyı kenti.",
            seaWorldX = 380f,
            seaWorldZ = 340f
        ),
        PlayableCityDef(
            id = "TOKYO",
            name = "Tokyo Akua-Körfez",
            countryLabel = "Japonya",
            climateLabel = "Zen Sahil Sisli",
            marketBonusPct = 55,
            cargoBonusMultiplier = 1.55f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.94f,
            skyTintG = 0.98f,
            skyTintB = 1.12f,
            groundTintR = 0.92f,
            groundTintG = 0.96f,
            groundTintB = 1.05f,
            description = "Dünyanın en yüksek bütçeli Koi, Oranda ve Aksolotl koleksiyonerleri (+%55 gelir).",
            seaWorldX = 760f,
            seaWorldZ = 520f
        ),
        PlayableCityDef(
            id = "MIAMI",
            name = "Miami Resif",
            countryLabel = "ABD",
            climateLabel = "Palmiye Turkuazı",
            marketBonusPct = 68,
            cargoBonusMultiplier = 1.68f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.92f,
            skyTintG = 1.06f,
            skyTintB = 1.10f,
            groundTintR = 1.06f,
            groundTintG = 1.04f,
            groundTintB = 0.90f,
            description = "Resif mercanları ve büyük Ara papağanı ticaretinde dev kargo ödülleri (+%68).",
            seaWorldX = -760f,
            seaWorldZ = 520f
        ),
        PlayableCityDef(
            id = "DUBAI",
            name = "Dubai Altın Körfez",
            countryLabel = "BAE",
            climateLabel = "Altın Çöl Güneşi",
            marketBonusPct = 90,
            cargoBonusMultiplier = 1.90f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.12f,
            skyTintG = 1.00f,
            skyTintB = 0.84f,
            groundTintR = 1.16f,
            groundTintG = 1.02f,
            groundTintB = 0.78f,
            description = "VIP altın kafes ve nadir mutasyon koleksiyonerlerinin başkenti (+%90 gelir).",
            seaWorldX = 0f,
            seaWorldZ = 720f
        )
    )

    val chainBranches: List<ChainBranchDef> = listOf(
        ChainBranchDef(
            id = "branch_park_kiosk",
            name = "Merkez Park Kuş Evi Şubesi",
            cityId = "MERKEZ",
            districtLabel = "Merkez Göl Parkı (-22, -56)",
            purchasePrice = 950,
            baseGoldPerMin = 42,
            worldX = -22.0f,
            worldZ = -56.0f,
            accentHex = 0xFF26A69A,
            description = "Göl kenarı yürüyüşçülerine yem ve yavru kuş sunan 2 katlı şirin şube."
        ),
        ChainBranchDef(
            id = "branch_villa_corner",
            name = "Kuzey Villalar Akvaryum Butiği",
            cityId = "MERKEZ",
            districtLabel = "Kuzey Villa Mahallesi (14, -104)",
            purchasePrice = 1450,
            baseGoldPerMin = 62,
            worldX = 14.0f,
            worldZ = -104.0f,
            accentHex = 0xFFFFB300,
            description = "Villa sahiplerine tasarım akvaryum ve el beslemesi papağan satan VIP şube."
        ),
        ChainBranchDef(
            id = "branch_logistics_hub",
            name = "Lojistik Merkezi Toptan Şubesi",
            cityId = "MERKEZ",
            districtLabel = "Kargo & Lojistik Merkezi (78, -56)",
            purchasePrice = 2100,
            baseGoldPerMin = 90,
            worldX = 78.0f,
            worldZ = -56.0f,
            accentHex = 0xFFE65100,
            description = "Şehirler arası kargoların toplandığı büyük toptan dağıtım marketi."
        ),
        ChainBranchDef(
            id = "branch_east_plaza",
            name = "Doğu Gökdelen Flagship Market",
            cityId = "MERKEZ",
            districtLabel = "Doğu Gökdelen Meydanı (136, -54)",
            purchasePrice = 3200,
            baseGoldPerMin = 135,
            worldX = 136.0f,
            worldZ = -54.0f,
            accentHex = 0xFF5E35B1,
            description = "İş kulelerinin ortasında parlayan prestijli cam cepheli amiral şubesi."
        ),
        ChainBranchDef(
            id = "branch_izmir_kordon",
            name = "İzmir Kordon Pet & Kuş Marketi",
            cityId = "IZMIR",
            districtLabel = "İzmir Kordon (-22, -56)",
            purchasePrice = 3800,
            baseGoldPerMin = 165,
            worldX = -22.0f,
            worldZ = -56.0f,
            accentHex = 0xFF00897B,
            description = "Uçakla ulaşılan İzmir şubeniz; Ege bölgesinin kuş merkezi!"
        ),
        ChainBranchDef(
            id = "branch_antalya_marina",
            name = "Antalya Tropikal Voliyer Marketi",
            cityId = "ANTALYA",
            districtLabel = "Antalya Sahil (78, -56)",
            purchasePrice = 4600,
            baseGoldPerMin = 205,
            worldX = 78.0f,
            worldZ = -56.0f,
            accentHex = 0xFFFB8C00,
            description = "Akdeniz güneşinde turistlere tropikal papağan sergileyen büyük şube."
        ),
        ChainBranchDef(
            id = "branch_tokyo_koi",
            name = "Tokyo Koi & Zen Akua Galerisi",
            cityId = "TOKYO",
            districtLabel = "Tokyo Körfez (136, -54)",
            purchasePrice = 6200,
            baseGoldPerMin = 280,
            worldX = 136.0f,
            worldZ = -54.0f,
            accentHex = 0xFF1E88E5,
            description = "Şampiyon Koi ve nadir su bitkileri ihraç eden uluslararası Japon şubesi."
        ),
        ChainBranchDef(
            id = "branch_dubai_vip",
            name = "Dubai Altın Kafes VIP Plaza",
            cityId = "DUBAI",
            districtLabel = "Dubai VIP Meydan (136, -54)",
            purchasePrice = 8900,
            baseGoldPerMin = 420,
            worldX = 136.0f,
            worldZ = -54.0f,
            accentHex = 0xFFD4AF37,
            description = "Küresel zincir imparatorluğunun zirvesindeki ultra lüks Dubai şubesi!"
        )
    )

    fun cityById(id: String): PlayableCityDef =
        playableCities.firstOrNull { it.id == id } ?: playableCities.first()

    fun branchById(id: String): ChainBranchDef? =
        chainBranches.firstOrNull { it.id == id }

    fun branchGoldPerMinute(def: ChainBranchDef, state: ChainBranchState): Int {
        val levelMult = 1f + (state.level - 1) * 0.35f
        val workerGold = state.workers.entries.sumOf { (role, count) ->
            role.passiveGoldPerMin * count
        }
        return ((def.baseGoldPerMin + workerGold) * levelMult).roundToInt()
    }

    fun branchUpgradeCost(def: ChainBranchDef, currentLevel: Int): Int =
        (def.purchasePrice * (0.55f + currentLevel * 0.35f)).roundToInt()

    fun encodeBranches(list: List<ChainBranchState>): String {
        if (list.isEmpty()) return ""
        return list.joinToString(";;") { st ->
            val wCsv = st.workers.entries
                .filter { it.value > 0 }
                .joinToString(",") { "${it.key.name}:${it.value}" }
            "${st.id}|${st.level}|${st.totalEarnedGold}|$wCsv"
        }
    }

    fun decodeBranches(raw: String): List<ChainBranchState> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val parts = row.split("|")
            if (parts.size < 3) return@mapNotNull null
            val id = parts[0].trim()
            if (branchById(id) == null) return@mapNotNull null
            val lv = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 5)
            val earned = (parts[2].toIntOrNull() ?: 0).coerceAtLeast(0)
            val workers = mutableMapOf<BranchWorkerRole, Int>()
            if (parts.size >= 4 && parts[3].isNotBlank()) {
                parts[3].split(",").forEach { token ->
                    val kv = token.split(":")
                    if (kv.size == 2) {
                        val role = runCatching { BranchWorkerRole.valueOf(kv[0].trim()) }.getOrNull()
                        val count = (kv[1].toIntOrNull() ?: 0).coerceIn(0, 6)
                        if (role != null && count > 0) workers[role] = count
                    }
                }
            }
            ChainBranchState(id = id, level = lv, workers = workers, totalEarnedGold = earned)
        }
    }
}
