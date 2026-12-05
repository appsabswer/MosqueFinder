package com.abswer.mosquefinder.data.repository

import android.content.Context
import com.abswer.mosquefinder.data.local.AppDatabase
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.local.UserPreferencesDataStore
import com.abswer.mosquefinder.data.local.entity.AreaPackMetaEntity
import com.abswer.mosquefinder.data.local.entity.FavoriteEntity
import com.abswer.mosquefinder.data.local.entity.MosqueDetailEntity
import com.abswer.mosquefinder.data.local.entity.MosquePhotoCacheEntity
import com.abswer.mosquefinder.data.local.entity.MosqueSummaryEntity
import com.abswer.mosquefinder.data.remote.AreaPackCodec
import com.abswer.mosquefinder.data.remote.CatalogDistrictEntry
import com.abswer.mosquefinder.data.remote.ExternalPhotoHostClient
import com.abswer.mosquefinder.data.remote.FirestoreMapper
import com.abswer.mosquefinder.domain.model.MosqueDetail
import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.domain.model.ReportReason
import com.abswer.mosquefinder.util.DistanceCalculator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Singleton
class MosqueRepository @Inject constructor(
  @param:ApplicationContext private val context: Context,
  private val firestore: FirebaseFirestore,
  private val firebaseAuth: FirebaseAuth,
  private val database: AppDatabase,
  private val prefs: UserPreferencesDataStore,
  private val areaPackCodec: AreaPackCodec,
  private val bdLocationProvider: BdLocationProvider,
  private val externalPhotoHostClient: ExternalPhotoHostClient,
  private val json: Json,
) {
  companion object {
    private const val CATALOG_TTL_MS = 6L * 60L * 60L * 1000L // 6 hours
    private const val MAX_PHOTO_CACHE_BYTES = 25L * 1024L * 1024L // 25 MB LRU cap
    private const val MAX_FAVORITE_IDS = 200
  }

  private val dao = database.mosqueDao()

  fun observeSyncedDistricts(): Flow<List<AreaPackMetaEntity>> = dao.observeSyncedDistricts()

  fun observeAllMosques(): Flow<List<MosqueSummary>> =
    dao.observeAllSummaries().map { list -> list.map { it.toDomain() } }

  fun observeMosquesByDistrict(districtCode: String): Flow<List<MosqueSummary>> =
    dao.observeByDistrict(districtCode).map { list -> list.map { it.toDomain() } }

  fun observeNearbyMosques(
    lat: Double,
    lng: Double,
    radiusKm: Double,
  ): Flow<List<MosqueSummary>> {
    val box = DistanceCalculator.boundingBox(lat, lng, radiusKm)
    return dao.observeInBoundingBox(box.minLat, box.maxLat, box.minLng, box.maxLng).map { entities ->
      entities
        .map { entity ->
          val dist = DistanceCalculator.haversineKm(lat, lng, entity.lat, entity.lng)
          entity.toDomain(distanceKm = dist)
        }
        .filter { (it.distanceKm ?: Double.MAX_VALUE) <= radiusKm }
        .sortedBy { it.distanceKm ?: Double.MAX_VALUE }
    }
  }

  fun observeFavoriteMosques(): Flow<List<MosqueSummary>> =
    dao.observeFavoriteMosques().map { list -> list.map { it.toDomain() } }

  fun observeFavoriteIds(): Flow<Set<String>> =
    dao.observeFavoriteIds().map { it.toSet() }

  fun observeIsFavorite(mosqueId: String): Flow<Boolean> = dao.observeIsFavorite(mosqueId)

  suspend fun fetchCatalog(force: Boolean = false): Result<Map<String, CatalogDistrictEntry>> =
    runCatching {
      val now = System.currentTimeMillis()
      val currentPrefs = prefs.current()
      val source =
        if (!force && now - currentPrefs.lastCatalogCheckEpochMs < CATALOG_TTL_MS) {
          Source.CACHE
        } else {
          Source.DEFAULT
        }
      val doc =
        runCatching { firestore.collection("meta").document("catalog").get(source).await() }
          .getOrElse {
            if (source == Source.CACHE) {
              firestore.collection("meta").document("catalog").get().await()
            } else {
              throw it
            }
          }
      if (source == Source.DEFAULT && !doc.metadata.isFromCache) {
        prefs.setLastCatalogCheck(now)
      }
      FirestoreMapper.parseCatalog(doc)
    }

  suspend fun syncDistrictIfNeeded(
    districtCode: String,
    force: Boolean = false,
  ): Result<Int> = runCatching {
    val catalog = fetchCatalog(force = force).getOrThrow()
    val remoteMeta = catalog[districtCode]
    val localMeta = dao.getDistrictMeta(districtCode)

    if (remoteMeta == null) {
      // District has no published mosques yet; record empty check without failing
      if (localMeta == null) {
        val bnName = bdLocationProvider.findDistrictByCode(districtCode)?.nameBn ?: districtCode
        dao.upsertDistrictMeta(
          AreaPackMetaEntity(
            districtCode = districtCode,
            districtNameBn = bnName,
            version = 0L,
            mosqueCount = 0,
            lastSyncedAtEpochMs = System.currentTimeMillis(),
          ),
        )
      }
      return@runCatching localMeta?.mosqueCount ?: 0
    }

    if (!force && localMeta != null && localMeta.version >= remoteMeta.version) {
      return@runCatching localMeta.mosqueCount
    }

    val packDoc = firestore.collection("areaPacks").document(districtCode).get().await()
    if (!packDoc.exists()) {
      return@runCatching localMeta?.mosqueCount ?: 0
    }

    val blobBytes = packDoc.getBlob("payload")?.toBytes() ?: ByteArray(0)
    val summaries = areaPackCodec.decodeGzip(blobBytes)
    val entities = summaries.map { MosqueSummaryEntity.fromDomain(it) }
    val districtNameBn =
      packDoc.getString("districtNameBn")
        ?: bdLocationProvider.findDistrictByCode(districtCode)?.nameBn
        ?: districtCode

    dao.replaceDistrictPack(
      meta =
        AreaPackMetaEntity(
          districtCode = districtCode,
          districtNameBn = districtNameBn,
          version = (packDoc.getLong("version") ?: remoteMeta.version),
          mosqueCount = entities.size,
          lastSyncedAtEpochMs = System.currentTimeMillis(),
        ),
      mosques = entities,
    )
    entities.size
  }

  suspend fun removeOfflineDistrict(districtCode: String) {
    dao.removeOfflineDistrict(districtCode)
  }

  suspend fun getMosqueDetail(mosqueId: String, forceRefresh: Boolean = false): Result<MosqueDetail> =
    runCatching {
      if (!forceRefresh) {
        val cached = dao.getCachedDetail(mosqueId)
        if (cached != null) {
          val parsed = json.decodeFromString<MosqueDetail>(cached.jsonPayload)
          val summary = dao.getSummaryById(mosqueId)
          val isStale =
            summary != null &&
              (summary.updatedAtEpochMs > parsed.updatedAtEpochMs || (summary.hasPhoto && !parsed.hasPhoto))
          if (!isStale) {
            return@runCatching parsed
          }
        }
      }

      val doc = firestore.collection("mosques").document(mosqueId).get().await()
      val detail =
        FirestoreMapper.mosqueFromDoc(doc)
          ?: error("মসজিদের বিস্তারিত তথ্য পাওয়া যায়নি।")
      dao.upsertDetail(
        MosqueDetailEntity(
          id = detail.id,
          jsonPayload = json.encodeToString(detail),
          fetchedAtEpochMs = System.currentTimeMillis(),
        ),
      )
      detail
    }.recoverCatching { err ->
      // Fallback to Room cached detail or summary projection if offline
      dao.getCachedDetail(mosqueId)?.let {
        return@recoverCatching json.decodeFromString<MosqueDetail>(it.jsonPayload)
      }
      val summary = dao.getSummaryById(mosqueId)?.toDomain() ?: throw err
      MosqueDetail(
        id = summary.id,
        nameBn = summary.nameBn,
        nameEn = summary.nameEn,
        type = summary.type,
        division = summary.division,
        districtCode = summary.districtCode,
        districtNameBn = summary.districtNameBn,
        upazila = summary.upazila,
        villageOrArea = summary.villageOrArea,
        lat = summary.lat,
        lng = summary.lng,
        trustBadge = summary.trustBadge,
        hasPhoto = summary.hasPhoto,
      )
    }

  suspend fun loadMosquePhotoFile(
    mosqueId: String,
    photoUrl: String = "",
    photoMirrorUrl: String = "",
  ): Result<File?> =
    withContext(Dispatchers.IO) {
      runCatching {
        val (resolvedUrl, resolvedMirror) =
          if (photoUrl.isNotBlank()) {
            photoUrl.trim() to photoMirrorUrl.trim()
          } else {
            val cachedDetail =
              dao.getCachedDetail(mosqueId)?.let {
                runCatching { json.decodeFromString<MosqueDetail>(it.jsonPayload) }.getOrNull()
              }
            (cachedDetail?.photoUrl?.trim().orEmpty()) to
              (cachedDetail?.photoMirrorUrl?.trim().orEmpty())
          }

        val dir = File(context.cacheDir, "mosque_photos").apply { mkdirs() }
        val targetFile = File(dir, "$mosqueId.webp")
        val urlMarkerFile = File(dir, "$mosqueId.url")
        val cached = dao.getCachedPhoto(mosqueId)
        if (cached != null) {
          val file = File(cached.localFilePath)
          val storedUrl = if (urlMarkerFile.exists()) urlMarkerFile.readText() else ""
          val urlMatches = resolvedUrl.isBlank() || storedUrl == resolvedUrl
          if (file.exists() && file.length() > 0L && urlMatches) {
            return@runCatching file
          }
        } else if (targetFile.exists() && targetFile.length() > 0L) {
          val storedUrl = if (urlMarkerFile.exists()) urlMarkerFile.readText() else ""
          if (resolvedUrl.isBlank() || storedUrl == resolvedUrl) {
            return@runCatching targetFile
          }
        }

        if (resolvedUrl.isNotBlank() || resolvedMirror.isNotBlank()) {
          val externalBytes = externalPhotoHostClient.downloadPhotoBytes(resolvedUrl, resolvedMirror)
          if (externalBytes != null && externalBytes.isNotEmpty()) {
            return@runCatching writeLocalPhoto(mosqueId, externalBytes, resolvedUrl)
          }
        }

        val doc = firestore.collection("mosquePhotos").document(mosqueId).get().await()
        if (!doc.exists()) return@runCatching null
        val bytes = doc.getBlob("webpBytes")?.toBytes() ?: return@runCatching null
        if (bytes.isEmpty()) return@runCatching null

        writeLocalPhoto(mosqueId, bytes, resolvedUrl)
      }
    }

  suspend fun cacheLocalPhoto(
    mosqueId: String,
    bytes: ByteArray,
    sourceUrl: String = "",
  ) {
    withContext(Dispatchers.IO) {
      writeLocalPhoto(mosqueId, bytes, sourceUrl)
    }
  }

  suspend fun invalidateCachedPhoto(mosqueId: String) {
    withContext(Dispatchers.IO) {
      val dir = File(context.cacheDir, "mosque_photos")
      File(dir, "$mosqueId.webp").delete()
      File(dir, "$mosqueId.url").delete()
      dao.deletePhotoCache(mosqueId)
    }
  }

  private suspend fun writeLocalPhoto(
    mosqueId: String,
    bytes: ByteArray,
    sourceUrl: String = "",
  ): File {
    val dir = File(context.cacheDir, "mosque_photos").apply { mkdirs() }
    val file = File(dir, "$mosqueId.webp")
    val tmpFile = File(dir, "$mosqueId.webp.tmp")
    tmpFile.writeBytes(bytes)
    if (!tmpFile.renameTo(file)) {
      file.writeBytes(bytes)
      tmpFile.delete()
    }
    val urlMarkerFile = File(dir, "$mosqueId.url")
    if (sourceUrl.isNotBlank()) {
      urlMarkerFile.writeText(sourceUrl)
    } else if (urlMarkerFile.exists()) {
      urlMarkerFile.delete()
    }
    dao.upsertPhotoCache(
      MosquePhotoCacheEntity(
        mosqueId = mosqueId,
        localFilePath = file.absolutePath,
        sizeBytes = bytes.size,
        fetchedAtEpochMs = System.currentTimeMillis(),
      ),
    )
    trimPhotoCacheIfNeeded(dir, keepMosqueId = mosqueId)
    return file
  }

  private fun trimPhotoCacheIfNeeded(dir: File, keepMosqueId: String) {
    runCatching {
      val webpFiles = dir.listFiles { f -> f.isFile && f.name.endsWith(".webp") } ?: return
      var totalSize = webpFiles.sumOf { it.length() }
      if (totalSize <= MAX_PHOTO_CACHE_BYTES) return
      val sortedOldest =
        webpFiles
          .filter { it.nameWithoutExtension != keepMosqueId }
          .sortedBy { it.lastModified() }
      for (old in sortedOldest) {
        if (totalSize <= MAX_PHOTO_CACHE_BYTES) break
        val len = old.length()
        if (old.delete()) {
          totalSize -= len
          File(dir, "${old.nameWithoutExtension}.url").delete()
        }
      }
    }
  }

  suspend fun toggleFavorite(mosqueId: String, currentlyFavorite: Boolean): Result<Boolean> =
    runCatching {
      val newState = !currentlyFavorite
      if (newState) {
        val currentCount = dao.observeFavoriteIds().first().size
        if (currentCount >= MAX_FAVORITE_IDS) {
          error("সর্বোচ্চ ২০০টি মসজিদ ফেভারিটে রাখা যাবে।")
        }
        dao.addFavorite(FavoriteEntity(mosqueId = mosqueId, addedAtEpochMs = System.currentTimeMillis()))
      } else {
        dao.removeFavorite(mosqueId)
      }
      val uid = firebaseAuth.currentUser?.uid
      if (uid != null) {
        val op =
          if (newState) FieldValue.arrayUnion(mosqueId) else FieldValue.arrayRemove(mosqueId)
        runCatching {
          firestore.collection("users").document(uid).update("favoriteIds", op).await()
        }
      }
      newState
    }

  suspend fun submitReport(
    mosqueId: String,
    mosqueNameBn: String,
    districtCode: String,
    reason: ReportReason,
    details: String,
  ): Result<Unit> = runCatching {
    val uid = firebaseAuth.currentUser?.uid ?: error("রিপোর্ট করতে সাইন-ইন প্রয়োজন।")
    val docRef = firestore.collection("reports").document()
    val payload =
      mapOf(
        "id" to docRef.id,
        "mosqueId" to mosqueId,
        "mosqueNameBn" to mosqueNameBn.take(120),
        "districtCode" to districtCode,
        "reason" to reason.wireValue,
        "details" to details.trim().take(300),
        "reportedBy" to uid,
        "status" to "open",
        "createdAt" to FieldValue.serverTimestamp(),
      )
    docRef.set(payload).await()
  }
}
