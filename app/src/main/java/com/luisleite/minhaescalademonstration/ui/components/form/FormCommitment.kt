package com.luisleite.minhaescala.ui.components.form

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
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
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.ui.components.form.components.*
import com.luisleite.minhaescala.ui.theme.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*


fun transformCommitment(
    id: String? = null,
    title: String,
    description: String? = null,
    date: Long,
    frequency: Frequency,
    color: Color,
    alarmEnabled: Boolean,
    reminder: String? = null
): Commitment {

    val dateISOString = Instant.ofEpochMilli(date).toString()

    if (frequency == Frequency.ONCE) {
        return Commitment(
            title = title,
            dtstart = dateISOString,
            color = color.toArgb().toString(),
            isAlarmEnabled = alarmEnabled,
            reminder = reminder
        )
    }
    val ruleString =
        when (frequency) {
            Frequency.EVERY_DAY -> "FREQ=DAILY"
            Frequency.EVERY_WEEK -> "FREQ=WEEKLY"
            Frequency.EVERY_MONTH -> "FREQ=MONTHLY"
            Frequency.EVERY_YEAR -> "FREQ=YEARLY"
            Frequency.FORTY_EIGHT_HOURS -> "FREQ=DAILY;INTERVAL=2"
            Frequency.SEVENTY_TWO_HOURS -> "FREQ=DAILY;INTERVAL=3"
            Frequency.UTIL_DAYS -> "FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR"
            Frequency.MON_SAT -> "FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR,SA"
            Frequency.ONCE -> null
        }
    return Commitment(
        id = id ?: UUID.randomUUID().toString(),
        title = title,
        description = description,
        dtstart = dateISOString,
        color = color.toArgb().toString(),
        rruleString = ruleString,
        isAlarmEnabled = alarmEnabled,
        reminder = reminder
    )
}

enum class Frequency(val displayName: String) {
    ONCE("Uma vez"),
    EVERY_DAY("Todo dia"),
    EVERY_WEEK("Toda semana"),
    EVERY_MONTH("Todo mês"),
    EVERY_YEAR("Todo ano"),
    FORTY_EIGHT_HOURS("A cada 2 dias"),
    SEVENTY_TWO_HOURS("A cada 3 dias"),
    UTIL_DAYS("Dias úteis (Seg-sex)"),
    MON_SAT("Segunda a sábado");
}

fun parseRRuleToFrequency(rrule: String?): Frequency {
    if (rrule.isNullOrBlank()) return Frequency.ONCE
    val rule = rrule.uppercase()

    return when {

        rule.contains("INTERVAL=2") -> Frequency.FORTY_EIGHT_HOURS
        rule.contains("INTERVAL=3") -> Frequency.SEVENTY_TWO_HOURS

        rule.contains("BYDAY=MO,TU,WE,TH,FR,SA") -> Frequency.MON_SAT
        rule.contains("BYDAY=MO,TU,WE,TH,FR") -> Frequency.UTIL_DAYS

        rule.contains("DAILY") -> Frequency.EVERY_DAY
        rule.contains("WEEKLY") -> Frequency.EVERY_WEEK
        rule.contains("MONTHLY") -> Frequency.EVERY_MONTH
        rule.contains("YEARLY") -> Frequency.EVERY_YEAR

        else -> Frequency.ONCE
    }
}


