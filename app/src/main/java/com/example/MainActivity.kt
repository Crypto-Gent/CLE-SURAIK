package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.data.AppDatabase
import com.example.data.CLERepository
import com.example.ui.CLEViewModel
import com.example.ui.CLEViewModelFactory
import com.example.ui.MainScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize database and repository using lifecycleScope
        val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = CLERepository(
            handoutDao = database.handoutDao(),
            questionDao = database.questionDao(),
            quizStatsDao = database.quizStatsDao(),
            forumDao = database.forumDao(),
            studyPlanDao = database.studyPlanDao()
        )

        // Instantiate Viewmodel with standard Factory
        val viewModel: CLEViewModel by viewModels {
            CLEViewModelFactory(repository)
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = com.example.ui.SlateBackground
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}
