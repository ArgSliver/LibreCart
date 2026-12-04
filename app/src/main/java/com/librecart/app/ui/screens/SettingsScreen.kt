package com.librecart.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.librecart.app.BuildConfig
import com.librecart.app.R
import com.librecart.app.data.prefs.AppThemeId
import com.librecart.app.data.prefs.CategoryDisplayPreference
import com.librecart.app.data.prefs.UserPreferences
import com.librecart.app.ui.components.ColorSwatchPicker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onBack: () -> Unit,
    onSelectTheme: (AppThemeId) -> Unit,
    onSelectCustomAccent: (Long?) -> Unit,
    onCategoryDisplayPrefChange: (CategoryDisplayPreference) -> Unit,
    onKeepScreenAwakeChange: (Boolean) -> Unit,
    onCompactCardsChange: (Boolean) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val currentIsDark = prefs.themeId.isDark ?: systemDark

    var pendingThemeSwitch by remember { mutableStateOf<AppThemeId?>(null) }
    var showAccentDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportBackup(uri)
    }

    val themeGroups = remember { AppThemeId.entries.groupBy { it.group } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Customization") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Themes Section
            item(key = "themes_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Themes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        themeGroups.forEach { (groupName, groupThemes) ->
                            Text(
                                text = groupName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                groupThemes.forEach { theme ->
                                    val selected = prefs.themeId == theme
                                    val targetDark = theme.isDark ?: systemDark
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (theme == prefs.themeId) return@FilterChip
                                            if (targetDark != currentIsDark) {
                                                pendingThemeSwitch = theme
                                            } else {
                                                onSelectTheme(theme)
                                            }
                                        },
                                        label = { Text(theme.displayName) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (selected) Icons.Rounded.Check
                                                else if (targetDark) Icons.Rounded.DarkMode
                                                else Icons.Rounded.LightMode,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        // Custom Accent Color Wheel row
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            onClick = { showAccentDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            prefs.customAccentArgb?.let { Color(it.toInt()) }
                                                ?: MaterialTheme.colorScheme.primary
                                        )
                                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Custom Accent Color Wheel", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = if (prefs.customAccentArgb != null) "Custom accent active" else "Using theme default accent",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Rounded.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            // Display & Categories Preferences
            item(key = "display_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Display & Battery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        Text(
                            text = "Category Visual Style",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CategoryDisplayPreference.entries.forEach { prefOption ->
                                FilterChip(
                                    selected = prefs.categoryDisplayPreference == prefOption,
                                    onClick = { onCategoryDisplayPrefChange(prefOption) },
                                    label = { Text(prefOption.label) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCompactCardsChange(!prefs.compactCards) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Compact Item Cards", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Fit more grocery items on screen at once",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.compactCards,
                                onCheckedChange = onCompactCardsChange
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onKeepScreenAwakeChange(!prefs.keepScreenAwakeInRun) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Keep Screen Awake in Grocery Run", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Off by default for maximum battery life",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.keepScreenAwakeInRun,
                                onCheckedChange = onKeepScreenAwakeChange
                            )
                        }
                    }
                }
            }

            // Offline Backup & Restore
            item(key = "backup_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Offline Backup & Restore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Export all your lists, categories, custom stores, saved items, photos, and active Grocery Run to a local JSON file.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                    exportLauncher.launch("librecart-backup-$stamp.json")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export")
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore")
                            }
                        }
                    }
                }
            }

            // About, Offline Guarantee & Credits / Attribution Card
            item(key = "about_card") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_librecart_logo),
                                contentDescription = "LibreCart logo",
                                modifier = Modifier.size(44.dp)
                            )
                            Column {
                                Text(
                                    text = "LibreCart v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "FOSS (GPL-3.0) • 100% Offline",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.BatteryChargingFull,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Zero internet permission • Zero background services • Zero trackers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Credits & Icon Attribution",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "App logo: Groceries icon from Flaticon (www.flaticon.com), used under the Flaticon Free License (commercial & personal use, digital/printed media, perpetual & worldwide, modifications permitted with attribution).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // Light/Dark switch confirmation dialog
    val switchingTheme = pendingThemeSwitch
    if (switchingTheme != null) {
        val toDark = switchingTheme.isDark ?: systemDark
        AlertDialog(
            onDismissRequest = { pendingThemeSwitch = null },
            icon = {
                Icon(
                    imageVector = if (toDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    contentDescription = null
                )
            },
            title = { Text(if (toDark) "Switch to Dark Theme?" else "Switch to Light Theme?") },
            text = {
                Text("Apply \"${switchingTheme.displayName}\"? You can switch back anytime from Settings.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectTheme(switchingTheme)
                        pendingThemeSwitch = null
                    }
                ) {
                    Text("Switch")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingThemeSwitch = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Custom Accent Color Wheel Dialog
    if (showAccentDialog) {
        val defaultPrimaryArgb = MaterialTheme.colorScheme.primary.toArgb().toLong() and 0xFFFFFFFFL
        var pickedArgb by remember { mutableLongStateOf(prefs.customAccentArgb ?: defaultPrimaryArgb) }
        AlertDialog(
            onDismissRequest = { showAccentDialog = false },
            title = { Text("Custom Accent Color") },
            text = {
                ColorSwatchPicker(
                    selectedColorArgb = pickedArgb,
                    onColorSelected = { pickedArgb = it },
                    showColorWheel = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectCustomAccent(pickedArgb)
                        showAccentDialog = false
                    }
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                Row {
                    if (prefs.customAccentArgb != null) {
                        TextButton(
                            onClick = {
                                onSelectCustomAccent(null)
                                showAccentDialog = false
                            }
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                    TextButton(onClick = { showAccentDialog = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }
}
