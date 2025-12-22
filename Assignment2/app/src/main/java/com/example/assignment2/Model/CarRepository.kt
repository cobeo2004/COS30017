package com.example.assignment2.Model

/**
 * Repository class that manages the collection of cars in the car rental application.
 *
 * This singleton object serves as the central data store for all cars in the application.
 * It provides methods for accessing, modifying, and querying the car collection.
 * All data is stored in-memory only.
 *
 * The repository is initialized with five sample cars representing different types
 * of vehicles available for rental.
 *
 * @see Car The data class representing individual cars
 */
object CarRepository {
    private val allCars = mutableListOf<Car>()
    
    init {
        // Initialize with five sample cars
        allCars.addAll(
            listOf(
                Car(
                    name = "Toyota Camry",
                    model = "2023 Sedan",
                    year = 2023,
                    rating = 4.5f,
                    kilometres = 15000,
                    dailyCost = 45,
                    imageName = "camry2023"
                ),
                Car(
                    name = "Honda Civic",
                    model = "2023 Compact",
                    year = 2023,
                    rating = 4.2f,
                    kilometres = 12000,
                    dailyCost = 40,
                    imageName = "civic2023"
                ),
                Car(
                    name = "BMW X5",
                    model = "2022 SUV",
                    year = 2022,
                    rating = 4.8f,
                    kilometres = 22000,
                    dailyCost = 85,
                    imageName = "x52022"
                ),
                Car(
                    name = "Ford Mustang",
                    model = "2023 Sports",
                    year = 2023,
                    rating = 4.7f,
                    kilometres = 8000,
                    dailyCost = 95,
                    imageName = "mustang2023"
                ),
                Car(
                    name = "Mazda CX-5",
                    model = "2023 Crossover",
                    year = 2023,
                    rating = 4.3f,
                    kilometres = 18000,
                    dailyCost = 55,
                    imageName = "cx52023"
                )
            )
        )
    }

    /**
     * Returns a list of all cars in the repository.
     *
     * @return A defensive copy of the list containing all cars
     */
    fun getAllCars(): List<Car> {
        return allCars.toList()
    }

    /**
     * Updates the availability status of a specific car.
     *
     * @param car The car to update (identified by name)
     * @param isAvailable The new availability status
     * @return true if the update was successful, false if the car was not found
     */
    fun updateCarAvailability(car: Car, isAvailable: Boolean): Boolean {
        val carToUpdate = allCars.find { it.name == car.name }
        return carToUpdate?.let {
            it.isAvailable = isAvailable
            true
        } == true
    }
    
    /**
     * Updates the rental details for a specific car.
     *
     * @param car The car to update (identified by name)
     * @param rentalDetails The rental details to set, or null to clear
     * @return true if the update was successful, false if the car was not found
     */
    fun updateCarRentalDetails(car: Car, rentalDetails: Car.RentalDetails?): Boolean {
        val carToUpdate = allCars.find { it.name == car.name }
        return carToUpdate?.let {
            it.rentalDetails = rentalDetails
            true
        } ?: false
    }

    /**
     * Toggles the favorite status of a specific car.
     *
     * @param car The car to toggle (identified by name)
     * @return true if the toggle was successful, false if the car was not found
     */
    fun toggleFavorite(car: Car): Boolean {
        val carToFavorite = allCars.find { it.name == car.name }
        return carToFavorite?.let {
            it.isFavorite = !it.isFavorite
            true
        } ?: false
    }
    
    /**
     * Returns a list of all cars marked as favorites.
     *
     * @return A list containing all favorite cars
     */
    fun getFavoriteCars(): List<Car> {
        return allCars.filter { it.isFavorite }
    }

    /**
     * Searches for cars by name or model.
     *
     * The search is case-insensitive and matches partial strings in both
     * the car name and model fields.
     *
     * @param query The search query string
     * @return A list of cars matching the search criteria
     */
    fun searchCars(query: String): List<Car> {
        return allCars.filter { 
            it.name.contains(query, ignoreCase = true) || 
            it.model.contains(query, ignoreCase = true) 
        }
    }
    
    /**
     * Sorts all cars by rating in descending order (highest to lowest).
     *
     * @return A list of cars sorted by rating, highest rated first
     */
    fun sortCarsByRating(): List<Car> {
        return allCars.sortedByDescending { it.rating }
    }

    /**
     * Sorts all cars by year in descending order (newest to oldest).
     *
     * @return A list of cars sorted by year, newest first
     */
    fun sortCarsByYear(): List<Car> {
        return allCars.sortedByDescending { it.year }
    }

    /**
     * Sorts all cars by daily cost in ascending order (lowest to highest).
     *
     * @return A list of cars sorted by daily cost, cheapest first
     */
    fun sortCarsByCost(): List<Car> {
        return allCars.sortedBy { it.dailyCost }
    }

    /**
     * Updates the rating of a specific car.
     *
     * This method is typically used after a user submits a rating for a rented car.
     *
     * @param car The car to update with the new rating (identified by name)
     * @return true if the update was successful, false if the car was not found
     */
    fun updateCarRating(car: Car): Boolean {
        val carToUpdate = allCars.find { it.name == car.name }
        return carToUpdate?.let {
            it.rating = car.rating
            true
        } ?: false
    }
}