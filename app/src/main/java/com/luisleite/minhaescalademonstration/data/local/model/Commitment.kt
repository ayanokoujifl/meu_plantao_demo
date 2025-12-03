package com.luisleite.minhaescala.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "commitments")
data class Commitment(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val dtstart: String, // Salve como String ISO 8601 (ex: "2025-10-06T18:00:00Z")
    val color: String,
    val rruleString: String? = null,
    val recurrenceExceptions: String? = null,
    val recurrenceAdditions: String? = null,
    val control: String? = null, //ITI:COLOR=0X00000000;PREFIX="TROCA";DATES=20251231,20260101;
    val isAlarmEnabled: Boolean = true,
    val reminder: String? = null
)

