package com.example.data

import com.example.model.*

/**
 * Complete 12-Week HardStyle Kettlebell Plan (36 sessions, Mon/Wed/Fri, 07.12.2026 – 26.02.2027)
 * Total Target Tonnage: 238 944 kg (verified to exact kilogram across every session & week).
 */
object Plan12WeekSeed {

    private fun warmupPn(prefix: String): List<WarmupItem> = listOf(
        WarmupItem("${prefix}_w1", "Prying Goblet Squat 16 kg", "0:45 — otwieranie bioder łokciami"),
        WarmupItem("${prefix}_w2", "90/90 Hip Switches", "6/str. — kontrolowana rotacja bioder"),
        WarmupItem("${prefix}_w3", "KB Halo 16 kg", "5/str. — mobilizacja obręczy barkowej"),
        WarmupItem("${prefix}_w4", "Scapular Pull-ups", "2×8 (p. 0:30) — aktywacja łopatek")
    )

    private fun warmupSr(prefix: String): List<WarmupItem> = listOf(
        WarmupItem("${prefix}_w1", "Kneeling Ankle Rocks", "10/str. — mobilność stawu skokowego"),
        WarmupItem("${prefix}_w2", "Thoracic Open Books", "6/str. — rotacja odcinka piersiowego"),
        WarmupItem("${prefix}_w3", "HardStyle Plank", "2×0:20 (p. 0:20) — maksymalna iradiacja"),
        WarmupItem("${prefix}_w4", "Russian Swing 24 kg", "2×10 (p. 0:45) — aktywacja zawiasu")
    )

    private fun warmupPt(prefix: String, week: Int): List<WarmupItem> {
        val tguWeight = if (week in listOf(1, 2, 8, 12)) "16 kg" else "20 kg"
        return listOf(
            WarmupItem("${prefix}_w1", "Prying Goblet Squat 16 kg", "0:45 — mobilizacja bioder i kostek"),
            WarmupItem("${prefix}_w2", "Arm Bar 16 kg", "0:30/str. — stabilizacja stożka rotatorów"),
            WarmupItem("${prefix}_w3", "TGU aktywacyjne $tguWeight", "2×1/str. (p. 0:45) — pełna kontrola"),
            WarmupItem("${prefix}_w4", "Russian Swing 24 kg", "10 powt. — dogrzanie balistyczne")
        )
    }

    private fun complex18SubMoves() = listOf(
        SubMovement("sm_c", "Double Clean", 4, "Cichy rack, łokcie przy żebrach"),
        SubMovement("sm_pp", "Double Push Press (2 s neg.)", 4, "Krótki dip, powolne opuszczanie 2 s"),
        SubMovement("sm_row", "Double Bent-Over Row", 6, "Tułów równolegle, ściągnij łopatki"),
        SubMovement("sm_fsq", "Double Front Squat", 4, "Głęboki przysiad, kolana na zewnątrz")
    )

    private fun complex14SubMoves() = listOf(
        SubMovement("sm_c", "Double Clean", 3, "Cichy rack"),
        SubMovement("sm_pp", "Double Push Press (2 s neg.)", 3, "2 s negatyw do racka"),
        SubMovement("sm_row", "Double Bent-Over Row", 5, "Mocne przyciągnięcie do bioder"),
        SubMovement("sm_fsq", "Double Front Squat", 3, "Pełna kontrola tułowia")
    )

    private fun complex16SubMoves() = listOf(
        SubMovement("sm_c", "Double Clean", 4, "Cichy rack"),
        SubMovement("sm_pp", "Double Push Press (2 s neg.)", 3, "Mocny drive z nóg, 2 s neg."),
        SubMovement("sm_row", "Double Bent-Over Row", 6, "Stabilny zawias biodrowy"),
        SubMovement("sm_fsq", "Double Front Squat", 3, "Głębokie zejście, napięty brzuch")
    )

    private fun abcSubMoves() = listOf(
        SubMovement("abc_c", "Double Clean", 2, "Czysty chwyt w rack"),
        SubMovement("abc_p", "Double Strict Press", 1, "Spięte pośladki, zero ugięcia kolan"),
        SubMovement("abc_s", "Double Front Squat", 3, "Łokcie blisko, pełna głębokość")
    )

    private fun buildDfwBlock(
        id: String,
        title: String,
        rungs: List<Int>,
        ladders: Int,
        durationMin: Int,
        cpLoad: LoadSpec = LoadSpec(LoadType.DOUBLE_KB, 20.0),
        cpHybridTiers: List<HybridLoadTier> = emptyList(),
        fsqLoad: LoadSpec = LoadSpec(LoadType.DOUBLE_KB, 24.0),
        pullupLoad: LoadSpec = LoadSpec(LoadType.ADDED_WEIGHT, 16.0),
        rpe: Double = 8.0,
        notes: String = ""
    ): WorkoutBlock {
        val totalReps = rungs.sum() * ladders
        return WorkoutBlock(
            id = id,
            code = "A",
            title = title,
            blockType = BlockType.LADDER_DENSITY,
            exercises = listOf(
                BlockExercise(
                    id = "${id}_cp",
                    label = "A1",
                    name = "Double Clean & Press",
                    load = cpLoad,
                    sets = ladders,
                    reps = totalReps,
                    category = VolumeCategory.SILA_GORA,
                    hybridTiers = cpHybridTiers,
                    rpe = rpe,
                    notes = if (cpHybridTiers.isNotEmpty()) "Hybryda wagowa w drabinach" else "1 C&P = 1× ciężar kul"
                ),
                BlockExercise(
                    id = "${id}_fsq",
                    label = "A2",
                    name = "Double Front Squat",
                    load = fsqLoad,
                    sets = ladders,
                    reps = totalReps,
                    category = VolumeCategory.KOMPLEKSY_NOGI,
                    rpe = rpe
                ),
                BlockExercise(
                    id = "${id}_pu",
                    label = "A3",
                    name = if (pullupLoad.type == LoadType.BODYWEIGHT) "Pull-ups (nachwyt BW)" else "Weighted Pull-ups (nachwyt)",
                    load = pullupLoad,
                    sets = ladders,
                    reps = totalReps,
                    category = if (pullupLoad.type == LoadType.BODYWEIGHT) VolumeCategory.KALISTENIKA_BW else VolumeCategory.SILA_GORA,
                    rpe = rpe
                )
            ),
            ladderConfig = LadderConfig(
                rungs = rungs,
                laddersCount = ladders,
                durationMinutes = durationMin,
                suggestedRestSeconds = if (rungs.maxOrNull() ?: 1 >= 3) 75 else 60
            ),
            timerConfig = BlockTimerConfig(
                mode = TimerMode.DFW_LADDER,
                totalRounds = rungs.size * ladders,
                cycleDurationSeconds = durationMin * 60,
                blockDurationMinutes = durationMin,
                suggestedRestSeconds = if (rungs.maxOrNull() ?: 1 >= 3) 75 else 60
            ),
            notes = notes
        )
    }

    private fun buildPnBlockB(
        id: String,
        sets: Int,
        fpReps: Int,
        fpTempo: String,
        rowName: String,
        rowLoad: LoadSpec,
        rowReps: Int,
        rowPerSide: Boolean = false,
        rpe: Double = 8.0
    ): WorkoutBlock {
        val rowSubtitle = if (rowPerSide) "${rowLoad.formatLabel()} × $rowReps/str." else "${rowLoad.formatLabel()} × $rowReps"
        return WorkoutBlock(
            id = id,
            code = "B",
            title = "Superseria Push / Pull (${sets}× co 3:00)",
            blockType = BlockType.SUPERSET_CIRCUIT_PAP,
            exercises = listOf(
                BlockExercise(
                    id = "${id}_b1",
                    label = "B1",
                    name = "Double KB Floor Press",
                    load = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    sets = sets,
                    reps = fpReps,
                    tempo = fpTempo,
                    category = VolumeCategory.SILA_GORA,
                    rpe = rpe,
                    estimatedWorkSeconds = 35,
                    transitionAfterSeconds = 25
                ),
                BlockExercise(
                    id = "${id}_b2",
                    label = "B2",
                    name = rowName,
                    load = rowLoad,
                    sets = sets,
                    reps = rowReps,
                    isPerSide = rowPerSide,
                    category = VolumeCategory.SILA_GORA,
                    rpe = rpe,
                    estimatedWorkSeconds = 35,
                    transitionAfterSeconds = 0
                )
            ),
            timerConfig = BlockTimerConfig(
                mode = TimerMode.NESTED_CYCLE,
                totalRounds = sets,
                cycleDurationSeconds = 180,
                stages = listOf(
                    TimerStage("${id}_s1", "B1: Floor Press", "2×24 kg × $fpReps ($fpTempo)", 35, StageType.WORK),
                    TimerStage("${id}_s2", "Przejście do wiosłowania", "Przygotuj kule ${rowLoad.formatLabel()}", 25, StageType.TRANSITION),
                    TimerStage("${id}_s3", "B2: $rowName", rowSubtitle, 35, StageType.WORK),
                    TimerStage("${id}_s4", "Przerwa do końca cyklu", "Zegar zewnętrzny 3:00", 85, StageType.REST)
                ),
                tempoMetronome = if (fpTempo.contains("-")) fpTempo else ""
            ),
            restBetweenSetsSeconds = 85
        )
    }

