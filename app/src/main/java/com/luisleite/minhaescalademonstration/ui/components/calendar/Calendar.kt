package com.luisleite.minhaescala.ui.components.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.data.local.model.Occurrence
import com.luisleite.minhaescala.ui.utils.getOcurrencesForDay
import com.luisleite.minhaescala.ui.utils.getUpcomingOcurrences
import java.time.LocalDate

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun CalendarCommitments(
    modifier: Modifier = Modifier,
    currentDay: Int = LocalDate.now().dayOfMonth,
    commitments: List<Commitment> = emptyList<Commitment>(),
    isTablet: Boolean = false
) {

    val daysOfWeek = listOf("D", "S", "T", "Q", "Q", "S", "S")

    var currentDate by remember { mutableStateOf(LocalDate.now()) }

    val onMonthMinus = {
        currentDate = currentDate.minusMonths(1)
    }

    val onMonthPlus = {
        currentDate = currentDate.plusMonths(1)
    }

    val onYearChange = { year: Int ->
        currentDate = currentDate.withYear(year)
    }

    var occurrences: List<Occurrence> by remember(commitments, currentDate) {
        mutableStateOf(
            getUpcomingOcurrences(commitments, currentDate.year, currentDate.monthValue)
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 32.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MonthSelector(
            modifier = Modifier.then(if (isTablet) Modifier.widthIn(max = 400.dp) else Modifier.fillMaxWidth()),
            currentDate.monthValue,
            onMonthMinus = onMonthMinus,
            onMonthPlus = onMonthPlus,
            currentYear = currentDate.year,
            onDateChanged = { month, year ->
                currentDate = currentDate.withMonth(month).withYear(year)
            }
        )
        Row(
            modifier = Modifier
                .then(if (isTablet) Modifier.widthIn(max = 400.dp) else Modifier.fillMaxWidth())
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            daysOfWeek.forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))


        val firstDayOfMonth = LocalDate.of(currentDate.year, currentDate.monthValue, 1)
        val daysInMonth = firstDayOfMonth.lengthOfMonth()

        val startOffset = firstDayOfMonth.dayOfWeek.value % 7

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .heightIn(300.dp, 900.dp)
                .then(if (isTablet) Modifier.widthIn(max = 400.dp) else Modifier.fillMaxWidth()),
            userScrollEnabled = false
        ) {
            items(startOffset) {
                Box(modifier = Modifier.size(36.dp))
            }
            items(daysInMonth) { dayIndex ->
                val day = dayIndex + 1

                val ocurrencesForDay =
                    getOcurrencesForDay(
                        LocalDate.of(
                            currentDate.year,
                            currentDate.monthValue,
                            day
                        ),
                        occurrences
                    )

                DayCell(
                    day = day,
                    isToday = (day == currentDay &&
                            currentDate.monthValue == LocalDate.now().monthValue &&
                            currentDate.year == LocalDate.now().year),
                    occurrences = ocurrencesForDay,
                    month = currentDate.month,
                    year = currentDate.year
                )
            }
        }

    }
}



