package com.homecon.app.data.remote

import com.google.gson.annotations.SerializedName
import com.homecon.app.model.StockQuote
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

data class StockQuoteDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("company_name") val companyName: String,
    @SerializedName("current_price") val currentPrice: Double,
    @SerializedName("change_amount") val changeAmount: Double,
    @SerializedName("change_percent") val changePercent: Double,
    @SerializedName("last_updated_epoch_millis") val lastUpdatedEpochMillis: Long,
)

fun StockQuoteDto.toDomain(): StockQuote = StockQuote(
    symbol = symbol,
    companyName = companyName,
    currentPrice = currentPrice,
    changeAmount = changeAmount,
    changePercent = changePercent,
    lastUpdatedEpochMillis = lastUpdatedEpochMillis,
)

interface StockApiService {
    @GET("quotes/{symbol}")
    suspend fun getQuote(@Path("symbol") symbol: String): StockQuoteDto

    @GET("quotes")
    suspend fun getQuotes(@Query("symbols") symbolsCsv: String): List<StockQuoteDto>
}

sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(val message: String, val isOffline: Boolean = false) : NetworkResult<Nothing>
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
        return safeApiCall { apiService.getQuotes(query).map { it.toDomain() } }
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