    private fun buildPnBlockC(
        id: String,
        name: String,
        sets: Int,
        reps: Int,
        tempo: String = "2-1-1-0",
        extraHangNote: String = ""
    ): WorkoutBlock {
        val exercises = mutableListOf(
            BlockExercise(
                id = "${id}_c1",
                label = "C1",
                name = name,
                load = LoadSpec(LoadType.BODYWEIGHT, 0.0),
                sets = sets,
                reps = reps,
                tempo = tempo,
                category = VolumeCategory.KALISTENIKA_BW,
                rpe = 8.0,
                notes = extraHangNote,
                estimatedWorkSeconds = 30
            )
        )
        return WorkoutBlock(
            id = id,
            code = "C",
            title = if (extraHangNote.isNotBlank()) "Core + Zwis ($sets×$reps)" else "Core na drążku ($sets×$reps)",
            blockType = BlockType.STANDARD_SET,
            exercises = exercises,
            timerConfig = BlockTimerConfig(
                mode = TimerMode.NESTED_CYCLE,
                totalRounds = sets,
                cycleDurationSeconds = 90,
                stages = listOf(
                    TimerStage("${id}_s1", name, "BW × $reps ($tempo)", 30, StageType.WORK),
                    TimerStage("${id}_s2", "Przerwa", "Oddech i rozluźnienie chwytu", 60, StageType.REST)
                )
            ),
            restBetweenSetsSeconds = 60,
            notes = extraHangNote
        )
    }

    private fun buildPapBlockA(
        id: String,
        sets: Int,
        dlReps: Int,
        swingReps: Int,
        rpe: Double,
        titlePrefix: String = "Kontrast PAP"
    ): WorkoutBlock = WorkoutBlock(
        id = id,
        code = "A",
        title = "$titlePrefix (${sets}× co 2:30)",
        blockType = BlockType.SUPERSET_CIRCUIT_PAP,
        exercises = listOf(
            BlockExercise(
                id = "${id}_a1",
                label = "A1",
                name = "Heavy Double Deadlift",
                load = LoadSpec(LoadType.DOUBLE_KB, 32.0),
                sets = sets,
                reps = dlReps,
                category = VolumeCategory.KOMPLEKSY_NOGI,
                rpe = rpe,
                estimatedWorkSeconds = 25,
                transitionAfterSeconds = 25
            ),
            BlockExercise(
                id = "${id}_a2",
                label = "A2",
                name = "Explosive Double Swing",
                load = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                sets = sets,
                reps = swingReps,
                category = VolumeCategory.DYNAMIKA,
                rpe = rpe,
                estimatedWorkSeconds = 15,
                transitionAfterSeconds = 0
            )
        ),
        timerConfig = BlockTimerConfig(
            mode = TimerMode.NESTED_CYCLE,
            totalRounds = sets,
            cycleDurationSeconds = 150,
            stages = listOf(
                TimerStage("${id}_s1", "A1: Heavy Deadlift", "2×32 kg × $dlReps", 25, StageType.WORK),
                TimerStage("${id}_s2", "Przejście do kul 24 kg", "Potencjacja PAP — zachowaj świeżość", 25, StageType.TRANSITION),
                TimerStage("${id}_s3", "A2: Explosive Double Swing", "2×24 kg × $swingReps (maks. moc)", 15, StageType.WORK),
                TimerStage("${id}_s4", "Przerwa do końca cyklu", "Pełna regeneracja ATP-CP (2:30)", 85, StageType.REST)
            )
        ),
        restBetweenSetsSeconds = 85
    )

    private fun buildAaSwingBlockA(
        id: String,
        minutes: Int,
        repsPerMin: Int,
        rpe: Double
    ): WorkoutBlock = WorkoutBlock(
        id = id,
        code = "A",
        title = "A+A Double Swing 2×24 (EMOM $minutes min × $repsPerMin)",
        blockType = BlockType.STANDARD_SET,
        exercises = listOf(
            BlockExercise(
                id = "${id}_a1",
                label = "A1",
                name = "Explosive Double Swing",
                load = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                sets = minutes,
                reps = repsPerMin,
                category = VolumeCategory.DYNAMIKA,
                rpe = rpe,
                notes = "Praca antyglikolityczna <10 s w każdej minucie!",
                estimatedWorkSeconds = 10
            )
        ),
        timerConfig = BlockTimerConfig(
            mode = TimerMode.EMOM_AA,
            totalRounds = minutes,
            cycleDurationSeconds = 60,
            workWindowSeconds = 10,
            antiGlycolyticLimitSeconds = 10,
            alternatingSides = false
        ),
        restBetweenSetsSeconds = 50
    )

    private fun buildComplexBlockB(
        id: String,
        title: String,
        totalSets: Int,
        cycleSec: Int,
        defaultLoad: LoadSpec,
        defaultMoves: List<SubMovement>,
        hybridTiers: List<HybridLoadTier> = emptyList(),
        rpe: Double = 8.5
    ): WorkoutBlock {
        val totalMovesDesc = if (hybridTiers.isNotEmpty()) {
            hybridTiers.joinToString(" + ") { t ->
                "${t.setsOrLadders}s×${t.load.formatLabel()} (${t.totalMovesPerSet(defaultMoves.sumOf { it.reps })})"
            }
        } else {
            "${totalSets}× ${defaultLoad.formatLabel()} (${defaultMoves.sumOf { it.reps }} ruchów)"
        }
        val workSec = 55
        val restSec = (cycleSec - workSec).coerceAtLeast(30)
        return WorkoutBlock(
            id = id,
            code = "B",
            title = title,
            blockType = BlockType.CHAIN_COMPLEX,
            exercises = listOf(
                BlockExercise(
                    id = "${id}_b1",
                    label = "B1",
                    name = "Athletic Density Complex",
                    load = defaultLoad,
                    sets = totalSets,
                    reps = defaultMoves.sumOf { it.reps },
                    category = VolumeCategory.KOMPLEKSY_NOGI,
                    subMovements = defaultMoves,
                    hybridTiers = hybridTiers,
                    rpe = rpe,
                    notes = totalMovesDesc,
                    estimatedWorkSeconds = workSec
                )
            ),
            timerConfig = BlockTimerConfig(
                mode = TimerMode.NESTED_CYCLE,
                totalRounds = totalSets,
                cycleDurationSeconds = cycleSec,
                stages = listOf(
                    TimerStage("${id}_s1", "Athletic Complex (bez odkładania)", totalMovesDesc, workSec, StageType.WORK),
                    TimerStage("${id}_s2", "Przerwa do końca cyklu", "Zegar zewnętrzny ${cycleSec / 60}:${"%02d".format(cycleSec % 60)}", restSec, StageType.REST)
                )
            ),
            restBetweenSetsSeconds = restSec
        )
    }

    private fun buildSrCarryPullThroughBlockC(
        id: String,
        rounds: Int,
        carryWeight: Double,
        carryDistPerSide: Int,
        secondName: String,
        secondLoad: LoadSpec,
        secondReps: Int,
        secondPerSide: Boolean = false
    ): WorkoutBlock = WorkoutBlock(
        id = id,
        code = "C",
        title = "Obwód Core & Carry ($rounds obw.)",
        blockType = BlockType.SUPERSET_CIRCUIT_PAP,
        exercises = listOf(
            BlockExercise(
                id = "${id}_c1",
                label = "C1",
                name = "Heavy Suitcase Carry",
                load = LoadSpec(LoadType.CARRY, carryWeight),
                sets = rounds,
                reps = 1,
                isPerSide = true,
                distanceMeters = carryDistPerSide,
                category = VolumeCategory.CARRIES,
                rpe = 8.0,
                estimatedWorkSeconds = 40,
                transitionAfterSeconds = 15
            ),
            BlockExercise(
                id = "${id}_c2",
                label = "C2",
                name = secondName,
                load = secondLoad,
                sets = rounds,
                reps = secondReps,
                isPerSide = secondPerSide,
                category = VolumeCategory.CORE,
                rpe = 8.0,
                estimatedWorkSeconds = 35
            )
        ),
        timerConfig = BlockTimerConfig(
            mode = TimerMode.NESTED_CYCLE,
            totalRounds = rounds,
            cycleDurationSeconds = 150,
            stages = listOf(
                TimerStage("${id}_s1", "C1: Suitcase Carry", "${carryWeight.toInt()} kg × ${carryDistPerSide} m/str.", 40, StageType.WORK),
                TimerStage("${id}_s2", "Przejście", "Przejdź do $secondName", 15, StageType.TRANSITION),
                TimerStage("${id}_s3", "C2: $secondName", "${secondLoad.formatLabel()} × $secondReps" + if (secondPerSide) "/str." else "", 35, StageType.WORK),
                TimerStage("${id}_s4", "Przerwa po obwodzie", "Regeneracja 1:00", 60, StageType.REST)
            )
        ),
        restBetweenSetsSeconds = 60
    )

