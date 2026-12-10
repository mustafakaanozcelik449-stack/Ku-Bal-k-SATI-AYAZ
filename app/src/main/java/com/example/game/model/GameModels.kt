package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class WorldZone(val title: String, val worldX: Float, val worldZ: Float) {
    ROOM("Kişisel Oda", -5.0f, -5.0f),
    SHOP("Ana Dükkan", 6.5f, -3.5f),
    UPSTAIRS("2. Kat & Teras", 11.2f, -2.5f),
    STREET("Sahil Bulvarı", 6.5f, 8.0f),
    SANDBOX("Botanik Bahçe", 23.0f, -8.0f),
    VET_CLINIC("Veteriner Kliniği", 40.5f, 0.5f),
    POLICE_STATION("Polis Karakolu", -42.0f, 0.5f),
    CITY_CENTER("Oto Galerisi", 62.5f, 0.5f),
    BANK_PLAZA("Şehir Bankası & Borsa", -32.0f, 3.6f),
    TRADE_PORT("Dış Ticaret Limanı", 49.5f, 9.2f),
    AIRPORT_HELIPAD("Helipad Terminali", -32.5f, 8.2f),
    CITY_AIRPORT("Uluslararası Havalimanı", -112.0f, -57.0f),
    CENTRAL_PARK("Merkez Göl Parkı", 10.0f, -58.0f),
    NORTH_VILLAS("Kuzey Villa Mahallesi", 10.0f, -106.0f),
    LOGISTICS_HUB("Kargo & Lojistik Merkezi", 82.0f, -58.0f),
    EAST_PLAZA("Doğu Gökdelen Meydanı", 136.0f, -35.0f),
    PIER("Sahil İskelesi", 6.5f, 25.5f),
    OPEN_SEA("Açık Deniz", 6.5f, 160.0f)
}

enum class ThiefPhase {
    SNEAKING,
    STEALING,
    FLEEING
}

data class ThiefProfile(
    val id: String,
    val name: String,
    val worldX: Float,
    val worldZ: Float,
    val phase: ThiefPhase,
    val stolenGold: Int,
    val targetLabel: String,
    val alertTimeLeft: Float,
    val isPetThief: Boolean = false,
    val targetX: Float = 7.0f,
    val targetZ: Float = -2.2f,
    val targetHabitatId: Long? = null,
    val targetCreatureId: Long? = null,
    val stolenCreatureName: String = "",
    val coatColorLabel: String = "Siyah Mont",
    val accessoryLabel: String = "Siyah Göz Maskesi",
    val fleeDirectionLabel: String = "Sahil İskelesi Yönü",
    val escapeX: Float = 6.5f,
    val escapeZ: Float = 13.0f
)

enum class VehicleCategory(val title: String) {
    TWO_WHEEL("Bisiklet & Motor"),
    CAR_SPORT("Otomobil & Spor"),
    CARGO_TRUCK("Kargo & Ağır Vasıta"),
    WATERCRAFT("Tekne & Yatlar"),
    AIRCRAFT("Hava Araçları")
}

