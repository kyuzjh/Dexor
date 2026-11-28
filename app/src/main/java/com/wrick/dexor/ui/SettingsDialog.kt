package com.wrick.dexor.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.wrick.dexor.R
import com.wrick.dexor.model.PrivilegeMethod
import com.wrick.dexor.model.PrivilegeState
import com.wrick.dexor.ui.theme.DexorDimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    privilegeMethod: PrivilegeMethod,
    privilegeState: PrivilegeState,
    onRequestPermission: () -> Unit,
    onRefreshPrivilege: () -> Unit,
    onSelectMethod: (PrivilegeMethod) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_about),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(DexorDimensions.minTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F1115),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF090A0C)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DexorDimensions.spaceDefault, vertical = DexorDimensions.spaceDefault),
            verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceLarge)
        ) {
            // HERO APP BRAND CARD
            HeroAppCard(context = context)

            // SECTION 1: Privilege & Service
            SettingsSection(title = stringResource(R.string.section_privileges)) {
                Column(verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceSmall)) {
                    PrivilegeMethodSelector(
                        selected = privilegeMethod,
                        onSelect = onSelectMethod
                    )
                    PrivilegeStatusCard(
                        method = privilegeMethod,
                        state = privilegeState,
                        onRequestPermission = onRequestPermission,
                        onRefreshPrivilege = onRefreshPrivilege
                    )
                }
            }

            // SECTION 2: Privacy & System Integrity
            SettingsSection(title = stringResource(R.string.section_privacy)) {
                PrivacySafetyCard()
            }

            // SECTION 3: Open Source & Credits
            SettingsSection(title = stringResource(R.string.section_about)) {
                CreditsLegalCard(
                    onOpenProfile = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/DeveshTone"))
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    },
                    onOpenRepo = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/DeveshTone/Dexor"))
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    },
                    onOpenReleases = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/DeveshTone/Dexor/releases"))
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    }
                )
            }

            Spacer(Modifier.height(DexorDimensions.spaceLarge))
        }
    }
}

// Alias for backwards compatibility
@Composable
fun SettingsDialog(
    privilegeMethod: PrivilegeMethod,
    privilegeState: PrivilegeState,
    onRequestPermission: () -> Unit,
    onRefreshPrivilege: () -> Unit,
    onSelectMethod: (PrivilegeMethod) -> Unit,
    onDismiss: () -> Unit
) {
    SettingsScreen(
        privilegeMethod = privilegeMethod,
        privilegeState = privilegeState,
        onRequestPermission = onRequestPermission,
        onRefreshPrivilege = onRefreshPrivilege,
        onSelectMethod = onSelectMethod,
        onBack = onDismiss
    )
}

@Composable
private fun HeroAppCard(context: android.content.Context) {
    val appIconBitmap = remember(context) {
        try {
            val drawable = context.packageManager.getApplicationIcon(context.packageName)
            drawable.toBitmap(width = 128, height = 128).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    Surface(
        shape = RoundedCornerShape(DexorDimensions.cornerLarge),
        color = Color(0xFF131720),
        border = BorderStroke(1.dp, Color(0xFF1E2636)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DexorDimensions.spaceDefault),
            verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceMedium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(DexorDimensions.cornerMedium),
                    color = Color(0xFF090A0C),
                    border = BorderStroke(1.dp, Color(0xFF1E2636)),
                    modifier = Modifier.size(DexorDimensions.appIconSizeDetail)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (appIconBitmap != null) {
                            Image(
                                bitmap = appIconBitmap,
                                contentDescription = "Dexor Icon",
                                modifier = Modifier.size(44.dp)
                            )
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF1976D2).copy(alpha = 0.25f),
                                modifier = Modifier.size(36.dp)
                            ) {}
                        }
                    }
                }

                Spacer(Modifier.width(DexorDimensions.spaceDefault))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Dexor",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                            color = Color(0xFF1B5E20).copy(alpha = 0.35f),
                            border = BorderStroke(0.8.dp, Color(0xFF4CAF50).copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "v1.1",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF81C784),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF90A4AE)
                    )
                }
            }

            // Clean, essential badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(label = stringResource(R.string.badge_offline), accent = Color(0xFF81C784))
                StatusPill(label = stringResource(R.string.badge_open_source), accent = Color(0xFF90CAF9))
            }
        }
    }
}

