package com.abswer.mosquefinder.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.abswer.mosquefinder.data.local.entity.AreaPackMetaEntity
import com.abswer.mosquefinder.data.local.entity.FavoriteEntity
import com.abswer.mosquefinder.data.local.entity.MosqueDetailEntity
import com.abswer.mosquefinder.data.local.entity.MosquePhotoCacheEntity
import com.abswer.mosquefinder.data.local.entity.MosqueSummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MosqueDao {
  @Query("SELECT * FROM area_pack_meta ORDER BY districtNameBn ASC")
  fun observeSyncedDistricts(): Flow<List<AreaPackMetaEntity>>

  @Query("SELECT * FROM area_pack_meta WHERE districtCode = :districtCode LIMIT 1")
  suspend fun getDistrictMeta(districtCode: String): AreaPackMetaEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDistrictMeta(meta: AreaPackMetaEntity)

  @Query("DELETE FROM mosque_summaries WHERE districtCode = :districtCode")
  suspend fun deleteDistrictMosques(districtCode: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMosques(mosques: List<MosqueSummaryEntity>)

  @Transaction
  suspend fun replaceDistrictPack(meta: AreaPackMetaEntity, mosques: List<MosqueSummaryEntity>) {
    deleteDistrictMosques(meta.districtCode)
    if (mosques.isNotEmpty()) {
      insertMosques(mosques)
    }
    upsertDistrictMeta(meta)
  }

  @Query("DELETE FROM area_pack_meta WHERE districtCode = :districtCode")
  suspend fun deleteDistrictMeta(districtCode: String)

  @Transaction
  suspend fun removeOfflineDistrict(districtCode: String) {
    deleteDistrictMosques(districtCode)
    deleteDistrictMeta(districtCode)
  }

  @Query(
    """
    SELECT * FROM mosque_summaries
    WHERE lat BETWEEN :minLat AND :maxLat
      AND lng BETWEEN :minLng AND :maxLng
    """
  )
  fun observeInBoundingBox(
    minLat: Double,
    maxLat: Double,
    minLng: Double,
    maxLng: Double,
  ): Flow<List<MosqueSummaryEntity>>

  @Query("SELECT * FROM mosque_summaries ORDER BY nameBn ASC")
  fun observeAllSummaries(): Flow<List<MosqueSummaryEntity>>

  @Query("SELECT * FROM mosque_summaries WHERE districtCode = :districtCode ORDER BY nameBn ASC")
  fun observeByDistrict(districtCode: String): Flow<List<MosqueSummaryEntity>>

  @Query("SELECT * FROM mosque_summaries WHERE id = :mosqueId LIMIT 1")
  suspend fun getSummaryById(mosqueId: String): MosqueSummaryEntity?

  @Query("SELECT * FROM mosque_details WHERE id = :mosqueId LIMIT 1")
  suspend fun getCachedDetail(mosqueId: String): MosqueDetailEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDetail(entity: MosqueDetailEntity)

  @Query("SELECT * FROM mosque_photo_cache WHERE mosqueId = :mosqueId LIMIT 1")
  suspend fun getCachedPhoto(mosqueId: String): MosquePhotoCacheEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPhotoCache(entity: MosquePhotoCacheEntity)

  @Query("DELETE FROM mosque_photo_cache WHERE mosqueId = :mosqueId")
  suspend fun deletePhotoCache(mosqueId: String)

  @Query("SELECT mosqueId FROM favorites")
  fun observeFavoriteIds(): Flow<List<String>>

  @Query(
    """
    SELECT m.* FROM mosque_summaries m
    INNER JOIN favorites f ON m.id = f.mosqueId
    ORDER BY f.addedAtEpochMs DESC
    """
  )
  fun observeFavoriteMosques(): Flow<List<MosqueSummaryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun addFavorite(favorite: FavoriteEntity)

  @Query("DELETE FROM favorites WHERE mosqueId = :mosqueId")
  suspend fun removeFavorite(mosqueId: String)

  @Query("DELETE FROM favorites")
  suspend fun clearFavorites()

  @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE mosqueId = :mosqueId)")
  fun observeIsFavorite(mosqueId: String): Flow<Boolean>

  @Query("DELETE FROM mosque_summaries")
  suspend fun clearAllSummaries()

  @Query("DELETE FROM mosque_details")
  suspend fun clearAllDetails()

  @Query("DELETE FROM area_pack_meta")
  suspend fun clearAllMeta()
}
