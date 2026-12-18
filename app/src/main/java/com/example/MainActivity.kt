package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.SessionManager
import com.example.data.ShortsDatabase
import com.example.data.ShortsRepository
import com.example.ui.KarthikShortsApp
import com.example.ui.ShortsViewModel
import com.example.ui.theme.KarthikShortsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val db = ShortsDatabase.getInstance(applicationContext)
        val sessionManager = SessionManager(applicationContext)
        val repository = ShortsRepository(
            context = applicationContext,
            dao = db.shortsDao(),
            sessionManager = sessionManager
        )
        val viewModel = ViewModelProvider(
            this,
            ShortsViewModel.Factory(repository)
        )[ShortsViewModel::class.java]

        setContent {
            KarthikShortsTheme {
                KarthikShortsApp(viewModel = viewModel)
            }
        }
    }
}