enum class VehicleType(
    val title: String,
    val price: Int,
    val speedMps: Float,
    val cargoBonus: Float,
    val minLevel: Int,
    val category: VehicleCategory,
    val isAircraft: Boolean,
    val flightAltitude: Float,
    val bodyColor: Color,
    val accentColor: Color,
    val styleTag: String,
    val description: String,
    val isWatercraft: Boolean = false
) {
    NONE("Yaya", 0, 4.9f, 1.0f, 1, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF90A4AE), Color(0xFFFFFFFF), "NONE", "Yaya yürüyüş hızı"),

    // 16 TWO_WHEEL: Bicycles, Scooters & Motorcycles
    CITY_PEDAL_BIKE("Şehir Bisikleti", 95, 6.8f, 1.04f, 1, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF42A5F5), Color(0xFFFFFFFF), "BIKE", "Çevik mahalle bisikleti"),
    ELECTRIC_BIKE("Elektrikli Kurye Bisikleti", 190, 7.6f, 1.08f, 1, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF26A69A), Color(0xFFD7A86E), "BIKE", "Ekonomik başlangıç e-bisikleti (+%8 kargo kazancı)"),
    CARGO_TRIKE("Üç Teker Kargo Bisikleti", 260, 8.2f, 1.12f, 1, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFFEF6C00), Color(0xFF37474F), "BIKE", "Ön kasalı pratik teslimat bisikleti"),
    MOPED_50CC("50cc Klasik Moped", 320, 8.9f, 1.13f, 1, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF8D6E63), Color(0xFFFFD54F), "SCOOTER", "Yakıt cimrisi şehir içi moped"),
    SCOOTER("Kurye Scooter", 380, 9.4f, 1.15f, 1, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF20A4A8), Color(0xFFE66C2C), "SCOOTER", "Şehir içi hızlı kurye motoru"),
    RETRO_VESPA("Retro İtalyan Scooter", 460, 10.1f, 1.19f, 1, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFFE91E63), Color(0xFFFAF6EE), "SCOOTER", "Zarif pastel kaplamalı şehir klasiği"),
    MAXI_SCOOTER("Maxi Touring Scooter", 560, 10.9f, 1.23f, 2, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF455A64), Color(0xFF00BCD4), "SCOOTER", "Geniş bagajlı konforlu kurye scooterı"),
    DIRT_ENDURO("Arazi Cross Motoru", 660, 11.7f, 1.27f, 2, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF7CB342), Color(0xFF212121), "MOTO", "Zorlu arazi ve park yolları için atik motor"),
    CRUISER_CHOPPER("Klasik Chopper Motor", 740, 12.2f, 1.30f, 2, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF263238), Color(0xFFFFCA28), "MOTO", "Krom detaylı güçlü bulvar motoru"),
    NAKED_STREET_250("250cc Street Motor", 790, 12.6f, 1.32f, 2, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF3949AB), Color(0xFFFF7043), "MOTO", "Çevik şehir viraj ustası"),
    MOTORCYCLE("Hızlı Kurye Motoru", 850, 13.0f, 1.35f, 2, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFFD63826), Color(0xFFF59E0B), "MOTO", "Yüksek hız ve orta kargo bonusu"),
    SPORT_BIKE_600("600cc Yarış Motoru", 1120, 15.6f, 1.44f, 3, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF00897B), Color(0xFFECEFF1), "MOTO", "Yüksek devirli spor kurye motosikleti"),
    TOURING_1200("1200cc Kıtalararası Motor", 1420, 16.9f, 1.54f, 3, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF546E7A), Color(0xFFFFB300), "MOTO", "Yan çantalı uzun yol ticaret motoru"),
    SUPERBIKE_1000("1000cc Süper Yarış Motoru", 1850, 18.8f, 1.68f, 4, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFFD50000), Color(0xFF1A1A1A), "MOTO", "Pist teknolojili yıldırım hızlı motosiklet"),
    CYBER_MOTO_X("Fütüristik Elektrikli Motor", 2300, 20.2f, 1.82f, 5, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF00E5FF), Color(0xFF1A237E), "MOTO", "Sessiz ve neon ışıklı gelecek nesil motor"),
    TURBO_HYPERBIKE("Turbo Hiper Motor", 2950, 22.0f, 1.98f, 6, VehicleCategory.TWO_WHEEL, false, 0f, Color(0xFF6A1B9A), Color(0xFFFFD54F), "MOTO", "Kara yolundaki en çevik iki teker canavar"),

    // 16 CAR_SPORT: ATVs, Sedans, SUVs, Sports & Supercars
    ATV_QUAD("Arazi ATV Motoru", 620, 11.4f, 1.25f, 2, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF2E6F40), Color(0xFFF59E0B), "ATV", "4 tekerlekli dengeli kurye ATV'si (+%25 kazanç)"),
    MICRO_EV("Mini Elektrikli Şehir Aracı", 760, 11.9f, 1.28f, 2, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF81D4FA), Color(0xFFFFFFFF), "SEDAN", "Dar sokaklara kolayca giren çevik mini EV"),
    HATCHBACK_CITY("Kompakt Hatchback", 920, 12.8f, 1.33f, 2, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFFEF5350), Color(0xFF263238), "SEDAN", "Pratik şehir hatchback teslimat otomobili"),
    CLASSIC_TAXI("Sarı Şehir Taksisi", 1080, 13.7f, 1.39f, 2, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFFFBC02D), Color(0xFF212121), "SEDAN", "Bulvarların tanınan hızlı taksisi"),
    FAMILY_SEDAN("Konforlu Sedan", 1220, 14.3f, 1.45f, 3, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF607D8B), Color(0xFFCFD8DC), "SEDAN", "Dengeli ve güvenli şehir içi otomobil"),
    OFFROAD_JEEP("4x4 Safari Cip", 1480, 15.2f, 1.52f, 3, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF558B2F), Color(0xFFD7CCC8), "SUV", "Yüksek süspansiyonlu doğa ve arsa cipi"),
    LUXURY_SUV("VIP Zırhlı SUV", 1890, 16.5f, 1.66f, 4, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF212121), Color(0xFFB0BEC5), "SUV", "Soygun kaçışlarına uygun ağır VIP SUV"),
    MUSCLE_V8("Klasik V8 Muscle", 2150, 17.8f, 1.72f, 4, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFFE65100), Color(0xFF1A1A1A), "SPORT", "Kükreyen V8 motorlu Amerikan klasiği"),
    RALLY_TURBO("Ralli Turbo AWD", 2380, 18.6f, 1.78f, 4, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF1565C0), Color(0xFFFFD600), "SPORT", "Her zeminde maksimum tutuş sağlayan ralli aracı"),
    DRIFT_COUPE("Japon Drift Coupe", 2560, 19.3f, 1.84f, 5, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFFECEFF1), Color(0xFFD81B60), "SPORT", "Keskin dönüşler için hafifletilmiş coupe"),
    CONVERTIBLE_ROADSTER("Üstü Açık Roadster", 2680, 19.8f, 1.88f, 5, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF00ACC1), Color(0xFFFFF8E1), "SPORT", "Sahil bulvarı için lüks üstü açık spor"),
    SPORTS_GT("Süper Kurye GT", 2850, 20.5f, 1.95f, 5, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFFD92B3A), Color(0xFFFFD54F), "SUPERCAR", "Maksimum hız ve +%95 VIP ekspres kargo bonusu"),
    GRAND_TOURER_V12("V12 Grand Tourer", 3400, 21.8f, 2.08f, 6, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF1B5E20), Color(0xFFFFCA28), "SUPERCAR", "Prestijli uzun menzilli V12 GT"),
    MID_ENGINE_EXOTIC("Egzotik Orta Motorlu Süper", 4200, 23.2f, 2.22f, 7, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFFFF6D00), Color(0xFF121212), "SUPERCAR", "Aerodinamik karbon şasili süper otomobil"),
    HYPERCAR_APEX("Apex Karbon Hiper Araba", 5400, 25.0f, 2.40f, 8, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF283593), Color(0xFF00E5FF), "SUPERCAR", "Rekor kıran ultra hafif hiper otomobil"),
    PHANTOM_STEALTH_GT("Hayalet Zırhlı Süper GT", 6800, 26.8f, 2.60f, 9, VehicleCategory.CAR_SPORT, false, 0f, Color(0xFF101216), Color(0xFFFF1744), "SUPERCAR", "Polis radarını atlatan zırhlı kara harikası"),

    // 16 CARGO_TRUCK: Vans, Pickups, Heavy Semis & Special Land Vehicles
    MINI_KEI_TRUCK("Mini Japon Kargo Kamyoneti", 980, 12.4f, 1.38f, 2, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFFFDFBF7), Color(0xFF43A047), "PICKUP", "Kompakt kasalı sevimli Japon kamyonet"),
    PANEL_VAN("Şehir İçi Panelvan", 1180, 13.6f, 1.46f, 3, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF90A4AE), Color(0xFF1565C0), "VAN", "Kapalı kasalı güvenilir kurye vanı"),
    PICKUP_TRUCK("Kargo Pikap", 1280, 14.8f, 1.50f, 3, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF1E56A0), Color(0xFFE67E22), "PICKUP", "Açık kasalı güçlü şehir pikabı (+%50 kazanç)"),
    CARGO_CAR("Ticari Kargo Arabası", 1750, 16.4f, 1.65f, 3, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFFE67E22), Color(0xFF1F6E7A), "VAN", "Yüksek hız ve +%65 kargo kazancı"),
    REFRIGERATED_VAN("Soğuk Zincir Balık Vanı", 2050, 16.8f, 1.76f, 4, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFFE1F5FE), Color(0xFF0288D1), "VAN", "Canlı balık ve ilaç sevkiyatına özel soğutuculu van"),
    AMPHIBIAN_BUGGY("Amfibi Kıyı Aracı", 2320, 17.4f, 1.80f, 4, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFFFFB300), Color(0xFF263238), "ATV", "Karada ve denizde gidebilen özel amfibi araç", isWatercraft = true),
    FLATBED_TOW("Çekici & Platform Kamyon", 2650, 16.2f, 1.92f, 5, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFFD84315), Color(0xFFFFD54F), "TRUCK", "Dev kafes ve akvaryum taşıyan platform kamyon"),
    PET_EXPEDITION_CAMPER("Karavan & Kuş Keşif Aracı", 2980, 16.6f, 2.02f, 5, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF8D6E63), Color(0xFF4CAF50), "VAN", "Mobil yaşam ve kuş taşıma karavanı"),
    ARMORED_BANK_VAN("Zırhlı Banka & Altın Aracı", 3550, 17.5f, 2.15f, 6, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF37474F), Color(0xFFFFCA28), "VAN", "Soygun ve nakit koruması için yüksek zırhlı araç"),
    HEAVY_DUMP_TRUCK("Ağır Hafriyat Kamyonu", 3850, 15.8f, 2.24f, 6, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFFF9A825), Color(0xFF212121), "TRUCK", "Arsa inşaatları ve dev yükler için dev kamyon"),
    CONTAINER_HAULER("Konteyner Liman Kamyonu", 4350, 17.2f, 2.38f, 7, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF00695C), Color(0xFFCFD8DC), "TRUCK", "Dış ticaret konteynerlerini limana taşır"),
    EURO_TIR_SEMI("Uluslararası TIR Çekicisi", 4950, 18.4f, 2.55f, 7, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFFC62828), Color(0xFFF5F5F5), "TRUCK", "Ülkeler arası kara ticareti kârını artırır"),
    DOUBLE_TRAILER_TRUCK("Çift Dorseli Lojistik Tır", 5600, 18.9f, 2.75f, 8, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF1A237E), Color(0xFFFFB300), "TRUCK", "Dev çift dorseyle dev ihracat kapasitesi"),
    MONSTER_TRUCK("Dev Teker Canavar Kamyon", 6200, 19.6f, 2.65f, 8, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF6A1B9A), Color(0xFF76FF03), "PICKUP", "Devasa lastikleriyle şehrin gözbebeği"),
    MAGLEV_LAND_TRAIN("Süper Hızlı Kara Kargo Treni", 7400, 22.8f, 2.95f, 9, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF00838F), Color(0xFFE0F7FA), "TRUCK", "Aerodinamik gövdeli ekspres kara lojistik aracı"),
    TITAN_MEGATRUCK("Titan Kıtalararası Dev Tır", 8900, 21.5f, 3.25f, 10, VehicleCategory.CARGO_TRUCK, false, 0f, Color(0xFF212121), Color(0xFFFFAB00), "TRUCK", "Kara yollarının tartışmasız yük kralı (+%225 ödül)"),

    // 16 AIRCRAFT: Drones, Helicopters, Prop Planes, Jets & Stratosphere Craft
    CARGO_QUAD_DRONE("Ağır Kargo Dronu", 2400, 18.5f, 2.05f, 4, VehicleCategory.AIRCRAFT, true, 5.2f, Color(0xFF37474F), Color(0xFF00E5FF), "DRONE", "4 pervanesiyle binaların üzerinden dikey havalanır"),
    PARAMOTOR_GLIDER("Motorlu Yamaç Paraşütü", 2800, 19.2f, 2.10f, 4, VehicleCategory.AIRCRAFT, true, 6.2f, Color(0xFFFF7043), Color(0xFFFFEE58), "DRONE", "Şehir manzarasını kuşbakışı izleten hafif hava aracı"),
    ULTRALIGHT_TRIKE("Ultra Hafif Hava Aracı", 3300, 20.5f, 2.20f, 5, VehicleCategory.AIRCRAFT, true, 6.8f, Color(0xFF4CAF50), Color(0xFFFFFFFF), "PROP_PLANE", "Açık kokpitli pratik şehir üstü uçuş aracı"),
    GYROCOPTER("Şehir Cayrokopteri", 3900, 21.8f, 2.32f, 5, VehicleCategory.AIRCRAFT, true, 7.2f, Color(0xFFD32F2F), Color(0xFFCFD8DC), "HELI", "Üst pervanesiyle dar alanlara inebilen cayrokopter"),
    ROBINSON_HELI("2 Kişilik Hafif Helikopter", 4600, 23.0f, 2.48f, 6, VehicleCategory.AIRCRAFT, true, 7.8f, Color(0xFF1E88E5), Color(0xFFFFFFFF), "HELI", "Kurye ve VIP gezi için çevik şehir helikopteri"),
    CESSNA_BUSH_PLANE("Pırpır Keşif Uçağı", 5200, 24.4f, 2.60f, 6, VehicleCategory.AIRCRAFT, true, 8.6f, Color(0xFFFDFBF7), Color(0xFFE53935), "PROP_PLANE", "Tek pervaneli klasik kısa pist uçağı"),
    SEAPLANE_AMPHIBIAN("Deniz Uçağı (Amfibi)", 5900, 25.5f, 2.75f, 7, VehicleCategory.AIRCRAFT, true, 8.4f, Color(0xFFFFB300), Color(0xFF0277BD), "PROP_PLANE", "Liman ve sahil ticaretinde üstün deniz uçağı", isWatercraft = true),
    NEWS_HELI_TURBO("Hızlı Şehir Helikopteri", 6800, 27.0f, 2.90f, 7, VehicleCategory.AIRCRAFT, true, 9.2f, Color(0xFF00897B), Color(0xFFFFCA28), "HELI", "Çift türbinli yüksek hızlı şehir helikopteri"),
    CARGO_CHINOOK_HELI("Çift Rotorlu Kargo Helikopteri", 7900, 27.8f, 3.15f, 8, VehicleCategory.AIRCRAFT, true, 9.8f, Color(0xFF455A64), Color(0xFFFF6D00), "HELI", "Ağır kafesleri ve dış ticaret konteynerlerini havadan taşır"),
    TWIN_PROP_EXPRESS("Çift Motorlu Ekspres Uçak", 8800, 29.5f, 3.30f, 8, VehicleCategory.AIRCRAFT, true, 10.6f, Color(0xFF3949AB), Color(0xFFE0E0E0), "PROP_PLANE", "Çift pervanesiyle ülkeler arası hızlı kargo uçağı"),
    BIZJET_VIP("VIP İş Jeti", 10500, 32.5f, 3.55f, 9, VehicleCategory.AIRCRAFT, true, 11.8f, Color(0xFFFAFAFA), Color(0xFFD4AF37), "JET", "Altın şeritli lüks iş ve koleksiyoner jeti"),
    AIR_AMBULANCE_JET("Acil Veteriner & Kargo Jeti", 11800, 34.0f, 3.70f, 9, VehicleCategory.AIRCRAFT, true, 12.2f, Color(0xFFFDFBF7), Color(0xFFE53935), "JET", "Uluslararası canlı hayvan transferleri için jet hızı"),
    STEALTH_HELI_BLACKHAWK("Taktik Gece Helikopteri", 13200, 33.0f, 3.85f, 10, VehicleCategory.AIRCRAFT, true, 10.5f, Color(0xFF181A20), Color(0xFF76FF03), "HELI", "Soygun ve gizli operasyonlar için sessiz gece helikopteri"),
    CARGO_JUMBO_FREIGHTER("Kıtalararası Dev Kargo Uçağı", 15800, 35.5f, 4.20f, 11, VehicleCategory.AIRCRAFT, true, 13.5f, Color(0xFF1565C0), Color(0xFFFFAB00), "JET", "Dört motorlu kıtalararası ticaret devi (+%320 kazanç!)"),
    SUPERSONIC_CONCORDE("Süpersonik Ticaret Jeti", 19500, 40.0f, 4.60f, 12, VehicleCategory.AIRCRAFT, true, 15.0f, Color(0xFFFFFFFF), Color(0xFFC62828), "JET", "Ses hızını aşan delta kanatlı efsanevi jet"),
    SOLAR_ZEPPELIN_ORBIT("Stratosfer Uzay Mekik-Jeti", 25000, 45.0f, 5.20f, 14, VehicleCategory.AIRCRAFT, true, 17.5f, Color(0xFF0D47A1), Color(0xFF00E5FF), "ROCKET", "Plazma iticili en hızlı kıtalararası hava gemisi"),

    // WATERCRAFT: Pier Boats, Speedboats, Sailboats, Yachts & Cargo Ships
    FISHING_BOAT("İskele Balıkçı Teknesi", 460, 12.2f, 1.28f, 1, VehicleCategory.WATERCRAFT, false, 0f, Color(0xFFF2ECE1), Color(0xFF126872), "BOAT", "İskeleden açılıp kıyı sularında gezmek ve kargo taşımak için sağlam ahşap tekne", isWatercraft = true),
    SPEEDBOAT("Hızlı Deniz Motorbotu", 980, 19.2f, 1.54f, 2, VehicleCategory.WATERCRAFT, false, 0f, Color(0xFFFAFAFA), Color(0xFFE53935), "BOAT", "Dalgaları hızla aşan sportif kıyı ötesi motorbot", isWatercraft = true),
    SAIL_YACHT("Yelkenli Gezi Teknesi", 1650, 16.5f, 1.75f, 3, VehicleCategory.WATERCRAFT, false, 0f, Color(0xFFFDFBF7), Color(0xFF1E88E5), "SAILBOAT", "Açık deniz rotaları için çift yelkenli klasik deniz teknesi", isWatercraft = true),
    LUXURY_YACHT("VIP Lüks Deniz Yatı", 3600, 23.5f, 2.20f, 5, VehicleCategory.WATERCRAFT, false, 0f, Color(0xFFECEFF1), Color(0xFFD4AF37), "YACHT", "Çift güverteli, güneşlenme teraslı uzun menzilli VIP yat", isWatercraft = true),
    SEA_CARGO_SHIP("Okyanus Kargo Gemisi", 5800, 26.5f, 2.85f, 7, VehicleCategory.WATERCRAFT, false, 0f, Color(0xFF263238), Color(0xFFE65100), "CARGO_SHIP", "İzmir, Antalya, Tokyo, Miami ve Dubai deniz hatlarında dev kargo taşıyıcı", isWatercraft = true)
}

