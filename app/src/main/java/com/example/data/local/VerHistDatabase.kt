package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities =
    [
      UserProgressEntity::class,
      TopicAttemptEntity::class,
      TestResultEntity::class,
      MoodEntryEntity::class,
      CareerFavoriteEntity::class,
      CareerResultEntity::class,
      StudyEventEntity::class,
    ],
  version = 1,
  exportSchema = false,
)
abstract class VerHistDatabase : RoomDatabase() {
  abstract fun verHistDao(): VerHistDao

  companion object {
    @Volatile private var INSTANCE: VerHistDatabase? = null

    fun getInstance(context: Context): VerHistDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                VerHistDatabase::class.java,
                "verhist_nmt.db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