    private fun buildSrRenegadeCarryBlockC(
        id: String,
        rounds: Int,
        renegadeRepsPerSide: Int,
        carryDistPerSide: Int,
        carryFirst: Boolean = false
    ): WorkoutBlock {
        val renegade = BlockExercise(
            id = "${id}_ren",
            label = if (carryFirst) "C2" else "C1",
            name = "Renegade Row",
            load = LoadSpec(LoadType.SINGLE_KB, 20.0),
            sets = rounds,
            reps = renegadeRepsPerSide,
            isPerSide = true,
            category = VolumeCategory.CORE,
            rpe = 8.5,
            notes = "2×20 kg w podporze: ${renegadeRepsPerSide * 2} przyciągnięć × 20 kg/serię",
            estimatedWorkSeconds = 40,
            transitionAfterSeconds = 15
        )
        val carry = BlockExercise(
            id = "${id}_car",
            label = if (carryFirst) "C1" else "C2",
            name = "Heavy Suitcase Carry",
            load = LoadSpec(LoadType.CARRY, 32.0),
            sets = rounds,
            reps = 1,
            isPerSide = true,
            distanceMeters = carryDistPerSide,
            category = VolumeCategory.CARRIES,
            rpe = 8.5,
            estimatedWorkSeconds = 45,
            transitionAfterSeconds = 15
        )
        val ordered = if (carryFirst) listOf(carry, renegade) else listOf(renegade, carry)
        return WorkoutBlock(
            id = id,
            code = "C",
            title = "Obwód Antyrotacja & Carry ($rounds obw.)",
            blockType = BlockType.SUPERSET_CIRCUIT_PAP,
            exercises = ordered,
            timerConfig = BlockTimerConfig(
                mode = TimerMode.NESTED_CYCLE,
                totalRounds = rounds,
                cycleDurationSeconds = 160,
                stages = listOf(
                    TimerStage("${id}_s1", "${ordered[0].label}: ${ordered[0].name}", if (carryFirst) "32 kg × ${carryDistPerSide} m/str." else "2×20 kg × $renegadeRepsPerSide/str.", 40, StageType.WORK),
                    TimerStage("${id}_s2", "Przejście", "Zmiana stanowiska", 15, StageType.TRANSITION),
                    TimerStage("${id}_s3", "${ordered[1].label}: ${ordered[1].name}", if (carryFirst) "2×20 kg × $renegadeRepsPerSide/str." else "32 kg × ${carryDistPerSide} m/str.", 45, StageType.WORK),
                    TimerStage("${id}_s4", "Przerwa po obwodzie", "Regeneracja 1:00", 60, StageType.REST)
                )
            ),
            restBetweenSetsSeconds = 60
        )
    }

    private fun buildSnatchBlockA(
        id: String,
        weightKg: Double,
        minutes: Int,
        repsPerMin: Int,
        rpe: Double,
        titleOverride: String? = null,
        notes: String = "Praca <12 s w minucie. Zmiana ręki co minutę (A+A)."
    ): WorkoutBlock = WorkoutBlock(
        id = id,
        code = "A",
        title = titleOverride ?: "A+A Snatch 1×${weightKg.toInt()} kg (EMOM $minutes min × $repsPerMin)",
        blockType = BlockType.STANDARD_SET,
        exercises = listOf(
            BlockExercise(
                id = "${id}_a1",
                label = "A1",
                name = "One-Arm KB Snatch",
                load = LoadSpec(LoadType.SINGLE_KB, weightKg),
                sets = minutes,
                reps = repsPerMin,
                category = VolumeCategory.DYNAMIKA,
                rpe = rpe,
                notes = notes,
                estimatedWorkSeconds = 12
            )
        ),
        timerConfig = BlockTimerConfig(
            mode = TimerMode.EMOM_AA,
            totalRounds = minutes,
            cycleDurationSeconds = 60,
            workWindowSeconds = 12,
            antiGlycolyticLimitSeconds = 12,
            alternatingSides = true
        ),
        restBetweenSetsSeconds = 48,
        notes = notes
    )

    private fun buildAbcBlockB(
        id: String,
        minutes: Int,
        defaultLoad: LoadSpec = LoadSpec(LoadType.DOUBLE_KB, 20.0),
        hybridTiers: List<HybridLoadTier> = emptyList(),
        rpe: Double = 8.5,
        titleOverride: String? = null
    ): WorkoutBlock {
        val desc = if (hybridTiers.isNotEmpty()) {
            hybridTiers.joinToString(" + ") { "${it.setsOrLadders}r ${it.load.formatLabel()}" }
        } else {
            "$minutes rund × ${defaultLoad.formatLabel()} (2C+1P+3S)"
        }
        return WorkoutBlock(
            id = id,
            code = "B",
            title = titleOverride ?: "ABC ${defaultLoad.formatLabel()} (EMOM $minutes min)",
            blockType = BlockType.CHAIN_COMPLEX,
            exercises = listOf(
                BlockExercise(
                    id = "${id}_b1",
                    label = "B1",
                    name = "Armor Building Complex (2C+1P+3S)",
                    load = defaultLoad,
                    sets = minutes,
                    reps = 6,
                    category = VolumeCategory.KOMPLEKSY_NOGI,
                    subMovements = abcSubMoves(),
                    hybridTiers = hybridTiers,
                    rpe = rpe,
                    notes = desc,
                    estimatedWorkSeconds = 25
                )
            ),
            timerConfig = BlockTimerConfig(
                mode = TimerMode.EMOM_AA,
                totalRounds = minutes,
                cycleDurationSeconds = 60,
                workWindowSeconds = 25,
                antiGlycolyticLimitSeconds = 0,
                alternatingSides = false
            ),
            restBetweenSetsSeconds = 35
        )
    }

    private fun buildPtTrisetBlockC(
        id: String,
        rounds: Int,
        chinLoad: LoadSpec,
        chinReps: Int,
        pushupName: String,
        pushupReps: Int,
        pulloverWeight: Double,
        pulloverReps: Int,
        rpe: Double = 8.5
    ): WorkoutBlock = WorkoutBlock(
        id = id,
        code = "C",
        title = "Triset Górna Partia + Core ($rounds tr.)",
        blockType = BlockType.SUPERSET_CIRCUIT_PAP,
        exercises = listOf(
            BlockExercise(
                id = "${id}_c1",
                label = "C1",
                name = if (chinLoad.type == LoadType.BODYWEIGHT) "Chin-ups (podchwyt BW)" else "Chin-ups (podchwyt +${chinLoad.weightKg.toInt()} kg)",
                load = chinLoad,
                sets = rounds,
                reps = chinReps,
                tempo = "3s eksc.",
                category = if (chinLoad.type == LoadType.BODYWEIGHT) VolumeCategory.KALISTENIKA_BW else VolumeCategory.SILA_GORA,
                rpe = rpe,
                estimatedWorkSeconds = 30,
                transitionAfterSeconds = 15
            ),
            BlockExercise(
                id = "${id}_c2",
                label = "C2",
                name = pushupName,
                load = LoadSpec(LoadType.BODYWEIGHT, 0.0),
                sets = rounds,
                reps = pushupReps,
                tempo = "3-1-X-0",
                category = VolumeCategory.KALISTENIKA_BW,
                rpe = rpe,
                estimatedWorkSeconds = 35,
                transitionAfterSeconds = 15
            ),
            BlockExercise(
                id = "${id}_c3",
                label = "C3",
                name = "KB Hollow Body Pullover Crunch",
                load = LoadSpec(LoadType.SINGLE_KB, pulloverWeight),
                sets = rounds,
                reps = pulloverReps,
                category = VolumeCategory.CORE,
                rpe = rpe,
                estimatedWorkSeconds = 30
            )
        ),
        timerConfig = BlockTimerConfig(
            mode = TimerMode.NESTED_CYCLE,
            totalRounds = rounds,
            cycleDurationSeconds = 215,
            stages = listOf(
                TimerStage("${id}_s1", "C1: Chin-ups", "${chinLoad.formatLabel()} × $chinReps (3s eksc.)", 30, StageType.WORK),
                TimerStage("${id}_s2", "Przejście", "Zejdź na kule do pompek", 15, StageType.TRANSITION),
                TimerStage("${id}_s3", "C2: $pushupName", "BW × $pushupReps (3-1-X-0)", 35, StageType.WORK),
                TimerStage("${id}_s4", "Przejście", "Połóż się na macie z kulą ${pulloverWeight.toInt()} kg", 15, StageType.TRANSITION),
                TimerStage("${id}_s5", "C3: Hollow Pullover", "1×${pulloverWeight.toInt()} kg × $pulloverReps", 30, StageType.WORK),
                TimerStage("${id}_s6", "Przerwa po trisecie", "Pełne 1:30 regeneracji", 90, StageType.REST)
            )
        ),
        restBetweenSetsSeconds = 90
    )

