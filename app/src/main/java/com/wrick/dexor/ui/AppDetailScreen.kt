package com.wrick.dexor.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wrick.dexor.R
import com.wrick.dexor.model.AppInfo
import com.wrick.dexor.model.COMPILE_MODES
import com.wrick.dexor.model.InstallSource
import com.wrick.dexor.ui.theme.DexorCodeFont
import com.wrick.dexor.ui.theme.DexorDimensions
import com.wrick.dexor.ui.util.AppIconImageLoader
import com.wrick.dexor.ui.util.AppIconKey
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailScreen(
    app: AppInfo,
    isCompiling: Boolean,
    isPrivilegeReady: Boolean = true,
    onRequestPermission: () -> Unit = {},
    onBack: () -> Unit,
    onCompile: (String) -> Unit,
    showBackButton: Boolean = true
) {
    // Intercept back navigation so back gesture always takes the user back to the list
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedModeId by remember { mutableStateOf("space") }
    var showFilterDialog by remember { mutableStateOf(false) }

    // Centered popup dialog with clean contained layout and fixed Cancel button padding
    if (showFilterDialog) {
        Dialog(
            onDismissRequest = { showFilterDialog = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF131720),
                tonalElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Text(
                        stringResource(R.string.filter_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.filter_dialog_subtitle, app.name),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF90A4AE)
                    )
                    Spacer(Modifier.height(16.dp))

                    COMPILE_MODES.forEach { mode ->
                        val isSelected = selectedModeId == mode.id
                        Surface(
                            onClick = {
                                selectedModeId = mode.id
                                showFilterDialog = false
                            },
                            color = if (isSelected) Color(0xFF1E293B) else Color.Transparent,
                            shape = RoundedCornerShape(DexorDimensions.cornerMedium),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        selectedModeId = mode.id
                                        showFilterDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF90CAF9))
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            mode.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            stringResource(R.string.estimated_seconds, mode.estimatedSecondsPerApp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF78909C)
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        stringResource(mode.descriptionRes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF90A4AE)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Cancel button fully aligned and inside dialog bounds
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { showFilterDialog = false },
                            shape = RoundedCornerShape(DexorDimensions.cornerSmall)
                        ) {
                            Text(
                                stringResource(R.string.action_cancel),
                                color = Color(0xFF90CAF9),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = app.name,
                            maxLines = 1,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = app.packageName,
                            maxLines = 1,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = DexorCodeFont),
                            color = Color(0xFF90A4AE)
                        )
                    }
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(DexorDimensions.minTouchTarget)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F1115),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                color = Color(0xFF131720),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(DexorDimensions.spaceDefault),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Only bottom-left compiler filter option kept
                    Surface(
                        onClick = { showFilterDialog = true },
                        color = Color(0xFF1A2130),
                        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
                        modifier = Modifier.defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    stringResource(R.string.label_selected_filter),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF90A4AE)
                                )
                                Text(
                                    selectedModeId,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF90CAF9)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = stringResource(R.string.cd_change_filter),
                                tint = Color(0xFF90CAF9)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!isPrivilegeReady) {
                                onRequestPermission()
                            } else {
                                onCompile(selectedModeId)
                            }
                        },
                        enabled = !isCompiling,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPrivilegeReady) Color(0xFF2196F3) else Color(0xFFE65100)
                        ),
                        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
                        modifier = Modifier.defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                    ) {
                        if (isCompiling) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(DexorDimensions.iconSizeSmall),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(DexorDimensions.spaceSmall))
                            Text(stringResource(R.string.compiling))
                        } else if (!isPrivilegeReady) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(DexorDimensions.iconSizeSmall)
                            )
                            Spacer(Modifier.width(DexorDimensions.spaceExtraSmall))
                            Text(stringResource(R.string.action_grant_access))
                        } else {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(DexorDimensions.iconSizeSmall)
                            )
                            Spacer(Modifier.width(DexorDimensions.spaceExtraSmall))
                            Text(stringResource(R.string.action_apply_mode))
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFF090A0C)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(DexorDimensions.spaceDefault),
            verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceDefault)
        ) {
            // Header Info Card
            Surface(
                color = Color(0xFF131720),
                shape = RoundedCornerShape(DexorDimensions.cornerLarge),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(DexorDimensions.spaceDefault)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                            color = Color(0xFF1E2433),
                            modifier = Modifier.size(DexorDimensions.appIconSizeDetail)
                        ) {
                            AsyncImage(
                                model = remember(app.packageName) { AppIconKey(app.packageName) },
                                contentDescription = null,
                                imageLoader = AppIconImageLoader.get(context),
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(Modifier.width(DexorDimensions.spaceDefault))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                app.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Spacer(Modifier.height(DexorDimensions.spaceExtraSmall))
                            Text(
                                app.packageName,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = DexorCodeFont),
                                color = Color(0xFF90A4AE)
                            )
                        }

                        if (app.source == InstallSource.GOOGLE_PLAY) {
                            Surface(
                                color = Color(0xFF1B2838),
                                shape = RoundedCornerShape(DexorDimensions.cornerSmall)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_google_play),
                                        contentDescription = stringResource(R.string.source_google_play),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.source_google_play),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFECEFF1)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = when (app.source) {
                                    InstallSource.SYSTEM -> Color(0xFF37474F)
                                    else -> Color(0xFF0D47A1)
                                },
                                shape = RoundedCornerShape(DexorDimensions.cornerSmall)
                            ) {
                                Text(
                                    text = if (app.source == InstallSource.SYSTEM) {
                                        stringResource(R.string.source_system)
                                    } else {
                                        stringResource(R.string.source_user)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(DexorDimensions.spaceMedium))
                    Divider(color = Color(0xFF1E2430))
                    Spacer(Modifier.height(DexorDimensions.spaceMedium))

                    // Live Metrics Badges: DEX Filter & Trigger Reason
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DexorDimensions.spaceMedium)
                    ) {
                        MetricCard(
                            label = stringResource(R.string.label_dex_filter),
                            value = app.dexStatus,
                            color = when (app.dexStatus.lowercase()) {
                                "speed", "speed-profile" -> Color(0xFF2E7D32)
                                "everything" -> Color(0xFF1565C0)
                                "space" -> Color(0xFFF57F17)
                                "verify" -> Color(0xFFE65100)
                                "run-from-apk", "interpret-only" -> Color(0xFFC62828)
                                else -> Color(0xFF455A64)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            label = stringResource(R.string.label_trigger_reason),
                            value = app.dexReason,
                            color = Color(0xFF263238),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Technical Specs Card
            Surface(
                color = Color(0xFF131720),
                shape = RoundedCornerShape(DexorDimensions.cornerLarge),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(DexorDimensions.spaceDefault),
                    verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceMedium)
                ) {
                    Text(
                        stringResource(R.string.package_info_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF90CAF9)
                    )

                    SpecRow(stringResource(R.string.label_version), "${app.versionName} (${app.versionCode})")
                    SpecRow(
                        stringResource(R.string.label_target_min_sdk),
                        stringResource(R.string.sdk_value, app.targetSdk, app.minSdk ?: "N/A")
                    )
                    SpecRow(stringResource(R.string.label_last_updated), formatDetailTime(app.lastUpdateTime))
                    SpecRow(
                        stringResource(R.string.label_apk_source),
                        app.codePath ?: stringResource(R.string.value_unknown),
                        isMonospace = true
                    )
                    SpecRow(
                        stringResource(R.string.label_data_dir),
                        app.dataDir ?: stringResource(R.string.value_unknown),
                        isMonospace = true
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MetricCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = color,
        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = DexorDimensions.spaceMedium,
                vertical = DexorDimensions.spaceMedium
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCFD8DC),
                maxLines = 1
            )
            Spacer(Modifier.height(DexorDimensions.spaceExtraSmall))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.basicMarquee()
            )
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String, isMonospace: Boolean = false) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF78909C)
        )
        Text(
            text = value,
            style = if (isMonospace) MaterialTheme.typography.bodySmall.copy(fontFamily = DexorCodeFont)
                    else MaterialTheme.typography.bodyMedium,
            color = Color(0xFFECEFF1)
        )
    }
}

private val detailDateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

private fun formatDetailTime(ts: Long): String {
    return synchronized(detailDateFormat) {
        detailDateFormat.format(Date(ts))
    }
}

