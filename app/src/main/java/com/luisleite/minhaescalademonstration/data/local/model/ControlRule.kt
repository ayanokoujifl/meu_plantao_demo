package com.luisleite.minhaescala.data.local.model

import kotlinx.serialization.Serializable

@Serializable
data class ControlRule(
    val prefix: String? = null,
    val marker: String? = null,
    val color: String? = null,
    val description: String? = null,
    val isAlarmEnabled: Boolean? = null,
    val reminder: String? = null
)

typealias ControlRules = Map<String, ControlRule>