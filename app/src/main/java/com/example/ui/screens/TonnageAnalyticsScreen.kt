package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.engine.TonnageCalculator
import com.example.model.PersonalRecord
import com.example.model.VolumeCategory
import com.example.model.WorkoutSession
import com.example.ui.components.BigGymButton
import com.example.ui.components.GymCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.viewmodel.HardStyleViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class WeekBarStats(
    val week: Int,
    val plannedKg: Double,
    val actualKg: Double,
    val completedSessions: Int
)

private data class FlagshipTestDef(
    val key: String,
    val title: String,
    val targetHint: String,
    val unit: String
)

private val FLAGSHIP_T12_TESTS = listOf(
    FlagshipTestDef(
        key = "strict_press_2x24",
        title = "Max RM Double Strict Press 2×24 kg",
        targetHint = "Test T12 Pn (4:00 przerwy)",
        unit = "powt."
    ),
    FlagshipTestDef(
        key = "pullup_plus16",
        title = "Max Pull-up +16 kg",
        targetHint = "Test T12 Pn — pełny zwis, nachwyt",
        unit = "powt."
    ),
    FlagshipTestDef(
        key = "snatch_5min_24",
        title = "5-min Snatch Test 24 kg",
        targetHint = "Test T12 Pt — cel: 80–100 powtórzeń",
        unit = "powt."
    )
)

