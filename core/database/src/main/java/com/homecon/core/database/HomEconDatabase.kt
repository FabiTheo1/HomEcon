package com.homecon.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.homecon.core.database.dao.HouseholdTaskDao
import com.homecon.core.database.dao.PortfolioPositionDao
import com.homecon.core.database.dao.SavingsGoalDao
import com.homecon.core.database.dao.StockQuoteDao
import com.homecon.core.database.dao.TransactionDao
import com.homecon.core.database.entity.HouseholdTaskEntity
import com.homecon.core.database.entity.PortfolioPositionEntity
import com.homecon.core.database.entity.SavingsGoalEntity
import com.homecon.core.database.entity.StockQuoteEntity
import com.homecon.core.database.entity.TransactionEntity

// Schema export disabled until migration baseline is frozen.
@Database(
    entities = [
        TransactionEntity::class,
        SavingsGoalEntity::class,
        StockQuoteEntity::class,
        PortfolioPositionEntity::class,
        HouseholdTaskEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(HomEconTypeConverters::class)
abstract class HomEconDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun stockQuoteDao(): StockQuoteDao
    abstract fun portfolioPositionDao(): PortfolioPositionDao
    abstract fun householdTaskDao(): HouseholdTaskDao

    companion object {
        private const val DATABASE_NAME = "homecon.db"

        @Volatile
        private var instance: HomEconDatabase? = null

        fun getInstance(context: Context): HomEconDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HomEconDatabase::class.java,
                    DATABASE_NAME,
                ).build().also { instance = it }
            }
        }
    }
}
