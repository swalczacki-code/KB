package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import java.util.UUID

fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}

fun stageColor(type: StageType): Color = when (type) {
    StageType.WORK -> WorkAmber
    StageType.TRANSITION -> TransitionCrimson
    StageType.REST -> RestTeal
}

fun stageContainerColor(type: StageType): Color = when (type) {
    StageType.WORK -> WorkAmberContainer
    StageType.TRANSITION -> TransitionCrimsonContainer
    StageType.REST -> RestTealContainer
}

@Composable
fun GymCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GraphiteBorder,
    backgroundColor: Color = GraphiteCard,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    accentColor: Color,
    containerColor: Color = accentColor.copy(alpha = 0.16f),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BigGymButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = WorkAmber,
    contentColor: Color = TextOnAccent,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 56.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = GraphiteElevated,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GraphiteElevated)
            .border(1.dp, GraphiteBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(
                onClick = onDecrement,
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = GraphiteCard,
                    contentColor = TextPrimary
                )
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Zmniejsz $label")
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                color = WorkAmberBright,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            FilledTonalIconButton(
                onClick = onIncrement,
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = GraphiteCard,
                    contentColor = WorkAmber
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = "Zwiększ $label")
            }
        }
    }
}

private data class QuickLoadOption(val label: String, val spec: LoadSpec)

