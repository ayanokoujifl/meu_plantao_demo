package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.theme.BlueSerenity
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GreenVital
import com.luisleite.minhaescala.ui.theme.White

@Composable
fun AlarmDropdown(
    isVisible: Boolean,
    isExpanded: Boolean,
    onExpandedChange: () -> Unit, // Alterei para receber o boolean explicitamente
    onDismissRequest: () -> Unit,
    changeOptionSelected: (String) -> Unit,
    optionSelected: String
) {
    // Lógica de exibição do texto
    val displayText = if (optionSelected == "0") "Imediato" else "$optionSelected minutos"

    if (isVisible) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            TextField(
                value = displayText,
                onValueChange = {},
                label = { Text("Lembrete antecedência:") },
                leadingIcon = { Icon(Icons.Default.Alarm, contentDescription = null) },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    disabledContainerColor = GrayLight,
                    focusedContainerColor = GrayLight,
                    unfocusedContainerColor = GrayLight,
                    focusedTextColor = GreenVital,
                    focusedLeadingIconColor = GreenVital
                )
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { onExpandedChange() }, contentAlignment = Alignment.Center
            ) {

                // Correção 1: Menu dentro do Box para ancoragem correta
                DropdownMenu(
                    expanded = isExpanded,
                    onDismissRequest = onDismissRequest,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .background(GrayLight), // containerColor as vezes buga no Material3, background é mais seguro
                    scrollState = rememberScrollState(),
                    containerColor = GrayLight
                ) {
                    // Lista de opções (Correção 3: sem duplicatas)
                    val options = listOf("60", "45", "30", "15", "0")

                    options.forEach { minutes ->
                        val label = if (minutes == "0") "Imediato" else "$minutes minutos"
                        val isOptionSelected = optionSelected == minutes
                        DropdownMenuItem(
                            text = {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isOptionSelected) White else Black,
                                    fontWeight = if (isOptionSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                changeOptionSelected(minutes)
                                onDismissRequest() // Correção 4: Fecha o menu ao selecionar
                            },
                            modifier = Modifier.background(
                                if (isOptionSelected)
                                    BlueSerenity
                                else GrayLight
                            ),
                        )
                    }
                }
            }
        }
    }
}