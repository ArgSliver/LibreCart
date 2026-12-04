package com.librecart.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GroceryListEntity::class,
        CategoryEntity::class,
        StoreEntity::class,
        GroceryItemEntity::class,
        CartItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LibreCartDatabase : RoomDatabase() {
    abstract fun groceryListDao(): GroceryListDao
    abstract fun categoryDao(): CategoryDao
    abstract fun storeDao(): StoreDao
    abstract fun groceryItemDao(): GroceryItemDao
    abstract fun cartItemDao(): CartItemDao

    companion object {
        @Volatile
        private var INSTANCE: LibreCartDatabase? = null

        fun getInstance(context: Context): LibreCartDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LibreCartDatabase::class.java,
                    "librecart.db"
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
