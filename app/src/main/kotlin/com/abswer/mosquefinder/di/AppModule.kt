package com.abswer.mosquefinder.di

import android.content.Context
import androidx.room.Room
import com.abswer.mosquefinder.data.local.AppDatabase
import com.abswer.mosquefinder.data.local.dao.MosqueDao
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
  @Provides
  @Singleton
  fun provideJson(): Json =
    Json {
      ignoreUnknownKeys = true
      encodeDefaults = true
      explicitNulls = false
    }

  @Provides
  @Singleton
  fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
    Room.databaseBuilder(context, AppDatabase::class.java, "sunni_masjid_db")
      .fallbackToDestructiveMigration(dropAllTables = true)
      .build()

  @Provides
  fun provideMosqueDao(database: AppDatabase): MosqueDao = database.mosqueDao()

  @Provides
  @Singleton
  fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth

  @Provides
  @Singleton
  fun provideFirestore(): FirebaseFirestore {
    val db = Firebase.firestore
    runCatching {
      db.firestoreSettings = firestoreSettings {
        setLocalCacheSettings(
          persistentCacheSettings {
            setSizeBytes(100L * 1024L * 1024L)
          },
        )
      }
    }
    return db
  }
}