data class CityCargoContract(
    val id: String,
    val title: String,
    val recipientName: String,
    val targetZoneLabel: String,
    val targetX: Float,
    val targetZ: Float,
    val baseRewardGold: Int,
    val xpReward: Int,
    val distanceMeters: Int,
    val orderNumber: String = "#1042",
    val deliveryCode: String = "4829",
    val hasScammer: Boolean = false,
    val scammerName: String = "",
    val scammerClaimCode: String = "",
    val scammerPitch: String = "",
    val realCustomerPitch: String = "",
    val scammerOffsetX: Float = 2.1f,
    val scammerOffsetZ: Float = 0.6f,
    val realPersonIsFirst: Boolean = true,
    val scammerExposed: Boolean = false
)

enum class CratePayloadKind {
    CREATURE,
    PAIR,
    HABITAT,
    SUPPLY_MILLET,
    SUPPLY_MED
}

data class CargoCrateItem(
    val id: String,
    val label: String,
    val payloadKind: CratePayloadKind,
    val deliveryCode: String,
    val kind: CreatureKind = CreatureKind.BIRD,
    val speciesId: String = "",
    val morphOrVariantId: String = "",
    val targetHabitatId: Long = 0L,
    val forSale: Boolean = true,
    val forcedSex: Sex? = null,
    val habitatType: HabitatType? = null,
    val targetZone: WorldZone = WorldZone.SHOP,
    val worldX: Float = 4.5f,
    val worldZ: Float = -1.6f,
    val needsCourierCode: Boolean = false
)

