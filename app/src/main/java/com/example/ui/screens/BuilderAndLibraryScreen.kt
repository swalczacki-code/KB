package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.engine.TonnageCalculator
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.HardStyleViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private enum class BuilderSubTab(val label: String) {
    LIBRARY("Baza Ćwiczeń"),
    PLAN_CREATOR("Kreator Sesji")
}

@Composable
fun BuilderAndLibraryScreen(
    viewModel: HardStyleViewModel,
    exercises: List<ExerciseLibraryItem>
) {
    var activeSubTab by remember { mutableStateOf(BuilderSubTab.LIBRARY) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Sub-tab switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BuilderSubTab.entries.forEach { tab ->
                val selected = activeSubTab == tab
                Button(
                    onClick = { activeSubTab = tab },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("subtab_${tab.name}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) WorkAmber else GraphiteCard,
                        contentColor = if (selected) TextOnAccent else TextPrimary
                    )
                ) {
                    val count = if (tab == BuilderSubTab.LIBRARY) " (${exercises.size})" else ""
                    Text("${tab.label}$count", fontWeight = FontWeight.Bold)
                }
            }
        }

        when (activeSubTab) {
            BuilderSubTab.LIBRARY -> ExerciseLibraryPane(viewModel = viewModel, exercises = exercises)
            BuilderSubTab.PLAN_CREATOR -> CustomSessionBuilderPane(viewModel = viewModel, exercises = exercises)
        }
    }
}

