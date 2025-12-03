package com.luisleite.minhaescalademonstration.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.luisleite.minhaescala.data.dao.CommitmentDAO // Importe seu DAO

class CommitmentViewModelFactory(
    private val dao: CommitmentDAO
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CommitmentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CommitmentViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}