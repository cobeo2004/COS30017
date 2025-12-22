package com.example.assignment2.Controller

import com.example.assignment2.Model.Car
import com.example.assignment2.Model.CarRepository
import com.example.assignment2.Model.CreditManager

/**
 * Controller for managing car rental operations and business logic.
 *
 * This class handles all rental-related functionality including:
 * - Processing rental bookings with validation
 * - Managing credit transactions and limits
 * - Handling booking cancellations and refunds
 * - Calculating rental costs with additional features
 * - Form validation and error handling
 *
 * The controller ensures that all rental operations comply with business rules
 * such as credit limits (max 400 per rental) and availability constraints.
 */
class RentController {
    
    /**
     * Process a rental booking for a car with the given details
     * @param car The car to rent
     * @param days Rental duration in days
     * @param hasGps Whether GPS navigation is included
     * @param hasChildSeat Whether child seat is included
     * @param hasInsurance Whether insurance is included
     * @param customerName Customer's name
     * @param phoneNumber Customer's phone number
     * @return Pair<Boolean, String> - (success: Boolean, message: String)
     */
    fun processRental(
        car: Car,
        days: Int,
        hasGps: Boolean,
        hasChildSeat: Boolean,
        hasInsurance: Boolean,
        customerName: String,
        phoneNumber: String
    ): Pair<Boolean, String> {
        // Calculate total cost
        val baseRate = car.dailyCost * days
        var additionalCosts = 0

        if (hasGps) additionalCosts += 5 * days
        if (hasChildSeat) additionalCosts += 3 * days
        if (hasInsurance) additionalCosts += 10 * days

        val totalCost = baseRate + additionalCosts

        // Check credit limit (max 400 per rental)
        if (totalCost > 400) {
            return Pair(false, "Rental cost cannot exceed 400 credits (current: $totalCost)")
        }

        // Check if user has sufficient credits
        if (totalCost > CreditManager.getCurrentBalance()) {
            return Pair(false, "Insufficient credits. You need $totalCost credits but only have ${CreditManager.getCurrentBalance()}")
        }

        // Deduct credits and process rental
        return if (CreditManager.deductCredits(totalCost)) {
            // Store rental details in the car object
            val rentalDetails = Car.RentalDetails(
                days = days,
                totalCost = totalCost,
                hasGps = hasGps,
                hasChildSeat = hasChildSeat,
                hasInsurance = hasInsurance,
                customerName = customerName,
                phoneNumber = phoneNumber
            )
            
            // Mark car as unavailable and store rental details
            val availabilityUpdated = CarRepository.updateCarAvailability(car, false)
            val rentalDetailsUpdated = CarRepository.updateCarRentalDetails(car, rentalDetails)
            
            if (availabilityUpdated && rentalDetailsUpdated) {
                Pair(true, "Rental confirmed! $totalCost credits deducted from your balance.")
            } else {
                // Refund credits if car update failed
                CreditManager.addCredits(totalCost)
                Pair(false, "Failed to update car status. Please try again.")
            }
        } else {
            Pair(false, "Failed to process payment. Please try again.")
        }
    }
    
    /**
     * Cancel a booking and refund credits
     * @param car The car to cancel booking for
     * @return Pair<Boolean, String> - (success: Boolean, message: String)
     */
    fun cancelBooking(car: Car): Pair<Boolean, String> {
        // Get rental details for credit refund
        val rentalDetails = car.rentalDetails
        val refundAmount = rentalDetails?.totalCost ?: 0
        
        // Mark car as available again and clear rental details
        val availabilityUpdated = CarRepository.updateCarAvailability(car, true)
        val rentalDetailsCleared = CarRepository.updateCarRentalDetails(car, null)
        
        return if (availabilityUpdated && rentalDetailsCleared) {
            // Refund credits
            if (refundAmount > 0) {
                CreditManager.addCredits(refundAmount)
                Pair(true, "Booking cancelled successfully! $refundAmount credits refunded.")
            } else {
                Pair(true, "Booking cancelled successfully! Car is now available.")
            }
        } else {
            Pair(false, "Failed to cancel booking. Please try again.")
        }
    }
    
