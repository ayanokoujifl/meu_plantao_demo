package com.luisleite.minhaescala.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChangeCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.luisleite.minhaescala.data.local.json.decoderControl
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.data.local.model.Occurrence
import com.luisleite.minhaescala.ui.alarm.AlarmScheduler
import com.luisleite.minhaescala.ui.components.form.AdditionDialog
import com.luisleite.minhaescala.ui.components.form.ChangeItinerary
import com.luisleite.minhaescala.ui.components.form.FormCommitment
import com.luisleite.minhaescala.ui.components.form.FormOccurrence
import com.luisleite.minhaescala.ui.theme.*
import com.luisleite.minhaescala.ui.utils.CommitmentUIState
import com.luisleite.minhaescala.ui.viewmodel.CommitmentViewModel
import java.time.LocalDateTime
import java.time.ZoneId

sealed class OptionItem {
    data class CommitmentItem(val commitment: Commitment?) : OptionItem()
    data class OcurrenceItem(val occurrence: Occurrence?) : OptionItem()
}

@Composable
fun CommitmentOptions(
    optionItem: com.luisleite.minhaescala.ui.components.OptionItem,
    isVisible: Boolean,
    onDismissRequest: () -> Unit,
    viewModel: CommitmentViewModel = hiltViewModel(),
    commitmentId: String? = null
) {
    val context = LocalContext.current
    var isFormVisible by remember { mutableStateOf(false) }
    var occurrenceDate by remember { mutableStateOf<LocalDateTime?>(null) }


    var isDatePickerVisible by remember { mutableStateOf(false) }
    var isChangeItineraryVisible by remember { mutableStateOf(false) }
    var isFormOccurrenceVisible by remember { mutableStateOf(false) }


    val state by viewModel.commitmentState.collectAsState()

    LaunchedEffect(commitmentId) {
        if (commitmentId != null) {
            viewModel.getCommitmentById(commitmentId)
        }
    }

    if (isVisible) {
        Dialog(
            onDismissRequest, properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GrayLight, RoundedCornerShape(4.dp))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    when (state) {
                        is CommitmentUIState.Loading -> {
                            CircularProgressIndicator(color = BlueSerenity)
                        }

                        is CommitmentUIState.Success -> {
                            val commitment = (state as CommitmentUIState.Success).commitment

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    " ${commitment.title.replaceFirstChar { it.uppercase() }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 16.dp),
                                thickness = 1.4.dp,
                                color = GrayMedium
                            )
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                when (optionItem) {
                                    is OptionItem.CommitmentItem -> {
                                        commitment.description?.let {
                                            Text(
                                                it,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign = TextAlign.Center
                                            )
                                            HorizontalDivider()
                                        }
                                        OptionButton(
                                            color = BlueSerenity,
                                            icon = Icons.Outlined.Edit,
                                            text = "Editar Compromisso",
                                            onClick = { isFormVisible = true }
                                        )
                                        HorizontalDivider()
                                        OptionButton(
                                            color = GreenVital,
                                            icon = Icons.Default.PlusOne,
                                            text = "Adicionar ocorrência",
                                            onClick = { isDatePickerVisible = true }
                                        )
                                        HorizontalDivider()
                                        OptionButton(
                                            color = RedAlert,
                                            icon = Icons.Filled.Delete,
                                            text = "Deletar compromisso",
                                            onClick = {
                                                viewModel.deleteCommitment(commitment)
                                                onDismissRequest()
                                            }
                                        )
                                    }

                                    is OptionItem.OcurrenceItem -> {
                                        occurrenceDate =
                                            optionItem.occurrence!!.date?.atZone(ZoneId.systemDefault())
                                                ?.toLocalDateTime()
                                        val description = optionItem.occurrence.description
                                            ?: commitment.description
                                        val prefix = optionItem.occurrence.prefix
                                        if (description != null) {
                                            Text(
                                                description,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign = TextAlign.Center
                                            )
                                            HorizontalDivider()
                                        }
                                        OptionButton(
                                            color = BlueSerenity,
                                            icon = Icons.Outlined.ChangeCircle,
                                            text = "Trocar Escala",
                                            onClick = { isChangeItineraryVisible = true }

                                        )
                                        HorizontalDivider()
                                        OptionButton(
                                            color = GreenVital,
                                            icon = Icons.Outlined.Edit,
                                            text = "Editar Ocorrência",
                                            onClick = {
                                                occurrenceDate =
                                                    optionItem.occurrence.date!!.atZone(
                                                        ZoneId.systemDefault()
                                                    ).toLocalDateTime()
                                                isFormOccurrenceVisible = true
                                            }
                                        )
                                        HorizontalDivider()
                                        OptionButton(
                                            color = RedAlert,
                                            icon = Icons.Filled.ExposureNeg1,
                                            text = "Deletar Evento",
                                            onClick = {
                                                viewModel.exceptionOccurrence(
                                                    optionItem.occurrence.id,
                                                    date = optionItem.occurrence.date!!.atZone(
                                                        ZoneId.systemDefault()
                                                    )
                                                        .toInstant()
                                                )
                                                AlarmScheduler.cancelAllAlarms(
                                                    context,
                                                    commitment
                                                )
                                                onDismissRequest()
                                            }
                                        )
                                        OptionButton(
                                            color = RedAlert,
                                            icon = Icons.Default.DeleteSweep,
                                            text = "Deletar esta e Próximas",
                                            onClick = {
                                                viewModel.deleteNextOcurrences(
                                                    optionItem.occurrence.id,
                                                    optionItem.occurrence.date!!.atZone(
                                                        ZoneId.systemDefault()
                                                    ).toInstant()
                                                )
                                                onDismissRequest()
                                            }
                                        )
                                        OptionButton(
                                            color = RedAlert,
                                            icon = Icons.Default.DeleteForever,
                                            text = "Deletar Compromisso",
                                            onClick = {
                                                viewModel.deleteCommitment(commitment!!)
                                                onDismissRequest()
                                            }
                                        )
                                    }
                                }
                            }
                            FormCommitment(
                                modifier = Modifier.height(688.dp),
                                isFormVisible = isFormVisible,
                                onDismissRequest = { isFormVisible = false },
                                onSave = { newCommitment ->
                                    viewModel.saveCommitment(newCommitment)
                                    onDismissRequest()
                                },
                                isExpanded = false,
                                commitment = commitment
                            )
                            FormOccurrence(
                                isFormVisible = isFormOccurrenceVisible,
                                onDismissRequest = { isFormOccurrenceVisible = false },
                                onSave = { newControlRule ->
                                    viewModel.updateControlRule(newControlRule, commitment.id)
                                    isFormOccurrenceVisible = false
                                    onDismissRequest()
                                },
                                isExpanded = false,
                                commitment = commitment,
                                occurrenceDate = occurrenceDate
                            )

                            var selectedDate by remember { mutableStateOf(LocalDateTime.now()) }

                            AdditionDialog(
                                commitment = commitment,
                                isVisible = isDatePickerVisible,
                                onDismissRequest = { isDatePickerVisible = false },
                                selectedDate = selectedDate,
                                onDateChange = { newDate -> selectedDate = newDate },
                                onSave = {
                                    viewModel.addittionalOccurrence(
                                        commitment!!.id, selectedDate.atZone(
                                            ZoneId.systemDefault()
                                        ).toInstant()
                                    )
                                    if (commitment.isAlarmEnabled) {
                                        AlarmScheduler.cancelAllAlarms(context, commitment)
                                        AlarmScheduler.scheduleAlarm(context, commitment)
                                    }
                                    onDismissRequest()
                                }
                            )

                            occurrenceDate?.let {
                                val controlRule = decoderControl(commitment.control)
                                val occurrenceColor =
                                    controlRule[occurrenceDate?.toLocalDate().toString()]?.color
                                        ?: commitment.color

                                var colorSelected by remember {
                                    mutableStateOf(
                                        Color(occurrenceColor.toInt())
                                    )
                                }

                                ChangeItinerary(
                                    isVisible = isChangeItineraryVisible,
                                    onDismissRequest = { isChangeItineraryVisible = false },
                                    title = commitment.title,
                                    color = colorSelected,
                                    onColorChange = { newColor -> colorSelected = newColor },
                                    onSave = { newDateOccurrence ->
                                        viewModel.changeItinerary(
                                            newDateOccurrence,
                                            occurrenceDate!!,
                                            colorSelected.toArgb().toString(),
                                            commitment.id
                                        )
                                        if (commitment.isAlarmEnabled) {
                                            AlarmScheduler.cancelAllAlarms(context, commitment)
                                            AlarmScheduler.scheduleAlarm(context, commitment)
                                        }
                                        isChangeItineraryVisible = false
                                        onDismissRequest()
                                    },
                                    oldDateOccurrence = occurrenceDate
                                )
                            }
                        }

                        is CommitmentUIState.Error -> {
                            Text((state as CommitmentUIState.Error).message)
                        }
                    }
                }
            }
        }

    }
}

@Composable
private fun OptionButton(
    color: Color = BlueSerenity,
    icon: ImageVector,
    text: String,
    onClick: () -> Unit = {}
) {

    val interactionSource = remember { MutableInteractionSource() }

    val isPressed by interactionSource.collectIsPressedAsState()

    val containerColor by animateColorAsState(
        targetValue = if (isPressed) color else Color.Transparent,
        label = "ContainerColor",
        animationSpec = tween(
            durationMillis = 75,
            easing = FastOutSlowInEasing
        )
    )

    val contentColor by animateColorAsState(
        targetValue = if (isPressed) White else color,
        label = "ContentColor",
        animationSpec = tween(
            durationMillis = 75,
            easing = EaseOut
        )
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        label = "ScaleAnimation",
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        )
    )

    Button(
        interactionSource = interactionSource,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .border(
                if (!isPressed) 2.dp else 0.dp, color,
                RoundedCornerShape(4.dp)
            ),
        shape = RoundedCornerShape(4.dp),
        contentPadding = PaddingValues(
            vertical = 12.dp,
            horizontal = 8.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .padding(start = 6.dp)
                .size(24.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
            softWrap = true,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
    }
}
