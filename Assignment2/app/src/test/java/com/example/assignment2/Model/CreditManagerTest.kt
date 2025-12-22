package com.example.assignment2.Model

import org.junit.Before
import org.junit.Test
import com.google.common.truth.Truth.assertThat

/**
 * Unit tests for the CreditManager class.
 *
 * This test class validates all credit management functionality including:
 * - Initial balance setup (500 credits)
 * - Credit deduction operations with sufficient and insufficient funds
 * - Credit addition operations
 * - Edge cases such as zero amounts and exact balance scenarios
 * - Multiple sequential operations
 *
 * Tests use the Truth assertion library for more readable test assertions.
 */
class CreditManagerTest {

    /**
     * Sets up the test environment before each test.
     *
     * This method resets the CreditManager to its initial state
     * to ensure test isolation and prevent test interference.
     */
    @Before
    fun setUp() {
        // Reset credit manager to initial state before each test
        CreditManager.resetCredits()
    }

    /**
     * Test that initial balance is correctly set to 500 credits.
     *
     * This test verifies that the CreditManager starts with the
     * correct initial balance as specified in the requirements.
     */
    @Test
    fun `initial balance should be 500 credits`() {
        // When
        val balance = CreditManager.getCurrentBalance()

        // Then
        assertThat(balance).isEqualTo(500)
    }

    @Test
    fun `deductCredits should return true when sufficient credits available`() {
        // Given
        val amountToDeduct = 100

        // When
        val result = CreditManager.deductCredits(amountToDeduct)

        // Then
        assertThat(result).isTrue()
        assertThat(CreditManager.getCurrentBalance()).isEqualTo(400)
    }

    @Test
    fun `deductCredits should return false when insufficient credits available`() {
        // Given
        val amountToDeduct = 600 // More than current balance

        // When
        val result = CreditManager.deductCredits(amountToDeduct)

        // Then
        assertThat(result).isFalse()
        assertThat(CreditManager.getCurrentBalance()).isEqualTo(500) // Balance unchanged
    }

    @Test
    fun `deductCredits should handle exact balance amount`() {
        // Given
        val amountToDeduct = 500 // Exact current balance

        // When
        val result = CreditManager.deductCredits(amountToDeduct)

        // Then
        assertThat(result).isTrue()
        assertThat(CreditManager.getCurrentBalance()).isEqualTo(0)
    }

    @Test
    fun `addCredits should increase balance correctly`() {
        // Given
        CreditManager.deductCredits(100) // Start with 400

        // When
        CreditManager.addCredits(50)

        // Then
        assertThat(CreditManager.getCurrentBalance()).isEqualTo(450)
    }

    @Test
    fun `multiple credit operations should work correctly`() {
        // Given - Initial balance is 500

        // When - Multiple operations
        CreditManager.deductCredits(100) // 400 remaining
        CreditManager.deductCredits(50)  // 350 remaining
        CreditManager.addCredits(25)     // 375 total

        // Then
        assertThat(CreditManager.getCurrentBalance()).isEqualTo(375)
    }

    @Test
    fun `rental cost of 400 should be allowed with 500 initial credits`() {
        // Given - Maximum rental cost scenario
        val rentalCost = 400

        // When
        val result = CreditManager.deductCredits(rentalCost)

        // Then
        assertThat(result).isTrue()
        assertThat(CreditManager.getCurrentBalance()).isEqualTo(100)
    }


    @Test
    fun `addCredits with zero should not change balance`() {
        // Given
        val initialBalance = CreditManager.getCurrentBalance()

        // When
        CreditManager.addCredits(0)

        // Then
        assertThat(CreditManager.getCurrentBalance()).isEqualTo(initialBalance)
    }

    @Test
    fun `deductCredits with zero should not change balance`() {
        // Given
        val initialBalance = CreditManager.getCurrentBalance()

        // When
        val result = CreditManager.deductCredits(0)

        // Then
        assertThat(result).isTrue()
        assertThat(CreditManager.getCurrentBalance()).isEqualTo(initialBalance)
    }
}