package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.TermDao
import com.example.data.local.entity.SearchHistoryEntity
import com.example.data.local.entity.TermEntity

@Database(
    entities = [TermEntity::class, SearchHistoryEntity::class],
    version = 3,
    exportSchema = false
)
abstract class DevDictionaryDatabase : RoomDatabase() {

    abstract fun termDao(): TermDao

    companion object {
        @Volatile
        private var INSTANCE: DevDictionaryDatabase? = null

        fun getDatabase(context: Context): DevDictionaryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DevDictionaryDatabase::class.java,
                    "dev_dictionary.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
