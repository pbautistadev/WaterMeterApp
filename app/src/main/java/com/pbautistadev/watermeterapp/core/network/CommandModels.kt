package com.pbautistadev.watermeterapp.core.network

data class Command(
    val label: String,
    val payload: String,
    val parameters: Map<String, CommandParameter>? = null
)

data class CommandParameter(
    val label: String = "",
    val type: String,
    val value: String? = null,
    val required: String? = null
)