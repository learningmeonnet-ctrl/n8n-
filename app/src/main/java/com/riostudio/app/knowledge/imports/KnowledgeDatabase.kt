package com.riostudio.app.knowledge.imports

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigration
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [RegistryEntryEntity::class, ImportReportEntity::class],
    version = 1,
    autoMigrations = []
)
@TypeConverters(RegistryConverters::class)
abstract class KnowledgeDatabase : RoomDatabase() {
    abstract fun registryDao(): RegistryDao

    companion object {
        @Volatile private var instance: KnowledgeDatabase? = null

        fun get(context: Context): KnowledgeDatabase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, KnowledgeDatabase::class.java, "rio_knowledge.db")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}
