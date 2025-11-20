package com.example.diary_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.tooling.preview.Preview
import com.example.diary_app.ui.theme.Diary_appTheme
import com.example.diary_app.viewModels.DiaryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diary_app.ui.screens.Diary
import com.example.diary_app.ui.screens.LoginButton
import com.example.diary_app.ui.screens.LoginChoice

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
    val screen = viewModel.ScreenValue.collectAsState()


    if (screen.value === DiaryViewModel.Screens.LOGIN_BUTTON){
        LoginButton(viewModel = viewModel)
    }
    else if (screen.value === DiaryViewModel.Screens.LOGIN_CHOICE) {
        LoginChoice(viewModel = viewModel)
    }
    else if (screen.value === DiaryViewModel.Screens.DIARY){
        Diary(viewModel = viewModel)
    }



}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Diary_appTheme {
        DiaryApp()
    }
}