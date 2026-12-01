package com.homecon.core.network

import com.homecon.core.model.StockQuote
import com.homecon.core.network.dto.toDomain
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(
        val message: String,
        val isOffline: Boolean = false,
    ) : NetworkResult<Nothing>
}

class StockRemoteDataSource(
    private val apiService: StockApiService,
) {
    suspend fun fetchQuote(symbol: String): NetworkResult<StockQuote> = safeApiCall {
        apiService.getQuote(symbol.trim().uppercase()).toDomain()
    }

    suspend fun fetchQuotes(symbols: List<String>): NetworkResult<List<StockQuote>> {
        if (symbols.isEmpty()) return NetworkResult.Success(emptyList())
        val query = symbols.joinToString(",") { it.trim().uppercase() }
        return safeApiCall {
            apiService.getQuotes(query).map { it.toDomain() }
        }
    }

    private suspend fun <T> safeApiCall(block: suspend () -> T): NetworkResult<T> {
        return try {
            NetworkResult.Success(block())
        } catch (_: IOException) {
            NetworkResult.Error(
                message = "Sin conexión o tiempo de espera agotado",
                isOffline = true,
            )
        } catch (e: HttpException) {
            NetworkResult.Error(
                message = "Error del servicio bursátil (${e.code()})",
                isOffline = false,
            )
        }
    }

    companion object {
        private const val DEFAULT_TIMEOUT_SECONDS = 15L

        fun createService(baseUrl: String): StockApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(StockApiService::class.java)
        }
    }
}
