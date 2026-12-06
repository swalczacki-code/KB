package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.DualTimerState
import com.example.viewmodel.HardStyleViewModel
import java.util.UUID

@Composable
fun TimerScreen(
    viewModel: HardStyleViewModel,
    timerState: DualTimerState,
    presets: List<TimerPreset>
) {
    var showCustomCreator by remember { mutableStateOf(false) }

    val phaseColor = stageColor(timerState.activeStageType)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. TOP AUDIO / HAPTIC / WAKE-LOCK BAR + 4-MODE TABS
        item(key = "timer_top_bar") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SILNIK CZASOWY HARDSTYLE",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (timerState.isRunning) {
                                StatusPill("EKRAN AKTYWNY", RestTeal)
                            }
                            if (timerState.linkedBlockId != null) {
                                StatusPill("ZSYNCHRONIZOWANY Z SESJĄ", WorkAmber)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalIconButton(
                            onClick = { viewModel.toggleSound() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("timer_sound_toggle"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (timerState.soundEnabled) WorkAmberContainer else GraphiteElevated,
                                contentColor = if (timerState.soundEnabled) WorkAmber else TextMuted
                            )
                        ) {
                            Icon(
                                if (timerState.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Przełącz dźwięk"
                            )
                        }
                        FilledTonalIconButton(
                            onClick = { viewModel.toggleVibration() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("timer_vibration_toggle"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (timerState.vibrationEnabled) RestTealContainer else GraphiteElevated,
                                contentColor = if (timerState.vibrationEnabled) RestTeal else TextMuted
                            )
                        ) {
                            Icon(
                                Icons.Default.Vibration,
                                contentDescription = "Przełącz wibracje"
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimerMode.entries.forEach { m ->
                        val selected = timerState.mode == m
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setTimerMode(m) },
                            label = { Text(m.displayPl, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WorkAmber,
                                selectedLabelColor = TextOnAccent,
                                containerColor = GraphiteCard,
                                labelColor = TextPrimary
                            ),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("timer_mode_${m.name}")
                        )
                    }
                }
            }
        }

        // 2. MODE-SPECIFIC BODY
        when (timerState.mode) {
            TimerMode.NESTED_CYCLE -> {
                item(key = "nested_body") {
                    NestedDualLayerView(
                        state = timerState,
                        phaseColor = phaseColor,
                        onStartPause = { viewModel.toggleStartPause() },
                        onReset = { viewModel.resetTimer() },
                        onSmartAdvance = { viewModel.smartAdvanceNestedStage() },
                        onToggleMetronome = { viewModel.toggleTempoMetronome() }
                    )
                }
            }
            TimerMode.EMOM_AA -> {
                item(key = "emom_body") {
                    EmomAntiGlycolyticView(
                        state = timerState,
                        phaseColor = phaseColor,
                        onStartPause = { viewModel.toggleStartPause() },
                        onReset = { viewModel.resetTimer() },
                        onFinishWorkEarly = { viewModel.finishEmomWorkEarly() },
                        onSwapHand = { viewModel.swapStartingHand() },
                        onUpdateConfig = { r, w, aa, alt -> viewModel.updateEmomConfig(r, w, aa, alt) }
                    )
                }
            }
            TimerMode.DFW_LADDER -> {
                item(key = "dfw_body") {
                    DfwLadderTimerView(
                        state = timerState,
                        onStartPause = { viewModel.toggleStartPause() },
                        onReset = { viewModel.resetTimer() },
                        onCompleteRung = { viewModel.completeCurrentDfwRung() },
                        onStartNextRung = { viewModel.startDfwNextRungNow() },
                        onUpdateConfig = { mins, rungs, ladders, rest ->
                            viewModel.updateDfwConfig(mins, rungs, ladders, rest)
                        }
                    )
                }
            }
            TimerMode.CUSTOM_PRESET -> {
                item(key = "custom_header") {
                    BigGymButton(
                        text = "UTWÓRZ NOWY WŁASNY CYKL CZASOWY",
                        onClick = { showCustomCreator = true },
                        modifier = Modifier.testTag("create_custom_cycle_button"),
                        icon = { Icon(Icons.Default.AddCircleOutline, contentDescription = null) }
                    )
                }
                items(presets, key = { it.id }) { preset ->
                    GymCard(borderColor = GraphiteBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusPill(preset.mode.displayPl, WorkAmber)
                                    Text(
                                        text = "${preset.totalRounds} rund • ${formatClock(preset.cycleDurationSeconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(preset.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                if (preset.description.isNotBlank()) {
                                    Text(preset.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            IconButton(
                                onClick = { viewModel.deleteTimerPreset(preset.id) },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Usuń preset", tint = TextMuted)
                            }
                        }
                        if (preset.stages.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = preset.stages.joinToString(" → ") { "${it.title} (${it.durationSeconds}s)" },
                                style = MaterialTheme.typography.labelSmall,
                                color = CalisthenicsBlue
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        BigGymButton(
                            text = "ZAŁADUJ TEN CYKL",
                            onClick = { viewModel.loadPresetIntoTimer(preset) },
                            containerColor = RestTeal,
                            contentColor = TextOnAccent,
                            icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) }
                        )
                    }
                }
            }
        }
    }

    if (showCustomCreator) {
        CustomCycleCreatorDialog(
            onDismiss = { showCustomCreator = false },
            onSaveAndLoad = { preset ->
                viewModel.saveTimerPreset(preset)
                viewModel.loadPresetIntoTimer(preset)
                showCustomCreator = false
            }
        )
    }
}

