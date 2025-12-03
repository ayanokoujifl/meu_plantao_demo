package com.luisleite.minhaescala.ui.components.form

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GrayMedium
import com.luisleite.minhaescala.ui.theme.GreenVital
import com.luisleite.minhaescala.ui.theme.RedAlert
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun AdditionDialog(
    commitment: Commitment? = null,
    isVisible: Boolean,
    onDismissRequest: () -> Unit,
    selectedDate: LocalDateTime,
    onDateChange: (LocalDateTime) -> Unit,
    onSave: () -> Unit
) {
    if (isVisible && commitment != null) {


        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atZone(ZoneId.of("UTC")).toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            colors = DatePickerDefaults.colors(
                containerColor = GrayLight,
                dividerColor = BlueSerenity
            ),
            shape = RoundedCornerShape(16.dp),
            onDismissRequest = onDismissRequest,
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val commitmentDate =
                                Instant.parse(commitment.dtstart)
                                    .atZone(ZoneId.of("UTC"))
                                    .toLocalDateTime()
                            val newDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .withHour(commitmentDate.hour)
                                .withMinute(commitmentDate.minute)
                                .toLocalDateTime()
                            onDateChange(newDate)
                        }
                        onSave()
                        onDismissRequest()
                    }
                ) { Text("Adicionar", color = Black, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { onDismissRequest() }) {
                    Text(
                        "Cancelar",
                        color = RedAlert,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        ) {
            DatePicker(
                title = {
                    Text(
                        "Adicionar ocorrência ao dia:",
                        modifier = Modifier.padding(start = 24.dp, top = 20.dp),
                        color = Black,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }, state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = GrayLight,
                    titleContentColor = Black,
                    headlineContentColor = Black,
                    selectedDayContentColor = GrayLight,
                    selectedDayContainerColor = GreenVital,
                    selectedYearContainerColor = GreenVital,
                    currentYearContentColor = BlueSerenity,
                    todayDateBorderColor = BlueSerenity,
                    todayContentColor = Black,
                ),
                modifier = Modifier
                    .drawBehind {
                        val strokeWidth = 2.dp.toPx()
                        val y = size.height
                        drawLine(
                            color = GrayMedium,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = strokeWidth
                        )
                    }
            )
        }
    }
}