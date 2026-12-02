package com.cardpay.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.cardpay.app.data.local.dao.CardDao
import com.cardpay.app.data.local.dao.TransactionDao
import com.cardpay.app.data.local.entity.CardEntity
import com.cardpay.app.data.local.entity.TransactionEntity

/** Локальная база данных приложения (Room). */
@Database(
    entities = [CardEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cardDao(): CardDao

    abstract fun transactionDao(): TransactionDao

    companion object {
        private const val DATABASE_NAME = "cardpay.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    // В продакшене замените на явные миграции (см. schemas/).
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
