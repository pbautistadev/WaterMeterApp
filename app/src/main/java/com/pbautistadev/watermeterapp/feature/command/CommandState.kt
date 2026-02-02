package com.pbautistadev.watermeterapp.feature.command

data class CommandState(
    val inputValues: Map<String, String> = emptyMap(),
    val isSending: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
    val lastGeneratedPayload: String = ""
)