package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.MercaoListoDatabase
import com.example.data.remote.BcvApiService
import com.example.data.repository.MercaoListoRepository
import com.example.ui.MercaoListoApp
import com.example.ui.MercaoListoViewModel
import com.example.ui.theme.MercaoListoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#1B254B")),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )

        val database = MercaoListoDatabase.getInstance(applicationContext)
        val bcvApi = BcvApiService.create()
        val repository = MercaoListoRepository(applicationContext, database, bcvApi)
        val viewModel = ViewModelProvider(
            this,
            MercaoListoViewModel.Factory(repository)
        )[MercaoListoViewModel::class.java]

        setContent {
            MercaoListoTheme(darkTheme = false) {
                MercaoListoApp(viewModel = viewModel)
            }
        }
    }
}
