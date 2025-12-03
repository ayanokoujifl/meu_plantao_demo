package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.theme.GrayDark
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GreenVital


@Composable
fun Input(
    value: String?,
    label: String = "Título",
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    icon: ImageVector
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = value ?: "",
            onValueChange = onValueChange,
            label = { Text(label, fontWeight = FontWeight.Normal) },
            placeholder = { Text(placeholder) },
            leadingIcon = { Icon(imageVector = icon, contentDescription = icon.name) },
            //supportingText = {Text("Suporte")},
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = GrayLight,
                focusedContainerColor = GrayLight,
                focusedTextColor = Black,
                unfocusedTextColor = GrayDark,
                focusedIndicatorColor = GreenVital,
                focusedLabelColor = GreenVital,
                unfocusedIndicatorColor = GrayDark,
                cursorColor = GreenVital,
                focusedLeadingIconColor = GreenVital
            ),
            minLines = 1,
            maxLines = 2
        )
    }
}

