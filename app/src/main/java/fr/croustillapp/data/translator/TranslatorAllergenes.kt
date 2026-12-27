package fr.croustillapp.data.translator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import fr.croustillapp.R

@Composable
@ReadOnlyComposable
fun getAllergenTranslation(allergen: String): String {
    return when (allergen.trim().uppercase()) {
        "GLUTEN", "1" -> stringResource(R.string.allergene_gluten)
        "CRUSTACES", "CRUSTACÉS", "2" -> stringResource(R.string.allergene_crustaces)
        "OEUFS", "ŒUFS", "3" -> stringResource(R.string.allergene_oeufs)
        "POISSONS", "4" -> stringResource(R.string.allergene_poissons)
        "ARACHIDES", "5" -> stringResource(R.string.allergene_arachides)
        "SOJA", "6" -> stringResource(R.string.allergene_soja)
        "LAIT", "7" -> stringResource(R.string.allergene_lait)
        "FRUITS_A_COQUE", "8" -> stringResource(R.string.allergene_fruits_a_coque)
        "CELERI", "CÉLERI", "9" -> stringResource(R.string.allergene_celeri)
        "MOUTARDE", "10" -> stringResource(R.string.allergene_moutarde)
        "SESAME", "SÉSAME", "11" -> stringResource(R.string.allergene_sesame)
        "SULFITES", "12" -> stringResource(R.string.allergene_sulfites)
        "LUPIN", "13" -> stringResource(R.string.allergene_lupin)
        "MOLLUSQUES", "14" -> stringResource(R.string.allergene_mollusques)
        else -> allergen
    }
}