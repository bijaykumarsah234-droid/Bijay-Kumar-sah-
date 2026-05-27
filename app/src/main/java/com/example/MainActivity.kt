package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.SchoolAppContent
import com.example.ui.SchoolViewModel
import com.example.ui.SchoolViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize our App ViewModel with context factory
    val viewModel = ViewModelProvider(this, SchoolViewModelFactory(application))[SchoolViewModel::class.java]

    setContent {
      MyApplicationTheme {
        SchoolAppContent(viewModel = viewModel)
      }
    }
  }
}
