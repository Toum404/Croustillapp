package fr.croustillapp.data.model

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * FR: Entite de persistance locale representant la structure d'un restaurant stockee dans Room.
 * EN: Local Room persistent entity structure defining a cached restaurant row.
 */
@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String?,
    val acceptsIzly: Boolean,
    val pmr: Boolean,
    val isOpen: Boolean,
    val region: String,
    val regionCode: Int,
    val zone: String,
    val type: String,
    val adresse: String?,
    val latitude: Double,
    val longitude: Double,
    val email: String?,
    val telephone: String?,
    val horaires: List<String>?,
    val joursOuvert: List<JourOuvertDto>?
)

/**
 * FR: Modele de donnees metier (Domaine) optimise pour Compose avec l'annotation @Immutable.
 * EN: UI Domain business model tagged as @Immutable for optimal Jetpack Compose recomposition metrics.
 */
@Immutable
@Parcelize
data class Restaurant(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val acceptsIzly: Boolean,
    val pmr: Boolean = true,
    val isOpen: Boolean = true,
    val region: String,
    val regionCode: Int,
    val zone: String,
    val type: String,
    val adresse: String?,
    val latitude: Double,
    val longitude: Double,
    val email: String?,
    val telephone: String?,
    val horaires: List<String>? = null,
    val joursOuvert: List<JourOuvert>? = null,
    val distance: Float? = null
) : Parcelable

@Parcelize
data class JourOuvert(val jour: String, val ouverture: Ouverture) : Parcelable

@Parcelize
data class Ouverture(val matin: Boolean, val midi: Boolean, val soir: Boolean) : Parcelable

@Serializable
data class ApiResponse(
    val success: Boolean,
    val data: List<RestaurantDto>
)

@Serializable
data class RestaurantDto(
    val code: Int,
    val region: RegionDto,
    val type: TypeDto,
    val nom: String,
    val adresse: String? = null,
    val latitude: Double,
    val longitude: Double,
    val horaires: List<String>? = null,
    @SerialName("jours_ouvert")
    val joursOuvert: List<JourOuvertDto>,
    @SerialName("image_url")
    val imageUrl: String? = null,
    val email: String? = null,
    val telephone: String? = null,
    @SerialName("ispmr")
    val isPmr: Boolean? = null,
    val zone: String,
    val paiement: Set<String>? = null,
    val ouvert: Boolean,
    val actif: Boolean? = null
)

@Serializable
data class RegionDto(val code: Int, val libelle: String)

@Serializable
data class TypeDto(val code: Int, val libelle: String)

@Serializable
data class JourOuvertDto(val jour: String, val ouverture: OuvertureDto)

@Serializable
data class OuvertureDto(val matin: Boolean, val midi: Boolean, val soir: Boolean)

/**
 * FR: Parseur JSON configure globalement pour ignorer les cles inconnues renvoyees par l'API.
 * EN: Shared Json parser setup resilient against newly appended unknown backend attributes.
 */
val MyJsonParser = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

/**
 * FR: Transforme un objet de transfert reseau (DTO) en entite stockable localement (Room).
 * EN: Map network data DTO models smoothly into flat storage-ready database entities.
 */
fun RestaurantDto.toEntity(): RestaurantEntity {
    return RestaurantEntity(
        id = code.toString(),
        name = nom,
        imageUrl = imageUrl,
        acceptsIzly = paiement?.contains("IZLY") == true,
        pmr = isPmr ?: false,
        isOpen = ouvert,
        region = region.libelle,
        regionCode = region.code,
        zone = zone,
        type = type.libelle,
        adresse = adresse,
        latitude = latitude,
        longitude = longitude,
        email = email,
        telephone = telephone,
        horaires = horaires,
        joursOuvert = joursOuvert
    )
}

/**
 * FR: Convertit une entite de base de donnees locale en modele de domaine consomme par l'UI.
 * EN: Converts local entity rows back into clear rich typed domain UI models.
 */
fun RestaurantEntity.toDomain(): Restaurant {
    return Restaurant(
        id = id,
        name = name,
        imageUrl = imageUrl,
        acceptsIzly = acceptsIzly,
        pmr = pmr,
        isOpen = isOpen,
        region = region,
        regionCode = regionCode,
        zone = zone,
        type = type,
        adresse = adresse,
        latitude = latitude,
        longitude = longitude,
        email = email,
        telephone = telephone,
        horaires = horaires,
        joursOuvert = joursOuvert?.map { dto ->
            JourOuvert(
                jour = dto.jour,
                ouverture = Ouverture(
                    matin = dto.ouverture.matin,
                    midi = dto.ouverture.midi,
                    soir = dto.ouverture.soir
                )
            )
        }
    )
}

@Serializable
data class RestaurantStatusMinimalResponse(
    val success: Boolean,
    val data: List<RestaurantStatusMinimalDto>
)

@Serializable
data class RestaurantStatusMinimalDto(
    val code: Int,
    val ouvert: Boolean,
    val actif: Boolean
)

@Serializable
data class MenuResponse(
    val success: Boolean,
    val data: List<DailyMenuDto>
)

@Serializable
data class DailyMenuDto(
    val code: Int? = null,
    val date: String,
    val repas: List<RepasDto>
)

@Serializable
data class RepasDto(
    val code: Int? = null,
    val type: String,
    val categories: List<CategoryDto>
)

@Serializable
data class CategoryDto(
    val code: Int? = null,
    val libelle: String,
    val plats: List<PlatDto>
)

@Serializable
data class PlatDto(
    val code: Int? = null,
    val libelle: String,
    val analyse: PlatAnalyseDto? = null
)

@Serializable
data class PlatAnalyseDto(
    val libelle: String? = null,
    val nature: String? = null,
    val points: Double? = null,
    val vegetarien: Boolean? = null,
    val labels: List<String>? = null,
    val origines: List<String>? = null,
    val prix: List<Double>? = null,
    val type: String? = null,
    @SerialName("allergenes_declares")
    val allergenesDeclares: List<String>? = null
)