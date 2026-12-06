package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HardStyleDatabase
import com.example.data.HardStyleRepository
import com.example.engine.GymAudioEngine
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class AppTab(val label: String) {
    TRAINING("Trening"),
    PLAN_12W("Plan 12T"),
    TIMER("Timer"),
    BUILDER_DB("Kreator & Baza"),
    TONNAGE("Tonaż")
}

data class DualTimerState(
    val mode: TimerMode = TimerMode.NESTED_CYCLE,
    val title: String = "Kontrast PAP (E2:30MOM × 5)",
    val subtitle: String = "Heavy Deadlift 2×32 → Przejście → Double Swing 2×24",
    val linkedSessionId: String? = null,
    val linkedBlockId: String? = null,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val isPreCountdown: Boolean = false,
    val preCountdownSeconds: Int = 3,

    // Outer clock
    val totalRounds: Int = 5,
    val currentRound: Int = 1,
    val cycleDurationSeconds: Int = 150,
    val cycleRemainingSeconds: Int = 150,
    val totalBlockDurationSeconds: Int = 750,
    val totalBlockElapsedSeconds: Int = 0,

    // Inner nested sub-timer
    val baseStages: List<TimerStage> = listOf(
        TimerStage("s1", "A1: Heavy Deadlift 2×32 kg × 5", "Maksymalne napięcie HardStyle", 30, StageType.WORK),
        TimerStage("s2", "Przejście do kul 24 kg", "Przygotuj się do swingu", 25, StageType.TRANSITION),
        TimerStage("s3", "A2: Explosive Double Swing 2×24 kg × 6", "Pełna moc z bioder", 15, StageType.WORK),
        TimerStage("s4", "Przerwa do końca cyklu", "Zegar zewnętrzny 2:30", 80, StageType.REST)
    ),
    val currentRoundStages: List<TimerStage> = listOf(
        TimerStage("s1", "A1: Heavy Deadlift 2×32 kg × 5", "Maksymalne napięcie HardStyle", 30, StageType.WORK),
        TimerStage("s2", "Przejście do kul 24 kg", "Przygotuj się do swingu", 25, StageType.TRANSITION),
        TimerStage("s3", "A2: Explosive Double Swing 2×24 kg × 6", "Pełna moc z bioder", 15, StageType.WORK),
        TimerStage("s4", "Przerwa do końca cyklu", "Zegar zewnętrzny 2:30", 80, StageType.REST)
    ),
    val currentStageIndex: Int = 0,
    val stageRemainingSeconds: Int = 30,
    val bonusRestAddedSeconds: Int = 0,
    val tempoMetronomeEnabled: Boolean = false,

    // EMOM / A+A specific
    val emomWorkWindowSeconds: Int = 12,
    val antiGlycolyticLimitSeconds: Int = 12,
    val alternatingSides: Boolean = true,
    val startRightHand: Boolean = true,
    val emomWorkFinishedThisMinute: Boolean = false,
    val antiGlycolyticWarningActive: Boolean = false,

    // DFW / Ladder specific
    val dfwDurationMinutes: Int = 25,
    val dfwRemainingSeconds: Int = 1500,
    val dfwRungs: List<Int> = listOf(1, 2, 3),
    val dfwLaddersCount: Int = 4,
    val dfwCurrentLadderIdx: Int = 0,
    val dfwCurrentRungIdx: Int = 0,
    val dfwCompletedRungKeys: Set<String> = emptySet(),
    val dfwRestStopwatchSeconds: Int = 0,
    val dfwRestStopwatchActive: Boolean = false,
    val dfwSuggestedRestSeconds: Int = 60,

    // Audio & Haptics
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
) {
    val activeStage: TimerStage?
        get() = currentRoundStages.getOrNull(currentStageIndex)

    val activeStageType: StageType
        get() = when {
            isPreCountdown -> StageType.TRANSITION
            mode == TimerMode.EMOM_AA -> {
                val elapsed = (cycleDurationSeconds - cycleRemainingSeconds).coerceAtLeast(0)
                if (emomWorkFinishedThisMinute) StageType.REST
                else if (antiGlycolyticLimitSeconds > 0 && elapsed > antiGlycolyticLimitSeconds) StageType.TRANSITION
                else if (elapsed < emomWorkWindowSeconds) StageType.WORK
                else StageType.REST
            }
            mode == TimerMode.DFW_LADDER -> {
                if (dfwRestStopwatchActive && dfwRestStopwatchSeconds >= dfwSuggestedRestSeconds) StageType.TRANSITION
                else if (dfwRestStopwatchActive) StageType.REST
                else StageType.WORK
            }
            else -> activeStage?.type ?: StageType.WORK
        }

    val activeHandLabel: String
        get() {
            val isOdd = currentRound % 2 == 1
            val right = if (startRightHand) isOdd else !isOdd
            return if (right) "PRAWA RĘKA" else "LEWA RĘKA"
        }
}

class HardStyleViewModel(application: Application) : AndroidViewModel(application) {

    private val database = HardStyleDatabase.getInstance(application)
    private val repository = HardStyleRepository(database.workoutDao())
    val audioEngine = GymAudioEngine(application)

    val sessions: StateFlow<List<WorkoutSession>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exercises: StateFlow<List<ExerciseLibraryItem>> = repository.exercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timerPresets: StateFlow<List<TimerPreset>> = repository.timerPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personalRecords: StateFlow<List<PersonalRecord>> = repository.personalRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(AppTab.TRAINING)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _activeSessionId = MutableStateFlow("T01_PN")
    val activeSessionId: StateFlow<String> = _activeSessionId.asStateFlow()

