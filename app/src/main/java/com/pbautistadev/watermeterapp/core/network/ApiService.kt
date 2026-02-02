package com.pbautistadev.watermeterapp.core.network

import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Header

interface ApiService {

    @FormUrlEncoded
    @POST("login")
    suspend fun login(
        @Field("u") username: String,
        @Field("p") password: String,
        @Field("lat") latitude: String,
        @Field("lng") longitude: String
    ): Response<LoginResponse>

    @GET("waterPermissions")
    suspend fun getPermissions(
        @Header("token") token: String
    ): Response<PermissionsResponse>

}