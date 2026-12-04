# Overview

This was an exercise in learning how to convert a basic recipe organizer app into a mobile app. This was intended to further my learning in Kotlin and Android Studio.

This is a recipe organizer. There is a homepage with three options: Add a recipe, list all recipes, or search for a recipe by title, ingredient or tag.The user can delete and edit recipes at several points, including drag-and-drop reordering of ingredient and instruction lists. 

This app uses local storage and will start for a new user with an empty library. If the user would like to 'seed' the app with some ready-made recipe entries, please do the following:
- Install and run the app on an Android emulator
- Stop the application
- Navigate to Device Explorer in Android Studio (View > Tool Windows > Device Explorer)
- Navigate to data/data/com.example.recipeorganizer/files/ .
- Upload the file named recipes.json found in the sample-data directory 
- Restart the app

The purpose for creating this app was to create a mobile app that is both functional and useful.

{Provide a link to your YouTube demonstration.  It should be a 4-5 minute demo of the app running and a walkthrough of the code.}

[Software Demo Video](https://youtu.be/e2IPxCE1keE)

# Development Environment
- Kotlin
- Android Studio - IDE
- Gradle
- Android SDK
- Git and GitHub
- JSON
- Jetpack Compose
- Material 3
- Kotlinx Serialization JSON
- AndroidX Core KTX
- AndroidX Activity Compose
- AndroidX Lifecycle Runtime KTX
- Compose Material Icons Core
- Compose Foundation
- Compose Animation
- Compose Runtime

# Useful Websites

{Make a list of websites that you found helpful in this project}
* [Android Developers](https://developer.android.com/)
* [ChatGPT](https://chatgpt.com/)
* [Google Fonts](https://fonts.google.com/?preview.script=Latn)
* [MaterialDesign](https://m3.material.io/)

# Future Work

{Make a list of things that you need to fix, improve, and add in the future.}
* Make tag listings at the end of the recipe card clickable to return a list of all recipes with that tag
* Allow the user to add photos and store them on a recipe
* Add a notes section to the Add Recipe function
* Consider connecting to a database for large recipe storage