enum class CourierPhase {
    WALKING_IN,
    WAITING_CODE,
    WALKING_OUT
}

data class CourierProfile(
    val id: String,
    val courierName: String,
    val worldX: Float,
    val worldZ: Float,
    val phase: CourierPhase,
    val expectedCode: String,
    val cratesCount: Int,
    val summaryLabel: String
)

data class EscapedThiefCase(
    val id: String,
    val thiefName: String,
    val stolenGold: Int,
    val stolenCreatureName: String = "",
    val stolenCreatureKind: CreatureKind = CreatureKind.BIRD,
    val stolenSpeciesId: String = "",
    val stolenMorphOrVariantId: String = "",
    val targetHabitatId: Long = 0L,
    val coatColorLabel: String,
    val accessoryLabel: String,
    val fleeDirectionLabel: String,
    val reportedToPolice: Boolean = false,
    val clueAccuracy: Int = 0,
    val searchProgress: Float = 0f,
    val capturedByPolice: Boolean = false,
    val claimedReward: Boolean = false
)

enum class PolicePhase {
    APPROACHING,
    WAITING_CITATIONS,
    ARRESTING,
    LEAVING
}

data class PoliceOfficerProfile(
    val id: String,
    val officerName: String,
    val rankTitle: String,
    val worldX: Float,
    val worldZ: Float,
    val phase: PolicePhase,
    val taxDueAtDispatch: Int,
    val fineAmount: Int,
    val chaseTimerSec: Float,
    val reason: String
)

