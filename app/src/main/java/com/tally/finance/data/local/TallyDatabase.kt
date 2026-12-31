package com.tally.finance.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CategoryEntity::class,
        WalletEntity::class,
        TransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TallyDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao

    suspend fun ensureSeeded() {
        if (categoryDao().countAll() == 0) {
            categoryDao().insertAll(SeedData.defaultCategories)
        }
        if (walletDao().countAll() == 0) {
            walletDao().insertAll(SeedData.defaultWallets)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: TallyDatabase? = null

        fun getInstance(context: Context): TallyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TallyDatabase::class.java,
                    "tally_offline.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.ensureSeeded()
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