@Composable
private fun StatusPill(label: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(DexorDimensions.cornerSmall),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun PrivilegeMethodSelector(
    selected: PrivilegeMethod,
    onSelect: (PrivilegeMethod) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
        color = Color(0xFF131720),
        border = BorderStroke(1.dp, Color(0xFF1E2636)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DexorDimensions.spaceDefault),
            verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceSmall)
        ) {
            Text(
                text = stringResource(R.string.privilege_method_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.privilege_method_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF90A4AE)
            )

            Spacer(Modifier.height(2.dp))

            PrivilegeMethodRow(
                title = stringResource(R.string.method_shizuku),
                description = stringResource(R.string.method_shizuku_desc),
                selected = selected == PrivilegeMethod.SHIZUKU,
                onClick = { onSelect(PrivilegeMethod.SHIZUKU) }
            )

            PrivilegeMethodRow(
                title = stringResource(R.string.method_root),
                description = stringResource(R.string.method_root_desc),
                selected = selected == PrivilegeMethod.ROOT,
                onClick = { onSelect(PrivilegeMethod.ROOT) }
            )
        }
    }
}

@Composable
private fun PrivilegeMethodRow(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = if (selected) Color(0xFF90CAF9) else Color(0xFF78909C)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DexorDimensions.cornerSmall),
        color = if (selected) Color(0xFF1E293B) else Color(0xFF0F141C),
        border = BorderStroke(
            1.dp,
            if (selected) Color(0xFF2196F3) else Color(0xFF1E2636)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF90CAF9))
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) Color.White else Color(0xFFECEFF1)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF90A4AE)
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PrivilegeStatusCard(
    method: PrivilegeMethod,
    state: PrivilegeState,
    onRequestPermission: () -> Unit,
    onRefreshPrivilege: () -> Unit
) {
    val context = LocalContext.current
    val serviceName = when (method) {
        PrivilegeMethod.SHIZUKU -> stringResource(R.string.service_shizuku)
        PrivilegeMethod.ROOT -> stringResource(R.string.service_root)
    }
    val (statusColor, statusTitle, statusDesc) = when (state) {
        PrivilegeState.READY -> Triple(
            Color(0xFF4CAF50),
            stringResource(R.string.status_ready),
            when (method) {
                PrivilegeMethod.SHIZUKU -> stringResource(R.string.desc_shizuku_ready)
                PrivilegeMethod.ROOT -> stringResource(R.string.desc_root_ready)
            }
        )
        PrivilegeState.NO_PERMISSION -> Triple(
            Color(0xFFFFA726),
            stringResource(R.string.status_permission_required),
            when (method) {
                PrivilegeMethod.SHIZUKU -> stringResource(R.string.desc_shizuku_no_permission)
                PrivilegeMethod.ROOT -> stringResource(R.string.desc_root_no_permission)
            }
        )
        PrivilegeState.NOT_AVAILABLE -> Triple(
            Color(0xFFEF5350),
            when (method) {
                PrivilegeMethod.SHIZUKU -> stringResource(R.string.status_service_inactive)
                PrivilegeMethod.ROOT -> stringResource(R.string.status_root_unavailable)
            },
            when (method) {
                PrivilegeMethod.SHIZUKU -> stringResource(R.string.desc_shizuku_inactive)
                PrivilegeMethod.ROOT -> stringResource(R.string.desc_root_unavailable)
            }
        )
    }

    Surface(
        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
        color = Color(0xFF131720),
        border = BorderStroke(1.dp, Color(0xFF1E2636)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DexorDimensions.spaceDefault),
            verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceMedium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(Modifier.width(DexorDimensions.spaceSmall))
                    Text(
                        text = serviceName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Surface(
                    shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                    color = statusColor.copy(alpha = 0.15f),
                    border = BorderStroke(0.8.dp, statusColor.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = statusTitle,
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = statusDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF90A4AE),
                lineHeight = 20.sp
            )

            when (state) {
                PrivilegeState.NO_PERMISSION -> {
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                    ) {
                        Text(
                            text = when (method) {
                                PrivilegeMethod.SHIZUKU -> stringResource(R.string.action_grant_shizuku)
                                PrivilegeMethod.ROOT -> stringResource(R.string.action_grant_root)
                            },
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    if (method == PrivilegeMethod.SHIZUKU) {
                        Text(
                            text = stringResource(R.string.shizuku_help_link),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF90CAF9),
                            modifier = Modifier
                                .clickable {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/guide/setup/"))
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    try { context.startActivity(intent) } catch (_: Exception) {}
                                }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
                PrivilegeState.NOT_AVAILABLE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DexorDimensions.spaceSmall)
                    ) {
                        if (method == PrivilegeMethod.SHIZUKU) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/guide/setup/"))
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    try { context.startActivity(intent) } catch (_: Exception) {}
                                },
                                shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                                border = BorderStroke(1.dp, Color(0xFF1E2636)),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = DexorDimensions.minTouchTarget),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF90CAF9))
                            ) {
                                Text(stringResource(R.string.action_setup_guide), style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Button(
                            onClick = onRefreshPrivilege,
                            shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = DexorDimensions.minTouchTarget)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_recheck), style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
                PrivilegeState.READY -> {
                    // Nothing to do: privileges are working.
                }
            }
        }
    }
}

