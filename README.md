**Random Color Generator (Android App)**

This is a simple Android application that generates a random color, displays its hexadecimal code, and fetches its official name from an external API. It's built using modern Android development practices to showcase a clean, reactive, and network-integrated user interface.


**Features**

a. Random Color Generation: Tapping a button generates a new random color for the entire screen background.

b. Dynamic UI: The background color of the app changes, and the text color is automatically adjusted to ensure readability (black or white).

c. Hex Code Display: The hexadecimal code of the current color is displayed prominently on the screen.

d. External API Integration: The app connects to the The Color API (thecolorapi.com) to find and display the official name for the generated hex code.

e. Loading State: A "Loading..." state is shown while the app waits for the API response, providing a smooth user experience.



**Technical Stack**

a. Kotlin: The primary programming language.

b. Jetpack Compose: Used for building the entire declarative user interface.

c. Kotlin Coroutines: The chosen framework for handling asynchronous tasks, specifically for making network requests without blocking the UI thread.

d. Android SDK: The core platform libraries for Android development.

e. JSON: Used for parsing the data received from the API.




**How to Run the Project**

a. Open in Android Studio: Open the project in Android Studio, which will automatically configure the necessary dependencies.

b. Add Internet Permission: To allow the app to connect to the API, you must add the internet permission to your AndroidManifest.xml file.

      <uses-permission android:name="android.permission.INTERNET" />

c. Run the App: Build and run the app on an emulator or a physical Android device.




**Key Architectural Details**

a. The core functionality of the app is driven by a few key concepts:

b. State Management: The app's state, including the current color, hex code, and color name, is managed using Jetpack Compose's remember { mutableStateOf(...) }. Any changes to these state variables automatically trigger a UI update.

c. Asynchronous Network Call: The fetchColorNameFromApi is a suspend function that uses withContext(Dispatchers.IO) to perform the network request on a background thread. This is essential for keeping the UI responsive.

d. Coroutine Scopes: A rememberCoroutineScope is used to launch the network call. This ensures that the coroutine is tied to the lifecycle of the composable, preventing memory leaks if the user navigates away from the screen.

