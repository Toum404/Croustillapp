package fr.croustillapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RestaurantInsightsResponse(
    val success: Boolean,
    val data: RestaurantInsightsData
)

@Serializable
data class RestaurantInsightsData(
    val couverture: CouvertureDto,
    @SerialName("delai_publication")
    val delaiPublication: DelaiPublicationDto
)

@Serializable
data class CouvertureDto(
    @SerialName("taux_couverture")
    val tauxCouverture: Double
)

@Serializable
data class DelaiPublicationDto(
    @SerialName("moyenne_jours")
    val moyenneJours: Double?
)