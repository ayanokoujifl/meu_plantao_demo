package com.luisleite.minhaescala.ui.components.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.*

@Composable
fun MonthSelector(
    modifier: Modifier = Modifier,
    currentMonth: Int,
    currentYear: Int,
    onMonthMinus: () -> Unit,
    onMonthPlus: () -> Unit,
    onDateChanged: (Int, Int) -> Unit
) {
    val localePtBr = Locale("pt", "BR")

    var isDialogVisible by remember { mutableStateOf(false) }

    val currentMonthString = Month.of(currentMonth)

    val monthName = currentMonthString.getDisplayName(TextStyle.FULL, localePtBr).replaceFirstChar {
        it.uppercase()
    }

    if (isDialogVisible) {
        MonthYearPickerDialog(
            initialMonth = currentMonth,
            initialYear = currentYear,
            onDateSelected = { month, year ->
                onDateChanged(month, year)
                isDialogVisible = false
            },
            onDismissRequest = { isDialogVisible = false }
        )
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onMonthMinus() }) {
            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Mês anterior")
        }
        Box(
            modifier = Modifier
                .clickable { isDialogVisible = true }
                .padding(8.dp)
        ) {
            Text(
                "$monthName  -  $currentYear",
                style = MaterialTheme.typography.bodyLarge,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
                fontWeight = if (currentMonth == LocalDate.now().monthValue) FontWeight.SemiBold else
                    FontWeight.Normal
            )
        }
        IconButton(onClick = { onMonthPlus() }) {
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}