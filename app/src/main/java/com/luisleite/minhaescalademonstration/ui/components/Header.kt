package com.luisleite.minhaescalademonstration.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.luisleite.core.R
import com.luisleite.core.theme.GrayDark

@Composable
fun Header(modifier: Modifier = Modifier) {

    var isDropdownVisible by remember { mutableStateOf(false) }
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val logo = painterResource(R.drawable.logo)
        Image(
            painter = logo,
            contentDescription = null,
            modifier = Modifier.size(72.dp)
        )
        Text(
            "Minha Escala",
            style = MaterialTheme.typography.titleLarge,
            color = GrayDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
    }
}