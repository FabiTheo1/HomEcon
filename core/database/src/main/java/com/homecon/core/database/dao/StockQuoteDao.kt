package com.homecon.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.homecon.core.database.entity.StockQuoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockQuoteDao {

    @Query("SELECT * FROM stock_quotes ORDER BY symbol ASC")
    fun observeAll(): Flow<List<StockQuoteEntity>>

    @Query("SELECT * FROM stock_quotes WHERE symbol = :symbol")
    suspend fun getBySymbol(symbol: String): StockQuoteEntity?

    @Upsert
    suspend fun upsert(entity: StockQuoteEntity)

    @Upsert
    suspend fun upsertAll(entities: List<StockQuoteEntity>)
}