data class PoliceArrestSummary(
    val officerName: String,
    val taxOwed: Int,
    val fineApplied: Int,
    val cashSeized: Int,
    val remainingDebt: Int,
    val reputationLost: Int,
    val message: String
)

enum class CreatureKind {
    BIRD,
    FISH
}

enum class Sex {
    MALE,
    FEMALE
}

enum class BirdPersonality(val label: String, val chirpBonus: Float) {
    CURIOUS("Meraklı", 1.2f),
    SHY("Çekingen", 0.8f),
    TALKATIVE("Konuşkan", 1.4f),
    SLEEPY("Uykucu", 0.7f),
    PLAYFUL("Oyuncu", 1.3f)
}

enum class FishTemperament(val label: String) {
    PEACEFUL("Barışçıl"),
    SCHOOLING("Sürü Balığı"),
    BETTA_TERRITORIAL("Bölgeci (Erkek Kavga)"),
    NOCTURNAL("Gececi Dip"),
    PREDATOR("Avcı")
}

enum class DiseaseType(
    val title: String,
    val isBird: Boolean,
    val symptom: String,
    val treatmentName: String,
    val warningNote: String
) {
    NONE("Sağlıklı", true, "", "", ""),
    BIRD_COLD("Üşütme & Kabarma", true, "Tüyleri kabarmış, halsiz", "Sıcaklık + Vitamin", "Kafesi sıcak tutun"),
    BIRD_MITES("Tüy Akarı", true, "Sürekli kaşınma ve tüy dökülmesi", "Veteriner Spreyi", "Kafes tabanını dezenfekte edin"),
    BIRD_DIGESTIVE("Sindirim Sorunu", true, "Bayat su/yem kaynaklı halsizlik", "Probiyotik & Veteriner", "Bayat suyu hemen değiştirin"),
    FISH_ICH("Beyaz Benek (Ich)", false, "Vücutta tuz tanesi gibi beyaz noktalar", "Isı Artışı + Metilen", "Yüksek ısı oksijeni düşürür!"),
    FISH_COLUMNARIS("Columnaris", false, "Ağız ve sırtta pamuksu lekeler", "Antibiyotik Tedavisi", "Antibiyotik filtre bakterilerini azaltır!"),
    FISH_VELVET("Kadife Hastalığı", false, "Altın tozu görünümü ve sürtünme", "Bakır İlacı + Karanlık", "DİKKAT: Bakır karides/salyangozları öldürür!"),
    FISH_FIN_ROT("Yüzgeç Erimesi", false, "Yıpranmış ve kısalan yüzgeç uçları", "Su Değişimi + Tuz/İlaç", "Amonyak ve nitriti sıfırlayın")
}

