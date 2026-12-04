package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [PalaceEntity::class, StationEntity::class, RecallSessionEntity::class],
  version = 1,
  exportSchema = false
)
abstract class MineuraDatabase : RoomDatabase() {
  abstract fun mineuraDao(): MineuraDao

  companion object {
    @Volatile private var instance: MineuraDatabase? = null

    fun getInstance(context: Context): MineuraDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          MineuraDatabase::class.java,
          "mineura_palaces.db"
        ).build().also { instance = it }
      }
    }
  }
}
