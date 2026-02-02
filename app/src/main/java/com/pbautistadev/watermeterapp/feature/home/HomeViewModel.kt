package com.pbautistadev.watermeterapp.feature.home

import androidx.lifecycle.ViewModel
import com.pbautistadev.watermeterapp.core.permissions.PermissionsStore
import com.pbautistadev.watermeterapp.core.network.ActionGroup

class HomeViewModel : ViewModel() {

    val actions: Map<String, ActionGroup> =
        PermissionsStore.get()
}