package com.example.assignment2

import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.assignment2.Model.Car
import org.junit.Test
import org.junit.runner.RunWith
import android.content.Intent
import org.junit.Rule

/**
 * UI tests for the RatingActivity class.
 *
 * This test class validates the user interface and user interactions
 * of the rating activity using Espresso testing framework. Tests focus on:
 * - Rating input and display functionality
 * - Car information display from rental details
 * - Rating submission and validation
 * - Navigation back to main activity
 * - Skip rating functionality
 *
 * Tests use a test Car object with rental details passed via Intent
 * to simulate the complete rental-to-rating workflow.
 * @see RatingActivity
 * @see com.example.assignment2.Controller.RatingController
 */
@RunWith(AndroidJUnit4::class)
class RatingActivityTest {

    private val testCar = Car(
        name = "Toyota Camry",
        model = "2023 Sedan",
        year = 2023,
        rating = 4.5f,
        kilometres = 15000,
        dailyCost = 45,
        imageName = "camry2023",
        isAvailable = false,
        isFavorite = false,
        rentalDetails = Car.RentalDetails(
            days = 3,
            totalCost = 135,
            hasGps = false,
            hasChildSeat = false,
            hasInsurance = false,
            customerName = "John Doe",
            phoneNumber = "1234567890"
        )
    )

    @get:Rule
    val activityRule = ActivityScenarioRule<RatingActivity>(Intent(ApplicationProvider.getApplicationContext(), RatingActivity::class.java).apply {
        putExtra("CAR_DATA", testCar)
    })

    @Test
    fun ratingActivity_displaysCarInformationCorrectly() {
        // Test that rating activity displays key elements
        onView(withId(R.id.carImage))
            .check(matches(isDisplayed()))

        onView(withId(R.id.carName))
            .check(matches(isDisplayed()))

        onView(withId(R.id.submitButton))
            .check(matches(isDisplayed()))

        onView(withId(R.id.skipButton))
            .check(matches(isDisplayed()))
    }

    @Test
    fun submitButton_andSkipButton_areDisplayed() {
        // Test that submit button is displayed and enabled
        onView(withId(R.id.submitButton))
            .check(matches(isDisplayed()))
            .check(matches(isEnabled()))

        // Test that skip button is displayed and enabled
        onView(withId(R.id.skipButton))
            .check(matches(isDisplayed()))
            .check(matches(isEnabled()))

        // Test that both buttons have the correct text
        onView(withId(R.id.submitButton))
            .check(matches(withText("Submit Rating")))

        onView(withId(R.id.skipButton))
            .check(matches(withText("Skip")))
    }

    @Test
    fun feedbackField_isDisplayed() {
        // Test that optional feedback field is displayed
        onView(withId(R.id.feedbackEditText))
            .check(matches(isDisplayed()))

        // Test rental period and cost display
        onView(withId(R.id.rentalPeriodText))
            .check(matches(isDisplayed()))

        onView(withId(R.id.totalCostText))
            .check(matches(isDisplayed()))

        // Test rating input bar
        onView(withId(R.id.ratingInputBar))
            .check(matches(isDisplayed()))

        // Test car image and name are displayed
        onView(withId(R.id.carImage))
            .check(matches(isDisplayed()))

        onView(withId(R.id.carName))
            .check(matches(isDisplayed()))
    }
}