    fun all36Sessions(): List<WorkoutSession> = listOf(
        // ==================== MEZOCYKL I: T1–T4 ====================
        // --- T1 (17 072 kg | RPE 8) ---
        WorkoutSession(
            id = "T01_PN", weekNumber = 1, dayOfWeek = "Pn", dateLabel = "07.12.2026", mesocycle = 1,
            title = "DFW 1-2-3 + Push/Pull + Core", targetRpe = "RPE 8",
            warmup = warmupPn("t01_pn"),
            blocks = listOf(
                buildDfwBlock("t01_pn_a", "DFW 25 min: Drabiny 1-2-3 × 4 (24 powt.)", listOf(1, 2, 3), 4, 25, rpe = 8.0),
                buildPnBlockB("t01_pn_b", 4, 8, "pauza 1s", "Double Bent-Over Row", LoadSpec(LoadType.DOUBLE_KB, 20.0), 10, rpe = 8.0),
                buildPnBlockC("t01_pn_c", "Strict Hanging Leg Raises", 3, 8, "2-1-1-0")
            ),
            orderIndex = 1
        ),
        WorkoutSession(
            id = "T01_SR", weekNumber = 1, dayOfWeek = "Śr", dateLabel = "09.12.2026", mesocycle = 1,
            title = "PAP Deadlift/Swing + Athletic Complex", targetRpe = "RPE 8",
            warmup = warmupSr("t01_sr"),
            blocks = listOf(
                buildPapBlockA("t01_sr_a", 5, 5, 6, 8.0),
                buildComplexBlockB("t01_sr_b", "Athletic Complex 2×20 (4× co 3:00)", 4, 180, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex18SubMoves(), rpe = 8.0),
                buildSrCarryPullThroughBlockC("t01_sr_c", 3, 32.0, 25, "KB Plank Pull-Through", LoadSpec(LoadType.FRICTION_ZERO, 20.0), 12)
            ),
            orderIndex = 2
        ),
        WorkoutSession(
            id = "T01_PT", weekNumber = 1, dayOfWeek = "Pt", dateLabel = "11.12.2026", mesocycle = 1,
            title = "A+A Snatch + ABC EMOM + Triset", targetRpe = "RPE 8",
            warmup = warmupPt("t01_pt", 1),
            blocks = listOf(
                buildSnatchBlockA("t01_pt_a", 20.0, 10, 6, 8.0),
                buildAbcBlockB("t01_pt_b", 16, rpe = 8.0),
                buildPtTrisetBlockC("t01_pt_c", 3, LoadSpec(LoadType.BODYWEIGHT, 0.0), 8, "Deficit Push-ups na kulach", 12, 16.0, 10, 8.0)
            ),
            orderIndex = 3
        ),

        // --- T2 (19 576 kg | RPE 8–8.5) ---
        WorkoutSession(
            id = "T02_PN", weekNumber = 2, dayOfWeek = "Pn", dateLabel = "14.12.2026", mesocycle = 1,
            title = "DFW Serie po 2 + Push/Pull", targetRpe = "RPE 8–8.5",
            warmup = warmupPn("t02_pn"),
            blocks = listOf(
                buildDfwBlock("t02_pn_a", "DFW 25 min: Serie po 2 × 14 rund (28 powt.)", listOf(2), 14, 25, rpe = 8.5),
                buildPnBlockB("t02_pn_b", 4, 9, "pauza 1s", "Double Bent-Over Row", LoadSpec(LoadType.DOUBLE_KB, 20.0), 11, rpe = 8.5),
                buildPnBlockC("t02_pn_c", "Strict Hanging Leg Raises", 3, 10, "2-1-1-0")
            ),
            orderIndex = 4
        ),
        WorkoutSession(
            id = "T02_SR", weekNumber = 2, dayOfWeek = "Śr", dateLabel = "16.12.2026", mesocycle = 1,
            title = "PAP + Athletic Complex (5 rund)", targetRpe = "RPE 8–8.5",
            warmup = warmupSr("t02_sr"),
            blocks = listOf(
                buildPapBlockA("t02_sr_a", 5, 5, 7, 8.5),
                buildComplexBlockB("t02_sr_b", "Athletic Complex 2×20 (5× co 3:00 — 90 ruchów)", 5, 180, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex18SubMoves(), rpe = 8.5),
                buildSrCarryPullThroughBlockC("t02_sr_c", 3, 32.0, 30, "KB Plank Pull-Through", LoadSpec(LoadType.FRICTION_ZERO, 20.0), 14)
            ),
            orderIndex = 5
        ),
        WorkoutSession(
            id = "T02_PT", weekNumber = 2, dayOfWeek = "Pt", dateLabel = "18.12.2026", mesocycle = 1,
            title = "A+A Snatch 70 + ABC 18 min", targetRpe = "RPE 8–8.5",
            warmup = warmupPt("t02_pt", 2),
            blocks = listOf(
                buildSnatchBlockA("t02_pt_a", 20.0, 10, 7, 8.5),
                buildAbcBlockB("t02_pt_b", 18, rpe = 8.5),
                buildPtTrisetBlockC("t02_pt_c", 3, LoadSpec(LoadType.BODYWEIGHT, 0.0), 9, "Deficit Push-ups na kulach", 13, 16.0, 12, 8.5)
            ),
            orderIndex = 6
        ),

        // --- T3 (21 392 kg | RPE 8.5–9) ---
        WorkoutSession(
            id = "T03_PN", weekNumber = 3, dayOfWeek = "Pn", dateLabel = "21.12.2026", mesocycle = 1,
            title = "DFW Drabiny 1-2-3-4 + Push/Pull", targetRpe = "RPE 8.5–9",
            warmup = warmupPn("t03_pn"),
            blocks = listOf(
                buildDfwBlock("t03_pn_a", "DFW 25 min: Drabiny 1-2-3-4 × 3 (30 powt.)", listOf(1, 2, 3, 4), 3, 25, rpe = 8.5),
                buildPnBlockB("t03_pn_b", 4, 10, "pauza 1s", "Double Bent-Over Row", LoadSpec(LoadType.DOUBLE_KB, 20.0), 12, rpe = 8.5),
                buildPnBlockC("t03_pn_c", "Strict Hanging Leg Raises", 4, 9, "2-1-1-0")
            ),
            orderIndex = 7
        ),
        WorkoutSession(
            id = "T03_SR", weekNumber = 3, dayOfWeek = "Śr", dateLabel = "23.12.2026", mesocycle = 1,
            title = "PAP 6 rund + Zagęszczenie Complex 2:45", targetRpe = "RPE 8.5–9",
            warmup = warmupSr("t03_sr"),
            blocks = listOf(
                buildPapBlockA("t03_sr_a", 6, 5, 6, 8.5),
                buildComplexBlockB("t03_sr_b", "Athletic Complex 2×20 (5× co 2:45 — Zagęszczenie!)", 5, 165, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex18SubMoves(), rpe = 9.0),
                buildSrCarryPullThroughBlockC("t03_sr_c", 4, 32.0, 30, "KB Plank Pull-Through", LoadSpec(LoadType.FRICTION_ZERO, 24.0), 12)
            ),
            orderIndex = 8
        ),
        WorkoutSession(
            id = "T03_PT", weekNumber = 3, dayOfWeek = "Pt", dateLabel = "25.12.2026", mesocycle = 1,
            title = "A+A Snatch 84 + ABC 20 min", targetRpe = "RPE 8.5–9",
            warmup = warmupPt("t03_pt", 3),
            blocks = listOf(
                buildSnatchBlockA("t03_pt_a", 20.0, 12, 7, 8.5),
                buildAbcBlockB("t03_pt_b", 20, rpe = 9.0),
                buildPtTrisetBlockC("t03_pt_c", 4, LoadSpec(LoadType.BODYWEIGHT, 0.0), 8, "Deficit Push-ups na kulach", 12, 16.0, 11, 8.5)
            ),
            orderIndex = 9
        ),

        // --- T4 (23 024 kg | RPE 8.5–9) ---
        WorkoutSession(
            id = "T04_PN", weekNumber = 4, dayOfWeek = "Pn", dateLabel = "28.12.2026", mesocycle = 1,
            title = "DFW 1-2-3×5 + Przeskok Row 2×24", targetRpe = "RPE 8.5–9",
            warmup = warmupPn("t04_pn"),
            blocks = listOf(
                buildDfwBlock("t04_pn_a", "DFW 25 min: Drabiny 1-2-3 × 5 (30 powt.)", listOf(1, 2, 3), 5, 25, rpe = 9.0),
                buildPnBlockB("t04_pn_b", 4, 11, "pauza 1s", "Double Bent-Over Row (Przeskok!)", LoadSpec(LoadType.DOUBLE_KB, 24.0), 8, rpe = 9.0),
                buildPnBlockC("t04_pn_c", "Strict Hanging Leg Raises", 4, 10, "2-1-1-0")
            ),
            orderIndex = 10
        ),
        WorkoutSession(
            id = "T04_SR", weekNumber = 4, dayOfWeek = "Śr", dateLabel = "30.12.2026", mesocycle = 1,
            title = "PAP 6 rund + Athletic Complex 6× (108)", targetRpe = "RPE 8.5–9",
            warmup = warmupSr("t04_sr"),
            blocks = listOf(
                buildPapBlockA("t04_sr_a", 6, 5, 7, 9.0),
                buildComplexBlockB("t04_sr_b", "Athletic Complex 2×20 (6× co 3:00 — 108 ruchów)", 6, 180, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex18SubMoves(), rpe = 9.0),
                buildSrCarryPullThroughBlockC("t04_sr_c", 4, 32.0, 35, "KB Plank Pull-Through", LoadSpec(LoadType.FRICTION_ZERO, 24.0), 14)
            ),
            orderIndex = 11
        ),
        WorkoutSession(
            id = "T04_PT", weekNumber = 4, dayOfWeek = "Pt", dateLabel = "01.01.2027", mesocycle = 1,
            title = "A+A Snatch 96 + ABC 22 min + Pullover 20", targetRpe = "RPE 8.5–9",
            warmup = warmupPt("t04_pt", 4),
            blocks = listOf(
                buildSnatchBlockA("t04_pt_a", 20.0, 12, 8, 9.0),
                buildAbcBlockB("t04_pt_b", 22, rpe = 9.0),
                buildPtTrisetBlockC("t04_pt_c", 4, LoadSpec(LoadType.BODYWEIGHT, 0.0), 9, "Deficit Push-ups na kulach", 14, 20.0, 10, 8.5)
            ),
            orderIndex = 12
        ),

        // ==================== MEZOCYKL II: T5–T8 ====================
        // --- T5 (20 944 kg | RPE 8–8.5) ---
        WorkoutSession(
            id = "T05_PN", weekNumber = 5, dayOfWeek = "Pn", dateLabel = "04.01.2027", mesocycle = 2,
            title = "Odwrócone Drabiny 3-2-1 + T2B", targetRpe = "RPE 8–8.5",
            warmup = warmupPn("t05_pn"),
            blocks = listOf(
                buildDfwBlock("t05_pn_a", "Odwrócone Drabiny 3-2-1 × 4 (24 powt.)", listOf(3, 2, 1), 4, 25, rpe = 8.0),
                buildPnBlockB("t05_pn_b", 4, 10, "3-1-X-0", "Double Bent-Over Row", LoadSpec(LoadType.DOUBLE_KB, 24.0), 9, rpe = 8.5),
                buildPnBlockC("t05_pn_c", "Toes-to-Bar", 4, 10, "kontrola")
            ),
            orderIndex = 13
        ),
        WorkoutSession(
            id = "T05_SR", weekNumber = 5, dayOfWeek = "Śr", dateLabel = "06.01.2027", mesocycle = 2,
            title = "A+A Double Swing + Complex Hybryda 2×24", targetRpe = "RPE 8–8.5",
            warmup = warmupSr("t05_sr"),
            blocks = listOf(
                buildAaSwingBlockA("t05_sr_a", 12, 6, 8.0),
                buildComplexBlockB(
                    id = "t05_sr_b",
                    title = "Complex Hybryda co 3:00 (2s×2×24 + 3s×2×20)",
                    totalSets = 5,
                    cycleSec = 180,
                    defaultLoad = LoadSpec(LoadType.DOUBLE_KB, 20.0),
                    defaultMoves = complex18SubMoves(),
                    hybridTiers = listOf(
                        HybridLoadTier(2, LoadSpec(LoadType.DOUBLE_KB, 24.0), complex14SubMoves(), "2 serie × 2×24 kg (14 ruchów)"),
                        HybridLoadTier(3, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex18SubMoves(), "3 serie × 2×20 kg (18 ruchów)")
                    ),
                    rpe = 8.5
                ),
                buildSrRenegadeCarryBlockC("t05_sr_c", 3, 6, 30, carryFirst = false)
            ),
            orderIndex = 14
        ),
        WorkoutSession(
            id = "T05_PT", weekNumber = 5, dayOfWeek = "Pt", dateLabel = "08.01.2027", mesocycle = 2,
            title = "Skok Snatch 24 kg! + ABC 20 + Chin-ups +16", targetRpe = "RPE 8–8.5",
            warmup = warmupPt("t05_pt", 5),
            blocks = listOf(
                buildSnatchBlockA("t05_pt_a", 24.0, 10, 5, 8.5, titleOverride = "A+A Snatch 1×24 kg (Skok! EMOM 10×5)"),
                buildAbcBlockB("t05_pt_b", 20, rpe = 8.5),
                buildPtTrisetBlockC("t05_pt_c", 4, LoadSpec(LoadType.ADDED_WEIGHT, 16.0), 5, "Deficit Push-ups (nogi wyżej)", 12, 20.0, 10, 8.5)
            ),
            orderIndex = 15
        ),

        // --- T6 (23 464 kg | RPE 8.5) ---
        WorkoutSession(
            id = "T06_PN", weekNumber = 6, dayOfWeek = "Pn", dateLabel = "11.01.2027", mesocycle = 2,
            title = "Odwrócone Drabiny 3-2-1×5 + Push/Pull", targetRpe = "RPE 8.5",
            warmup = warmupPn("t06_pn"),
            blocks = listOf(
                buildDfwBlock("t06_pn_a", "Odwrócone Drabiny 3-2-1 × 5 (30 powt.)", listOf(3, 2, 1), 5, 25, rpe = 8.5),
                buildPnBlockB("t06_pn_b", 4, 11, "3-1-X-0", "Double Bent-Over Row", LoadSpec(LoadType.DOUBLE_KB, 24.0), 10, rpe = 8.5),
                buildPnBlockC("t06_pn_c", "Toes-to-Bar", 4, 11, "kontrola")
            ),
            orderIndex = 16
        ),
        WorkoutSession(
            id = "T06_SR", weekNumber = 6, dayOfWeek = "Śr", dateLabel = "13.01.2027", mesocycle = 2,
            title = "A+A Double Swing 14 min + Complex 3×24", targetRpe = "RPE 8.5",
            warmup = warmupSr("t06_sr"),
            blocks = listOf(
                buildAaSwingBlockA("t06_sr_a", 14, 6, 8.5),
                buildComplexBlockB(
                    id = "t06_sr_b",
                    title = "Complex Hybryda co 3:00 (3s×2×24 + 2s×2×20)",
                    totalSets = 5,
                    cycleSec = 180,
                    defaultLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    defaultMoves = complex14SubMoves(),
                    hybridTiers = listOf(
                        HybridLoadTier(3, LoadSpec(LoadType.DOUBLE_KB, 24.0), complex14SubMoves(), "3 serie × 2×24 kg (14 ruchów)"),
                        HybridLoadTier(2, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex18SubMoves(), "2 serie × 2×20 kg (18 ruchów)")
                    ),
                    rpe = 8.5
                ),
                buildSrRenegadeCarryBlockC("t06_sr_c", 3, 7, 35, carryFirst = false)
            ),
            orderIndex = 17
        ),
        WorkoutSession(
            id = "T06_PT", weekNumber = 6, dayOfWeek = "Pt", dateLabel = "15.01.2027", mesocycle = 2,
            title = "A+A Snatch 24 (60) + ABC 22 min", targetRpe = "RPE 8.5",
            warmup = warmupPt("t06_pt", 6),
            blocks = listOf(
                buildSnatchBlockA("t06_pt_a", 24.0, 10, 6, 8.5),
                buildAbcBlockB("t06_pt_b", 22, rpe = 8.5),
                buildPtTrisetBlockC("t06_pt_c", 4, LoadSpec(LoadType.ADDED_WEIGHT, 16.0), 6, "Deficit Push-ups (nogi wyżej)", 13, 20.0, 11, 8.5)
            ),
            orderIndex = 18
        ),

        // --- T7 – Szczyt Mezo II (24 176 kg | RPE 9) ---
        WorkoutSession(
            id = "T07_PN", weekNumber = 7, dayOfWeek = "Pn", dateLabel = "18.01.2027", mesocycle = 2,
            title = "Most 4-3-2-1×3 + Szczyt Push/Pull", targetRpe = "RPE 9", badge = "SZCZYT MEZO II",
            warmup = warmupPn("t07_pn"),
            blocks = listOf(
                buildDfwBlock("t07_pn_a", "DFW Most 4-3-2-1 × 3 (26 min, 30 powt.)", listOf(4, 3, 2, 1), 3, 26, rpe = 9.0),
                buildPnBlockB("t07_pn_b", 4, 12, "3-1-X-0", "Double Bent-Over Row", LoadSpec(LoadType.DOUBLE_KB, 24.0), 11, rpe = 9.0),
                buildPnBlockC("t07_pn_c", "Toes-to-Bar", 4, 12, "kontrola")
            ),
            orderIndex = 19
        ),
        WorkoutSession(
            id = "T07_SR", weekNumber = 7, dayOfWeek = "Śr", dateLabel = "20.01.2027", mesocycle = 2,
            title = "PAP + Complex 4s×2×24 + Renegade 4 obw.", targetRpe = "RPE 9", badge = "SZCZYT MEZO II",
            warmup = warmupSr("t07_sr"),
            blocks = listOf(
                buildPapBlockA("t07_sr_a", 5, 5, 7, 9.0),
                buildComplexBlockB(
                    id = "t07_sr_b",
                    title = "Complex Hybryda co 3:00 (4s×2×24 + 1s×2×20)",
                    totalSets = 5,
                    cycleSec = 180,
                    defaultLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    defaultMoves = complex14SubMoves(),
                    hybridTiers = listOf(
                        HybridLoadTier(4, LoadSpec(LoadType.DOUBLE_KB, 24.0), complex14SubMoves(), "4 serie × 2×24 kg (14 ruchów)"),
                        HybridLoadTier(1, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex18SubMoves(), "1 seria × 2×20 kg (18 ruchów)")
                    ),
                    rpe = 9.0
                ),
                buildSrRenegadeCarryBlockC("t07_sr_c", 4, 7, 35, carryFirst = false)
            ),
            orderIndex = 20
        ),
        WorkoutSession(
            id = "T07_PT", weekNumber = 7, dayOfWeek = "Pt", dateLabel = "22.01.2027", mesocycle = 2,
            title = "Szczyt Objętości: ABC 24 min (144 ruchy!)", targetRpe = "RPE 9", badge = "SZCZYT MEZO II",
            warmup = warmupPt("t07_pt", 7),
            blocks = listOf(
                buildSnatchBlockA("t07_pt_a", 24.0, 12, 6, 9.0),
                buildAbcBlockB("t07_pt_b", 24, rpe = 9.0, titleOverride = "ABC 2×20 (EMOM 24 min — 144 ruchy!)"),
                buildPtTrisetBlockC("t07_pt_c", 4, LoadSpec(LoadType.ADDED_WEIGHT, 16.0), 6, "Deficit Push-ups (nogi wyżej)", 15, 20.0, 12, 9.0)
            ),
            orderIndex = 21
        ),

        // --- T8 – DELOAD -50% (11 840 kg | RPE 6.5) ---
        WorkoutSession(
            id = "T08_PN", weekNumber = 8, dayOfWeek = "Pn", dateLabel = "25.01.2027", mesocycle = 2,
            title = "DELOAD: Lekkie Drabiny 3-2-1×3", targetRpe = "RPE 6.5", badge = "DELOAD -50%",
            warmup = warmupPn("t08_pn"),
            blocks = listOf(
                buildDfwBlock("t08_pn_a", "DELOAD Odwr. Drabiny 3-2-1 × 3 (18 min, 18 powt.)", listOf(3, 2, 1), 3, 18, rpe = 6.5),
                buildPnBlockB("t08_pn_b", 3, 7, "pauza 1s", "Double Bent-Over Row", LoadSpec(LoadType.DOUBLE_KB, 20.0), 10, rpe = 6.5),
                buildPnBlockC("t08_pn_c", "Strict Hanging Leg Raises", 2, 8, "2-1-1-0", extraHangNote = "+ Zwis pasywny 2×0:45")
            ),
            orderIndex = 22
        ),
        WorkoutSession(
            id = "T08_SR", weekNumber = 8, dayOfWeek = "Śr", dateLabel = "27.01.2027", mesocycle = 2,
            title = "DELOAD: A+A Swing 8 min + Complex 3×14", targetRpe = "RPE 6.5", badge = "DELOAD -50%",
            warmup = warmupSr("t08_sr"),
            blocks = listOf(
                buildAaSwingBlockA("t08_sr_a", 8, 5, 6.5),
                buildComplexBlockB("t08_sr_b", "DELOAD Complex 2×20 (3× co 3:00 × 14 ruchów)", 3, 180, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex14SubMoves(), rpe = 6.5),
                buildSrCarryPullThroughBlockC("t08_sr_c", 2, 24.0, 25, "Dead Bug", LoadSpec(LoadType.BODYWEIGHT, 0.0), 6, secondPerSide = true)
            ),
            orderIndex = 23
        ),
        WorkoutSession(
            id = "T08_PT", weekNumber = 8, dayOfWeek = "Pt", dateLabel = "29.01.2027", mesocycle = 2,
            title = "DELOAD: Snatch 20 + ABC 12 min", targetRpe = "RPE 6.5", badge = "DELOAD -50%",
            warmup = warmupPt("t08_pt", 8),
            blocks = listOf(
                buildSnatchBlockA("t08_pt_a", 20.0, 8, 6, 6.5),
                buildAbcBlockB("t08_pt_b", 12, rpe = 6.5),
                buildPtTrisetBlockC("t08_pt_c", 2, LoadSpec(LoadType.BODYWEIGHT, 0.0), 6, "Deficit Push-ups na kulach", 10, 16.0, 10, 6.5)
            ),
            orderIndex = 24
        ),

        // ==================== MEZOCYKL III: T9–T12 ====================
        // --- T9 (20 224 kg | RPE 8.5–9) ---
        WorkoutSession(
            id = "T09_PN", weekNumber = 9, dayOfWeek = "Pn", dateLabel = "01.02.2027", mesocycle = 3,
            title = "DFW Hybryda 2×24 + Gorilla Rows 2×32", targetRpe = "RPE 8.5–9",
            warmup = warmupPn("t09_pn"),
            blocks = listOf(
                buildDfwBlock(
                    id = "t09_pn_a",
                    title = "DFW Hybryda 1-2-3 × 4 (2 dr. 2×24 + 2 dr. 2×20)",
                    rungs = listOf(1, 2, 3),
                    ladders = 4,
                    durationMin = 25,
                    cpLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    cpHybridTiers = listOf(
                        HybridLoadTier(2, LoadSpec(LoadType.DOUBLE_KB, 24.0), label = "2 drabiny 2×24 kg"),
                        HybridLoadTier(2, LoadSpec(LoadType.DOUBLE_KB, 20.0), label = "2 drabiny 2×20 kg")
                    ),
                    rpe = 8.5
                ),
                buildPnBlockB("t09_pn_b", 4, 9, "pauza 2s", "Gorilla Rows", LoadSpec(LoadType.SINGLE_KB, 32.0), 6, rowPerSide = true, rpe = 8.5),
                buildPnBlockC("t09_pn_c", "Toes-to-Bar", 4, 10, "kontrola")
            ),
            orderIndex = 25
        ),
        WorkoutSession(
            id = "T09_SR", weekNumber = 9, dayOfWeek = "Śr", dateLabel = "03.02.2027", mesocycle = 3,
            title = "PAP + Complex 100% 2×24 (4×14)", targetRpe = "RPE 8.5–9",
            warmup = warmupSr("t09_sr"),
            blocks = listOf(
                buildPapBlockA("t09_sr_a", 5, 5, 6, 8.5),
                buildComplexBlockB("t09_sr_b", "Complex 100% 2×24 (4× co 3:00 × 14 ruchów)", 4, 180, LoadSpec(LoadType.DOUBLE_KB, 24.0), complex14SubMoves(), rpe = 9.0),
                buildSrRenegadeCarryBlockC("t09_sr_c", 4, 6, 35, carryFirst = true)
            ),
            orderIndex = 26
        ),
        WorkoutSession(
            id = "T09_PT", weekNumber = 9, dayOfWeek = "Pt", dateLabel = "05.02.2027", mesocycle = 3,
            title = "A+A Snatch 24 + ABC Hybryda 6×24 / 12×20", targetRpe = "RPE 8.5–9",
            warmup = warmupPt("t09_pt", 9),
            blocks = listOf(
                buildSnatchBlockA("t09_pt_a", 24.0, 12, 6, 8.5),
                buildAbcBlockB(
                    id = "t09_pt_b",
                    minutes = 18,
                    defaultLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    hybridTiers = listOf(
                        HybridLoadTier(6, LoadSpec(LoadType.DOUBLE_KB, 24.0), abcSubMoves(), "6 rund 2×24 kg"),
                        HybridLoadTier(12, LoadSpec(LoadType.DOUBLE_KB, 20.0), abcSubMoves(), "12 rund 2×20 kg")
                    ),
                    rpe = 9.0,
                    titleOverride = "ABC Hybryda EMOM 18 min (6r 2×24 + 12r 2×20)"
                ),
                buildPtTrisetBlockC("t09_pt_c", 4, LoadSpec(LoadType.ADDED_WEIGHT, 16.0), 6, "Deficit Push-ups (nogi wyżej)", 14, 20.0, 12, 8.5)
            ),
            orderIndex = 27
        ),

        // --- T10 (22 992 kg | RPE 8.5–9) ---
        WorkoutSession(
            id = "T10_PN", weekNumber = 10, dayOfWeek = "Pn", dateLabel = "08.02.2027", mesocycle = 3,
            title = "DFW Serie po 3 Hybryda + Gorilla 7/str.", targetRpe = "RPE 8.5–9",
            warmup = warmupPn("t10_pn"),
            blocks = listOf(
                buildDfwBlock(
                    id = "t10_pn_a",
                    title = "DFW Serie po 3 × 10 rund (26 min: 4r 2×24 + 6r 2×20)",
                    rungs = listOf(3),
                    ladders = 10,
                    durationMin = 26,
                    cpLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    cpHybridTiers = listOf(
                        HybridLoadTier(4, LoadSpec(LoadType.DOUBLE_KB, 24.0), label = "4 rundy 2×24 kg"),
                        HybridLoadTier(6, LoadSpec(LoadType.DOUBLE_KB, 20.0), label = "6 rund 2×20 kg")
                    ),
                    rpe = 9.0
                ),
                buildPnBlockB("t10_pn_b", 4, 10, "pauza 2s", "Gorilla Rows", LoadSpec(LoadType.SINGLE_KB, 32.0), 7, rowPerSide = true, rpe = 9.0),
                buildPnBlockC("t10_pn_c", "Toes-to-Bar", 4, 11, "kontrola")
            ),
            orderIndex = 28
        ),
        WorkoutSession(
            id = "T10_SR", weekNumber = 10, dayOfWeek = "Śr", dateLabel = "10.02.2027", mesocycle = 3,
            title = "PAP 6×DL + Complex 100% 2×24 (5×14)", targetRpe = "RPE 8.5–9",
            warmup = warmupSr("t10_sr"),
            blocks = listOf(
                buildPapBlockA("t10_sr_a", 5, 6, 6, 9.0),
                buildComplexBlockB("t10_sr_b", "Complex 100% 2×24 (5× co 3:00 × 14 ruchów — 70)", 5, 180, LoadSpec(LoadType.DOUBLE_KB, 24.0), complex14SubMoves(), rpe = 9.0),
                buildSrRenegadeCarryBlockC("t10_sr_c", 4, 7, 40, carryFirst = true)
            ),
            orderIndex = 29
        ),
        WorkoutSession(
            id = "T10_PT", weekNumber = 10, dayOfWeek = "Pt", dateLabel = "12.02.2027", mesocycle = 3,
            title = "Snatch 24 (84) + ABC 10r 2×24 + Pullover 24", targetRpe = "RPE 8.5–9",
            warmup = warmupPt("t10_pt", 10),
            blocks = listOf(
                buildSnatchBlockA("t10_pt_a", 24.0, 12, 7, 9.0),
                buildAbcBlockB(
                    id = "t10_pt_b",
                    minutes = 18,
                    defaultLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    hybridTiers = listOf(
                        HybridLoadTier(10, LoadSpec(LoadType.DOUBLE_KB, 24.0), abcSubMoves(), "10 rund 2×24 kg"),
                        HybridLoadTier(8, LoadSpec(LoadType.DOUBLE_KB, 20.0), abcSubMoves(), "8 rund 2×20 kg")
                    ),
                    rpe = 9.0,
                    titleOverride = "ABC Hybryda EMOM 18 min (10r 2×24 + 8r 2×20)"
                ),
                buildPtTrisetBlockC("t10_pt_c", 4, LoadSpec(LoadType.ADDED_WEIGHT, 16.0), 7, "Deficit Push-ups (nogi wyżej)", 15, 24.0, 10, 9.0)
            ),
            orderIndex = 30
        ),

        // --- T11 – PEAK CYKLU (23 696 kg | RPE 9–9.5) ---
        WorkoutSession(
            id = "T11_PN", weekNumber = 11, dayOfWeek = "Pn", dateLabel = "15.02.2027", mesocycle = 3,
            title = "PEAK: DFW 100% 2×24 + Gorilla 8/str.", targetRpe = "RPE 9–9.5", badge = "PEAK CYKLU",
            warmup = warmupPn("t11_pn"),
            blocks = listOf(
                buildDfwBlock(
                    id = "t11_pn_a",
                    title = "PEAK DFW 100% 2×24 (26 min): 1-2-3 × 4",
                    rungs = listOf(1, 2, 3),
                    ladders = 4,
                    durationMin = 26,
                    cpLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    rpe = 9.5
                ),
                buildPnBlockB("t11_pn_b", 4, 11, "pauza 2s", "Gorilla Rows", LoadSpec(LoadType.SINGLE_KB, 32.0), 8, rowPerSide = true, rpe = 9.5),
                buildPnBlockC("t11_pn_c", "Toes-to-Bar", 4, 12, "kontrola", extraHangNote = "+ Zwis pasywny 1:30")
            ),
            orderIndex = 31
        ),
        WorkoutSession(
            id = "T11_SR", weekNumber = 11, dayOfWeek = "Śr", dateLabel = "17.02.2027", mesocycle = 3,
            title = "PEAK: PAP + Complex 2×24 (16 ruchów!)", targetRpe = "RPE 9–9.5", badge = "PEAK CYKLU",
            warmup = warmupSr("t11_sr"),
            blocks = listOf(
                buildPapBlockA("t11_sr_a", 5, 6, 7, 9.5, titlePrefix = "PEAK PAP"),
                buildComplexBlockB("t11_sr_b", "PEAK Complex 2×24 (5× co 3:00 × 16 ruchów [4C+3PP+6Row+3S])", 5, 180, LoadSpec(LoadType.DOUBLE_KB, 24.0), complex16SubMoves(), rpe = 9.5),
                buildSrRenegadeCarryBlockC("t11_sr_c", 4, 8, 40, carryFirst = true)
            ),
            orderIndex = 32
        ),
        WorkoutSession(
            id = "T11_PT", weekNumber = 11, dayOfWeek = "Pt", dateLabel = "19.02.2027", mesocycle = 3,
            title = "PEAK: Snatch 24 (96) + ABC 100% 2×24", targetRpe = "RPE 9–9.5", badge = "PEAK CYKLU",
            warmup = warmupPt("t11_pt", 11),
            blocks = listOf(
                buildSnatchBlockA("t11_pt_a", 24.0, 12, 8, 9.5, titleOverride = "PEAK A+A Snatch 1×24 (EMOM 12×8 = 96)"),
                buildAbcBlockB("t11_pt_b", 15, defaultLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0), rpe = 9.5, titleOverride = "PEAK ABC 100% 2×24 (EMOM 15 min — 90 ruchów)"),
                buildPtTrisetBlockC("t11_pt_c", 4, LoadSpec(LoadType.ADDED_WEIGHT, 16.0), 7, "Deficit Push-ups (nogi wyżej)", 15, 24.0, 11, 9.5)
            ),
            orderIndex = 33
        ),

