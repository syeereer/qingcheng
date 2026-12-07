package com.qingcheng.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.qingcheng.app.ui.QingChengApp
import com.qingcheng.app.ui.QingChengViewModel
import com.qingcheng.app.ui.theme.QingChengTheme
import com.qingcheng.app.domain.MealType

class MainActivity : ComponentActivity() {
    private val viewModel: QingChengViewModel by viewModels {
        QingChengViewModel.factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleDebugInput(intent)
        enableEdgeToEdge()
        setContent {
            QingChengTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    QingChengApp(viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDebugInput(intent)
    }

    private fun handleDebugInput(intent: Intent?) {
        if (!BuildConfig.DEBUG) return
        val exerciseText = intent?.getStringExtra(DEBUG_EXERCISE_TEXT)?.takeIf { it.isNotBlank() }
        if (exerciseText != null) {
            viewModel.openExerciseSheet()
            viewModel.updateExerciseText(exerciseText)
            viewModel.estimateExercise()
            return
        }
        val mealText = intent?.getStringExtra(DEBUG_MEAL_TEXT)?.takeIf { it.isNotBlank() } ?: return
        viewModel.openMealSheet(MealType.LUNCH)
        viewModel.updateMealText(mealText)
    }

    private companion object {
        const val DEBUG_MEAL_TEXT = "debug_meal_text"
        const val DEBUG_EXERCISE_TEXT = "debug_exercise_text"
    }
}
