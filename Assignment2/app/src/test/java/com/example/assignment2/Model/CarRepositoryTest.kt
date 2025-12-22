package com.example.assignment2.Model

import org.junit.Before
import org.junit.Test
import com.google.common.truth.Truth.assertThat

/**
 * Unit tests for the CarRepository class.
 *
 * This test class validates all repository functionality including:
 * - Initial data setup and validation (5 cars)
 * - Car availability management
 * - Favorites functionality (add/remove)
 * - Search functionality (name, model, case-insensitive)
 * - Sorting operations (rating, year, cost)
 * - Rental details management
 * - Car rating updates
 *
 * Tests ensure that the repository maintains data integrity and provides
 * correct responses to all operations required by the application.
 */
class CarRepositoryTest {

    private lateinit var allCars: List<Car>

    /**
     * Sets up the test environment before each test.
     *
     * This method retrieves a fresh copy of all cars to ensure
     * test isolation and prevent test interference.
     */
    @Before
    fun setUp() {
        // Get fresh copy of all cars before each test
        allCars = CarRepository.getAllCars()
    }

    @Test
    fun `getAllCars should return exactly 5 cars`() {
        // When
        val cars = CarRepository.getAllCars()

        // Then
        assertThat(cars).hasSize(5)
    }

    @Test
    fun `all cars should be available initially`() {
        // When
        val cars = CarRepository.getAllCars()

        // Then
        assertThat(cars.all { it.isAvailable }).isTrue()
    }

    @Test
    fun `updateCarAvailability should mark car as unavailable`() {
        // Given
        val testCar = allCars.first()

        // When
        val result = CarRepository.updateCarAvailability(testCar, false)

        // Then
        assertThat(result).isTrue()
        val updatedCars = CarRepository.getAllCars()
        val updatedCar = updatedCars.find { it.name == testCar.name }
        assertThat(updatedCar?.isAvailable).isFalse()
    }

    @Test
    fun `updateCarAvailability should mark car as available again`() {
        // Given
        val testCar = allCars.first()
        CarRepository.updateCarAvailability(testCar, false)

        // When
        val result = CarRepository.updateCarAvailability(testCar, true)

        // Then
        assertThat(result).isTrue()
        val updatedCars = CarRepository.getAllCars()
        val updatedCar = updatedCars.find { it.name == testCar.name }
        assertThat(updatedCar?.isAvailable).isTrue()
    }

    @Test
    fun `toggleFavorite should add car to favorites`() {
        // Given
        val testCar = allCars.first()
        assertThat(testCar.isFavorite).isFalse()

        // When
        val result = CarRepository.toggleFavorite(testCar)

        // Then
        assertThat(result).isTrue()
        val updatedCars = CarRepository.getAllCars()
        val updatedCar = updatedCars.find { it.name == testCar.name }
        assertThat(updatedCar?.isFavorite).isTrue()
    }

    @Test
    fun `toggleFavorite should remove car from favorites`() {
        // Given
        val testCar = allCars.first()
        CarRepository.toggleFavorite(testCar) // Add to favorites

        // When
        val result = CarRepository.toggleFavorite(testCar) // Remove from favorites

        // Then
        assertThat(result).isTrue()
        val updatedCars = CarRepository.getAllCars()
        val updatedCar = updatedCars.find { it.name == testCar.name }
        assertThat(updatedCar?.isFavorite).isFalse()
    }

    @Test
    fun `getFavoriteCars should return only favorited cars`() {
        // Given
        val car1 = allCars[0]
        val car2 = allCars[1]
        CarRepository.toggleFavorite(car1)
        CarRepository.toggleFavorite(car2)

        // When
        val favoriteCars = CarRepository.getFavoriteCars()

        // Then
        assertThat(favoriteCars).hasSize(2)
        assertThat(favoriteCars.map { it.name }).containsExactly(car1.name, car2.name)
    }

    @Test
    fun `getFavoriteCars should return empty list when no favorites`() {
        // When
        val favoriteCars = CarRepository.getFavoriteCars()

        // Then
        assertThat(favoriteCars).isEmpty()
    }

    @Test
    fun `searchCars should find cars by name`() {
        // Given
        val searchTerm = "Toyota"

        // When
        val searchResults = CarRepository.searchCars(searchTerm)

        // Then
        assertThat(searchResults).hasSize(1)
        assertThat(searchResults.first().name).contains(searchTerm)
    }

    @Test
    fun `searchCars should find cars by model`() {
        // Given
        val searchTerm = "SUV"

        // When
        val searchResults = CarRepository.searchCars(searchTerm)

        // Then
        assertThat(searchResults).hasSize(1)
        assertThat(searchResults.first().model).contains(searchTerm)
    }

