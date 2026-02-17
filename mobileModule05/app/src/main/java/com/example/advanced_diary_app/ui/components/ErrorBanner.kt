package com.example.advanced_diary_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.advanced_diary_app.ui.theme.ErrorRed

@Composable
fun ErrorBanner(
    errorMessage : String,
){
    Surface(
        shape = RoundedCornerShape(50),
        color = ErrorRed.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, ErrorRed),
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Text(
            text = errorMessage,
            color = ErrorRed,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}