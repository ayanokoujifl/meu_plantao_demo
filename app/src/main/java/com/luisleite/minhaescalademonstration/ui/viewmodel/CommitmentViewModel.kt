package com.luisleite.minhaescalademonstration.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luisleite.minhaescala.data.dao.CommitmentDAO
import com.luisleite.minhaescala.data.local.json.decoderControl
import com.luisleite.minhaescala.data.local.json.encodeControl
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.data.local.model.ControlRule
import com.luisleite.minhaescala.ui.utils.CommitmentUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.fortuna.ical4j.model.Recur
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class CommitmentViewModel @Inject constructor(private val commitmentDao: CommitmentDAO) :
    ViewModel() {
    val commitments: StateFlow<List<Commitment>> = commitmentDao.getCommitments().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )


    private val _commitmentState = MutableStateFlow<CommitmentUIState>(CommitmentUIState.Loading)
    val commitmentState: StateFlow<CommitmentUIState> = _commitmentState

    fun getCommitmentById(id: String) {
        viewModelScope.launch {
            _commitmentState.value = CommitmentUIState.Loading

            try {
                val commitment = commitmentDao.getCommitmentsById(id)
                if (commitment != null) {
                    _commitmentState.value = CommitmentUIState.Success(commitment)
                } else {
                    _commitmentState.value = CommitmentUIState.Error("Commitment não encontrado.")
                }

            } catch (e: Exception) {
                _commitmentState.value = CommitmentUIState.Error("Erro ao carregar: ${e.message}")
            }
        }
    }

    fun saveCommitment(commitment: Commitment) {
        viewModelScope.launch {
            commitmentDao.saveCommitment(commitment)
            _commitmentState.value = CommitmentUIState.Success(commitment)

        }
    }

    fun deleteCommitment(commitment: Commitment) {
        viewModelScope.launch {
            commitmentDao.delete(commitment)
        }
    }

    fun deleteAllCommitments() {
        viewModelScope.launch {
            commitmentDao.deleteAllCommitments()
        }
    }

    fun addittionalOccurrence(commitmentId: String, date: Instant) {
        viewModelScope.launch {
            val commitment = commitmentDao.getCommitmentsById(commitmentId)
            val currentList = commitment!!.recurrenceAdditions
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableList() ?: mutableListOf()

            val newDateString = date.toString()

            val exceptionsList = commitment.recurrenceExceptions
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableList() ?: mutableListOf()

            if (exceptionsList.contains(newDateString)) {
                exceptionsList.remove(newDateString)
                val newExceptionsString = exceptionsList.joinToString(",")
                commitmentDao.exceptionOccurrence(commitment.id, newExceptionsString)
                return@launch
            }

            if (!currentList.contains(newDateString)) {
                currentList.add(newDateString)
            }
            val newAdditionsString = currentList.joinToString(",")
            commitmentDao.additionalOccurrence(commitment.id, newAdditionsString)
        }
    }

    fun exceptionOccurrence(commitmentId: String, date: Instant) {
        viewModelScope.launch {
            val commitment = commitmentDao.getCommitmentsById(commitmentId)

            val currentList = commitment!!.recurrenceExceptions
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableList() ?: mutableListOf()
            val newExceptionString = date.toString()

            val additionsList = commitment.recurrenceAdditions
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableList() ?: mutableListOf()
            if (additionsList.contains(newExceptionString)) {
                additionsList.remove(newExceptionString)
                val newAdditionsString = additionsList.joinToString(",")
                commitmentDao.additionalOccurrence(commitment.id, newAdditionsString)
                return@launch
            }

            if (!currentList.contains(newExceptionString)) {
                currentList.add(newExceptionString)
            }
            val newExceptionsString = currentList.joinToString(",")
            commitmentDao.exceptionOccurrence(commitment.id, newExceptionsString)
        }
    }

    fun deleteNextOcurrences(commitmentId: String, from: Instant) {
        viewModelScope.launch {
            //Busca pelo commitment e rrule
            val commitment = commitmentDao.getCommitmentsById(commitmentId)
            if (!commitment!!.rruleString.isNullOrEmpty()) {
                val currentRule =
                    if (commitment.rruleString.contains("RRULE:")) commitment.rruleString?.substring(
                        6
                    ) else commitment.rruleString
                val recur = Recur<Instant>(currentRule)
                recur.until = from.atZone(ZoneId.of("UTC")).toInstant().minusSeconds(1)

                val additionsList =
                    commitment.recurrenceAdditions
                        ?.split(",")
                        ?.filter { it.isNotBlank() }
                        ?.map { Instant.parse(it) }
                        ?.toMutableList() ?: mutableListOf()
                val newAdditionsList = additionsList.filter { it.isBefore(from) }
                val newAdditionsString = newAdditionsList.joinToString(",")
                commitmentDao.updateRule(
                    commitmentId,
                    recur.toString(),
                    newAdditionsString
                )
            }
        }
    }

    fun updateControlRule(controlRule: String, id: String) {
        viewModelScope.launch {
            commitmentDao.updateControlRule(controlRule, id)
            _commitmentState.value =
                CommitmentUIState.Success(commitmentDao.getCommitmentsById(id)!!)
        }
    }

    fun changeItinerary(
        newDateOccurrence: LocalDateTime,
        oldDateOccurrence: LocalDateTime,
        newColor: String? = null,
        commitmentId: String
    ) {
        viewModelScope.launch {
            exceptionOccurrence(
                commitmentId,
                oldDateOccurrence.atZone(ZoneId.systemDefault()).toInstant()
            )
            addittionalOccurrence(
                commitmentId,
                newDateOccurrence.atZone(ZoneId.systemDefault()).toInstant()
            )
            val commitment = commitmentDao.getCommitmentsById(commitmentId)
            val controlRule = decoderControl(commitment!!.control).toMutableMap()
            controlRule[newDateOccurrence.toLocalDate().toString()] = ControlRule(
                prefix = "TROCA",
                marker = "TROCA",
                color = newColor,
                description = null
            )
            val controlRuleString = encodeControl(controlRule)
            updateControlRule(controlRuleString, commitmentId)
        }
    }

}