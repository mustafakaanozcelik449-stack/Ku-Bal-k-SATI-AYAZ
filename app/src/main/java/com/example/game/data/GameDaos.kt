package com.example.game.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.game.model.BirdPersonality
import com.example.game.model.CreatureKind
import com.example.game.model.DiseaseType
import com.example.game.model.HabitatType
import com.example.game.model.Sex
import com.example.game.model.VehicleType
import com.example.game.model.WorldZone
import kotlinx.coroutines.flow.Flow

class GameConverters {
    @TypeConverter fun fromZone(v: WorldZone): String = v.name
    @TypeConverter fun toZone(v: String): WorldZone = runCatching { WorldZone.valueOf(v) }.getOrDefault(WorldZone.ROOM)

    @TypeConverter fun fromHabitatType(v: HabitatType): String = v.name
    @TypeConverter fun toHabitatType(v: String): HabitatType = runCatching { HabitatType.valueOf(v) }.getOrDefault(HabitatType.CAGE_STARTER)

    @TypeConverter fun fromKind(v: CreatureKind): String = v.name
    @TypeConverter fun toKind(v: String): CreatureKind = runCatching { CreatureKind.valueOf(v) }.getOrDefault(CreatureKind.BIRD)

    @TypeConverter fun fromSex(v: Sex): String = v.name
    @TypeConverter fun toSex(v: String): Sex = runCatching { Sex.valueOf(v) }.getOrDefault(Sex.MALE)

    @TypeConverter fun fromPersonality(v: BirdPersonality): String = v.name
    @TypeConverter fun toPersonality(v: String): BirdPersonality = runCatching { BirdPersonality.valueOf(v) }.getOrDefault(BirdPersonality.CURIOUS)

    @TypeConverter fun fromDisease(v: DiseaseType): String = v.name
    @TypeConverter fun toDisease(v: String): DiseaseType = runCatching { DiseaseType.valueOf(v) }.getOrDefault(DiseaseType.NONE)

    @TypeConverter fun fromVehicle(v: VehicleType): String = v.name
    @TypeConverter fun toVehicle(v: String): VehicleType = runCatching { VehicleType.valueOf(v) }.getOrDefault(VehicleType.NONE)
}

@Dao
interface HabitatDao {
    @Query("SELECT * FROM habitats ORDER BY id ASC")
    fun observeAll(): Flow<List<HabitatEntity>>

    @Query("SELECT * FROM habitats ORDER BY id ASC")
    suspend fun getAllNow(): List<HabitatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(habitat: HabitatEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(habitats: List<HabitatEntity>)

    @Query("DELETE FROM habitats WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CreatureDao {
    @Query("SELECT * FROM creatures ORDER BY id ASC")
    fun observeAll(): Flow<List<CreatureEntity>>

    @Query("SELECT * FROM creatures ORDER BY id ASC")
    suspend fun getAllNow(): List<CreatureEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(creature: CreatureEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(creatures: List<CreatureEntity>)

    @Query("DELETE FROM creatures WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM creatures WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}

@Dao
interface EggFryDao {
    @Query("SELECT * FROM eggs_fry ORDER BY id ASC")
    fun observeAll(): Flow<List<EggFryEntity>>

    @Query("SELECT * FROM eggs_fry ORDER BY id ASC")
    suspend fun getAllNow(): List<EggFryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(egg: EggFryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(eggs: List<EggFryEntity>)

    @Query("DELETE FROM eggs_fry WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SandboxDao {
    @Query("SELECT * FROM sandbox_tiles")
    fun observeAll(): Flow<List<SandboxTileEntity>>

    @Query("SELECT * FROM sandbox_tiles")
    suspend fun getAllNow(): List<SandboxTileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(tile: SandboxTileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tiles: List<SandboxTileEntity>)

    @Query("DELETE FROM sandbox_tiles WHERE key = :key")
    suspend fun deleteByKey(key: String)
}

@Dao
interface PlayerStateDao {
    @Query("SELECT * FROM player_state WHERE id = 1")
    fun observe(): Flow<PlayerStateEntity?>

    @Query("SELECT * FROM player_state WHERE id = 1")
    suspend fun getNow(): PlayerStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(state: PlayerStateEntity)
}

@Database(
    entities = [
        HabitatEntity::class,
        CreatureEntity::class,
        EggFryEntity::class,
        SandboxTileEntity::class,
        PlayerStateEntity::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(GameConverters::class)
abstract class AppGameDatabase : RoomDatabase() {
    abstract fun habitatDao(): HabitatDao
    abstract fun creatureDao(): CreatureDao
    abstract fun eggFryDao(): EggFryDao
    abstract fun sandboxDao(): SandboxDao
    abstract fun playerStateDao(): PlayerStateDao
}