@Composable
fun FormCommitment(
    modifier: Modifier = Modifier,
    isFormVisible: Boolean,
    onSave: (Commitment) -> Unit,
    onDismissRequest: () -> Unit,
    datetime: LocalDateTime? = null,
    isExpanded: Boolean = true,
    commitment: Commitment? = null
) {
    val context = LocalContext.current
    var infoDialog by remember { mutableStateOf(false) }

    var title by remember {
        mutableStateOf(
            commitment?.title ?: ""
        )
    }

    var description by remember {
        mutableStateOf(
            commitment?.description ?: ""
        )
    }

    var datetime by remember {
        mutableStateOf(
            datetime ?: if (commitment != null)
                Instant.parse(commitment.dtstart).atZone(ZoneId.systemDefault())
                    .toLocalDateTime() else LocalDateTime.now()
                .withHour(0).withMinute(0)
        )
    }
    var colorSelected by remember {
        mutableStateOf(
            if (commitment != null) Color(commitment.color.toInt()) else Black
        )
    }
    var repeat by remember {
        mutableStateOf(
            if (commitment != null)
                parseRRuleToFrequency(commitment.rruleString)
            else Frequency.ONCE
        )
    }

    var isAlarmEnabled by remember {
        mutableStateOf(commitment?.isAlarmEnabled ?: true)
    }

    var isDropdownAlarmVisible by remember {
        mutableStateOf(false)
    }
    var reminder by remember {
        mutableStateOf("30")
    }


    fun resetForm() {
        title = ""
        description = ""
        datetime
        colorSelected = Color.Black
        repeat = Frequency.ONCE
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
                modifier = modifier
                    .fillMaxSize()
                    .shadow(
                        if (!isExpanded) 10.dp else 0.dp,
                        spotColor = BlueSerenity,
                        ambientColor = BlueSerenity
                    )
                    .clip(if (isExpanded) RectangleShape else RoundedCornerShape(6.dp)),
                color = GrayLight
            ) {
                Column(modifier = if (isExpanded) Modifier.fillMaxSize() else Modifier) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BlueSerenity)
                            .padding(if (isExpanded) 16.dp else 12.dp),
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
                            text = if (commitment != null) "Editar Compromisso" else "Novo Compromisso",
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
                                .padding(24.dp)
                                .shadow(elevation = 8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(GrayLight)
                                .verticalScroll(
                                    rememberScrollState(),
                                )
                        } else {
                            Modifier
                                .padding(8.dp)
                                .verticalScroll(rememberScrollState())
                        },
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(if (isExpanded) 18.dp else 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Input(
                                title, "Título",
                                { newTitle -> title = newTitle },
                                "Ex: Trabalho",
                                Icons.Rounded.DriveFileRenameOutline
                            )
                            Input(
                                description, "Descrição",
                                { newDesc -> description = newDesc },
                                "Ex: Hospital",
                                Icons.Rounded.Description
                            )
                            DatePickerTextField(
                                "Data",
                                datetime.toLocalDate(),
                                { newDate ->
                                    datetime = datetime.with(newDate)
                                })
                            TimePickerTextField(
                                label = "Horário",
                                selectedTime = datetime.toLocalTime(),
                                onTimeSelected = { newTime ->
                                    datetime = datetime.with(newTime)
                                })

                            FrequencyInput(
                                selectedFrequency = repeat,
                                onFrequencyChange = { newFrequency -> repeat = newFrequency })
                            ColorInput(
                                colorSelected,
                                { color -> colorSelected = color },
                                indicatorSize = if (!isExpanded) 36.dp else 40.dp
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
                                        val hasExactAlarmPermission =
                                            AlarmScheduler.ensureCanScheduleExact(context)
                                        if (!hasExactAlarmPermission) {
                                            infoDialog = true
                                        } else {
                                            if (commitment != null) {
                                                AlarmScheduler.cancelAllAlarms(
                                                    context,
                                                    commitment
                                                )
                                            }
                                            val newCommitment = transformCommitment(
                                                id = commitment?.id,
                                                title = title.trim(),
                                                description = description.trim(),
                                                date = datetime.atZone(ZoneId.systemDefault())
                                                    .toInstant()
                                                    .toEpochMilli(),
                                                frequency = repeat,
                                                color = colorSelected,
                                                alarmEnabled = isAlarmEnabled,
                                                reminder =
                                                    if (isAlarmEnabled)
                                                        reminder
                                                    else null
                                            )
                                            onSave(newCommitment).run {
                                                if (newCommitment.isAlarmEnabled) {
                                                    AlarmScheduler.scheduleAlarm(
                                                        context,
                                                        newCommitment
                                                    )
                                                }
                                                onDismissRequest()
                                                resetForm()
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(
                                        vertical = 8.dp,
                                        horizontal = 16.dp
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
                                        "Salvar Compromisso",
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
                                    vertical = 8.dp,
                                    horizontal = 16.dp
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
        InfoDialog(isVisible = infoDialog, onDismissRequest = { infoDialog = false }, context)
    }
}

@Composable
fun InfoDialog(isVisible: Boolean, onDismissRequest: () -> Unit, context: Context) {
    if (isVisible) {
        Dialog(
            onDismissRequest,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 8.dp)
                    .background(GrayLight, RoundedCornerShape(6.dp))
                    .border(2.dp, GrayDark, RoundedCornerShape(6.dp))
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Column() {
                    Text(
                        "Você precisa dar permissão ao aplicativo - Minha Escala - para agendar alarmes.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Left,
                        letterSpacing = 1.2.sp,
                        lineHeight = 24.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = {
                                Log.d("ALARM", "Clicou em OK")
                                val intent =
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                context.startActivity(intent)
                                onDismissRequest()
                            },
                            border = BorderStroke(1.dp, BlueSerenity),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Ok",
                                color = BlueSerenity,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        TextButton(
                            onClick = onDismissRequest,
                            border = BorderStroke(1.dp, RedAlert),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Cancelar",
                                color = RedAlert,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
