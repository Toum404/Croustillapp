package fr.croustillapp.visual.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.croustillapp.R
import fr.croustillapp.ui.theme.AppDimens
import fr.croustillapp.visual.components.MainContainer
import fr.croustillapp.visual.components.SettingsContentBloc
import fr.croustillapp.visual.components.SettingsContentDDM
import fr.croustillapp.visual.components.SettingsContentEpur
import fr.croustillapp.visual.components.SettingsContentSlider
import fr.croustillapp.visual.components.SettingsContentSwitch
import fr.croustillapp.visual.components.SettingsHeader
import fr.croustillapp.visual.dialog.DialogClearData
import fr.croustillapp.visual.dialog.DialogLocation
import fr.croustillapp.visual.dialog.QrCodeBottomSheet
import fr.croustillapp.visual.restaurant.RestaurantViewModel
import kotlinx.coroutines.launch

@Composable
fun ScreenSettings(
    viewModel: RestaurantViewModel,
    isBottomBarVisible: Boolean,
    onCloseToHomeClick: () -> Unit
) {
    val isMinimalModeEnabled by viewModel.isMinimalModeEnabled.collectAsStateWithLifecycle()

    val selectedAppLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val selectedLinkLanguage by viewModel.linkLanguage.collectAsStateWithLifecycle()

    val selectedThemeOption by viewModel.themeOption.collectAsStateWithLifecycle()
    val isPureBlackEnabled by viewModel.isPureBlackEnabled.collectAsStateWithLifecycle()
    val isDynamicColorEnabled by viewModel.isDynamicColorEnabled.collectAsStateWithLifecycle()

    val isZoomButtons by viewModel.isZoomButtons.collectAsStateWithLifecycle()
    val isOldNamesEnabled by viewModel.isOldNamesEnabled.collectAsStateWithLifecycle()

    val isCustomLocationEnabled by viewModel.isCustomLocationEnabled.collectAsStateWithLifecycle()

    val selectedMaxDistance by viewModel.maxDistanceFilter.collectAsStateWithLifecycle()

    var showQrCodeBottomSheet by remember { mutableStateOf(false) }
    var showCustomLocationDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val urlGitHub = stringResource(R.string.url_github)
    val urlFdroid = stringResource(R.string.url_fdroid)
    val urlDiscord = stringResource(R.string.url_discord)

    val localizedLang = viewModel.getLocalizedUrlSegment(selectedLinkLanguage)

    val urlApp = "https://croustillant.menu/$localizedLang/mobile/android"
    val urlSite = "https://croustillant.menu/$localizedLang"

    var isFineGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    var isCoarseGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    
    val updatePermissionsState = {
        isFineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        isCoarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    val currentPermissionLevel = when {
        isFineGranted -> 2
        isCoarseGranted -> 1
        else -> 0
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        updatePermissionsState()
        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            viewModel.refreshLocationPermissions()
        }
    }

    val errorToast = stringResource(R.string.error_parametres)

    val openAppSettings = remember(context) {
        {
            try {
                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(context, errorToast, Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                updatePermissionsState()
                viewModel.checkLocationPermissionAndFetch()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val scrollState = rememberScrollState()

    val density = LocalDensity.current

    val initialHeight = 400.dp
    val minHeight = 150.dp

    val maxCollapsePx = with(density) { (initialHeight - minHeight).toPx() }

    var surfaceCollapseOffset by remember { mutableFloatStateOf(0f) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0) {
                    if (scrollState.value == 0 && surfaceCollapseOffset < maxCollapsePx) {
                        val oldOffset = surfaceCollapseOffset
                        surfaceCollapseOffset = (surfaceCollapseOffset - available.y).coerceIn(0f, maxCollapsePx)
                        val consumed = surfaceCollapseOffset - oldOffset
                        return Offset(0f, -consumed)
                    }
                }
                else if (available.y > 0 && scrollState.value == 0 && surfaceCollapseOffset > 0f) {
                    val oldOffset = surfaceCollapseOffset
                    surfaceCollapseOffset = (surfaceCollapseOffset - available.y).coerceIn(0f, maxCollapsePx)
                    val consumed = oldOffset - surfaceCollapseOffset
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }
        }
    }

    MainContainer(
        isBottomBarVisible = isBottomBarVisible,
        isMinimalModeEnabled = isMinimalModeEnabled
    ) {
        val isLandscape = maxWidth > maxHeight

        LaunchedEffect(isLandscape) {
            scrollState.scrollTo(0)
        }

        val containerModifier = Modifier
            .fillMaxSize()
            .widthIn(max = AppDimens.MaxContentWidth)

        val settingsContentComposable: @Composable (Modifier) -> Unit = { settingsModifier ->
            ScreenSettingsContent(
                isOldNamesEnabled = isOldNamesEnabled,
                onToggleOldNames = { viewModel.toggleOldNames(it) },
                isZoomButtons = isZoomButtons,
                onToggleExtraInfo = { viewModel.toggleExtraInfo(it) },
                isMinimalModeEnabled = isMinimalModeEnabled,
                onToggleMinimalMode = { viewModel.toggleMinimalMode(it) },
                selectedAppLanguage = selectedAppLanguage,
                onAppLanguageSelected = { language ->
                    viewModel.setAppLanguage(language)
                },
                selectedLinkLanguage = selectedLinkLanguage,
                onLinkLanguageSelected = { viewModel.setLinkLanguage(it) },
                selectedThemeOption = selectedThemeOption,
                onThemeSelected = { viewModel.setThemeOption(it) },
                isDynamicColorEnabled = isDynamicColorEnabled,
                onToggleDynamicColor = { viewModel.toggleDynamicColor(it) },
                isPureBlackEnabled = isPureBlackEnabled,
                onTogglePureBlack = { viewModel.togglePureBlack(it) },
                isFineGranted = isFineGranted,
                isCoarseGranted = isCoarseGranted,
                onLocationPermissionChange = { newValue ->
                    updatePermissionsState()
                    val targetCran = newValue.toInt()

                    if (targetCran > currentPermissionLevel) {
                        val activity = context as? android.app.Activity
                        val showRationale = activity != null && androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(
                            activity,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )

                        when {
                            !isCoarseGranted && !isFineGranted && showRationale -> {
                                openAppSettings()
                            }
                            !isCoarseGranted -> {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                )
                            }
                            targetCran == 2 -> {
                                locationPermissionLauncher.launch(
                                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                                )
                            }
                            else -> {
                                openAppSettings()
                            }
                        }
                    }
                },
                isCustomLocationEnabled = isCustomLocationEnabled,
                selectedMaxDistance = selectedMaxDistance,
                onMaxDistanceSelected = { viewModel.setMaxDistanceFilter(it) },
                onToggleCustomLocation = { enabled ->
                    if (enabled) {
                        showCustomLocationDialog = true
                    } else {
                        viewModel.disableCustomLocation()
                    }
                },
                onClearDataClick = {
                    showClearDataDialog = true
                },
                modifier = settingsModifier
            )
        }

        if (isLandscape) {
            Row(
                modifier = containerModifier,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                SettingsHeader(
                    isLandscape = true,
                    isMinimalModeEnabled = isMinimalModeEnabled,
                    initialHeight = initialHeight,
                    minHeight = minHeight,
                    surfaceCollapseOffset = surfaceCollapseOffset,
                    maxCollapsePx = maxCollapsePx,
                    onCloseToHomeClick = onCloseToHomeClick,
                    urlGitHub = urlGitHub,
                    urlFdroid = urlFdroid,
                    urlDiscord = urlDiscord,
                    urlApp = urlApp,
                    urlSite = urlSite,
                    onShowQrCodeClick = { showQrCodeBottomSheet = true },
                    modifier = Modifier.weight(0.85f).fillMaxHeight()
                )
                settingsContentComposable(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(AppDimens.cornerSmall))
                        .background(MaterialTheme.colorScheme.background)
                        .verticalScroll(scrollState)
                )
            }
        } else {
            Column(
                modifier = containerModifier
                    .nestedScroll(nestedScrollConnection),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SettingsHeader(
                    isLandscape = false,
                    isMinimalModeEnabled = isMinimalModeEnabled,
                    initialHeight = initialHeight,
                    minHeight = minHeight,
                    surfaceCollapseOffset = surfaceCollapseOffset,
                    maxCollapsePx = maxCollapsePx,
                    onCloseToHomeClick = onCloseToHomeClick,
                    urlGitHub = urlGitHub,
                    urlFdroid = urlFdroid,
                    urlDiscord = urlDiscord,
                    urlApp = urlApp,
                    urlSite = urlSite,
                    onShowQrCodeClick = { showQrCodeBottomSheet = true },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )

                settingsContentComposable(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(AppDimens.cornerSmall))
                        .background(MaterialTheme.colorScheme.background)
                        .verticalScroll(scrollState)
                )
            }
        }

        if (showQrCodeBottomSheet) {
            QrCodeBottomSheet(
                urlApp = urlApp,
                onDismiss = { showQrCodeBottomSheet = false }
            )
        }

        if (showCustomLocationDialog) {
            DialogLocation(
                onDismissRequest = {
                    showCustomLocationDialog = false
                },
                viewModel = viewModel,
                onLocationSaved = {
                    showCustomLocationDialog = false
                }
            )
        }

        if (showClearDataDialog) {
            DialogClearData(
                title = stringResource(R.string.dialog_debug_tit),
                onDismissRequest = { showClearDataDialog = false },
                onConfirm = { clearFavorites, clearCache ->
                    scope.launch {
                        val success = viewModel.clearAppData(context, clearFavorites, clearCache)
                        if (success) {
                            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            }
                            if (intent != null) {
                                context.startActivity(intent)
                                Runtime.getRuntime().exit(0)
                            }
                        } else {
                            Toast.makeText(context, R.string.menu_act_error, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun ScreenSettingsContent(
    isOldNamesEnabled: Boolean,
    onToggleOldNames: (Boolean) -> Unit,
    isZoomButtons: Boolean,
    onToggleExtraInfo: (Boolean) -> Unit,
    isMinimalModeEnabled: Boolean,
    onToggleMinimalMode: (Boolean) -> Unit,
    selectedAppLanguage: String,
    onAppLanguageSelected: (String) -> Unit,
    selectedLinkLanguage: String,
    onLinkLanguageSelected: (String) -> Unit,
    selectedThemeOption: String,
    onThemeSelected: (String) -> Unit,
    isDynamicColorEnabled: Boolean,
    onToggleDynamicColor: (Boolean) -> Unit,
    isPureBlackEnabled: Boolean,
    onTogglePureBlack: (Boolean) -> Unit,
    isFineGranted: Boolean,
    isCoarseGranted: Boolean,
    onLocationPermissionChange: (Float) -> Unit,
    isCustomLocationEnabled: Boolean,
    selectedMaxDistance: String,
    onMaxDistanceSelected: (String) -> Unit,
    onToggleCustomLocation: (Boolean) -> Unit,
    onClearDataClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SettingsContentBloc(title = stringResource(R.string.bloc_interface)) {
            SettingsContentSwitch(
                title = stringResource(R.string.switch_ergonomique),
                subtitle = stringResource(R.string.switch_ergonomique_desc),
                checked = isMinimalModeEnabled,
                onCheckedChange = onToggleMinimalMode
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsContentBloc(stringResource(R.string.bloc_langage)) {
            SettingsContentDDM(
                title = stringResource(R.string.ddm_app),
                subtitle = stringResource(R.string.ddm_app_desc),
                selectedOption = selectedAppLanguage,
                options = listOf("Auto", "Français", "Deutsch", "English", "Español"),
                onOptionSelected = onAppLanguageSelected
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsContentDDM(
                title = stringResource(R.string.ddm_link),
                subtitle = stringResource(R.string.ddm_link_desc),
                selectedOption = selectedLinkLanguage,
                options = listOf("Auto", "Français", "English"),
                onOptionSelected = onLinkLanguageSelected
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsContentBloc(title = stringResource(R.string.bloc_apparence)) {
            val systemStr = stringResource(R.string.theme_system)
            val lightStr = stringResource(R.string.theme_light)
            val darkStr = stringResource(R.string.theme_dark)

            val themeMap = mapOf(
                "system" to systemStr,
                "light" to lightStr,
                "dark" to darkStr
            )

            val currentThemeLabel = themeMap[selectedThemeOption] ?: systemStr

            SettingsContentDDM(
                title = stringResource(R.string.ddm_theme),
                subtitle = stringResource(R.string.ddm_theme_desc),
                selectedOption = currentThemeLabel,
                options = listOf(systemStr, lightStr, darkStr),
                onOptionSelected = { selectedLabel ->
                    val matchingKey = themeMap.entries.firstOrNull { it.value == selectedLabel }?.key ?: "system"
                    onThemeSelected(matchingKey)
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsContentSwitch(
                title = stringResource(R.string.switch_noir),
                subtitle = stringResource(R.string.switch_noir_desc),
                checked = isPureBlackEnabled,
                onCheckedChange = onTogglePureBlack
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsContentSwitch(
                title = stringResource(R.string.switch_dynamique),
                subtitle = stringResource(R.string.switch_dynamique_desc),
                checked = isDynamicColorEnabled,
                onCheckedChange = onToggleDynamicColor
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsContentBloc(title = stringResource(R.string.bloc_localisation)) {
            val sliderValue = when {
                !isFineGranted && !isCoarseGranted -> 0f
                isFineGranted -> 2f
                else -> 1f
            }

            val subtitleText = when (sliderValue.toInt()) {
                1 -> stringResource(R.string.sb_position_1)
                2 -> stringResource(R.string.sb_position_2)
                else -> stringResource(R.string.sb_position_0)
            }

            SettingsContentSlider(
                title = stringResource(R.string.sb_position),
                subtitle = if (isCustomLocationEnabled) stringResource(R.string.sb_position_X) else subtitleText,
                value = sliderValue,
                valueRange = 0f..2f,
                steps = 1,
                enabled = !isCustomLocationEnabled,
                onValueChange = { newValue ->
                    if (!isCustomLocationEnabled) {
                        onLocationPermissionChange(newValue)
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsContentSwitch(
                title = stringResource(R.string.switch_manu),
                subtitle = stringResource(R.string.switch_manu_desc),
                checked = isCustomLocationEnabled,
                onCheckedChange = onToggleCustomLocation
            )

            Spacer(modifier = Modifier.height(8.dp))

            val neverStr = stringResource(R.string.ddm_affichage_jms)
            val alwaysStr = stringResource(R.string.ddm_affichage_tjrs)

            val distanceMap = mapOf(
                "never" to neverStr,
                "5km" to "5 km",
                "10km" to "10 km",
                "25km" to "25 km",
                "50km" to "50 km",
                "always" to alwaysStr
            )

            val currentSelectedLabel = distanceMap[selectedMaxDistance] ?: alwaysStr

            SettingsContentDDM(
                title = stringResource(R.string.ddm_affichage),
                subtitle = stringResource(R.string.ddm_affichage_desc),
                selectedOption = currentSelectedLabel,
                options = listOf(neverStr, "5 km", "10 km", "25 km", "50 km", alwaysStr),
                onOptionSelected = { selectedLabel ->
                    val matchingKey = distanceMap.entries.firstOrNull { it.value == selectedLabel }?.key ?: "always"
                    onMaxDistanceSelected(matchingKey)
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsContentBloc(title = stringResource(R.string.bloc_carte)) {
            SettingsContentSwitch(
                title = stringResource(R.string.switch_boutons),
                subtitle = stringResource(R.string.switch_boutons_desc),
                checked = isZoomButtons,
                onCheckedChange = onToggleExtraInfo
            )

            Spacer(modifier = Modifier.height(8.dp))

            SettingsContentSwitch(
                title = stringResource(R.string.switch_noms),
                subtitle = stringResource(R.string.switch_noms_desc),
                checked = isOldNamesEnabled,
                onCheckedChange = onToggleOldNames
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingsContentBloc(title = stringResource(R.string.bloc_debug)) {
            SettingsContentEpur(
                title = stringResource(R.string.btn_reset),
                subtitle = stringResource(R.string.btn_reset_desc),
                onClick = onClearDataClick
            )
        }
    }
}