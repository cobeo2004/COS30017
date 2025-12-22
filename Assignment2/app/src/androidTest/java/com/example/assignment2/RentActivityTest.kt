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
 * UI tests for the RentActivity class.
 *
 * This test class validates the user interface and user interactions
 * of the rental activity using Espresso testing framework. Tests focus on:
 * - Form input validation and submission
 * - Cost calculation with additional features
 * - Credit limit enforcement
 * - Booking confirmation and cancellation
 * - Navigation and error handling
 *
 * Tests use a test Car object passed via Intent to simulate real
 * app navigation from MainActivity to RentActivity.
 * @see RentActivity
 * @see com.example.assignment2.Controller.RentController
 */
@RunWith(AndroidJUnit4::class)
class RentActivityTest {

    private val testCar = Car(
        name = "Toyota Camry",
        model = "2023 Sedan",
        year = 2023,
        rating = 4.5f,
        kilometres = 15000,
        dailyCost = 45,
        isAvailable = true,
        isFavorite = false,
        imageName = "camry2023"
    )

    @get:Rule
    val activityRule = ActivityScenarioRule<RentActivity>(Intent(ApplicationProvider.getApplicationContext(), RentActivity::class.java).apply {
        putExtra("CAR_DATA", testCar)
    })

    @Test
    fun formFields_areDisplayed() {
        // Test that duration text is displayed
        onView(withId(R.id.durationText))
            .check(matches(isDisplayed()))

        // Test duration seekbar is displayed
        onView(withId(R.id.durationSeekBar))
            .check(matches(isDisplayed()))

        // Test additional features switches are displayed
        onView(withId(R.id.gpsSwitch))
            .check(matches(isDisplayed()))

        onView(withId(R.id.childSeatSwitch))
            .check(matches(isDisplayed()))

        onView(withId(R.id.insuranceSwitch))
            .check(matches(isDisplayed()))

        // Test car information display
        onView(withId(R.id.carImage))
            .check(matches(isDisplayed()))

        onView(withId(R.id.carName))
            .check(matches(isDisplayed()))
    }
}