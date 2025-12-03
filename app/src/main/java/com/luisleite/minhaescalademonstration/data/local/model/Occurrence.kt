package com.luisleite.minhaescala.data.local.model

import java.time.Instant

data class Occurrence(
    val id: String,
    val date: Instant?,
    val title: String,
    val color: String?,
    val description: String? = null,
    val marker: String? = null,
    val prefix: String? = null,
    val isAlarmEnabled: Boolean = true,
    val reminder: String? = null
)