    val activeSession: StateFlow<WorkoutSession?> = combine(sessions, activeSessionId) { list, id ->
        list.find { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _timerState = MutableStateFlow(DualTimerState())
    val timerState: StateFlow<DualTimerState> = _timerState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var timerJob: Job? = null

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openSession(sessionId: String, switchToTrainingTab: Boolean = true) {
        _activeSessionId.value = sessionId
        if (switchToTrainingTab) {
            _selectedTab.value = AppTab.TRAINING
        }
    }

    // ==================== SESSION & LIVE EDITING ====================

    fun toggleWarmupItem(sessionId: String, warmupId: String) {
        updateSessionById(sessionId) { session ->
            session.copy(
                warmup = session.warmup.map {
                    if (it.id == warmupId) it.copy(completed = !it.completed) else it
                }
            )
        }
    }

    fun toggleDecompression(sessionId: String) {
        updateSessionById(sessionId) { it.copy(decompressionCompleted = !it.decompressionCompleted) }
    }

    fun toggleSessionCompleted(sessionId: String) {
        updateSessionById(sessionId) { session ->
            val markDone = !session.isCompleted
            val updatedBlocks = if (markDone) {
                session.blocks.map { block ->
                    if (block.blockType == BlockType.LADDER_DENSITY && block.ladderConfig != null) {
                        val allKeys = buildList {
                            for (l in 0 until block.ladderConfig.laddersCount) {
                                for (r in block.ladderConfig.rungs.indices) {
                                    add("${l}_${r}")
                                }
                            }
                        }
                        block.copy(ladderConfig = block.ladderConfig.copy(completedRungKeys = allKeys))
                    } else {
                        val maxSets = block.exercises.maxOfOrNull { it.sets } ?: block.timerConfig.totalRounds
                        block.copy(completedSetsCount = maxSets)
                    }
                }
            } else {
                session.blocks
            }
            session.copy(isCompleted = markDone, blocks = updatedBlocks)
        }
    }

    fun updateSessionNotesAndRpe(sessionId: String, notes: String, rpe: Double) {
        updateSessionById(sessionId) { it.copy(sessionNotes = notes, actualRpe = rpe) }
    }

    fun setBlockCompletedSets(sessionId: String, blockId: String, count: Int) {
        updateSessionById(sessionId) { session ->
            session.copy(
                blocks = session.blocks.map { block ->
                    if (block.id == blockId) block.copy(completedSetsCount = count.coerceAtLeast(0)) else block
                }
            )
        }
    }

    fun toggleLadderRung(sessionId: String, blockId: String, ladderIdx: Int, rungIdx: Int) {
        val key = "${ladderIdx}_${rungIdx}"
        updateSessionById(sessionId) { session ->
            session.copy(
                blocks = session.blocks.map { block ->
                    if (block.id == blockId && block.ladderConfig != null) {
                        val current = block.ladderConfig.completedRungKeys.toMutableList()
                        if (current.contains(key)) current.remove(key) else current.add(key)
                        block.copy(ladderConfig = block.ladderConfig.copy(completedRungKeys = current))
                    } else block
                }
            )
        }
        // Sync timer if linked
        val ts = _timerState.value
        if (ts.linkedSessionId == sessionId && ts.linkedBlockId == blockId) {
            val nextSet = ts.dfwCompletedRungKeys.toMutableSet()
            if (nextSet.contains(key)) nextSet.remove(key) else nextSet.add(key)
            _timerState.value = ts.copy(dfwCompletedRungKeys = nextSet)
        }
    }

    fun updateBlockExercise(sessionId: String, blockId: String, updatedExercise: BlockExercise) {
        updateSessionById(sessionId) { session ->
            session.copy(
                blocks = session.blocks.map { block ->
                    if (block.id == blockId) {
                        val newExercises = block.exercises.map { ex ->
                            if (ex.id == updatedExercise.id) updatedExercise else ex
                        }
                        val maxSets = newExercises.maxOfOrNull { it.sets } ?: block.timerConfig.totalRounds
                        block.copy(
                            exercises = newExercises,
                            timerConfig = if (block.blockType != BlockType.LADDER_DENSITY) {
                                block.timerConfig.copy(totalRounds = maxSets)
                            } else block.timerConfig
                        )
                    } else block
                }
            )
        }
    }

    fun updateLadderConfig(sessionId: String, blockId: String, newLadder: LadderConfig) {
        updateSessionById(sessionId) { session ->
            session.copy(
                blocks = session.blocks.map { block ->
                    if (block.id == blockId) {
                        block.copy(
                            ladderConfig = newLadder,
                            timerConfig = block.timerConfig.copy(
                                blockDurationMinutes = newLadder.durationMinutes,
                                cycleDurationSeconds = newLadder.durationMinutes * 60,
                                totalRounds = newLadder.totalRungSlots,
                                suggestedRestSeconds = newLadder.suggestedRestSeconds
                            )
                        )
                    } else block
                }
            )
        }
    }

    fun addBlockToSession(sessionId: String, newBlock: WorkoutBlock) {
        updateSessionById(sessionId) { session ->
            session.copy(blocks = session.blocks + newBlock)
        }
    }

    fun removeBlockFromSession(sessionId: String, blockId: String) {
        updateSessionById(sessionId) { session ->
            session.copy(blocks = session.blocks.filterNot { it.id == blockId })
        }
    }

    fun saveCustomSession(session: WorkoutSession) {
        viewModelScope.launch {
            repository.saveSession(session)
            _activeSessionId.value = session.id
            _selectedTab.value = AppTab.TRAINING
        }
    }

    fun deleteCustomSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                _activeSessionId.value = "T01_PN"
            }
            _statusMessage.value = "Usunięto własną sesję."
        }
    }

    fun cloneSession(sessionId: String, openAfter: Boolean = true) {
        val source = sessions.value.find { it.id == sessionId } ?: return
        val cloned = deepCloneAsCustom(
            source = source,
            titlePrefix = "Kopia: ",
            badgeLabel = if (source.weekNumber > 0) "KLON T${source.weekNumber}" else "KLON",
            orderOffset = 0
        )
        viewModelScope.launch {
            repository.saveSession(cloned)
            if (openAfter) {
                _activeSessionId.value = cloned.id
                _selectedTab.value = AppTab.TRAINING
            }
            _statusMessage.value = "Sklonowano sesję: ${cloned.title}"
        }
    }

    fun cloneWeek(weekNumber: Int, customPlanName: String) {
        val weekSessions = sessions.value
            .filter { !it.isCustom && it.weekNumber == weekNumber }
            .sortedBy { it.orderIndex }
        if (weekSessions.isEmpty()) return

        val label = customPlanName.trim().ifBlank { "Nowy Cykl (T$weekNumber)" }
        val clonedList = weekSessions.mapIndexed { idx, src ->
            deepCloneAsCustom(
                source = src,
                titlePrefix = "[$label • ${src.dayOfWeek}] ",
                badgeLabel = label.take(18),
                orderOffset = idx
            )
        }
        viewModelScope.launch {
            repository.insertSessions(clonedList)
            _statusMessage.value = "Sklonowano cały Tydzień $weekNumber (${clonedList.size} sesje) do zakładki Własne."
        }
    }

    private fun deepCloneAsCustom(
        source: WorkoutSession,
        titlePrefix: String,
        badgeLabel: String,
        orderOffset: Int
    ): WorkoutSession {
        val newId = "CLONE_${UUID.randomUUID().toString().take(8)}"
        val today = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        val baseOrder = (sessions.value.maxOfOrNull { it.orderIndex } ?: 100) + 1 + orderOffset

        val resetBlocks = source.blocks.mapIndexed { bIdx, b ->
            val newBlockId = "${newId}_b$bIdx"
            b.copy(
                id = newBlockId,
                completedSetsCount = 0,
                ladderConfig = b.ladderConfig?.copy(completedRungKeys = emptyList()),
                exercises = b.exercises.mapIndexed { eIdx, ex ->
                    ex.copy(id = "${newBlockId}_e$eIdx")
                }
            )
        }
        val resetWarmup = source.warmup.mapIndexed { wIdx, w ->
            w.copy(id = "${newId}_w$wIdx", completed = false)
        }

        return source.copy(
            id = newId,
            weekNumber = 0,
            mesocycle = 0,
            dateLabel = today,
            title = "$titlePrefix${source.title}",
            badge = badgeLabel,
            warmup = resetWarmup,
            blocks = resetBlocks,
            decompressionCompleted = false,
            isCompleted = false,
            isCustom = true,
            orderIndex = baseOrder
        )
    }

    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportFullBackupJson()
            onReady(json)
        }
    }

    fun importBackupJson(rawJson: String, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val res = repository.importFullBackupJson(rawJson)
            res.fold(
                onSuccess = { count ->
                    val msg = "Zaimportowano backup ($count sesji, ćwiczenia, timery i rekordy PR)."
                    _statusMessage.value = msg
                    onDone(true, msg)
                },
                onFailure = { err ->
                    val msg = "Błąd importu JSON: ${err.message ?: "nieprawidłowy format"}"
                    _statusMessage.value = msg
                    onDone(false, msg)
                }
            )
        }
    }

    private fun updateSessionById(sessionId: String, transform: (WorkoutSession) -> WorkoutSession) {
        val current = sessions.value.find { it.id == sessionId } ?: return
        val updated = transform(current)
        viewModelScope.launch {
            repository.saveSession(updated)
        }
    }

    // ==================== EXERCISE LIBRARY & PRs ====================

    fun addCustomExercise(item: ExerciseLibraryItem) {
        viewModelScope.launch {
            repository.saveExercise(item)
        }
    }

    fun deleteCustomExercise(id: String) {
        viewModelScope.launch {
            repository.deleteExercise(id)
        }
    }

    fun addPersonalRecord(record: PersonalRecord) {
        viewModelScope.launch {
            repository.addPersonalRecord(record)
        }
    }

    fun deletePersonalRecord(id: Long) {
        viewModelScope.launch {
            repository.deletePersonalRecord(id)
        }
    }

    fun saveTimerPreset(preset: TimerPreset) {
        viewModelScope.launch {
            repository.saveTimerPreset(preset)
        }
    }

    fun deleteTimerPreset(id: String) {
        viewModelScope.launch {
            repository.deleteTimerPreset(id)
        }
    }

    // ==================== DUAL-LAYER TIMER ENGINE ====================

    fun toggleSound() {
        val next = !_timerState.value.soundEnabled
        audioEngine.soundEnabled = next
        _timerState.value = _timerState.value.copy(soundEnabled = next)
    }

    fun toggleVibration() {
        val next = !_timerState.value.vibrationEnabled
        audioEngine.vibrationEnabled = next
        _timerState.value = _timerState.value.copy(vibrationEnabled = next)
    }

    fun toggleTempoMetronome() {
        _timerState.value = _timerState.value.copy(tempoMetronomeEnabled = !_timerState.value.tempoMetronomeEnabled)
    }

    fun swapStartingHand() {
        _timerState.value = _timerState.value.copy(startRightHand = !_timerState.value.startRightHand)
    }

    fun setTimerMode(mode: TimerMode) {
        stopTimerLoop()
        val prev = _timerState.value
        when (mode) {
            TimerMode.NESTED_CYCLE -> {
                val stages = normalizeStagesToCycle(prev.baseStages, prev.cycleDurationSeconds)
                _timerState.value = prev.copy(
                    mode = mode,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    currentRound = 1,
                    cycleRemainingSeconds = prev.cycleDurationSeconds,
                    totalBlockDurationSeconds = prev.cycleDurationSeconds * prev.totalRounds,
                    totalBlockElapsedSeconds = 0,
                    baseStages = stages,
                    currentRoundStages = stages,
                    currentStageIndex = 0,
                    stageRemainingSeconds = stages.firstOrNull()?.durationSeconds ?: 30,
                    bonusRestAddedSeconds = 0
                )
            }
            TimerMode.EMOM_AA -> {
                val rounds = if (prev.totalRounds in 4..30) prev.totalRounds else 12
                _timerState.value = prev.copy(
                    mode = mode,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    totalRounds = rounds,
                    currentRound = 1,
                    cycleDurationSeconds = 60,
                    cycleRemainingSeconds = 60,
                    totalBlockDurationSeconds = rounds * 60,
                    totalBlockElapsedSeconds = 0,
                    emomWorkFinishedThisMinute = false,
                    antiGlycolyticWarningActive = false
                )
            }
            TimerMode.DFW_LADDER -> {
                val secs = prev.dfwDurationMinutes * 60
                _timerState.value = prev.copy(
                    mode = mode,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    dfwRemainingSeconds = secs,
                    dfwRestStopwatchSeconds = 0,
                    dfwRestStopwatchActive = false
                )
            }
            TimerMode.CUSTOM_PRESET -> {
                _timerState.value = prev.copy(mode = mode, isRunning = false, isPreCountdown = false)
            }
        }
    }

    fun updateEmomConfig(rounds: Int, workWindow: Int, aaLimit: Int, alternating: Boolean) {
        stopTimerLoop()
        val r = rounds.coerceIn(1, 60)
        _timerState.value = _timerState.value.copy(
            mode = TimerMode.EMOM_AA,
            isRunning = false,
            isFinished = false,
            totalRounds = r,
            currentRound = 1,
            cycleDurationSeconds = 60,
            cycleRemainingSeconds = 60,
            totalBlockDurationSeconds = r * 60,
            totalBlockElapsedSeconds = 0,
            emomWorkWindowSeconds = workWindow.coerceIn(5, 55),
            antiGlycolyticLimitSeconds = aaLimit.coerceIn(0, 55),
            alternatingSides = alternating,
            emomWorkFinishedThisMinute = false,
            antiGlycolyticWarningActive = false
        )
    }

    fun updateDfwConfig(durationMinutes: Int, rungs: List<Int>, laddersCount: Int, suggestedRest: Int) {
        stopTimerLoop()
        val mins = durationMinutes.coerceIn(5, 60)
        val cleanRungs = if (rungs.isEmpty()) listOf(1, 2, 3) else rungs
        _timerState.value = _timerState.value.copy(
            mode = TimerMode.DFW_LADDER,
            isRunning = false,
            isFinished = false,
            dfwDurationMinutes = mins,
            dfwRemainingSeconds = mins * 60,
            dfwRungs = cleanRungs,
            dfwLaddersCount = laddersCount.coerceIn(1, 25),
            dfwCurrentLadderIdx = 0,
            dfwCurrentRungIdx = 0,
            dfwCompletedRungKeys = emptySet(),
            dfwRestStopwatchSeconds = 0,
            dfwRestStopwatchActive = false,
            dfwSuggestedRestSeconds = suggestedRest.coerceIn(15, 240)
        )
    }

    fun loadPresetIntoTimer(preset: TimerPreset) {
        stopTimerLoop()
        val prev = _timerState.value
        when (preset.mode) {
            TimerMode.NESTED_CYCLE, TimerMode.CUSTOM_PRESET -> {
                val cycle = preset.cycleDurationSeconds.coerceAtLeast(15)
                val stages = normalizeStagesToCycle(preset.stages, cycle)
                _timerState.value = prev.copy(
                    mode = TimerMode.NESTED_CYCLE,
                    title = preset.name,
                    subtitle = preset.description,
                    linkedSessionId = null,
                    linkedBlockId = null,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    totalRounds = preset.totalRounds.coerceAtLeast(1),
                    currentRound = 1,
                    cycleDurationSeconds = cycle,
                    cycleRemainingSeconds = cycle,
                    totalBlockDurationSeconds = cycle * preset.totalRounds.coerceAtLeast(1),
                    totalBlockElapsedSeconds = 0,
                    baseStages = stages,
                    currentRoundStages = stages,
                    currentStageIndex = 0,
                    stageRemainingSeconds = stages.firstOrNull()?.durationSeconds ?: cycle,
                    bonusRestAddedSeconds = 0
                )
            }
            TimerMode.EMOM_AA -> {
                val rounds = preset.totalRounds.coerceAtLeast(1)
                _timerState.value = prev.copy(
                    mode = TimerMode.EMOM_AA,
                    title = preset.name,
                    subtitle = preset.description,
                    linkedSessionId = null,
                    linkedBlockId = null,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    totalRounds = rounds,
                    currentRound = 1,
                    cycleDurationSeconds = 60,
                    cycleRemainingSeconds = 60,
                    totalBlockDurationSeconds = rounds * 60,
                    totalBlockElapsedSeconds = 0,
                    emomWorkWindowSeconds = preset.workWindowSeconds,
                    antiGlycolyticLimitSeconds = preset.antiGlycolyticLimitSeconds,
                    alternatingSides = preset.alternatingSides,
                    emomWorkFinishedThisMinute = false,
                    antiGlycolyticWarningActive = false
                )
            }
            TimerMode.DFW_LADDER -> {
                val mins = preset.blockDurationMinutes.coerceAtLeast(5)
                _timerState.value = prev.copy(
                    mode = TimerMode.DFW_LADDER,
                    title = preset.name,
                    subtitle = preset.description,
                    linkedSessionId = null,
                    linkedBlockId = null,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    dfwDurationMinutes = mins,
                    dfwRemainingSeconds = mins * 60,
                    dfwRungs = preset.ladderRungs.ifEmpty { listOf(1, 2, 3) },
                    dfwLaddersCount = 4,
                    dfwCurrentLadderIdx = 0,
                    dfwCurrentRungIdx = 0,
                    dfwCompletedRungKeys = emptySet(),
                    dfwRestStopwatchSeconds = 0,
                    dfwRestStopwatchActive = false,
                    dfwSuggestedRestSeconds = preset.suggestedRestSeconds
                )
            }
        }
    }

    fun loadBlockIntoTimer(sessionId: String, block: WorkoutBlock) {
        stopTimerLoop()
        val prev = _timerState.value
        val cfg = block.timerConfig
        val exSummary = block.exercises.joinToString(" + ") { "${it.name} ${it.load.formatLabel()}" }

        when (cfg.mode) {
            TimerMode.DFW_LADDER -> {
                val ladder = block.ladderConfig
                val mins = ladder?.durationMinutes ?: cfg.blockDurationMinutes.coerceAtLeast(10)
                val completed = ladder?.completedRungKeys?.toSet() ?: emptySet()
                val rungs = ladder?.rungs ?: listOf(1, 2, 3)
                val laddersCount = ladder?.laddersCount ?: 4
                val (nextL, nextR) = findNextIncompleteRung(rungs, laddersCount, completed)
                _timerState.value = prev.copy(
                    mode = TimerMode.DFW_LADDER,
                    title = "Blok ${block.code}: ${block.title}",
                    subtitle = exSummary,
                    linkedSessionId = sessionId,
                    linkedBlockId = block.id,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    dfwDurationMinutes = mins,
                    dfwRemainingSeconds = mins * 60,
                    dfwRungs = rungs,
                    dfwLaddersCount = laddersCount,
                    dfwCurrentLadderIdx = nextL,
                    dfwCurrentRungIdx = nextR,
                    dfwCompletedRungKeys = completed,
                    dfwRestStopwatchSeconds = 0,
                    dfwRestStopwatchActive = false,
                    dfwSuggestedRestSeconds = ladder?.suggestedRestSeconds ?: cfg.suggestedRestSeconds
                )
            }
            TimerMode.EMOM_AA -> {
                val rounds = cfg.totalRounds.coerceAtLeast(1)
                _timerState.value = prev.copy(
                    mode = TimerMode.EMOM_AA,
                    title = "Blok ${block.code}: ${block.title}",
                    subtitle = exSummary,
                    linkedSessionId = sessionId,
                    linkedBlockId = block.id,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    totalRounds = rounds,
                    currentRound = 1,
                    cycleDurationSeconds = 60,
                    cycleRemainingSeconds = 60,
                    totalBlockDurationSeconds = rounds * 60,
                    totalBlockElapsedSeconds = 0,
                    emomWorkWindowSeconds = cfg.workWindowSeconds,
                    antiGlycolyticLimitSeconds = cfg.antiGlycolyticLimitSeconds,
                    alternatingSides = cfg.alternatingSides,
                    emomWorkFinishedThisMinute = false,
                    antiGlycolyticWarningActive = false
                )
            }
            else -> {
                val cycle = cfg.cycleDurationSeconds.coerceAtLeast(30)
                val rawStages = if (cfg.stages.isNotEmpty()) cfg.stages else buildStagesFromExercises(block, cycle)
                val stages = normalizeStagesToCycle(rawStages, cycle)
                val rounds = cfg.totalRounds.coerceAtLeast(1)
                _timerState.value = prev.copy(
                    mode = TimerMode.NESTED_CYCLE,
                    title = "Blok ${block.code}: ${block.title}",
                    subtitle = exSummary,
                    linkedSessionId = sessionId,
                    linkedBlockId = block.id,
                    isRunning = false,
                    isFinished = false,
                    isPreCountdown = false,
                    totalRounds = rounds,
                    currentRound = 1,
                    cycleDurationSeconds = cycle,
                    cycleRemainingSeconds = cycle,
                    totalBlockDurationSeconds = cycle * rounds,
                    totalBlockElapsedSeconds = 0,
                    baseStages = stages,
                    currentRoundStages = stages,
                    currentStageIndex = 0,
                    stageRemainingSeconds = stages.firstOrNull()?.durationSeconds ?: cycle,
                    bonusRestAddedSeconds = 0,
                    tempoMetronomeEnabled = cfg.tempoMetronome.isNotBlank()
                )
            }
        }
        _selectedTab.value = AppTab.TIMER
    }

    fun loadQuickCountdown(title: String, subtitle: String, durationSeconds: Int) {
        stopTimerLoop()
        val prev = _timerState.value
        val stages = listOf(TimerStage("q1", title, subtitle, durationSeconds, StageType.REST))
        _timerState.value = prev.copy(
            mode = TimerMode.NESTED_CYCLE,
            title = title,
            subtitle = subtitle,
            linkedSessionId = null,
            linkedBlockId = null,
            isRunning = false,
            isFinished = false,
            isPreCountdown = false,
            totalRounds = 1,
            currentRound = 1,
            cycleDurationSeconds = durationSeconds,
            cycleRemainingSeconds = durationSeconds,
            totalBlockDurationSeconds = durationSeconds,
            totalBlockElapsedSeconds = 0,
            baseStages = stages,
            currentRoundStages = stages,
            currentStageIndex = 0,
            stageRemainingSeconds = durationSeconds,
            bonusRestAddedSeconds = 0
        )
        _selectedTab.value = AppTab.TIMER
    }

    fun toggleStartPause() {
        val ts = _timerState.value
        if (ts.isRunning) {
            stopTimerLoop()
            _timerState.value = ts.copy(isRunning = false)
            return
        }
        if (ts.isFinished) {
            resetTimer()
        }
        val current = _timerState.value
        val needsPre = current.totalBlockElapsedSeconds == 0 &&
            (current.mode != TimerMode.DFW_LADDER || current.dfwRemainingSeconds == current.dfwDurationMinutes * 60)

        _timerState.value = current.copy(
            isRunning = true,
            isFinished = false,
            isPreCountdown = needsPre,
            preCountdownSeconds = if (needsPre) 3 else 0
        )
        if (needsPre) {
            audioEngine.playCountdownBeep()
        }
        startTimerLoop()
    }

    fun resetTimer() {
        stopTimerLoop()
        val ts = _timerState.value
        val normalized = normalizeStagesToCycle(ts.baseStages, ts.cycleDurationSeconds)
        _timerState.value = ts.copy(
            isRunning = false,
            isFinished = false,
            isPreCountdown = false,
            preCountdownSeconds = 3,
            currentRound = 1,
            cycleRemainingSeconds = ts.cycleDurationSeconds,
            totalBlockElapsedSeconds = 0,
            currentRoundStages = normalized,
            currentStageIndex = 0,
            stageRemainingSeconds = normalized.firstOrNull()?.durationSeconds ?: ts.cycleDurationSeconds,
            bonusRestAddedSeconds = 0,
            emomWorkFinishedThisMinute = false,
            antiGlycolyticWarningActive = false,
            dfwRemainingSeconds = ts.dfwDurationMinutes * 60,
            dfwRestStopwatchSeconds = 0,
            dfwRestStopwatchActive = false
        )
    }

    /**
     * SMART ADVANCE ("Zakończono wcześniej / Następny etap"):
     * Immediately advances the inner sub-timer to the next stage and adds the saved seconds
     * to the final REST stage of the current round — preserving the fixed outer cycle clock!
     */
    fun smartAdvanceNestedStage() {
        val ts = _timerState.value
        if (ts.mode != TimerMode.NESTED_CYCLE || ts.isPreCountdown || ts.isFinished) return
        val lastIdx = ts.currentRoundStages.lastIndex
        if (lastIdx <= 0 || ts.currentStageIndex >= lastIdx) return

        val savedSeconds = ts.stageRemainingSeconds.coerceAtLeast(0)
        val nextIdx = ts.currentStageIndex + 1
        val updatedStages = ts.currentRoundStages.toMutableList()

        // Find last REST stage (or last stage) to absorb saved seconds so outer cycle stays exact
        val restIdx = updatedStages.indexOfLast { it.type == StageType.REST }.let { if (it >= nextIdx) it else lastIdx }
        val targetStage = updatedStages[restIdx]
        updatedStages[restIdx] = targetStage.copy(durationSeconds = targetStage.durationSeconds + savedSeconds)

        val nextStage = updatedStages[nextIdx]
        playStageCue(nextStage.type)

        _timerState.value = ts.copy(
            currentRoundStages = updatedStages,
            currentStageIndex = nextIdx,
            stageRemainingSeconds = nextStage.durationSeconds,
            bonusRestAddedSeconds = ts.bonusRestAddedSeconds + savedSeconds
        )
    }

    /**
     * In EMOM / A+A mode: user marks work finished early inside the current minute,
     * switching immediately to REST and preventing A+A warning.
     */
    fun finishEmomWorkEarly() {
        val ts = _timerState.value
        if (ts.mode != TimerMode.EMOM_AA || ts.emomWorkFinishedThisMinute) return
        audioEngine.playRestTone()
        _timerState.value = ts.copy(
            emomWorkFinishedThisMinute = true,
            antiGlycolyticWarningActive = false
        )
    }

    /**
     * In DFW / Ladder mode: user taps "UKOŃCZONO SZCZEBEL".
     * Logs the rung immediately to live session tonnage, advances to the next rung,
     * and starts the Rest Stopwatch!
     */
    fun completeCurrentDfwRung() {
        val ts = _timerState.value
        if (ts.mode != TimerMode.DFW_LADDER) return

        val key = "${ts.dfwCurrentLadderIdx}_${ts.dfwCurrentRungIdx}"
        val nextCompleted = ts.dfwCompletedRungKeys + key

        // Sync to Room session if linked
        if (ts.linkedSessionId != null && ts.linkedBlockId != null) {
            updateSessionById(ts.linkedSessionId) { session ->
                session.copy(
                    blocks = session.blocks.map { block ->
                        if (block.id == ts.linkedBlockId && block.ladderConfig != null) {
                            val keys = (block.ladderConfig.completedRungKeys + key).distinct()
                            block.copy(ladderConfig = block.ladderConfig.copy(completedRungKeys = keys))
                        } else block
                    }
                )
            }
        }

        val (nextL, nextR) = findNextIncompleteRung(ts.dfwRungs, ts.dfwLaddersCount, nextCompleted)
        audioEngine.playRestTone()

        _timerState.value = ts.copy(
            dfwCompletedRungKeys = nextCompleted,
            dfwCurrentLadderIdx = nextL,
            dfwCurrentRungIdx = nextR,
            dfwRestStopwatchSeconds = 0,
            dfwRestStopwatchActive = true
        )
    }

    fun startDfwNextRungNow() {
        val ts = _timerState.value
        if (ts.mode != TimerMode.DFW_LADDER) return
        audioEngine.playWorkStartGong()
        _timerState.value = ts.copy(
            dfwRestStopwatchActive = false,
            dfwRestStopwatchSeconds = 0
        )
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val ts = _timerState.value
                if (!ts.isRunning) break

                if (ts.isPreCountdown) {
                    val nextPre = ts.preCountdownSeconds - 1
                    if (nextPre > 0) {
                        audioEngine.playCountdownBeep()
                        _timerState.value = ts.copy(preCountdownSeconds = nextPre)
                    } else {
                        audioEngine.playWorkStartGong()
                        _timerState.value = ts.copy(isPreCountdown = false, preCountdownSeconds = 0)
                    }
                    continue
                }

                when (ts.mode) {
                    TimerMode.NESTED_CYCLE, TimerMode.CUSTOM_PRESET -> tickNestedCycle(ts)
                    TimerMode.EMOM_AA -> tickEmom(ts)
                    TimerMode.DFW_LADDER -> tickDfw(ts)
                }
            }
        }
    }

    private fun tickNestedCycle(ts: DualTimerState) {
        val nextCycleRem = ts.cycleRemainingSeconds - 1
        val nextStageRem = ts.stageRemainingSeconds - 1
        val nextElapsed = ts.totalBlockElapsedSeconds + 1

        if (ts.tempoMetronomeEnabled && ts.activeStage?.type == StageType.WORK && nextStageRem > 3) {
            audioEngine.playMetronomeTick()
        }

        if (nextCycleRem <= 0) {
            // Round finished! Log completed set if linked
            recordLinkedRoundCompleted(ts, ts.currentRound)
            if (ts.currentRound >= ts.totalRounds) {
                audioEngine.playCompleteFanfare()
                stopTimerLoop()
                _timerState.value = ts.copy(
                    isRunning = false,
                    isFinished = true,
                    cycleRemainingSeconds = 0,
                    stageRemainingSeconds = 0,
                    totalBlockElapsedSeconds = nextElapsed
                )
            } else {
                // Start next round cleanly with baseStages
                val nextRound = ts.currentRound + 1
                val freshStages = ts.baseStages
                playStageCue(freshStages.firstOrNull()?.type ?: StageType.WORK)
                _timerState.value = ts.copy(
                    currentRound = nextRound,
                    cycleRemainingSeconds = ts.cycleDurationSeconds,
                    totalBlockElapsedSeconds = nextElapsed,
                    currentRoundStages = freshStages,
                    currentStageIndex = 0,
                    stageRemainingSeconds = freshStages.firstOrNull()?.durationSeconds ?: ts.cycleDurationSeconds,
                    bonusRestAddedSeconds = 0
                )
            }
            return
        }

        if (nextStageRem <= 0) {
            val nextIdx = (ts.currentStageIndex + 1).coerceAtMost(ts.currentRoundStages.lastIndex)
            val nextStage = ts.currentRoundStages[nextIdx]
            playStageCue(nextStage.type)
            _timerState.value = ts.copy(
                cycleRemainingSeconds = nextCycleRem,
                totalBlockElapsedSeconds = nextElapsed,
                currentStageIndex = nextIdx,
                stageRemainingSeconds = nextStage.durationSeconds.coerceAtMost(nextCycleRem)
            )
        } else {
            if (nextStageRem in 1..3) {
                audioEngine.playCountdownBeep()
            }
            _timerState.value = ts.copy(
                cycleRemainingSeconds = nextCycleRem,
                totalBlockElapsedSeconds = nextElapsed,
                stageRemainingSeconds = nextStageRem
            )
        }
    }

    private fun tickEmom(ts: DualTimerState) {
        val nextCycleRem = ts.cycleRemainingSeconds - 1
        val nextElapsed = ts.totalBlockElapsedSeconds + 1
        val elapsedInMinute = ts.cycleDurationSeconds - nextCycleRem

        if (nextCycleRem <= 0) {
            recordLinkedRoundCompleted(ts, ts.currentRound)
            if (ts.currentRound >= ts.totalRounds) {
                audioEngine.playCompleteFanfare()
                stopTimerLoop()
                _timerState.value = ts.copy(
                    isRunning = false,
                    isFinished = true,
                    cycleRemainingSeconds = 0,
                    totalBlockElapsedSeconds = nextElapsed
                )
            } else {
                audioEngine.playWorkStartGong()
                _timerState.value = ts.copy(
                    currentRound = ts.currentRound + 1,
                    cycleRemainingSeconds = ts.cycleDurationSeconds,
                    totalBlockElapsedSeconds = nextElapsed,
                    emomWorkFinishedThisMinute = false,
                    antiGlycolyticWarningActive = false
                )
            }
            return
        }

        var warning = ts.antiGlycolyticWarningActive
        if (!ts.emomWorkFinishedThisMinute && ts.antiGlycolyticLimitSeconds > 0) {
            if (elapsedInMinute == ts.antiGlycolyticLimitSeconds + 1) {
                warning = true
                audioEngine.playAlertWarning()
            }
        } else if (!ts.emomWorkFinishedThisMinute && elapsedInMinute == ts.emomWorkWindowSeconds) {
            audioEngine.playRestTone()
        }

        if (nextCycleRem in 1..3) {
            audioEngine.playCountdownBeep()
        }

        _timerState.value = ts.copy(
            cycleRemainingSeconds = nextCycleRem,
            totalBlockElapsedSeconds = nextElapsed,
            antiGlycolyticWarningActive = warning
        )
    }

    private fun tickDfw(ts: DualTimerState) {
        val nextRem = ts.dfwRemainingSeconds - 1
        val nextRest = if (ts.dfwRestStopwatchActive) ts.dfwRestStopwatchSeconds + 1 else 0

        if (ts.dfwRestStopwatchActive && nextRest == ts.dfwSuggestedRestSeconds) {
            audioEngine.playAlertWarning()
        }

        if (nextRem in 1..3) {
            audioEngine.playCountdownBeep()
        }

        if (nextRem <= 0) {
            audioEngine.playCompleteFanfare()
            stopTimerLoop()
            _timerState.value = ts.copy(
                isRunning = false,
                isFinished = true,
                dfwRemainingSeconds = 0,
                dfwRestStopwatchSeconds = nextRest
            )
        } else {
            _timerState.value = ts.copy(
                dfwRemainingSeconds = nextRem,
                dfwRestStopwatchSeconds = nextRest
            )
        }
    }

    private fun recordLinkedRoundCompleted(ts: DualTimerState, completedRound: Int) {
        val sId = ts.linkedSessionId ?: return
        val bId = ts.linkedBlockId ?: return
        updateSessionById(sId) { session ->
            session.copy(
                blocks = session.blocks.map { block ->
                    if (block.id == bId && block.blockType != BlockType.LADDER_DENSITY) {
                        block.copy(completedSetsCount = maxOf(block.completedSetsCount, completedRound))
                    } else block
                }
            )
        }
    }

    private fun playStageCue(type: StageType) {
        when (type) {
            StageType.WORK -> audioEngine.playWorkStartGong()
            StageType.TRANSITION -> audioEngine.playTransitionDoubleTone()
            StageType.REST -> audioEngine.playRestTone()
        }
    }

    private fun stopTimerLoop() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun normalizeStagesToCycle(stages: List<TimerStage>, cycleSec: Int): List<TimerStage> {
        if (stages.isEmpty()) {
            return listOf(TimerStage("auto_w", "Praca", "", cycleSec, StageType.WORK))
        }
        val mutable = stages.toMutableList()
        val last = mutable.last()
        val sumExceptLast = mutable.dropLast(1).sumOf { it.durationSeconds }
        if (last.type == StageType.REST && sumExceptLast < cycleSec) {
            mutable[mutable.lastIndex] = last.copy(durationSeconds = cycleSec - sumExceptLast)
        } else if (sumExceptLast + last.durationSeconds < cycleSec) {
            mutable.add(
                TimerStage(
                    id = "auto_rest",
                    title = "Przerwa do końca cyklu",
                    subtitle = "Auto-wyliczona z zegara zewnętrznego",
                    durationSeconds = cycleSec - (sumExceptLast + last.durationSeconds),
                    type = StageType.REST
                )
            )
        }
        return mutable
    }

    private fun buildStagesFromExercises(block: WorkoutBlock, cycleSec: Int): List<TimerStage> {
        val list = mutableListOf<TimerStage>()
        block.exercises.forEachIndexed { idx, ex ->
            list.add(
                TimerStage(
                    id = "${block.id}_ex_$idx",
                    title = "${ex.label.ifBlank { "${block.code}${idx + 1}" }}: ${ex.name}",
                    subtitle = "${ex.load.formatLabel()} × ${ex.reps}",
                    durationSeconds = ex.estimatedWorkSeconds.coerceAtLeast(10),
                    type = StageType.WORK
                )
            )
            if (ex.transitionAfterSeconds > 0 && idx < block.exercises.lastIndex) {
                list.add(
                    TimerStage(
                        id = "${block.id}_tr_$idx",
                        title = "Przejście",
                        subtitle = "Przygotuj kolejne ćwiczenie",
                        durationSeconds = ex.transitionAfterSeconds,
                        type = StageType.TRANSITION
                    )
                )
            }
        }
        val used = list.sumOf { it.durationSeconds }
        val rest = (cycleSec - used).coerceAtLeast(15)
        list.add(TimerStage("${block.id}_rest", "Przerwa do końca cyklu", "Regeneracja", rest, StageType.REST))
        return list
    }

    private fun findNextIncompleteRung(rungs: List<Int>, ladders: Int, completed: Set<String>): Pair<Int, Int> {
        for (l in 0 until ladders) {
            for (r in rungs.indices) {
                if (!completed.contains("${l}_${r}")) return l to r
            }
        }
        return (ladders - 1).coerceAtLeast(0) to (rungs.lastIndex).coerceAtLeast(0)
    }

    override fun onCleared() {
        super.onCleared()
        stopTimerLoop()
    }
}
