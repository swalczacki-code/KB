package com.example.data

import com.example.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HardStyleRepository(private val dao: WorkoutDao) {

    val sessions: Flow<List<WorkoutSession>> =
        dao.observeAllSessions().map { list -> list.map { it.toDomain() } }

    val exercises: Flow<List<ExerciseLibraryItem>> =
        dao.observeAllExercises().map { list -> list.map { it.toDomain() } }

    val timerPresets: Flow<List<TimerPreset>> =
        dao.observeTimerPresets().map { list -> list.map { it.toDomain() } }

    val personalRecords: Flow<List<PersonalRecord>> =
        dao.observePersonalRecords().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        if (dao.countSessions() == 0) {
            dao.insertSessions(Plan12WeekSeed.all36Sessions().map { it.toEntity() })
        }
        if (dao.countExercises() == 0) {
            dao.insertExercises(ExerciseLibrarySeed.allExercises().map { it.toEntity() })
        }
        if (dao.countTimerPresets() == 0) {
            dao.insertTimerPresets(Plan12WeekSeed.defaultTimerPresets().map { it.toEntity() })
        }
    }

    suspend fun saveSession(session: WorkoutSession) {
        dao.upsertSession(session.toEntity())
    }

    suspend fun deleteSession(id: String) {
        dao.deleteSession(id)
    }

    suspend fun saveExercise(item: ExerciseLibraryItem) {
        dao.upsertExercise(item.toEntity())
    }

    suspend fun deleteExercise(id: String) {
        dao.deleteExercise(id)
    }

    suspend fun saveTimerPreset(preset: TimerPreset) {
        dao.upsertTimerPreset(preset.toEntity())
    }

    suspend fun deleteTimerPreset(id: String) {
        dao.deleteTimerPreset(id)
    }

    suspend fun addPersonalRecord(record: PersonalRecord) {
        dao.insertPersonalRecord(record.toEntity())
    }

    suspend fun deletePersonalRecord(id: Long) {
        dao.deletePersonalRecord(id)
    }

    suspend fun insertSessions(sessions: List<WorkoutSession>) {
        dao.insertSessions(sessions.map { it.toEntity() })
    }

    suspend fun exportFullBackupJson(): String {
        val payload = JsonCodec.FullBackupPayload(
            sessions = dao.getAllSessionsOnce().map { it.toDomain() },
            exercises = dao.getAllExercisesOnce().map { it.toDomain() },
            timerPresets = dao.getAllTimerPresetsOnce().map { it.toDomain() },
            personalRecords = dao.getAllPersonalRecordsOnce().map { it.toDomain() }
        )
        return JsonCodec.encodeFullBackup(payload)
    }

    suspend fun importFullBackupJson(rawJson: String): Result<Int> = runCatching {
        val payload = JsonCodec.decodeFullBackup(rawJson)
        require(payload.sessions.isNotEmpty()) { "Plik backupu nie zawiera żadnych sesji treningowych." }
        dao.clearAllSessions()
        dao.insertSessions(payload.sessions.map { it.toEntity() })
        if (payload.exercises.isNotEmpty()) {
            dao.clearAllExercises()
            dao.insertExercises(payload.exercises.map { it.toEntity() })
        }
        if (payload.timerPresets.isNotEmpty()) {
            dao.clearAllTimerPresets()
            dao.insertTimerPresets(payload.timerPresets.map { it.toEntity() })
        }
        dao.clearAllPersonalRecords()
        if (payload.personalRecords.isNotEmpty()) {
            dao.insertPersonalRecords(payload.personalRecords.map { it.toEntity() })
        }
        payload.sessions.size
    }
}
