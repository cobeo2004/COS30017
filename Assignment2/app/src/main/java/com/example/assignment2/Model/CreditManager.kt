package com.example.assignment2.Model

/**
 * Manages the credit balance for the car rental application.
 *
 * This singleton object handles all credit-related operations including
 * balance checking, deduction for rentals, and adding credits back
 * when rentals are cancelled. The initial balance is set to 500 credits.
 *
 * Credits are used as the virtual currency for car rentals in the application.
 */
object CreditManager {
    private var currentBalance = 500

    /**
     * Returns the current credit balance.
     *
     * @return The current balance as an integer value
     */
    fun getCurrentBalance(): Int {
        return currentBalance
    }

    /**
     * Attempts to deduct the specified amount from the current balance.
     *
     * This method checks if there are sufficient credits before performing the deduction.
     * If the balance is insufficient, no credits are deducted.
     *
     * @param amount The number of credits to deduct
     * @return true if the deduction was successful, false if insufficient funds
     */
    fun deductCredits(amount: Int): Boolean {
        return if (currentBalance >= amount) {
            currentBalance -= amount
            true
        } else {
            false
        }
    }

    /**
     * Adds the specified amount of credits to the current balance.
     *
     * This method is typically used when rentals are cancelled and credits
     * need to be refunded to the user.
     *
     * @param amount The number of credits to add
     */
    fun addCredits(amount: Int) {
        currentBalance += amount
    }

    /**
     * Resets the credit balance to the initial state.
     *
     * This method is intended for testing purposes only and allows
     * resetting the balance back to the initial 500 credits.
     */
    internal fun resetCredits() {
        currentBalance = 500
    }
}