@Composable
fun TonnageAnalyticsScreen(
    viewModel: HardStyleViewModel,
    sessions: List<WorkoutSession>,
    personalRecords: List<PersonalRecord>
) {
    val planSessions = remember(sessions) { sessions.filter { !it.isCustom } }
    val allBreakdowns = remember(sessions) { sessions.map { it to TonnageCalculator.calculateSession(it) } }

    val totalPlannedKg = remember(allBreakdowns) { allBreakdowns.sumOf { it.second.plannedTonnageKg } }
    val totalActualKg = remember(allBreakdowns) { allBreakdowns.sumOf { it.second.actualTonnageKg } }
    val totalPlannedBw = remember(allBreakdowns) { allBreakdowns.sumOf { it.second.plannedBwReps } }
    val totalActualBw = remember(allBreakdowns) { allBreakdowns.sumOf { it.second.actualBwReps } }
    val totalPlannedCarryM = remember(allBreakdowns) { allBreakdowns.sumOf { it.second.plannedCarryMeters } }
    val totalActualCarryM = remember(allBreakdowns) { allBreakdowns.sumOf { it.second.actualCarryMeters } }
    val totalPlannedCarryKgM = remember(allBreakdowns) { allBreakdowns.sumOf { it.second.plannedCarryLoadMeters } }
    val totalActualCarryKgM = remember(allBreakdowns) { allBreakdowns.sumOf { it.second.actualCarryLoadMeters } }
    val completedSessions = remember(sessions) { sessions.count { it.isCompleted } }

    val weeklyStats = remember(planSessions) {
        (1..12).map { wk ->
            val wkSessions = planSessions.filter { it.weekNumber == wk }
            WeekBarStats(
                week = wk,
                plannedKg = wkSessions.sumOf { TonnageCalculator.calculateSession(it).plannedTonnageKg },
                actualKg = wkSessions.sumOf { TonnageCalculator.calculateSession(it).actualTonnageKg },
                completedSessions = wkSessions.count { it.isCompleted }
            )
        }
    }

    val categoryPlanned = remember(allBreakdowns) {
        val map = mutableMapOf<VolumeCategory, Double>()
        allBreakdowns.forEach { (_, b) ->
            b.plannedByCategory.forEach { (cat, v) -> map[cat] = (map[cat] ?: 0.0) + v }
        }
        map
    }
    val categoryActual = remember(allBreakdowns) {
        val map = mutableMapOf<VolumeCategory, Double>()
        allBreakdowns.forEach { (_, b) ->
            b.actualByCategory.forEach { (cat, v) -> map[cat] = (map[cat] ?: 0.0) + v }
        }
        map
    }

    var selectedWeek by remember { mutableIntStateOf(11) }
    var prDialogTest by remember { mutableStateOf<FlagshipTestDef?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. KPI OVERVIEW GRID
        item(key = "kpi_overview") {
            GymCard(borderColor = WorkAmber.copy(alpha = 0.5f)) {
                Text("ANALITYKA TONAŻU I OBJĘTOŚCI", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiBox(
                        label = "TONAŻ WYKONANY",
                        value = TonnageCalculator.formatKg(totalActualKg),
                        sub = "Cel: ${TonnageCalculator.formatKg(totalPlannedKg)}",
                        accent = WorkAmber,
                        modifier = Modifier.weight(1f)
                    )
                    KpiBox(
                        label = "SESJE UKOŃCZONE",
                        value = "$completedSessions / ${sessions.size}",
                        sub = "${if (sessions.isNotEmpty()) (completedSessions * 100 / sessions.size) else 0}% planu",
                        accent = RestTeal,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiBox(
                        label = "DYSTANS CARRIES",
                        value = "$totalActualCarryM / $totalPlannedCarryM m",
                        sub = "${TonnageCalculator.formatNumber(totalActualCarryKgM.toLong())} / ${TonnageCalculator.formatNumber(totalPlannedCarryKgM.toLong())} kg·m",
                        accent = RestTeal,
                        modifier = Modifier.weight(1f)
                    )
                    KpiBox(
                        label = "KALISTENIKA BW",
                        value = "$totalActualBw / $totalPlannedBw",
                        sub = "0 kg tonażu (powt. BW)",
                        accent = CalisthenicsBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. WEEKLY BAR CHART (T1–T12: PLAN VS REALIZACJA + DELOAD T8 + PEAK T11)
        item(key = "weekly_bar_chart") {
            val inspected = weeklyStats.find { it.week == selectedWeek } ?: weeklyStats.first()
            val maxKg = (weeklyStats.maxOfOrNull { maxOf(it.plannedKg, it.actualKg) } ?: 25000.0).coerceAtLeast(1000.0)

            GymCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TONAŻ TYGODNIOWY (T1–T12)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Obrys = Plan • Wypełnienie = Realizacja", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill("T8 DELOAD", DeloadMint)
                        StatusPill("T11 PEAK", TransitionCrimsonBright)
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Interactive Bar Chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(185.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val barCount = weeklyStats.size
                        val gap = 6.dp.toPx()
                        val totalGap = gap * (barCount - 1)
                        val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(8f)
                        val chartHeight = size.height - 8.dp.toPx()

                        // Horizontal reference grid lines
                        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                            val y = chartHeight * (1f - frac)
                            drawLine(
                                color = GraphiteBorder.copy(alpha = 0.5f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        weeklyStats.forEachIndexed { idx, wk ->
                            val x = idx * (barWidth + gap)
                            val plannedH = ((wk.plannedKg / maxKg).toFloat() * chartHeight).coerceAtLeast(4f)
                            val actualH = ((wk.actualKg / maxKg).toFloat() * chartHeight).coerceIn(0f, chartHeight)

                            val barAccent = when (wk.week) {
                                8 -> DeloadMint
                                11 -> TransitionCrimsonBright
                                12 -> PeakGold
                                else -> WorkAmber
                            }

                            // Ghost planned bar
                            drawRoundRect(
                                color = if (wk.week == selectedWeek) barAccent.copy(alpha = 0.25f) else GraphiteElevated,
                                topLeft = Offset(x, chartHeight - plannedH),
                                size = Size(barWidth, plannedH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            drawRoundRect(
                                color = barAccent.copy(alpha = if (wk.week == selectedWeek) 1f else 0.55f),
                                topLeft = Offset(x, chartHeight - plannedH),
                                size = Size(barWidth, plannedH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                style = Stroke(width = if (wk.week == selectedWeek) 2.dp.toPx() else 1.dp.toPx())
                            )

                            // Filled actual progress bar
                            if (actualH > 1f) {
                                drawRoundRect(
                                    color = barAccent,
                                    topLeft = Offset(x, chartHeight - actualH),
                                    size = Size(barWidth, actualH),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                            }
                        }
                    }
                }

                // Tappable Week Selector Labels below bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weeklyStats.forEach { wk ->
                        val isSel = wk.week == selectedWeek
                        val col = when (wk.week) {
                            8 -> DeloadMint
                            11 -> TransitionCrimsonBright
                            12 -> PeakGold
                            else -> if (isSel) WorkAmber else TextSecondary
                        }
                        Text(
                            text = "T${wk.week}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = col,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) GraphiteElevated else Color.Transparent)
                                .clickable { selectedWeek = wk.week }
                                .padding(vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Inspected Week Callout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(GraphiteElevated)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val tag = when (inspected.week) {
                            7 -> " • SZCZYT MEZO II"
                            8 -> " • DELOAD -50%"
                            11 -> " • PEAK CYKLU"
                            12 -> " • TESTY & SUPERKOMP."
                            else -> ""
                        }
                        Text(
                            text = "TYDZIEŃ ${inspected.week}$tag",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = WorkAmberBright
                        )
                        Text(
                            text = "Ukończono ${inspected.completedSessions}/3 sesji",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = TonnageCalculator.formatKg(inspected.actualKg),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                            color = RestTeal
                        )
                        Text(
                            text = "Plan: ${TonnageCalculator.formatKg(inspected.plannedKg)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // 3. VOLUME BREAKDOWN BY CATEGORY
        item(key = "category_breakdown") {
            val liftCategories = listOf(
                VolumeCategory.SILA_GORA to WorkAmber,
                VolumeCategory.KOMPLEKSY_NOGI to CalisthenicsBlue,
                VolumeCategory.DYNAMIKA to TransitionCrimsonBright,
                VolumeCategory.CORE to PeakGold
            )
            val maxCat = (liftCategories.maxOfOrNull { (cat, _) -> categoryPlanned[cat] ?: 0.0 } ?: 1.0).coerceAtLeast(1.0)

            GymCard {
                Text("PODZIAŁ OBJĘTOŚCI NA KATEGORIE", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    liftCategories.forEach { (cat, color) ->
                        val p = categoryPlanned[cat] ?: 0.0
                        val a = categoryActual[cat] ?: 0.0
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cat.displayPl, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Text(
                                    text = "${TonnageCalculator.formatKg(a)} / ${TonnageCalculator.formatKg(p)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = color
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(GraphiteElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((p / maxCat).toFloat().coerceIn(0.02f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(color.copy(alpha = 0.25f))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((a / maxCat).toFloat().coerceIn(0f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(color)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = GraphiteBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Kalistenika BW (0 kg tonażu)", style = MaterialTheme.typography.bodySmall, color = CalisthenicsBlue)
                        Text("$totalActualBw / $totalPlannedBw powt.", style = MaterialTheme.typography.labelMedium, color = CalisthenicsBlue)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Dystans Carries (Suitcase)", style = MaterialTheme.typography.bodySmall, color = RestTeal)
                        Text("$totalActualCarryM / $totalPlannedCarryM m", style = MaterialTheme.typography.labelMedium, color = RestTeal)
                    }
                }
            }
        }

        // 4. WEEK 12 PERSONAL RECORDS (PR TRACKER)
        item(key = "pr_tracker") {
            GymCard(borderColor = PeakGold.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TABELA REKORDÓW (PR TRACKER — T12)", style = MaterialTheme.typography.titleMedium, color = PeakGold)
                        Text("Dedykowane testy końcowe Tygodnia 12", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = PeakGold, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FLAGSHIP_T12_TESTS.forEach { def ->
                        val entries = personalRecords.filter { it.testKey == def.key }
                        val best = entries.maxByOrNull { it.numericValue }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GraphiteElevated)
                                .border(1.dp, if (best != null) PeakGold.copy(alpha = 0.6f) else GraphiteBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(def.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                    Text(def.targetHint, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = best?.valueDisplay ?: "—",
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                        color = if (best != null) PeakGold else TextMuted
                                    )
                                    if (best != null) {
                                        Text(best.dateLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                            }
                            if (entries.isNotEmpty()) {
                                entries.take(3).forEach { pr ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${pr.dateLabel}: ${pr.valueDisplay}" + if (pr.notes.isNotBlank()) " — ${pr.notes}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { viewModel.deletePersonalRecord(pr.id) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Usuń wynik", tint = TextMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { prDialogTest = def },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .testTag("log_pr_${def.key}"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PeakGold)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("ZAPISZ WYNIK PR", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    prDialogTest?.let { def ->
        LogPrDialog(
            def = def,
            onDismiss = { prDialogTest = null },
            onSave = { value, notes ->
                val today = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                val numStr = if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
                viewModel.addPersonalRecord(
                    PersonalRecord(
                        testKey = def.key,
                        testName = def.title,
                        valueDisplay = "$numStr ${def.unit}",
                        numericValue = value,
                        unit = def.unit,
                        dateLabel = today,
                        notes = notes
                    )
                )
                prDialogTest = null
            }
        )
    }
}

@Composable
private fun KpiBox(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GraphiteElevated)
            .border(1.dp, GraphiteBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold), color = accent)
        Text(sub, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun LogPrDialog(
    def: FlagshipTestDef,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var valueText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GraphiteCard,
        title = { Text(def.title, color = PeakGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(def.targetHint, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { valueText = it },
                    label = { Text("Wynik (${def.unit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notatka (np. RIR, chwyt, samopoczucie)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val parsed = valueText.replace(',', '.').toDoubleOrNull()
            Button(
                enabled = parsed != null && parsed > 0.0,
                onClick = { if (parsed != null) onSave(parsed, notes.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = PeakGold, contentColor = TextOnAccent)
            ) {
                Text("Zapisz PR", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj", color = TextSecondary) }
        }
    )
}
