package com.example.assignment2

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import androidx.appcompat.widget.SearchView
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.assignment2.Controller.MainController
import com.example.assignment2.Utils.ThemeManager

/**
 * Main activity for the car rental application.
 *
 * This activity serves as the primary interface for browsing and interacting with
 * the car rental system. It displays one car at a time with navigation controls,
 * search functionality, sorting options, favorites management, and access to
 * rental and rating features.
 * @see RentActivity
 * @see ThemeManager
 * @see MainController
 */
@SuppressLint("SetTextI18n", "DefaultLocale", "UseSwitchCompatOrMaterialCode")
class MainActivity : AppCompatActivity() {

    private lateinit var controller: MainController
    private lateinit var searchView: SearchView
    private lateinit var sortSpinner: Spinner
    private lateinit var darkModeSwitch: Switch
    private lateinit var availableButton: Button
    private lateinit var rentedButton: Button
    
    // UI elements for car display
    private lateinit var carImageView: ImageView
    private lateinit var carNameText: TextView
    private lateinit var carModelText: TextView
    private lateinit var carRatingBar: RatingBar
    private lateinit var carRatingText: TextView
    private lateinit var carKilometresText: TextView
    private lateinit var carCostText: TextView
    private lateinit var carStatusText: TextView
    private lateinit var creditBalanceText: TextView
    private lateinit var favoriteButton: TextView
    private lateinit var previousButton: TextView
    private lateinit var nextButton: TextView
    private lateinit var rentButton: TextView
  private lateinit var favoritesContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before creating the activity
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        initializeController()
        initializeViews()
        setupEventListeners()
        
        // Initialize controller and display initial data
        controller.initialize()
        updateCarDisplay()
        updateCreditBalance()
        updateFavoritesSection()
        
        // Set dark mode switch state after listener is set
        darkModeSwitch.setOnCheckedChangeListener(null)
        darkModeSwitch.isChecked = ThemeManager.isDarkModeEnabled(this)
        setupDarkModeListener()
        
