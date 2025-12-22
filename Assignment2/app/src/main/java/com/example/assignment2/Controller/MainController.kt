package com.example.assignment2.Controller

import com.example.assignment2.Model.Car
import com.example.assignment2.Model.CarRepository
import com.example.assignment2.Model.CreditManager

/**
 * Controller for managing the main activity's business logic and data operations.
 *
 * This class handles all the core functionality of the main screen including:
 * - Car navigation (previous/next)
 * - Search and filtering
 * - Sorting operations
 * - Favorites management
 * - Available/rented car toggling
 * - Credit balance display
 *
 * The controller acts as an intermediary between the UI layer and the data models,
 * providing a clean separation of concerns.
 */
class MainController {

    private var currentCarIndex = 0
    private var allCars = listOf<Car>()
    private var displayedCars = listOf<Car>()
    private var currentSearchQuery = ""
    private var showAvailableOnly = true

    /**
     * Initializes the controller with fresh data from the repository.
     *
     * This method should be called when the main activity is first created
     * to load the initial car data and set up the display state.
     */
    fun initialize() {
        loadCarData()
    }



    /**
     * Loads car data from the repository and applies current filters.
     */
    private fun loadCarData() {
        allCars = CarRepository.getAllCars()
        filterCarsByAvailability()
        currentCarIndex = 0
    }

    /**
     * Returns the current car data for display.
     *
     * @return The current Car object, or null if no cars are available
     */
    fun getCurrentCarData(): Car? {
        return if (displayedCars.isNotEmpty() && currentCarIndex in displayedCars.indices) {
            displayedCars[currentCarIndex]
        } else {
            null
        }
    }

    /**
     * Returns the navigation state for previous/next buttons.
     *
     * @return A Pair where first element indicates if previous is available,
     *         second element indicates if next is available
     */
    fun getNavigationState(): Pair<Boolean, Boolean> {
        return Pair(currentCarIndex > 0, currentCarIndex < displayedCars.size - 1)
    }

    /**
     * Returns the formatted credit balance text for display.
     *
     * @return A string containing the credit balance with emoji prefix
     */
    fun getCreditBalanceText(): String {
        return "💰 Credits: ${CreditManager.getCurrentBalance()}"
    }

    /**
     * Returns a list of all favorite cars.
     *
     * @return A list containing all cars marked as favorites
     */
    fun getFavoriteCars(): List<Car> {
        return CarRepository.getFavoriteCars()
    }

    /**
     * Navigates to the previous car in the list.
     *
     * @return true if navigation was successful, false if already at the first car
     */
    fun goToPreviousCar(): Boolean {
        return if (currentCarIndex > 0) {
            currentCarIndex--
            true
        } else {
            false
        }
    }

    /**
     * Navigates to the next car in the list.
     *
     * @return true if navigation was successful, false if already at the last car
     */
    fun goToNextCar(): Boolean {
        return if (currentCarIndex < displayedCars.size - 1) {
            currentCarIndex++
            true
        } else {
            false
        }
    }

    /**
     * Returns the current car object.
     *
     * @return The current Car object, or null if no cars are available
     */
    fun getCurrentCar(): Car? {
        return if (displayedCars.isNotEmpty() && currentCarIndex in displayedCars.indices) {
            displayedCars[currentCarIndex]
        } else {
            null
        }
    }

    /**
     * Searches for cars by name or model and updates the display.
     *
     * @param query The search query string
     */
    fun searchCars(query: String) {
        currentSearchQuery = query
        filterCars()
    }

    private fun filterCars() {
        var baseCars = if (currentSearchQuery.isEmpty()) {
            allCars
        } else {
            CarRepository.searchCars(currentSearchQuery)
        }
        
        // Apply availability filter
        displayedCars = baseCars.filter { 
            if (showAvailableOnly) it.isAvailable else !it.isAvailable 
        }.toMutableList()
        
        currentCarIndex = 0
    }

    // Sort methods
    fun sortCars(sortOption: String) {
        var sortedCars = when (sortOption) {
            "Rating (High to Low)" -> CarRepository.sortCarsByRating()
            "Year (Newest to Oldest)" -> CarRepository.sortCarsByYear()
            "Cost (Low to High)" -> CarRepository.sortCarsByCost()
            else -> displayedCars
        }
        
        // Apply search filter after sorting
        if (currentSearchQuery.isNotEmpty()) {
            sortedCars = sortedCars.filter { 
                it.name.contains(currentSearchQuery, ignoreCase = true) || 
                it.model.contains(currentSearchQuery, ignoreCase = true) 
            }
        }
        
        // Apply availability filter
        displayedCars = sortedCars.filter { 
            if (showAvailableOnly) it.isAvailable else !it.isAvailable 
        }.toMutableList()
        
        currentCarIndex = 0
    }

    // Favorites methods
    fun toggleFavorite(): Boolean {
        val currentCar = getCurrentCar() ?: return false
        return CarRepository.toggleFavorite(currentCar)
    }

    
    // Available/Rented toggle methods
    fun showAvailableCars() {
        showAvailableOnly = true
        filterCarsByAvailability()
        currentCarIndex = 0
    }

    fun showRentedCars() {
        showAvailableOnly = false
        filterCarsByAvailability()
        currentCarIndex = 0
    }

    private fun filterCarsByAvailability() {
        displayedCars = allCars.filter { 
            if (showAvailableOnly) it.isAvailable else !it.isAvailable 
        }.toMutableList()
    }

}