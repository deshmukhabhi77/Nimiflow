package com.lagradost.cloudstream3

import android.text.format.Formatter.formatFileSize
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lagradost.cloudstream3.plugins.PluginManager
import com.lagradost.cloudstream3.services.NimiflowUpdateWorker
import com.lagradost.cloudstream3.ui.settings.ApkUpdater
import com.lagradost.cloudstream3.ui.settings.GithubReleases
import com.lagradost.cloudstream3.ui.settings.GithubReleases.APK_CONTENT_TYPE
import com.lagradost.cloudstream3.ui.settings.GithubReleases.APK_PRERELEASE
import com.lagradost.cloudstream3.ui.settings.GithubReleases.APK_REPOSITORY
import com.lagradost.cloudstream3.ui.settings.GithubReleases.APK_USERNAME
import com.lagradost.cloudstream3.utils.GitInfo.currentCommitHash
import com.lagradost.cloudstream3.utils.parseMarkdown
import com.lagradost.cloudstream4.compose.BlackButton
import com.lagradost.cloudstream4.compose.Screen
import com.lagradost.cloudstream4.compose.WhiteButton
import com.lagradost.cloudstream4.rememberAppSettings
import com.lagradost.cloudstream4.viewmodels.GithubAction
import com.lagradost.cloudstream4.viewmodels.GithubAction.AutoSearchForUpdate
import com.lagradost.cloudstream4.viewmodels.GithubAction.Dismiss
import com.lagradost.cloudstream4.viewmodels.GithubAction.SearchForUpdate
import com.lagradost.cloudstream4.viewmodels.GithubAction.SkipUpdate
import com.lagradost.cloudstream4.viewmodels.GithubAction.Update
import com.lagradost.cloudstream4.viewmodels.GithubState
import com.lagradost.cloudstream4.viewmodels.GithubUpdateDialogState
import com.lagradost.cloudstream4.viewmodels.GithubViewModel
import com.lagradost.cloudstream4.viewmodels.UpdateStage

object MainActivityScreen : Screen {
    private var hasSearchedForUpdate: Boolean = false

    @Composable
    fun githubViewModel(): GithubViewModel? {
        // By having the ComponentActivity as the owner we can have a singleton viewmodel
        val activity = LocalActivity.current as? ComponentActivity ?: return null
        val settings = rememberAppSettings()
        return viewModel(viewModelStoreOwner = activity) {
            GithubViewModel(
                remoteUserName = APK_USERNAME,
                remoteRepository = APK_REPOSITORY,
                remotePrereleaseTag = APK_PRERELEASE,
                remoteContentType = APK_CONTENT_TYPE,
                versionName = BuildConfig.VERSION_NAME,
                isPrerelease = BuildConfig.FLAVOR == "prerelease",
                isDebug = BuildConfig.DEBUG,
                buildSha = activity.currentCommitHash(),
                settings = settings,
                updater = ApkUpdater,
                repository = GithubReleases,
            ).apply {
                /** Only search once per session when not in safe mode */
                if (!hasSearchedForUpdate && !PluginManager.isSafeMode()) {
                    hasSearchedForUpdate = true
                    onAction(AutoSearchForUpdate)
                }
            }
        }
    }

    @Composable
    override fun Content() {
        GithubView()
    }

    @Composable
    fun GithubView() {
        val updateViewModel = githubViewModel() ?: return
        val activity = LocalActivity.current as? MainActivity
        LaunchedEffect(activity, updateViewModel) {
            val main = activity ?: return@LaunchedEffect
            main.pendingNimiflowUpdateCheck.collect { requested ->
                if (requested) {
                    main.pendingNimiflowUpdateCheck.value = false
                    NimiflowUpdateWorker.clearNotification(main)
                    updateViewModel.onAction(SearchForUpdate)
                }
            }
        }
        val state by updateViewModel.state.collectAsState()
        GithubState(state, updateViewModel::onAction)
    }

    @Composable
    fun GithubState(updaterState: GithubState, onAction: (GithubAction) -> Unit) {
        val colors = darkColorScheme(
            primary = Color(0xFF7DE6D2),
            onPrimary = Color(0xFF00201A),
            background = Color.Black,
            onBackground = Color(0xFFF5F7F6),
            surface = Color.Black,
            onSurface = Color(0xFFF5F7F6),
            surfaceVariant = Color(0xFF172120),
            onSurfaceVariant = Color(0xFFB0C1BD),
            outline = Color(0xFF42534F),
        )
        MaterialTheme(colorScheme = colors) {
            UpdateScreen(updaterState, onAction)
        }
    }

