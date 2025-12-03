package com.luisleite.minhaescala.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChangeCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.luisleite.minhaescala.ui.components.form.components.ColorInput
import com.luisleite.minhaescala.ui.components.form.components.DatePickerTextField
import com.luisleite.minhaescala.ui.components.form.components.TimePickerTextField
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.GrayDark
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GrayMedium
import com.luisleite.minhaescala.ui.theme.GreenVital
import com.luisleite.minhaescala.ui.theme.RedAlert
import com.luisleite.minhaescala.ui.theme.White
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun ChangeItinerary(
    isVisible: Boolean,
    onDismissRequest: () -> Unit,
    title: String?,
    onSave: (newDateOccurrence: LocalDateTime) -> Unit,
    color: Color,
    onColorChange: (Color) -> Unit,
    oldDateOccurrence: LocalDateTime?
) {

    var newDateOccurence by remember {
        mutableStateOf(
            oldDateOccurrence?.atZone(ZoneId.systemDefault()) ?: LocalDateTime.now()
                .atZone(ZoneId.systemDefault()).withHour(0)
                .withMinute(0)
        )
    }



    if (isVisible) {
        Dialog(onDismissRequest) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GrayLight, RoundedCornerShape(8.dp))
                    .padding(24.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ChangeCircle,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = GrayDark
                        )
                        Text(
                            "Trocar escala",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleLarge,
                            color = GrayDark
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier
                            .padding(vertical = 12.dp), thickness = 2.dp, color = GrayMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint = BlueSerenity.copy(blue = 1f, red = 0.01f),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "$title",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BlueSerenity.copy(blue = 1f, red = 0.01f)
                        )
                    }
                    DatePickerTextField(
                        label = "Qual dia será seu plantão?",
                        selectedDate = newDateOccurence!!.toLocalDate(),
                        onDateSelected = {
                            newDateOccurence = LocalDateTime.of(it, newDateOccurence.toLocalTime())
                                .atZone(ZoneId.systemDefault())
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TimePickerTextField(
                        "Qual horário?",
                        newDateOccurence.toLocalTime(),
                        onTimeSelected = {
                            newDateOccurence =
                                LocalDateTime.of(newDateOccurence.toLocalDate(), it).atZone(
                                    ZoneId.systemDefault()
                                )
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ColorInput(
                        label = "(Opcional)",
                        colorSelected = color,
                        onColorChange = onColorChange,
                    )
                    Spacer(
                        modifier = Modifier.height(16.dp),
                    )
                    Button(
                        onClick = {
                            onSave(
                                newDateOccurence
                                    .toLocalDateTime()
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GreenVital,
                            contentColor = White
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(8.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation =
                                4.dp
                        )
                    ) {
                        Text(text = "Confirmar Troca", style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = onDismissRequest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RedAlert,
                            contentColor = White
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(8.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(text = "Cancelar", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}