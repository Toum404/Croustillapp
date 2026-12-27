package fr.croustillapp.data.translator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import fr.croustillapp.R

@Composable
@ReadOnlyComposable
fun getDishTypeTranslation(type: String): String {
    return when (type.trim().uppercase()) {
        "ENTREE", "ENTRÉE" -> stringResource(R.string.dish_entree)
        "PLAT" -> stringResource(R.string.dish_plat)
        "ACCOMPAGNEMENT" -> stringResource(R.string.dish_accompagnement)
        "DESSERT" -> stringResource(R.string.dish_dessert)
        "FROMAGE" -> stringResource(R.string.dish_fromage)
        "BOISSON" -> stringResource(R.string.dish_boisson)
        "FORMULE" -> stringResource(R.string.dish_formule)
        "AUTRE" -> stringResource(R.string.dish_autre)
        "INFO" -> stringResource(R.string.dish_info)
        else -> { type.lowercase().replaceFirstChar { it.uppercase() } }
    }
}