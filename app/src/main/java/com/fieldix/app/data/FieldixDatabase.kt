package com.fieldix.app.data

import android.content.Context
import android.util.Base64
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "waypoints")
data class WaypointEntity(
    @PrimaryKey val wptNo: String,
    val date: String,
    val geologist: String,
    val profileNo: String,
    val xUtm: String,
    val yUtm: String,
    val zUtm: String
)

@Entity(
    tableName = "lithology_records",
    foreignKeys = [ForeignKey(
        entity = WaypointEntity::class,
        parentColumns = ["wptNo"],
        childColumns = ["waypointNo"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["waypointNo"])]
)
data class LithologyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val waypointNo: String,
    val lithology: String,
    val colour: String,
    val colourModifier: String,
    val contact: String
)

@Entity(
    tableName = "min_alt_records",
    foreignKeys = [ForeignKey(
        entity = WaypointEntity::class,
        parentColumns = ["wptNo"],
        childColumns = ["waypointNo"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["waypointNo"])]
)
data class MinAltEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val waypointNo: String,
    val mineralization: String,
    val altWeak: String,
    val altModerate: String,
    val altStrong: String
)

@Entity(
    tableName = "structural_records",
    foreignKeys = [ForeignKey(
        entity = WaypointEntity::class,
        parentColumns = ["wptNo"],
        childColumns = ["waypointNo"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["waypointNo"])]
)
data class StructuralEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val waypointNo: String,
    val structure: String,
    val azimuth: String,
    val dip: String,
    val dipDirection: String,
    val length: String,
    val thickness: String
)

@Entity(
    tableName = "fault_records",
    foreignKeys = [ForeignKey(
        entity = WaypointEntity::class,
        parentColumns = ["wptNo"],
        childColumns = ["waypointNo"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["waypointNo"])]
)
data class FaultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val waypointNo: String,
    val typeFault: String,
    val azimuth: String,
    val dip: String,
    val dipDirection: String,
    val rake: String
)

@Entity(
    tableName = "sample_desc_records",
    foreignKeys = [ForeignKey(
        entity = WaypointEntity::class,
        parentColumns = ["wptNo"],
        childColumns = ["waypointNo"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["waypointNo"]), Index(value = ["sampleId"])]
)
data class SampleDescEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val waypointNo: String,
    val sampleId: String,
    val analysisType: String,
    val property: String,
    val picNum: String,
    val description: String
)

@Entity(tableName = "migration_state")
data class MigrationStateEntity(
    @PrimaryKey val migrationKey: String,
    val completedAtEpochMs: Long
)

