package com.example.a0072_boardgameku.repositori

import com.example.a0072_boardgameku.apiservice.ServiceApiBoardGame
import com.example.a0072_boardgameku.modeldata.*
import kotlinx.serialization.json.JsonElement
import retrofit2.Response

interface RepositoryBoardGameKu {

    // Authentication
    suspend fun register(
        request: RequestAuth
    ): Response<ApiResponse<DataAdmin>>

    suspend fun login(
        request: RequestAuth
    ): Response<ApiResponse<DataLogin>>

    suspend fun refreshToken(
        request: RequestRefreshToken
    ): Response<ApiResponse<DataToken>>

    suspend fun logout(
        accessToken: String,
        request: RequestRefreshToken
    ): Response<ApiResponse<JsonElement>>


    // Board Game
    suspend fun getBoardGames(
        accessToken: String
    ): Response<ApiResponse<List<DataBoardGame>>>

    suspend fun searchBoardGames(
        accessToken: String,
        keyword: String
    ): Response<ApiResponse<List<DataBoardGame>>>

    suspend fun addBoardGame(
        accessToken: String,
        request: RequestBoardGame
    ): Response<ApiResponse<DataBoardGame>>

    suspend fun getBoardGameById(
        accessToken: String,
        id: Int
    ): Response<ApiResponse<DataBoardGame>>

    suspend fun updateBoardGame(
        accessToken: String,
        id: Int,
        request: RequestBoardGame
    ): Response<ApiResponse<DataBoardGame>>

    suspend fun deleteBoardGame(
        accessToken: String,
        id: Int
    ): Response<ApiResponse<JsonElement>>


    // Peminjam
    suspend fun getPeminjam(
        accessToken: String
    ): Response<ApiResponse<List<DataPeminjam>>>

    suspend fun addPeminjam(
        accessToken: String,
        request: RequestPeminjam
    ): Response<ApiResponse<DataPeminjam>>

    suspend fun deletePeminjam(
        accessToken: String,
        id: Int
    ): Response<ApiResponse<JsonElement>>


    // Peminjaman
    suspend fun getPeminjaman(
        accessToken: String
    ): Response<ApiResponse<List<DataPeminjaman>>>

    suspend fun addPeminjaman(
        accessToken: String,
        request: RequestPeminjaman
    ): Response<ApiResponse<DataPeminjaman>>

    suspend fun returnBoardGame(
        accessToken: String,
        id: Int
    ): Response<ApiResponse<DataPeminjaman>>
}


class JaringanRepositoryBoardGameKu(
    private val serviceApi: ServiceApiBoardGame
) : RepositoryBoardGameKu {

    private fun bearerToken(token: String): String {
        return "Bearer $token"
    }

    // Authentication
    override suspend fun register(
        request: RequestAuth
    ) = serviceApi.register(request)

    override suspend fun login(
        request: RequestAuth
    ) = serviceApi.login(request)

    override suspend fun refreshToken(
        request: RequestRefreshToken
    ) = serviceApi.refreshToken(request)

    override suspend fun logout(
        accessToken: String,
        request: RequestRefreshToken
    ) = serviceApi.logout(bearerToken(accessToken), request)


    // Board Game
    override suspend fun getBoardGames(
        accessToken: String
    ) = serviceApi.getBoardGames(bearerToken(accessToken))

    override suspend fun searchBoardGames(
        accessToken: String,
        keyword: String
    ) = serviceApi.searchBoardGames(
        bearerToken(accessToken),
        keyword
    )

    override suspend fun addBoardGame(
        accessToken: String,
        request: RequestBoardGame
    ) = serviceApi.addBoardGame(
        bearerToken(accessToken),
        request
    )

    override suspend fun getBoardGameById(
        accessToken: String,
        id: Int
    ) = serviceApi.getBoardGameById(
        bearerToken(accessToken),
        id
    )

    override suspend fun updateBoardGame(
        accessToken: String,
        id: Int,
        request: RequestBoardGame
    ) = serviceApi.updateBoardGame(
        bearerToken(accessToken),
        id,
        request
    )

    override suspend fun deleteBoardGame(
        accessToken: String,
        id: Int
    ) = serviceApi.deleteBoardGame(
        bearerToken(accessToken),
        id
    )


    // Peminjam
    override suspend fun getPeminjam(
        accessToken: String
    ) = serviceApi.getPeminjam(bearerToken(accessToken))

    override suspend fun addPeminjam(
        accessToken: String,
        request: RequestPeminjam
    ) = serviceApi.addPeminjam(
        bearerToken(accessToken),
        request
    )

    override suspend fun deletePeminjam(
        accessToken: String,
        id: Int
    ) = serviceApi.deletePeminjam(
        bearerToken(accessToken),
        id
    )


    // Peminjaman
    override suspend fun getPeminjaman(
        accessToken: String
    ) = serviceApi.getPeminjaman(bearerToken(accessToken))

    override suspend fun addPeminjaman(
        accessToken: String,
        request: RequestPeminjaman
    ) = serviceApi.addPeminjaman(
        bearerToken(accessToken),
        request
    )

    override suspend fun returnBoardGame(
        accessToken: String,
        id: Int
    ) = serviceApi.returnBoardGame(
        bearerToken(accessToken),
        id
    )
}