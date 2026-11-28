package com.example.citytransport

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.citytransport.navigation.NavigationApp
import com.example.citytransport.ui.theme.CityTransportTheme
import com.example.citytransport.viewmodel.HomeViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CityTransportTheme {
                NavigationApp()
            }
        }
    }
}
