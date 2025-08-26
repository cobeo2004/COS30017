package com.example.assignmentone.core

import androidx.lifecycle.LiveData

/**
 * Internal interface that the RoutineCore class to be implemented, which represents the
 * core logic of the routine application.
 */
interface IRoutineCore {
    /**
     * Represents the current state of the data, using [LiveData] so that the UI can be observed
     * in real time
     * @see [Android LiveData](https://developer.android.com/topic/libraries/architecture/livedata)
     */
    val routineUiState: LiveData<RoutineUiState>

    /**
     * Performs the current element of the routine
     * @return [Unit]
     */
    fun performElement()

    /**
     * Applies the deduction for the current element of the routine
     * @return [Unit]
     */
    fun applyDeduction()

    /**
     * Resets the routine to the initial state
     * @return [Unit]
     */
    fun resetRoutine()

    /**
     * Get the current routine data
     * @return [FloorRoutineData]
     */
    fun getRoutineData(): FloorRoutineData

    /**
     * Set the routine data
     * @param FloorRoutineData The floor routine data
     */
    fun setRoutineData(data: FloorRoutineData)
    /**
     * Get the points for the current element
     * @return [Int]
     */
    fun getPointsForCurrentElement(): Int
}