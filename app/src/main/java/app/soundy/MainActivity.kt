package app.soundy

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.soundy.ui.AppRoot
import app.soundy.ui.theme.SoundyTheme

class MainActivity : ComponentActivity() {

    private var latestOAuthUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        latestOAuthUri = intent?.data

        setContent {
            SoundyTheme {
                Surface(modifier = Modifier) {
                    AppRoot(initialOAuthUri = latestOAuthUri)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        latestOAuthUri = intent.data
        // AppRoot listens only to initial; for subsequent, Activity recreation isn't guaranteed.
        // For now, we simply recreate to deliver the newest deep link.
        recreate()
    }
}
