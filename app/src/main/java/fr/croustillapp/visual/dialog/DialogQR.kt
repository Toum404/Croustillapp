package fr.croustillapp.visual.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.croustillapp.R
import fr.croustillapp.ui.theme.AppDimens
import fr.croustillapp.ui.theme.Jersey10Family
import fr.croustillapp.visual.components.copyToClipboard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrCodeBottomSheet(
    urlApp: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                fontFamily = Jersey10Family,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Scannez le QR code pour télécharger la dernière version de l'application !",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.size(250.dp),
                shape = RoundedCornerShape(AppDimens.cornerSmall),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_app_qr),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(AppDimens.spacerMedium)
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppDimens.spacerBig))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(AppDimens.spacerMedium)
            ) {
                Button(
                    onClick = {
                        copyToClipboard(scope, clipboard, context, urlApp)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(AppDimens.cornerSmall)
                ) {
                    Text(stringResource(R.string.dialog_btn_copy))
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(AppDimens.cornerSmall)
                ) {
                    Text(stringResource(R.string.bs_btn_1))
                }
            }
        }
    }
}