@Composable
private fun PrivacySafetyCard() {
    Surface(
        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
        color = Color(0xFF131720),
        border = BorderStroke(1.dp, Color(0xFF1E2636)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DexorDimensions.spaceDefault),
            verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceMedium)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF81C784),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.privacy_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Text(
                text = stringResource(R.string.privacy_body),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF90A4AE),
                lineHeight = 20.sp
            )

            Divider(color = Color(0xFF1A2130), thickness = 0.8.dp)

            Text(
                text = stringResource(R.string.privacy_safety_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            Text(
                text = stringResource(R.string.privacy_safety_body),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF90A4AE),
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun CreditsLegalCard(
    onOpenProfile: () -> Unit,
    onOpenRepo: () -> Unit,
    onOpenReleases: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(DexorDimensions.cornerMedium),
        color = Color(0xFF131720),
        border = BorderStroke(1.dp, Color(0xFF1E2636)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DexorDimensions.spaceDefault),
            verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceMedium)
        ) {
            // Developer with GitHub profile link
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenProfile() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_developer),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF90A4AE)
                )
                Text(
                    text = "DeveshTone (@DeveshTone)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF90CAF9)
                )
            }

            Divider(color = Color(0xFF1A2130), thickness = 0.8.dp)

            MinimalInfoRow(label = stringResource(R.string.label_license), value = stringResource(R.string.license_mit))
            Divider(color = Color(0xFF1A2130), thickness = 0.8.dp)

            Text(
                text = stringResource(R.string.label_third_party),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            MinimalInfoRow(label = stringResource(R.string.label_shizuku_api), value = stringResource(R.string.lib_apache_rikka))
            MinimalInfoRow(label = stringResource(R.string.label_compose), value = stringResource(R.string.lib_apache_google))
            MinimalInfoRow(label = stringResource(R.string.label_room), value = stringResource(R.string.lib_apache_google))
            MinimalInfoRow(label = stringResource(R.string.label_coil), value = stringResource(R.string.lib_apache_coil))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DexorDimensions.spaceSmall)
            ) {
                OutlinedButton(
                    onClick = onOpenRepo,
                    shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                    border = BorderStroke(1.dp, Color(0xFF1E2636)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DexorDimensions.minTouchTarget),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF90CAF9))
                ) {
                    Text(stringResource(R.string.action_github_repo), style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = onOpenReleases,
                    shape = RoundedCornerShape(DexorDimensions.cornerSmall),
                    border = BorderStroke(1.dp, Color(0xFF1E2636)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = DexorDimensions.minTouchTarget),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF90CAF9))
                ) {
                    Text(stringResource(R.string.action_releases), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DexorDimensions.spaceSmall)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF90CAF9),
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
        content()
    }
}

@Composable
private fun MinimalInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF90A4AE),
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFECEFF1),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}