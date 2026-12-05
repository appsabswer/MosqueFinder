package com.abswer.mosquefinder.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.abswer.mosquefinder.data.local.dao.MosqueDao
import com.abswer.mosquefinder.data.local.entity.AreaPackMetaEntity
import com.abswer.mosquefinder.data.local.entity.FavoriteEntity
import com.abswer.mosquefinder.data.local.entity.MosqueDetailEntity
import com.abswer.mosquefinder.data.local.entity.MosquePhotoCacheEntity
import com.abswer.mosquefinder.data.local.entity.MosqueSummaryEntity

@Database(
  entities = [
    AreaPackMetaEntity::class,
    MosqueSummaryEntity::class,
    MosqueDetailEntity::class,
    MosquePhotoCacheEntity::class,
    FavoriteEntity::class,
  ],
  version = 1,
  exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun mosqueDao(): MosqueDao
}
