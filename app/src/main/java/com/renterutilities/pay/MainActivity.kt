package com.renterutilities.pay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.renterutilities.pay.ui.RenterUtilitiesApp
import com.renterutilities.pay.ui.theme.RenterUtilitiesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as RenterUtilitiesApplication).container
        setContent {
            RenterUtilitiesTheme {
                RenterUtilitiesApp(container = container)
            }
        }
    }
}
