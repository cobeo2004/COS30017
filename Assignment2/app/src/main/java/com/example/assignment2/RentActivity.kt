package com.example.assignment2

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import com.example.assignment2.Controller.RatingController
import com.example.assignment2.Controller.RentController
import com.example.assignment2.Model.Car
import com.example.assignment2.Model.CreditManager
import com.example.assignment2.Utils.ThemeManager
import com.google.android.material.textfield.TextInputEditText

/**
 * Renting activity for the car rental application.
 *
 * This activity serves as the renting interface for booking a car.
 * It allows users to create a booking for the selected car.
 * Once the renting is completed, the user will get back to the MainActivity.
 * @see MainActivity
 * @see ThemeManager
 * @see Car
 * @see RatingController
 * @see RentController
 * @see CreditManager
 */
@SuppressLint("SetTextI18n", "UseSwitchCompatOrMaterialCode")
class RentActivity : AppCompatActivity() {

    private lateinit var car: Car
    private lateinit var rentController: RentController

    // Activity result launcher for RatingActivity
    private val ratingActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Rating was updated, set result and finish
            val data = result.data
            val ratingUpdated = data?.getBooleanExtra("RATING_UPDATED", false) ?: false
            val carName = data?.getStringExtra("CAR_NAME") ?: ""

