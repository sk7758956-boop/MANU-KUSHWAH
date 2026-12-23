package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AdminPreferences
import com.example.data.AppDatabase
import com.example.data.ShopRepository
import com.example.ui.navigation.NewPrakashAppShell
import com.example.ui.theme.NewPrakashMobileTheme
import com.example.ui.viewmodel.ShopViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ShopRepository(database.shopDao())
        val adminPreferences = AdminPreferences(applicationContext)
        val viewModel = ViewModelProvider(
            this,
            ShopViewModel.Factory(repository, adminPreferences)
        )[ShopViewModel::class.java]

        setContent {
            NewPrakashMobileTheme {
                NewPrakashAppShell(viewModel = viewModel)
            }
        }
    }
}
