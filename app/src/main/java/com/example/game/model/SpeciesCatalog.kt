package com.example.game.model

import androidx.compose.ui.graphics.Color

object SpeciesCatalog {

    // 24 Bird Species
    val birdSpecies: List<BirdSpecies> = listOf(
        BirdSpecies("budgie", "Muhabbet Kuşu", 95, 1, true, 18f, 28f, 0.85f, false, 1.0f, 1850f, "Neşeli, sosyal ve kısa kelimeleri öğrenebilen klasik kafes kuşu."),
        BirdSpecies("canary", "Kanarya", 140, 1, false, 16f, 26f, 0.82f, false, 0.75f, 2400f, "Berrak ötüşlü; tüy döküm döneminde sessizleşip dinlenir."),
        BirdSpecies("zebra_finch", "Zebra İspinozu", 110, 2, false, 18f, 28f, 0.68f, false, 0.65f, 2800f, "Hızlı hareket eden, sürüyle mutlu yaşayan minik ispinoz."),
        BirdSpecies("diamond_dove", "Elmas Kumru", 195, 2, false, 17f, 28f, 0.84f, false, 0.92f, 1050f, "Kanatlarında beyaz elmas benekleri olan zarif minyatür kumru."),
        BirdSpecies("gouldian", "Gould İspinozu", 280, 4, false, 21f, 29f, 0.74f, false, 0.82f, 2600f, "Gökkuşağı renkli tüyleriyle koleksiyoncuların gözdesi."),
        BirdSpecies("lovebird", "Cennet Papağanı", 240, 3, false, 19f, 28f, 0.92f, false, 0.62f, 2100f, "Eşine son derece bağlı, renkli ve oyuncu mini papağan."),
        BirdSpecies("cockatiel", "Sultan Papağanı", 320, 2, true, 19f, 28f, 1.05f, true, 1.25f, 1650f, "İbiğiyle duygularını belli eden, ıslık ve kelime öğrenen dost."),
        BirdSpecies("canary_gloster", "Gloster Tepeli Kanarya", 260, 3, false, 16f, 26f, 0.84f, true, 0.72f, 2500f, "Klasik şapkalı ibiği ve melodik ötüşüyle sergilerin yıldızı."),
        BirdSpecies("dove", "Kumru", 130, 3, false, 15f, 27f, 1.12f, false, 0.95f, 950f, "Sakin, barışçıl ve yumuşak sesli evcil güvercin türü."),
        BirdSpecies("quail", "Çin Bıldırcını", 120, 4, false, 17f, 28f, 0.80f, false, 0.35f, 1200f, "Kafes veya voliyer tabanında yürüyen sevimli yer kuşu."),
        BirdSpecies("sun_conure", "Güneş Konuru", 480, 3, true, 20f, 29f, 1.02f, false, 1.20f, 1950f, "Alev sarısı ve turuncu tüyleriyle enerji dolu tropikal konur."),
        BirdSpecies("monk_parakeet", "Keşiş Papağanı (Quaker)", 540, 4, true, 18f, 27f, 1.00f, false, 1.12f, 1780f, "Yuva örmeyi seven, çok net kelime taklidi yapan zeki papağan."),
        BirdSpecies("rosella", "Kırmızı Rosella", 460, 4, false, 16f, 27f, 1.06f, false, 1.30f, 2150f, "Kızıl başı ve pullu kanat desenleriyle Avustralya harikası."),
        BirdSpecies("lorikeet", "Gökkuşağı Lori", 620, 5, true, 20f, 28f, 1.04f, false, 1.10f, 2050f, "Nektar seven, baş aşağı asılıp oyun oynayan gökkuşağı papağanı."),
        BirdSpecies("goldfinch", "Saka Kuşu", 290, 5, false, 15f, 25f, 0.76f, false, 0.70f, 2550f, "Kırmızı yüz maskesi ve melodik şakımasıyla ünlü ötücü kuş."),
        BirdSpecies("nightingale", "Bülbül", 420, 6, false, 16f, 26f, 0.80f, false, 0.80f, 2950f, "Akşam ve sabah saatlerinde büyüleyici nağmeler söyler."),
        BirdSpecies("senegal_parrot", "Senegal Papağanı", 790, 6, true, 19f, 27f, 1.08f, false, 0.72f, 1520f, "Sakin mizaçlı, apartmana uyumlu sarı karınlı Afrika papağanı."),
        BirdSpecies("african_grey", "Jako Papağanı", 1150, 7, true, 20f, 27f, 1.32f, false, 0.78f, 1100f, "Üstün zekalı, insan sesini birebir taklit edebilen konuşkan üstat."),
        BirdSpecies("blue_finch", "Mavi İspinoz", 340, 8, false, 19f, 28f, 0.72f, false, 0.72f, 2700f, "Safir mavisi tüyleriyle nadir voliyer incisi."),
        BirdSpecies("cockatoo", "Kakadu", 1350, 9, true, 20f, 28f, 1.40f, true, 0.85f, 1250f, "Gösterişli beyaz tacıyla dans etmeyi ve sevilmeyi seven papağan."),
        BirdSpecies("eclectus", "Eklectus Papağanı", 1600, 10, true, 20f, 28f, 1.30f, false, 0.82f, 1300f, "Erkeği zümrüt yeşili, dişisi yakut kırmızısı nadir papağan."),
        BirdSpecies("umbrella_cockatoo", "Şemsiye Kakadu", 1750, 11, true, 20f, 28f, 1.46f, true, 0.88f, 1180f, "Dev yelpaze tacı açıldığında şemsiyeyi andıran sevgi dolu dev."),
        BirdSpecies("scarlet_macaw", "Kırmızı Ara", 2200, 12, true, 21f, 29f, 1.55f, false, 1.65f, 980f, "Dev kuyruklu, görkemli ve konuşabilen tropikal papağan."),
        BirdSpecies("hyacinth_macaw", "Sümbül Ara", 2850, 15, true, 21f, 29f, 1.68f, false, 1.78f, 920f, "Dünyanın en iri ve en nadir kobalt mavisi ara papağanı.")
    )

