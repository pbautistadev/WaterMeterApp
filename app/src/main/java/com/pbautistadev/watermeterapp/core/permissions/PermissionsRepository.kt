package com.pbautistadev.watermeterapp.core.permissions

import com.pbautistadev.watermeterapp.core.network.ApiClient
import com.pbautistadev.watermeterapp.core.session.SessionManager

class PermissionsRepository(private val sessionManager: SessionManager) {

    suspend fun fetchPermissions(): Boolean {
        val token = sessionManager.getToken() ?: return false

        val response =
            ApiClient.apiService.getPermissions(token)

        if (!response.isSuccessful) return false

        PermissionsStore.save(
            response.body()!!.actions
        )

        return true
    }
}