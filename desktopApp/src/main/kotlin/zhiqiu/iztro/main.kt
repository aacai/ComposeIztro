package zhiqiu.iztro

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import zhiqiu.app.destiny.oinkcompat.MaterialThemeHost

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ComposeIztro",
    ) {
        MaterialThemeHost(darkTheme = false) {
            App()
        }
    }
}
