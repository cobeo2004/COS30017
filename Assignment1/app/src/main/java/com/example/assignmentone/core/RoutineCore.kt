package com.example.assignmentone.core

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.assignmentone.utils.SimpleLog
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/**
 * RoutineCore - Represents the core logic of the routine application that implements
 * [IRoutineCore]
 * @property [Int] score - The score of the routine
 * @property [Int] elementNumber - The number of the current element
 * @property [Boolean] deductionTaken - Whether the deduction has been taken
 * @property [MutableLiveData<RoutineUiState>] _routineUiState - The UI state of the routine
 */
class RoutineCore : IRoutineCore {
    // Init the score of 0
    private var score = 0
    // Init the element number of 0 - Based on the required business logic
    private var elementNumber = 0
    // Init the deduction flag to false - will be used later
    private var deductionTaken = false
    // Init the logger - RoutineCore
    private val log = SimpleLog("RoutineCore")
    // Init the private mutable live data - This will be Mutable for Routine core to update
    // and Immutable for the UI to read
    private val _routineUiState = MutableLiveData<RoutineUiState>()

    // Override the routineUiState by delegating the private mutable live data to expose it as immutable LiveData
    // NOTE: This is supported with Kotlin 1.4+
    override val routineUiState: LiveData<RoutineUiState> by this::_routineUiState

    // For Kotlin < 1.4, we use the normal get() function
    // override val routineUiState: LiveData<RoutineUiState> get() = _routineUiState

    private fun getCurrentLanguage() = Locale.getDefault().language

    // Initialize the routine core - This will be called when the activity is created
    init {
        // Log to the console
        this.log.d("Initializing RoutineCore")
        // Reset the routine to 0
        resetRoutine()
    }

    // Perform the element - This will be called when the "Perform" button is clicked
    override fun performElement() {
        // Ignore if the routine is complete or the deduction has been taken
        if (elementNumber > 10 || deductionTaken) {
            return
        }

        val oldElementNumber = elementNumber
        elementNumber++

        // Look up the points for the current element
        // Element 0-3 -> +1
        // Element 4-7 -> +2
        // Element 8-10 -> +3
        val pointsToAdd = when (elementNumber) {
            in 0..3 -> 1
            in 4..7 -> 2
            in 8..10 -> 3
            else -> 0
        }

        // Update the score and element number
        val oldScore = score
        score = min(20, score + pointsToAdd)
        this.log.d("Perform element $elementNumber. Score changed from $oldScore to $score")
        this.log.d("Element number changed from $oldElementNumber to $elementNumber")

        // Update the UI state - which will update the current UI state with the new values
        updateUiState()
    }

    // Apply the deduction - This will be called when the "Deduction" button is clicked
    override fun applyDeduction() {
        // Ignore if deduction already been taken or not in the allow zone (2-10)
        if (elementNumber <= 0 || elementNumber > 10 || deductionTaken) {
            return
        }

        // Update the score and deduction flag
        val oldScore = score
        score = max(0, score - 2)
        deductionTaken = true

        // Log to the console
        this.log.d("Deduction applied. Score changed from $oldScore to $score. Deduction taken flag set to true.")

        // Update the UI state - which will update the current UI state with the new values
        updateUiState()
    }

    // Reset the routine - This will be called when the "Reset" button is clicked
    override fun resetRoutine() {
        // Log to the console
        this.log.d("Resetting routine.")

        // Reset the score, element and deduction to the initial state
        score = 0
        elementNumber = 0
        deductionTaken = false

        // Update the UI state - which will update the current UI state with the new values
        updateUiState()
    }

    // Return the current floor routine data - This will be called when restore from saveInstanceState
    override fun getRoutineData(): FloorRoutineData {
        return FloorRoutineData(elements = elementNumber, points = score, deductionTaken = deductionTaken)
    }

    // Set the routine data - This will be called when the routine is saved
    override fun setRoutineData(data: FloorRoutineData) {
        // Log to the console
        this.log.d("Restoring routine state: elements=${data.elements}, score=${data.points}, deductionTaken=${data.deductionTaken}")

        // Set the data to local variables
        elementNumber = data.elements
        score = data.points
        deductionTaken = data.deductionTaken
        updateUiState()
    }

    // Get the points for the current element - This will be called when the "Perform" button is clicked and to
    // get the correspond color
    override fun getPointsForCurrentElement(): Int {
        if (elementNumber < 0 || elementNumber > 10) {
            return 0
        }
        return when (elementNumber) {
            in 0..3 -> 1
            in 4..7 -> 2
            in 8..10 -> 3
            else -> 0
        }
    }

    /**
     * Internal function to perform update UI state to the [_routineUiState], which is why I
     * decided to use the [MutableLiveData] for the [RoutineCore] but only using [LiveData] for the
     * UI, since I wanted the [LiveData] to be exposed as **read-only**.
     *
     * @return [Unit]
     */
    private fun updateUiState() {
        // Switch to the correspond color based on the elementNumber
        val scoreColor = when (elementNumber) {
            in 0..3 -> RoutineScoreColor.BLUE
            in 4..7 -> RoutineScoreColor.GREEN
            in 8..10 -> RoutineScoreColor.ORANGE
            else -> RoutineScoreColor.ORANGE // After 10th element, keep orange
        }

        // Check if the routine is complete
        val isRoutineComplete = elementNumber >= 10
        // Perform cannot be taken before the routine is complete.
        val isPerformEnabled = !isRoutineComplete && !deductionTaken
        // Deduction cannot be taken before the first element is completed.
        val isDeductionEnabled = elementNumber >= 1 && !isRoutineComplete && !deductionTaken
        
        // After the 10th element, a message should be displayed indicating the routine is complete.
        // At this point, only the "Reset" button is active.
        val isResetEnabled = true // It's always active. But others are disabled on complete.

        // Completion message is only displayed when the routine is complete.
        var completionMessage: String? = null;

        if(isRoutineComplete) {
            if(getCurrentLanguage() != "vi") {
                completionMessage = "Routine complete!"
            } else {
                completionMessage = "Rèn luyện hoàn thành!"

            }
        }

        // Update the UI state with the new values
        val displayElementNumber = if (isRoutineComplete) 10 else elementNumber

        // Update the current state with the new state
        val newState = RoutineUiState(
            score = score,
            elementNumber = displayElementNumber,
            scoreColor = scoreColor,
            isPerformEnabled = isPerformEnabled,
            isDeductionEnabled = isDeductionEnabled,
            isResetEnabled = isResetEnabled,
            completionMessage = completionMessage
        )
        _routineUiState.value = newState
        this.log.d("UI State updated: $newState")
    }
}
