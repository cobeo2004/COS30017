package com.example.assignment2.Model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Represents a car available for rental in the car rental application.
 *
 * This data class contains all the essential information about a car including
 * its specifications, rental details, and current status. The class implements
 * Parcelable to allow efficient passing of Car objects between Android activities.
 *
 * @property name The brand name of the car (e.g., "Toyota", "BMW")
 * @property model The model description of the car (e.g., "Camry 2023", "X5 SUV")
 * @property year The manufacturing year of the car
 * @property rating The average user rating on a scale of 1.0 to 5.0
 * @property kilometres The total distance traveled by the car in kilometers
 * @property dailyCost The rental cost per day in credits
 * @property imageName The resource name for the car's image
 * @property isAvailable Whether the car is currently available for rental
 * @property isFavorite Whether the car has been marked as a favorite by the user
 * @property rentalDetails Optional rental information when the car is currently rented
 *
 * @constructor Creates a new Car instance with the specified properties
 *
 * @see RentalDetails Nested data class for storing rental-specific information
 */
@Parcelize
data class Car(
    val name: String,
    val model: String,
    val year: Int,
    var rating: Float,
    val kilometres: Int,
    val dailyCost: Int,
    val imageName: String,
    var isAvailable: Boolean = true,
    var isFavorite: Boolean = false,
    var rentalDetails: RentalDetails? = null
) : Parcelable {

    /**
     * Represents rental details for a car that has been rented.
     *
     * This nested data class stores all information related to a specific rental
     * transaction including duration, cost, additional features, and customer information.
     * It implements Parcelable to allow passing rental details between activities.
     *
     * @property days The number of days the car is rented for
     * @property totalCost The total cost of the rental in credits
     * @property hasGps Whether GPS navigation was added as an extra feature
     * @property hasChildSeat Whether a child seat was added as an extra feature
     * @property hasInsurance Whether insurance coverage was added as an extra feature
     * @property customerName The name of the customer renting the car
     * @property phoneNumber The phone number of the customer renting the car
     *
     * @constructor Creates a new RentalDetails instance with the specified properties
     */
    @Parcelize
    data class RentalDetails(
        val days: Int,
        val totalCost: Int,
        val hasGps: Boolean,
        val hasChildSeat: Boolean,
        val hasInsurance: Boolean,
        val customerName: String,
        val phoneNumber: String
    ) : Parcelable
}