package com.advanced_weather_app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.advanced_weather_app.data.model.WeatherTabEnum
import com.advanced_weather_app.viewModels.WeatherViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomBar(
    adaptiveFontSize: TextUnit,
    viewModel: WeatherViewModel
) {

    val selectedIndex by viewModel.selectedIndex.collectAsState()
    BottomAppBar(
        containerColor = Color.Transparent
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
        ) {
            WeatherTabEnum.entries.forEachIndexed { index, dayTab ->
                Button(
                    onClick = {
                        viewModel.setSelectedIndex(index)
                    },
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
//                        containerColor = if (index != selectedIndex) MaterialTheme.colorScheme.surfaceContainer
//                        else MaterialTheme.colorScheme.background
                        containerColor = if (index != selectedIndex) Color(0xFFFFF8E1)
                            else Color(0xFFFFF9C4)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 5.dp, end = 5.dp)


                ) {
                    Column(


                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = dayTab.title,
                            fontSize = adaptiveFontSize,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.primary

                        )
                        Icon(
                            imageVector = if (index == selectedIndex) dayTab.iconSelected else dayTab.iconUnselected,
                            contentDescription = dayTab.title,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

            }

        }
    }
}
