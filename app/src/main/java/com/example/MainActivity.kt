package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BalajiRepository
import com.example.data.local.BalajiDatabase
import com.example.ui.BalajiApp
import com.example.ui.BalajiViewModel
import com.example.ui.theme.BalajiFiberTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = BalajiDatabase.getInstance(applicationContext)
        val repository = BalajiRepository(database.balajiDao())

        setContent {
            BalajiFiberTheme {
                val balajiViewModel: BalajiViewModel = viewModel(
                    factory = BalajiViewModel.Factory(repository)
                )
                BalajiApp(viewModel = balajiViewModel)
            }
        }
    }
}
