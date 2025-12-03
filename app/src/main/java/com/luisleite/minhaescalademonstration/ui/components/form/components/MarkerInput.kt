package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.theme.GrayDark
import com.luisleite.minhaescala.ui.theme.GreenVital
import com.luisleite.minhaescala.ui.utils.IconRegistry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkerInput(
    selectedMarker: String?, // A chave string selecionada (ex: "swap")
    onMarkerSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    // 2. Recupera a lista do Registry
    val allIcons = remember { IconRegistry.getAllIcons().entries.toList() }

    // 3. Lógica para exibir o item atual no TextField
    // Se não tiver nada selecionado, mostramos um texto padrão, mas sem ícone
    val displayText = selectedMarker ?: "Selecione um ícone"
    val displayIcon = if (selectedMarker != null) IconRegistry.getIcon(selectedMarker) else null

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        // O Campo de Texto (Âncora)
        OutlinedTextField(
            value = displayText.replaceFirstChar { it.uppercase() },
            onValueChange = {},
            readOnly = true,
            label = { Text("Indicador Visual", fontWeight = FontWeight.Normal) },
            leadingIcon = if (displayIcon != null) {
                { Icon(imageVector = displayIcon, contentDescription = null) }
            } else null,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                focusedBorderColor = GreenVital,
                focusedTextColor = Black,
                unfocusedTextColor = GrayDark,
                focusedLabelColor = GreenVital,

                ),
            modifier = Modifier
                .menuAnchor() // Importante: conecta o menu ao campo
                .fillMaxWidth()
        )

        // A Lista Suspensa
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            allIcons.forEach { (key, iconVector) ->
                DropdownMenuItem(
                    text = {
                        // Aqui você pode formatar a string se quiser (ex: capitalize)
                        Text(
                            text = key.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = null,
                            tint = Black
                        )
                    },
                    onClick = {
                        onMarkerSelected(key) // Devolve a chave "swap", "star", etc.
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}