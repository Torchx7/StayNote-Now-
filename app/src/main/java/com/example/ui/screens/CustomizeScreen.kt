package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppearanceSettings
import com.example.model.CategoryItem
import com.example.model.ThemePreset
import com.example.model.ThemePresets
import com.example.model.UiState
import com.example.ui.components.AppUpdatesCard
import com.example.ui.components.ColorWheelDialog
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.LocalStarNotePalette
import com.example.ui.theme.isDark
import com.example.ui.theme.toComposeColor
import com.example.update.ApkDownloadState
import com.example.update.AppUpdateStatus
import com.example.update.GitHubReleaseInfo

private enum class ThemeColorSlot(val title: String) {
    PRIMARY("Primary Accent Color"),
    BACKGROUND("Background Color"),
    SURFACE("Card Surface Color"),
    TEXT("Theme Text Color")
}

@Composable
fun CustomizeScreen(
    userEmail: String,
    userName: String,
    appearance: AppearanceSettings,
    categoriesState: UiState<List<CategoryItem>>,
    onApplyPreset: (ThemePreset) -> Unit,
    onUpdateAppearance: (AppearanceSettings) -> Unit,
    onSaveCategory: (CategoryItem) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSignOut: () -> Unit,
    configuredRepoSlug: String = "",
    autoUpdateCheckEnabled: Boolean = true,
    updateStatus: AppUpdateStatus = AppUpdateStatus.Idle,
    downloadState: ApkDownloadState = ApkDownloadState.Idle,
    onSaveRepoSlug: (String) -> Unit = {},
    onToggleAutoUpdateCheck: (Boolean) -> Unit = {},
    onCheckForUpdates: (String) -> Unit = {},
    onDownloadUpdate: (GitHubReleaseInfo) -> Unit = {},
    onInstallReadyApk: (String) -> Unit = {},
    onOpenInstallPermission: () -> Unit = {},
    onOpenReleaseInBrowser: (GitHubReleaseInfo?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalStarNotePalette.current
    val categories = (categoriesState as? UiState.Success)?.data ?: emptyList()

    var activeSlot by remember { mutableStateOf<ThemeColorSlot?>(null) }
    var editingCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Studio Customizer",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Themes, Stray Kids wallpaper, color wheel, fonts & categories",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
            )
        }

        // --- 1. THEME PRESETS ---
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Theme Gallery",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.text,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemePresets.All.forEach { preset ->
                            val selected = appearance.themeId == preset.id
                            val pPrimary = preset.primaryColorArgb.toComposeColor()
                            val pBg = preset.backgroundColorArgb.toComposeColor()
                            val pSurf = preset.surfaceColorArgb.toComposeColor()

                            Box(
                                modifier = Modifier
                                    .width(146.dp)
                                    .height(176.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) palette.primary else palette.text.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable { onApplyPreset(preset) }
                                    .testTag("theme_preset_${preset.id}")
                            ) {
                                if (preset.useStrayKidsWallpaper) {
                                    Image(
                                        painter = painterResource(id = R.drawable.bg_theme_stray_kids),
                                        contentDescription = stringResource(R.string.stray_kids_wallpaper_desc),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color(0xFF0F172A).copy(alpha = 0.85f))
                                                )
                                            )
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(pBg)
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(Modifier.size(12.dp).clip(CircleShape).background(pPrimary))
                                            Box(Modifier.size(12.dp).clip(CircleShape).background(pSurf))
                                        }
                                        if (selected) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = "Active theme",
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Column {
                                        val labelColor = if (preset.useStrayKidsWallpaper || pBg.isDark()) Color.White else Color(0xFF0F172A)
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = labelColor,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = labelColor.copy(alpha = 0.78f),
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 2. COLOR WHEEL THEME CUSTOMIZER ---
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Theme Customizer (Color Wheel)",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.text,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorSlotTile(
                            label = "Accent",
                            colorArgb = appearance.primaryColorArgb,
                            onClick = { activeSlot = ThemeColorSlot.PRIMARY },
                            modifier = Modifier.weight(1f)
                        )
                        ColorSlotTile(
                            label = "Background",
                            colorArgb = appearance.backgroundColorArgb,
                            onClick = { activeSlot = ThemeColorSlot.BACKGROUND },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorSlotTile(
                            label = "Cards",
                            colorArgb = appearance.surfaceColorArgb,
                            onClick = { activeSlot = ThemeColorSlot.SURFACE },
                            modifier = Modifier.weight(1f)
                        )
                        ColorSlotTile(
                            label = "Text",
                            colorArgb = appearance.textColorArgb,
                            onClick = { activeSlot = ThemeColorSlot.TEXT },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Stray Kids Photo Background",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Use the Stray Kids chat photo behind your notebook",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.text.copy(alpha = 0.68f)
                            )
                        }
                        Switch(
                            checked = appearance.useStrayKidsWallpaper,
                            onCheckedChange = { checked ->
                                onUpdateAppearance(
                                    appearance.copy(
                                        themeId = if (checked && appearance.themeId != "custom") "stray_kids" else "custom",
                                        useStrayKidsWallpaper = checked
                                    )
                                )
                            }
                        )
                    }

                    if (appearance.useStrayKidsWallpaper) {
                        Text(
                            text = "Wallpaper Dimming (${(appearance.wallpaperOverlayAlpha * 100).toInt()}%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.text
                        )
                        Slider(
                            value = appearance.wallpaperOverlayAlpha.toFloat(),
                            onValueChange = {
                                onUpdateAppearance(appearance.copy(wallpaperOverlayAlpha = it.toDouble()))
                            },
                            valueRange = 0.05f..0.75f
                        )
                    }

                    Text(
                        text = "Card Opacity (${(appearance.cardOpacity * 100).toInt()}%)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.text
                    )
                    Slider(
                        value = appearance.cardOpacity.toFloat(),
                        onValueChange = {
                            onUpdateAppearance(appearance.copy(cardOpacity = it.toDouble()))
                        },
                        valueRange = 0.55f..1.0f
                    )
                }
            }
        }

        // --- 3. APP FONT SELECTOR ---
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "App & Default Note Font",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.text,
                        fontWeight = FontWeight.Bold
                    )

                    AppFontOption.entries.forEach { option ->
                        val selected = appearance.fontKey == option.key
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) palette.primary.copy(alpha = 0.16f) else palette.text.copy(alpha = 0.05f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (selected) 1.5.dp else 0.dp,
                                    color = if (selected) palette.primary else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onUpdateAppearance(appearance.copy(fontKey = option.key))
                                }
                                .testTag("app_font_${option.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = option.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = option.fontFamily),
                                        color = palette.text,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = option.tagline,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = option.fontFamily),
                                        color = palette.text.copy(alpha = 0.68f)
                                    )
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected font", tint = palette.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 4. CATEGORIES & CATEGORY COLORS ---
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Note Categories & Colors",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.text,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = { showNewCategoryDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add")
                        }
                    }

                    categories.forEach { cat ->
                        val catColor = cat.colorArgb.toComposeColor()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = catColor.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { editingCategory = cat }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(catColor)
                                        .border(1.5.dp, Color.White, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.text,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { editingCategory = cat }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Palette, contentDescription = "Change category color", tint = catColor)
                                }
                                IconButton(onClick = { onDeleteCategory(cat.id) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete category", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 5. APP UPDATES (GITHUB RELEASES) ---
        item {
            AppUpdatesCard(
                configuredRepoSlug = configuredRepoSlug,
                autoCheckEnabled = autoUpdateCheckEnabled,
                updateStatus = updateStatus,
                downloadState = downloadState,
                onSaveRepoInput = onSaveRepoSlug,
                onToggleAutoCheck = onToggleAutoUpdateCheck,
                onCheckNow = onCheckForUpdates,
                onDownloadUpdate = onDownloadUpdate,
                onInstallReadyApk = onInstallReadyApk,
                onOpenInstallPermission = onOpenInstallPermission,
                onOpenReleaseInBrowser = onOpenReleaseInBrowser
            )
        }

        // --- 6. ACCOUNT & SIGN OUT ---
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Cloud Sync Account",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.text,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$userName ($userEmail)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.text.copy(alpha = 0.8f)
                    )
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }

    activeSlot?.let { slot ->
        val initial = when (slot) {
            ThemeColorSlot.PRIMARY -> appearance.primaryColorArgb
            ThemeColorSlot.BACKGROUND -> appearance.backgroundColorArgb
            ThemeColorSlot.SURFACE -> appearance.surfaceColorArgb
            ThemeColorSlot.TEXT -> appearance.textColorArgb
        }
        ColorWheelDialog(
            title = slot.title,
            initialColorArgb = initial,
            onDismiss = { activeSlot = null },
            onColorSelected = { colorArgb ->
                val updated = when (slot) {
                    ThemeColorSlot.PRIMARY -> appearance.copy(themeId = "custom", primaryColorArgb = colorArgb)
                    ThemeColorSlot.BACKGROUND -> appearance.copy(themeId = "custom", backgroundColorArgb = colorArgb)
                    ThemeColorSlot.SURFACE -> appearance.copy(themeId = "custom", surfaceColorArgb = colorArgb)
                    ThemeColorSlot.TEXT -> appearance.copy(themeId = "custom", textColorArgb = colorArgb)
                }
                onUpdateAppearance(updated)
            }
        )
    }

    editingCategory?.let { cat ->
        CategoryEditorDialog(
            initialName = cat.name,
            initialColorArgb = cat.colorArgb,
            title = "Edit Category",
            onDismiss = { editingCategory = null },
            onSave = { name, colorArgb ->
                onSaveCategory(cat.copy(name = name, colorArgb = colorArgb))
                editingCategory = null
            }
        )
    }

    if (showNewCategoryDialog) {
        CategoryEditorDialog(
            initialName = "",
            initialColorArgb = palette.primary.toArgbLong(),
            title = "New Category",
            onDismiss = { showNewCategoryDialog = false },
            onSave = { name, colorArgb ->
                onSaveCategory(CategoryItem(name = name, colorArgb = colorArgb))
                showNewCategoryDialog = false
            }
        )
    }
}

@Composable
private fun ColorSlotTile(
    label: String,
    colorArgb: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStarNotePalette.current
    val color = colorArgb.toComposeColor()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.text.copy(alpha = 0.05f),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.5.dp, palette.text.copy(alpha = 0.3f), CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = palette.text,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CategoryEditorDialog(
    initialName: String,
    initialColorArgb: Long,
    title: String,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var colorArgb by remember(initialColorArgb) { mutableLongStateOf(initialColorArgb) }
    var showWheel by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showWheel = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colorArgb.toComposeColor())
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pick Category Color on Wheel")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val clean = name.trim()
                if (clean.isNotEmpty()) {
                    onSave(clean, colorArgb)
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showWheel) {
        ColorWheelDialog(
            title = "Category Color",
            initialColorArgb = colorArgb,
            onDismiss = { showWheel = false },
            onColorSelected = { colorArgb = it }
        )
    }
}

private fun Color.toArgbLong(): Long {
    val a = (alpha * 255f).toInt().coerceIn(0, 255)
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return (((a shl 24) or (r shl 16) or (g shl 8) or b).toLong()) and 0xFFFFFFFFL
}
