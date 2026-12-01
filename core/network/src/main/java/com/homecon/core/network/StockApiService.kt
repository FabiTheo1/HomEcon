package com.homecon.core.network

import com.homecon.core.network.dto.StockQuoteDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StockApiService {

    @GET("quotes/{symbol}")
    suspend fun getQuote(@Path("symbol") symbol: String): StockQuoteDto

    @GET("quotes")
    suspend fun getQuotes(@Query("symbols") symbolsCsv: String): List<StockQuoteDto>
}
