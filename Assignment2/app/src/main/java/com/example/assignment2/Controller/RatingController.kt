package com.example.assignment2.Controller

import com.example.assignment2.Model.Car.RentalDetails
import com.example.assignment2.Model.Car
import com.example.assignment2.Model.CarRepository
/**
 * Controller for handling rating activity business logic and car rating management.
 *
 * This class manages the post-rental rating process including:
 * - Updating car ratings based on user feedback
 * - Validating rating inputs
 * - Managing car availability after rental completion
 * - Formatting rating displays for UI presentation
 * - Handling rating-related error scenarios
 *
 * The controller ensures that ratings are properly calculated and that cars
 * are returned to available status after the rating process is complete.
 */
class RatingController {

    /**
     * Updates the car's rating and makes it available again after rental completion.
     */
    fun updateCarRating(car: Car, newRating: Float): Car? {
        return try {
            // Simple average calculation for demonstration
            // In a real app, you might want to store individual ratings and calculate a weighted average
            val updatedRating = ((car.rating + newRating) / 2).coerceIn(1.0f, 5.0f)

            // Create updated car with new rating and make it available again
            val updatedCar = car.copy(
                rating = updatedRating,
                isAvailable = true, // Make car available again after rating
                rentalDetails = null // Clear rental details
            )

            // Update in repository
            val ratingSuccess = CarRepository.updateCarRating(updatedCar)
            val availabilitySuccess = CarRepository.updateCarAvailability(updatedCar, true)

            if (ratingSuccess && availabilitySuccess) updatedCar else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Makes the car available again after rental completion without updating rating.
     * This is used when the user skips or cancels the rating process.
     */
    fun completeRentalWithoutRating(car: Car): Boolean {
        return try {
            // Update car availability and clear rental details
            val availabilitySuccess = CarRepository.updateCarAvailability(car, true)
            val rentalDetailsSuccess = CarRepository.updateCarRentalDetails(car, null)

            availabilitySuccess && rentalDetailsSuccess
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Validates that a rating has been provided (rating must be greater than 0).
     */
    fun validateRating(rating: Float): Boolean {
        return rating > 0f
    }

    /**
     * Formats the rating display with stars.
     */
    fun formatRatingDisplay(rating: Float): String {
        val stars = when (rating.toInt()) {
            0 -> "☆☆☆☆☆"
            1 -> "★☆☆☆☆"
            2 -> "★★☆☆☆"
            3 -> "★★★☆☆"
            4 -> "★★★★☆"
            5 -> "★★★★★"
            else -> "☆☆☆☆☆"
        }
        return "$stars ($rating/5.0)"
    }

    /**
     * Generates a success message for rating submission.
     */
    fun getSuccessMessage(carName: String): String {
        return "Thank you for your feedback! Rating updated successfully."
    }

    /**
     * Gets rental period text for display.
     */
    fun getRentalPeriodText(rentalDetails: RentalDetails): String {
        return "Rental Period: ${rentalDetails.days} days"
    }

    /**
     * Gets total cost text for display.
     */
    fun getTotalCostText(rentalDetails: RentalDetails): String {
        return "Total Cost: ${rentalDetails.totalCost} Credits"
    }
}