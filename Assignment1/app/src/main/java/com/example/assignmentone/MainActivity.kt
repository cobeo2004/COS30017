package com.example.assignmentone

import android.graphics.Color
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.assignmentone.core.FloorRoutineData
import com.example.assignmentone.core.IRoutineCore
import com.example.assignmentone.core.RoutineCore
import com.example.assignmentone.core.RoutineScoreColor
import com.example.assignmentone.utils.SimpleLog
import java.util.Locale

class MainActivity : AppCompatActivity() {
    // IRoutineCore - Will be init with the RoutineCore later on
    private lateinit var routineCore: IRoutineCore

    // Late init variables for buttons and texts in activity
    private lateinit var scoreTextView: TextView
    private lateinit var elementTextView: TextView
    private lateinit var performButton: Button
    private lateinit var deductionButton: Button
    private lateinit var resetButton: Button

    // Simple logger - A wrapper around core.android.util
    private val log = SimpleLog("MainActivity")

    private fun getCurrentLanguage() = Locale.getDefault().language

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Init routine core on create
        routineCore = RoutineCore()

        // Assign all components into the previously declared var
        scoreTextView = findViewById<TextView>(R.id.score_view)
        elementTextView = findViewById<TextView>(R.id.element_view)
        performButton = findViewById<Button>(R.id.perform_button)
        deductionButton = findViewById<Button>(R.id.deduction_button)
        resetButton = findViewById<Button>(R.id.reset_button)

        // If savedInstanceState is not null, for e.g. if the user rotates the device,
        // the devices will save all the states inside the application using the override
        // onSaveInstanceState, which is defined below
        if (savedInstanceState != null) {
            // Get the saved results for element, deduction and score
            val elements = savedInstanceState.getInt("elementNumber")
            val score = savedInstanceState.getInt("score")
            val deductionTaken = savedInstanceState.getBoolean("deductionTaken")
            // Set the achieved state into the RoutineCore class to persist states
            routineCore.setRoutineData(FloorRoutineData(elements, score, deductionTaken))
            log.d("Restored routine state: elements=$elements, score=$score, deductionTaken=$deductionTaken")
        }

        // Bounce animation for button on click
        // https://developer.android.com/guide/topics/resources/animation-resource
        val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.button_click)

        // When perform button is clicked
        performButton.setOnClickListener {
            // Start the bounce animation on the button
            it.startAnimation(bounceAnim)
            // Log to the console
            log.d("Perform button clicked")
            // Get the points for the current element
            val points = routineCore.getPointsForCurrentElement()
            // Perform the element
            routineCore.performElement()
            // Make toast to show the performed points
            val textToShow = if (getCurrentLanguage() != "vi") "Performed! +${points}pts" else "Thực hiện! +${points}đt"
            Toast.makeText(this, textToShow , Toast.LENGTH_SHORT).show()

        }

        // When deduction button is clicked
        deductionButton.setOnClickListener {
            // Also start the bounce animation
            it.startAnimation(bounceAnim)
            // Log to the console
            log.d("Deduction button clicked")
            // Perform the deduction
            routineCore.applyDeduction()
            // Make toast to show the deducted points
            val textToShow = if (getCurrentLanguage() != "vi") "Deducted! -2pts" else "Giảm! -2đt"
            Toast.makeText(this, textToShow, Toast.LENGTH_SHORT).show()
        }

        // When reset button is clicked
        resetButton.setOnClickListener {
            // Also start the bounce animation
            it.startAnimation(bounceAnim)
            // Log to the console
            log.d("Reset button clicked")
            // Perform reset routine
            routineCore.resetRoutine()
            // Make toast to show the reset message
            val textToShow = if (getCurrentLanguage() != "vi") "Reset!" else "Làm lại!"
            Toast.makeText(this, textToShow, Toast.LENGTH_SHORT).show()
        }

        // Observe the UI state from RoutineCore
        routineCore.routineUiState.observe(this) { state ->
            // Set text state for the score and element
            scoreTextView.text = "${state.score}"
            elementTextView.text = if (getCurrentLanguage() != "vi") "Element: ${state.elementNumber}" else "Phần: ${state.elementNumber}"

            // Set the background color based on the score color controlled by the UI State
            val color = when (state.scoreColor) {
                RoutineScoreColor.BLUE -> Color.BLUE
                RoutineScoreColor.GREEN -> Color.GREEN
                RoutineScoreColor.ORANGE -> Color.rgb(255, 165, 0) // Orange
            }

            // Set all text colors to be the same as routine color
            scoreTextView.setTextColor(color)

            // Mute the buttons based on the UI State
            performButton.isEnabled = state.isPerformEnabled
            deductionButton.isEnabled = state.isDeductionEnabled
            resetButton.isEnabled = state.isResetEnabled

            // Show the completion message if it's not null
            state.completionMessage?.let {
                if (it.isNotEmpty() && it != "null") {
                     Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    // What to do when an instance state is saved
    // eg. Rotate the screen
    override fun onSaveInstanceState(outState: Bundle) {
        // Log to the console
        log.d("Saving routine state")
        // Inherits from the base class - maybe save the system instance ?
        super.onSaveInstanceState(outState)
        // Get the data from the routine core
        val data = routineCore.getRoutineData()
        // Persist the data into the bundle
        outState.putInt("elementNumber", data.elements)
        outState.putInt("score", data.points)
        outState.putBoolean("deductionTaken", data.deductionTaken)
        // Log the saved instance state
        log.d("Saved routine state: elements=${data.elements}, score=${data.points}, deductionTaken=${data.deductionTaken}")
    }
}