@Composable
private fun NestedDualLayerView(
    state: DualTimerState,
    phaseColor: Color,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onSmartAdvance: () -> Unit,
    onToggleMetronome: () -> Unit
) {
    val outerProgress = if (state.cycleDurationSeconds > 0) {
        (state.cycleRemainingSeconds.toFloat() / state.cycleDurationSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val activeStageDuration = state.activeStage?.durationSeconds?.coerceAtLeast(1) ?: 1
    val innerProgress = if (state.isPreCountdown) {
        state.preCountdownSeconds / 3f
    } else {
        (state.stageRemainingSeconds.toFloat() / activeStageDuration.toFloat()).coerceIn(0f, 1f)
    }

    val canSmartAdvance = state.mode == TimerMode.NESTED_CYCLE &&
        !state.isPreCountdown &&
        !state.isFinished &&
        state.currentStageIndex < state.currentRoundStages.lastIndex

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GymCard(borderColor = phaseColor.copy(alpha = 0.7f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "RUNDA ${state.currentRound} / ${state.totalRounds} • ŁĄCZNIE ${formatClock(state.totalBlockDurationSeconds - state.totalBlockElapsedSeconds)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = WorkAmberBright
                    )
                }
                StatusPill(
                    text = if (state.isPreCountdown) "PRZYGOTUJ SIĘ" else if (state.isFinished) "KONIEC" else state.activeStageType.displayPl,
                    accentColor = phaseColor
                )
            }

            Spacer(Modifier.height(14.dp))

            // Dual Concentric Ring Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(248.dp)) {
                    val outerStroke = 14.dp.toPx()
                    val innerStroke = 14.dp.toPx()
                    val gap = 12.dp.toPx()

                    // Outer track & progress (Full Cycle)
                    val outerInset = outerStroke / 2f
                    val outerSize = Size(size.width - outerStroke, size.height - outerStroke)
                    drawArc(
                        color = GraphiteElevated,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(outerInset, outerInset),
                        size = outerSize,
                        style = Stroke(width = outerStroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = CalisthenicsBlue,
                        startAngle = -90f,
                        sweepAngle = 360f * outerProgress,
                        useCenter = false,
                        topLeft = Offset(outerInset, outerInset),
                        size = outerSize,
                        style = Stroke(width = outerStroke, cap = StrokeCap.Round)
                    )

                    // Inner track & progress (Nested Stage)
                    val innerInset = outerStroke + gap + innerStroke / 2f
                    val innerDiam = (size.width - innerInset * 2f).coerceAtLeast(20f)
                    val innerSize = Size(innerDiam, innerDiam)
                    drawArc(
                        color = GraphiteElevated,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(innerInset, innerInset),
                        size = innerSize,
                        style = Stroke(width = innerStroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = phaseColor,
                        startAngle = -90f,
                        sweepAngle = 360f * innerProgress,
                        useCenter = false,
                        topLeft = Offset(innerInset, innerInset),
                        size = innerSize,
                        style = Stroke(width = innerStroke, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (state.isPreCountdown) "START ZA" else "ETAP WEWNĘTRZNY",
                        style = MaterialTheme.typography.labelSmall,
                        color = phaseColor
                    )
                    Text(
                        text = if (state.isPreCountdown) "${state.preCountdownSeconds}" else formatClock(state.stageRemainingSeconds),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
                        color = if (state.stageRemainingSeconds in 1..3 && !state.isPreCountdown) TransitionCrimson else TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("CYKL:", style = MaterialTheme.typography.labelSmall, color = CalisthenicsBlue)
                        Text(
                            text = formatClock(state.cycleRemainingSeconds),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                            color = CalisthenicsBlue
                        )
                    }
                }
            }

            // Active Stage Title & Bonus Rest indicator
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(stageContainerColor(state.activeStageType))
                    .border(1.dp, phaseColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.activeStage?.title ?: state.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                if (!state.activeStage?.subtitle.isNullOrBlank()) {
                    Text(
                        text = state.activeStage?.subtitle.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = phaseColor,
                        textAlign = TextAlign.Center
                    )
                }
                if (state.bonusRestAddedSeconds > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "+${state.bonusRestAddedSeconds} s zaoszczędzone → dodane do końcowej przerwy!",
                        style = MaterialTheme.typography.labelSmall,
                        color = RestTeal
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Primary Controls: SMART ADVANCE (DALEJ) + START/PAUSE + RESET
            if (canSmartAdvance) {
                BigGymButton(
                    text = "DALEJ — ZAKOŃCZONO WCZEŚNIEJ (+${state.stageRemainingSeconds}s DO PRZERWY)",
                    onClick = onSmartAdvance,
                    containerColor = WorkAmber,
                    contentColor = TextOnAccent,
                    modifier = Modifier
                        .heightIn(min = 62.dp)
                        .testTag("smart_advance_button"),
                    icon = { Icon(Icons.Default.SkipNext, contentDescription = null) }
                )
                Spacer(Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BigGymButton(
                    text = if (state.isRunning) "PAUZA" else if (state.isFinished) "URUCHOM PONOWNIE" else "START",
                    onClick = onStartPause,
                    containerColor = if (state.isRunning) TransitionCrimson else RestTeal,
                    contentColor = if (state.isRunning) TextPrimary else TextOnAccent,
                    modifier = Modifier
                        .weight(1.6f)
                        .testTag("timer_start_pause_button"),
                    icon = {
                        Icon(
                            if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                    }
                )
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .testTag("timer_reset_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                    Spacer(Modifier.width(4.dp))
                    Text("RESET", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Stages Breakdown inside current cycle + Metronome toggle
        GymCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ETAPY W RUNDZIE (ZEGAR ${formatClock(state.cycleDurationSeconds)})", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                FilterChip(
                    selected = state.tempoMetronomeEnabled,
                    onClick = onToggleMetronome,
                    label = { Text("Metronom 1s", style = MaterialTheme.typography.labelSmall) }
                )
            }
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.currentRoundStages.forEachIndexed { idx, st ->
                    val isCurrent = idx == state.currentStageIndex && !state.isFinished
                    val isDone = idx < state.currentStageIndex || state.isFinished
                    val stColor = stageColor(st.type)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isCurrent) stColor.copy(alpha = 0.16f) else GraphiteElevated)
                            .border(1.dp, if (isCurrent) stColor else GraphiteBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${idx + 1}. ${st.title}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal),
                                color = if (isDone) TextMuted else TextPrimary
                            )
                            if (st.subtitle.isNotBlank()) {
                                Text(st.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Text(
                            text = formatClock(if (isCurrent) state.stageRemainingSeconds else st.durationSeconds),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                            color = if (isCurrent) stColor else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmomAntiGlycolyticView(
    state: DualTimerState,
    phaseColor: Color,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onFinishWorkEarly: () -> Unit,
    onSwapHand: () -> Unit,
    onUpdateConfig: (Int, Int, Int, Boolean) -> Unit
) {
    val elapsedInMin = (state.cycleDurationSeconds - state.cycleRemainingSeconds).coerceAtLeast(0)
    val ringProgress = (state.cycleRemainingSeconds.toFloat() / state.cycleDurationSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GymCard(borderColor = if (state.antiGlycolyticWarningActive) TransitionCrimson else phaseColor.copy(alpha = 0.7f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        text = "MINUTA ${state.currentRound} / ${state.totalRounds} • OKNO PRACY ${state.emomWorkWindowSeconds} s",
                        style = MaterialTheme.typography.labelMedium,
                        color = WorkAmberBright
                    )
                }
                StatusPill(
                    text = if (state.emomWorkFinishedThisMinute) "PRZERWA" else state.activeStageType.displayPl,
                    accentColor = phaseColor
                )
            }

            // Anti-Glycolytic Threshold Warning Banner
            if (state.antiGlycolyticWarningActive) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(TransitionCrimsonContainer)
                        .border(1.dp, TransitionCrimson, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = TransitionCrimsonBright)
                    Text(
                        text = "PRZEKROCZONO PRÓG A+A (>${state.antiGlycolyticLimitSeconds} s)! Odłóż kulę, nie zakwaszaj mięśni.",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TransitionCrimsonBright
                    )
                }
            }

            // Alternating Hand Indicator
            if (state.alternatingSides) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(WorkAmberContainer)
                        .border(1.dp, WorkAmber, RoundedCornerShape(12.dp))
                        .clickable(onClick = onSwapHand)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("AKTYWNA STRONA (ZMIANA CO MINUTĘ)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = state.activeHandLabel,
                            style = MaterialTheme.typography.headlineMedium,
                            color = WorkAmberBright
                        )
                    }
                    Icon(Icons.Default.SwapHoriz, contentDescription = "Zamień rękę", tint = WorkAmber)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Main Minute Ring
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(210.dp)) {
                    val stroke = 16.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = GraphiteElevated,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = phaseColor,
                        startAngle = -90f,
                        sweepAngle = 360f * ringProgress,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (state.isPreCountdown) "START ZA" else "POZOSTAŁO W MINUCIE",
                        style = MaterialTheme.typography.labelSmall,
                        color = phaseColor
                    )
                    Text(
                        text = if (state.isPreCountdown) "${state.preCountdownSeconds}" else formatClock(state.cycleRemainingSeconds),
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Czas pracy w minucie: ${elapsedInMin} s",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.antiGlycolyticWarningActive) TransitionCrimsonBright else TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (state.isRunning && !state.isPreCountdown && !state.emomWorkFinishedThisMinute) {
                BigGymButton(
                    text = "ZAKOŃCZONO SERIĘ W TEJ MINUCIE → PRZERWA",
                    onClick = onFinishWorkEarly,
                    containerColor = WorkAmber,
                    contentColor = TextOnAccent,
                    modifier = Modifier.heightIn(min = 60.dp),
                    icon = { Icon(Icons.Default.Check, contentDescription = null) }
                )
                Spacer(Modifier.height(10.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigGymButton(
                    text = if (state.isRunning) "PAUZA" else "START EMOM",
                    onClick = onStartPause,
                    containerColor = if (state.isRunning) TransitionCrimson else RestTeal,
                    contentColor = if (state.isRunning) TextPrimary else TextOnAccent,
                    modifier = Modifier.weight(1.6f)
                )
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("RESET", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Inline EMOM/A+A Quick Config
        GymCard {
            Text("KONFIGURACJA EMOM / A+A", style = MaterialTheme.typography.labelMedium, color = WorkAmber)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StepperRow(
                    label = "Liczba minut (rund)",
                    valueText = "${state.totalRounds} min",
                    onDecrement = { onUpdateConfig(state.totalRounds - 1, state.emomWorkWindowSeconds, state.antiGlycolyticLimitSeconds, state.alternatingSides) },
                    onIncrement = { onUpdateConfig(state.totalRounds + 1, state.emomWorkWindowSeconds, state.antiGlycolyticLimitSeconds, state.alternatingSides) }
                )
                StepperRow(
                    label = "Okno pracy",
                    valueText = "${state.emomWorkWindowSeconds} s",
                    onDecrement = { onUpdateConfig(state.totalRounds, state.emomWorkWindowSeconds - 1, state.antiGlycolyticLimitSeconds, state.alternatingSides) },
                    onIncrement = { onUpdateConfig(state.totalRounds, state.emomWorkWindowSeconds + 1, state.antiGlycolyticLimitSeconds, state.alternatingSides) }
                )
                StepperRow(
                    label = "Próg alarmu A+A (0 = wył.)",
                    valueText = if (state.antiGlycolyticLimitSeconds == 0) "Wył." else "${state.antiGlycolyticLimitSeconds} s",
                    onDecrement = { onUpdateConfig(state.totalRounds, state.emomWorkWindowSeconds, (state.antiGlycolyticLimitSeconds - 2).coerceAtLeast(0), state.alternatingSides) },
                    onIncrement = { onUpdateConfig(state.totalRounds, state.emomWorkWindowSeconds, state.antiGlycolyticLimitSeconds + 2, state.alternatingSides) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Przełączanie PRAWA / LEWA co minutę", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = state.alternatingSides,
                        onCheckedChange = { onUpdateConfig(state.totalRounds, state.emomWorkWindowSeconds, state.antiGlycolyticLimitSeconds, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DfwLadderTimerView(
    state: DualTimerState,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onCompleteRung: () -> Unit,
    onStartNextRung: () -> Unit,
    onUpdateConfig: (Int, List<Int>, Int, Int) -> Unit
) {
    val restExceeded = state.dfwRestStopwatchActive && state.dfwRestStopwatchSeconds >= state.dfwSuggestedRestSeconds
    val currentReps = state.dfwRungs.getOrElse(state.dfwCurrentRungIdx) { 1 }
    val totalSlots = state.dfwRungs.size * state.dfwLaddersCount

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GymCard(borderColor = if (restExceeded) TransitionCrimson else WorkAmber.copy(alpha = 0.7f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        text = "Drabina ${state.dfwCurrentLadderIdx + 1}/${state.dfwLaddersCount} • Szczebel: $currentReps powt. • Ukończono ${state.dfwCompletedRungKeys.size}/$totalSlots",
                        style = MaterialTheme.typography.labelSmall,
                        color = WorkAmberBright
                    )
                }
                StatusPill(
                    text = if (state.dfwRestStopwatchActive) "PRZERWA" else "PRACA DFW",
                    accentColor = if (restExceeded) TransitionCrimson else if (state.dfwRestStopwatchActive) RestTeal else WorkAmber
                )
            }

            Spacer(Modifier.height(14.dp))

            // Main Block Countdown + Live Rest Stopwatch side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GraphiteElevated)
                        .border(1.dp, WorkAmber.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("CZAS BLOKU DFW", style = MaterialTheme.typography.labelSmall, color = WorkAmber)
                    Text(
                        text = formatClock(state.dfwRemainingSeconds),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                        color = TextPrimary
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (restExceeded) TransitionCrimsonContainer else RestTealContainer)
                        .border(1.dp, if (restExceeded) TransitionCrimson else RestTeal, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (restExceeded) "WRACAJ DO KUL!" else "STOPER PRZERWY",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (restExceeded) TransitionCrimsonBright else RestTeal
                    )
                    Text(
                        text = formatClock(state.dfwRestStopwatchSeconds),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                        color = if (restExceeded) TransitionCrimsonBright else RestTeal
                    )
                    Text(
                        text = "Suger. limit: ${state.dfwSuggestedRestSeconds} s",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Rung Progress Strip for current ladder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.dfwRungs.forEachIndexed { rIdx, reps ->
                    val key = "${state.dfwCurrentLadderIdx}_${rIdx}"
                    val done = state.dfwCompletedRungKeys.contains(key)
                    val active = rIdx == state.dfwCurrentRungIdx && !done
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    done -> RestTeal
                                    active -> WorkAmber
                                    else -> GraphiteElevated
                                }
                            )
                            .border(1.dp, if (active) WorkAmberBright else GraphiteBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$reps",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                            color = if (done || active) TextOnAccent else TextSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Massive UKOŃCZONO SZCZEBEL button
            BigGymButton(
                text = "UKOŃCZONO SZCZEBEL ($currentReps POWT.) → ZAPISZ I PRZERWA",
                onClick = onCompleteRung,
                containerColor = WorkAmber,
                contentColor = TextOnAccent,
                modifier = Modifier
                    .heightIn(min = 64.dp)
                    .testTag("dfw_complete_rung_button"),
                icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) }
            )

            if (state.dfwRestStopwatchActive) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onStartNextRung,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RestTeal)
                ) {
                    Text("KONIEC PRZERWY — ZACZYNAM KOLEJNY SZCZEBEL", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigGymButton(
                    text = if (state.isRunning) "PAUZA" else "START BLOKU",
                    onClick = onStartPause,
                    containerColor = if (state.isRunning) TransitionCrimson else RestTeal,
                    contentColor = if (state.isRunning) TextPrimary else TextOnAccent,
                    modifier = Modifier.weight(1.6f)
                )
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("RESET", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Quick DFW Pattern Selector
        GymCard {
            Text("SZYBKI WYBÓR SCHEMATU DRABIN", style = MaterialTheme.typography.labelMedium, color = WorkAmber)
            Spacer(Modifier.height(8.dp))
            val patterns = listOf(
                "1-2-3" to listOf(1, 2, 3),
                "1-2-3-4" to listOf(1, 2, 3, 4),
                "3-2-1" to listOf(3, 2, 1),
                "4-3-2-1" to listOf(4, 3, 2, 1),
                "Po 2" to listOf(2),
                "Po 3" to listOf(3)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                patterns.forEach { (lbl, list) ->
                    FilterChip(
                        selected = state.dfwRungs == list,
                        onClick = { onUpdateConfig(state.dfwDurationMinutes, list, state.dfwLaddersCount, state.dfwSuggestedRestSeconds) },
                        label = { Text(lbl, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            StepperRow(
                label = "Czas bloku (min)",
                valueText = "${state.dfwDurationMinutes} min",
                onDecrement = { onUpdateConfig(state.dfwDurationMinutes - 1, state.dfwRungs, state.dfwLaddersCount, state.dfwSuggestedRestSeconds) },
                onIncrement = { onUpdateConfig(state.dfwDurationMinutes + 1, state.dfwRungs, state.dfwLaddersCount, state.dfwSuggestedRestSeconds) }
            )
            Spacer(Modifier.height(6.dp))
            StepperRow(
                label = "Alarm przerwy",
                valueText = "${state.dfwSuggestedRestSeconds} s",
                onDecrement = { onUpdateConfig(state.dfwDurationMinutes, state.dfwRungs, state.dfwLaddersCount, state.dfwSuggestedRestSeconds - 15) },
                onIncrement = { onUpdateConfig(state.dfwDurationMinutes, state.dfwRungs, state.dfwLaddersCount, state.dfwSuggestedRestSeconds + 15) }
            )
        }
    }
}

@Composable
private fun CustomCycleCreatorDialog(
    onDismiss: () -> Unit,
    onSaveAndLoad: (TimerPreset) -> Unit
) {
    var name by remember { mutableStateOf("Mój Cykl PAP / Kompleks") }
    var rounds by remember { mutableIntStateOf(5) }
    var couplingCycleSec by remember { mutableIntStateOf(150) } // 0 = auto sum
    var stages by remember {
        mutableStateOf(
            listOf(
                TimerStage("cs1", "Ćwiczenie A1", "Praca ciężka", 30, StageType.WORK),
                TimerStage("cs2", "Przejście", "Zmiana kul", 20, StageType.TRANSITION),
                TimerStage("cs3", "Ćwiczenie A2", "Dynamika", 20, StageType.WORK),
                TimerStage("cs4", "Przerwa końcowa", "Regeneracja", 80, StageType.REST)
            )
        )
    }
    var newStageTitle by remember { mutableStateOf("") }
    var newStageSec by remember { mutableStateOf("30") }
    var newStageType by remember { mutableStateOf(StageType.WORK) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GraphiteCard,
        title = { Text("Kreator Własnego Cyklu", color = TextPrimary) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nazwa presetu") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    StepperRow("Liczba rund", "$rounds", { if (rounds > 1) rounds-- }, { rounds++ })
                }
                item {
                    Text("Sprzężenie z zewnętrznym cyklem:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0 to "Suma faz", 60 to "EMOM 1:00", 150 to "E2:30MOM", 180 to "E3MOM", 240 to "E4MOM").forEach { (sec, lbl) ->
                            FilterChip(
                                selected = couplingCycleSec == sec,
                                onClick = { couplingCycleSec = sec },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
                item {
                    Text("Etapy wewnątrz rundy (${stages.size}):", style = MaterialTheme.typography.labelMedium, color = WorkAmber)
                }
                items(stages.indices.toList()) { idx ->
                    val st = stages[idx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(GraphiteElevated)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${idx + 1}. ${st.title}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text("${st.type.displayPl} • ${st.durationSeconds} s", style = MaterialTheme.typography.labelSmall, color = stageColor(st.type))
                        }
                        if (stages.size > 1) {
                            IconButton(
                                onClick = { stages = stages.filterIndexed { i, _ -> i != idx } },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Usuń etap", tint = TransitionCrimson)
                            }
                        }
                    }
                }
                item {
                    HorizontalDivider(color = GraphiteBorder)
                    OutlinedTextField(
                        value = newStageTitle,
                        onValueChange = { newStageTitle = it },
                        label = { Text("Nazwa nowego etapu") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newStageSec,
                            onValueChange = { newStageSec = it },
                            label = { Text("Sek.") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(84.dp)
                        )
                        StageType.entries.forEach { t ->
                            FilterChip(
                                selected = newStageType == t,
                                onClick = { newStageType = t },
                                label = { Text(t.displayPl.take(5), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            val sec = (newStageSec.toIntOrNull() ?: 20).coerceIn(5, 600)
                            stages = stages + TimerStage(
                                id = UUID.randomUUID().toString(),
                                title = newStageTitle.ifBlank { newStageType.displayPl },
                                durationSeconds = sec,
                                type = newStageType
                            )
                            newStageTitle = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Dodaj etap do rundy")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sumSec = stages.sumOf { it.durationSeconds }.coerceAtLeast(15)
                    val finalCycle = if (couplingCycleSec > 0) maxOf(couplingCycleSec, sumSec) else sumSec
                    val preset = TimerPreset(
                        id = "preset_${UUID.randomUUID().toString().take(8)}",
                        name = name.ifBlank { "Własny Cykl" },
                        description = "${stages.size} etapy × $rounds rund (${formatClock(finalCycle)})",
                        mode = TimerMode.NESTED_CYCLE,
                        totalRounds = rounds,
                        cycleDurationSeconds = finalCycle,
                        stages = stages
                    )
                    onSaveAndLoad(preset)
                },
                colors = ButtonDefaults.buttonColors(containerColor = WorkAmber, contentColor = TextOnAccent)
            ) {
                Text("Zapisz i uruchom", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj", color = TextSecondary) }
        }
    )
}
