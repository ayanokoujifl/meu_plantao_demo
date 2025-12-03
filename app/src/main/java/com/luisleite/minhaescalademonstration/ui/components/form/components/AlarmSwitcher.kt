package com.luisleite.minhaescala.ui.components.form.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.luisleite.minhaescala.ui.theme.GrayLight
import com.luisleite.minhaescala.ui.theme.GreenVital
import com.luisleite.minhaescala.ui.theme.RedAlert

@Composable
fun AlarmSwitcher(isChecked: Boolean, onCheckChange: (Boolean) -> Unit) {
    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()) {
        Text("Tocar alarme?")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isChecked) Icons.Default.AlarmOn else Icons.Default.AlarmOff,
                contentDescription = null
            )
            Switch(
                checked = isChecked,
                onCheckedChange = onCheckChange,
                thumbContent = {
                    Icon(
                        if (isChecked) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.padding(4.dp),
                        tint = if (isChecked) GreenVital else RedAlert
                    )
                },
                modifier = Modifier,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = GrayLight,
                    checkedTrackColor = GreenVital,
                    uncheckedThumbColor = GrayLight,
                    uncheckedTrackColor = RedAlert,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}