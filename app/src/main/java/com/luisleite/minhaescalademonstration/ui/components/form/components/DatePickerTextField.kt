package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.GrayDark
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GreenVital
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerTextField(
    label: String,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    val formatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    val formattedDate = selectedDate.format(formatter)

    if (showDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneId.of("UTC")).toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val newDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                            onDateSelected(newDate)
                        }
                        showDialog = false
                    }
                ) {
                    Text(
                        "Confirmar",
                        color = Black,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(
                        "Cancelar",
                        color = Black,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            },
        ) {
            DatePicker(
                state = datePickerState, colors = DatePickerDefaults.colors(
                    containerColor = GrayLight,
                    titleContentColor = Black,
                    headlineContentColor = Black,
                    selectedDayContentColor = GrayLight,
                    selectedDayContainerColor = BlueSerenity,
                    selectedYearContainerColor = BlueSerenity,
                    currentYearContentColor = GreenVital,
                    todayDateBorderColor = BlueSerenity,
                    todayContentColor = Black,
                )
            )
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = true) { showDialog = true }
    ) {
        TextField(
            value = formattedDate,
            onValueChange = {},
            label = { Text(label, fontWeight = FontWeight.Normal) },
            readOnly = true,
            leadingIcon = {
                Icon(Icons.Default.DateRange, contentDescription = "Selecionar Data")
            },
            modifier = Modifier
                .fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                Black,
                unfocusedTextColor = GrayDark,
                focusedBorderColor = GreenVital,
                unfocusedBorderColor = GrayDark,
                disabledTextColor = GrayDark,
                disabledBorderColor = Black,
                disabledLabelColor = Black,
                disabledLeadingIconColor = Black
            ),
            enabled = false
        )
    }
}