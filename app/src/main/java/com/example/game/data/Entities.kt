package com.example.game.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.game.model.BirdPersonality
import com.example.game.model.CreatureKind
import com.example.game.model.DiseaseType
import com.example.game.model.HabitatType
import com.example.game.model.Sex
import com.example.game.model.VehicleType
import com.example.game.model.WorldZone

@Entity(tableName = "habitats")
data class HabitatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val zone: WorldZone,
    val type: HabitatType,
    val title: String,
    val gridX: Int,
    val gridY: Int,
    // Bird & shared habitat metrics
    val cleanliness: Float = 95f,
    val foodLevel: Float = 85f,
    val waterFreshness: Float = 95f,
    val hasBath: Boolean = false,
    val hasCuttlebone: Boolean = true,
    val isCovered: Boolean = false,
    val toysCsv: String = "salincak,zil",
    // Aquatic & nitrogen cycle metrics
    val substrateType: String = "SILICA",
    val waterFillPercent: Float = 100f,
    val tempC: Float = 24.5f,
    val targetTempC: Float = 25.0f,
    val ph: Float = 7.0f,
    val kh: Float = 5.0f,
    val gh: Float = 7.0f,
    val ammonia: Float = 0.0f,
    val nitrite: Float = 0.0f,
    val nitrate: Float = 8.0f,
    val bacteriaLevel: Float = 75f,
    val oxygen: Float = 92f,
    val algaeLevel: Float = 5f,
    val hasHeater: Boolean = true,
    val hasFilter: Boolean = true,
    val filterDirtiness: Float = 10f,
    val hasAirStone: Boolean = true,
    val hasCo2: Boolean = false,
    val lightOn: Boolean = true,
    val plantsCsv: String = "anubias,java_fern",
    val fedTodayCount: Int = 0,
    val lastFedDay: Int = 1
)

@Entity(tableName = "creatures")
data class CreatureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitatId: Long,
    val kind: CreatureKind,
    val speciesId: String,
    val morphOrVariantId: String,
    val carrierGeneId: String,
    val dnaTested: Boolean = false,
    val name: String,
    val ringCode: String = "",
    val sex: Sex,
    val personality: BirdPersonality = BirdPersonality.CURIOUS,
    val ageDays: Float = 3.0f,
    val growthStage: Int = 2, // 0 = Chick/Fry, 1 = Juvenile, 2 = Adult
    val hunger: Float = 82f,
    val thirst: Float = 88f,
    val rest: Float = 90f,
    val social: Float = 78f,
    val funScore: Float = 80f,
    val careScore: Float = 86f,
    val health: Float = 98f,
    val bond: Float = 35f,
    val healthyStreakDays: Float = 1.0f,
    val isMolting: Boolean = false,
    val isFreeFlying: Boolean = false,
    val disease: DiseaseType = DiseaseType.NONE,
    val learnedWordsCsv: String = "",
    val trainingTargetWord: String = "",
    val trainingProgress: Int = 0,
    val isOnSale: Boolean = false,
    val salePrice: Int = 100,
    val posX: Float = 0.5f,
    val posY: Float = 0.5f,
    val velX: Float = 0.02f,
    val velY: Float = 0.01f,
    val lastFedMs: Long = System.currentTimeMillis(),
    val unfedHours: Float = 0f
)

@Entity(tableName = "eggs_fry")
data class EggFryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitatId: Long,
    val kind: CreatureKind,
    val speciesId: String,
    val morphOrVariantId: String,
    val carrierGeneId: String,
    val progress: Float = 0f,
    val candled: Boolean = false,
    val fertile: Boolean = true,
    val parentNames: String = "",
    val idealTempC: Float = 37.2f
)

@Entity(tableName = "sandbox_tiles")
data class SandboxTileEntity(
    @PrimaryKey val key: String,
    val gridX: Int,
    val gridY: Int,
    val zone: WorldZone,
    val itemId: String,
    val themeVariant: Int = 0,
    val rotation: Int = 0
)

@Entity(tableName = "player_state")
data class PlayerStateEntity(
    @PrimaryKey val id: Int = 1,
    val gold: Int = 220,
    val level: Int = 1,
    val xp: Int = 0,
    val reputation: Int = 5,
    val dayCount: Int = 1,
    val calendarDay: Int = 1,
    val timeOfDay: Float = 0.34f, // 0..1 (0.25 morning, 0.5 noon, 0.78 evening, 0.92 night)
    val weather: String = "SUNNY",
    val shopThemeId: String = "shop_paint_lagoon",
    val hasApprentice: Boolean = false,
    val hasCashier: Boolean = false,
    val backroomUnlocked: Boolean = false,
    val upstairsUnlocked: Boolean = false,
    val rentDue: Int = 0,
    val rentSealed: Boolean = false,
    val taxDue: Int = 0,
    val taxOverdueDays: Int = 0,
    val policeFineDue: Int = 0,
    val jailPenaltyCount: Int = 0,
    val totalTaxesPaid: Int = 0,
    val wantedLevel: Int = 0,
    val bankSavings: Int = 0,
    val loanDebt: Int = 0,
    val heistsCompleted: Int = 0,
    val tradeDealsDone: Int = 0,
    val ownedToolsCsv: String = "",
    val stocksCsv: String = "AKVA:100:100:0,TROP:145:145:0,JETK:230:230:0,EGZO:185:185:0",
    val intlShipmentsJson: String = "",
    val ownedVehiclesCsv: String = "",
    val activeVehicle: VehicleType = VehicleType.NONE,
    val parkedVehicleType: VehicleType = VehicleType.NONE,
    val parkedVehicleX: Float = 9.2f,
    val parkedVehicleZ: Float = 6.2f,
    val cityDeliveriesDone: Int = 0,
    val pendingCratesJson: String = "",
    val escapedCasesJson: String = "",
    val shopOpen: Boolean = true,
    val hasSecurityAlarm: Boolean = false,
    val thievesCaught: Int = 0,
    val creativeMode: Boolean = false,
    val soundEnabled: Boolean = true,
    val weeklyBirdId: String = "cockatiel",
    val weeklyFishId: String = "discus",
    val albumUnlockedCsv: String = "",
    val achievementsCsv: String = "",
    val questsStateCsv: String = "feed:0/3:90:0,clean:0/2:110:0,sell:0/1:140:0",
    val tabletOrdersCsv: String = "Mahalle İlkokulu İçin 1 Muhabbet Kuşu|BIRD|budgie|1|165|2",
    val milletCount: Int = 2,
    val medicineCount: Int = 1,
    val currentCityId: String = "MERKEZ",
    val chainBranchesJson: String = "",
    val lastTurkeyDateKey: String = "",
    val lastSavedMs: Long = System.currentTimeMillis()
)
