package com.example.a0072_boardgameku.apiservice

import com.example.a0072_boardgameku.modeldata.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiBoardGame {

    // HEALTH CHECK
    @GET("api/health")
    suspend fun healthCheck(): Response<HealthResponse>


    // AUTHENTICATION

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RequestAuth
    ): Response<ApiResponse<DataAdmin>>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: RequestAuth
    ): Response<ApiResponse<DataLogin>>

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body request: RequestRefreshToken
    ): Response<ApiResponse<DataToken>>

    @POST("api/auth/logout")
    suspend fun logout(
        @Header("Authorization") token: String,
        @Body request: RequestRefreshToken
    ): Response<ApiResponse<kotlinx.serialization.json.JsonElement>>


    // BOARD GAME

    @GET("api/board-games")
    suspend fun getBoardGames(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<DataBoardGame>>>

    @GET("api/board-games/search")
    suspend fun searchBoardGames(
        @Header("Authorization") token: String,
        @Query("keyword") keyword: String
    ): Response<ApiResponse<List<DataBoardGame>>>

    @POST("api/board-games")
    suspend fun addBoardGame(
        @Header("Authorization") token: String,
        @Body request: RequestBoardGame
    ): Response<ApiResponse<DataBoardGame>>

    @GET("api/board-games/{id}")
    suspend fun getBoardGameById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<DataBoardGame>>

    @PUT("api/board-games/{id}")
    suspend fun updateBoardGame(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: RequestBoardGame
    ): Response<ApiResponse<DataBoardGame>>

    @DELETE("api/board-games/{id}")
    suspend fun deleteBoardGame(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<kotlinx.serialization.json.JsonElement>>


    // PEMINJAM

    @GET("api/peminjam")
    suspend fun getPeminjam(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<DataPeminjam>>>

    @POST("api/peminjam")
    suspend fun addPeminjam(
        @Header("Authorization") token: String,
        @Body request: RequestPeminjam
    ): Response<ApiResponse<DataPeminjam>>

    @DELETE("api/peminjam/{id}")
    suspend fun deletePeminjam(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<kotlinx.serialization.json.JsonElement>>


    // PEMINJAMAN

    @GET("api/peminjaman")
    suspend fun getPeminjaman(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<DataPeminjaman>>>

    @POST("api/peminjaman")
    suspend fun addPeminjaman(
        @Header("Authorization") token: String,
        @Body request: RequestPeminjaman
    ): Response<ApiResponse<DataPeminjaman>>

    @PUT("api/peminjaman/{id}/kembali")
    suspend fun returnBoardGame(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<DataPeminjaman>>
}