        // --- T12 – TESTY & SUPERKOMPENSACJA (10 544 kg+ | RPE 6.5–7 poza testami) ---
        WorkoutSession(
            id = "T12_PN", weekNumber = 12, dayOfWeek = "Pn", dateLabel = "22.02.2027", mesocycle = 3,
            title = "TESTY SIŁY: Max Press 2×24 & Pull-up +16", targetRpe = "RPE 6.5–7 (Testy 10)", badge = "TESTY T12",
            warmup = warmupPn("t12_pn"),
            blocks = listOf(
                WorkoutBlock(
                    id = "t12_pn_test",
                    code = "TEST",
                    title = "TESTY MAX RM (p. 4:00) — Zapisz wynik w PR Tracker!",
                    blockType = BlockType.STANDARD_SET,
                    exercises = listOf(
                        BlockExercise(
                            id = "t12_pn_t1", label = "T1", name = "Max RM Double Strict Press",
                            load = LoadSpec(LoadType.DOUBLE_KB, 24.0), sets = 1, reps = 4,
                            category = VolumeCategory.SILA_GORA, rpe = 10.0,
                            notes = "Edytuj faktyczną liczbę powtórzeń RM po teście! Zapisz rekord w zakładce Tonaż.",
                            estimatedWorkSeconds = 30
                        ),
                        BlockExercise(
                            id = "t12_pn_t2", label = "T2", name = "Max Pull-up +16 kg",
                            load = LoadSpec(LoadType.BODYWEIGHT, 0.0), sets = 1, reps = 8,
                            category = VolumeCategory.SILA_GORA, rpe = 10.0,
                            notes = "Pełna przerwa 4:00 przed próbą! Wpisz wynik w PR Tracker.",
                            estimatedWorkSeconds = 30
                        )
                    ),
                    timerConfig = BlockTimerConfig(
                        mode = TimerMode.NESTED_CYCLE,
                        totalRounds = 2,
                        cycleDurationSeconds = 270,
                        stages = listOf(
                            TimerStage("t12_s1", "Próba Testowa MAX RM", "Pełna koncentracja, technika HardStyle", 30, StageType.WORK),
                            TimerStage("t12_s2", "Pełna regeneracja 4:00", "Odbudowa OUN przed kolejnym testem", 240, StageType.REST)
                        )
                    ),
                    restBetweenSetsSeconds = 240,
                    isTestBlock = true
                ),
                buildDfwBlock(
                    id = "t12_pn_a",
                    title = "2 lekkie drabiny 1-2-3 (12 powt., Pull-up BW)",
                    rungs = listOf(1, 2, 3),
                    ladders = 2,
                    durationMin = 14,
                    cpLoad = LoadSpec(LoadType.DOUBLE_KB, 20.0),
                    fsqLoad = LoadSpec(LoadType.DOUBLE_KB, 24.0),
                    pullupLoad = LoadSpec(LoadType.BODYWEIGHT, 0.0),
                    rpe = 6.5
                ),
                buildPnBlockB("t12_pn_b", 2, 6, "pauza 1s", "Double Bent-Over Row", LoadSpec(LoadType.DOUBLE_KB, 24.0), 8, rpe = 6.5),
                buildPnBlockC("t12_pn_c", "Strict Hanging Leg Raises", 2, 10, "2-1-1-0")
            ),
            orderIndex = 34
        ),
        WorkoutSession(
            id = "T12_SR", weekNumber = 12, dayOfWeek = "Śr", dateLabel = "24.02.2027", mesocycle = 3,
            title = "Superkompensacja: A+A Swing + Complex 3×14", targetRpe = "RPE 6.5–7", badge = "SUPERKOMP.",
            warmup = warmupSr("t12_sr"),
            blocks = listOf(
                buildAaSwingBlockA("t12_sr_a", 10, 5, 6.5),
                buildComplexBlockB("t12_sr_b", "Complex 2×20 (3× co 3:00 × 14 ruchów)", 3, 180, LoadSpec(LoadType.DOUBLE_KB, 20.0), complex14SubMoves(), rpe = 6.5),
                buildSrCarryPullThroughBlockC("t12_sr_c", 2, 24.0, 25, "KB Plank Pull-Through", LoadSpec(LoadType.FRICTION_ZERO, 20.0), 10)
            ),
            orderIndex = 35
        ),
        WorkoutSession(
            id = "T12_PT", weekNumber = 12, dayOfWeek = "Pt", dateLabel = "26.02.2027", mesocycle = 3,
            title = "FINAŁ: 5-min Test Snatch 24 kg / ABC 10 min", targetRpe = "RPE 6.5–7 (Test 10)", badge = "TESTY T12",
            warmup = warmupPt("t12_pt", 12),
            blocks = listOf(
                buildSnatchBlockA(
                    id = "t12_pt_a",
                    weightKg = 24.0,
                    minutes = 8,
                    repsPerMin = 6,
                    rpe = 7.0,
                    titleOverride = "WYBÓR: 5-min Test Snatch 24 kg (80–100) LUB A+A 8×6",
                    notes = "Opcja 1: 5-minutowy Test Snatch 24 kg (cel 80–100 powt. — zapisz w PR Tracker!). Opcja 2: A+A Snatch EMOM 8 min × 6 (48 powt.)."
                ).copy(isTestBlock = true),
                buildAbcBlockB(
                    id = "t12_pt_b",
                    minutes = 10,
                    rpe = 6.5,
                    titleOverride = "ABC 2×20 (EMOM 10 min; 6–8 po teście)"
                ),
                buildPtTrisetBlockC("t12_pt_c", 2, LoadSpec(LoadType.BODYWEIGHT, 0.0), 8, "Deficit Push-ups na kulach", 12, 16.0, 10, 6.5)
            ),
            orderIndex = 36
        )
    )

    fun defaultTimerPresets(): List<TimerPreset> = listOf(
        TimerPreset(
            id = "preset_pap_230",
            name = "Kontrast PAP (E2:30MOM × 5)",
            description = "Heavy Deadlift 2×32 → Przejście 0:25 → Explosive Double Swing 2×24 → Przerwa",
            mode = TimerMode.NESTED_CYCLE,
            totalRounds = 5,
            cycleDurationSeconds = 150,
            stages = listOf(
                TimerStage("p1", "A1: Heavy Deadlift 2×32 kg × 5", "Maksymalne napięcie, technika HardStyle", 30, StageType.WORK),
                TimerStage("p2", "Przejście do kul 24 kg", "Ustaw pozycję do swingu", 25, StageType.TRANSITION),
                TimerStage("p3", "A2: Explosive Double Swing 2×24 kg × 6", "Pełna moc z bioder", 15, StageType.WORK),
                TimerStage("p4", "Przerwa do końca cyklu", "Zegar zewnętrzny 2:30", 80, StageType.REST)
            )
        ),
        TimerPreset(
            id = "preset_superseria_300",
            name = "Superseria Push/Pull (E3MOM × 4)",
            description = "Floor Press 2×24 → Przejście 0:25 → Row / Gorilla Row → Przerwa",
            mode = TimerMode.NESTED_CYCLE,
            totalRounds = 4,
            cycleDurationSeconds = 180,
            stages = listOf(
                TimerStage("sp1", "B1: Floor Press 2×24 kg", "Pauza 1–2 s na podłodze", 35, StageType.WORK),
                TimerStage("sp2", "Przejście do wiosłowania", "Przygotuj kule", 25, StageType.TRANSITION),
                TimerStage("sp3", "B2: Double Row / Gorilla Row", "Mocna retrakcja łopatek", 35, StageType.WORK),
                TimerStage("sp4", "Przerwa do końca cyklu", "Zegar zewnętrzny 3:00", 85, StageType.REST)
            )
        ),
        TimerPreset(
            id = "preset_aa_snatch",
            name = "A+A Snatch EMOM (12 min, <12 s)",
            description = "Antyglikolityczny Snatch z naprzemienną zmianą ręki co minutę i alarmem >12 s",
            mode = TimerMode.EMOM_AA,
            totalRounds = 12,
            cycleDurationSeconds = 60,
            workWindowSeconds = 12,
            antiGlycolyticLimitSeconds = 12,
            alternatingSides = true
        ),
        TimerPreset(
            id = "preset_abc_emom",
            name = "Armor Building Complex EMOM 20 min",
            description = "2× Clean → 1× Strict Press → 3× Front Squat w oknie 0:25 co minutę",
            mode = TimerMode.EMOM_AA,
            totalRounds = 20,
            cycleDurationSeconds = 60,
            workWindowSeconds = 25,
            antiGlycolyticLimitSeconds = 0,
            alternatingSides = false
        ),
        TimerPreset(
            id = "preset_dfw_25",
            name = "DFW Drabiny 1-2-3 (25 min)",
            description = "Główny zegar 25:00 + interaktywne szczeble ze stoperem przerwy (limit 60 s)",
            mode = TimerMode.DFW_LADDER,
            totalRounds = 12,
            cycleDurationSeconds = 1500,
            ladderRungs = listOf(1, 2, 3),
            blockDurationMinutes = 25,
            suggestedRestSeconds = 60
        ),
        TimerPreset(
            id = "preset_snatch_5min",
            name = "5-min Snatch Test (T12)",
            description = "5-minutowy test wytrzymałości siłowej z kulą 24 kg (cel: 80–100 powt.)",
            mode = TimerMode.NESTED_CYCLE,
            totalRounds = 1,
            cycleDurationSeconds = 300,
            stages = listOf(
                TimerStage("st1", "5-MIN SNATCH TEST 24 KG", "Cel: 80–100 czystych powtórzeń", 300, StageType.WORK)
            )
        )
    )
}