            if (ratingUpdated) {
                // Set result for MainActivity to handle
                val returnIntent = Intent()
                returnIntent.putExtra("RATING_UPDATED", true)
                returnIntent.putExtra("CAR_NAME", carName)
                setResult(RESULT_OK, returnIntent)

                Toast.makeText(
                    this,
                    "Thank you for rating $carName! The car is now available again.",
                    Toast.LENGTH_LONG
                ).show()
            }
            finish()
        }
    }
    private lateinit var backButton: TextView
    private lateinit var creditBalance: TextView
    private lateinit var carImage: ImageView
    private lateinit var carName: TextView
    private lateinit var carModel: TextView
    private lateinit var carRating: RatingBar
    private lateinit var carKilometres: TextView
    private lateinit var carDailyCost: TextView
    private lateinit var customerName: TextInputEditText
    private lateinit var phoneNumber: TextInputEditText
    private lateinit var durationSeekBar: SeekBar
    private lateinit var gpsSwitch: Switch
    private lateinit var childSeatSwitch: Switch
    private lateinit var insuranceSwitch: Switch
    private lateinit var baseCost: TextView
    private lateinit var gpsCost: TextView
    private lateinit var childSeatCost: TextView
    private lateinit var insuranceCost: TextView
    private lateinit var totalCost: TextView
    private lateinit var remainingBalance: TextView
    private lateinit var errorContainer: LinearLayout
    private lateinit var errorText: TextView
    private lateinit var cancelButton: Button
    private lateinit var saveButton: Button
    private lateinit var cancelBookingButton: Button
    private lateinit var completeRentalButton: Button
    private lateinit var bookingStatusContainer: LinearLayout
    private lateinit var bookingDetailsText: TextView
    private lateinit var rentalFormCard: androidx.cardview.widget.CardView
    private lateinit var costCalculationCard: androidx.cardview.widget.CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before creating the activity
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rent)

        // Get car data from intent
        car = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("CAR_DATA", Car::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("CAR_DATA")
        } ?: run {
            Toast.makeText(this, "Error: No car data provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Initialize controller
        rentController = RentController()

        initializeViews()
        displayCarDetails()
        setupEventListeners()
        updateCostCalculation()
        updateBookingStatus()
    }

    private fun initializeViews() {
        backButton = findViewById(R.id.backButton)
        creditBalance = findViewById(R.id.creditBalance)
        carImage = findViewById(R.id.carImage)
        carName = findViewById(R.id.carName)
        carModel = findViewById(R.id.carModel)
        carRating = findViewById(R.id.carRating)
        carKilometres = findViewById(R.id.carKilometres)
        carDailyCost = findViewById(R.id.carDailyCost)
        customerName = findViewById(R.id.customerName)
        phoneNumber = findViewById(R.id.phoneNumber)
        durationSeekBar = findViewById(R.id.durationSeekBar)
        gpsSwitch = findViewById(R.id.gpsSwitch)
        childSeatSwitch = findViewById(R.id.childSeatSwitch)
        insuranceSwitch = findViewById(R.id.insuranceSwitch)
        baseCost = findViewById(R.id.baseCost)
        gpsCost = findViewById(R.id.gpsCost)
        childSeatCost = findViewById(R.id.childSeatCost)
        insuranceCost = findViewById(R.id.insuranceCost)
        totalCost = findViewById(R.id.totalCost)
        remainingBalance = findViewById(R.id.remainingBalance)
        errorContainer = findViewById(R.id.errorContainer)
        errorText = findViewById(R.id.errorText)
        cancelButton = findViewById(R.id.cancelButton)
        saveButton = findViewById(R.id.saveButton)
        cancelBookingButton = findViewById(R.id.cancelBookingButton)
        completeRentalButton = findViewById(R.id.completeRentalButton)
        bookingStatusContainer = findViewById(R.id.bookingStatusContainer)
        bookingDetailsText = findViewById(R.id.bookingDetailsText)
        rentalFormCard = findViewById(R.id.rentalFormCard)
        costCalculationCard = findViewById(R.id.costCalculationCard)
    }

    private fun displayCarDetails() {
        // Set credit balance
        creditBalance.text = "Credits: ${CreditManager.getCurrentBalance()} 💰"

        // Set car image
        val imageResId = resources.getIdentifier(car.imageName, "drawable", packageName)
        if (imageResId != 0) {
            carImage.setImageResource(imageResId)
        }

        // Set car details
        carName.text = "${car.name} ${car.year}"
        carModel.text = "Model: ${car.model}"
        carRating.rating = car.rating
        carKilometres.text = "Distance: ${car.kilometres} km"
        carDailyCost.text = "Daily Rate: ${car.dailyCost} Credits"
    }

    private fun setupEventListeners() {
        // Back button
        backButton.setOnClickListener {
            finish()
        }

        // Cancel button
        cancelButton.setOnClickListener {
            finish()
        }

        // Duration seek bar
        durationSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                // Ensure minimum of 1 day
                val days = if (progress < 1) 1 else progress
                durationSeekBar.progress = days
                updateDurationText(days)
                updateCostCalculation()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Additional feature switches
        gpsSwitch.setOnCheckedChangeListener { _, _ -> updateCostCalculation() }
        childSeatSwitch.setOnCheckedChangeListener { _, _ -> updateCostCalculation() }
        insuranceSwitch.setOnCheckedChangeListener { _, _ -> updateCostCalculation() }

        // Save button
        saveButton.setOnClickListener {
            if (validateForm()) {
                processRental()
            }
        }

        // Cancel booking button
        cancelBookingButton.setOnClickListener {
            processBookingCancellation()
        }

        // Complete rental button
        completeRentalButton.setOnClickListener {
            processRentalCompletion()
        }
    }

    private fun updateDurationText(days: Int) {
        // Find the duration text view in the layout
        val durationTextView = findViewById<TextView>(R.id.durationText)
        if (durationTextView != null) {
            durationTextView.text = "Rental Duration: $days days"
        }
    }


    private fun updateCostCalculation() {
        val days = durationSeekBar.progress
        val costBreakdown = rentController.calculateCostBreakdown(
            car = car,
            days = days,
            hasGps = gpsSwitch.isChecked,
            hasChildSeat = childSeatSwitch.isChecked,
            hasInsurance = insuranceSwitch.isChecked
        )

        val baseRate = costBreakdown["baseRate"] ?: 0
        val gpsRate = costBreakdown["gpsRate"] ?: 0
        val childSeatRate = costBreakdown["childSeatRate"] ?: 0
        val insuranceRate = costBreakdown["insuranceRate"] ?: 0
        val total = costBreakdown["total"] ?: 0
        val remaining = CreditManager.getCurrentBalance() - total

        // Update cost breakdown
        baseCost.text = "Base Rate ($days day${if (days > 1) "s" else ""}): $baseRate Credits"
        
        // Update additional costs
        if (gpsSwitch.isChecked) {
            gpsCost.text = "GPS Navigation: $gpsRate Credits"
            gpsCost.visibility = View.VISIBLE
        } else {
            gpsCost.visibility = View.GONE
        }

        if (childSeatSwitch.isChecked) {
            childSeatCost.text = "Child Seat: $childSeatRate Credits"
            childSeatCost.visibility = View.VISIBLE
        } else {
            childSeatCost.visibility = View.GONE
        }

        if (insuranceSwitch.isChecked) {
            insuranceCost.text = "Insurance: $insuranceRate Credits"
            insuranceCost.visibility = View.VISIBLE
        } else {
            insuranceCost.visibility = View.GONE
        }

        totalCost.text = "Total Cost: $total Credits"
        
        // Update remaining balance with color coding
        remainingBalance.text = "Remaining Balance: $remaining Credits"
        if (remaining < 0) {
            remainingBalance.setTextColor(ContextCompat.getColor(this, R.color.error_color))
        } else {
            remainingBalance.setTextColor(ContextCompat.getColor(this, R.color.success))
        }
    }

    private fun validateForm(): Boolean {
        hideError()

        val name = customerName.text?.toString()?.trim() ?: ""
        val phone = phoneNumber.text?.toString()?.trim() ?: ""
        val days = durationSeekBar.progress

        val validation = rentController.validateRentalForm(
            customerName = name,
            phoneNumber = phone,
            days = days,
            car = car,
            hasGps = gpsSwitch.isChecked,
            hasChildSeat = childSeatSwitch.isChecked,
            hasInsurance = insuranceSwitch.isChecked
        )

        if (!validation.first) {
            showError(validation.second)
            return false
        }

        return true
    }

    private fun showError(message: String) {
        errorContainer.visibility = View.VISIBLE
        errorText.text = message
    }

    private fun hideError() {
        errorContainer.visibility = View.GONE
    }

    private fun processRental() {
        val days = durationSeekBar.progress
        val name = customerName.text?.toString()?.trim() ?: ""
        val phone = phoneNumber.text?.toString()?.trim() ?: ""

        val result = rentController.processRental(
            car = car,
            days = days,
            hasGps = gpsSwitch.isChecked,
            hasChildSeat = childSeatSwitch.isChecked,
            hasInsurance = insuranceSwitch.isChecked,
            customerName = name,
            phoneNumber = phone
        )

        if (result.first) {
            // Show success message
            Toast.makeText(
                this,
                result.second,
                Toast.LENGTH_LONG
            ).show()

            // Set result and finish
            setResult(RESULT_OK)
            finish()
        } else {
            showError(result.second)
        }
    }

    private fun updateBookingStatus() {
        val bookingInfo = rentController.getBookingStatusInfo(car)
        
        if (!car.isAvailable) {
            // Car is booked
            bookingStatusContainer.visibility = View.VISIBLE
            bookingDetailsText.text = bookingInfo
            
            // Hide rental form and cost calculation
            rentalFormCard.visibility = View.GONE
            costCalculationCard.visibility = View.GONE
            
            // Show cancel booking button and complete rental button, hide save button
            saveButton.visibility = View.GONE
            cancelBookingButton.visibility = View.VISIBLE
            completeRentalButton.visibility = View.VISIBLE
            
            // Show Toast for booking status
            Toast.makeText(
                this,
                "This car is currently booked by you",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            // Car is available
            bookingStatusContainer.visibility = View.GONE
            
            // Show rental form and cost calculation
            rentalFormCard.visibility = View.VISIBLE
            costCalculationCard.visibility = View.VISIBLE
            
            // Show save button, hide cancel booking button and complete rental button
            saveButton.visibility = View.VISIBLE
            cancelBookingButton.visibility = View.GONE
            completeRentalButton.visibility = View.GONE
        }
    }

    private fun processBookingCancellation() {
        val result = rentController.cancelBooking(car)
        
        Toast.makeText(
            this,
            result.second,
            Toast.LENGTH_LONG
        ).show()
        
        // Set result and finish
        setResult(RESULT_OK)
        finish()
    }

    private fun processRentalCompletion() {
        // Navigate to RatingActivity with car data
        val intent = Intent(this, RatingActivity::class.java)
        intent.putExtra("CAR_DATA", car)
        ratingActivityResultLauncher.launch(intent)
    }
}