@Composable
private fun ExerciseLibraryPane(
    viewModel: HardStyleViewModel,
    exercises: List<ExerciseLibraryItem>
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedPattern by remember { mutableStateOf<MovementPattern?>(null) }
    var selectedEquipment by remember { mutableStateOf<EquipmentType?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(exercises, searchQuery, selectedPattern, selectedEquipment) {
        exercises.filter { ex ->
            val qMatch = searchQuery.isBlank() ||
                ex.name.contains(searchQuery, ignoreCase = true) ||
                ex.cues.contains(searchQuery, ignoreCase = true)
            val pMatch = selectedPattern == null || ex.pattern == selectedPattern
            val eMatch = selectedEquipment == null || ex.equipment == selectedEquipment
            qMatch && pMatch && eMatch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "lib_search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Szukaj ćwiczenia lub wskazówki (np. Snatch, Gorilla)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = WorkAmber) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Wyczyść")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exercise_search_input")
                )

                // Equipment filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedEquipment == null,
                        onClick = { selectedEquipment = null },
                        label = { Text("Każdy sprzęt") }
                    )
                    EquipmentType.entries.forEach { eq ->
                        FilterChip(
                            selected = selectedEquipment == eq,
                            onClick = { selectedEquipment = if (selectedEquipment == eq) null else eq },
                            label = { Text(eq.displayPl) }
                        )
                    }
                }

                // Pattern filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedPattern == null,
                        onClick = { selectedPattern = null },
                        label = { Text("Wszystkie wzorce") }
                    )
                    MovementPattern.entries.forEach { pat ->
                        FilterChip(
                            selected = selectedPattern == pat,
                            onClick = { selectedPattern = if (selectedPattern == pat) null else pat },
                            label = { Text(pat.displayPl) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Wyniki: ${filtered.size} / ${exercises.size} ćwiczeń",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("add_custom_exercise_button"),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = WorkAmberContainer,
                            contentColor = WorkAmberBright
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Dodaj własne", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { ex ->
            GymCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(ex.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(ex.pattern.displayPl, WorkAmber)
                            StatusPill(ex.equipment.displayPl, CalisthenicsBlue)
                            StatusPill(ex.category.displayPl, RestTeal)
                            if (ex.isCustom) StatusPill("WŁASNE", PeakGold)
                        }
                        Text(
                            text = ex.cues,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (ex.isCustom) {
                        IconButton(
                            onClick = { viewModel.deleteCustomExercise(ex.id) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Usuń ćwiczenie", tint = TransitionCrimson)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCustomExerciseDialog(
            onDismiss = { showAddDialog = false },
            onSave = { item ->
                viewModel.addCustomExercise(item)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun CustomSessionBuilderPane(
    viewModel: HardStyleViewModel,
    exercises: List<ExerciseLibraryItem>
) {
    val todayLabel = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date()) }
    var sessionTitle by remember { mutableStateOf("Własny Trening HardStyle") }
    var targetRpe by remember { mutableStateOf("RPE 8.5") }
    var blocks by remember { mutableStateOf<List<WorkoutBlock>>(emptyList()) }
    var showAddBlockModal by remember { mutableStateOf(false) }

    val draftSession = remember(sessionTitle, targetRpe, blocks) {
        WorkoutSession(
            id = "DRAFT",
            weekNumber = 0,
            dayOfWeek = "Własny",
            dateLabel = todayLabel,
            mesocycle = 0,
            title = sessionTitle,
            targetRpe = targetRpe,
            badge = "WŁASNY PLAN",
            warmup = listOf(
                WarmupItem("cw1", "Prying Goblet Squat 16 kg", "0:45"),
                WarmupItem("cw2", "KB Halo 16 kg", "5/str."),
                WarmupItem("cw3", "Russian Swing 24 kg", "2×10")
            ),
            blocks = blocks,
            isCustom = true
        )
    }
    val draftTonnage = remember(draftSession) { TonnageCalculator.calculateSession(draftSession) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "creator_meta") {
            GymCard(borderColor = WorkAmber.copy(alpha = 0.5f)) {
                Text("KREATOR NOWEJ SESJI / PLANU", style = MaterialTheme.typography.headlineMedium, color = WorkAmber)
                Text(
                    text = "Łącz wszystkie 4 struktury: Standard Set, Drabiny DFW, Superserie/PAP oraz Łańcuchy/Kompleksy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = sessionTitle,
                    onValueChange = { sessionTitle = it },
                    label = { Text("Nazwa sesji treningowej") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = targetRpe,
                    onValueChange = { targetRpe = it },
                    label = { Text("Docelowe RPE / intensywność") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("PLANOWANY TONAŻ:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(
                        text = TonnageCalculator.formatKg(draftTonnage.plannedTonnageKg),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                        color = WorkAmber
                    )
                }
            }
        }

        items(blocks, key = { it.id }) { block ->
            GymCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill("BLOK ${block.code} • ${block.blockType.displayPl}", CalisthenicsBlue)
                        Spacer(Modifier.height(4.dp))
                        Text(block.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        block.exercises.forEach { ex ->
                            Text(
                                text = "• ${ex.name}: ${ex.load.formatLabel()} (${ex.sets}×${ex.reps})",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = { blocks = blocks.filterNot { it.id == block.id } },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń blok", tint = TransitionCrimson)
                    }
                }
            }
        }

        item(key = "creator_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showAddBlockModal = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("creator_add_block_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkAmber)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("DODAJ BLOK TRENINGOWY (${('A' + blocks.size)})", fontWeight = FontWeight.Bold)
                }

                BigGymButton(
                    text = "ZAPISZ I OTWÓRZ WŁASNĄ SESJĘ",
                    enabled = blocks.isNotEmpty() && sessionTitle.isNotBlank(),
                    onClick = {
                        val finalSession = draftSession.copy(
                            id = "CUSTOM_${UUID.randomUUID().toString().take(8)}",
                            orderIndex = 100 + (System.currentTimeMillis() % 10000).toInt()
                        )
                        viewModel.saveCustomSession(finalSession)
                    },
                    containerColor = RestTeal,
                    contentColor = TextOnAccent,
                    modifier = Modifier.testTag("creator_save_session_button"),
                    icon = { Icon(Icons.Default.Save, contentDescription = null) }
                )
            }
        }
    }

    if (showAddBlockModal) {
        StructuredBlockBuilderDialog(
            code = ('A' + blocks.size).toString(),
            library = exercises,
            onDismiss = { showAddBlockModal = false },
            onAddBlock = { newBlock ->
                blocks = blocks + newBlock
                showAddBlockModal = false
            }
        )
    }
}

@Composable
private fun StructuredBlockBuilderDialog(
    code: String,
    library: List<ExerciseLibraryItem>,
    onDismiss: () -> Unit,
    onAddBlock: (WorkoutBlock) -> Unit
) {
    var blockType by remember { mutableStateOf(BlockType.STANDARD_SET) }
    var title by remember { mutableStateOf("Blok $code") }
    var primaryExName by remember { mutableStateOf("Double Clean & Press") }
    var secondaryExName by remember { mutableStateOf("Double Front Squat") }
    var loadType by remember { mutableStateOf(LoadType.DOUBLE_KB) }
    var weightKg by remember { mutableStateOf("20") }
    var sets by remember { mutableIntStateOf(4) }
    var reps by remember { mutableIntStateOf(6) }
    var cycleSeconds by remember { mutableIntStateOf(150) }
    var ladderPattern by remember { mutableStateOf(listOf(1, 2, 3)) }
    var dfwMinutes by remember { mutableIntStateOf(20) }
    var chainMoves by remember {
        mutableStateOf(
            listOf(
                SubMovement("cm1", "Double Clean", 3),
                SubMovement("cm2", "Double Strict Press", 2),
                SubMovement("cm3", "Double Front Squat", 3)
            )
        )
    }
    var showLibraryPickerForPrimary by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GraphiteCard,
        title = { Text("Konfiguruj Blok $code", color = TextPrimary) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Wybierz strukturę bloku:", style = MaterialTheme.typography.labelSmall, color = WorkAmber)
                    Spacer(Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BlockType.entries.forEach { bt ->
                            FilterChip(
                                selected = blockType == bt,
                                onClick = {
                                    blockType = bt
                                    title = when (bt) {
                                        BlockType.STANDARD_SET -> "Blok Siłowy ($code)"
                                        BlockType.LADDER_DENSITY -> "Drabiny DFW ($dfwMinutes min)"
                                        BlockType.SUPERSET_CIRCUIT_PAP -> "Superseria / PAP (co ${formatClock(cycleSeconds)})"
                                        BlockType.CHAIN_COMPLEX -> "Łańcuch / Kompleks (co ${formatClock(cycleSeconds)})"
                                    }
                                },
                                label = { Text(bt.displayPl) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tytuł bloku") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = primaryExName,
                            onValueChange = { primaryExName = it },
                            label = { Text(if (blockType == BlockType.CHAIN_COMPLEX) "Nazwa kompleksu" else "Ćwiczenie 1") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalIconButton(onClick = { showLibraryPickerForPrimary = !showLibraryPickerForPrimary }) {
                            Icon(Icons.Default.MenuBook, contentDescription = "Wybierz z bazy")
                        }
                    }
                    if (showLibraryPickerForPrimary) {
                        var libSearch by remember { mutableStateOf("") }
                        val matches = remember(library, libSearch) {
                            library.filter {
                                libSearch.isBlank() || it.name.contains(libSearch, ignoreCase = true)
                            }.take(18)
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(GraphiteElevated)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedTextField(
                                value = libSearch,
                                onValueChange = { libSearch = it },
                                placeholder = { Text("Filtruj bazę (${library.size} ćw.)...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            matches.forEach { libEx ->
                                Text(
                                    text = "${libEx.name} (${libEx.equipment.displayPl})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WorkAmberBright,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            primaryExName = libEx.name
                                            loadType = libEx.defaultLoadType
                                            weightKg = libEx.defaultWeightKg.toInt().toString()
                                            showLibraryPickerForPrimary = false
                                        }
                                        .padding(6.dp)
                                )
                            }
                        }
                    }
                }

                if (blockType == BlockType.SUPERSET_CIRCUIT_PAP || blockType == BlockType.LADDER_DENSITY) {
                    item {
                        var showSecPicker by remember { mutableStateOf(false) }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = secondaryExName,
                                onValueChange = { secondaryExName = it },
                                label = { Text("Ćwiczenie 2 (para / triada)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalIconButton(onClick = { showSecPicker = !showSecPicker }) {
                                Icon(Icons.Default.MenuBook, contentDescription = "Wybierz ćwiczenie 2 z bazy")
                            }
                        }
                        if (showSecPicker) {
                            var secSearch by remember { mutableStateOf("") }
                            val matches = remember(library, secSearch) {
                                library.filter {
                                    secSearch.isBlank() || it.name.contains(secSearch, ignoreCase = true)
                                }.take(14)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GraphiteElevated)
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                OutlinedTextField(
                                    value = secSearch,
                                    onValueChange = { secSearch = it },
                                    placeholder = { Text("Szukaj ćwiczenia 2...") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                matches.forEach { libEx ->
                                    Text(
                                        text = "${libEx.name} (${libEx.equipment.displayPl})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RestTeal,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                secondaryExName = libEx.name
                                                showSecPicker = false
                                            }
                                            .padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(LoadType.DOUBLE_KB to "2×KB", LoadType.SINGLE_KB to "1×KB", LoadType.ADDED_WEIGHT to "+kg", LoadType.BODYWEIGHT to "BW").forEach { (lt, lbl) ->
                            FilterChip(selected = loadType == lt, onClick = { loadType = lt }, label = { Text(lbl) })
                        }
                    }
                    if (loadType != LoadType.BODYWEIGHT) {
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { weightKg = it },
                            label = { Text("Ciężar kuli (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (blockType == BlockType.LADDER_DENSITY) {
                    item {
                        StepperRow("Czas bloku (min)", "$dfwMinutes min", { if (dfwMinutes > 5) dfwMinutes -= 5 }, { dfwMinutes += 5 })
                        Spacer(Modifier.height(6.dp))
                        StepperRow("Liczba drabin", "$sets", { if (sets > 1) sets-- }, { sets++ })
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("1-2-3" to listOf(1, 2, 3), "3-2-1" to listOf(3, 2, 1), "1-2-3-4" to listOf(1, 2, 3, 4)).forEach { (lbl, pat) ->
                                FilterChip(selected = ladderPattern == pat, onClick = { ladderPattern = pat }, label = { Text(lbl) })
                            }
                        }
                    }
                } else {
                    item {
                        StepperRow("Liczba serii / rund", "$sets", { if (sets > 1) sets-- }, { sets++ })
                        Spacer(Modifier.height(6.dp))
                        if (blockType != BlockType.CHAIN_COMPLEX) {
                            StepperRow("Powtórzenia", "$reps", { if (reps > 1) reps-- }, { reps++ })
                            Spacer(Modifier.height(6.dp))
                        }
                        StepperRow("Czas cyklu", formatClock(cycleSeconds), { if (cycleSeconds > 60) cycleSeconds -= 30 }, { cycleSeconds += 30 })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = if (loadType == LoadType.BODYWEIGHT) 0.0 else (weightKg.toDoubleOrNull() ?: 20.0)
                    val load = LoadSpec(loadType, w)
                    val id = "cb_${UUID.randomUUID().toString().take(8)}"
                    val block = when (blockType) {
                        BlockType.LADDER_DENSITY -> WorkoutBlock(
                            id = id,
                            code = code,
                            title = title,
                            blockType = blockType,
                            exercises = listOf(
                                BlockExercise("${id}_e1", "${code}1", primaryExName, load, sets, ladderPattern.sum() * sets, category = VolumeCategory.SILA_GORA),
                                BlockExercise("${id}_e2", "${code}2", secondaryExName, load, sets, ladderPattern.sum() * sets, category = VolumeCategory.KOMPLEKSY_NOGI)
                            ),
                            ladderConfig = LadderConfig(ladderPattern, sets, dfwMinutes, 60),
                            timerConfig = BlockTimerConfig(
                                mode = TimerMode.DFW_LADDER,
                                totalRounds = ladderPattern.size * sets,
                                cycleDurationSeconds = dfwMinutes * 60,
                                blockDurationMinutes = dfwMinutes,
                                suggestedRestSeconds = 60
                            )
                        )
                        BlockType.SUPERSET_CIRCUIT_PAP -> WorkoutBlock(
                            id = id,
                            code = code,
                            title = title,
                            blockType = blockType,
                            exercises = listOf(
                                BlockExercise("${id}_e1", "${code}1", primaryExName, load, sets, reps, category = VolumeCategory.SILA_GORA, estimatedWorkSeconds = 30, transitionAfterSeconds = 20),
                                BlockExercise("${id}_e2", "${code}2", secondaryExName, load, sets, reps, category = VolumeCategory.DYNAMIKA, estimatedWorkSeconds = 25)
                            ),
                            timerConfig = BlockTimerConfig(
                                mode = TimerMode.NESTED_CYCLE,
                                totalRounds = sets,
                                cycleDurationSeconds = cycleSeconds,
                                stages = listOf(
                                    TimerStage("${id}_s1", "${code}1: $primaryExName", "${load.formatLabel()} × $reps", 30, StageType.WORK),
                                    TimerStage("${id}_s2", "Przejście", "Przygotuj ${code}2", 20, StageType.TRANSITION),
                                    TimerStage("${id}_s3", "${code}2: $secondaryExName", "${load.formatLabel()} × $reps", 25, StageType.WORK),
                                    TimerStage("${id}_s4", "Przerwa do końca cyklu", "Zegar ${formatClock(cycleSeconds)}", (cycleSeconds - 75).coerceAtLeast(20), StageType.REST)
                                )
                            )
                        )
                        BlockType.CHAIN_COMPLEX -> WorkoutBlock(
                            id = id,
                            code = code,
                            title = title,
                            blockType = blockType,
                            exercises = listOf(
                                BlockExercise("${id}_e1", "${code}1", primaryExName, load, sets, chainMoves.sumOf { it.reps }, category = VolumeCategory.KOMPLEKSY_NOGI, subMovements = chainMoves, estimatedWorkSeconds = 45)
                            ),
                            timerConfig = BlockTimerConfig(
                                mode = TimerMode.NESTED_CYCLE,
                                totalRounds = sets,
                                cycleDurationSeconds = cycleSeconds,
                                stages = listOf(
                                    TimerStage("${id}_s1", primaryExName, chainMoves.joinToString("→") { "${it.reps}×${it.name}" }, 45, StageType.WORK),
                                    TimerStage("${id}_s2", "Przerwa", "Regeneracja", (cycleSeconds - 45).coerceAtLeast(20), StageType.REST)
                                )
                            )
                        )
                        BlockType.STANDARD_SET -> WorkoutBlock(
                            id = id,
                            code = code,
                            title = title,
                            blockType = blockType,
                            exercises = listOf(
                                BlockExercise("${id}_e1", "${code}1", primaryExName, load, sets, reps, category = if (loadType == LoadType.BODYWEIGHT) VolumeCategory.KALISTENIKA_BW else VolumeCategory.SILA_GORA)
                            ),
                            timerConfig = BlockTimerConfig(
                                mode = TimerMode.NESTED_CYCLE,
                                totalRounds = sets,
                                cycleDurationSeconds = cycleSeconds,
                                stages = listOf(
                                    TimerStage("${id}_s1", primaryExName, "${load.formatLabel()} × $reps", 35, StageType.WORK),
                                    TimerStage("${id}_s2", "Przerwa", "Regeneracja", (cycleSeconds - 35).coerceAtLeast(20), StageType.REST)
                                )
                            )
                        )
                    }
                    onAddBlock(block)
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

@Composable
private fun AddCustomExerciseDialog(
    onDismiss: () -> Unit,
    onSave: (ExerciseLibraryItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var pattern by remember { mutableStateOf(MovementPattern.PUSH) }
    var equipment by remember { mutableStateOf(EquipmentType.DOUBLE_KB) }
    var cues by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GraphiteCard,
        title = { Text("Dodaj własne ćwiczenie", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nazwa ćwiczenia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Wzorzec ruchu:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MovementPattern.entries.forEach { p ->
                        FilterChip(selected = pattern == p, onClick = { pattern = p }, label = { Text(p.displayPl) })
                    }
                }
                Text("Sprzęt:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EquipmentType.entries.forEach { eq ->
                        FilterChip(selected = equipment == eq, onClick = { equipment = eq }, label = { Text(eq.displayPl) })
                    }
                }
                OutlinedTextField(
                    value = cues,
                    onValueChange = { cues = it },
                    label = { Text("Wskazówki biomechaniczne (cues)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    val lt = when (equipment) {
                        EquipmentType.SINGLE_KB -> LoadType.SINGLE_KB
                        EquipmentType.DOUBLE_KB -> LoadType.DOUBLE_KB
                        EquipmentType.PULL_UP_BAR, EquipmentType.BODYWEIGHT -> LoadType.BODYWEIGHT
                    }
                    val cat = when (pattern) {
                        MovementPattern.HINGE_BALLISTIC -> VolumeCategory.DYNAMIKA
                        MovementPattern.SQUAT_LEGS, MovementPattern.COMPLEX -> VolumeCategory.KOMPLEKSY_NOGI
                        MovementPattern.CORE_CARRY -> VolumeCategory.CORE
                        else -> if (lt == LoadType.BODYWEIGHT) VolumeCategory.KALISTENIKA_BW else VolumeCategory.SILA_GORA
                    }
                    onSave(
                        ExerciseLibraryItem(
                            id = "custom_ex_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            pattern = pattern,
                            equipment = equipment,
                            defaultLoadType = lt,
                            defaultWeightKg = if (lt == LoadType.BODYWEIGHT) 0.0 else 20.0,
                            category = cat,
                            cues = cues.trim().ifBlank { "Kontrolowana technika HardStyle, pełne napięcie core." },
                            isCustom = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = WorkAmber, contentColor = TextOnAccent)
            ) {
                Text("Zapisz do bazy", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Anuluj", color = TextSecondary) }
        }
    )
}
