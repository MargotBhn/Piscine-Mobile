package com.example.weatherappmaison.ui.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.weatherappmaison.data.model.WeatherDays
import com.example.weatherappmaison.viewModel.WeatherAppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomBar(
    tabClicked: (Int) -> Unit,
    adaptiveFontSize: TextUnit,
    viewModel: WeatherAppViewModel = viewModel()
) {
    BottomAppBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
        ) {
            WeatherDays.entries.forEachIndexed { index, dayTab ->
                Button(
                    onClick = {
                        tabClicked(index)
                    },
                    shape = RoundedCornerShape(100),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (index != weatherAppViewModel.selectedTabIndex) MaterialTheme.colorScheme.surfaceContainer
                        else MaterialTheme.colorScheme.background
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
                            imageVector = if (index == weatherAppViewModel.selectedTabIndex) dayTab.iconSelected else dayTab.iconUnselectec,
                            contentDescription = dayTab.title,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

            }

        }
    }
}