        // Set initial toggle button state
        updateToggleButtons(true)
    }

    private fun initializeController() {
        controller = MainController()
        
        // Get all view references
        carImageView = findViewById(R.id.carImageView)
        carNameText = findViewById(R.id.carNameText)
        carModelText = findViewById(R.id.carModelText)
        carRatingBar = findViewById(R.id.carRatingBar)
        carRatingText = findViewById(R.id.carRatingText)
        carKilometresText = findViewById(R.id.carKilometresText)
        carCostText = findViewById(R.id.carCostText)
        carStatusText = findViewById(R.id.carStatusText)
        creditBalanceText = findViewById(R.id.creditBalanceText)
        favoriteButton = findViewById(R.id.favoriteButton)
        previousButton = findViewById(R.id.previousButton)
        nextButton = findViewById(R.id.nextButton)
        rentButton = findViewById(R.id.rentButton)
        favoritesContainer = findViewById(R.id.favoritesContainer)
    }

    private fun initializeViews() {
        searchView = findViewById(R.id.searchView)
        sortSpinner = findViewById(R.id.sortSpinner)
        darkModeSwitch = findViewById(R.id.darkModeSwitch)
        availableButton = findViewById(R.id.availableButton)
        rentedButton = findViewById(R.id.rentedButton)
    }

    private fun setupEventListeners() {
        previousButton.setOnClickListener {
            if (controller.goToPreviousCar()) {
                updateCarDisplay()
            }
        }

        nextButton.setOnClickListener {
            if (controller.goToNextCar()) {
                updateCarDisplay()
            }
        }

        favoriteButton.setOnClickListener {
            val success = controller.toggleFavorite()
            if (success) {
                updateCarDisplay()
                updateFavoritesSection()
                val currentCar = controller.getCurrentCar()
                Toast.makeText(this, 
                    if (currentCar?.isFavorite == true) "Added to favorites!" else "Removed from favorites!",
                    Toast.LENGTH_SHORT).show()
            }
        }

        rentButton.setOnClickListener {
            val currentCar = controller.getCurrentCar()
            if (currentCar != null) {
                // Allow access to RentActivity even for booked cars to see booking status
                val intent = Intent(this, RentActivity::class.java)
                intent.putExtra("CAR_DATA", currentCar)
                startActivity(intent)
            }
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                controller.searchCars(newText ?: "")
                updateCarDisplay()
                return true
            }
        })

        sortSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedItem = parent?.getItemAtPosition(position).toString()
                controller.sortCars(selectedItem)
                updateCarDisplay()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        setupDarkModeListener()
        
        // Setup available/rented toggle buttons
        availableButton.setOnClickListener {
            controller.showAvailableCars()
            updateToggleButtons(true)
            updateCarDisplay()
        }
        
        rentedButton.setOnClickListener {
            controller.showRentedCars()
            updateToggleButtons(false)
            updateCarDisplay()
        }
    }

    private fun setupDarkModeListener() {
        darkModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (ThemeManager.isDarkModeEnabled(this) != isChecked) {
                ThemeManager.setDarkModeEnabled(this, isChecked)
                AppCompatDelegate.setDefaultNightMode(
                    if (isChecked) AppCompatDelegate.MODE_NIGHT_YES 
                    else AppCompatDelegate.MODE_NIGHT_NO
                )
            }
        }
    }
    
    private fun updateToggleButtons(isAvailableSelected: Boolean) {
        if (isAvailableSelected) {
            // Available button is selected
            availableButton.setBackgroundResource(R.color.primary_color)
            availableButton.setTextColor(resources.getColor(android.R.color.white, null))
            rentedButton.background = null
            rentedButton.setTextColor(resources.getColor(R.color.light_text_primary, null))
        } else {
            // Rented button is selected
            rentedButton.setBackgroundResource(R.color.primary_color)
            rentedButton.setTextColor(resources.getColor(android.R.color.white, null))
            availableButton.background = null
            availableButton.setTextColor(resources.getColor(R.color.light_text_primary, null))
        }
    }

    private fun updateFavoritesSection() {
        val favoriteCars = controller.getFavoriteCars()
        favoritesContainer.removeAllViews()
        
        if (favoriteCars.isNotEmpty()) {
            for (car in favoriteCars) {
                val favoriteText = TextView(this)
                favoriteText.text = "${car.name} ${car.year} ❤️"
                favoriteText.setPadding(16, 8, 16, 8)
                favoriteText.textSize = 14f
                
                favoriteText.setOnClickListener {
                    controller.searchCars(car.name)
                    updateCarDisplay()
                }
                
                favoritesContainer.addView(favoriteText)
            }
        }
    }

    private fun updateCarDisplay() {
        val currentCar = controller.getCurrentCarData()
        val navigationState = controller.getNavigationState()
        
        if (currentCar != null) {
            // Update car details
            val imageResId = resources.getIdentifier(currentCar.imageName, "drawable", packageName)
            if (imageResId != 0) {
                carImageView.setImageResource(imageResId)
            }
            
            carNameText.text = "${currentCar.name} ${currentCar.year}"
            carModelText.text = "Model: ${currentCar.model}"
            carRatingBar.rating = currentCar.rating
            carRatingText.text = String.format("%.1f/5.0", currentCar.rating)
            carKilometresText.text = "${currentCar.kilometres} km"
            carCostText.text = "${currentCar.dailyCost} Credits/day"
            carStatusText.text = "Status: ${if (currentCar.isAvailable) "Available" else "Rented"}"
            
            // Update favorite button
            favoriteButton.text = if (currentCar.isFavorite) "❤️" else "🤍"
            
            // Update rent button based on availability
            rentButton.text = if (currentCar.isAvailable) "Rent Car" else "View Booking"
            rentButton.visibility = View.VISIBLE
            
            // Update navigation buttons
            previousButton.isEnabled = navigationState.first
            nextButton.isEnabled = navigationState.second
            
            // Show car display
            carImageView.visibility = View.VISIBLE
            carNameText.visibility = View.VISIBLE
        } else {
            // Empty state
            carImageView.visibility = View.GONE
            carNameText.visibility = View.GONE
            carModelText.text = "No cars found"
            carRatingBar.rating = 0f
            carRatingText.text = ""
            carKilometresText.text = ""
            carCostText.text = ""
            carStatusText.text = ""
            favoriteButton.text = "🤍"
            rentButton.visibility = View.GONE
            previousButton.isEnabled = false
            nextButton.isEnabled = false
        }
    }
    
    private fun updateCreditBalance() {
        creditBalanceText.text = controller.getCreditBalanceText()
    }

    override fun onResume() {
        super.onResume()
        controller.initialize()
        controller.searchCars(searchView.query.toString())
        updateCarDisplay()
        updateCreditBalance()
        updateFavoritesSection()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            val ratingUpdated = data?.getBooleanExtra("RATING_UPDATED", false) ?: false
            val carName = data?.getStringExtra("CAR_NAME") ?: ""

            // Always refresh the display to show any changes
            controller.initialize()
            controller.searchCars(searchView.query.toString())
            updateCarDisplay()
            updateCreditBalance()
            updateFavoritesSection()

            if (ratingUpdated) {
                Toast.makeText(
                    this,
                    "Thank you for rating $carName! The car is now available again.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                // Rental was successful
                Toast.makeText(this, "Car rented successfully!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}