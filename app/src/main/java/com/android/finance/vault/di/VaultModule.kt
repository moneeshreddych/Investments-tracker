package com.android.finance.vault.di

import android.content.Context
import com.android.finance.money.data.AppDatabase
import com.android.finance.vault.data.VaultFileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object VaultModule {
    @Provides
    @Singleton
    fun provideVaultFileDao(@ApplicationContext context: Context): VaultFileDao {
        return AppDatabase.getDatabase(context).vaultFileDao()
    }
}
