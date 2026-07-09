package com.example.growtreeapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.growtreeapp.data.dao.TreeDao
import com.example.growtreeapp.data.entity.TreeEntity

@Database(entities = [TreeEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun treeDao(): TreeDao

    companion object {
        private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "grow_tree_db"
                )
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}