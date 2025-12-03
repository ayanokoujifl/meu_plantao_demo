package com.luisleite.minhaescala.ui.components.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.White
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.*

@Composable
fun MonthYearPickerDialog(
    initialMonth: Int,
    initialYear: Int,
    onDateSelected: (month: Int, year: Int) -> Unit,
    onDismissRequest: () -> Unit
) {
    var selectedMonth by remember { mutableIntStateOf(initialMonth) }
    var selectedYear by remember { mutableIntStateOf(initialYear) }
    val localePtBr = Locale("pt", "BR")

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(text = "Selecionar Data", fontSize = 20.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedYear-- }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Ano anterior")
                    }
                    Text(
                        text = "$selectedYear",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedYear == LocalDate.now().year) BlueSerenity else Black
                    )
                    IconButton(onClick = { selectedYear++ }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Próximo ano")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Grade de MESES ---
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3), // 3 colunas (Jan, Fev, Mar...)
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(Month.values()) { month ->
                        val isSelected = month.value == selectedMonth
                        val monthName = month.getDisplayName(TextStyle.SHORT, localePtBr)
                            .replaceFirstChar { it.uppercase() }
                            .replace(".", "") // Remove ponto final de abreviação se houver

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) BlueSerenity
                                    else Color.Transparent
                                )
                                .clickable { selectedMonth = month.value }
                                .padding(vertical = 12.dp)
                        ) {
                            Text(
                                text = monthName,
                                color = if (isSelected) White
                                else Black,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDateSelected(selectedMonth, selectedYear)
                    onDismissRequest()
                }
            ) {
                Text("Confirmar", style = MaterialTheme.typography.bodyLarge, color = Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancelar", style = MaterialTheme.typography.bodyLarge, color = Black)
            }
        }
    )
}