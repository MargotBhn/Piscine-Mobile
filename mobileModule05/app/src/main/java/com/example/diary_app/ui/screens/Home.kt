package com.example.diary_app.ui.screens

import androidx.compose.ui.graphics.Color
import android.graphics.fonts.FontFamily
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.diary_app.ui.components.DiaryPrimaryButton
import com.example.diary_app.ui.components.SignInButton
import com.example.diary_app.ui.theme.BlancCasse
import com.example.diary_app.ui.theme.TitleFontFamily
import com.example.diary_app.viewModels.AuthViewModel
import com.example.diary_app.R
import com.example.diary_app.ui.theme.Bleu
import com.example.diary_app.ui.theme.Orange


@Composable
fun Home( authViewModel: AuthViewModel){

    val user by authViewModel.user.collectAsStateWithLifecycle()



    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,

        ) {
        Text(
            modifier = Modifier
                .padding(horizontal = 40.dp, vertical = 16.dp),
            text = "Welcome to your Diary",
            fontSize = 45.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = TitleFontFamily,
            lineHeight = 52.sp,
            color = BlancCasse,
            textAlign = TextAlign.Center

        )

        Spacer(modifier = Modifier.size(40.dp))

        DiaryPrimaryButton(
            modifier = Modifier
                .padding(16.dp),
            backgroundColor = Orange.copy(alpha = 0.1f),
            text = "Login",
            textColor = Orange,
            fontSize = 18.sp,
            borderStroke = BorderStroke(width = 1.dp, color = Orange),
            onClick = {
                if (user != null){
                    authViewModel.setScreenState(AuthViewModel.Screens.DIARY)
                }
                else{
                    authViewModel.setScreenState(AuthViewModel.Screens.LOGIN_CHOICE)
                }
            },

        )
    }
}