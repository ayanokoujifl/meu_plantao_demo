package com.luisleite.minhaescala.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.ui.viewmodel.CommitmentViewModel

@Composable
fun CommitmentsList(modifier: Modifier = Modifier, viewModel: CommitmentViewModel) {
    val commitments = viewModel.commitments.collectAsState().value

    var isVisible by remember { mutableStateOf(false) }

    var commitmentSelected by remember { mutableStateOf<Commitment?>(null) }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(commitments) { commitment ->
            Column(
                modifier = Modifier
                    .width(64.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(commitment.color.toInt()))
                        .clickable {
                            commitmentSelected = commitment
                            isVisible = true
                        }
                ) {}
                Text(
                    commitment.title,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
    CommitmentOptions(
        optionItem = OptionItem.CommitmentItem(commitmentSelected),
        isVisible = isVisible,
        onDismissRequest = { isVisible = false },
        commitmentId = commitmentSelected?.id
    )
}