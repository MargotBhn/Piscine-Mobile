package com.example.advanced_diary_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import com.example.advanced_diary_app.ui.theme.BlancCasse

@Composable
fun DiaryIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon : Painter,
    iconColor : Color = BlancCasse,
    iconModifier : Modifier = Modifier,
    border: BorderStroke? = null,
    contentDescription : String,
    backgroundColor : Color = Color.Transparent
){
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        color = backgroundColor,
        border = border

    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = iconModifier
            )
        }
    }
}