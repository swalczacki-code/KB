package com.example.data

import android.content.Context
import androidx.room.*
import com.example.model.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val weekNumber: Int,
    val dayOfWeek: String,
    val dateLabel: String,
    val mesocycle: Int,
    val title: String,
    val targetRpe: String,
    val badge: String,
    val warmupJson: String,
    val blocksJson: String,
    val decompressionNote: String,
    val decompressionCompleted: Boolean,
    val isCompleted: Boolean,
    val isCustom: Boolean,
    val sessionNotes: String,
    val actualRpe: Double,
    val orderIndex: Int
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val pattern: String,
    val equipment: String,
    val defaultLoadType: String,
    val defaultWeightKg: Double,
    val category: String,
    val cues: String,
    val isCustom: Boolean
)

@Entity(tableName = "timer_presets")
data class TimerPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val mode: String,
    val totalRounds: Int,
    val cycleDurationSeconds: Int,
    val workWindowSeconds: Int,
    val antiGlycolyticLimitSeconds: Int,
    val alternatingSides: Boolean,
    val stagesJson: String,
    val ladderRungsJson: String,
    val blockDurationMinutes: Int,
    val suggestedRestSeconds: Int
)

@Entity(tableName = "personal_records")
data class PersonalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val testKey: String,
    val testName: String,
    val valueDisplay: String,
    val numericValue: Double,
    val unit: String,
    val dateLabel: String,
    val notes: String
)

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_sessions ORDER BY orderIndex ASC")
    fun observeAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT COUNT(*) FROM workout_sessions")
    suspend fun countSessions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<WorkoutSessionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun deleteSession(id: String)

    @Query("SELECT * FROM exercises ORDER BY isCustom DESC, name ASC")
    fun observeAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun countExercises(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(items: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExercise(item: ExerciseEntity)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExercise(id: String)

    @Query("SELECT * FROM timer_presets ORDER BY name ASC")
    fun observeTimerPresets(): Flow<List<TimerPresetEntity>>

    @Query("SELECT COUNT(*) FROM timer_presets")
    suspend fun countTimerPresets(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimerPresets(presets: List<TimerPresetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimerPreset(preset: TimerPresetEntity)

    @Query("DELETE FROM timer_presets WHERE id = :id")
    suspend fun deleteTimerPreset(id: String)

    @Query("SELECT * FROM personal_records ORDER BY id DESC")
    fun observePersonalRecords(): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY orderIndex ASC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    suspend fun getAllExercisesOnce(): List<ExerciseEntity>

    @Query("SELECT * FROM timer_presets ORDER BY name ASC")
    suspend fun getAllTimerPresetsOnce(): List<TimerPresetEntity>

    @Query("SELECT * FROM personal_records ORDER BY id ASC")
    suspend fun getAllPersonalRecordsOnce(): List<PersonalRecordEntity>

    @Query("DELETE FROM workout_sessions")
    suspend fun clearAllSessions()

    @Query("DELETE FROM exercises")
    suspend fun clearAllExercises()

    @Query("DELETE FROM timer_presets")
    suspend fun clearAllTimerPresets()

    @Query("DELETE FROM personal_records")
    suspend fun clearAllPersonalRecords()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonalRecords(records: List<PersonalRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonalRecord(record: PersonalRecordEntity)

    @Query("DELETE FROM personal_records WHERE id = :id")
    suspend fun deletePersonalRecord(id: Long)
}

@Database(
    entities = [
        WorkoutSessionEntity::class,
        ExerciseEntity::class,
        TimerPresetEntity::class,
        PersonalRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HardStyleDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: HardStyleDatabase? = null

        fun getInstance(context: Context): HardStyleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HardStyleDatabase::class.java,
                    "hardstyle_kb_db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

fun WorkoutSessionEntity.toDomain(): WorkoutSession = WorkoutSession(
    id = id,
    weekNumber = weekNumber,
    dayOfWeek = dayOfWeek,
    dateLabel = dateLabel,
    mesocycle = mesocycle,
    title = title,
    targetRpe = targetRpe,
    badge = badge,
    warmup = JsonCodec.decodeWarmup(warmupJson),
    blocks = JsonCodec.decodeBlocks(blocksJson),
    decompressionNote = decompressionNote,
    decompressionCompleted = decompressionCompleted,
    isCompleted = isCompleted,
    isCustom = isCustom,
    sessionNotes = sessionNotes,
    actualRpe = actualRpe,
    orderIndex = orderIndex
)

fun WorkoutSession.toEntity(): WorkoutSessionEntity = WorkoutSessionEntity(
    id = id,
    weekNumber = weekNumber,
    dayOfWeek = dayOfWeek,
    dateLabel = dateLabel,
    mesocycle = mesocycle,
    title = title,
    targetRpe = targetRpe,
    badge = badge,
    warmupJson = JsonCodec.encodeWarmup(warmup),
    blocksJson = JsonCodec.encodeBlocks(blocks),
    decompressionNote = decompressionNote,
    decompressionCompleted = decompressionCompleted,
    isCompleted = isCompleted,
    isCustom = isCustom,
    sessionNotes = sessionNotes,
    actualRpe = actualRpe,
    orderIndex = orderIndex
)

fun ExerciseEntity.toDomain(): ExerciseLibraryItem = ExerciseLibraryItem(
    id = id,
    name = name,
    pattern = runCatching { MovementPattern.valueOf(pattern) }.getOrDefault(MovementPattern.PUSH),
    equipment = runCatching { EquipmentType.valueOf(equipment) }.getOrDefault(EquipmentType.DOUBLE_KB),
    defaultLoadType = runCatching { LoadType.valueOf(defaultLoadType) }.getOrDefault(LoadType.DOUBLE_KB),
    defaultWeightKg = defaultWeightKg,
    category = runCatching { VolumeCategory.valueOf(category) }.getOrDefault(VolumeCategory.SILA_GORA),
    cues = cues,
    isCustom = isCustom
)

fun ExerciseLibraryItem.toEntity(): ExerciseEntity = ExerciseEntity(
    id = id,
    name = name,
    pattern = pattern.name,
    equipment = equipment.name,
    defaultLoadType = defaultLoadType.name,
    defaultWeightKg = defaultWeightKg,
    category = category.name,
    cues = cues,
    isCustom = isCustom
)

fun TimerPresetEntity.toDomain(): TimerPreset = TimerPreset(
    id = id,
    name = name,
    description = description,
    mode = runCatching { TimerMode.valueOf(mode) }.getOrDefault(TimerMode.NESTED_CYCLE),
    totalRounds = totalRounds,
    cycleDurationSeconds = cycleDurationSeconds,
    workWindowSeconds = workWindowSeconds,
    antiGlycolyticLimitSeconds = antiGlycolyticLimitSeconds,
    alternatingSides = alternatingSides,
    stages = JsonCodec.decodeStages(stagesJson),
    ladderRungs = JsonCodec.decodeIntList(ladderRungsJson),
    blockDurationMinutes = blockDurationMinutes,
    suggestedRestSeconds = suggestedRestSeconds
)

fun TimerPreset.toEntity(): TimerPresetEntity = TimerPresetEntity(
    id = id,
    name = name,
    description = description,
    mode = mode.name,
    totalRounds = totalRounds,
    cycleDurationSeconds = cycleDurationSeconds,
    workWindowSeconds = workWindowSeconds,
    antiGlycolyticLimitSeconds = antiGlycolyticLimitSeconds,
    alternatingSides = alternatingSides,
    stagesJson = JsonCodec.encodeStages(stages),
    ladderRungsJson = JsonCodec.encodeIntList(ladderRungs),
    blockDurationMinutes = blockDurationMinutes,
    suggestedRestSeconds = suggestedRestSeconds
)

fun PersonalRecordEntity.toDomain(): PersonalRecord = PersonalRecord(
    id = id,
    testKey = testKey,
    testName = testName,
    valueDisplay = valueDisplay,
    numericValue = numericValue,
    unit = unit,
    dateLabel = dateLabel,
    notes = notes
)

fun PersonalRecord.toEntity(): PersonalRecordEntity = PersonalRecordEntity(
    id = id,
    testKey = testKey,
    testName = testName,
    valueDisplay = valueDisplay,
    numericValue = numericValue,
    unit = unit,
    dateLabel = dateLabel,
    notes = notes
)
