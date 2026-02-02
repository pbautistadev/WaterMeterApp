package com.pbautistadev.watermeterapp.core.network

import retrofit2.Response

class MockApiService : ApiService {

    override suspend fun login(username: String, password: String, latitude: String, longitude: String): Response<LoginResponse> {
        return Response.success(LoginResponse(token = "TOKEN_FAKE_FOR_TEST_12345"))
    }

    override suspend fun getPermissions(token: String): Response<PermissionsResponse> {

        val cmdSetIp = Command(
            label = "Configurate IP",
            payload = "681500{IP_ADDR}00{CHK}16",
            parameters = mapOf(
                "IP_ADDR" to CommandParameter(
                    label = "Address IP",
                    type = "text",
                    required = null,
                    value = "192.168.1.1"
                ),
                "CHK" to CommandParameter(
                    type = "checksum",
                    label = "Checksum"
                )
            )
        )

        val cmdOpen = Command(
            label = "Open ",
            payload = "681000{METER_ID}00{CHK}16",
            parameters = mapOf(
                "METER_ID" to CommandParameter(
                    label = "ID",
                    type = "number",
                    required = "^[0-9]{8}$",
                    value = "12345678"
                ),
                "CHK" to CommandParameter(
                    type = "checksum",
                    label = "Checksum"
                )
            )
        )

        val groupCommon = ActionGroup(
            label = "Configuration Simple",
            items = mapOf(
                "CMD_SET_IP" to cmdSetIp,
                "CMD_OPEN" to cmdOpen
            )
        )

        return Response.success(
            PermissionsResponse(
                actions = mapOf(
                    "GROUP_COMMON" to groupCommon
                )
            )
        )
    }
}