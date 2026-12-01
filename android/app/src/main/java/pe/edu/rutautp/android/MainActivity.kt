package pe.edu.rutautp.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import pe.edu.rutautp.android.ui.RutaApp
import pe.edu.rutautp.android.ui.theme.RutaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            RutaTheme(darkTheme = darkOverride ?: isSystemInDarkTheme()) {
                RutaApp(
                    darkTheme = darkOverride ?: isSystemInDarkTheme(),
                    onDarkThemeChange = { darkOverride = it },
                )
            }
        }
    }
}
