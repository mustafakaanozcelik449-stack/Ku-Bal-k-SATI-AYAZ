package com.example.game.data

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import com.example.game.model.BirdPersonality
import com.example.game.model.CreatureKind
import com.example.game.model.HabitatType
import com.example.game.model.Sex
import com.example.game.model.WorldZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WorldRepository(context: Context) {

    private val db: AppGameDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppGameDatabase::class.java,
        "kus_akva_world.db"
    ).fallbackToDestructiveMigration().build()

    val habitatDao = db.habitatDao()
    val creatureDao = db.creatureDao()
    val eggFryDao = db.eggFryDao()
    val sandboxDao = db.sandboxDao()
    val playerStateDao = db.playerStateDao()

    data class LoadedWorld(
        val player: PlayerStateEntity,
        val habitats: List<HabitatEntity>,
        val creatures: List<CreatureEntity>,
        val eggs: List<EggFryEntity>,
        val tiles: List<SandboxTileEntity>
    )

    suspend fun loadOrSeedWorld(): LoadedWorld = withContext(Dispatchers.IO) {
        var player = playerStateDao.getNow()
        var habitats = habitatDao.getAllNow()
        var creatures = creatureDao.getAllNow()
        var eggs = eggFryDao.getAllNow()
        var tiles = sandboxDao.getAllNow()

        if (player == null || habitats.isEmpty()) {
            player = PlayerStateEntity()
            playerStateDao.save(player)

            // Humble starter shop setup: 1 starter cage (cap 2) + 1 nano tank (cap 6), 0 creatures so player builds from scratch
            habitatDao.upsert(
                HabitatEntity(
                    zone = WorldZone.SHOP,
                    type = HabitatType.CAGE_STARTER,
                    title = "Başlangıç Kafesi",
                    gridX = 3,
                    gridY = -6,
                    cleanliness = 100f,
                    foodLevel = 100f,
                    waterFreshness = 100f,
                    hasBath = false,
                    hasCuttlebone = false,
                    toysCsv = "salincak"
                )
            )
            habitatDao.upsert(
                HabitatEntity(
                    zone = WorldZone.SHOP,
                    type = HabitatType.TANK_NANO,
                    title = "Başlangıç Akvaryumu",
                    gridX = 10,
                    gridY = -6,
                    substrateType = "SILICA",
                    tempC = 24.5f,
                    targetTempC = 25.0f,
                    ph = 7.0f,
                    ammonia = 0.0f,
                    nitrite = 0.0f,
                    nitrate = 4.0f,
                    bacteriaLevel = 80f,
                    oxygen = 95f,
                    plantsCsv = "anubias"
                )
            )

            // Seed scenic props across the expanded XL neighborhood & gardens
            val starterTiles = mutableListOf(
                SandboxTileEntity("17,-14", 17, -14, WorldZone.SANDBOX, "tree_sakura"),
                SandboxTileEntity("24,-15", 24, -15, WorldZone.SANDBOX, "tree_olive"),
                SandboxTileEntity("30,-14", 30, -14, WorldZone.SANDBOX, "tree_palm"),
                SandboxTileEntity("17,-7", 17, -7, WorldZone.SANDBOX, "tree_sakura"),
                SandboxTileEntity("29,-7", 29, -7, WorldZone.SANDBOX, "tree_olive"),
                SandboxTileEntity("16,-2", 16, -2, WorldZone.SANDBOX, "decor_lantern"),
                SandboxTileEntity("22,-2", 22, -2, WorldZone.SANDBOX, "decor_lantern"),
                SandboxTileEntity("24,-1", 24, -1, WorldZone.SANDBOX, "decor_gazebo"),
                SandboxTileEntity("22,-10", 22, -10, WorldZone.SANDBOX, "decor_fountain"),
                SandboxTileEntity("-23,11", -23, 11, WorldZone.STREET, "decor_fountain"),
                SandboxTileEntity("-21,3", -21, 3, WorldZone.STREET, "tree_sakura"),
                SandboxTileEntity("1,11", 1, 11, WorldZone.STREET, "decor_gazebo"),
                SandboxTileEntity("-4,3", -4, 3, WorldZone.STREET, "tree_sakura"),
                SandboxTileEntity("12,3", 12, 3, WorldZone.STREET, "tree_olive"),
                SandboxTileEntity("36,-14", 36, -14, WorldZone.SANDBOX, "tree_sakura"),
                SandboxTileEntity("44,-14", 44, -14, WorldZone.SANDBOX, "tree_palm"),
                SandboxTileEntity("4,3", 4, 3, WorldZone.STREET, "decor_lantern"),
                SandboxTileEntity("9,3", 9, 3, WorldZone.STREET, "decor_lantern"),
                SandboxTileEntity("36,3", 36, 3, WorldZone.STREET, "decor_lantern"),
                SandboxTileEntity("45,3", 45, 3, WorldZone.STREET, "decor_lantern")
            )
            sandboxDao.upsertAll(starterTiles)

            habitats = habitatDao.getAllNow()
            creatures = creatureDao.getAllNow()
            eggs = eggFryDao.getAllNow()
            tiles = sandboxDao.getAllNow()
        }

        LoadedWorld(player, habitats, creatures, eggs, tiles)
    }

    suspend fun saveWorldSnapshot(
        player: PlayerStateEntity,
        habitats: List<HabitatEntity>,
        creatures: List<CreatureEntity>,
        eggs: List<EggFryEntity>,
        removedCreatureIds: List<Long> = emptyList()
    ) = withContext(Dispatchers.IO) {
        db.withTransaction {
            playerStateDao.save(player.copy(lastSavedMs = System.currentTimeMillis()))
            habitatDao.upsertAll(habitats)
            if (removedCreatureIds.isNotEmpty()) {
                creatureDao.deleteByIds(removedCreatureIds)
            }
            creatureDao.upsertAll(creatures)
            eggFryDao.upsertAll(eggs)
        }
    }
}
