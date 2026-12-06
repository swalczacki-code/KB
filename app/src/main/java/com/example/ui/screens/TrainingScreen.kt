package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.TonnageCalculator
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.HardStyleViewModel
import java.util.UUID

@Composable
fun TrainingScreen(
    viewModel: HardStyleViewModel,
    session: WorkoutSession?,
    allSessions: List<WorkoutSession>,
    onOpenBackup: () -> Unit
) {
    if (session == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = WorkAmber)
        }
        return
    }

    val breakdown = remember(session) { TonnageCalculator.calculateSession(session) }
    var warmupExpanded by remember(session.id) { mutableStateOf(false) }
    var showSessionPicker by remember { mutableStateOf(false) }
    var showAddBlockDialog by remember { mutableStateOf(false) }
    var editingTarget by remember { mutableStateOf<Pair<WorkoutBlock, BlockExercise>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. HERO SESSION HEADER CARD
        item(key = "hero_header") {
            SessionHeroCard(
                session = session,
                breakdown = breakdown,
                onSwitchSession = { showSessionPicker = true },
                onCloneSession = { viewModel.cloneSession(session.id) },
                onOpenBackup = onOpenBackup
            )
        }

        // 2. WARMUP JOINT-BY-JOINT CARD
        item(key = "warmup_card") {
            val doneCount = session.warmup.count { it.completed }
            GymCard(borderColor = if (doneCount == session.warmup.size && session.warmup.isNotEmpty()) RestTeal else GraphiteBorder) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { warmupExpanded = !warmupExpanded },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            contentDescription = "Rozgrzewka",
                            tint = WorkAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ROZGRZEWKA JOINT-BY-JOINT (${session.dayOfWeek})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Ukończono $doneCount / ${session.warmup.size} elementów",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(
                        if (warmupExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Rozwiń rozgrzewkę",
                        tint = TextSecondary
                    )
                }

                AnimatedVisibility(visible = warmupExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        session.warmup.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GraphiteElevated)
                                    .clickable { viewModel.toggleWarmupItem(session.id, item.id) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.completed,
                                    onCheckedChange = { viewModel.toggleWarmupItem(session.id, item.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = RestTeal,
                                        checkmarkColor = TextOnAccent,
                                        uncheckedColor = TextMuted
                                    )
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (item.completed) TextMuted else TextPrimary
                                    )
                                    Text(
                                        text = item.prescription,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. WORKOUT BLOCKS (A, B, C...)
        items(session.blocks, key = { it.id }) { block ->
            WorkoutBlockCard(
                sessionId = session.id,
                block = block,
                isSessionCompleted = session.isCompleted,
                onLaunchTimer = { viewModel.loadBlockIntoTimer(session.id, block) },
                onEditExercise = { ex -> editingTarget = block to ex },
                onToggleRung = { lIdx, rIdx -> viewModel.toggleLadderRung(session.id, block.id, lIdx, rIdx) },
                onChangeCompletedSets = { count -> viewModel.setBlockCompletedSets(session.id, block.id, count) },
                onDeleteBlock = if (session.blocks.size > 1) {
                    { viewModel.removeBlockFromSession(session.id, block.id) }
                } else null
            )
        }

        // 4. DECOMPRESSION 3 MIN CARD
        item(key = "decompression_card") {
            GymCard(borderColor = if (session.decompressionCompleted) RestTeal else GraphiteBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.toggleDecompression(session.id) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = session.decompressionCompleted,
                            onCheckedChange = { viewModel.toggleDecompression(session.id) },
                            colors = CheckboxDefaults.colors(checkedColor = RestTeal, checkmarkColor = TextOnAccent)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "DEKOMPRESJA 3 MIN",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = RestTeal
                            )
                            Text(
                                text = session.decompressionNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.loadQuickCountdown(
                                title = "Dekompresja 3 min",
                                subtitle = session.decompressionNote,
                                durationSeconds = 180
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RestTeal)
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = "Timer dekompresji", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("3:00", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 5. LIVE ADD BLOCK + COMPLETE SESSION ACTIONS
        item(key = "session_footer_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showAddBlockDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("add_block_live_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkAmberBright)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("DODAJ NOWY BLOK DO TEJ SESJI", fontWeight = FontWeight.Bold)
                }

                BigGymButton(
                    text = if (session.isCompleted) "SESJA UKOŃCZONA (COFNIJ)" else "ZAKOŃCZ I ZAPISZ SESJĘ",
                    onClick = { viewModel.toggleSessionCompleted(session.id) },
                    containerColor = if (session.isCompleted) RestTeal else WorkAmber,
                    contentColor = TextOnAccent,
                    modifier = Modifier.testTag("complete_session_button"),
                    icon = {
                        Icon(
                            if (session.isCompleted) Icons.Default.CheckCircle else Icons.Default.DoneAll,
                            contentDescription = null
                        )
                    }
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    // Quick Edit Exercise BottomSheet
    editingTarget?.let { (block, exercise) ->
        ExerciseQuickEditSheet(
            exercise = exercise,
            isChainComplex = block.blockType == BlockType.CHAIN_COMPLEX,
            onDismiss = { editingTarget = null },
            onSave = { updated ->
                viewModel.updateBlockExercise(session.id, block.id, updated)
                editingTarget = null
            }
        )
    }

    // Session Switcher Dialog
    if (showSessionPicker) {
        AlertDialog(
            onDismissRequest = { showSessionPicker = false },
            containerColor = GraphiteCard,
            title = { Text("Wybierz sesję treningową", color = TextPrimary) },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(allSessions, key = { it.id }) { s ->
                        val active = s.id == session.id
                        val t = TonnageCalculator.calculateSession(s)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) WorkAmberContainer else GraphiteElevated)
                                .border(1.dp, if (active) WorkAmber else GraphiteBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.openSession(s.id, switchToTrainingTab = false)
                                    showSessionPicker = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (s.isCustom) "WŁASNY • ${s.dateLabel}" else "T${s.weekNumber} • ${s.dayOfWeek} (${s.dateLabel})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) WorkAmberBright else WorkAmber
                                )
                                Text(
                                    text = s.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = TonnageCalculator.formatKg(t.plannedTonnageKg),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                if (s.isCompleted) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Ukończono", tint = RestTeal, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSessionPicker = false }) {
                    Text("Zamknij", color = WorkAmber)
                }
            }
        )
    }

    // Quick Add Block to Active Session Dialog
    if (showAddBlockDialog) {
        QuickAddBlockDialog(
            nextCode = ('A' + session.blocks.size).toString(),
            onDismiss = { showAddBlockDialog = false },
            onAdd = { newBlock ->
                viewModel.addBlockToSession(session.id, newBlock)
                showAddBlockDialog = false
            }
        )
    }
}

@Composable
private fun SessionHeroCard(
    session: WorkoutSession,
    breakdown: TonnageBreakdown,
    onSwitchSession: () -> Unit,
    onCloneSession: () -> Unit,
    onOpenBackup: () -> Unit
) {
    val progress = if (breakdown.plannedTonnageKg > 0) {
        (breakdown.actualTonnageKg / breakdown.plannedTonnageKg).toFloat().coerceIn(0f, 1f)
    } else if (session.isCompleted) 1f else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, if (session.isCompleted) RestTeal else GraphiteBorderBright, RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_kettlebell_1796513329267),
            contentDescription = "Kettlebell HardStyle strefa treningowa",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.78f),
                            ObsidianBg.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = if (session.isCustom) "WŁASNA" else "T${session.weekNumber} • ${session.dayOfWeek}",
                        accentColor = WorkAmber
                    )
                    if (session.badge.isNotBlank()) {
                        StatusPill(
                            text = session.badge,
                            accentColor = if (session.badge.contains("DELOAD")) DeloadMint else PeakGold
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onCloneSession,
                        modifier = Modifier.size(40.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = GraphiteElevated.copy(alpha = 0.9f),
                            contentColor = CalisthenicsBlue
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Klonuj sesję", modifier = Modifier.size(18.dp))
                    }
                    FilledTonalIconButton(
                        onClick = onOpenBackup,
                        modifier = Modifier.size(40.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = GraphiteElevated.copy(alpha = 0.9f),
                            contentColor = WorkAmber
                        )
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = "Backup JSON", modifier = Modifier.size(18.dp))
                    }
                    FilledTonalButton(
                        onClick = onSwitchSession,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("switch_session_button"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = GraphiteElevated.copy(alpha = 0.9f),
                            contentColor = TextPrimary
                        )
                    ) {
                        Text("Zmień", style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Zmień sesję", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Text(
                text = session.title,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!session.isCustom) {
                    StatusPill("MEZO ${session.mesocycle}", CalisthenicsBlue)
                }
                StatusPill(session.targetRpe, TextSecondary, GraphiteElevated)
                if (session.isCompleted) {
                    StatusPill("UKOŃCZONO", RestTeal)
                }
            }

            // Live Tonnage Progress Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GraphiteCard.copy(alpha = 0.88f))
                    .border(1.dp, GraphiteBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text("TONAŻ SESJI (NA ŻYWO)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = TonnageCalculator.formatKg(breakdown.actualTonnageKg),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                color = WorkAmber
                            )
                            Text(
                                text = " / ${TonnageCalculator.formatKg(breakdown.plannedTonnageKg)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                        color = if (progress >= 1f) RestTeal else WorkAmberBright
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (progress >= 1f) RestTeal else WorkAmber,
                    trackColor = GraphiteElevated
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (breakdown.plannedBwReps > 0) {
                        Text(
                            text = "Kalistenika BW: ${breakdown.actualBwReps}/${breakdown.plannedBwReps} powt.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CalisthenicsBlue
                        )
                    }
                    if (breakdown.plannedCarryMeters > 0) {
                        Text(
                            text = "Carries: ${breakdown.actualCarryMeters}/${breakdown.plannedCarryMeters} m (${breakdown.plannedCarryLoadMeters.toInt()} kg·m)",
                            style = MaterialTheme.typography.labelSmall,
                            color = RestTeal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutBlockCard(
    sessionId: String,
    block: WorkoutBlock,
    isSessionCompleted: Boolean,
    onLaunchTimer: () -> Unit,
    onEditExercise: (BlockExercise) -> Unit,
    onToggleRung: (Int, Int) -> Unit,
    onChangeCompletedSets: (Int) -> Unit,
    onDeleteBlock: (() -> Unit)?
) {
    val blockTonnage = remember(block, isSessionCompleted) {
        TonnageCalculator.calculateBlock(block, isSessionCompleted)
    }

    val accentColor = when {
        block.isTestBlock -> PeakGold
        block.blockType == BlockType.LADDER_DENSITY -> WorkAmber
        block.blockType == BlockType.CHAIN_COMPLEX -> CalisthenicsBlue
        else -> RestTeal
    }

    GymCard(
        borderColor = if (block.isTestBlock) PeakGold.copy(alpha = 0.6f) else GraphiteBorder
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.18f))
                        .border(1.dp, accentColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = block.code,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accentColor
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = block.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${block.blockType.displayPl} • ${TonnageCalculator.formatKg(blockTonnage.actualTonnageKg)} / ${TonnageCalculator.formatKg(blockTonnage.plannedTonnageKg)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            if (onDeleteBlock != null) {
                IconButton(onClick = onDeleteBlock, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Usuń blok", tint = TextMuted)
                }
            }
        }

        if (block.notes.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = block.notes,
                style = MaterialTheme.typography.bodySmall,
                color = WorkAmberBright
            )
        }

        Spacer(Modifier.height(12.dp))

        // Exercises list (tap any exercise to quick-edit load/reps/sub-movements!)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            block.exercises.forEach { ex ->
                ExerciseItemRow(
                    exercise = ex,
                    onClick = { onEditExercise(ex) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Structure-specific progress tracker
        if (block.blockType == BlockType.LADDER_DENSITY && block.ladderConfig != null) {
            LadderInteractiveTracker(
                ladder = block.ladderConfig,
                hybridTiers = block.exercises.firstOrNull()?.hybridTiers ?: emptyList(),
                onToggleRung = onToggleRung
            )
        } else {
            val targetRounds = block.exercises.maxOfOrNull { it.sets } ?: block.timerConfig.totalRounds
            StepperRow(
                label = "Ukończone serie / rundy",
                valueText = "${block.completedSetsCount} / $targetRounds",
                onDecrement = { onChangeCompletedSets((block.completedSetsCount - 1).coerceAtLeast(0)) },
                onIncrement = { onChangeCompletedSets(block.completedSetsCount + 1) }
            )
        }

        Spacer(Modifier.height(12.dp))

        // Launch Block Timer Button
        BigGymButton(
            text = "URUCHOM TIMER BLOKU (${block.timerConfig.mode.displayPl.uppercase()})",
            onClick = onLaunchTimer,
            containerColor = WorkAmber,
            contentColor = TextOnAccent,
            modifier = Modifier.testTag("launch_timer_${block.id}"),
            icon = { Icon(Icons.Default.Timer, contentDescription = null) }
        )
    }
}

@Composable
private fun ExerciseItemRow(
    exercise: BlockExercise,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GraphiteElevated)
            .border(1.dp, GraphiteBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                if (exercise.label.isNotBlank()) {
                    Text(
                        text = "${exercise.label} ",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = WorkAmber
                    )
                }
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Icon(
                Icons.Default.Edit,
                contentDescription = "Edytuj ${exercise.name}",
                tint = TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                text = exercise.load.formatLabel(),
                accentColor = when (exercise.load.type) {
                    LoadType.BODYWEIGHT -> CalisthenicsBlue
                    LoadType.CARRY -> RestTeal
                    LoadType.FRICTION_ZERO -> TextSecondary
                    else -> WorkAmber
                }
            )
            val prescription = when {
                exercise.load.type == LoadType.CARRY ->
                    "${exercise.sets}× ${exercise.distanceMeters} m" + if (exercise.isPerSide) "/str." else ""
                exercise.subMovements.isNotEmpty() ->
                    "${exercise.sets} rund × ${exercise.subMovements.sumOf { it.reps }} ruchów"
                else ->
                    "${exercise.sets}×${exercise.reps}" + if (exercise.isPerSide) "/str." else ""
            }
            Text(
                text = prescription,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary
            )
            if (exercise.tempo.isNotBlank()) {
                Text(
                    text = "• ${exercise.tempo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Sub-movements chain display
        if (exercise.subMovements.isNotEmpty()) {
            Text(
                text = exercise.subMovements.joinToString(" → ") { "${it.reps}× ${it.name}" },
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                color = CalisthenicsBlue
            )
        }

        // Hybrid tiers breakdown
        if (exercise.hybridTiers.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                exercise.hybridTiers.forEach { tier ->
                    StatusPill(
                        text = tier.label.ifBlank { "${tier.setsOrLadders}× ${tier.load.formatLabel()}" },
                        accentColor = PeakGold
                    )
                }
            }
        }

        if (exercise.notes.isNotBlank()) {
            Text(
                text = exercise.notes,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun LadderInteractiveTracker(
    ladder: LadderConfig,
    hybridTiers: List<HybridLoadTier>,
    onToggleRung: (Int, Int) -> Unit
) {
    val completedSet = ladder.completedRungKeys.toSet()
    val ladderLabels: List<String> = remember(ladder.laddersCount, hybridTiers) {
        if (hybridTiers.isEmpty()) {
            List(ladder.laddersCount) { "Drabina ${it + 1}" }
        } else {
            buildList {
                var idx = 1
                hybridTiers.forEach { tier ->
                    repeat(tier.setsOrLadders) {
                        add("D$idx (${tier.load.formatLabel()})")
                        idx++
                    }
                }
                while (size < ladder.laddersCount) {
                    add("Drabina ${size + 1}")
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianBg.copy(alpha = 0.65f))
            .border(1.dp, GraphiteBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TRACKER SZCZEBLI (${ladder.ladderPatternLabel()})",
                style = MaterialTheme.typography.labelSmall,
                color = WorkAmber
            )
            Text(
                text = "${completedSet.size} / ${ladder.totalRungSlots}",
                style = MaterialTheme.typography.labelMedium,
                color = RestTeal
            )
        }

        // Compact grid for fixed single-rung sets (e.g. 14×2 or 10×3) vs multi-rung ladders
        if (ladder.rungs.size == 1) {
            val reps = ladder.rungs.first()
            val chunked = (0 until ladder.laddersCount).chunked(5)
            chunked.forEach { rowIndices ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowIndices.forEach { lIdx ->
                        val done = completedSet.contains("${lIdx}_0")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (done) RestTeal else GraphiteElevated)
                                .border(1.dp, if (done) RestTeal else GraphiteBorderBright, RoundedCornerShape(10.dp))
                                .clickable { onToggleRung(lIdx, 0) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "R${lIdx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (done) TextOnAccent else TextMuted
                                )
                                Text(
                                    text = "×$reps",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                    color = if (done) TextOnAccent else TextPrimary
                                )
                            }
                        }
                    }
                    repeat(5 - rowIndices.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        } else {
            for (lIdx in 0 until ladder.laddersCount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ladderLabels.getOrElse(lIdx) { "D${lIdx + 1}" },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.width(88.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ladder.rungs.forEachIndexed { rIdx, reps ->
                        val done = completedSet.contains("${lIdx}_${rIdx}")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (done) RestTeal else GraphiteElevated)
                                .border(1.dp, if (done) RestTeal else GraphiteBorderBright, RoundedCornerShape(10.dp))
                                .clickable { onToggleRung(lIdx, rIdx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$reps",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                color = if (done) TextOnAccent else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAddBlockDialog(
    nextCode: String,
    onDismiss: () -> Unit,
    onAdd: (WorkoutBlock) -> Unit
) {
    var title by remember { mutableStateOf("Dodatkowy blok siłowy") }
    var exerciseName by remember { mutableStateOf("Double Clean & Press") }
    var blockType by remember { mutableStateOf(BlockType.STANDARD_SET) }
    var loadType by remember { mutableStateOf(LoadType.DOUBLE_KB) }
    var weightKg by remember { mutableStateOf("20") }
    var sets by remember { mutableIntStateOf(4) }
    var reps by remember { mutableIntStateOf(6) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GraphiteCard,
        title = { Text("Dodaj blok $nextCode do sesji", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nazwa bloku") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it },
                    label = { Text("Ćwiczenie") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(LoadType.DOUBLE_KB to "2×KB", LoadType.SINGLE_KB to "1×KB", LoadType.BODYWEIGHT to "BW").forEach { (lt, lbl) ->
                        FilterChip(
                            selected = loadType == lt,
                            onClick = { loadType = lt },
                            label = { Text(lbl) }
                        )
                    }
                }
                if (loadType != LoadType.BODYWEIGHT) {
                    OutlinedTextField(
                        value = weightKg,
                        onValueChange = { weightKg = it },
                        label = { Text("Ciężar kuli (kg)") },
                        singleLine = true
                    )
                }
                StepperRow("Serie", "$sets", { if (sets > 1) sets-- }, { sets++ })
                StepperRow("Powtórzenia", "$reps", { if (reps > 1) reps-- }, { reps++ })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = if (loadType == LoadType.BODYWEIGHT) 0.0 else (weightKg.toDoubleOrNull() ?: 20.0)
                    val id = "blk_${UUID.randomUUID().toString().take(8)}"
                    val block = WorkoutBlock(
                        id = id,
                        code = nextCode,
                        title = title.ifBlank { "Blok $nextCode" },
                        blockType = blockType,
                        exercises = listOf(
                            BlockExercise(
                                id = "${id}_ex1",
                                label = "${nextCode}1",
                                name = exerciseName.ifBlank { "Kettlebell Lift" },
                                load = LoadSpec(loadType, w),
                                sets = sets,
                                reps = reps,
                                category = if (loadType == LoadType.BODYWEIGHT) VolumeCategory.KALISTENIKA_BW else VolumeCategory.SILA_GORA
                            )
                        ),
                        timerConfig = BlockTimerConfig(
                            mode = TimerMode.NESTED_CYCLE,
                            totalRounds = sets,
                            cycleDurationSeconds = 120,
                            stages = listOf(
                                TimerStage("${id}_s1", exerciseName, "${LoadSpec(loadType, w).formatLabel()} × $reps", 35, StageType.WORK),
                                TimerStage("${id}_s2", "Przerwa", "Regeneracja", 85, StageType.REST)
                            )
                        )
                    )
                    onAdd(block)
                },
                colors = ButtonDefaults.buttonColors(containerColor = WorkAmber, contentColor = TextOnAccent)
            ) {
                Text("Dodaj blok", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj", color = TextSecondary) }
        }
    )
}
