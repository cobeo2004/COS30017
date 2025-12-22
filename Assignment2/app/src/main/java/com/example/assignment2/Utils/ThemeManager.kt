package com.example.assignment2.Utils

import com.example.assignment2.R
import androidx.core.content.edit

/**
 * Manages theme preferences and application-wide theme switching.
 *
 * This singleton object handles the dark mode functionality for the car rental application.
 * It provides methods to check, set, and apply theme preferences using Android's
 * SharedPreferences for persistent storage of the user's theme choice.
 *
 * The manager supports both light and dark themes as required by the assignment.
 */
object ThemeManager {
    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_DARK_MODE = "dark_mode"

    /**
     * Checks if dark mode is currently enabled.
     *
     * @param context The application context used to access SharedPreferences
     * @return true if dark mode is enabled, false otherwise
     */
    fun isDarkModeEnabled(context: android.content.Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }
    
    /**
     * Sets the dark mode preference.
     *
     * This method saves the user's theme preference to SharedPreferences
     * for persistent storage across app sessions.
     *
     * @param context The application context used to access SharedPreferences
     * @param enabled true to enable dark mode, false to use light mode
     */
    fun setDarkModeEnabled(context: android.content.Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
        prefs.edit { putBoolean(KEY_DARK_MODE, enabled) }
    }

    /**
     * Applies the appropriate theme to the given context.
     *
     * This method checks the current theme preference and applies either
     * the dark or light theme to the specified context.
     *
     * @param context The context to apply the theme to
     */
    fun applyTheme(context: android.content.Context) {
        if (isDarkModeEnabled(context)) {
            context.setTheme(R.style.Theme_Assignment2_Dark)
        } else {
            context.setTheme(R.style.Theme_Assignment2)
        }
    }
}