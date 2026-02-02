package com.pbautistadev.watermeterapp.core.permissions

import com.pbautistadev.watermeterapp.core.network.ActionGroup

object PermissionsStore {

    private var actions: Map<String, ActionGroup> = emptyMap()

    fun save(actions: Map<String, ActionGroup>) {
        this.actions = actions
    }

    fun get(): Map<String, ActionGroup> = actions

    fun clear() {
        actions = emptyMap()
    }

    fun hasPermissions(): Boolean = actions.isNotEmpty()
}