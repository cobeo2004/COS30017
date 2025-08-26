package com.example.assignmentone.core

/**
 * Represents the UI state of the routine
 * @param Int score - The score of the routine
 * @param Int elementNumber - The number of the current element
 * @param RoutineScoreColor scoreColor - The color of the score
 * @param Boolean isPerformEnabled - Whether the "Perform" button is enabled
 * @param Boolean isDeductionEnabled - Whether the "Deduction" button is enabled
 * @param Boolean isResetEnabled - Whether the "Reset" button is enabled
 * @param String completionMessage - The message to be displayed when the routine is complete
 */
data class RoutineUiState(
    val score: Int = 0,
    val elementNumber: Int = 1,
    val scoreColor: RoutineScoreColor = RoutineScoreColor.BLUE,
    val isPerformEnabled: Boolean = true,
    val isDeductionEnabled: Boolean = false,
    val isResetEnabled: Boolean = true,
    val completionMessage: String? = null
)