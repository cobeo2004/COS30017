package com.example.assignmentone.core

/**
 * Represents the data for the floor routine
 * @param Int elements - The number of elements of the routine in range of 1 to 11
 * @param Int points - The number of points of the routine in range of 0 to 20
 * @param Boolean deductionTaken - Whether the deduction has been taken or not
 */
data class FloorRoutineData (
    val elements: Int,
    val points: Int,
    val deductionTaken: Boolean
) {
    init {
        // Check if the elements and points are in range
        if (this.elements < 1 || this.elements > 11) {
            throw Error("Elements must be between 1 and 11")
        }
        if (this.points < 0 || this.points > 20) {
            throw Error("Points must be between 0 and 20")
        }
    }
}