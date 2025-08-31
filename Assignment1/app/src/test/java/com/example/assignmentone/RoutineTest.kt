package com.example.assignmentone

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.assignmentone.core.RoutineCore
import com.example.assignmentone.core.RoutineScoreColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Unit test for the RoutineCore class - to ensure that the RoutineCore is working correctly
 * and that the UI state is updated correctly
 *
 * This unit test is running with [RobolectricTestRunner] to ensure that the [com.example.assignmentone.utils.SimpleLog]
 * could run properly, since the [RoutineCore] depends heavily on the log
 *
 * @property [RoutineCore] routineCore - The routine core to test
 * @property [InstantTaskExecutorRule] instantExecutorRule
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class RoutineTest {
    @get:Rule
    var instantExecutorRule = InstantTaskExecutorRule()

    private val routineCore = RoutineCore()


    @Test
    fun `Initial state is correct`() {
        val uiState = routineCore.routineUiState.value
        assertEquals(0, uiState?.score)
        assertEquals(0, uiState?.elementNumber)
        assertEquals(RoutineScoreColor.BLUE, uiState?.scoreColor)
        assertTrue(uiState?.isPerformEnabled ?: false)
        assertFalse(uiState?.isDeductionEnabled ?: true)
        assertTrue(uiState?.isResetEnabled ?: false)
        assertNull(uiState?.completionMessage)
    }

    @Test
    fun `Perform basic elements increases score by 1`() {
        routineCore.performElement() // Element 1
        assertEquals(1, routineCore.routineUiState.value?.score)
        routineCore.performElement() // Element 2
        assertEquals(2, routineCore.routineUiState.value?.score)
        routineCore.performElement() // Element 3
        assertEquals(3, routineCore.routineUiState.value?.score)
        assertEquals(RoutineScoreColor.BLUE, routineCore.routineUiState.value?.scoreColor)
    }

    @Test
    fun `Perform intermediate elements increases score by 2`() {
        repeat(3) { routineCore.performElement() } // To element 4
        routineCore.performElement() // Element 4, score 3 + 2 = 5
        assertEquals(5, routineCore.routineUiState.value?.score)
        assertEquals(RoutineScoreColor.GREEN, routineCore.routineUiState.value?.scoreColor)
        routineCore.performElement() // Element 5, score 5 + 2 = 7
        assertEquals(7, routineCore.routineUiState.value?.score)
    }

    @Test
    fun `Perform advanced elements increases score by 3`() {
        repeat(7) { routineCore.performElement() } // To element 8
        routineCore.performElement() // Element 8, score (3x1 + 4x2 + 3x1) = 14
        assertEquals(14, routineCore.routineUiState.value?.score)
        assertEquals(RoutineScoreColor.ORANGE, routineCore.routineUiState.value?.scoreColor)
    }

    @Test
    fun `Routine completion state is correct`() {
        repeat(10) { routineCore.performElement() }
        val uiState = routineCore.routineUiState.value
        assertEquals(20, uiState?.score)
        assertEquals(10, uiState?.elementNumber)
        assertFalse(uiState?.isPerformEnabled ?: true)
        assertFalse(uiState?.isDeductionEnabled ?: true)
        assertEquals("Routine complete", uiState?.completionMessage)

        // Performing another element should not change anything
        routineCore.performElement()
        assertEquals(20, routineCore.routineUiState.value?.score)
    }

    @Test
    fun `Apply deduction reduces score by 2`() {
        routineCore.performElement() // Element 1, score 1
        routineCore.performElement() // Element 2, score 2
        routineCore.applyDeduction()
        assertEquals(0, routineCore.routineUiState.value?.score)
        val uiState = routineCore.routineUiState.value
        assertFalse(uiState?.isPerformEnabled ?: true)
        assertFalse(uiState?.isDeductionEnabled ?: true)
    }

    @Test
    fun `Deduction cannot be applied before first element`() {
        val initialScore = routineCore.routineUiState.value?.score
        routineCore.applyDeduction()
        assertEquals(initialScore, routineCore.routineUiState.value?.score)
    }

    @Test
    fun `Score does not go below 0`() {
        routineCore.performElement() // Score 1
        routineCore.applyDeduction() // Score should be 0, not -1
        assertEquals(0, routineCore.routineUiState.value?.score)
    }

    @Test
    fun `Score does not go above 20`() {
        repeat(10) { routineCore.performElement() }
        assertEquals(20, routineCore.routineUiState.value?.score)
        routineCore.performElement() // Try to perform 11th
        assertEquals(20, routineCore.routineUiState.value?.score)
    }

    @Test
    fun `Reset routine restores initial state`() {
        repeat(5) { routineCore.performElement() }
        routineCore.applyDeduction()
        routineCore.resetRoutine()
        val uiState = routineCore.routineUiState.value
        assertEquals(0, uiState?.score)
        assertEquals(0, uiState?.elementNumber)
        assertEquals(RoutineScoreColor.BLUE, uiState?.scoreColor)
        assertTrue(uiState?.isPerformEnabled ?: false)
        assertFalse(uiState?.isDeductionEnabled ?: true)
        assertNull(uiState?.completionMessage)
    }

    @Test
    fun `Get and set routine data works correctly`() {
        repeat(6) { routineCore.performElement() } // score 9, element 7
        val routineData = routineCore.getRoutineData()

        val newRoutineCore = RoutineCore()
        newRoutineCore.setRoutineData(routineData)

        val oldState = routineCore.routineUiState.value
        val newState = newRoutineCore.routineUiState.value

        assertEquals(oldState, newState)
        assertEquals(9, newState?.score)
        assertEquals(6, newState?.elementNumber)
    }

    @Test
    fun `Set routine data restores deduction state`() {
        routineCore.performElement()
        routineCore.performElement()
        routineCore.applyDeduction() // score 0, deductionTaken = true
        val routineData = routineCore.getRoutineData()

        val newRoutineCore = RoutineCore()
        newRoutineCore.setRoutineData(routineData)

        val uiState = newRoutineCore.routineUiState.value
        assertFalse(uiState?.isPerformEnabled ?: true)
        assertFalse(uiState?.isDeductionEnabled ?: true)
    }
}
