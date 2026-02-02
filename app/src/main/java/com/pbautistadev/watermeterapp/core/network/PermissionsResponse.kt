package com.pbautistadev.watermeterapp.core.network

data class PermissionsResponse(
    val actions: Map<String, ActionGroup>
)

data class ActionGroup(
    val label: String,
    val items: Map<String, Command>
)
