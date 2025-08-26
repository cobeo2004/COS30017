package com.example.assignmentone.core

/**
 * Represents the color of the score that matches with the routine element
 * @param RoutineElementType routineElement - The type of the routine element
 */
enum class RoutineScoreColor(val routineElement: RoutineElementType) {
   BLUE(routineElement = RoutineElementType.BASIC),
    GREEN(routineElement = RoutineElementType.INTERMEDIATE),
    ORANGE(routineElement = RoutineElementType.ADVANCED)
}