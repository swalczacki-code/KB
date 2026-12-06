package com.example.engine

import com.example.model.*
import kotlin.math.min

/**
 * Deterministic HardStyle Kettlebell Tonnage Engine.
 * Strictly implements:
 * - External load only (BW = 0 kg tonnage, tracked as calisthenics reps)
 * - 1xKB = weight * totalReps (including alternating unilateral e.g. Renegade/Gorilla rows = 2*repsPerSide * singleBellKg)
 * - 2xKB = (2 * weight) * totalReps
 * - DFW C&P = 1 * doubleBellKg per rep
 * - ABC = 6 moves * doubleBellKg per round
 * - Athletic Complex = sum(subMovements.reps) * doubleBellKg per set, with full hybrid tier support
 * - Plank Pull-Through & Mobility = 0 kg (FRICTION_ZERO)
 * - Carries = 0 kg lifted tonnage, tracked separately in meters and kg*meters
 */
object TonnageCalculator {

    fun calculateSession(session: WorkoutSession): TonnageBreakdown {
        var plannedTonnage = 0.0
        var actualTonnage = 0.0
        var plannedBw = 0
        var actualBw = 0
        var plannedCarryM = 0
        var actualCarryM = 0
        var plannedCarryKgM = 0.0
        var actualCarryKgM = 0.0
        val plannedCat = mutableMapOf<VolumeCategory, Double>()
        val actualCat = mutableMapOf<VolumeCategory, Double>()

        session.blocks.forEach { block ->
            val b = calculateBlock(block, session.isCompleted)
            plannedTonnage += b.plannedTonnageKg
            actualTonnage += b.actualTonnageKg
            plannedBw += b.plannedBwReps
            actualBw += b.actualBwReps
            plannedCarryM += b.plannedCarryMeters
            actualCarryM += b.actualCarryMeters
            plannedCarryKgM += b.plannedCarryLoadMeters
            actualCarryKgM += b.actualCarryLoadMeters
            b.plannedByCategory.forEach { (cat, value) ->
                plannedCat[cat] = (plannedCat[cat] ?: 0.0) + value
            }
            b.actualByCategory.forEach { (cat, value) ->
                actualCat[cat] = (actualCat[cat] ?: 0.0) + value
            }
        }

        return TonnageBreakdown(
            plannedTonnageKg = plannedTonnage,
            actualTonnageKg = actualTonnage,
            plannedBwReps = plannedBw,
            actualBwReps = actualBw,
            plannedCarryMeters = plannedCarryM,
            actualCarryMeters = actualCarryM,
            plannedCarryLoadMeters = plannedCarryKgM,
            actualCarryLoadMeters = actualCarryKgM,
            plannedByCategory = plannedCat,
            actualByCategory = actualCat
        )
    }

    fun calculateBlock(block: WorkoutBlock, forceFullActual: Boolean = false): TonnageBreakdown {
        return when (block.blockType) {
            BlockType.LADDER_DENSITY -> calculateLadderBlock(block, forceFullActual)
            BlockType.CHAIN_COMPLEX -> calculateChainComplexBlock(block, forceFullActual)
            BlockType.STANDARD_SET, BlockType.SUPERSET_CIRCUIT_PAP -> calculateStandardOrCircuitBlock(block, forceFullActual)
        }
    }

    private fun calculateLadderBlock(block: WorkoutBlock, forceFullActual: Boolean): TonnageBreakdown {
        val ladder = block.ladderConfig ?: return calculateStandardOrCircuitBlock(block, forceFullActual)
        var plannedKg = 0.0
        var actualKg = 0.0
        var plannedBw = 0
        var actualBw = 0
        val plannedCat = mutableMapOf<VolumeCategory, Double>()
        val actualCat = mutableMapOf<VolumeCategory, Double>()

        val completedSet = ladder.completedRungKeys.toSet()

        block.exercises.forEach { ex ->
            var exPlannedKg = 0.0
            var exActualKg = 0.0
            var exPlannedBw = 0
            var exActualBw = 0

            // Build per-ladder LoadSpec array (supports hybrid ladders e.g. T9: 2 ladders 2x24 + 2 ladders 2x20)
            val ladderLoads: List<LoadSpec> = if (ex.hybridTiers.isNotEmpty()) {
                buildList {
                    ex.hybridTiers.forEach { tier ->
                        repeat(tier.setsOrLadders) { add(tier.load) }
                    }
                    while (size < ladder.laddersCount) add(ex.load)
                }
            } else {
                List(ladder.laddersCount) { ex.load }
            }

            for (lIdx in 0 until ladder.laddersCount) {
                val tierLoad = ladderLoads.getOrElse(lIdx) { ex.load }
                for (rIdx in ladder.rungs.indices) {
                    val reps = ladder.rungs[rIdx]
                    val key = "${lIdx}_${rIdx}"
                    val isDone = forceFullActual || completedSet.contains(key)
                    if (tierLoad.type == LoadType.BODYWEIGHT) {
                        exPlannedBw += reps
                        if (isDone) exActualBw += reps
                    } else {
                        val kg = reps * tierLoad.effectivePerRepKg
                        exPlannedKg += kg
                        if (isDone) exActualKg += kg
                    }
                }
            }

            plannedKg += exPlannedKg
            actualKg += exActualKg
            plannedBw += exPlannedBw
            actualBw += exActualBw
            if (exPlannedKg > 0.0) {
                plannedCat[ex.category] = (plannedCat[ex.category] ?: 0.0) + exPlannedKg
            }
            if (exActualKg > 0.0) {
                actualCat[ex.category] = (actualCat[ex.category] ?: 0.0) + exActualKg
            }
        }

        return TonnageBreakdown(
            plannedTonnageKg = plannedKg,
            actualTonnageKg = actualKg,
            plannedBwReps = plannedBw,
            actualBwReps = actualBw,
            plannedByCategory = plannedCat,
            actualByCategory = actualCat
        )
    }

