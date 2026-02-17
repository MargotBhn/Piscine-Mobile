package com.example.diary_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diary_app.ui.theme.Diary_appTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.diary_app.ui.screens.Diary
import com.example.diary_app.ui.screens.Home
import com.example.diary_app.ui.screens.LoginChoice
import com.example.diary_app.viewModels.AuthViewModel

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

    val authViewModel: AuthViewModel = viewModel()
    val screen = authViewModel.screenValue.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()){
        Image(
            painter = painterResource(id = R.drawable.vecteezy_abstract_stripe_background_in_blue_and_orange_with_wavy_),
            contentDescription = "Background",
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentScale = ContentScale.Crop,

        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ){
        if (screen.value === AuthViewModel.Screens.HOME){
            Home(authViewModel = authViewModel)
        }
        else if (screen.value === AuthViewModel.Screens.LOGIN_CHOICE) {
            LoginChoice(authViewModel = authViewModel)
        }
        else if (screen.value === AuthViewModel.Screens.DIARY){
            Diary(authViewModel = authViewModel)
        }}
    }

}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Diary_appTheme {
        DiaryApp()
    }
}