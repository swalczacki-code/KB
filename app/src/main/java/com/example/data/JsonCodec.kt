package com.example.data

import com.example.model.*
import org.json.JSONArray
import org.json.JSONObject

object JsonCodec {

    fun encodeWarmup(items: List<WarmupItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("prescription", item.prescription)
                put("completed", item.completed)
            })
        }
        return arr.toString()
    }

    fun decodeWarmup(raw: String): List<WarmupItem> {
        if (raw.isBlank()) return emptyList()
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            WarmupItem(
                id = o.optString("id"),
                name = o.optString("name"),
                prescription = o.optString("prescription"),
                completed = o.optBoolean("completed", false)
            )
        }
    }

    fun encodeStages(stages: List<TimerStage>): String {
        val arr = JSONArray()
        stages.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("title", s.title)
                put("subtitle", s.subtitle)
                put("durationSeconds", s.durationSeconds)
                put("type", s.type.name)
            })
        }
        return arr.toString()
    }

    fun decodeStages(raw: String): List<TimerStage> {
        if (raw.isBlank()) return emptyList()
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            TimerStage(
                id = o.optString("id"),
                title = o.optString("title"),
                subtitle = o.optString("subtitle"),
                durationSeconds = o.optInt("durationSeconds", 15),
                type = runCatching { StageType.valueOf(o.optString("type")) }.getOrDefault(StageType.WORK)
            )
        }
    }

    fun encodeBlocks(blocks: List<WorkoutBlock>): String {
        val arr = JSONArray()
        blocks.forEach { b ->
            arr.put(JSONObject().apply {
                put("id", b.id)
                put("code", b.code)
                put("title", b.title)
                put("blockType", b.blockType.name)
                put("completedSetsCount", b.completedSetsCount)
                put("restBetweenSetsSeconds", b.restBetweenSetsSeconds)
                put("notes", b.notes)
                put("isTestBlock", b.isTestBlock)
                put("exercises", encodeExercises(b.exercises))
                if (b.ladderConfig != null) {
                    put("ladderConfig", encodeLadder(b.ladderConfig))
                }
                put("timerConfig", encodeTimerConfig(b.timerConfig))
            })
        }
        return arr.toString()
    }

    fun decodeBlocks(raw: String): List<WorkoutBlock> {
        if (raw.isBlank()) return emptyList()
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            WorkoutBlock(
                id = o.optString("id"),
                code = o.optString("code"),
                title = o.optString("title"),
                blockType = runCatching { BlockType.valueOf(o.optString("blockType")) }.getOrDefault(BlockType.STANDARD_SET),
                exercises = decodeExercises(o.optJSONArray("exercises") ?: JSONArray()),
                ladderConfig = o.optJSONObject("ladderConfig")?.let { decodeLadder(it) },
                timerConfig = decodeTimerConfig(o.optJSONObject("timerConfig") ?: JSONObject()),
                completedSetsCount = o.optInt("completedSetsCount", 0),
                restBetweenSetsSeconds = o.optInt("restBetweenSetsSeconds", 60),
                notes = o.optString("notes"),
                isTestBlock = o.optBoolean("isTestBlock", false)
            )
        }
    }

    private fun encodeLoad(load: LoadSpec): JSONObject = JSONObject().apply {
        put("type", load.type.name)
        put("weightKg", load.weightKg)
    }

    private fun decodeLoad(o: JSONObject): LoadSpec = LoadSpec(
        type = runCatching { LoadType.valueOf(o.optString("type")) }.getOrDefault(LoadType.DOUBLE_KB),
        weightKg = o.optDouble("weightKg", 0.0)
    )

    private fun encodeSubMovements(list: List<SubMovement>): JSONArray {
        val arr = JSONArray()
        list.forEach { sm ->
            arr.put(JSONObject().apply {
                put("id", sm.id)
                put("name", sm.name)
                put("reps", sm.reps)
                put("cue", sm.cue)
            })
        }
        return arr
    }

    private fun decodeSubMovements(arr: JSONArray): List<SubMovement> =
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            SubMovement(
                id = o.optString("id"),
                name = o.optString("name"),
                reps = o.optInt("reps", 1),
                cue = o.optString("cue")
            )
        }

    private fun encodeHybridTiers(list: List<HybridLoadTier>): JSONArray {
        val arr = JSONArray()
        list.forEach { tier ->
            arr.put(JSONObject().apply {
                put("setsOrLadders", tier.setsOrLadders)
                put("load", encodeLoad(tier.load))
                put("subMovements", encodeSubMovements(tier.subMovements))
                put("label", tier.label)
            })
        }
        return arr
    }

    private fun decodeHybridTiers(arr: JSONArray): List<HybridLoadTier> =
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            HybridLoadTier(
                setsOrLadders = o.optInt("setsOrLadders", 1),
                load = decodeLoad(o.optJSONObject("load") ?: JSONObject()),
                subMovements = decodeSubMovements(o.optJSONArray("subMovements") ?: JSONArray()),
                label = o.optString("label")
            )
        }

    private fun encodeExercises(list: List<BlockExercise>): JSONArray {
        val arr = JSONArray()
        list.forEach { ex ->
            arr.put(JSONObject().apply {
                put("id", ex.id)
                put("label", ex.label)
                put("name", ex.name)
                put("load", encodeLoad(ex.load))
                put("sets", ex.sets)
                put("reps", ex.reps)
                put("isPerSide", ex.isPerSide)
                put("durationSeconds", ex.durationSeconds)
                put("distanceMeters", ex.distanceMeters)
                put("tempo", ex.tempo)
                put("category", ex.category.name)
                put("subMovements", encodeSubMovements(ex.subMovements))
                put("hybridTiers", encodeHybridTiers(ex.hybridTiers))
                put("rpe", ex.rpe)
                put("notes", ex.notes)
                put("estimatedWorkSeconds", ex.estimatedWorkSeconds)
                put("transitionAfterSeconds", ex.transitionAfterSeconds)
                put("isAlternatingUnilateral", ex.isAlternatingUnilateral)
            })
        }
        return arr
    }

    private fun decodeExercises(arr: JSONArray): List<BlockExercise> =
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            BlockExercise(
                id = o.optString("id"),
                label = o.optString("label"),
                name = o.optString("name"),
                load = decodeLoad(o.optJSONObject("load") ?: JSONObject()),
                sets = o.optInt("sets", 1),
                reps = o.optInt("reps", 1),
                isPerSide = o.optBoolean("isPerSide", false),
                durationSeconds = o.optInt("durationSeconds", 0),
                distanceMeters = o.optInt("distanceMeters", 0),
                tempo = o.optString("tempo"),
                category = runCatching { VolumeCategory.valueOf(o.optString("category")) }.getOrDefault(VolumeCategory.SILA_GORA),
                subMovements = decodeSubMovements(o.optJSONArray("subMovements") ?: JSONArray()),
                hybridTiers = decodeHybridTiers(o.optJSONArray("hybridTiers") ?: JSONArray()),
                rpe = o.optDouble("rpe", 8.0),
                notes = o.optString("notes"),
                estimatedWorkSeconds = o.optInt("estimatedWorkSeconds", 30),
                transitionAfterSeconds = o.optInt("transitionAfterSeconds", 0),
                isAlternatingUnilateral = o.optBoolean("isAlternatingUnilateral", false)
            )
        }

    private fun encodeLadder(l: LadderConfig): JSONObject = JSONObject().apply {
        put("rungs", JSONArray(l.rungs))
        put("laddersCount", l.laddersCount)
        put("durationMinutes", l.durationMinutes)
        put("suggestedRestSeconds", l.suggestedRestSeconds)
        put("completedRungKeys", JSONArray(l.completedRungKeys))
    }

    private fun decodeLadder(o: JSONObject): LadderConfig {
        val rArr = o.optJSONArray("rungs") ?: JSONArray()
        val rungs = List(rArr.length()) { rArr.optInt(it, 1) }
        val cArr = o.optJSONArray("completedRungKeys") ?: JSONArray()
        val completed = List(cArr.length()) { cArr.optString(it) }
        return LadderConfig(
            rungs = rungs,
            laddersCount = o.optInt("laddersCount", 4),
            durationMinutes = o.optInt("durationMinutes", 25),
            suggestedRestSeconds = o.optInt("suggestedRestSeconds", 60),
            completedRungKeys = completed
        )
    }

    private fun encodeTimerConfig(t: BlockTimerConfig): JSONObject = JSONObject().apply {
        put("mode", t.mode.name)
        put("totalRounds", t.totalRounds)
        put("cycleDurationSeconds", t.cycleDurationSeconds)
        put("workWindowSeconds", t.workWindowSeconds)
        put("antiGlycolyticLimitSeconds", t.antiGlycolyticLimitSeconds)
        put("alternatingSides", t.alternatingSides)
        put("stages", JSONArray(encodeStages(t.stages)))
        put("blockDurationMinutes", t.blockDurationMinutes)
        put("suggestedRestSeconds", t.suggestedRestSeconds)
        put("tempoMetronome", t.tempoMetronome)
    }

    private fun decodeTimerConfig(o: JSONObject): BlockTimerConfig {
        val stagesRaw = o.optJSONArray("stages")?.toString() ?: "[]"
        return BlockTimerConfig(
            mode = runCatching { TimerMode.valueOf(o.optString("mode")) }.getOrDefault(TimerMode.NESTED_CYCLE),
            totalRounds = o.optInt("totalRounds", 4),
            cycleDurationSeconds = o.optInt("cycleDurationSeconds", 180),
            workWindowSeconds = o.optInt("workWindowSeconds", 15),
            antiGlycolyticLimitSeconds = o.optInt("antiGlycolyticLimitSeconds", 0),
            alternatingSides = o.optBoolean("alternatingSides", false),
            stages = decodeStages(stagesRaw),
            blockDurationMinutes = o.optInt("blockDurationMinutes", 0),
            suggestedRestSeconds = o.optInt("suggestedRestSeconds", 60),
            tempoMetronome = o.optString("tempoMetronome")
        )
    }

    fun encodeIntList(list: List<Int>): String = JSONArray(list).toString()

    fun decodeIntList(raw: String): List<Int> {
        if (raw.isBlank()) return emptyList()
        val arr = JSONArray(raw)
        return List(arr.length()) { arr.optInt(it, 1) }
    }

    data class FullBackupPayload(
        val sessions: List<WorkoutSession>,
        val exercises: List<ExerciseLibraryItem>,
        val timerPresets: List<TimerPreset>,
        val personalRecords: List<PersonalRecord>
    )

    fun encodeFullBackup(payload: FullBackupPayload): String {
        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("app", "HardStyle KB")
        root.put("exportedAt", System.currentTimeMillis())

        val sessionsArr = JSONArray()
        payload.sessions.forEach { s ->
            sessionsArr.put(JSONObject().apply {
                put("id", s.id)
                put("weekNumber", s.weekNumber)
                put("dayOfWeek", s.dayOfWeek)
                put("dateLabel", s.dateLabel)
                put("mesocycle", s.mesocycle)
                put("title", s.title)
                put("targetRpe", s.targetRpe)
                put("badge", s.badge)
                put("warmupJson", encodeWarmup(s.warmup))
                put("blocksJson", encodeBlocks(s.blocks))
                put("decompressionNote", s.decompressionNote)
                put("decompressionCompleted", s.decompressionCompleted)
                put("isCompleted", s.isCompleted)
                put("isCustom", s.isCustom)
                put("sessionNotes", s.sessionNotes)
                put("actualRpe", s.actualRpe)
                put("orderIndex", s.orderIndex)
            })
        }
        root.put("sessions", sessionsArr)

        val exArr = JSONArray()
        payload.exercises.forEach { ex ->
            exArr.put(JSONObject().apply {
                put("id", ex.id)
                put("name", ex.name)
                put("pattern", ex.pattern.name)
                put("equipment", ex.equipment.name)
                put("defaultLoadType", ex.defaultLoadType.name)
                put("defaultWeightKg", ex.defaultWeightKg)
                put("category", ex.category.name)
                put("cues", ex.cues)
                put("isCustom", ex.isCustom)
            })
        }
        root.put("exercises", exArr)

        val presetsArr = JSONArray()
        payload.timerPresets.forEach { p ->
            presetsArr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("description", p.description)
                put("mode", p.mode.name)
                put("totalRounds", p.totalRounds)
                put("cycleDurationSeconds", p.cycleDurationSeconds)
                put("workWindowSeconds", p.workWindowSeconds)
                put("antiGlycolyticLimitSeconds", p.antiGlycolyticLimitSeconds)
                put("alternatingSides", p.alternatingSides)
                put("stagesJson", encodeStages(p.stages))
                put("ladderRungsJson", encodeIntList(p.ladderRungs))
                put("blockDurationMinutes", p.blockDurationMinutes)
                put("suggestedRestSeconds", p.suggestedRestSeconds)
            })
        }
        root.put("timerPresets", presetsArr)

        val prArr = JSONArray()
        payload.personalRecords.forEach { r ->
            prArr.put(JSONObject().apply {
                put("testKey", r.testKey)
                put("testName", r.testName)
                put("valueDisplay", r.valueDisplay)
                put("numericValue", r.numericValue)
                put("unit", r.unit)
                put("dateLabel", r.dateLabel)
                put("notes", r.notes)
            })
        }
        root.put("personalRecords", prArr)

        return root.toString(2)
    }

    fun decodeFullBackup(raw: String): FullBackupPayload {
        val root = JSONObject(raw)

        val sArr = root.optJSONArray("sessions") ?: JSONArray()
        val sessions = List(sArr.length()) { i ->
            val o = sArr.getJSONObject(i)
            WorkoutSession(
                id = o.optString("id"),
                weekNumber = o.optInt("weekNumber", 0),
                dayOfWeek = o.optString("dayOfWeek", "Własny"),
                dateLabel = o.optString("dateLabel", ""),
                mesocycle = o.optInt("mesocycle", 0),
                title = o.optString("title", "Sesja"),
                targetRpe = o.optString("targetRpe", "RPE 8"),
                badge = o.optString("badge", ""),
                warmup = decodeWarmup(o.optString("warmupJson", "[]")),
                blocks = decodeBlocks(o.optString("blocksJson", "[]")),
                decompressionNote = o.optString("decompressionNote", "Zwis pasywny + oddech 4-8 (3:00)"),
                decompressionCompleted = o.optBoolean("decompressionCompleted", false),
                isCompleted = o.optBoolean("isCompleted", false),
                isCustom = o.optBoolean("isCustom", false),
                sessionNotes = o.optString("sessionNotes", ""),
                actualRpe = o.optDouble("actualRpe", 8.0),
                orderIndex = o.optInt("orderIndex", i)
            )
        }

        val eArr = root.optJSONArray("exercises") ?: JSONArray()
        val exercises = List(eArr.length()) { i ->
            val o = eArr.getJSONObject(i)
            ExerciseLibraryItem(
                id = o.optString("id"),
                name = o.optString("name"),
                pattern = runCatching { MovementPattern.valueOf(o.optString("pattern")) }.getOrDefault(MovementPattern.PUSH),
                equipment = runCatching { EquipmentType.valueOf(o.optString("equipment")) }.getOrDefault(EquipmentType.DOUBLE_KB),
                defaultLoadType = runCatching { LoadType.valueOf(o.optString("defaultLoadType")) }.getOrDefault(LoadType.DOUBLE_KB),
                defaultWeightKg = o.optDouble("defaultWeightKg", 20.0),
                category = runCatching { VolumeCategory.valueOf(o.optString("category")) }.getOrDefault(VolumeCategory.SILA_GORA),
                cues = o.optString("cues", ""),
                isCustom = o.optBoolean("isCustom", false)
            )
        }

        val pArr = root.optJSONArray("timerPresets") ?: JSONArray()
        val presets = List(pArr.length()) { i ->
            val o = pArr.getJSONObject(i)
            TimerPreset(
                id = o.optString("id"),
                name = o.optString("name"),
                description = o.optString("description", ""),
                mode = runCatching { TimerMode.valueOf(o.optString("mode")) }.getOrDefault(TimerMode.NESTED_CYCLE),
                totalRounds = o.optInt("totalRounds", 4),
                cycleDurationSeconds = o.optInt("cycleDurationSeconds", 150),
                workWindowSeconds = o.optInt("workWindowSeconds", 15),
                antiGlycolyticLimitSeconds = o.optInt("antiGlycolyticLimitSeconds", 0),
                alternatingSides = o.optBoolean("alternatingSides", false),
                stages = decodeStages(o.optString("stagesJson", "[]")),
                ladderRungs = decodeIntList(o.optString("ladderRungsJson", "[]")),
                blockDurationMinutes = o.optInt("blockDurationMinutes", 25),
                suggestedRestSeconds = o.optInt("suggestedRestSeconds", 60)
            )
        }

        val rArr = root.optJSONArray("personalRecords") ?: JSONArray()
        val records = List(rArr.length()) { i ->
            val o = rArr.getJSONObject(i)
            PersonalRecord(
                id = 0L,
                testKey = o.optString("testKey"),
                testName = o.optString("testName"),
                valueDisplay = o.optString("valueDisplay"),
                numericValue = o.optDouble("numericValue", 0.0),
                unit = o.optString("unit", "powt."),
                dateLabel = o.optString("dateLabel", ""),
                notes = o.optString("notes", "")
            )
        }

        return FullBackupPayload(
            sessions = sessions,
            exercises = exercises,
            timerPresets = presets,
            personalRecords = records
        )
    }
}