    private fun calculateChainComplexBlock(block: WorkoutBlock, forceFullActual: Boolean): TonnageBreakdown {
        var plannedKg = 0.0
        var actualKg = 0.0
        val plannedCat = mutableMapOf<VolumeCategory, Double>()
        val actualCat = mutableMapOf<VolumeCategory, Double>()

        block.exercises.forEach { ex ->
            val defaultMovesPerSet = if (ex.subMovements.isNotEmpty()) {
                ex.subMovements.sumOf { it.reps }
            } else {
                ex.reps
            }

            // Expand each set into (movesInSet, loadSpec)
            val setSpecs: List<Pair<Int, LoadSpec>> = if (ex.hybridTiers.isNotEmpty()) {
                buildList {
                    ex.hybridTiers.forEach { tier ->
                        val moves = tier.totalMovesPerSet(defaultMovesPerSet)
                        repeat(tier.setsOrLadders) { add(moves to tier.load) }
                    }
                }
            } else {
                List(ex.sets) { defaultMovesPerSet to ex.load }
            }

            val completedSets = if (forceFullActual) setSpecs.size else min(block.completedSetsCount, setSpecs.size)
            var exPlanned = 0.0
            var exActual = 0.0

            setSpecs.forEachIndexed { idx, (moves, load) ->
                val kg = moves * load.effectivePerRepKg
                exPlanned += kg
                if (idx < completedSets) {
                    exActual += kg
                }
            }

            plannedKg += exPlanned
            actualKg += exActual
            if (exPlanned > 0.0) {
                plannedCat[ex.category] = (plannedCat[ex.category] ?: 0.0) + exPlanned
            }
            if (exActual > 0.0) {
                actualCat[ex.category] = (actualCat[ex.category] ?: 0.0) + exActual
            }
        }

        return TonnageBreakdown(
            plannedTonnageKg = plannedKg,
            actualTonnageKg = actualKg,
            plannedByCategory = plannedCat,
            actualByCategory = actualCat
        )
    }

    private fun calculateStandardOrCircuitBlock(block: WorkoutBlock, forceFullActual: Boolean): TonnageBreakdown {
        var plannedKg = 0.0
        var actualKg = 0.0
        var plannedBw = 0
        var actualBw = 0
        var plannedCarryM = 0
        var actualCarryM = 0
        var plannedCarryKgM = 0.0
        var actualCarryKgM = 0.0
        val plannedCat = mutableMapOf<VolumeCategory, Double>()
        val actualCat = mutableMapOf<VolumeCategory, Double>()

        block.exercises.forEach { ex ->
            val totalSets = ex.sets.coerceAtLeast(0)
            val completedSets = if (forceFullActual) totalSets else min(block.completedSetsCount, totalSets)
            val sideMultiplier = if (ex.isPerSide) 2 else 1

            when (ex.load.type) {
                LoadType.CARRY -> {
                    val metersPerSet = ex.distanceMeters * sideMultiplier
                    val pM = metersPerSet * totalSets
                    val aM = metersPerSet * completedSets
                    plannedCarryM += pM
                    actualCarryM += aM
                    plannedCarryKgM += pM * ex.load.weightKg
                    actualCarryKgM += aM * ex.load.weightKg
                }
                LoadType.BODYWEIGHT -> {
                    val repsPerSet = ex.reps * sideMultiplier
                    plannedBw += repsPerSet * totalSets
                    actualBw += repsPerSet * completedSets
                }
                LoadType.FRICTION_ZERO -> {
                    // 0 kg lifted tonnage per HardStyle rule (e.g. Plank Pull-Through, Dead Bug)
                }
                LoadType.SINGLE_KB, LoadType.DOUBLE_KB, LoadType.ADDED_WEIGHT -> {
                    val repsPerSet = ex.reps * sideMultiplier
                    val kgPerSet = repsPerSet * ex.load.effectivePerRepKg
                    val exPlanned = kgPerSet * totalSets
                    val exActual = kgPerSet * completedSets
                    plannedKg += exPlanned
                    actualKg += exActual
                    if (exPlanned > 0.0) {
                        plannedCat[ex.category] = (plannedCat[ex.category] ?: 0.0) + exPlanned
                    }
                    if (exActual > 0.0) {
                        actualCat[ex.category] = (actualCat[ex.category] ?: 0.0) + exActual
                    }
                }
            }
        }

        return TonnageBreakdown(
            plannedTonnageKg = plannedKg,
            actualTonnageKg = actualKg,
            plannedBwReps = plannedBw,
            actualBwReps = actualBw,
            plannedCarryMeters = plannedCarryM,
            actualCarryMeters = actualCarryM,
            plannedCarryLoadMeters = plannedCarryKgM,
            actualCarryLoadMeters = actualCarryKgM,
            plannedByCategory = plannedCat,
            actualByCategory = actualCat
        )
    }

    fun formatKg(kg: Double): String {
        val rounded = kg.toLong()
        return "%,d".format(rounded).replace(',', ' ') + " kg"
    }

    fun formatNumber(num: Long): String {
        return "%,d".format(num).replace(',', ' ')
    }
}
