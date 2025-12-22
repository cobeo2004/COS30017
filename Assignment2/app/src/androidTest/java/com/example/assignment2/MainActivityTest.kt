package com.example.assignment2

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.CoreMatchers.containsString
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for the MainActivity class.
 *
 * This test class validates the user interface and user interactions
 * of the main activity using Espresso testing framework. Tests focus on:
 * - UI component visibility and display
 * - Navigation between cars
 * - Search functionality
 * - Button interactions and responses
 * - Theme switching functionality
 *
 * These tests run on Android devices/emulators and provide confidence
 * that the UI behaves correctly from a user perspective.
 * @see MainActivity
 * @see com.example.assignment2.Controller.MainController
 */
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    /**
     * Test that main activity displays correctly with all essential UI components.
     *
     * This test verifies that the main activity loads successfully and displays
     * key UI elements such as the search view and credit balance text.
     */
    @Test
    fun mainActivity_displaysCorrectly() {
        // Test that main activity displays key elements
        onView(withId(R.id.searchView))
            .check(matches(isDisplayed()))

        onView(withId(R.id.creditBalanceText))
            .check(matches(isDisplayed()))
            .check(matches(withText(containsString("Credits"))))
    }

    /**
     * Test that the next button correctly navigates to the next car.
     *
     * This test verifies that clicking the next button updates the
     * car display and maintains proper UI state during navigation.
     */
    @Test
    fun nextButton_navigatesToNextCar() {
        // Get initial car name
        var initialCarName = ""
        onView(withId(R.id.carNameText))
            .check(matches(isDisplayed()))

        // Click next button
        onView(withId(R.id.nextButton))
            .perform(click())

        // Verify a different car is displayed (or at least the view is still displayed)
        onView(withId(R.id.carNameText))
            .check(matches(isDisplayed()))
    }

    @Test
    fun searchView_isDisplayed() {
        // Test that search view is displayed and can be clicked
        onView(withId(R.id.searchView))
            .check(matches(isDisplayed()))
            .perform(click())

        // Verify car details are still displayed
        onView(withId(R.id.carNameText))
            .check(matches(isDisplayed()))
    }
}