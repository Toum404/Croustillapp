package fr.croustillapp.visual.restaurant.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import fr.croustillapp.R
import fr.croustillapp.data.model.UiPlat
import fr.croustillapp.data.translator.getAllergenTranslation
import fr.croustillapp.data.translator.getDishTypeTranslation
import fr.croustillapp.ui.theme.AppDimens

@Composable
fun PlatItemRow(
    plat: UiPlat,
    onExportClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onCopyClick: () -> Unit
) {
    var showDetailPopup by remember { mutableStateOf(false) }
    var showDropdownMenu by remember { mutableStateOf(false) }
    var pressOffset by remember { mutableStateOf(IntOffset.Zero) }
    val density = LocalDensity.current

    val isInfoPlat = plat.nature.equals("INFO", ignoreCase = true)
    val isTitlePlat = plat.libelle.trim().endsWith(":")

    val isNonInteractive = isInfoPlat || isTitlePlat

    val rowContentColor = if (showDetailPopup) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val prixText = plat.prix?.takeIf { it.isNotEmpty() }?.joinToString(" / ") {
        "%.2f €".format(it)
    }

    val pointsText = plat.points?.let { pts ->
        if (pts % 1.0 == 0.0) {
            "${pts.toInt()} ⬢"
        } else {
            "$pts ⬢"
        }
    }

    val metaText = when {
        !prixText.isNullOrBlank() && !pointsText.isNullOrBlank() -> "$prixText | $pointsText"
        !prixText.isNullOrBlank() -> prixText
        !pointsText.isNullOrBlank() -> pointsText
        else -> null
    }

    val hasVege = plat.vegetarien == true
    val hasOrigines = !plat.origines.isNullOrEmpty()
    val hasLabels = !plat.labels.isNullOrEmpty()
    val hasAllergenes = !plat.allergenes.isNullOrEmpty()
    val hasExtraBadges = hasVege || hasOrigines || hasLabels || hasAllergenes

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (showDetailPopup) MaterialTheme.colorScheme.secondaryContainer
                else Color.Transparent,
                shape = RoundedCornerShape(AppDimens.cornerSmall)
            )
            .pointerInput(isInfoPlat) {
                detectTapGestures(
                    onTap = { offset ->
                        if (!isNonInteractive) {
                            pressOffset = IntOffset(offset.x.toInt(), offset.y.toInt())
                            showDetailPopup = true
                        }
                    },
                    onLongPress = { offset ->
                        pressOffset = IntOffset(offset.x.toInt(), offset.y.toInt())
                        showDropdownMenu = true
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isTitlePlat) 0.dp else 8.dp,
                    vertical = 2.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val bullet = when {
                isTitlePlat -> ""
                isInfoPlat -> "•"
                showDetailPopup -> "▪"
                else -> "▫"
            }

            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isTitlePlat) {
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = rowContentColor
                    )
                }

                Text(
                    text = plat.libelle,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp,
                    color = rowContentColor
                )
            }

            if (metaText != null || hasExtraBadges) {
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (hasExtraBadges && !isTitlePlat) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasVege) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_popup_vege),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (hasLabels) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_popup_label),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (hasOrigines) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_popup_world),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (hasAllergenes) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_popup_allergene),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    if (metaText != null) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = metaText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (showDetailPopup) {
            Popup(
                alignment = Alignment.TopStart,
                offset = pressOffset,
                onDismissRequest = { showDetailPopup = false }
            ) {
                PlatDetailPopupContent(
                    plat = plat,
                    onClose = { showDetailPopup = false }
                )
            }
        }

        DropdownMenu(
            expanded = showDropdownMenu,
            onDismissRequest = { showDropdownMenu = false },
            offset = with(density) { DpOffset(pressOffset.x.toDp(), pressOffset.y.toDp()) },
            modifier = Modifier.background(MaterialTheme.colorScheme.background)
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_act_export)) },
                onClick = {
                    showDropdownMenu = false
                    onExportClick()
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ddm_img),
                        modifier = Modifier.size(20.dp),
                        contentDescription = null
                    )
                }
            )

            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_act_event)) },
                onClick = {
                    showDropdownMenu = false
                    onCalendarClick()
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ddm_event),
                        modifier = Modifier.size(20.dp),
                        contentDescription = null
                    )
                }
            )

            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_act_copy)) },
                onClick = {
                    showDropdownMenu = false
                    onCopyClick()
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_copy_off),
                        modifier = Modifier.size(20.dp),
                        contentDescription = stringResource(R.string.copie_action)
                    )
                }
            )
        }
    }
}

@Composable
fun PlatDetailPopupContent(
    plat: UiPlat,
    onClose: () -> Unit
) {
    val hasVege = plat.vegetarien == true
    val hasOrigines = !plat.origines.isNullOrEmpty()
    val hasLabels = !plat.labels.isNullOrEmpty()
    val hasAllergenes = !plat.allergenes.isNullOrEmpty()

    Surface(
        shape = RoundedCornerShape(AppDimens.cornerSmall),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 6.dp,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 250.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(AppDimens.cornerSmall)
            )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val translatedType = if (!plat.type.isNullOrBlank()) {
                    getDishTypeTranslation(plat.type)
                } else {
                    stringResource(R.string.dish_inconnu)
                }

                Text(
                    text = translatedType,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bs_close),
                        contentDescription = stringResource(R.string.bs_btn_1),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(14.dp)
                    )
                }
            }

            HorizontalDivider()

            val hasBadgesRow = hasVege || hasLabels || hasOrigines

            if (hasBadgesRow) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(AppDimens.cornerSmall))
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasVege) {
                        PlatBadge(
                            iconRes = R.drawable.ic_popup_vege,
                            text = stringResource(R.string.vegetarien)
                        )
                    }

                    if (hasLabels) {
                        val labelsText = plat.labels
                            .joinToString(", ") { it.replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() } }
                        PlatBadge(
                            iconRes = R.drawable.ic_popup_label,
                            text = labelsText
                        )
                    }

                    if (hasOrigines) {
                        val originesText = plat.origines.joinToString(", ")
                        PlatBadge(
                            iconRes = R.drawable.ic_popup_world,
                            text = originesText
                        )
                    }
                }
            }

            if (hasAllergenes) {
                val allergenCount = plat.allergenes.size
                val translatedAllergens = plat.allergenes.map { getAllergenTranslation(it) }
                val allergenesText = translatedAllergens.joinToString(", ")

                val allergenLabelText = androidx.compose.ui.res.pluralStringResource(
                    id = R.plurals.allergene_label,
                    count = allergenCount,
                    allergenesText
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(AppDimens.cornerSmall))
                        .background(MaterialTheme.colorScheme.tertiaryContainer)
                        .padding(vertical = 6.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_popup_allergene),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = allergenLabelText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            if (!hasBadgesRow && !hasAllergenes) {
                Text(
                    text = stringResource(R.string.no_additional_info),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
private fun PlatBadge(
    iconRes: Int,
    text: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(AppDimens.cornerSmall))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(vertical = 6.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}
