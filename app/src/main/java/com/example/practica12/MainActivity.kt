package com.example.practica12
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practica12.presentation.PokeViewModel
import com.example.practica12.presentation.PokedexApp
import com.example.practica12.ui.theme.PokedexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PokedexTheme {
                val vm: PokeViewModel = viewModel()
                PokedexApp(vm)
            }
        }
    }
}
