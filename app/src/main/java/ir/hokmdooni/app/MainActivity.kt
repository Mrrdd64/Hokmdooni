package ir.hokmdooni.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ir.hokmdooni.designsystem.HokmdooniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HokmdooniTheme { HokmdooniApp() } }
    }
}
