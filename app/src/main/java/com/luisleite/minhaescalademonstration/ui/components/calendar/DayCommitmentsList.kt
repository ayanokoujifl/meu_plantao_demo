package com.luisleite.minhaescala.ui.components.calendar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.InsertInvitation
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.luisleite.minhaescala.data.local.model.Occurrence
import com.luisleite.minhaescala.ui.components.CommitmentOptions
import com.luisleite.minhaescala.ui.components.OptionItem
import com.luisleite.minhaescala.ui.components.form.FormCommitment
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GreenVital
import com.luisleite.minhaescala.ui.theme.GreenVitalHovered
import com.luisleite.minhaescala.ui.utils.IconRegistry
import com.luisleite.minhaescala.ui.viewmodel.CommitmentViewModel
import java.time.LocalDateTime
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun DayCommitmentsList(
    modifier: Modifier = Modifier,
    occurrences: List<Occurrence>,
    isVisible: Boolean,
    onVisibleChange: () -> Unit,
    day: Int,
    month: Month,
    year: Int,
    viewModel: CommitmentViewModel = hiltViewModel()
) {

    var isOptionsVisible by remember { mutableStateOf(false) }
    var isFormVisible by remember { mutableStateOf(false) }

    var currentOccurrence by remember { mutableStateOf<Occurrence?>(null) }

    val interactionSource = remember { MutableInteractionSource() }

    val isPressed by interactionSource.collectIsPressedAsState()
    val containerColor by animateColorAsState(
        targetValue = if (isPressed) GreenVitalHovered else GreenVital,
        label = "NewCommitment",
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )
    )

    if (isVisible) {
        Dialog(
            onDismissRequest = onVisibleChange,
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
        ) {
            Column(
                modifier = Modifier
                    .shadow(elevation = 4.dp)
                    .fillMaxWidth()
                    .background(GrayLight, RoundedCornerShape(4.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .padding(
                            24.dp
                        )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.InsertInvitation,
                            contentDescription = null,
                            tint = BlueSerenity,
                            modifier = Modifier.size(20.dp)
                        )
                        val date =
                            "$day de " +
                                    "${
                                        month.getDisplayName(
                                            TextStyle.FULL,
                                            Locale("pt", "BR")
                                        ).replaceFirstChar { it.uppercase() }.replace(".", "")
                                    } de " +
                                    "$year"
                        Text(
                            text = date,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 12.7.sp,
                            color = BlueSerenity,
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        thickness = 2.dp,
                        color = BlueSerenity.copy(0.5f)
                    )
                    Row(
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .horizontalScroll(
                                rememberScrollState()
                            ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        occurrences.forEach { occurence ->
                            if (occurence.color != null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                Color(occurence.color.toInt()),
                                                CircleShape
                                            )
                                            .clickable {
                                                currentOccurrence = occurence
                                                isOptionsVisible = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (occurence.marker != null) {
                                            val icon =
                                                IconRegistry.getIcon(occurence.marker.uppercase())
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .padding(bottom = 1.dp)
                                                    .size(24.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        occurence.title,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    interactionSource = interactionSource,
                    onClick = { isFormVisible = true },
                    shape = RectangleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor
                    )
                ) {
                    Icon(imageVector = Icons.Default.AddAlert, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Novo Compromisso")
                }
            }
        }
    }
    CommitmentOptions(
        optionItem = OptionItem.OcurrenceItem(currentOccurrence),
        isVisible = isOptionsVisible,
        onDismissRequest = {
            isOptionsVisible = false
            onVisibleChange()
        }, commitmentId = currentOccurrence?.id
    )

    val defaultDate =
        LocalDateTime.of(year, month, day, LocalDateTime.now().hour, LocalDateTime.now().minute)
    FormCommitment(
        modifier = Modifier,
        isFormVisible = isFormVisible,
        onSave = { newCommitment ->
            viewModel.saveCommitment(newCommitment)
        },
        onDismissRequest = { isFormVisible = false },
        datetime = defaultDate,
        isExpanded = true
    )
}

