package com.android.finance.money.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import com.android.finance.dgold.data.DGoldTransaction
import com.android.finance.dgold.data.DGoldTransactionDao
import com.android.finance.vault.data.VaultFileDao
import com.android.finance.vault.data.VaultFileEntity

@Database(
    entities = [Expense::class, MetalPrice::class, DGoldTransaction::class, VaultFileEntity::class, LendEntry::class],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun metalPriceDao(): MetalPriceDao
    abstract fun dGoldTransactionDao(): DGoldTransactionDao
    abstract fun vaultFileDao(): VaultFileDao
    abstract fun lendDao(): LendDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finance_database"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
