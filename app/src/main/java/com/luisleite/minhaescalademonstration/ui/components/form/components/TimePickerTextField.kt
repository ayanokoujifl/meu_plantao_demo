package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.GrayDark
import com.luisleite.minhaescala.ui.theme.GrayMedium
import com.luisleite.minhaescala.ui.theme.GreenVital
import com.luisleite.minhaescala.ui.theme.White
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerTextField(
    label: String,
    selectedTime: LocalTime,
    onTimeSelected: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    val formatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val formattedTime = selectedTime.format(formatter)

    if (showDialog) {
        CustomTimePickerDialog(
            onDismissRequest = { showDialog = false },
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            onConfirm = { hour, minute ->
                onTimeSelected(LocalTime.of(hour, minute))
            }
        )
    }

    TextField(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDialog = true },
        value = formattedTime,
        onValueChange = {},
        label = { Text(label, fontWeight = FontWeight.Normal) },
        leadingIcon = { Icon(imageVector = Icons.Default.AccessTime, contentDescription = "Hora") },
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
        singleLine = true,
        readOnly = true,
        enabled = false // Desabilita o foco e a digitação
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomTimePickerDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    initialHour: Int,
    initialMinute: Int
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Selecione a Hora",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
                TimePicker(
                    state = timePickerState, colors = TimePickerDefaults.colors(
                        selectorColor = BlueSerenity,
                        clockDialSelectedContentColor = White,
                        timeSelectorSelectedContainerColor = BlueSerenity.copy(alpha = 0.9f),
                        timeSelectorSelectedContentColor = White,
                        timeSelectorUnselectedContainerColor = GrayMedium.copy(alpha = 0.3f),
                        clockDialColor = GrayMedium.copy(alpha = 0.3f)
                    )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text(
                            "Cancelar",
                            color = Black,
                            fontWeight = FontWeight.Light
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            onConfirm(timePickerState.hour, timePickerState.minute)
                            onDismissRequest() // Fecha o diálogo
                        }
                    ) { Text("OK", color = Black, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}