enum class ActiveTool(val title: String, val description: String) {
    INTERACT("Dokun / Seç", "Seç, sev, öttür veya incele"),
    FEED_BIRD("Kuş Yemi", "Yemlik doldur veya dal darı ver"),
    WATER_BIRD("Taze Su", "Sulukları taze suyla doldur"),
    CLEAN_CAGE("Kafes Temizle", "Tabanı temizle ve dezenfekte et"),
    COVER_CAGE("Gece Örtüsü", "Kafes örtüsünü aç/kapat"),
    FREE_FLIGHT("Odaya Sal", "Kuşu uçur veya tüneğe çağır"),
    FEED_FISH("Balık Yemi", "Günde en fazla 2 öğün ideal yemleme"),
    SIPHON_TANK("Dip Çekimi", "Sifonla dip temizliği + %25 su değişimi"),
    ALGAE_SCRAPE("Yosun Kazı", "Camdaki yosunları ve filtreyi temizle"),
    NET_CATCH("Balık Kepçesi", "Müşterinin istediği balığı kovalayıp yakala"),
    TREAT_VET("Veteriner / İlaç", "Hastalık teşhisi ve ilaç tedavisi"),
    BUILD_MODE("Dünya İnşası", "Serbest arsa ve odalara yapı/dekor ekle")
}

