package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.velamedia.tv.app.VelaApplication
import com.velamedia.tv.ui.AppViewModel
import com.velamedia.tv.ui.VelaTvRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Lean immersive presentation suitable for Android TV / Google TV screens
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        val app = application as VelaApplication
        setContent {
            val viewModel: AppViewModel = viewModel(factory = AppViewModel.Factory(app.container))
            VelaTvRoot(viewModel = viewModel)
        }
    }
}
