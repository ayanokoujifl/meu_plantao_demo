package com.luisleite.minhaescala.ui.components.calendar

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luisleite.minhaescala.data.local.model.Occurrence
import com.luisleite.minhaescala.ui.utils.IconRegistry
import com.luisleite.minhaescalademonstration.ui.theme.Black
import com.luisleite.minhaescalademonstration.ui.theme.BlueSerenity
import com.luisleite.minhaescalademonstration.ui.theme.GrayMedium
import java.time.Month

@Composable
fun DayCell(
    modifier: Modifier = Modifier,
    day: Int,
    isToday: Boolean,
    occurrences: List<Occurrence> = emptyList<Occurrence>(),
    month: Month,
    year: Int
) {

    var isVisible by remember { mutableStateOf(false) }

    val hasOcurrences = occurrences.isNotEmpty()

    val textColor = when {
        hasOcurrences -> Color.White
        else -> Black
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .clickable {
                isVisible = true
            },
        contentAlignment = Alignment.Center
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (hasOcurrences) {
                occurrences.forEach { occurence ->
                    val color = Color(occurence.color!!.toInt())
                    Log.d("DayCell", "DayCell: $occurence")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(color),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (occurence.marker != null) {
                            val icon = IconRegistry.getIcon(occurence.marker.uppercase())
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(bottom = 1.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }

            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(GrayMedium.copy(alpha = 0.4f))
                )
            }
        }

        if (isToday) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, BlueSerenity, CircleShape)
            )
        }

        Text(
            text = day.toString(),
            color = textColor,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
        )

    }
    DayCommitmentsList(
        modifier = Modifier,
        occurrences = occurrences,
        isVisible = isVisible,
        onVisibleChange = { isVisible = false },
        day = day,
        month = month,
        year = year
    )
}