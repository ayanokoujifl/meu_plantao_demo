package com.luisleite.minhaescala.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentPasteGo
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luisleite.minhaescala.data.local.model.Occurrence
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.White
import com.luisleite.minhaescala.ui.utils.IconRegistry
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun CommitmentsCard(
    modifier: Modifier = Modifier,
    nextCommitments: List<Occurrence?> = emptyList()
) {

    val hasNextCommitments = nextCommitments.isNotEmpty()

    Card(
        modifier,
        colors = CardDefaults.cardColors(
            containerColor = White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column() {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BlueSerenity)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPasteGo,
                    contentDescription = null,
                    tint = GrayLight,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "Próximos compromissos",
                    textAlign = TextAlign.Center,
                    color = GrayLight,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 24.dp)
            ) {
                if (hasNextCommitments) {
                    nextCommitments.forEach { commitment ->
                        if (commitment != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (commitment.marker != null) {
                                    Icon(
                                        imageVector =
                                            IconRegistry.getIcon(commitment.marker.uppercase()),
                                        contentDescription = null,
                                        tint = Color(commitment.color!!.toInt()),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

                                Text(
                                    commitment.title.replace(
                                        "${commitment.prefix?.uppercase()} - " ?: "",
                                        ""
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    formatter.format(
                                        commitment.date!!.atZone(ZoneId.systemDefault())
                                            .toLocalDate()
                                    ),
                                    fontWeight = FontWeight.Light,
                                    fontSize = 12.sp
                                )
                            }

                        }
                    }
                } else {
                    Text(
                        "Não há compromissos próximos",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(1f)
                    )
                }
            }
        }
    }
}