package com.luisleite.minhaescala.ui.utils

import com.luisleite.minhaescala.data.local.model.Commitment

sealed class CommitmentUIState {
    object Loading : CommitmentUIState()
    data class Success(val commitment: Commitment) : CommitmentUIState()
    data class Error(val message: String) : CommitmentUIState()
}