    @Composable
    private fun UpdateVersionCard(heading: String, version: String, isNew: Boolean, modifier: Modifier = Modifier) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(heading, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(version, style = MaterialTheme.typography.titleMedium,
                    color = if (isNew) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            }
        }
    }

    @Composable
    private fun UpdateScreen(updaterState: GithubState, onAction: (GithubAction) -> Unit) {
        val dialog = updaterState.dialog ?: return

        val title: String
        val body: @Composable () -> Unit
        val confirmButton: @Composable () -> Unit
        val dismissButton: @Composable () -> Unit
        val cancelable: Boolean

        when (val state = dialog.state) {
            is GithubUpdateDialogState.Error -> {
                // Only show error if it is initialized by the user
                if (!dialog.isFromUser) return

                cancelable = true
                title = stringResource(if (state.duringDownload) R.string.download_failed else R.string.nimiflow_check_failed_title)
                body = {
                    Text(stringResource(if (state.duringDownload) R.string.nimiflow_update_download_help else R.string.nimiflow_update_check_help))
                }
                confirmButton = {
                    WhiteButton(text = stringResource(R.string.nimiflow_retry), onClick = {
                        onAction(SearchForUpdate)
                    })
                }
                dismissButton = {
                    BlackButton(text = stringResource(R.string.ok), onClick = {
                        onAction(Dismiss)
                    })
                }
            }

            GithubUpdateDialogState.Loading -> {
                // Only show loading if it is initialized by the user
                if (!dialog.isFromUser) return

                cancelable = true
                title = stringResource(R.string.nimiflow_checking_update)
                body = {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onBackground,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
                confirmButton = {}
                dismissButton = {
                    BlackButton(text = stringResource(R.string.cancel), onClick = {
                        onAction(Dismiss)
                    })
                }
            }

            GithubUpdateDialogState.NoUpdateFound -> {
                // Only show error if it is initialized by the user
                if (!dialog.isFromUser) return

                cancelable = true
                title = stringResource(R.string.nimiflow_latest_version)
                body = {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.nimiflow_up_to_date), color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.nimiflow_installed_version, "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"))
                        }
                    }
                }
                confirmButton = {
                    WhiteButton(text = stringResource(R.string.ok), onClick = {
                        onAction(Dismiss)
                    })
                }
                dismissButton = {}
            }

            is GithubUpdateDialogState.UpdateFound -> {
                cancelable = true
                title = stringResource(R.string.nimiflow_update_available)
                body = {
                    val context = LocalContext.current
                    val notes = remember(state.file.changeLog) {
                        parseMarkdown(state.file.changeLog.take(24000))
                    }
                    Column(
                        modifier = Modifier.heightIn(max = 340.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.nimiflow_official_update),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            UpdateVersionCard(
                                stringResource(R.string.nimiflow_current_build),
                                state.oldSha ?: "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                false, Modifier.weight(1f)
                            )
                            UpdateVersionCard(
                                stringResource(R.string.nimiflow_new_build),
                                state.newSha ?: state.file.displayName.removePrefix("Nimiflow "),
                                true, Modifier.weight(1f)
                            )
                        }
                        state.file.sizeBytes?.takeIf { it > 0 }?.let { size ->
                            Text(
                                text = stringResource(R.string.nimiflow_update_size, formatFileSize(context, size)),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Text(stringResource(R.string.nimiflow_update_security_note),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Text(stringResource(R.string.nimiflow_whats_new), style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (state.file.changeLog.isBlank()) {
                                androidx.compose.ui.text.AnnotatedString(stringResource(R.string.nimiflow_no_release_notes))
                            } else notes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (state.file.changeLog.length > 24000) {
                            Text(stringResource(R.string.nimiflow_notes_truncated), style = MaterialTheme.typography.bodySmall)
                        }
                        BlackButton(
                            text = stringResource(R.string.skip_update),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onAction(SkipUpdate(state.file))
                                onAction(Dismiss)
                            }
                        )
                    }
                }
                confirmButton = {
                    WhiteButton(text = stringResource(R.string.nimiflow_download_update), onClick = {
                        onAction(Update(state.file))
                    })
                }
                dismissButton = {
                    BlackButton(text = stringResource(R.string.cancel), onClick = {
                        onAction(Dismiss)
                    })
                }
            }

            is GithubUpdateDialogState.DownloadProgress -> {
                cancelable = false
                title = stringResource(when (state.stage) {
                    UpdateStage.Downloading -> R.string.update_notification_downloading
                    UpdateStage.Verifying -> R.string.nimiflow_verifying_title
                    UpdateStage.OpeningInstaller -> R.string.nimiflow_opening_installer
                })
                body = {
                    val context = LocalContext.current
                    val fraction = state.fraction
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (state.stage == UpdateStage.Downloading && fraction != null) {
                                        "${(fraction * 100f).toInt()}%"
                                    } else if (state.stage == UpdateStage.Downloading) {
                                        formatFileSize(context, state.progress)
                                    } else stringResource(R.string.nimiflow_download_complete),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (state.stage == UpdateStage.Downloading && fraction != null) {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.outline,
                                        progress = { fraction },
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.outline,
                                    )
                                }
                                if (state.stage == UpdateStage.Downloading) {
                                    Text(
                                        text = state.total?.takeIf { it > 0L }?.let {
                                            "${formatFileSize(context, state.progress)} / ${formatFileSize(context, it)}"
                                        } ?: formatFileSize(context, state.progress),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    state.bytesPerSecond?.takeIf { it > 0 }?.let {
                                        Text(stringResource(R.string.nimiflow_average_speed, formatFileSize(context, it)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        Text(
                            text = stringResource(when (state.stage) {
                                UpdateStage.Downloading -> R.string.nimiflow_update_security_note
                                UpdateStage.Verifying -> R.string.nimiflow_verifying_details
                                UpdateStage.OpeningInstaller -> R.string.nimiflow_installer_details
                            }),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                confirmButton = {}
                dismissButton = {
                    if (state.stage != UpdateStage.OpeningInstaller) {
                        BlackButton(text = stringResource(R.string.cancel), onClick = {
                            onAction(Dismiss)
                        })
                    }
                }
            }
        }

        AlertDialog(
            properties = DialogProperties(usePlatformDefaultWidth = true, dismissOnBackPress = cancelable, dismissOnClickOutside = cancelable),
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            onDismissRequest = {
                if (cancelable) {
                    onAction(Dismiss)
                }
            },
            title = { Text(text = title) },
            text = body,
            confirmButton = confirmButton,
            dismissButton = dismissButton
        )
    }
}