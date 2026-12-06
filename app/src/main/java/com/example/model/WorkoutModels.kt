package com.example.model

enum class BlockType(val displayPl: String) {
    STANDARD_SET("Ćwiczenie pojedyncze"),
    LADDER_DENSITY("Drabiny / Gęstość (DFW)"),
    SUPERSET_CIRCUIT_PAP("Superseria / Obwód / PAP"),
    CHAIN_COMPLEX("Łańcuch / Kompleks")
}

enum class LoadType(val displayPl: String) {
    BODYWEIGHT("BW (0 kg)"),
    SINGLE_KB("1×KB"),
    DOUBLE_KB("2×KB"),
    ADDED_WEIGHT("Dociążenie (+kg)"),
    FRICTION_ZERO("Tarcie/Core (0 kg)"),
    CARRY("Marsz (Dystans)")
}

enum class VolumeCategory(val displayPl: String) {
    SILA_GORA("Siła / Góra"),
    DYNAMIKA("Dynamika Balistyczna"),
    KOMPLEKSY_NOGI("Kompleksy / Nogi"),
    CORE("Core"),
    KALISTENIKA_BW("Kalistenika BW"),
    CARRIES("Dystans Carries")
}

enum class MovementPattern(val displayPl: String) {
    PUSH("Push (Wypychanie)"),
    PULL("Pull (Przyciąganie)"),
    HINGE_BALLISTIC("Hinge / Balistyka"),
    SQUAT_LEGS("Squat / Nogi"),
    CORE_CARRY("Core / Carries"),
    COMPLEX("Kompleks / Łańcuch"),
    MOBILITY("Mobilność / Rozgrzewka")
}

enum class EquipmentType(val displayPl: String) {
    SINGLE_KB("1×KB"),
    DOUBLE_KB("2×KB"),
    PULL_UP_BAR("Drążek"),
    BODYWEIGHT("BW")
}

enum class TimerMode(val displayPl: String) {
    NESTED_CYCLE("Dwupoziomowy"),
    EMOM_AA("EMOM / A+A"),
    DFW_LADDER("DFW / Drabiny"),
    CUSTOM_PRESET("Własne Cykle")
}

enum class StageType(val displayPl: String) {
    WORK("PRACA"),
    TRANSITION("PRZEJŚCIE"),
    REST("PRZERWA")
}

data class LoadSpec(
    val type: LoadType,
    val weightKg: Double
) {
    val effectivePerRepKg: Double
        get() = when (type) {
            LoadType.DOUBLE_KB -> weightKg * 2.0
            LoadType.SINGLE_KB -> weightKg
            LoadType.ADDED_WEIGHT -> weightKg
            LoadType.BODYWEIGHT, LoadType.FRICTION_ZERO, LoadType.CARRY -> 0.0
        }

    fun formatLabel(): String {
        val wStr = if (weightKg % 1.0 == 0.0) weightKg.toInt().toString() else weightKg.toString()
        return when (type) {
            LoadType.BODYWEIGHT -> "BW"
            LoadType.SINGLE_KB -> "1×${wStr} kg"
            LoadType.DOUBLE_KB -> "2×${wStr} kg"
            LoadType.ADDED_WEIGHT -> "+${wStr} kg"
            LoadType.FRICTION_ZERO -> "${wStr} kg (0 tonaż)"
            LoadType.CARRY -> "${wStr} kg"
        }
    }
}

data class SubMovement(
    val id: String,
    val name: String,
    val reps: Int,
    val cue: String = ""
)

data class HybridLoadTier(
    val setsOrLadders: Int,
    val load: LoadSpec,
    val subMovements: List<SubMovement> = emptyList(),
    val label: String = ""
) {
    fun totalMovesPerSet(fallbackMoves: Int): Int =
        if (subMovements.isNotEmpty()) subMovements.sumOf { it.reps } else fallbackMoves
}

data class BlockExercise(
    val id: String,
    val label: String = "",
    val name: String,
    val load: LoadSpec,
    val sets: Int,
    val reps: Int,
    val isPerSide: Boolean = false,
    val durationSeconds: Int = 0,
    val distanceMeters: Int = 0,
    val tempo: String = "",
    val category: VolumeCategory,
    val subMovements: List<SubMovement> = emptyList(),
    val hybridTiers: List<HybridLoadTier> = emptyList(),
    val rpe: Double = 8.0,
    val notes: String = "",
    val estimatedWorkSeconds: Int = 30,
    val transitionAfterSeconds: Int = 0,
    val isAlternatingUnilateral: Boolean = false
)