    /**
     * Get booking status information for a car
     * @param car The car to check booking status for
     * @return String with detailed booking information
     */
    fun getBookingStatusInfo(car: Car): String {
        return if (!car.isAvailable) {
            val rentalDetails = car.rentalDetails
            if (rentalDetails != null) {
                val features = mutableListOf<String>()
                if (rentalDetails.hasGps) features.add("GPS")
                if (rentalDetails.hasChildSeat) features.add("Child Seat")
                if (rentalDetails.hasInsurance) features.add("Insurance")
                
                val featuresText = if (features.isNotEmpty()) {
                    " (${features.joinToString(", ")})"
                } else {
                    ""
                }
                
                "You have booked this car\n" +
                "Duration: ${rentalDetails.days} days$featuresText\n" +
                "Cost: ${rentalDetails.totalCost} credits\n" +
                "Customer: ${rentalDetails.customerName}\n" +
                "Phone Number: ${rentalDetails.phoneNumber}"
            } else {
                "You have booked this car"
            }
        } else {
            ""
        }
    }
    
    /**
     * Calculate rental cost breakdown
     * @param car The car to calculate for
     * @param days Rental duration in days
     * @param hasGps Whether GPS navigation is included
     * @param hasChildSeat Whether child seat is included
     * @param hasInsurance Whether insurance is included
     * @return Map<String, Int> with cost breakdown
     */
    fun calculateCostBreakdown(
        car: Car,
        days: Int,
        hasGps: Boolean,
        hasChildSeat: Boolean,
        hasInsurance: Boolean
    ): Map<String, Int> {
        val baseRate = car.dailyCost * days
        
        val gpsRate = if (hasGps) 5 * days else 0
        val childSeatRate = if (hasChildSeat) 3 * days else 0
        val insuranceRate = if (hasInsurance) 10 * days else 0
        
        val total = baseRate + gpsRate + childSeatRate + insuranceRate
        
        return mapOf(
            "baseRate" to baseRate,
            "gpsRate" to gpsRate,
            "childSeatRate" to childSeatRate,
            "insuranceRate" to insuranceRate,
            "total" to total
        )
    }
    
    /**
     * Validate rental form data
     * @param customerName Customer's name
     * @param phoneNumber Customer's phone number
     * @param days Rental duration in days
     * @param car The car to rent
     * @param hasGps Whether GPS navigation is included
     * @param hasChildSeat Whether child seat is included
     * @param hasInsurance Whether insurance is included
     * @return Pair<Boolean, String> - (isValid: Boolean, errorMessage: String)
     */
    fun validateRentalForm(
        customerName: String,
        phoneNumber: String,
        days: Int,
        car: Car,
        hasGps: Boolean,
        hasChildSeat: Boolean,
        hasInsurance: Boolean
    ): Pair<Boolean, String> {
        // Check required fields
        if (customerName.trim().isEmpty()) {
            return Pair(false, "Customer name is required")
        }

        if (phoneNumber.trim().isEmpty()) {
            return Pair(false, "Phone number is required")
        }

        // Validate phone number format (max 10 digits)
        val cleanPhone = phoneNumber.replace(Regex("[^0-9]"), "")
        if (cleanPhone.length > 10) {
            return Pair(false, "Phone number cannot exceed 10 digits")
        }
        if (cleanPhone.isEmpty()) {
            return Pair(false, "Phone number must contain at least 1 digit")
        }

        // Check minimum rental duration
        if (days < 1) {
            return Pair(false, "Rental duration must be at least 1 day")
        }

        // Calculate total cost for validation
        val baseRate = car.dailyCost * days
        var additionalCosts = 0

        if (hasGps) additionalCosts += 5 * days
        if (hasChildSeat) additionalCosts += 3 * days
        if (hasInsurance) additionalCosts += 10 * days

        val totalCost = baseRate + additionalCosts

        // Check credit limit (max 400 per rental)
        if (totalCost > 400) {
            return Pair(false, "Rental cost cannot exceed 400 credits (current: $totalCost)")
        }

        // Check if user has sufficient credits
        if (totalCost > CreditManager.getCurrentBalance()) {
            return Pair(false, "Insufficient credits. You need $totalCost credits but only have ${CreditManager.getCurrentBalance()}")
        }

        return Pair(true, "")
    }
}