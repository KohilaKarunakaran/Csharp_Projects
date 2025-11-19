package com.example.web

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.web.newui.BooksScreen
import com.example.web.newui.BooksViewModel
import com.example.web.ui.theme.WebTheme // keep if your template created it

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WebTheme { // or MaterialTheme if you prefer
                Surface(
                    modifier = Modifier.fillMaxSize(),        // 👈 add this
                    color = MaterialTheme.colorScheme.background
                ) {
                    val vm: BooksViewModel = viewModel()
                    BooksScreen(viewModel = vm)
                }
            }
        }
    }
}
