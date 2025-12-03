package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.luisleite.minhaescala.ui.theme.Black
import com.luisleite.minhaescala.ui.utils.ColorsPalette

@Composable
fun Palette(
    isVisible: Boolean,
    onVisibleChange: () -> Unit,
    onSelectorColor: (Color) -> Unit
) {
    if (isVisible) {
        Dialog(onDismissRequest = onVisibleChange) {
            val configuration = LocalConfiguration.current
            val screenWidth = configuration.screenWidthDp.dp
            val modalWidth = screenWidth * 0.8f
            val modalHeight = configuration.screenHeightDp.dp * 0.5f

            Surface(
                modifier = Modifier
                    .width(modalWidth)
                    .height(modalHeight)
                    .shadow(elevation = 12.dp, spotColor = Black, clip = true),
                // (bg-neutral-gray_light -> usei surfaceContainerHigh)
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(8.dp) // (rounded-lg)
            ) {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth() // (w-full)
                            .padding(vertical = 16.dp), // (mb-4)
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Escolha uma cor",
                            // (font-light text-h2 -> Mapeado para headlineSmall)
                            style = MaterialTheme.typography.bodyMedium
                        )
                        IconButton(onClick = onVisibleChange) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fechar"
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
                    ) {
                        items(items = ColorsPalette.palette.entries.toList()) { (_, shades) ->
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                items(shades) { shade ->
                                    ColorCircle(
                                        color = shade.color,
                                        onClick = {
                                            onSelectorColor(shade.color)
                                            onVisibleChange()
                                        })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorCircle(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(36.dp) // (size-[36])
            .clip(CircleShape) // (rounded-full)
            .background(color)
            .clickable { onClick() }
    )
}