package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.luisleite.minhaescala.ui.components.form.Frequency
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.theme.GrayDark
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GreenVital

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrequencyInput(selectedFrequency: Frequency, onFrequencyChange: (Frequency) -> Unit) {
    var isVisibleDropdown by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = isVisibleDropdown,
        onExpandedChange = { expandedChange -> isVisibleDropdown = expandedChange },
        ) {
        TextField(
            value = selectedFrequency.displayName,
            onValueChange = {},
            label = { Text("Frequência", fontWeight = FontWeight.Normal) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
            enabled = false,
            readOnly = true,
            colors = OutlinedTextFieldDefaults.colors(
                Black,
                unfocusedTextColor = GrayDark,
                focusedBorderColor = GreenVital,
                unfocusedBorderColor = GrayDark,
                disabledTextColor = GrayDark,
                disabledBorderColor = Black,
                disabledLabelColor = Black,
                disabledLeadingIconColor = Black,
                disabledTrailingIconColor = Black
            ),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isVisibleDropdown) },
            leadingIcon = { Icon(Icons.Default.AutoMode, contentDescription = null) }
        )
        ExposedDropdownMenu(
            expanded = isVisibleDropdown,
            onDismissRequest = { isVisibleDropdown = false },
            containerColor = GrayLight
        ) {
            Frequency.values().toList().forEach { frequency ->
                DropdownMenuItem(
                    text = {
                        Text(
                            frequency.displayName,
                            color = Black,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    onClick = {
                        onFrequencyChange(frequency)
                        isVisibleDropdown = false
                    })
            }
        }
    }
}
