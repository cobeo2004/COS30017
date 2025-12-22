package com.example.assignment2

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.OnBackPressedCallback
import com.example.assignment2.Controller.RatingController
import com.example.assignment2.Model.Car
import com.example.assignment2.Utils.ThemeManager
import com.google.android.material.textfield.TextInputEditText

/**
 * Rating activity for the car rental application.
 *
 * This activity serves as the post-renting interface for rating the rented car.
 * It allows users to provide a rating and optional feedback for the car.
 * Once the rating is completed, the user will get back to the MainActivity.
 * @see MainActivity
 * @see ThemeManager
 * @see Car
 * @see RatingController
 */
@SuppressLint("SetTextI18n")
class RatingActivity : AppCompatActivity() {

    private lateinit var car: Car
    private lateinit var ratingController: RatingController
    private lateinit var backButton: TextView
    private lateinit var carImage: ImageView
    private lateinit var carName: TextView
    private lateinit var rentalPeriodText: TextView
    private lateinit var totalCostText: TextView
    private lateinit var previousRatingBar: RatingBar
    private lateinit var previousRatingText: TextView
    private lateinit var ratingInputBar: RatingBar
    private lateinit var currentRatingText: TextView
    private lateinit var feedbackEditText: TextInputEditText
    private lateinit var errorContainer: LinearLayout
    private lateinit var errorText: TextView
    private lateinit var skipButton: Button
    private lateinit var submitButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before creating the activity
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rating)

        // Get car data from intent
        car = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("CAR_DATA", Car::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("CAR_DATA")
        } ?: run {
            Toast.makeText(this, "Error: No car data provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Initialize controller
        ratingController = RatingController()

        initializeViews()
        displayCarDetails()
        setupEventListeners()
        setupBackPressedHandler()
    }

    private fun initializeViews() {
        backButton = findViewById(R.id.backButton)
        carImage = findViewById(R.id.carImage)
        carName = findViewById(R.id.carName)
        rentalPeriodText = findViewById(R.id.rentalPeriodText)
        totalCostText = findViewById(R.id.totalCostText)
        previousRatingBar = findViewById(R.id.previousRatingBar)
        previousRatingText = findViewById(R.id.previousRatingText)
        ratingInputBar = findViewById(R.id.ratingInputBar)
        currentRatingText = findViewById(R.id.currentRatingText)
        feedbackEditText = findViewById(R.id.feedbackEditText)
        errorContainer = findViewById(R.id.errorContainer)
        errorText = findViewById(R.id.errorText)
        skipButton = findViewById(R.id.skipButton)
        submitButton = findViewById(R.id.submitButton)
    }

    private fun displayCarDetails() {
        // Set car image
        val imageResId = resources.getIdentifier(car.imageName, "drawable", packageName)
        if (imageResId != 0) {
            carImage.setImageResource(imageResId)
        }

        // Set car details
        carName.text = "${car.name} ${car.model}"

        // Display rental details
        car.rentalDetails?.let { rental ->
            rentalPeriodText.text = ratingController.getRentalPeriodText(rental)
            totalCostText.text = ratingController.getTotalCostText(rental)
        }

        // Display current rating
        previousRatingBar.rating = car.rating
        previousRatingText.text = "(${car.rating}/5)"

        // Initialize current rating display
        updateCurrentRatingDisplay(ratingInputBar.rating)
    }

    private fun setupEventListeners() {
        // Back button
        backButton.setOnClickListener {
            showExitConfirmationDialog()
        }

        // Rating bar change listener
        ratingInputBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) {
                updateCurrentRatingDisplay(rating)
                hideError()
            }
        }

        // Skip button
        skipButton.setOnClickListener {
            skipRating()
        }

        // Submit button
        submitButton.setOnClickListener {
            submitRating()
        }
    }

    private fun updateCurrentRatingDisplay(rating: Float) {
        currentRatingText.text = "Current Rating: ${ratingController.formatRatingDisplay(rating)}"
    }

    private fun showExitConfirmationDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Discard rating?")
            .setMessage("Are you sure you want to go back without submitting your rating? The car will be made available again.")
            .setPositiveButton("Yes") { _, _ ->
                // Make car available again when discarding rating
                val success = ratingController.completeRentalWithoutRating(car)

                Toast.makeText(
                    this,
                    if (success) "Rating discarded. The car is now available again."
                    else "Failed to update car availability.",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun skipRating() {
        // Make car available again without updating rating
        val success = ratingController.completeRentalWithoutRating(car)

        if (success) {
            Toast.makeText(
                this,
                "Rating skipped. Thank you for using our service! The car is now available again.",
                Toast.LENGTH_LONG
            ).show()

            // Set result and finish to return to MainActivity
            val resultIntent = Intent()
            resultIntent.putExtra("RATING_UPDATED", false)
            resultIntent.putExtra("CAR_NAME", car.name)
            setResult(RESULT_OK, resultIntent)
            finish()
        } else {
            showError("Failed to complete rental. Please try again.")
        }
    }

    private fun submitRating() {
        val rating = ratingInputBar.rating

        // Validate that a rating has been provided using controller
        if (!ratingController.validateRating(rating)) {
            showError("Please provide a rating before submitting")
            return
        }

        // Get optional feedback
        // val feedback = feedbackEditText.text?.toString()?.trim() ?: ""

        // Calculate new rating using controller
        val updatedCar = ratingController.updateCarRating(car, rating)

        if (updatedCar != null) {
            // Show success message using controller
            Toast.makeText(
                this,
                ratingController.getSuccessMessage(car.name),
                Toast.LENGTH_LONG
            ).show()

            // Set result and finish
            val resultIntent = Intent()
            resultIntent.putExtra("RATING_UPDATED", true)
            resultIntent.putExtra("CAR_NAME", car.name)
            setResult(RESULT_OK, resultIntent)
            finish()
        } else {
            showError("Failed to update rating. Please try again.")
        }
    }

  private fun showError(message: String) {
        errorContainer.visibility = View.VISIBLE
        errorText.text = message
    }

    private fun hideError() {
        errorContainer.visibility = View.GONE
    }

    private fun setupBackPressedHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitConfirmationDialog()
            }
        })
    }
}