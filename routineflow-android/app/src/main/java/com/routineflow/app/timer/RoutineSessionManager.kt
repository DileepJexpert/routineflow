package com.routineflow.app.timer

import com.routineflow.app.data.RoutineRepository
import com.routineflow.app.data.RoutineStep
import kotlin.math.ceil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class PlayerUiState(
    val routineId: Long,
    val routineName: String,
    val steps: List<RoutineStep>,
    val currentStepIndex: Int = 0,
    val remainingMillis: Long = 0,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false
) {
    val currentStep: RoutineStep? = steps.getOrNull(currentStepIndex)
    val nextStep: RoutineStep? = steps.getOrNull(currentStepIndex + 1)
    val remainingSeconds: Int = ceil(remainingMillis / 1000.0).toInt()
    val remainingFraction: Float = currentStep
        ?.takeIf { it.durationSeconds > 0 }
        ?.let { (remainingMillis.toFloat() / (it.durationSeconds * 1000f)).coerceIn(0f, 1f) }
        ?: 0f
}

/**
 * Single source of truth for the running routine. State lives outside any
 * screen so a session survives navigation, and remaining time is derived from
 * the injected wall clock rather than counted ticks — no drift, and a long
 * doze fast-forwards through every step that actually elapsed.
 */
class RoutineSessionManager(
    private val scope: CoroutineScope,
    private val clock: () -> Long,
    private val repository: RoutineRepository
) {

    private val _state = MutableStateFlow<PlayerUiState?>(null)
    val state: StateFlow<PlayerUiState?> = _state.asStateFlow()

    private var tickerJob: Job? = null

    @Volatile
    private var stepEndsAt = 0L

    fun startIfNeeded(routineId: Long) {
        val current = _state.value
        if (current?.routineId == routineId && !current.isFinished) return
        start(routineId)
    }

    fun start(routineId: Long) {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            val routine = repository.observeRoutine(routineId).filterNotNull().first()
            val steps = routine.orderedSteps
            if (steps.isEmpty()) {
                _state.value = PlayerUiState(
                    routineId = routineId,
                    routineName = routine.routine.name,
                    steps = steps,
                    isFinished = true
                )
                return@launch
            }
            stepEndsAt = clock() + steps.first().durationSeconds * 1000L
            _state.value = PlayerUiState(
                routineId = routineId,
                routineName = routine.routine.name,
                steps = steps,
                remainingMillis = steps.first().durationSeconds * 1000L
            )
            runTicker()
        }
    }

    private suspend fun runTicker() {
        while (true) {
            delay(TICK_MILLIS)
            val state = _state.value ?: return
            if (state.isFinished) return
            if (state.isPaused) continue
            val now = clock()
            if (now < stepEndsAt) {
                _state.value = state.copy(remainingMillis = stepEndsAt - now)
                continue
            }
            var index = state.currentStepIndex
            var endsAt = stepEndsAt
            while (now >= endsAt) {
                index++
                if (index >= state.steps.size) {
                    finish(state)
                    return
                }
                endsAt += state.steps[index].durationSeconds * 1000L
            }
            stepEndsAt = endsAt
            _state.value = state.copy(currentStepIndex = index, remainingMillis = endsAt - now)
        }
    }

    private suspend fun finish(state: PlayerUiState) {
        _state.value = state.copy(
            currentStepIndex = state.steps.lastIndex.coerceAtLeast(0),
            remainingMillis = 0,
            isPaused = false,
            isFinished = true
        )
        repository.recordCompletion(state.routineId)
    }

    fun togglePause() {
        val state = _state.value ?: return
        if (state.isFinished) return
        if (state.isPaused) {
            stepEndsAt = clock() + state.remainingMillis
            _state.value = state.copy(isPaused = false)
        } else {
            _state.value = state.copy(
                isPaused = true,
                remainingMillis = (stepEndsAt - clock()).coerceAtLeast(0)
            )
        }
    }

    fun skipStep() {
        val state = _state.value ?: return
        if (state.isFinished) return
        val next = state.currentStepIndex + 1
        if (next >= state.steps.size) {
            scope.launch { finish(state) }
        } else {
            val durationMillis = state.steps[next].durationSeconds * 1000L
            stepEndsAt = clock() + durationMillis
            _state.value = state.copy(currentStepIndex = next, remainingMillis = durationMillis)
        }
    }

    fun clear() {
        tickerJob?.cancel()
        _state.value = null
    }

    companion object {
        private const val TICK_MILLIS = 250L
    }
}