enum class HabitatType(
    val title: String,
    val isAquatic: Boolean,
    val capacity: Int,
    val volumeLiters: Int,
    val price: Int,
    val unlockLevel: Int
) {
    // 13 Bird Habitats (Realistic capacities: 2 for standard/breeder cages, 4-6 for flight, 8-14 for aviaries)
    CAGE_STARTER("Başlangıç Kafesi", false, 2, 0, 120, 1),
    CAGE_DOME("Kubbeli Pirinç Kafes", false, 2, 0, 260, 2),
    CAGE_BREEDER("Çift Bölmeli Üretim Kafesi", false, 2, 0, 380, 3),
    CAGE_BAMBOO("Bambu El Yapımı Kafes", false, 2, 0, 320, 4),
    CAGE_TROPICAL_PALM("Tropikal Palmiye Kafesi", false, 3, 0, 460, 4),
    CAGE_FLIGHT("Geniş Uçuş Kafesi", false, 4, 0, 620, 5),
    CAGE_GOLD("Altın Saray Kafesi", false, 3, 0, 880, 7),
    CAGE_WOOD_HOUSE("Ahşap Kuşhane", false, 6, 0, 1100, 9),
    CAGE_CORNER("Köşe Panorama Kafesi", false, 3, 0, 740, 10),
    CAGE_PANORAMA_LOFT("Çift Katlı Teras Kuşhanesi", false, 5, 0, 1280, 11),
    CAGE_HANGING("Asma Botanik Kafes", false, 2, 0, 520, 12),
    CAGE_GLASS_TERRARIUM("Cam Kuş Teraryumu", false, 3, 0, 960, 14),
    CAGE_SMART("Akıllı Otomatik Kafes", false, 4, 0, 1450, 18),
    AVIARY_INDOOR("Oda İçi Papağan Voliyeri", false, 8, 0, 2200, 20),
    AVIARY_GARDEN("Dev Açık Hava Voliyeri", false, 14, 0, 3400, 1),

    // Aquariums & Ponds
    TANK_NANO("Nano Bitkili Tank (30L)", true, 6, 30, 180, 1),
    TANK_STANDARD("Klasik Cam Akvaryum (80L)", true, 12, 80, 420, 1),
    TANK_PALUDARIUM("Doğal Paludaryum (110L)", true, 16, 110, 680, 4),
    TANK_AQUASCAPE("Rimless Doğal Akvaryum (160L)", true, 20, 160, 890, 4),
    TANK_BREEDING("Üretim ve Yavru Tankı (60L)", true, 14, 60, 540, 3),
    TANK_CORAL_REEF("Mercan Resifi Akvaryumu (240L)", true, 24, 240, 1450, 8),
    TANK_SHOWCASE("Dev Okyanus Vitrini (350L)", true, 32, 350, 2400, 12),
    POND_KOI("Doğal Koi & Nilüfer Göleti", true, 28, 600, 1800, 1),
    POND_JAPANESE_GARDEN("Zen Japon Bahçesi Havuzu", true, 32, 750, 2350, 6),
    POND_WATERFALL("Şelaleli Ekosistem Havuzu", true, 36, 900, 2900, 1)
}

enum class DominanceType {
    DOMINANT,
    RECESSIVE,
    CO_DOMINANT,
    SEX_LINKED
}

data class BirdSpecies(
    val id: String,
    val name: String,
    val basePrice: Int,
    val unlockLevel: Int,
    val canTalk: Boolean,
    val idealTempMin: Float,
    val idealTempMax: Float,
    val sizeScale: Float,
    val hasCrest: Boolean,
    val tailLength: Float,
    val songPitchHz: Float,
    val description: String
)

data class BirdMorph(
    val id: String,
    val name: String,
    val bodyColor: Color,
    val wingColor: Color,
    val bellyColor: Color,
    val cheekColor: Color,
    val crestColor: Color,
    val dominance: DominanceType,
    val rarityMultiplier: Float,
    val isMutation: Boolean
)

data class FishSpecies(
    val id: String,
    val name: String,
    val basePrice: Int,
    val unlockLevel: Int,
    val minLiters: Int,
    val tempMin: Float,
    val tempMax: Float,
    val phMin: Float,
    val phMax: Float,
    val temperament: FishTemperament,
    val schoolingMin: Int,
    val isInvertebrate: Boolean,
    val isLivebearer: Boolean,
    val sizeScale: Float,
    val finFlow: Float,
    val description: String
)

data class FishVariant(
    val id: String,
    val name: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val finColor: Color,
    val rarityMultiplier: Float,
    val hasMetallicGlow: Boolean
)

data class SandboxCatalogItem(
    val id: String,
    val name: String,
    val category: SandboxCategory,
    val price: Int,
    val unlockLevel: Int,
    val primaryColor: Color,
    val accentColor: Color,
    val createsHabitatType: HabitatType? = null,
    val ecoBonus: Int = 1,
    val description: String
)

enum class SandboxCategory(val title: String) {
    TERRAIN("Zemin & Yol"),
    WATER("Gölet & Şelale"),
    AVIARY("Voliyer & Kafes"),
    FLORA("Ağaç & Bitki"),
    DECOR("Mobilya & Fener"),
    SHOP_THEME("Dükkan & Stil")
}

data class AquaticPlantDef(
    val id: String,
    val name: String,
    val price: Int,
    val nitrateAbsorbRate: Float,
    val oxygenBoost: Float,
    val isFloating: Boolean,
    val color: Color
)

data class CustomerProfile(
    val id: String,
    val archetypeTitle: String,
    val personality: BirdPersonality,
    val requestedKind: CreatureKind,
    val requestedSpeciesId: String,
    val requestedMorphOrVariantId: String?,
    val maxBudget: Int,
    val currentOffer: Int,
    val patience: Float,
    val maxPatience: Float,
    val isVip: Boolean,
    val dialog: String
)

