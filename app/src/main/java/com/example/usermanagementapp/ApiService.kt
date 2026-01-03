package com.example.usermanagementapp

import retrofit2.Call
import retrofit2.http.*

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val user: UserInfo
)

data class UserInfo(
    val id: Int,
    val fullName: String,
    val email: String,
    val role: String,
    val isActive: Boolean
)

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val birthDate: String,
    val role: String = "USER"
)

data class UserResponse(
    val id: Int,
    val fullName: String,
    val email: String,
    val role: String,
    val birthDate: String,
    val isActive: Boolean
)

data class BlockResponse(
    val message: String,
    val id: Int
)

interface ApiService {

    @POST("login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("register")
    fun register(@Body request: RegisterRequest): Call<UserResponse>

    @GET("{id}")
    fun getUserProfile(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Call<UserResponse>

    @GET(".")
    fun getAllUsers(
        @Header("Authorization") token: String
    ): Call<List<UserResponse>>

    @PATCH("{id}/block")
    fun blockUser(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Call<BlockResponse>
}