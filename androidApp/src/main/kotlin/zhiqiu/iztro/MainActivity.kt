package zhiqiu.iztro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import zhiqiu.app.destiny.oinkcompat.MaterialThemeHost

@Composable
fun AppHost() {
    MaterialThemeHost(darkTheme = false) {
        App()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppHost()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    AppHost()
}