data class TabletOrder(
    val id: String,
    val customerGroup: String,
    val kind: CreatureKind,
    val speciesId: String,
    val count: Int,
    val rewardGold: Int,
    val reputationBonus: Int,
    val expiresOnDay: Int
)

data class DailyQuest(
    val id: String,
    val title: String,
    val targetCount: Int,
    val progress: Int,
    val rewardGold: Int,
    val claimed: Boolean
)

data class InternationalTradePartner(
    val code: String,
    val flag: String,
    val countryName: String,
    val hubCity: String,
    val exportTitle: String,
    val importItemTitle: String,
    val preferredKind: CreatureKind,
    val importCostGold: Int,
    val baseExportGold: Int,
    val baseTransitSec: Float,
    val customsRate: Float,
    val airBonusMultiplier: Float,
    val description: String
)

data class ActiveIntlShipment(
    val id: String,
    val countryCode: String,
    val title: String,
    val investedGold: Int,
    val expectedPayoutGold: Int,
    val vehicleUsedTitle: String,
    val progressSec: Float,
    val totalDurationSec: Float,
    val xpReward: Int
)

data class StockTicker(
    val symbol: String,
    val name: String,
    val price: Int,
    val prevPrice: Int,
    val ownedShares: Int
)

enum class HeistToolType(
    val title: String,
    val price: Int,
    val lockBonus: Float,
    val stealthBonus: Float,
    val description: String
) {
    LOCKPICK("Profesyonel Maymuncuk", 240, 0.22f, 0.10f, "Kasa şifre alanını %22 genişletir"),
    JAMMER("Polis Sinyal Bozucu", 520, 0.08f, 0.30f, "Aranma yıldızı riskini %30 düşürür"),
    THERMITE("Termal Kasa Kesici", 920, 0.30f, 0.18f, "Zırhlı kasalarda dev ganimet +%20 bonus verir")
}

data class HeistTarget(
    val id: String,
    val title: String,
    val locationLabel: String,
    val riskLabel: String,
    val pinsRequired: Int,
    val sweetSpotWidth: Float,
    val minLootGold: Int,
    val maxLootGold: Int,
    val wantedStarsAdd: Int,
    val grantsExoticCrate: Boolean,
    val minLevel: Int,
    val description: String
)

data class RaceWaypoint(
    val x: Float,
    val y: Float,
    val z: Float
)

data class RaceCourse(
    val id: String,
    val title: String,
    val requiresAircraft: Boolean,
    val timeLimitSec: Float,
    val rewardGold: Int,
    val xpReward: Int,
    val waypoints: List<RaceWaypoint>,
    val description: String
)

data class ActiveRaceState(
    val courseId: String,
    val title: String,
    val requiresAircraft: Boolean,
    val currentWaypointIndex: Int,
    val totalWaypoints: Int,
    val timeLeftSec: Float,
    val elapsedSec: Float,
    val targetX: Float,
    val targetY: Float,
    val targetZ: Float
)

data class PlayableCityDef(
    val id: String,
    val name: String,
    val countryLabel: String,
    val climateLabel: String,
    val marketBonusPct: Int,
    val cargoBonusMultiplier: Float,
    val arrivalX: Float,
    val arrivalZ: Float,
    val skyTintR: Float,
    val skyTintG: Float,
    val skyTintB: Float,
    val groundTintR: Float,
    val groundTintG: Float,
    val groundTintB: Float,
    val description: String,
    val seaWorldX: Float = 0f,
    val seaWorldZ: Float = 0f
)

enum class BranchWorkerRole(
    val title: String,
    val hireCost: Int,
    val passiveGoldPerMin: Int,
    val repPerTick: Float,
    val description: String
) {
    CASHIER("Kasiyer", 260, 18, 0.05f, "Kasada hızlı satış yapar ve mağaza cirosunu artırır."),
    CARETAKER("Hayvan Bakıcısı", 340, 24, 0.12f, "Şubedeki kafesleri ve akvaryumları bakımlı tutar."),
    COURIER("Şube Kuryesi", 420, 32, 0.08f, "İlçe içi paket ve yem siparişlerini hızlandırır."),
    VET_TECH("Şube Veteriner Teknisyeni", 560, 44, 0.18f, "Hastalıkları önler, VIP müşteri memnuniyeti sağlar."),
    MANAGER("Zincir Şube Müdürü", 820, 68, 0.25f, "Tüm personeli koordine edip şube kârını katlar.")
}

data class ChainBranchDef(
    val id: String,
    val name: String,
    val cityId: String,
    val districtLabel: String,
    val purchasePrice: Int,
    val baseGoldPerMin: Int,
    val worldX: Float,
    val worldZ: Float,
    val accentHex: Long,
    val description: String
)

data class ChainBranchState(
    val id: String,
    val level: Int = 1,
    val workers: Map<BranchWorkerRole, Int> = emptyMap(),
    val totalEarnedGold: Int = 0
) {
    val totalWorkerCount: Int
        get() = workers.values.sum()
}