    // 44 Genetic Bird Color Morphs
    val birdMorphs: List<BirdMorph> = listOf(
        BirdMorph("classic_green", "Klasik Yeşil", Color(0xFF56B847), Color(0xFF2D6E2E), Color(0xFF9BE066), Color(0xFF3E68D8), Color(0xFFFFD54F), DominanceType.DOMINANT, 1.0f, false),
        BirdMorph("sky_blue", "Gök Mavisi", Color(0xFF42A5F5), Color(0xFF1E65A7), Color(0xFFBCE4FF), Color(0xFF1D4ED8), Color(0xFFFFFFFF), DominanceType.RECESSIVE, 1.25f, false),
        BirdMorph("cobalt", "Kobalt", Color(0xFF2B59C3), Color(0xFF1A3273), Color(0xFF7FA6F7), Color(0xFF102255), Color(0xFFE2E8F0), DominanceType.CO_DOMINANT, 1.45f, true),
        BirdMorph("violet", "Menekşe", Color(0xFF7B4AE2), Color(0xFF4B289B), Color(0xFFC2A7FF), Color(0xFF371B73), Color(0xFFEDE9FE), DominanceType.CO_DOMINANT, 1.9f, true),
        BirdMorph("lilac", "Leylak", Color(0xFFB388EB), Color(0xFF7D5BA6), Color(0xFFE7D6FF), Color(0xFF62428B), Color(0xFFFFF5FA), DominanceType.RECESSIVE, 1.8f, true),
        BirdMorph("lutino", "Lutino (Altın)", Color(0xFFFFD54F), Color(0xFFF4B400), Color(0xFFFFF2B2), Color(0xFFFF6D3F), Color(0xFFFFEA00), DominanceType.SEX_LINKED, 1.65f, true),
        BirdMorph("albino", "Albino (Kar Beyaz)", Color(0xFFFDFBF7), Color(0xFFE6E2D8), Color(0xFFFFFFFF), Color(0xFFFFD6DF), Color(0xFFFFFFFF), DominanceType.RECESSIVE, 2.2f, true),
        BirdMorph("opaline", "Opalin", Color(0xFF4DD0E1), Color(0xFF2B8EA3), Color(0xFFB2F4FA), Color(0xFF0E6478), Color(0xFFFFF59D), DominanceType.SEX_LINKED, 1.55f, true),
        BirdMorph("spangle", "Spangle (Pullu)", Color(0xFF81C784), Color(0xFFF1F8E9), Color(0xFFC8E6C9), Color(0xFF2E7D32), Color(0xFFFFF176), DominanceType.CO_DOMINANT, 1.6f, true),
        BirdMorph("pied", "Parçalı (Pied)", Color(0xFFFFCA28), Color(0xFF388E3C), Color(0xFFFFF8E1), Color(0xFF1B5E20), Color(0xFFFF8F00), DominanceType.RECESSIVE, 1.5f, false),
        BirdMorph("rainbow", "Gökkuşağı", Color(0xFF26C6DA), Color(0xFF7E57C2), Color(0xFFFFEE58), Color(0xFFFF7043), Color(0xFFFFCA28), DominanceType.RECESSIVE, 2.6f, true),
        BirdMorph("red_factor", "Kırmızı Faktör", Color(0xFFE5533D), Color(0xFFA82B19), Color(0xFFFF9E88), Color(0xFF7A180B), Color(0xFFFF7043), DominanceType.CO_DOMINANT, 1.85f, true),
        BirdMorph("cinnamon", "Tarçın", Color(0xFFC68B59), Color(0xFF8C5A32), Color(0xFFF0D4B8), Color(0xFF6B3E1D), Color(0xFFFFE0B2), DominanceType.SEX_LINKED, 1.5f, true),
        BirdMorph("fallow", "Fallow (Kızıl Göz)", Color(0xFFAED581), Color(0xFF9C7A54), Color(0xFFE6EE9C), Color(0xFFD84315), Color(0xFFFFF59D), DominanceType.RECESSIVE, 1.75f, true),
        BirdMorph("greywing", "Gri Kanat", Color(0xFFA5D6A7), Color(0xFF90A4AE), Color(0xFFE8F5E9), Color(0xFF546E7A), Color(0xFFCFD8DC), DominanceType.RECESSIVE, 1.4f, false),
        BirdMorph("yellowface", "Sarı Yüzlü Mavi", Color(0xFF4FC3F7), Color(0xFF2979FF), Color(0xFFB3E5FC), Color(0xFFFFD54F), Color(0xFFFFEE58), DominanceType.DOMINANT, 1.5f, false),
        BirdMorph("black_cheek", "Siyah Yanak", Color(0xFFD7CCC8), Color(0xFF795548), Color(0xFFF5F0EE), Color(0xFF212121), Color(0xFFFF8A65), DominanceType.RECESSIVE, 1.7f, true),
        BirdMorph("whiteface", "Beyaz Yüz", Color(0xFF8D99AE), Color(0xFF5C677D), Color(0xFFEDF2F4), Color(0xFFFFFFFF), Color(0xFFE0E1DD), DominanceType.RECESSIVE, 1.65f, true),
        BirdMorph("ash_grey", "Kül Gri (Jako)", Color(0xFF8E9AAF), Color(0xFF5E6978), Color(0xFFC8D0DC), Color(0xFFEEEEEE), Color(0xFFE63946), DominanceType.DOMINANT, 1.3f, false),
        BirdMorph("gold_canary", "Altın Sarısı", Color(0xFFFFCA28), Color(0xFFE09F1F), Color(0xFFFFF3B0), Color(0xFFFFB703), Color(0xFFFFE169), DominanceType.DOMINANT, 1.15f, false),
        BirdMorph("copper", "Bakır Parlak", Color(0xFFD87A4A), Color(0xFF8C3B1E), Color(0xFFF5B895), Color(0xFF5E210C), Color(0xFFFFAB91), DominanceType.CO_DOMINANT, 1.65f, true),
        BirdMorph("pearl", "İnci Desen", Color(0xFFE0D7C6), Color(0xFFA89F91), Color(0xFFFAF6EE), Color(0xFFFF8A65), Color(0xFFFFF176), DominanceType.SEX_LINKED, 1.55f, true),
        BirdMorph("panda", "Siyah Beyaz Panda", Color(0xFFFAFAFA), Color(0xFF263238), Color(0xFFECEFF1), Color(0xFF102027), Color(0xFFFFFFFF), DominanceType.RECESSIVE, 2.0f, true),
        BirdMorph("chocolate", "Çikolata", Color(0xFF6D4C41), Color(0xFF4E342E), Color(0xFFD7CCC8), Color(0xFF3E2723), Color(0xFFBCAAA4), DominanceType.RECESSIVE, 1.6f, true),
        BirdMorph("silver", "Gümüş", Color(0xFFCFD8DC), Color(0xFF90A4AE), Color(0xFFF5F7FA), Color(0xFF607D8B), Color(0xFFFFFFFF), DominanceType.RECESSIVE, 1.8f, true),
        BirdMorph("emerald", "Zümrüt", Color(0xFF10B981), Color(0xFF047857), Color(0xFFA7F3D0), Color(0xFF065F46), Color(0xFF34D399), DominanceType.CO_DOMINANT, 1.95f, true),
        BirdMorph("turquoise", "Turkuaz", Color(0xFF14B8A6), Color(0xFF0F766E), Color(0xFF99F6E4), Color(0xFF115E59), Color(0xFF5EEAD4), DominanceType.CO_DOMINANT, 1.75f, true),
        BirdMorph("crimson_macaw", "Kızıl Tropik", Color(0xFFE63946), Color(0xFF1D4ED8), Color(0xFFFFCA3A), Color(0xFFFFF1E6), Color(0xFFD62828), DominanceType.DOMINANT, 1.4f, false),
        BirdMorph("blue_gold", "Mavi & Altın", Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFFFACC15), Color(0xFFFFFBEB), Color(0xFF22C55E), DominanceType.CO_DOMINANT, 1.7f, false),
        BirdMorph("sapphire", "Safir Parıltı", Color(0xFF2563EB), Color(0xFF1E3A8A), Color(0xFF93C5FD), Color(0xFF172554), Color(0xFF60A5FA), DominanceType.RECESSIVE, 2.1f, true),
        BirdMorph("peachface", "Şeftali Yüzlü", Color(0xFF65A30D), Color(0xFF3F6212), Color(0xFFBEF264), Color(0xFFFB7185), Color(0xFFF43F5E), DominanceType.DOMINANT, 1.35f, false),
        BirdMorph("pastel", "Pastel Şeker", Color(0xFFF9A8D4), Color(0xFFA5B4FC), Color(0xFFFDF2F8), Color(0xFFF472B6), Color(0xFFFDE68A), DominanceType.RECESSIVE, 2.3f, true),
        BirdMorph("crested_white", "Taçlı Beyaz", Color(0xFFFFFFFF), Color(0xFFF1F5F9), Color(0xFFFFFFFF), Color(0xFFFFCBD1), Color(0xFFFACC15), DominanceType.DOMINANT, 1.6f, false),
        BirdMorph("charcoal", "Kömür Antrasit", Color(0xFF374151), Color(0xFF1F2937), Color(0xFF6B7280), Color(0xFF111827), Color(0xFF9CA3AF), DominanceType.RECESSIVE, 2.0f, true),
        BirdMorph("strawberry", "Çilek İspinoz", Color(0xFFE11D48), Color(0xFF881337), Color(0xFFFDA4AF), Color(0xFFFFF1F2), Color(0xFFFB7185), DominanceType.CO_DOMINANT, 2.15f, true),
        BirdMorph("starlight", "Yıldızlı Mutasyon", Color(0xFF4338CA), Color(0xFF312E81), Color(0xFFE0E7FF), Color(0xFFFDE047), Color(0xFF38BDF8), DominanceType.RECESSIVE, 2.8f, true),
        BirdMorph("cobalt_spangle", "Kobalt Pullu", Color(0xFF2563EB), Color(0xFFE0F2FE), Color(0xFFBFDBFE), Color(0xFF1E40AF), Color(0xFFFFFFFF), DominanceType.CO_DOMINANT, 1.95f, true),
        BirdMorph("sunburst_gold", "Güneş Patlaması", Color(0xFFF59E0B), Color(0xFFEA580C), Color(0xFFFEF08A), Color(0xFFDC2626), Color(0xFFFACC15), DominanceType.DOMINANT, 1.85f, true),
        BirdMorph("crimson_wing", "Kızıl Kanat", Color(0xFF22C55E), Color(0xFFDC2626), Color(0xFFBBF7D0), Color(0xFFF97316), Color(0xFFEF4444), DominanceType.CO_DOMINANT, 2.05f, true),
        BirdMorph("mint_opaline", "Nane Opalin", Color(0xFF34D399), Color(0xFF6EE7B7), Color(0xFFECFDF5), Color(0xFF047857), Color(0xFFA7F3D0), DominanceType.SEX_LINKED, 1.75f, true),
        BirdMorph("harlequin", "Alacalı Harlequin", Color(0xFFFB923C), Color(0xFF0284C7), Color(0xFFFEF08A), Color(0xFF1E293B), Color(0xFFF43F5E), DominanceType.RECESSIVE, 2.4f, true),
        BirdMorph("royal_indigo", "Kraliyet İndigo", Color(0xFF3730A3), Color(0xFF1E1B4B), Color(0xFF818CF8), Color(0xFFFBBF24), Color(0xFF38BDF8), DominanceType.CO_DOMINANT, 2.35f, true),
        BirdMorph("apricot_creme", "Kayısı Krem", Color(0xFFFDBA74), Color(0xFFFB923C), Color(0xFFFFF7ED), Color(0xFFF43F5E), Color(0xFFFDE047), DominanceType.RECESSIVE, 1.7f, true),
        BirdMorph("obsidian_flare", "Obsidiyen Alev", Color(0xFF18181B), Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFACC15), Color(0xFFDC2626), DominanceType.RECESSIVE, 2.95f, true)
    )

    // 32 Fish & Aquatic Invertebrate Species
    val fishSpecies: List<FishSpecies> = listOf(
        FishSpecies("guppy", "Lepistes", 45, 1, 20, 22f, 28f, 6.8f, 7.8f, FishTemperament.PEACEFUL, 1, false, true, 0.72f, 1.35f, "Renkli yelpaze kuyruklu, hızlı üreyen canlı doğuran."),
        FishSpecies("platy", "Plati", 50, 1, 30, 21f, 27f, 7.0f, 8.0f, FishTemperament.PEACEFUL, 2, false, true, 0.78f, 0.95f, "Dayanıklı, barışçıl ve canlı mercan renkli canlı doğuran."),
        FishSpecies("betta", "Beta (Siyam Dövüşçüsü)", 140, 1, 20, 24f, 29f, 6.5f, 7.5f, FishTemperament.BETTA_TERRITORIAL, 1, false, false, 0.95f, 1.75f, "Gösterişli yüzgeçli; iki erkek aynı tankta kavga eder!"),
        FishSpecies("neon_tetra", "Neon Tetra", 55, 1, 30, 21f, 26f, 6.0f, 7.2f, FishTemperament.SCHOOLING, 4, false, false, 0.62f, 0.8f, "Işıldayan mavi-kırmızı sürü balığı; tek kalırsa strese girer."),
        FishSpecies("nerite_snail", "Nerite Salyangozu", 60, 1, 15, 20f, 27f, 7.0f, 8.2f, FishTemperament.PEACEFUL, 1, true, false, 0.65f, 0.2f, "Üstün yosun temizleyici; bakır ilaçlarına karşı çok hassastır!"),
        FishSpecies("mystery_snail", "Altın Elma Salyangozu", 65, 1, 20, 19f, 27f, 7.0f, 8.0f, FishTemperament.PEACEFUL, 1, true, false, 0.78f, 0.2f, "Büyük altın kabuklu, artık temizleyen neşeli tatlı su salyangozu."),
        FishSpecies("goldfish_common", "Yaygın Japon Balığı", 70, 1, 60, 16f, 22f, 7.0f, 8.0f, FishTemperament.PEACEFUL, 1, false, false, 1.10f, 1.15f, "Serin su seven dayanıklı ve iştahlı klasik Japon."),
        FishSpecies("molly", "Moli", 65, 2, 40, 23f, 28f, 7.2f, 8.2f, FishTemperament.PEACEFUL, 2, false, true, 0.86f, 1.0f, "Yosun tırtıklamayı seven, kolay üreyen canlı doğuran."),
        FishSpecies("swordtail", "Kılıçkuyruk", 85, 2, 50, 22f, 27f, 7.0f, 8.0f, FishTemperament.PEACEFUL, 2, false, true, 0.96f, 1.2f, "Erkeğinin uzun kılıç kuyruğuyla tanınan enerjik canlı doğuran."),
        FishSpecies("harlequin_rasbora", "Harlequin Rasbora", 75, 2, 40, 22f, 27f, 6.2f, 7.4f, FishTemperament.SCHOOLING, 4, false, false, 0.68f, 0.85f, "Bakır gövdesinde siyah üçgen desenli sakin sürü balığı."),
        FishSpecies("tiger_barb", "Kaplan Barb", 85, 2, 60, 22f, 27f, 6.5f, 7.6f, FishTemperament.SCHOOLING, 4, false, false, 0.84f, 0.9f, "Altın üstü siyah kaplan çizgili çok hareketli sürü balığı."),
        FishSpecies("corydoras", "Pigme Corydoras", 95, 2, 30, 22f, 26f, 6.4f, 7.4f, FishTemperament.SCHOOLING, 3, false, false, 0.72f, 0.8f, "Taban artıklarını neşeyle temizleyen minik çöpçü sürü balığı."),
        FishSpecies("bristlenose", "Cüce Vatoz", 150, 2, 60, 22f, 27f, 6.5f, 7.6f, FishTemperament.PEACEFUL, 1, false, false, 1.05f, 0.85f, "Camdaki ve köklerdeki yosunları doğal yolla temizler."),
        FishSpecies("cherry_shrimp", "Kiraz Karidesi", 75, 2, 15, 20f, 26f, 6.5f, 7.6f, FishTemperament.PEACEFUL, 3, true, false, 0.56f, 0.4f, "Yosun ve artıkları süpüren minik kırmızı karides; bakıra hassastır!"),
        FishSpecies("cardinal_tetra", "Kardinal Tetra", 80, 3, 40, 23f, 27f, 5.8f, 7.0f, FishTemperament.SCHOOLING, 4, false, false, 0.66f, 0.85f, "Baştan kuyruğa kıpkırmızı parlayan sürü harikası."),
        FishSpecies("amano_shrimp", "Amano Karidesi", 90, 3, 25, 19f, 26f, 6.5f, 7.6f, FishTemperament.PEACEFUL, 2, true, false, 0.64f, 0.45f, "Saç yosununu bile temizleyen çalışkan karides."),
        FishSpecies("kuhli", "Kuhli Loach", 120, 3, 50, 24f, 28f, 6.2f, 7.2f, FishTemperament.NOCTURNAL, 3, false, false, 0.92f, 0.7f, "Yılanımsı sevimli dip balığı; gündüz saklanır, gece tabanı tarar."),
        FishSpecies("pearl_gourami", "İnci Gurami", 180, 3, 80, 24f, 28f, 6.5f, 7.6f, FishTemperament.PEACEFUL, 1, false, false, 1.08f, 1.3f, "İnci benekli gümüş gövdesi ve turuncu göğsüyle asil labirent balığı."),
        FishSpecies("goldfish_oranda", "Oranda Japon", 190, 3, 70, 17f, 22f, 7.0f, 7.8f, FishTemperament.PEACEFUL, 1, false, false, 1.15f, 1.4f, "Başındaki sevimli taç ve tül kuyruğuyla zarif tür."),
        FishSpecies("koi", "Koi Balığı", 380, 3, 150, 12f, 24f, 6.8f, 8.0f, FishTemperament.PEACEFUL, 2, false, false, 1.55f, 1.25f, "Bahçe göletlerinin ve nilüfer havuzlarının görkemli şans balığı."),
        FishSpecies("goldfish_telescope", "Teleskop Japon", 210, 4, 70, 17f, 22f, 7.0f, 7.8f, FishTemperament.PEACEFUL, 1, false, false, 1.12f, 1.35f, "İri teleskop gözleriyle dikkat çeken barışçıl Japon varyantı."),
        FishSpecies("angelfish", "Melek Balığı", 220, 4, 100, 24f, 28f, 6.5f, 7.4f, FishTemperament.PEACEFUL, 2, false, false, 1.25f, 1.45f, "Üçgen zarif formuyla bitkili büyük tankların yıldızı."),
        FishSpecies("boesemani_rainbow", "Boesemani Gökkuşağı", 250, 4, 100, 24f, 28f, 7.0f, 8.0f, FishTemperament.SCHOOLING, 3, false, false, 1.02f, 1.05f, "Önü kobalt mavi, arkası ateş turuncusu iki renkli nadir tür."),
        FishSpecies("blue_crayfish", "Mavi Kerevit", 230, 4, 60, 18f, 25f, 6.8f, 7.8f, FishTemperament.NOCTURNAL, 1, true, false, 1.08f, 0.35f, "Safir mavi kıskaçlarıyla tabanda gezen zırhlı tatlı su ıstakozu."),
        FishSpecies("ram_cichlid", "Ramirezi Cichlid", 240, 5, 60, 25f, 29f, 6.0f, 7.0f, FishTemperament.PEACEFUL, 2, false, false, 0.88f, 1.1f, "Cüce cichlid incisi; sıcak ve temiz bitki tankını sever."),
        FishSpecies("malawi_cichlid", "Malawi Cichlid", 260, 5, 120, 24f, 28f, 7.5f, 8.5f, FishTemperament.BETTA_TERRITORIAL, 2, false, false, 1.18f, 0.95f, "Kayalık ve yüksek pH seven canlı renkli Afrika cichlidi."),
        FishSpecies("clownfish", "Palyaço Balığı", 290, 6, 80, 24f, 27f, 7.6f, 8.4f, FishTemperament.PEACEFUL, 2, false, false, 0.92f, 1.0f, "Turuncu-beyaz şeritleriyle akvaryuma neşe katan yıldız."),
        FishSpecies("discus", "Discus", 480, 6, 120, 27f, 30f, 6.0f, 6.8f, FishTemperament.SCHOOLING, 3, false, false, 1.35f, 1.0f, "Akvaryumların kralı; sıcak ve tertemiz yumuşak su ister."),
        FishSpecies("axolotl", "Aksolotl (Su Ejderi)", 460, 6, 80, 14f, 20f, 6.8f, 7.6f, FishTemperament.PEACEFUL, 1, false, false, 1.24f, 0.7f, "Pembe tüylü solungaçları ve gülümseyen yüzüyle serin su mucizesi."),
        FishSpecies("oscar", "Astronot (Oscar)", 420, 7, 180, 24f, 28f, 6.5f, 7.5f, FishTemperament.PREDATOR, 1, false, false, 1.48f, 1.05f, "Sahibini tanıyan zeki dev; kendinden küçük balıkları yutabilir!"),
        FishSpecies("flowerhorn", "Flowerhorn Cichlid", 590, 8, 160, 26f, 30f, 7.0f, 8.0f, FishTemperament.BETTA_TERRITORIAL, 1, false, false, 1.42f, 1.15f, "İnci benekli pembe gövdesi ve büyük baş tacıyla akıllı vitrin yıldızı."),
        FishSpecies("arowana", "Gümüş Arowana", 890, 10, 260, 24f, 29f, 6.4f, 7.4f, FishTemperament.PREDATOR, 1, false, false, 1.66f, 1.1f, "Gümüş zırhlı uzun gövdesiyle su yüzeyinde süzülen efsanevi avcı.")
    )

    // 32 Fish Pattern & Fin Variants
    val fishVariants: List<FishVariant> = listOf(
        FishVariant("natural", "Doğal Klasik", Color(0xFF2AA198), Color(0xFFFF8C42), Color(0xFFFFD166), 1.0f, false),
        FishVariant("halfmoon_ruby", "Halfmoon Yakut", Color(0xFFE63946), Color(0xFF9D0208), Color(0xFFFF758F), 1.55f, true),
        FishVariant("crowntail_cobalt", "Crowntail Kobalt", Color(0xFF1D4ED8), Color(0xFF1E3A8A), Color(0xFF60A5FA), 1.6f, true),
        FishVariant("plakat_samurai", "Plakat Samuray", Color(0xFF1F2937), Color(0xFFE5E7EB), Color(0xFFF43F5E), 1.85f, true),
        FishVariant("kohaku", "Kohaku (Beyaz-Kırmızı)", Color(0xFFFAFAFA), Color(0xFFEF4444), Color(0xFFFCA5A5), 1.5f, false),
        FishVariant("showa", "Showa Üç Renk", Color(0xFFFAFAFA), Color(0xFFDC2626), Color(0xFF18181B), 1.75f, false),
        FishVariant("galaxy_koi", "Galaksi Koi", Color(0xFF0F172A), Color(0xFFF97316), Color(0xFF38BDF8), 2.3f, true),
        FishVariant("albino_gold", "Albino Altın", Color(0xFFFFE066), Color(0xFFFFFFFF), Color(0xFFFFF3B0), 1.7f, true),
        FishVariant("neon_electric", "Elektrik Neon", Color(0xFF06B6D4), Color(0xFFEF4444), Color(0xFF67E8F9), 1.4f, true),
        FishVariant("platinum", "Platinyum", Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFFFFFFFF), 1.8f, true),
        FishVariant("tiger_stripe", "Kaplan Çizgili", Color(0xFFF59E0B), Color(0xFF292524), Color(0xFFFDE68A), 1.45f, false),
        FishVariant("spotted_leopard", "Leopar Benekli", Color(0xFF38BDF8), Color(0xFF0C4A6E), Color(0xFFBAE6FD), 1.65f, false),
        FishVariant("rainbow_prism", "Gökkuşağı Prizma", Color(0xFFEC4899), Color(0xFF14B8A6), Color(0xFFFACC15), 2.4f, true),
        FishVariant("emerald_dragon", "Zümrüt Ejder", Color(0xFF10B981), Color(0xFF064E3B), Color(0xFF6EE7B7), 1.9f, true),
        FishVariant("black_velvet", "Siyah Kadife", Color(0xFF18181B), Color(0xFF3F3F46), Color(0xFF71717A), 1.6f, false),
        FishVariant("pearl_scale", "İnci Pullu", Color(0xFFFDF4FF), Color(0xFFF5D0FE), Color(0xFFFFFFFF), 1.75f, true),
        FishVariant("turquoise_disc", "Turkuaz Parıltı", Color(0xFF0D9488), Color(0xFF2DD4BF), Color(0xFF99F6E4), 1.65f, true),
        FishVariant("sapphire_fin", "Safir Yüzgeç", Color(0xFF2563EB), Color(0xFF93C5FD), Color(0xFFDBEAFE), 1.55f, true),
        FishVariant("fire_tail", "Ateş Kuyruk", Color(0xFFF97316), Color(0xFFDC2626), Color(0xFFFDE047), 1.7f, true),
        FishVariant("moon_tail", "Ay Kuyruk", Color(0xFF6366F1), Color(0xFFE0E7FF), Color(0xFFA5B4FC), 1.85f, true),
        FishVariant("sunset_coral", "Gün Batımı Mercan", Color(0xFFFB7185), Color(0xFFFDBA74), Color(0xFFFFE4E6), 1.55f, false),
        FishVariant("zebra_monochrome", "Zebra Şerit", Color(0xFFF8FAFC), Color(0xFF1E293B), Color(0xFF94A3B8), 1.35f, false),
        FishVariant("amber_glow", "Kehribar Işıltı", Color(0xFFD97706), Color(0xFFFBBF24), Color(0xFFFEF3C7), 1.6f, true),
        FishVariant("aurora_mystic", "Aurora Mistik", Color(0xFF8B5CF6), Color(0xFF22D3EE), Color(0xFFF472B6), 2.6f, true),
        FishVariant("koi_tancho", "Tancho (Kızıl Taç)", Color(0xFFFAFAFA), Color(0xFFDC2626), Color(0xFFE2E8F0), 2.0f, true),
        FishVariant("cyber_magenta", "Neon Fuşya", Color(0xFFD946EF), Color(0xFF701A75), Color(0xFFF0ABFC), 1.95f, true),
        FishVariant("golden_dragon", "Altın Ejder", Color(0xFFFACC15), Color(0xFFCA8A04), Color(0xFFFEF08A), 2.25f, true),
        FishVariant("ocean_ice", "Buzul Mavisi", Color(0xFF7DD3FC), Color(0xFFE0F2FE), Color(0xFF0284C7), 1.7f, true),
        FishVariant("lava_ember", "Lav Koru", Color(0xFF450A0A), Color(0xFFEF4444), Color(0xFFF97316), 2.1f, true),
        FishVariant("jade_silk", "Yeşim İpek", Color(0xFF34D399), Color(0xFF059669), Color(0xFFA7F3D0), 1.8f, true),
        FishVariant("sakura_blush", "Sakura İnci", Color(0xFFFBCFE8), Color(0xFFF472B6), Color(0xFFFFF1F2), 1.9f, false),
        FishVariant("midnight_cobalt", "Gece Kobalt", Color(0xFF0F172A), Color(0xFF2563EB), Color(0xFF60A5FA), 2.05f, true)
    )

    // 12 Aquatic Plants
    val aquaticPlants: List<AquaticPlantDef> = listOf(
        AquaticPlantDef("anubias", "Anubias Nana", 45, 0.35f, 0.45f, false, Color(0xFF2E7D32)),
        AquaticPlantDef("java_fern", "Java Fern", 50, 0.40f, 0.50f, false, Color(0xFF43A047)),
        AquaticPlantDef("java_moss", "Java Yosunu", 35, 0.45f, 0.55f, false, Color(0xFF4CAF50)),
        AquaticPlantDef("cryptocoryne", "Kriptokorin", 55, 0.50f, 0.52f, false, Color(0xFF388E3C)),
        AquaticPlantDef("amazon_sword", "Amazon Kılıcı", 75, 0.65f, 0.70f, false, Color(0xFF1B5E20)),
        AquaticPlantDef("hornwort", "Tilki Kuyruğu", 40, 0.75f, 0.65f, false, Color(0xFF66BB6A)),
        AquaticPlantDef("rotala_red", "Kızıl Rotala", 65, 0.60f, 0.62f, false, Color(0xFFC62828)),
        AquaticPlantDef("duckweed", "Su Mercimeği (Yüzen)", 30, 0.85f, 0.40f, true, Color(0xFF8BC34A)),
        AquaticPlantDef("frogbit", "Kurbağa Otu (Yüzen)", 45, 0.80f, 0.50f, true, Color(0xFF7CB342)),
        AquaticPlantDef("moss_ball", "Marimo Yosun Topu", 55, 0.30f, 0.35f, false, Color(0xFF33691E)),
        AquaticPlantDef("vallisneria", "Vallisneria Saz", 60, 0.55f, 0.60f, false, Color(0xFF558B2F)),
        AquaticPlantDef("red_lotus", "Kızıl Nilüfer", 95, 0.60f, 0.55f, true, Color(0xFFD8436A))
    )

    // Extensive Sandbox World Builder Catalog (44 rich items across terrain, water, aviaries/tanks, flora, decor & shop styles)
    val sandboxItems: List<SandboxCatalogItem> = listOf(
        // Terrain & Paths
        SandboxCatalogItem("tile_grass", "Canlı Çimen", SandboxCategory.TERRAIN, 15, 1, Color(0xFF6BBF59), Color(0xFF4FA140), null, 1, "Bahçeniz için yumuşak yeşil çimen karo"),
        SandboxCatalogItem("tile_stone_path", "Doğal Taş Patika", SandboxCategory.TERRAIN, 25, 1, Color(0xFFBDB5A6), Color(0xFF8C8476), null, 0, "Kıvrımlı yürüyüş yolu taşı"),
        SandboxCatalogItem("tile_cobble", "Arnavut Kaldırımı", SandboxCategory.TERRAIN, 35, 1, Color(0xFF8E959E), Color(0xFF5C636B), null, 0, "Tarihi sokak dokulu kaldırım taşı"),
        SandboxCatalogItem("tile_wood_deck", "Sedir Ahşap Güverte", SandboxCategory.TERRAIN, 40, 1, Color(0xFFA8734A), Color(0xFF7D5131), null, 0, "Sıcak verandalar ve dinlenme alanları için"),
        SandboxCatalogItem("tile_bamboo_floor", "Bambu Teras Zemini", SandboxCategory.TERRAIN, 45, 2, Color(0xFFD4B475), Color(0xFFA68648), null, 1, "Asya esintili sıcak bambu kaplama"),
        SandboxCatalogItem("tile_marble", "Mermer Avlu", SandboxCategory.TERRAIN, 75, 3, Color(0xFFEDE8DF), Color(0xFFCFC7B8), null, 1, "Şık açık hava sergileme zemini"),
        SandboxCatalogItem("tile_sand", "Sahil Kumu", SandboxCategory.TERRAIN, 20, 1, Color(0xFFEED39A), Color(0xFFD5B678), null, 0, "İskele ve gölet kenarı ince kumu"),
        SandboxCatalogItem("tile_moss", "Orman Yosun Zemini", SandboxCategory.TERRAIN, 30, 2, Color(0xFF4B8F52), Color(0xFF316638), null, 2, "Kuşlar ve gölet kenarı için doğal yosun"),

        // Water Ponds & Waterfalls
        SandboxCatalogItem("pond_koi", "Doğal Koi Göleti", SandboxCategory.WATER, 450, 1, Color(0xFF1F9BA3), Color(0xFF8DE4E8), HabitatType.POND_KOI, 8, "Balıklarınızı özgürce salabileceğiniz nilüferli gölet!"),
        SandboxCatalogItem("pond_zen", "Zen Japon Bahçesi Havuzu", SandboxCategory.WATER, 640, 2, Color(0xFF168AAD), Color(0xFF90E0EF), HabitatType.POND_JAPANESE_GARDEN, 10, "Kırmızı taş kemerli huzurlu dev Koi havuzu"),
        SandboxCatalogItem("pond_waterfall", "Şelaleli Ekosistem Havuzu", SandboxCategory.WATER, 780, 2, Color(0xFF177E89), Color(0xFFC6F6FA), HabitatType.POND_WATERFALL, 12, "Oksijen zengini şelale ve dev yaşam havuzu"),
        SandboxCatalogItem("pond_stream", "Dere Kanalı", SandboxCategory.WATER, 95, 1, Color(0xFF2CA8B0), Color(0xFFA2E8EC), null, 3, "Göletleri birleştiren berrak akarsu"),
        SandboxCatalogItem("bridge_wood", "Japon Ahşap Köprüsü", SandboxCategory.WATER, 180, 2, Color(0xFFB54434), Color(0xFF7C271B), null, 4, "Dere ve göletlerin üzerinden geçen kemerli köprü"),
        SandboxCatalogItem("lilypad_cluster", "Nilüfer Kümesi", SandboxCategory.WATER, 55, 1, Color(0xFF43A047), Color(0xFFF48FB1), null, 3, "Gölet üstünde yüzen çiçekli nilüferler"),

        // Aviaries, Cages & Tanks placed in World
        SandboxCatalogItem("build_aviary_garden", "Dev Bahçe Voliyeri", SandboxCategory.AVIARY, 850, 1, Color(0xFFD97736), Color(0xFF8D5524), HabitatType.AVIARY_GARDEN, 15, "14 kuşun özgürce uçabileceği dev yürüyüşlü voliyer!"),
        SandboxCatalogItem("build_aviary_indoor", "Papağan Gösteri Voliyeri", SandboxCategory.AVIARY, 520, 2, Color(0xFFE8A838), Color(0xFF5C3D2E), HabitatType.AVIARY_INDOOR, 10, "Papağanların konuşup oynayabileceği lüks voliyer"),
        SandboxCatalogItem("build_cage_panorama", "Çift Katlı Teras Kuşhanesi", SandboxCategory.AVIARY, 420, 2, Color(0xFF4F772D), Color(0xFFECF39E), HabitatType.CAGE_PANORAMA_LOFT, 8, "Teras ve bahçede 5 kuş ağırlayan geniş kuşhane"),
        SandboxCatalogItem("build_cage_flight", "Uçuş Kafesi", SandboxCategory.AVIARY, 280, 1, Color(0xFF607D8B), Color(0xFFCFD8DC), HabitatType.CAGE_FLIGHT, 5, "Üretim ve geniş uçuş alanı"),
        SandboxCatalogItem("build_cage_palm", "Tropikal Palmiye Kafesi", SandboxCategory.AVIARY, 230, 2, Color(0xFF66BB6A), Color(0xFFA1887F), HabitatType.CAGE_TROPICAL_PALM, 5, "Konurlar ve cennet papağanları için tropikal kafes"),
        SandboxCatalogItem("build_cage_dome", "Kubbeli Pirinç Kafes", SandboxCategory.AVIARY, 180, 1, Color(0xFFD4AF37), Color(0xFFFAF6EE), HabitatType.CAGE_DOME, 4, "Dekoratif şık kafes"),
        SandboxCatalogItem("build_tank_paludarium", "Doğal Paludaryum (110L)", SandboxCategory.AVIARY, 340, 2, Color(0xFF2D6A4F), Color(0xFF74C69D), HabitatType.TANK_PALUDARIUM, 7, "Aksolotl, kerevit ve tropik balıklar için yosunlu tank"),
        SandboxCatalogItem("build_tank_aquascape", "Doğal Bitkili Akvaryum (160L)", SandboxCategory.AVIARY, 380, 1, Color(0xFF1B8A8F), Color(0xFF99F6E4), HabitatType.TANK_AQUASCAPE, 7, "Bitkili açık dünya cam tankı"),
        SandboxCatalogItem("build_tank_coral", "Mercan Resifi Akvaryumu (240L)", SandboxCategory.AVIARY, 690, 3, Color(0xFF0077B6), Color(0xFFFF758F), HabitatType.TANK_CORAL_REEF, 11, "Palyaço balığı ve büyük türler için renkli resif tankı"),
        SandboxCatalogItem("build_tank_showcase", "Dev Okyanus Vitrini (350L)", SandboxCategory.AVIARY, 950, 3, Color(0xFF0D585E), Color(0xFF67E8F9), HabitatType.TANK_SHOWCASE, 14, "Dev balıklar için dev sergi akvaryumu"),

        // Flora & Trees
        SandboxCatalogItem("tree_sakura", "Sakura Çiçek Ağacı", SandboxCategory.FLORA, 140, 1, Color(0xFFF48FB1), Color(0xFF795548), null, 5, "Bahçeye pembe yapraklar döken sakura ağacı"),
        SandboxCatalogItem("tree_olive", "Zeytin Ağacı", SandboxCategory.FLORA, 120, 1, Color(0xFF6D8B58), Color(0xFF5D4037), null, 4, "Kuşların konmayı sevdiği doğal Akdeniz ağacı"),
        SandboxCatalogItem("tree_pine", "Fıstık Çamı", SandboxCategory.FLORA, 135, 1, Color(0xFF2E6F40), Color(0xFF5C4033), null, 5, "Gölge veren görkemli çam ağacı"),
        SandboxCatalogItem("tree_lemon", "Limon Ağacı", SandboxCategory.FLORA, 150, 2, Color(0xFF4CAF50), Color(0xFFFDD835), null, 5, "Sarı limonlarıyla bahçeye Akdeniz kokusu katar"),
        SandboxCatalogItem("tree_palm", "Tropikal Palmiye", SandboxCategory.FLORA, 130, 2, Color(0xFF4CAF50), Color(0xFF8D6E63), null, 4, "Sahil ve gölet kenarı palmiyesi"),
        SandboxCatalogItem("bush_flower", "Çiçekli Çalı", SandboxCategory.FLORA, 45, 1, Color(0xFF43A047), Color(0xFFFFCA28), null, 2, "Arı ve ispinozları çeken renkli çalı"),
        SandboxCatalogItem("bush_lavender", "Lavanta Çalısı", SandboxCategory.FLORA, 55, 1, Color(0xFF8B5CF6), Color(0xFF4C1D95), null, 3, "Mis kokulu mor lavanta öbeği"),
        SandboxCatalogItem("bamboo_grove", "Bambu Korusu", SandboxCategory.FLORA, 90, 2, Color(0xFF7CB342), Color(0xFF33691E), null, 4, "Huzurlu bambu kümesi"),

        // Decor, Furniture & Lighting
        SandboxCatalogItem("decor_lantern", "Bahçe Feneri", SandboxCategory.DECOR, 65, 1, Color(0xFF455A64), Color(0xFFFFD54F), null, 2, "Gece altın ışık saçan sıcak bahçe feneri"),
        SandboxCatalogItem("decor_bench", "Ahşap Bank", SandboxCategory.DECOR, 75, 1, Color(0xFF8D6E63), Color(0xFFD7CCC8), null, 2, "Ziyaretçilerin ve sizin dinlenme bankı"),
        SandboxCatalogItem("decor_swing", "Bahçe Salıncağı", SandboxCategory.DECOR, 175, 2, Color(0xFFA97142), Color(0xFFF4A261), null, 4, "Bahçede sallanmalı şık ahşap salıncak"),
        SandboxCatalogItem("decor_welcome_arch", "Çiçekli Giriş Takı", SandboxCategory.DECOR, 220, 2, Color(0xFFEC4899), Color(0xFF8D6E63), null, 6, "Müşterileri karşılayan süslü bahçe kemeri"),
        SandboxCatalogItem("decor_gazebo", "Çay Çardağı", SandboxCategory.DECOR, 320, 2, Color(0xFFA1683A), Color(0xFFFAF6EE), null, 6, "Çay bahçesi ilhamı veren gölgelik çardak"),
        SandboxCatalogItem("decor_fountain", "Kuş Banyosu Çeşmesi", SandboxCategory.DECOR, 160, 1, Color(0xFFCFD8DC), Color(0xFF4DD0E1), null, 5, "Özgür kuşların gelip su içtiği mermer çeşme"),
        SandboxCatalogItem("decor_parrot_stand", "Açık Papağan Tüneği", SandboxCategory.DECOR, 110, 1, Color(0xFFB97A57), Color(0xFFE63946), null, 4, "Eğitimli papağanların dışarıda konduğu tünek"),
        SandboxCatalogItem("decor_lighthouse_mini", "Minyatür Deniz Feneri", SandboxCategory.DECOR, 260, 3, Color(0xFFE63946), Color(0xFFFDFBF7), null, 6, "Sahil ve havuz kenarında gece parlayan fener"),
        SandboxCatalogItem("decor_statue", "Altın Kuş & Balık Heykeli", SandboxCategory.DECOR, 420, 4, Color(0xFFE8A838), Color(0xFFFFF8E1), null, 8, "Dükkana ve bahçeye prestij katan anıt heykel"),

        // Shop Style & Upgrades
        SandboxCatalogItem("shop_paint_lagoon", "Lagün Duvar & Zemin Boyası", SandboxCategory.SHOP_THEME, 150, 1, Color(0xFF1B8A8F), Color(0xFFFAF6EE), null, 3, "Dükkan atmosferini tazeleyen lagün teması"),
        SandboxCatalogItem("shop_paint_cedar", "Sıcak Sedir & Altın Dekor", SandboxCategory.SHOP_THEME, 210, 2, Color(0xFF8D5524), Color(0xFFE8A838), null, 4, "Klasik kuşçu dükkanı ahşap zarafeti"),
        SandboxCatalogItem("shop_paint_sakura", "Sakura Butik Stili", SandboxCategory.SHOP_THEME, 240, 3, Color(0xFFF48FB1), Color(0xFFFFF5F8), null, 4, "Müşterileri büyüleyen pembe çiçekli iç dekor"),
        SandboxCatalogItem("shop_paint_ocean", "Okyanus Resifi Stili", SandboxCategory.SHOP_THEME, 260, 3, Color(0xFF0284C7), Color(0xFFE0F2FE), null, 5, "Akvaryum tutkunları için serin okyanus mavisi zemin"),
        SandboxCatalogItem("shop_paint_emerald", "Zümrüt Botanik Stili", SandboxCategory.SHOP_THEME, 280, 4, Color(0xFF059669), Color(0xFFECFDF5), null, 5, "Yağmur ormanı atmosferli yemyeşil dükkan stili")
    )

    private val birdByIdMap: Map<String, BirdSpecies> = birdSpecies.associateBy { it.id }
    private val morphByIdMap: Map<String, BirdMorph> = birdMorphs.associateBy { it.id }
    private val fishByIdMap: Map<String, FishSpecies> = fishSpecies.associateBy { it.id }
    private val variantByIdMap: Map<String, FishVariant> = fishVariants.associateBy { it.id }
    private val sandboxByIdMap: Map<String, SandboxCatalogItem> = sandboxItems.associateBy { it.id }
    private val plantByIdMap: Map<String, AquaticPlantDef> = aquaticPlants.associateBy { it.id }

    fun birdById(id: String): BirdSpecies = birdByIdMap[id] ?: birdSpecies[0]
    fun morphById(id: String): BirdMorph = morphByIdMap[id] ?: birdMorphs[0]
    fun fishById(id: String): FishSpecies = fishByIdMap[id] ?: fishSpecies[0]
    fun variantById(id: String): FishVariant = variantByIdMap[id] ?: fishVariants[0]
    fun sandboxById(id: String): SandboxCatalogItem? = sandboxByIdMap[id]
    fun plantById(id: String): AquaticPlantDef? = plantByIdMap[id]
}
