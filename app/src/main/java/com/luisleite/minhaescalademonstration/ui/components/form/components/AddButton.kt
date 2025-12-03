package com.luisleite.minhaescala.ui.components.form.components

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.ui.components.form.FormCommitment
import com.luisleite.minhaescala.ui.theme.White


@Composable
fun AddButton(
    modifier: Modifier = Modifier,
    onSave: (Commitment) -> Unit
) {
    var isFormVisible by remember { mutableStateOf(false) }
    Row(
        modifier =
            modifier
                .clickable {
                    isFormVisible = true
                },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Default.AddBox, contentDescription = null, tint = White)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            "Adicionar compromisso",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = White
        )
    }
    FormCommitment(
        isFormVisible = isFormVisible,
        onDismissRequest = { isFormVisible = false },
        onSave = { commitment ->
            Log.d("COMMITMENT", "AddButton: $commitment")
            onSave(commitment)
            isFormVisible = false
        },
        datetime = null
    )
}

