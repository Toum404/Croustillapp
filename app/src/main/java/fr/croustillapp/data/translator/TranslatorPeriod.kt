package fr.croustillapp.data.translator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import fr.croustillapp.R

@Composable
@ReadOnlyComposable
fun getPeriodTranslation(type: String): String {
    return when (type.trim().lowercase()) {
        "matin" -> stringResource(R.string.bs_colonne_matin)
        "midi" -> stringResource(R.string.bs_colonne_midi)
        "soir" -> stringResource(R.string.bs_colonne_soir)
        else -> type.lowercase().replaceFirstChar { it.uppercase() }
    }
}