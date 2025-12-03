package com.luisleite.minhaescalademonstration.ui


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.luisleite.minhaescalademonstration.ui.theme.GrayLight
import com.luisleite.minhaescalademonstration.ui.viewmodel.CommitmentViewModel

@Composable
fun App(
    modifier: Modifier = Modifier,
    commitmentViewModel: CommitmentViewModel = hiltViewModel(),
    isTablet: Boolean = false
) {

    val commitments by commitmentViewModel.commitments.collectAsState()


    Scaffold(modifier, containerColor = GrayLight) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            Header(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GrayLight)
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        start = 12.dp,
                        end = 12.dp,
                    )
                    .zIndex(2f)
            )
            if (!isTablet) {
                val nextCommitments = getNextOccurrences(commitments, 2)
                SmartphoneScreen(commitmentViewModel = commitmentViewModel, nextCommitments = nextCommitments)
            } else {
                val nextCommitmentsTablet = getNextOccurrences(commitments, 5)
                Box(modifier = Modifier.fillMaxSize()) {
                    TabletScreen(commitmentViewModel, nextCommitmentsTablet)
                }
            }
        }
    }
}