data class LadderConfig(
    val rungs: List<Int>,
    val laddersCount: Int,
    val durationMinutes: Int,
    val suggestedRestSeconds: Int = 60,
    val completedRungKeys: List<String> = emptyList()
) {
    val totalRungSlots: Int
        get() = rungs.size * laddersCount

    val totalPlannedRepsPerExercise: Int
        get() = rungs.sum() * laddersCount

    fun ladderPatternLabel(): String {
        return if (rungs.size == 1) {
            "serie po ${rungs.first()} × $laddersCount rund"
        } else {
            "${rungs.joinToString("-")} × $laddersCount"
        }
    }
}

data class TimerStage(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val durationSeconds: Int,
    val type: StageType
)

data class BlockTimerConfig(
    val mode: TimerMode,
    val totalRounds: Int,
    val cycleDurationSeconds: Int,
    val workWindowSeconds: Int = 12,
    val antiGlycolyticLimitSeconds: Int = 0,
    val alternatingSides: Boolean = false,
    val stages: List<TimerStage> = emptyList(),
    val blockDurationMinutes: Int = 0,
    val suggestedRestSeconds: Int = 60,
    val tempoMetronome: String = ""
)

data class WorkoutBlock(
    val id: String,
    val code: String,
    val title: String,
    val blockType: BlockType,
    val exercises: List<BlockExercise>,
    val ladderConfig: LadderConfig? = null,
    val timerConfig: BlockTimerConfig,
    val completedSetsCount: Int = 0,
    val restBetweenSetsSeconds: Int = 60,
    val notes: String = "",
    val isTestBlock: Boolean = false
)

data class WarmupItem(
    val id: String,
    val name: String,
    val prescription: String,
    val completed: Boolean = false
)

data class WorkoutSession(
    val id: String,
    val weekNumber: Int,
    val dayOfWeek: String,
    val dateLabel: String,
    val mesocycle: Int,
    val title: String,
    val targetRpe: String,
    val badge: String = "",
    val warmup: List<WarmupItem>,
    val blocks: List<WorkoutBlock>,
    val decompressionNote: String = "Zwis pasywny na drążku + oddech 4-8 (3:00)",
    val decompressionCompleted: Boolean = false,
    val isCompleted: Boolean = false,
    val isCustom: Boolean = false,
    val sessionNotes: String = "",
    val actualRpe: Double = 8.0,
    val orderIndex: Int = 0
)

data class ExerciseLibraryItem(
    val id: String,
    val name: String,
    val pattern: MovementPattern,
    val equipment: EquipmentType,
    val defaultLoadType: LoadType,
    val defaultWeightKg: Double,
    val category: VolumeCategory,
    val cues: String,
    val isCustom: Boolean = false
)

data class TimerPreset(
    val id: String,
    val name: String,
    val description: String,
    val mode: TimerMode,
    val totalRounds: Int,
    val cycleDurationSeconds: Int,
    val workWindowSeconds: Int = 15,
    val antiGlycolyticLimitSeconds: Int = 0,
    val alternatingSides: Boolean = false,
    val stages: List<TimerStage> = emptyList(),
    val ladderRungs: List<Int> = listOf(1, 2, 3),
    val blockDurationMinutes: Int = 25,
    val suggestedRestSeconds: Int = 60
)

data class PersonalRecord(
    val id: Long = 0L,
    val testKey: String,
    val testName: String,
    val valueDisplay: String,
    val numericValue: Double,
    val unit: String,
    val dateLabel: String,
    val notes: String = ""
)

data class TonnageBreakdown(
    val plannedTonnageKg: Double = 0.0,
    val actualTonnageKg: Double = 0.0,
    val plannedBwReps: Int = 0,
    val actualBwReps: Int = 0,
    val plannedCarryMeters: Int = 0,
    val actualCarryMeters: Int = 0,
    val plannedCarryLoadMeters: Double = 0.0,
    val actualCarryLoadMeters: Double = 0.0,
    val plannedByCategory: Map<VolumeCategory, Double> = emptyMap(),
    val actualByCategory: Map<VolumeCategory, Double> = emptyMap()
)
