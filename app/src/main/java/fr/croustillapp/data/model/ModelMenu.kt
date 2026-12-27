package fr.croustillapp.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class UiMenu(
    val code: Int?,
    val date: String,
    val repas: List<UiRepas>
)

@Immutable
data class UiRepas(
    val code: Int?,
    val type: String,
    val categories: List<UiCategory>
)

@Immutable
data class UiCategory(
    val code: Int?,
    val libelle: String,
    val plats: List<UiPlat>
)

@Immutable
data class UiPlat(
    val code: Int?,
    val libelle: String,
    val points: Double?,
    val prix: List<Double>?,
    val vegetarien: Boolean?,
    val labels: List<String>?,
    val origines: List<String>?,
    val type: String?,
    val allergenes: List<String>?,
    val nature: String?
)