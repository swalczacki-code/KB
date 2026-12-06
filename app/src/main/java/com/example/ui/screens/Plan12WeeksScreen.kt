package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.TonnageCalculator
import com.example.model.WorkoutSession
import com.example.ui.components.GymCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.viewmodel.HardStyleViewModel

private enum class MesoFilter(val label: String) {
    ALL("Wszystkie (12T)"),
    MEZO_1("Mezo I (T1–T4)"),
    MEZO_2("Mezo II (T5–T8)"),
    MEZO_3("Mezo III (T9–T12)"),
    CUSTOM("Własne")
}

@Composable
fun Plan12WeeksScreen(
    viewModel: HardStyleViewModel,
    sessions: List<WorkoutSession>,
    activeSessionId: String,
    onOpenBackup: () -> Unit
) {
    var filter by remember { mutableStateOf(MesoFilter.ALL) }
    var expandedWeeks by remember { mutableStateOf(setOf(1)) }
    var weekToClone by remember { mutableStateOf<Int?>(null) }

    val planSessions = remember(sessions) { sessions.filter { !it.isCustom } }
    val customSessions = remember(sessions) { sessions.filter { it.isCustom } }

    val totalPlannedKg = remember(planSessions) {
        planSessions.sumOf { TonnageCalculator.calculateSession(it).plannedTonnageKg }
    }
    val totalActualKg = remember(planSessions) {
        planSessions.sumOf { TonnageCalculator.calculateSession(it).actualTonnageKg }
    }
    val completedCount = remember(planSessions) { planSessions.count { it.isCompleted } }

    val weeksToDisplay = remember(planSessions, filter) {
        val grouped = planSessions.groupBy { it.weekNumber }.toSortedMap()
        grouped.filterKeys { wk ->
            when (filter) {
                MesoFilter.ALL -> true
                MesoFilter.MEZO_1 -> wk in 1..4
                MesoFilter.MEZO_2 -> wk in 5..8
                MesoFilter.MEZO_3 -> wk in 9..12
                MesoFilter.CUSTOM -> false
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "plan_header") {
            GymCard(borderColor = WorkAmber.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PLAN 12-TYGODNIOWY HARDSTYLE KB",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "07.12.2026 – 26.02.2027 • 36 sesji (Pn / Śr / Pt)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onOpenBackup,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("plan_backup_button"),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = GraphiteElevated,
                            contentColor = WorkAmber
                        )
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = "Backup i eksport JSON")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("TONAŻ DOCELOWY 12T", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = TonnageCalculator.formatKg(totalPlannedKg),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                            color = WorkAmber
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("REALIZACJA", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "$completedCount / 36 sesji • ${TonnageCalculator.formatKg(totalActualKg)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = RestTeal
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                val pct = if (totalPlannedKg > 0) (totalActualKg / totalPlannedKg).toFloat().coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = WorkAmber,
                    trackColor = GraphiteElevated
                )
            }
        }

        item(key = "meso_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MesoFilter.entries.forEach { mf ->
                    FilterChip(
                        selected = filter == mf,
                        onClick = { filter = mf },
                        label = {
                            val extra = if (mf == MesoFilter.CUSTOM && customSessions.isNotEmpty()) " (${customSessions.size})" else ""
                            Text("${mf.label}$extra", fontWeight = FontWeight.Bold)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WorkAmber,
                            selectedLabelColor = TextOnAccent,
                            containerColor = GraphiteCard,
                            labelColor = TextPrimary
                        ),
                        modifier = Modifier.heightIn(min = 44.dp)
                    )
                }
            }
        }

        if (filter == MesoFilter.CUSTOM) {
            if (customSessions.isEmpty()) {
                item(key = "empty_custom") {
                    GymCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = WorkAmber, modifier = Modifier.size(36.dp))
                            Text("Brak własnych sesji", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Przejdź do zakładki Kreator & Baza, aby zaprojektować własny dzień treningowy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(customSessions, key = { it.id }) { s ->
                    SessionMatrixRow(
                        session = s,
                        isActive = s.id == activeSessionId,
                        onOpen = { viewModel.openSession(s.id) },
                        onClone = { viewModel.cloneSession(s.id) },
                        onDelete = { viewModel.deleteCustomSession(s.id) }
                    )
                }
            }
        } else {
            weeksToDisplay.forEach { (weekNum, weekSessions) ->
                item(key = "week_$weekNum") {
                    val isExpanded = expandedWeeks.contains(weekNum)
                    val weekPlanned = weekSessions.sumOf { TonnageCalculator.calculateSession(it).plannedTonnageKg }
                    val weekActual = weekSessions.sumOf { TonnageCalculator.calculateSession(it).actualTonnageKg }
                    val weekDone = weekSessions.count { it.isCompleted }
                    val meso = weekSessions.firstOrNull()?.mesocycle ?: 1
                    val weekBadge = when (weekNum) {
                        7 -> "SZCZYT MEZO II"
                        8 -> "DELOAD -50%"
                        11 -> "PEAK CYKLU"
                        12 -> "TESTY & SUPERKOMP."
                        else -> ""
                    }
                    val weekAccent = when (weekNum) {
                        8 -> DeloadMint
                        11 -> TransitionCrimsonBright
                        12 -> PeakGold
                        else -> WorkAmber
                    }

                    GymCard(borderColor = if (isExpanded) weekAccent.copy(alpha = 0.65f) else GraphiteBorder) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedWeeks = if (isExpanded) expandedWeeks - weekNum else expandedWeeks + weekNum
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "TYDZIEŃ $weekNum",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = weekAccent
                                    )
                                    StatusPill("Mezo $meso", CalisthenicsBlue)
                                    if (weekBadge.isNotBlank()) {
                                        StatusPill(weekBadge, weekAccent)
                                    }
                                }
                                Text(
                                    text = "${TonnageCalculator.formatKg(weekActual)} / ${TonnageCalculator.formatKg(weekPlanned)} • ${weekSessions.firstOrNull()?.targetRpe ?: ""} • $weekDone/3 dni",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            Icon(
                                if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Rozwiń tydzień $weekNum",
                                tint = TextSecondary
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { weekToClone = weekNum },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                        .testTag("clone_week_$weekNum"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CalisthenicsBlue)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("KLONUJ CAŁY TYDZIEŃ $weekNum DO WŁASNEGO PLANU", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                                weekSessions.forEach { s ->
                                    SessionMatrixRow(
                                        session = s,
                                        isActive = s.id == activeSessionId,
                                        onOpen = { viewModel.openSession(s.id) },
                                        onClone = { viewModel.cloneSession(s.id) },
                                        onDelete = null
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    weekToClone?.let { wk ->
        var planName by remember(wk) { mutableStateOf("Cykl 2 (z T$wk)") }
        AlertDialog(
            onDismissRequest = { weekToClone = null },
            containerColor = GraphiteCard,
            title = { Text("Klonuj cały Tydzień $wk", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Wszystkie 3 sesje (Pn, Śr, Pt) z Tygodnia $wk zostaną skopiowane jako nowy, w pełni edytowalny plan w zakładce Własne.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = planName,
                        onValueChange = { planName = it },
                        label = { Text("Nazwa nowego cyklu / planu") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cloneWeek(wk, planName)
                        weekToClone = null
                        filter = MesoFilter.CUSTOM
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WorkAmber, contentColor = TextOnAccent)
                ) {
                    Text("Klonuj tydzień", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { weekToClone = null }) { Text("Anuluj", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun SessionMatrixRow(
    session: WorkoutSession,
    isActive: Boolean,
    onOpen: () -> Unit,
    onClone: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val t = remember(session) { TonnageCalculator.calculateSession(session) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) WorkAmberContainer.copy(alpha = 0.65f) else GraphiteElevated)
            .border(
                width = 1.dp,
                color = when {
                    session.isCompleted -> RestTeal
                    isActive -> WorkAmber
                    else -> GraphiteBorder
                },
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onOpen)
            .padding(12.dp)
            .testTag("plan_session_${session.id}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${session.dayOfWeek} (${session.dateLabel})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = WorkAmberBright
                )
                if (session.isCompleted) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Ukończono", tint = RestTeal, modifier = Modifier.size(16.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = TonnageCalculator.formatKg(t.plannedTonnageKg) + if (session.id in listOf("T12_PN", "T12_PT")) "+" else "",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                IconButton(onClick = onClone, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Klonuj sesję", tint = CalisthenicsBlue, modifier = Modifier.size(18.dp))
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń sesję", tint = TransitionCrimson, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Text(
            text = session.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )

        session.blocks.forEach { block ->
            Text(
                text = "${block.code}) ${block.title}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = if (isActive) "AKTYWNA SESJA →" else "OTWÓRZ SESJĘ →",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isActive) WorkAmberBright else RestTeal
            )
        }
    }
}
