package com.example.advanced_diary_app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.advanced_diary_app.data.models.Diary
import com.example.advanced_diary_app.ui.components.DisplayEntry
import com.example.advanced_diary_app.ui.components.ListEntries
import com.example.advanced_diary_app.ui.theme.BlancCasse
import com.example.advanced_diary_app.ui.theme.Bleu
import com.example.advanced_diary_app.ui.theme.Orange
import com.example.advanced_diary_app.viewModels.DiaryViewModel
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale


@Composable
fun CalendarPage(
    diaryViewModel: DiaryViewModel
) {
    var listEntriesDates by remember { mutableStateOf<List<LocalDate>?>(null) }
    val entries by diaryViewModel.diaryList.collectAsStateWithLifecycle()

    listEntriesDates = entries.map { entry ->
        entry.date.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
    }

    val currentMonth = remember { YearMonth.now() }
    val startMonth = remember { currentMonth.minusMonths(100) }
    val endMonth = remember { currentMonth }
    val daysOfWeek = daysOfWeek(firstDayOfWeek = DayOfWeek.MONDAY)
    var selectedDate by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }

    var selectedEntry by remember { mutableStateOf<Diary?>(null) }

    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = daysOfWeek.first()
    )

//    Recalcule seulement si sectedDate ou entries change
//    Equivalent launchedEffect mais pour calculs synchrones
    val selectedEntries = remember(selectedDate, entries) {
        entries.filter { entry ->
            entry.date.toDate().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate() == selectedDate
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(20.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(color = BlancCasse)

            ) {
                // -------------------------------------
                //              Calendar
                // -------------------------------------
                HorizontalCalendar(
                    state = state,
                    dayContent = { day ->
                        Day(
                            day,
                            isSelected = selectedDate == day.date,
                            listEntriesDates = listEntriesDates,
                            onClick =
                                { day ->
                                    selectedDate = if (selectedDate == day.date) null else day.date
                                }
                        )
                    },
                    monthHeader = { month -> MonthHeader(month, daysOfWeek) }
                )
            }
            // -------------------------------------
            //              Diary Entries
            // -------------------------------------
            Row(modifier = Modifier.weight(1f)) {
                if (selectedEntries.isNotEmpty()) {
                    ListEntries(
                        diary = selectedEntries,
                        selectEntry = { selectedEntry = it }
                    )
                }
            }
        }


        // -------------------------------------
        //      Display Selected Entry
        // -------------------------------------
        selectedEntry?.let {
            DisplayEntry(
                entry = it,
                onDismiss = {
                    selectedEntry = null
                    diaryViewModel.setIsLoading(false)
                },
                diaryViewModel = diaryViewModel
            )
        }
    }
}

@Composable
fun Day(
    day: CalendarDay,
    isSelected: Boolean,
    listEntriesDates: List<LocalDate>?,
    onClick: (CalendarDay) -> Unit
) {
    val hasEntries = listEntriesDates?.contains(day.date) == true
    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(
                enabled = day.position == DayPosition.MonthDate,
                onClick = { onClick(day) }
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .then(
                    if (isSelected) Modifier.border(2.dp, Orange, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                color = if (day.position == DayPosition.MonthDate && day.date <= LocalDate.now()) Bleu else Color.Gray,
                fontWeight = if(day.date == LocalDate.now()) FontWeight.ExtraBold else FontWeight.Medium

            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(color = if (hasEntries) Orange else Color.Transparent)
        )

    }
}

@Composable
private fun MonthHeader(calendarMonth: CalendarMonth, daysOfWeek: List<DayOfWeek>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,

            ) {
            Text(
                textAlign = TextAlign.Center,
                text = "${calendarMonth.yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${calendarMonth.yearMonth.year}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Bleu
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            for (dayOfWeek in daysOfWeek) {
                Text(
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    fontWeight = FontWeight.Bold,
                    color = Bleu
                )
            }

        }

    }
}