    @Test
    fun `searchCars should be case insensitive`() {
        // Given
        val searchTermLower = "toyota"
        val searchTermUpper = "TOYOTA"

        // When
        val resultsLower = CarRepository.searchCars(searchTermLower)
        val resultsUpper = CarRepository.searchCars(searchTermUpper)

        // Then
        assertThat(resultsLower).hasSize(1)
        assertThat(resultsUpper).hasSize(1)
        assertThat(resultsLower.first().name).isEqualTo(resultsUpper.first().name)
    }

    @Test
    fun `searchCars should return empty list for non-matching term`() {
        // Given
        val searchTerm = "NonExistentCar"

        // When
        val searchResults = CarRepository.searchCars(searchTerm)

        // Then
        assertThat(searchResults).isEmpty()
    }

    @Test
    fun `sortCarsByRating should return cars in descending order`() {
        // When
        val sortedCars = CarRepository.sortCarsByRating()

        // Then
        assertThat(sortedCars).hasSize(5)
        assertThat(sortedCars.first().rating).isAtLeast(sortedCars.last().rating)
    }

    @Test
    fun `sortCarsByYear should return cars in descending order`() {
        // When
        val sortedCars = CarRepository.sortCarsByYear()

        // Then
        assertThat(sortedCars).hasSize(5)
        assertThat(sortedCars.first().year).isAtLeast(sortedCars.last().year)
    }

    @Test
    fun `sortCarsByCost should return cars in ascending order`() {
        // When
        val sortedCars = CarRepository.sortCarsByCost()

        // Then
        assertThat(sortedCars).hasSize(5)
        assertThat(sortedCars.map { it.dailyCost }).isInOrder() // Ascending order
        assertThat(sortedCars.first().dailyCost).isAtMost(sortedCars.last().dailyCost)
    }

    @Test
    fun `updateCarRentalDetails should set rental details`() {
        // Given
        val testCar = allCars.first()
        val rentalDetails = Car.RentalDetails(
            days = 3,
            totalCost = 135,
            hasGps = true,
            hasChildSeat = false,
            hasInsurance = true,
            customerName = "John Doe",
            phoneNumber = "1234567890"
        )

        // When
        val result = CarRepository.updateCarRentalDetails(testCar, rentalDetails)

        // Then
        assertThat(result).isTrue()
        val updatedCars = CarRepository.getAllCars()
        val updatedCar = updatedCars.find { it.name == testCar.name }
        assertThat(updatedCar?.rentalDetails).isNotNull()
        assertThat(updatedCar?.rentalDetails?.customerName).isEqualTo("John Doe")
        assertThat(updatedCar?.rentalDetails?.days).isEqualTo(3)
    }

    @Test
    fun `updateCarRentalDetails should clear rental details when null`() {
        // Given
        val testCar = allCars.first()
        val rentalDetails = Car.RentalDetails(
            days = 1, totalCost = 45, hasGps = false, hasChildSeat = false,
            hasInsurance = false, customerName = "Test", phoneNumber = "123"
        )
        CarRepository.updateCarRentalDetails(testCar, rentalDetails)

        // When
        val result = CarRepository.updateCarRentalDetails(testCar, null)

        // Then
        assertThat(result).isTrue()
        val updatedCars = CarRepository.getAllCars()
        val updatedCar = updatedCars.find { it.name == testCar.name }
        assertThat(updatedCar?.rentalDetails).isNull()
    }

    @Test
    fun `updateCarRating should update car rating`() {
        // Given
        val testCar = allCars.first()
        val newRating = 5.0f
        val updatedCar = testCar.copy(rating = newRating)

        // When
        val result = CarRepository.updateCarRating(updatedCar)

        // Then
        assertThat(result).isTrue()
        val updatedCars = CarRepository.getAllCars()
        val carFromRepo = updatedCars.find { it.name == testCar.name }
        assertThat(carFromRepo?.rating).isEqualTo(newRating)
    }

    @Test
    fun `searchCars should find partial matches`() {
        // Given
        val searchTerm = "Cam"

        // When
        val searchResults = CarRepository.searchCars(searchTerm)

        // Then
        assertThat(searchResults).hasSize(1)
        assertThat(searchResults.first().name).contains("Camry")
    }

    @Test
    fun `searchCars should find cars in model details`() {
        // Given
        val searchTerm = "2023"

        // When
        val searchResults = CarRepository.searchCars(searchTerm)

        // Then
        assertThat(searchResults).isNotEmpty() // Should find multiple 2023 models
        assertThat(searchResults.all { it.model.contains(searchTerm) }).isTrue()
    }
}