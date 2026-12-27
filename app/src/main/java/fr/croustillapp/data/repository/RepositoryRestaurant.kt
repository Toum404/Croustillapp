package fr.croustillapp.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import fr.croustillapp.data.database.RestaurantDao
import fr.croustillapp.data.database.StatusUpdatePartial
import fr.croustillapp.data.model.GeoJsonFeatureCollection
import fr.croustillapp.data.model.MyJsonParser
import fr.croustillapp.data.model.Restaurant
import fr.croustillapp.data.model.RestaurantEntity
import fr.croustillapp.data.model.toDomain
import fr.croustillapp.data.model.toEntity
import fr.croustillapp.data.network.RestaurantApiService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * FR: Gestionnaire des donnees des restaurants (Cache local + API).
 * EN: Restaurant data manager (Local Cache + API).
 */
class RepositoryRestaurant(
    private val restaurantDao: RestaurantDao,
    private val apiService: RestaurantApiService,
    private val sharedPreferences: SharedPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    companion object {
        private const val LAST_UPDATE_KEY = "last_status_update_timestamp"
        private const val FIVE_MINUTES_IN_MS = 5 * 60 * 1000L
    }

    suspend fun getRestaurantsByIds(ids: List<String>): List<RestaurantEntity> {
        return restaurantDao.getRestaurantsByIds(ids)
    }

    suspend fun getRestaurantsCount(): Int = withContext(ioDispatcher) {
        restaurantDao.getRestaurantsCount()
    }

    suspend fun clearDatabase() = withContext(ioDispatcher) {
        restaurantDao.deleteAll()
    }

    suspend fun getMenu(restaurantId: String) = withContext(ioDispatcher) {
        apiService.getMenu(restaurantId)
    }

    suspend fun getInsights(restaurantId: String, limit: Int = 1) = withContext(ioDispatcher) {
        apiService.getRestaurantInsights(restaurantId, limit)
    }

    fun getAllRestaurantEntities(): Flow<List<RestaurantEntity>> {
        return restaurantDao.getAllRestaurants()
    }

    suspend fun loadRegionsGeoJson(context: Context): GeoJsonFeatureCollection? {
        return withContext(ioDispatcher) {
            try {
                val inputStream = context.assets.open("restaurants_default_map.json")
                val jsonString = inputStream.bufferedReader().use { it.readText() }
                MyJsonParser.decodeFromString<GeoJsonFeatureCollection>(jsonString)
            } catch (_: Exception) {
                null
            }
        }
    }

    val allRestaurants: Flow<List<Restaurant>> = restaurantDao.getAllRestaurants()
        .distinctUntilChanged()
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun refreshRestaurantsIfPossible(): Boolean = withContext(ioDispatcher) {
        try {
            val response = apiService.getRestaurants()
            if (response.success) {
                restaurantDao.insertAll(response.data.map { it.toEntity() })
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun refreshStatusesIfNeeded(): Set<String> = withContext(ioDispatcher) {
        val currentTime = System.currentTimeMillis()
        val lastUpdate = sharedPreferences.getLong(LAST_UPDATE_KEY, 0L)

        if (currentTime - lastUpdate < FIVE_MINUTES_IN_MS) return@withContext emptySet()

        try {
            val statusResponse = apiService.getRestaurantsStatus()
            if (statusResponse.success) {
                val existingEntities = restaurantDao.getAllRestaurants().first()
                val existingIds = existingEntities.map { it.id }.toSet()

                val statusDtos = statusResponse.data

                val updates = statusDtos.map { dto ->
                    StatusUpdatePartial(id = dto.code.toString(), isOpen = dto.ouvert)
                }
                restaurantDao.updateAllStatuses(updates)

                val remoteIds = statusDtos.map { dto -> dto.code.toString() }.toSet()
                val newIds = remoteIds - existingIds

                for (newId in newIds) {
                    try {
                        val singleResponse = apiService.getRestaurantById(newId)
                        if (singleResponse.success) {
                            restaurantDao.insertAll(listOf(singleResponse.data.toEntity()))
                        }
                    } catch (_: Exception) {
                        // ignore
                    }
                }

                sharedPreferences.edit { putLong(LAST_UPDATE_KEY, currentTime) }
                return@withContext newIds
            }
        } catch (_: Exception) {
            // ignore
        }
        return@withContext emptySet()
    }

    suspend fun checkCatalogFreshnessIfNeeded(): Boolean {
        val catalogLastUpdate = sharedPreferences.getLong("last_catalog_update_timestamp", 0L)
        val oneWeekInMs = 7 * 24 * 60 * 60 * 1000L
        val currentTime = System.currentTimeMillis()

        if (currentTime - catalogLastUpdate > oneWeekInMs) {
            val success = refreshRestaurantsIfPossible()
            if (success) {
                sharedPreferences.edit { putLong("last_catalog_update_timestamp", currentTime) }
                return true
            }
        }
        return false
    }

    suspend fun fetchRestaurantById(restaurantId: String): Restaurant? = withContext(ioDispatcher) {
    try {
            val response = apiService.getRestaurantById(restaurantId)
            if (response.success) {
                response.data.toEntity().toDomain()
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}