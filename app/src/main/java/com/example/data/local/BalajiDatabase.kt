package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ComplaintEntity
import com.example.data.model.CustomerEntity
import com.example.data.model.DocumentEntity
import com.example.data.model.PaymentEntity

@Database(
    entities = [
        CustomerEntity::class,
        PaymentEntity::class,
        ComplaintEntity::class,
        DocumentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BalajiDatabase : RoomDatabase() {
    abstract fun balajiDao(): BalajiDao

    companion object {
        @Volatile
        private var INSTANCE: BalajiDatabase? = null

        fun getInstance(context: Context): BalajiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BalajiDatabase::class.java,
                    "balaji_fiber.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
