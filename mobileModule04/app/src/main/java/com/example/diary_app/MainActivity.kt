package com.example.diary_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.diary_app.ui.theme.Diary_appTheme
import com.example.diary_app.viewModels.DiaryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diary_app.ui.components.LoginButton

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Diary_appTheme {
                DiaryApp()
            }

        }
    }
}

@Composable
fun DiaryApp() {

    val viewModel: DiaryViewModel = viewModel()


        LoginButton(viewModel = viewModel)


}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Diary_appTheme {
        DiaryApp()
    }
}