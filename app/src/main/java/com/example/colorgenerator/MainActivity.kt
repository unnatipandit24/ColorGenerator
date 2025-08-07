package com.example.colorgenerator

import android.os.Bundle
import android.provider.ContactsContract.CommonDataKinds.Website.URL
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URL
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RandomColorGeneratorApp()
        }
    }
}

fun isLightColor(color: Color): Boolean {
    // This is a simple luminance calculation
    val r = color.red
    val g = color.green
    val b = color.blue
    return (r * 0.299 + g * 0.587 + b * 0.114) > 0.5
}

// Suspend function to make a network request to The Color API
private suspend fun fetchColorNameFromApi(hexCode: String): String {
    // We run the network request on the IO dispatcher to avoid blocking the main thread
    return withContext(Dispatchers.IO) {
        try {
            val url = URL("https://www.thecolorapi.com/id?hex=${hexCode.removePrefix("#")}")
            val connection = url.openConnection()
            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val jsonResponse = reader.use { it.readText() }
            reader.close()

            // Parse the JSON response
            val jsonObject = JSONObject(jsonResponse)
            val nameObject = jsonObject.getJSONObject("name")
            val name = nameObject.getString("value")
            name
        } catch (e: Exception) {
            e.printStackTrace()
            "Unnamed Color" // Return a fallback name on error
        }
    }
}

// Main Composable function for the random color generator app
@Composable
fun RandomColorGeneratorApp() {
    // State management for the color, hex code, and name
    var randomColor by remember { mutableStateOf(Color.White) }
    var hexCode by remember { mutableStateOf("#FFFFFF") }
    var colorName by remember { mutableStateOf("White") }

    // Coroutine scope for launching the API request
    val coroutineScope = rememberCoroutineScope()

    // Function to generate a new random color and update the state
    val generateNewColor = {
        val newColor = Color(Random.nextInt(256), Random.nextInt(256), Random.nextInt(256))
        randomColor = newColor
        val newHexCode = "#" + Integer.toHexString(newColor.toArgb()).substring(2).uppercase()
        hexCode = newHexCode

        // Launch a coroutine to fetch the color name from the API
        coroutineScope.launch {
            colorName = "Loading..." // Show a loading state while fetching
            colorName = fetchColorNameFromApi(newHexCode)
        }
    }

    // Use a LaunchedEffect to generate an initial color when the app starts
    LaunchedEffect(Unit) {
        generateNewColor()
    }

    // Determine the text color based on the background color's brightness
    val textColor = if (isLightColor(randomColor)) Color.Black else Color.White

    // UI layout using a Column to arrange elements vertically. The Column's background is the new color.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(randomColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // --- Color Information ---
        Text(
            text = "$colorName",
            fontSize = 28.sp,
            color = textColor
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "$hexCode",
            fontSize = 28.sp,
            color = textColor
        )

        Spacer(modifier = Modifier.height(50.dp))

        // --- Generate Button ---
        Button(
            onClick = { generateNewColor() },
            modifier = Modifier
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = textColor,
                contentColor = randomColor
            )
        ) {
            Text(
                text = "Generate New Color",
                fontSize = 18.sp
            )
        }
    }
}

// A preview function to see the composable in Android Studio
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    RandomColorGeneratorApp()
}
