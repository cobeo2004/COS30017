# Gemini Project Context: Gymnastics Scoring App

This document provides a comprehensive overview of the Gymnastics Scoring App project, intended to guide development and ensure all requirements are met.

## Project Overview

The project is to create a simple Android application for a local gymnastics club to track scores for floor routines during practice. The app will feature a modified scoring system and a specific routine structure.

### Key Technologies

*   **Language:** Kotlin
*   **Platform:** Android
*   **Build Tool:** Gradle

## Functional Requirements

### 1. Basic Functionality

*   **UI Elements:**
    *   A title "Gymnastics App" at the top.
    *   A view to display the current score.
    *   A view to display the current element number.
    *   Three buttons: "Perform", "Deduction", and "Reset".
*   **Initial State:**
    *   The initial score is 0.
    *   The initial element number is 1.
*   **Button Actions:**
    *   **Perform:** Increases the score based on the current element's difficulty.
    *   **Deduction:** Decreases the score by 2 points.
    *   **Reset:** Resets the score to 0 and the element number to 1.

### 2. Routine Structure

*   The routine consists of 10 elements.
*   Elements are performed sequentially from 1 to 10.
*   Gymnasts cannot go back to previous elements.
*   **Deduction Rules:**
    *   Deductions cannot be taken before the first element is completed.
    *   Once a deduction is taken, no more elements can be performed.
    *   No deductions can be taken after the 10th element is completed.
*   **Difficulty Zones & Scoring:**
    *   **Basic (Elements 1-3):** 1 point per element. Score view is blue.
    *   **Intermediate (Elements 4-7):** 2 points per element. Score view is green.
    *   **Advanced (Elements 8-10):** 3 points per element. Score view is orange.
*   **Routine Completion:**
    *   After the 10th element, a message should be displayed indicating the routine is complete.
    *   At this point, only the "Reset" button is active.

### 3. Scoring Rules

*   The score must be kept between 0 and 20.
*   The maximum possible score is 20 (3*1 + 4*2 + 3*3 = 20).

## Technical Requirements

*   **Layouts:**
    *   Two separate layouts are required: one for portrait and one for landscape orientation.
    *   Each layout must use a different layout type (e.g., LinearLayout and ConstraintLayout).
*   **State Preservation:**
    *   The current score and element number must be saved and restored on device rotation using `onSaveInstanceState`.
*   **Localization:**
    *   The app must be usable in at least one additional language. All user-facing strings should be stored in `strings.xml`.
*   **Logging:**
    *   Logs must be implemented to track key events for debugging purposes, such as:
        *   Button clicks
        *   Score changes
        *   Element changes
        *   Rotation events
*   **Display:**
    *   The current element number must be displayed to the user.

## Building and Running

This is a standard Android project and can be built and run using Android Studio or the Gradle wrapper.

### Building the Project

```bash
./gradlew build
```

### Running the Project

```bash
./gradlew installDebug
./gradlew run
```

### Running Tests

```bash
./gradlew test
```