private val QUICK_LOAD_OPTIONS = listOf(
    QuickLoadOption("BW", LoadSpec(LoadType.BODYWEIGHT, 0.0)),
    QuickLoadOption("1×16", LoadSpec(LoadType.SINGLE_KB, 16.0)),
    QuickLoadOption("2×16", LoadSpec(LoadType.DOUBLE_KB, 16.0)),
    QuickLoadOption("1×20", LoadSpec(LoadType.SINGLE_KB, 20.0)),
    QuickLoadOption("2×20", LoadSpec(LoadType.DOUBLE_KB, 20.0)),
    QuickLoadOption("1×24", LoadSpec(LoadType.SINGLE_KB, 24.0)),
    QuickLoadOption("2×24", LoadSpec(LoadType.DOUBLE_KB, 24.0)),
    QuickLoadOption("1×32", LoadSpec(LoadType.SINGLE_KB, 32.0)),
    QuickLoadOption("2×32", LoadSpec(LoadType.DOUBLE_KB, 32.0)),
    QuickLoadOption("+16 kg", LoadSpec(LoadType.ADDED_WEIGHT, 16.0))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseQuickEditSheet(
    exercise: BlockExercise,
    isChainComplex: Boolean,
    onDismiss: () -> Unit,
    onSave: (BlockExercise) -> Unit
) {
    var selectedLoad by remember(exercise) { mutableStateOf(exercise.load) }
    var customWeightText by remember(exercise) {
        mutableStateOf(
            if (exercise.load.weightKg % 1.0 == 0.0) exercise.load.weightKg.toInt().toString()
            else exercise.load.weightKg.toString()
        )
    }
    var sets by remember(exercise) { mutableIntStateOf(exercise.sets) }
    var reps by remember(exercise) { mutableIntStateOf(exercise.reps) }
    var distanceMeters by remember(exercise) { mutableIntStateOf(exercise.distanceMeters) }
    var tempo by remember(exercise) { mutableStateOf(exercise.tempo) }
    var rpe by remember(exercise) { mutableDoubleStateOf(exercise.rpe) }
    var notes by remember(exercise) { mutableStateOf(exercise.notes) }
    var subMovements by remember(exercise) { mutableStateOf(exercise.subMovements) }
    var newSubMoveName by remember { mutableStateOf("") }
    var clearHybrids by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = GraphiteCard,
        contentColor = TextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GraphiteBorderBright) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SZYBKA MODYFIKACJA",
                        style = MaterialTheme.typography.labelSmall,
                        color = WorkAmber
                    )
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Zamknij", tint = TextSecondary)
                }
            }

            // Quick weight pills
            Text(
                text = "Szybki wybór obciążenia (${selectedLoad.formatLabel()})",
                style = MaterialTheme.typography.titleSmall,
                color = TextSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QUICK_LOAD_OPTIONS.forEach { opt ->
                    val active = selectedLoad.type == opt.spec.type && selectedLoad.weightKg == opt.spec.weightKg
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedLoad = opt.spec
                            customWeightText = opt.spec.weightKg.toInt().toString()
                            clearHybrids = true
                        },
                        label = {
                            Text(
                                opt.label,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WorkAmber,
                            selectedLabelColor = TextOnAccent,
                            containerColor = GraphiteElevated,
                            labelColor = TextPrimary
                        ),
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }
            }

            // Custom weight input & load type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customWeightText,
                    onValueChange = { raw ->
                        customWeightText = raw
                        val parsed = raw.replace(',', '.').toDoubleOrNull()
                        if (parsed != null && parsed >= 0.0) {
                            val nextType = if (parsed == 0.0 && selectedLoad.type != LoadType.FRICTION_ZERO) {
                                LoadType.BODYWEIGHT
                            } else if (selectedLoad.type == LoadType.BODYWEIGHT && parsed > 0.0) {
                                LoadType.SINGLE_KB
                            } else selectedLoad.type
                            selectedLoad = selectedLoad.copy(type = nextType, weightKg = parsed)
                            clearHybrids = true
                        }
                    },
                    label = { Text("Własny ciężar (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedLoad.type == LoadType.DOUBLE_KB,
                    onClick = {
                        val w = customWeightText.toDoubleOrNull() ?: selectedLoad.weightKg
                        selectedLoad = LoadSpec(LoadType.DOUBLE_KB, if (w > 0) w else 20.0)
                        clearHybrids = true
                    },
                    label = { Text("2×KB") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = selectedLoad.type == LoadType.SINGLE_KB,
                    onClick = {
                        val w = customWeightText.toDoubleOrNull() ?: selectedLoad.weightKg
                        selectedLoad = LoadSpec(LoadType.SINGLE_KB, if (w > 0) w else 20.0)
                        clearHybrids = true
                    },
                    label = { Text("1×KB") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }

            // Sets & Reps / Distance
            StepperRow(
                label = "Liczba serii / rund",
                valueText = "$sets",
                onDecrement = { if (sets > 1) sets-- },
                onIncrement = { sets++ }
            )

            if (selectedLoad.type == LoadType.CARRY) {
                StepperRow(
                    label = if (exercise.isPerSide) "Dystans na stronę (m)" else "Dystans (m)",
                    valueText = "$distanceMeters m",
                    onDecrement = { if (distanceMeters >= 5) distanceMeters -= 5 },
                    onIncrement = { distanceMeters += 5 }
                )
            } else if (!isChainComplex) {
                StepperRow(
                    label = if (exercise.isPerSide) "Powtórzenia / stronę" else "Powtórzenia",
                    valueText = "$reps",
                    onDecrement = { if (reps > 1) reps-- },
                    onIncrement = { reps++ }
                )
            }

            // Chain/Complex sub-movement editor
            if (isChainComplex || subMovements.isNotEmpty()) {
                HorizontalDivider(color = GraphiteBorder)
                Text(
                    text = "Podruchy w łańcuchu (łącznie: ${subMovements.sumOf { it.reps }} ruchów/serię)",
                    style = MaterialTheme.typography.titleSmall,
                    color = WorkAmberBright
                )
                subMovements.forEachIndexed { idx, sm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(GraphiteElevated)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sm.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text("${sm.reps} powt.", style = MaterialTheme.typography.labelSmall, color = WorkAmber)
                        }
                        IconButton(
                            onClick = {
                                if (sm.reps > 1) {
                                    subMovements = subMovements.toMutableList().apply {
                                        this[idx] = sm.copy(reps = sm.reps - 1)
                                    }
                                    clearHybrids = true
                                }
                            },
                            modifier = Modifier.size(40.dp)
                        ) { Icon(Icons.Default.Remove, contentDescription = "Mniej powtórzeń", tint = TextSecondary) }
                        IconButton(
                            onClick = {
                                subMovements = subMovements.toMutableList().apply {
                                    this[idx] = sm.copy(reps = sm.reps + 1)
                                }
                                clearHybrids = true
                            },
                            modifier = Modifier.size(40.dp)
                        ) { Icon(Icons.Default.Add, contentDescription = "Więcej powtórzeń", tint = WorkAmber) }
                        if (idx > 0) {
                            IconButton(
                                onClick = {
                                    val list = subMovements.toMutableList()
                                    val moved = list.removeAt(idx)
                                    list.add(idx - 1, moved)
                                    subMovements = list
                                },
                                modifier = Modifier.size(36.dp)
                            ) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Przesuń w górę", tint = TextSecondary) }
                        }
                        if (idx < subMovements.lastIndex) {
                            IconButton(
                                onClick = {
                                    val list = subMovements.toMutableList()
                                    val moved = list.removeAt(idx)
                                    list.add(idx + 1, moved)
                                    subMovements = list
                                },
                                modifier = Modifier.size(36.dp)
                            ) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Przesuń w dół", tint = TextSecondary) }
                        }
                        if (subMovements.size > 1) {
                            IconButton(
                                onClick = {
                                    subMovements = subMovements.filterIndexed { i, _ -> i != idx }
                                    clearHybrids = true
                                },
                                modifier = Modifier.size(36.dp)
                            ) { Icon(Icons.Default.Delete, contentDescription = "Usuń podruch", tint = TransitionCrimson) }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newSubMoveName,
                        onValueChange = { newSubMoveName = it },
                        label = { Text("Dodaj podruch (np. Thruster)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newSubMoveName.isNotBlank()) {
                                subMovements = subMovements + SubMovement(
                                    id = UUID.randomUUID().toString(),
                                    name = newSubMoveName.trim(),
                                    reps = 3
                                )
                                newSubMoveName = ""
                                clearHybrids = true
                            }
                        },
                        modifier = Modifier.height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WorkAmber, contentColor = TextOnAccent)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Dodaj podruch")
                    }
                }
            }

            // RPE & Tempo
            StepperRow(
                label = "Docelowe / faktyczne RPE",
                valueText = "%.1f".format(rpe),
                onDecrement = { if (rpe > 5.0) rpe -= 0.5 },
                onIncrement = { if (rpe < 10.0) rpe += 0.5 }
            )

            OutlinedTextField(
                value = tempo,
                onValueChange = { tempo = it },
                label = { Text("Tempo (np. 3-1-X-0, pauza 2s)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notatka do ćwiczenia") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            BigGymButton(
                text = "ZAPISZ ZMIANY I PRZELICZ TONAŻ",
                onClick = {
                    val effectiveReps = if (subMovements.isNotEmpty()) subMovements.sumOf { it.reps } else reps
                    onSave(
                        exercise.copy(
                            load = selectedLoad,
                            sets = sets,
                            reps = effectiveReps,
                            distanceMeters = distanceMeters,
                            tempo = tempo.trim(),
                            rpe = rpe,
                            notes = notes.trim(),
                            subMovements = subMovements,
                            hybridTiers = if (clearHybrids) emptyList() else exercise.hybridTiers
                        )
                    )
                },
                modifier = Modifier.testTag("save_exercise_edit_button")
            )
        }
    }
}
