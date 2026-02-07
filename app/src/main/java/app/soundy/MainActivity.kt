package app.soundy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import app.soundy.ui.AppRoot
import app.soundy.ui.theme.SoundyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoundyTheme {
                Surface(modifier = Modifier) {
                    AppRoot()
                }
            }
        }
    }
}