@Dao
interface FieldixDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaypoint(point: WaypointEntity)

    @Update
    suspend fun updateWaypoint(point: WaypointEntity)

    @Query("SELECT * FROM waypoints ORDER BY CAST(wptNo AS INTEGER)")
    fun observeWaypoints(): Flow<List<WaypointEntity>>

    @Query("SELECT * FROM waypoints ORDER BY CAST(wptNo AS INTEGER)")
    suspend fun getWaypoints(): List<WaypointEntity>

    @Query("SELECT * FROM lithology_records ORDER BY id")
    suspend fun getAllLithology(): List<LithologyEntity>

    @Query("SELECT * FROM min_alt_records ORDER BY id")
    suspend fun getAllMinAlt(): List<MinAltEntity>

    @Query("SELECT * FROM structural_records ORDER BY id")
    suspend fun getAllStructural(): List<StructuralEntity>

    @Query("SELECT * FROM fault_records ORDER BY id")
    suspend fun getAllFaults(): List<FaultEntity>

    @Query("SELECT * FROM sample_desc_records ORDER BY id")
    suspend fun getAllSampleDesc(): List<SampleDescEntity>

    @Query("SELECT * FROM waypoints WHERE wptNo = :number LIMIT 1")
    suspend fun getWaypoint(number: String): WaypointEntity?

    @Query("DELETE FROM waypoints WHERE wptNo = :number")
    suspend fun deleteWaypoint(number: String)

    @Insert
    suspend fun insertLithology(record: LithologyEntity): Long

    @Query("DELETE FROM lithology_records WHERE id = :id")
    suspend fun deleteLithology(id: Long)

    @Update
    suspend fun updateLithology(record: LithologyEntity)

    @Query("SELECT * FROM lithology_records ORDER BY id")
    fun observeLithology(): Flow<List<LithologyEntity>>

    @Query("SELECT * FROM lithology_records WHERE waypointNo = :number ORDER BY id")
    fun observeLithologyForPoint(number: String): Flow<List<LithologyEntity>>

    @Insert
    suspend fun insertMinAlt(record: MinAltEntity): Long

    @Query("DELETE FROM min_alt_records WHERE id = :id")
    suspend fun deleteMinAlt(id: Long)

    @Update
    suspend fun updateMinAlt(record: MinAltEntity)

    @Query("SELECT * FROM min_alt_records ORDER BY id")
    fun observeMinAlt(): Flow<List<MinAltEntity>>

    @Query("SELECT * FROM min_alt_records WHERE waypointNo = :number ORDER BY id")
    fun observeMinAltForPoint(number: String): Flow<List<MinAltEntity>>

    @Insert
    suspend fun insertStructural(record: StructuralEntity): Long

    @Query("DELETE FROM structural_records WHERE id = :id")
    suspend fun deleteStructural(id: Long)

    @Update
    suspend fun updateStructural(record: StructuralEntity)

    @Query("SELECT * FROM structural_records ORDER BY id")
    fun observeStructural(): Flow<List<StructuralEntity>>

    @Query("SELECT * FROM structural_records WHERE waypointNo = :number ORDER BY id")
    fun observeStructuralForPoint(number: String): Flow<List<StructuralEntity>>

    @Insert
    suspend fun insertFault(record: FaultEntity): Long

    @Query("DELETE FROM fault_records WHERE id = :id")
    suspend fun deleteFault(id: Long)

    @Update
    suspend fun updateFault(record: FaultEntity)

    @Query("SELECT * FROM fault_records ORDER BY id")
    fun observeFaults(): Flow<List<FaultEntity>>

    @Query("SELECT * FROM fault_records WHERE waypointNo = :number ORDER BY id")
    fun observeFaultsForPoint(number: String): Flow<List<FaultEntity>>

    @Insert
    suspend fun insertSampleDesc(record: SampleDescEntity): Long

    @Transaction
    suspend fun savePointBundle(
        point: WaypointEntity,
        lithology: List<LithologyEntity>,
        minAlt: List<MinAltEntity>,
        structural: List<StructuralEntity>,
        faults: List<FaultEntity>,
        samples: List<SampleDescEntity>
    ) {
        upsertWaypoint(point)
        lithology.forEach { insertLithology(it) }
        minAlt.forEach { insertMinAlt(it) }
        structural.forEach { insertStructural(it) }
        faults.forEach { insertFault(it) }
        samples.forEach { insertSampleDesc(it) }
    }

    @Query("DELETE FROM sample_desc_records WHERE id = :id")
    suspend fun deleteSampleDesc(id: Long)

    @Update
    suspend fun updateSampleDesc(record: SampleDescEntity)

    @Query("SELECT * FROM sample_desc_records ORDER BY id")
    fun observeSampleDesc(): Flow<List<SampleDescEntity>>

    @Query("SELECT * FROM sample_desc_records WHERE waypointNo = :number ORDER BY id")
    fun observeSampleDescForPoint(number: String): Flow<List<SampleDescEntity>>

    @Query("SELECT DISTINCT sampleId FROM sample_desc_records ORDER BY sampleId")
    fun observeSampleIds(): Flow<List<String>>

    @Query("SELECT * FROM migration_state WHERE migrationKey = :key LIMIT 1")
    suspend fun getMigrationState(key: String): MigrationStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMigrationState(state: MigrationStateEntity)
}

