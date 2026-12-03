package com.homecon.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.homecon.app.model.SyncStatus
import com.homecon.app.model.TaskPriority
import com.homecon.app.model.TransactionType

class HomEconTypeConverters {
    @TypeConverter fun fromSyncStatus(value: SyncStatus): String = value.name
    @TypeConverter fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)
    @TypeConverter fun fromTransactionType(value: TransactionType): String = value.name
    @TypeConverter fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
    @TypeConverter fun fromTaskPriority(value: TaskPriority): String = value.name
    @TypeConverter fun toTaskPriority(value: String): TaskPriority = TaskPriority.valueOf(value)
}

// Version 2 incluye historial de transferencias entre cuenta principal y metas.
@Database(
    entities = [
        TransactionEntity::class,
        SavingsGoalEntity::class,
        AccountTransferEntity::class,
        StockQuoteEntity::class,
        PortfolioPositionEntity::class,
        HouseholdTaskEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(HomEconTypeConverters::class)
abstract class HomEconDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun accountTransferDao(): AccountTransferDao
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
                )
                    // Destructive fallback util en desarrollo antes de congelar migraciones.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}