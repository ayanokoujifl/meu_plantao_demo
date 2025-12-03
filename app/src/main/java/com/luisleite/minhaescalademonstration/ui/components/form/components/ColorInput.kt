package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.luisleite.minhaescala.ui.theme.Black

@Composable
fun ColorInput(
    colorSelected: Color = Black,
    onColorChange: (Color) -> Unit,
    indicatorSize: Dp = 40.dp,
    label: String? = null,
) {
    var isVisiblePalette by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label ?: "Marcador")
        Box(
            modifier = Modifier
                .padding(start = 12.dp)
                .size(indicatorSize)
                .background(colorSelected, CircleShape)
                .clickable {
                    isVisiblePalette = true
                }
        ) {
            Palette(
                isVisiblePalette,
                { isVisiblePalette = !isVisiblePalette })
            { newColor ->
                onColorChange(newColor)
            }
        }
    }
}