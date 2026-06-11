package com.routineflow.app.timer

import com.routineflow.app.data.FakeRoutineDao
import com.routineflow.app.data.Routine
import com.routineflow.app.data.RoutineRepository
import com.routineflow.app.data.RoutineStep
import com.routineflow.app.data.RoutineWithSteps
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineSessionManagerTest {

    private fun routine(vararg durationsSeconds: Int): RoutineWithSteps = RoutineWithSteps(
        routine = Routine(id = 1, name = "Test", icon = "⭐", createdAt = 0),
        steps = durationsSeconds.mapIndexed { index, duration ->
            RoutineStep(
                id = index + 1L,
                routineId = 1,
                name = "Step ${index + 1}",
                durationSeconds = duration,
                position = index
            )
        }
    )

    @Test
    fun `counts down by wall clock and advances steps`() = runTest {
        val dao = FakeRoutineDao(routine(60, 120))
        val manager = RoutineSessionManager(
            scope = backgroundScope,
            clock = { testScheduler.currentTime },
            repository = RoutineRepository(dao)
        )

        manager.start(1)
        runCurrent()
        assertEquals(0, manager.state.value!!.currentStepIndex)
        assertEquals(60, manager.state.value!!.remainingSeconds)

        advanceTimeBy(10_000)
        runCurrent()
        assertEquals(50, manager.state.value!!.remainingSeconds)

        advanceTimeBy(50_000)
        runCurrent()
        assertEquals(1, manager.state.value!!.currentStepIndex)
        assertEquals(120, manager.state.value!!.remainingSeconds)

        advanceTimeBy(120_000)
        runCurrent()
        assertTrue(manager.state.value!!.isFinished)
        assertEquals(1, dao.completions.size)
        assertEquals(1L, dao.completions.first().routineId)
    }

    @Test
    fun `pause freezes remaining time and resume continues from it`() = runTest {
        val dao = FakeRoutineDao(routine(60, 120))
        val manager = RoutineSessionManager(
            scope = backgroundScope,
            clock = { testScheduler.currentTime },
            repository = RoutineRepository(dao)
        )

        manager.start(1)
        runCurrent()
        advanceTimeBy(10_000)
        runCurrent()

        manager.togglePause()
        advanceTimeBy(30_000)
        runCurrent()
        assertTrue(manager.state.value!!.isPaused)
        assertEquals(50, manager.state.value!!.remainingSeconds)

        manager.togglePause()
        advanceTimeBy(50_000)
        runCurrent()
        assertFalse(manager.state.value!!.isPaused)
        assertEquals(1, manager.state.value!!.currentStepIndex)
    }

    @Test
    fun `a clock jump larger than a step fast-forwards through elapsed steps`() = runTest {
        val dao = FakeRoutineDao(routine(60, 120, 60))
        var clockOffset = 0L
        val manager = RoutineSessionManager(
            scope = backgroundScope,
            clock = { testScheduler.currentTime + clockOffset },
            repository = RoutineRepository(dao)
        )

        manager.start(1)
        runCurrent()
        advanceTimeBy(10_000)
        runCurrent()

        // Simulate a 130s doze: jumps past the rest of step 1 (50s) and all of
        // step 2 (120s) is not quite reached — lands 80s into step 2.
        clockOffset = 130_000
        advanceTimeBy(250)
        runCurrent()
        val state = manager.state.value!!
        assertEquals(1, state.currentStepIndex)
        assertEquals(40, state.remainingSeconds)
    }

    @Test
    fun `skip on the last step finishes and records a completion`() = runTest {
        val dao = FakeRoutineDao(routine(60, 120))
        val manager = RoutineSessionManager(
            scope = backgroundScope,
            clock = { testScheduler.currentTime },
            repository = RoutineRepository(dao)
        )

        manager.start(1)
        runCurrent()

        manager.skipStep()
        assertEquals(1, manager.state.value!!.currentStepIndex)
        assertEquals(120, manager.state.value!!.remainingSeconds)

        manager.skipStep()
        runCurrent()
        assertTrue(manager.state.value!!.isFinished)
        assertEquals(1, dao.completions.size)
    }

    @Test
    fun `routine with no steps is immediately finished without a completion`() = runTest {
        val dao = FakeRoutineDao(routine())
        val manager = RoutineSessionManager(
            scope = backgroundScope,
            clock = { testScheduler.currentTime },
            repository = RoutineRepository(dao)
        )

        manager.start(1)
        runCurrent()
        assertTrue(manager.state.value!!.isFinished)
        assertEquals(0, dao.completions.size)
    }

    @Test
    fun `startIfNeeded keeps an active session and restarts a finished one`() = runTest {
        val dao = FakeRoutineDao(routine(60, 120))
        val manager = RoutineSessionManager(
            scope = backgroundScope,
            clock = { testScheduler.currentTime },
            repository = RoutineRepository(dao)
        )

        manager.start(1)
        runCurrent()
        advanceTimeBy(10_000)
        runCurrent()

        manager.startIfNeeded(1)
        runCurrent()
        assertEquals(50, manager.state.value!!.remainingSeconds)

        advanceTimeBy(170_000)
        runCurrent()
        assertTrue(manager.state.value!!.isFinished)

        manager.startIfNeeded(1)
        runCurrent()
        assertFalse(manager.state.value!!.isFinished)
        assertEquals(60, manager.state.value!!.remainingSeconds)
    }
}
