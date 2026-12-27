package fr.croustillapp.data.translator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import fr.croustillapp.R

@Composable
@ReadOnlyComposable
fun getTranslationForType(type: String): String {
    return when (type.trim().lowercase()) {
        "tous", "toutes" -> stringResource(R.string.type)
        "brasserie" -> stringResource(R.string.type_brasserie)
        "cafétéria" -> stringResource(R.string.type_cafeteria)
        "coffee" -> stringResource(R.string.type_coffee)
        "kiosque" -> stringResource(R.string.type_kiosque)
        "libre-service" -> stringResource(R.string.type_libre_service)
        "pizzéria" -> stringResource(R.string.type_pizzeria)
        "restaurant" -> stringResource(R.string.type_restaurant)
        "restaurant administratif" -> stringResource(R.string.type_resto_admin)
        "restaurant agréé" -> stringResource(R.string.type_resto_agree)
        "restaurant géré" -> stringResource(R.string.type_resto_gere)
        "sandwicherie" -> stringResource(R.string.type_sandwicherie)
        "triporteur" -> stringResource(R.string.type_triporteur)
        "épicerie" -> stringResource(R.string.type_epicerie)
        else -> type
    }
}