package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.LocalStarNotePalette
import com.example.ui.theme.isDark
import com.example.update.ApkDownloadState
import com.example.update.AppUpdateChecker
import com.example.update.AppUpdateStatus
import com.example.update.GitHubReleaseInfo

@Composable
fun UpdateAvailableBanner(
    status: AppUpdateStatus,
    downloadState: ApkDownloadState,
    dismissedTag: String,
    onDownloadUpdate: (GitHubReleaseInfo) -> Unit,
    onInstallReadyApk: (String) -> Unit,
    onOpenInstallPermission: () -> Unit,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStarNotePalette.current
    val available = status as? AppUpdateStatus.UpdateAvailable
    val visible = available != null && available.release.tagName != dismissedTag

    AnimatedVisibility(visible = visible, modifier = modifier) {
        if (available != null) {
            val release = available.release
            val sizeText = AppUpdateChecker.formatApkSize(release.apkSizeBytes)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.primary.copy(alpha = 0.16f),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_update_banner")
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = "Update available",
                            tint = palette.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (downloadState) {
                                    is ApkDownloadState.Downloading -> {
                                        val pct = downloadState.progress?.let { "${(it * 100).toInt()}%" } ?: "..."
                                        "Downloading v${downloadState.versionLabel} ($pct)"
                                    }
                                    is ApkDownloadState.NeedsInstallPermission ->
                                        "Allow StayNote to install updates"
                                    is ApkDownloadState.ReadyToInstall ->
                                        "StayNote v${downloadState.versionLabel} ready to install"
                                    else -> "StayNote v${release.versionLabel} ready"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (downloadState) {
                                    is ApkDownloadState.Downloading -> {
                                        val downMb = AppUpdateChecker.formatApkSize(downloadState.downloadedBytes)
                                        val totMb = AppUpdateChecker.formatApkSize(downloadState.totalBytes)
                                        if (totMb.isNotEmpty()) "$downMb / $totMb" else downMb
                                    }
                                    is ApkDownloadState.NeedsInstallPermission ->
                                        "Tap Allow, switch ON \"Allow from this source\", then press Back"
                                    is ApkDownloadState.Error -> downloadState.message
                                    else -> buildString {
                                        append("Installed: v${available.currentVersion}")
                                        if (sizeText.isNotEmpty()) {
                                            append(" • $sizeText")
                                        }
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.text.copy(alpha = 0.78f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        when (downloadState) {
                            is ApkDownloadState.Downloading -> Unit
                            is ApkDownloadState.NeedsInstallPermission -> {
                                Button(
                                    onClick = onOpenInstallPermission,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.primary,
                                        contentColor = if (palette.primary.isDark()) Color.White else Color(0xFF0F172A)
                                    )
                                ) {
                                    Text("Allow", fontWeight = FontWeight.Bold)
                                }
                            }
                            is ApkDownloadState.ReadyToInstall -> {
                                Button(
                                    onClick = { onInstallReadyApk(downloadState.apkFilePath) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.primary,
                                        contentColor = if (palette.primary.isDark()) Color.White else Color(0xFF0F172A)
                                    ),
                                    modifier = Modifier.testTag("banner_install_update_button")
                                ) {
                                    Text("Install", fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onDownloadUpdate(release) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.primary,
                                        contentColor = if (palette.primary.isDark()) Color.White else Color(0xFF0F172A)
                                    ),
                                    modifier = Modifier.testTag("banner_download_update_button")
                                ) {
                                    Text("Update", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (downloadState !is ApkDownloadState.Downloading) {
                            IconButton(onClick = { onDismiss(release.tagName) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss update notice",
                                    tint = palette.text.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    if (downloadState is ApkDownloadState.Downloading) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val progress = downloadState.progress
                        if (progress != null) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = palette.primary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            LinearProgressIndicator(
                                color = palette.primary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppUpdatesCard(
    configuredRepoSlug: String,
    autoCheckEnabled: Boolean,
    updateStatus: AppUpdateStatus,
    downloadState: ApkDownloadState,
    onSaveRepoInput: (String) -> Unit,
    onToggleAutoCheck: (Boolean) -> Unit,
    onCheckNow: () -> Unit,
    onDownloadUpdate: (GitHubReleaseInfo) -> Unit,
    onInstallReadyApk: (String) -> Unit,
    onOpenInstallPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStarNotePalette.current
    var repoInput by remember(configuredRepoSlug) { mutableStateOf(configuredRepoSlug) }
    var isEditingRepo by remember(configuredRepoSlug) { mutableStateOf(configuredRepoSlug.isBlank()) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.surface,
        modifier = modifier.fillMaxWidth()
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = palette.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "App Updates (GitHub)",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.text,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (isEditingRepo) {
                OutlinedTextField(
                    value = repoInput,
                    onValueChange = { repoInput = it },
                    label = { Text("GitHub repo (owner/repo or URL)") },
                    placeholder = { Text("https://github.com/yourname/StayNote") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (configuredRepoSlug.isNotBlank()) {
                        TextButton(onClick = {
                            repoInput = configuredRepoSlug
                            isEditingRepo = false
                        }) {
                            Text("Cancel")
                        }
                    }
                    Button(
                        onClick = {
                            val parsed = AppUpdateChecker.parseGitHubRepoSlug(repoInput)
                            if (parsed != null) {
                                repoInput = parsed
                                isEditingRepo = false
                                onSaveRepoInput(parsed)
                            } else {
                                onSaveRepoInput(repoInput)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("save_github_repo_button")
                    ) {
                        Text("Save Repo")
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Source: $configuredRepoSlug",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.text.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { isEditingRepo = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit GitHub repository",
                            tint = palette.primary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Check automatically on launch",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.text,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Downloads updates right inside StayNote",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.text.copy(alpha = 0.68f)
                    )
                }
                Switch(
                    checked = autoCheckEnabled,
                    onCheckedChange = onToggleAutoCheck
                )
            }

            when (updateStatus) {
                is AppUpdateStatus.Idle -> Unit
                is AppUpdateStatus.Checking -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = palette.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Checking GitHub Releases...",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.text.copy(alpha = 0.8f)
                        )
                    }
                }
                is AppUpdateStatus.UpToDate -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF16A34A).copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "You're up to date! Latest on GitHub: v${updateStatus.latestVersion}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.text
                            )
                        }
                    }
                }
                is AppUpdateStatus.UpdateAvailable -> {
                    val release = updateStatus.release
                    val sizeText = AppUpdateChecker.formatApkSize(release.apkSizeBytes)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.primary.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "New version available: v${release.versionLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                fontWeight = FontWeight.Bold
                            )
                            if (sizeText.isNotEmpty()) {
                                Text(
                                    text = "Installer size: $sizeText",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.text.copy(alpha = 0.78f)
                                )
                            }
                            if (release.releaseNotes.isNotBlank()) {
                                Text(
                                    text = release.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.text.copy(alpha = 0.82f),
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            when (downloadState) {
                                is ApkDownloadState.Downloading -> {
                                    val pct = downloadState.progress?.let { "${(it * 100).toInt()}%" } ?: "..."
                                    Text(
                                        text = "Downloading StayNote v${downloadState.versionLabel} ($pct)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.text,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    val progress = downloadState.progress
                                    if (progress != null) {
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            color = palette.primary,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        LinearProgressIndicator(
                                            color = palette.primary,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                is ApkDownloadState.NeedsInstallPermission -> {
                                    Text(
                                        text = "One-time step: allow StayNote to install updates in Settings, then tap Back.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.text
                                    )
                                    Button(
                                        onClick = onOpenInstallPermission,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.Settings, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Allow in Settings")
                                    }
                                }
                                is ApkDownloadState.ReadyToInstall -> {
                                    Button(
                                        onClick = { onInstallReadyApk(downloadState.apkFilePath) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("install_update_button")
                                    ) {
                                        Icon(Icons.Rounded.InstallMobile, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Install StayNote v${downloadState.versionLabel}")
                                    }
                                }
                                is ApkDownloadState.Error -> {
                                    Text(
                                        text = downloadState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Button(
                                        onClick = { onDownloadUpdate(release) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("download_update_button")
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Retry Update (v${release.versionLabel})")
                                    }
                                }
                                ApkDownloadState.Idle -> {
                                    Button(
                                        onClick = { onDownloadUpdate(release) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("download_update_button")
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Download & Install (v${release.versionLabel})")
                                    }
                                }
                            }
                        }
                    }
                }
                is AppUpdateStatus.NeedsRepoConfig -> {
                    Text(
                        text = "Enter your GitHub repository above (for example, yourname/StayNote) to check for updates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.text.copy(alpha = 0.75f)
                    )
                }
                is AppUpdateStatus.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = updateStatus.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onCheckNow,
                enabled = updateStatus !is AppUpdateStatus.Checking &&
                    downloadState !is ApkDownloadState.Downloading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("check_updates_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Check GitHub for Updates")
            }
        }
    }
}
