package com.luisleite.minhaescala.ui.components.form

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.rounded.NotificationAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.luisleite.minhaescala.data.local.json.decoderControl
import com.luisleite.minhaescala.data.local.json.encodeControl
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.data.local.model.ControlRule
import com.luisleite.minhaescala.data.local.model.Occurrence
import com.luisleite.minhaescala.ui.alarm.AlarmScheduler
import com.luisleite.minhaescala.ui.components.form.components.*
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GreenVital
import com.luisleite.minhaescala.ui.theme.RedAlert
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun FormOccurrence(
    commitment: Commitment?,
    isFormVisible: Boolean,
    onDismissRequest: () -> Unit,
    onSave: (String) -> Unit,
    isExpanded: Boolean = true,
    occurrenceDate: LocalDateTime?
) {
    Log.i("COMMITMENT", " $commitment")

    val context = LocalContext.current

    val currentControlRule =
        remember(occurrenceDate) {
            val controlRules = decoderControl(commitment?.control)
            return@remember controlRules[occurrenceDate?.toLocalDate().toString()]
        }

    var prefix by remember(commitment) {
        mutableStateOf<String?>(
            currentControlRule?.prefix
        )
    }

    var description by remember(commitment) {
        mutableStateOf(
            currentControlRule?.description ?: commitment?.description
        )
    }
    var color by remember(currentControlRule) {
        mutableStateOf(
            Color(currentControlRule?.color?.toInt() ?: commitment!!.color.toInt())
        )
    }

    var isAlarmEnabled by remember {
        mutableStateOf(currentControlRule?.isAlarmEnabled ?: commitment!!.isAlarmEnabled)
    }

    var isDropdownAlarmVisible by remember {
        mutableStateOf(false)
    }

    var reminder by remember {
        mutableStateOf(currentControlRule?.reminder ?: commitment!!.reminder ?: "30")
    }

    var marker by remember(currentControlRule) {
        mutableStateOf(
            currentControlRule?.marker
        )
    }

    if (isFormVisible) {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                usePlatformDefaultWidth = !isExpanded,
                windowTitle = "Formulário de compromisso"
            )
        ) {
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .shadow(
                        if (!isExpanded) 10.dp else 0.dp,
                        spotColor = BlueSerenity,
                        ambientColor = BlueSerenity
                    )
                    .clip(if (isExpanded) RectangleShape else RoundedCornerShape(6.dp)),
                color = GrayLight
            ) {
                Column() {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BlueSerenity)
                            .padding(if (isExpanded) 24.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.NotificationAdd,
                            contentDescription = null,
                            tint = GrayLight,
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .size(if (isExpanded) 28.dp else 20.dp),
                        )
                        Text(
                            "Perzonalizar ocorrência",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = if (isExpanded) 24.sp else 16.sp,
                            color = GrayLight,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Box(
                        modifier = if (isExpanded) {
                            Modifier
                                .fillMaxSize()
                                .padding(32.dp)
                                .shadow(elevation = 8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(GrayLight)
                        } else {
                            Modifier.padding(8.dp)
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(if (isExpanded) 24.dp else 12.dp)
                                .verticalScroll(
                                    rememberScrollState(),
                                    enabled = !isExpanded
                                ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

//                            Input(
//                                prefix, "Indicativo Textual",
//                                { newTitle -> prefix = newTitle },
//                                "Ex: EXTRA",
//                                Icons.Rounded.DriveFileRenameOutline
//                            )
                            MarkerInput(
                                selectedMarker = marker,
                                onMarkerSelected = { newMarker ->
                                    marker = newMarker
                                    prefix = newMarker.uppercase()
                                })
                            Input(
                                description, "Descrição (opcional)",
                                { newDesc -> description = newDesc },
                                "Ex: Hospital",
                                Icons.Default.Description
                            )
                            ColorInput(
                                label = "Marcador (opcional)",
                                colorSelected = color,
                                onColorChange = { newColor -> color = newColor },
                                indicatorSize = 36.dp
                            )
                            AlarmSwitcher(
                                isChecked = isAlarmEnabled,
                                onCheckChange = { isChecked -> isAlarmEnabled = isChecked })

                            AlarmDropdown(
                                isVisible = isAlarmEnabled,
                                isExpanded = isDropdownAlarmVisible,
                                onDismissRequest = { isDropdownAlarmVisible = false },
                                optionSelected = reminder,
                                changeOptionSelected = { reminder = it },
                                onExpandedChange = { isDropdownAlarmVisible = true }
                            )
                            Column(
                                verticalArrangement = Arrangement.spacedBy(
                                    if (isExpanded)
                                        16.dp
                                    else
                                        6.dp
                                )
                            ) {
                                Button(
                                    onClick = {
                                        val controlRules =
                                            decoderControl(commitment?.control).toMutableMap()
                                        val newOccurenceRule = ControlRule(
                                            prefix,
                                            marker,
                                            color.toArgb().toString(),
                                            description,
                                            isAlarmEnabled = isAlarmEnabled,
                                            reminder = reminder
                                        )
                                        controlRules[occurrenceDate?.toLocalDate().toString()] =
                                            newOccurenceRule
                                        onSave(encodeControl(controlRules.toMap()))
                                        if (isAlarmEnabled) {
                                            AlarmScheduler.scheduleOne(
                                                context, Occurrence(
                                                    id = commitment!!.id,
                                                    title = commitment.title,
                                                    date = occurrenceDate?.atZone(ZoneId.systemDefault())!!.toInstant(),
                                                    color = newOccurenceRule.color,
                                                    description = newOccurenceRule.description,
                                                    marker = newOccurenceRule.marker,
                                                    prefix = newOccurenceRule.prefix,
                                                    isAlarmEnabled = newOccurenceRule.isAlarmEnabled == true,
                                                    reminder = newOccurenceRule.reminder,
                                                )
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(
                                        vertical = if (isExpanded) 12.dp else 8.dp,
                                        horizontal = if (isExpanded) 24.dp else 16.dp
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 4.dp
                                    ),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GreenVital
                                    )
                                ) {

                                    Text(
                                        "Salvar Ocorrência",
                                        style = if (isExpanded) MaterialTheme.typography.bodyMedium
                                        else MaterialTheme.typography.labelMedium,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Button(
                                onClick = onDismissRequest,
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(
                                    vertical = if (isExpanded) 12.dp else 8.dp,
                                    horizontal = if (isExpanded) 24.dp else 16.dp
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RedAlert
                                )
                            ) {
                                Text(
                                    "Cancelar",
                                    style = if (isExpanded) MaterialTheme.typography.bodyMedium
                                    else MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}