@Database(
    entities = [
        WaypointEntity::class,
        LithologyEntity::class,
        MinAltEntity::class,
        StructuralEntity::class,
        FaultEntity::class,
        SampleDescEntity::class,
        MigrationStateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FieldixDatabase : RoomDatabase() {
    abstract fun fieldixDao(): FieldixDao

    companion object {
        @Volatile private var INSTANCE: FieldixDatabase? = null

        fun getInstance(context: Context): FieldixDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FieldixDatabase::class.java,
                    "fieldix_local.db"
                ).build().also { INSTANCE = it }
            }
    }
}

/**
 * Imports the current SharedPreferences records exactly once.
 * The old preferences are deliberately retained as a safety copy.
 */
suspend fun migrateLegacyFieldData(context: Context, database: FieldixDatabase) {
    val dao = database.fieldixDao()
    val migrationKey = "shared_preferences_to_room_v1"

    database.withTransaction {
        if (dao.getMigrationState(migrationKey) != null) return@withTransaction

        val prefs = context.getSharedPreferences("fieldix_local_data", Context.MODE_PRIVATE)

        prefs.getStringSet("wp_points", emptySet()).orEmpty().forEach { raw ->
            val p = raw.split("|")
            if (p.size == 7 && p[0].isNotBlank()) {
                dao.upsertWaypoint(WaypointEntity(p[0], p[1], p[2], p[3], p[4], p[5], p[6]))
            }
        }

        prefs.getStringSet("lithology_records", emptySet()).orEmpty().forEach { raw ->
            val p = raw.split("|")
            if (p.size == 5 && dao.getWaypoint(p[0]) != null) {
                dao.insertLithology(LithologyEntity(
                    waypointNo = p[0], lithology = p[1], colour = p[2],
                    colourModifier = p[3], contact = p[4]
                ))
            }
        }

        prefs.getStringSet("min_alt_records", emptySet()).orEmpty().forEach { raw ->
            val p = raw.split("|")
            if (p.size == 5 && dao.getWaypoint(p[0]) != null) {
                dao.insertMinAlt(MinAltEntity(
                    waypointNo = p[0], mineralization = p[1], altWeak = p[2],
                    altModerate = p[3], altStrong = p[4]
                ))
            }
        }

        prefs.getStringSet("structural_records", emptySet()).orEmpty().forEach { raw ->
            val p = raw.split("|")
            if (p.size == 7 && dao.getWaypoint(p[0]) != null) {
                dao.insertStructural(StructuralEntity(
                    waypointNo = p[0], structure = p[1], azimuth = p[2], dip = p[3],
                    dipDirection = p[4], length = p[5], thickness = p[6]
                ))
            }
        }

        prefs.getStringSet("fault_records", emptySet()).orEmpty().forEach { raw ->
            val p = raw.split("|")
            if (p.size == 6 && dao.getWaypoint(p[0]) != null) {
                dao.insertFault(FaultEntity(
                    waypointNo = p[0], typeFault = p[1], azimuth = p[2], dip = p[3],
                    dipDirection = p[4], rake = p[5]
                ))
            }
        }

        prefs.getStringSet("sample_desc_records", emptySet()).orEmpty().forEach { raw ->
            val p = raw.split("|")
            if (p.size == 5) {
                try {
                    val decoded = p.map { String(Base64.decode(it, Base64.NO_WRAP), Charsets.UTF_8) }
                    if (decoded.size == 5 && dao.getWaypoint(decoded[0]) != null) {
                        dao.insertSampleDesc(SampleDescEntity(
                            waypointNo = decoded[0],
                            sampleId = decoded[1],
                            analysisType = decoded[2],
                            property = decoded[3],
                            picNum = decoded[0],
                            description = decoded[4]
                        ))
                    }
                } catch (_: IllegalArgumentException) {
                    // Ignore a malformed legacy row; leave its original value in preferences.
                }
            }
        }

        dao.saveMigrationState(MigrationStateEntity(migrationKey, System.currentTimeMillis()))
    }
}
