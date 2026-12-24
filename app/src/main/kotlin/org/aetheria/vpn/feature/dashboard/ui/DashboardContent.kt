package org.aetheria.vpn.feature.dashboard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.aetheria.vpn.R
import org.aetheria.vpn.feature.dashboard.presentation.DashboardComponent
import org.aetheria.vpn.feature.dashboard.presentation.DashboardStore
import org.aetheria.vpn.ui.theme.spacing
import org.aetheria.hysteria.ConnectionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(component: DashboardComponent, modifier: Modifier = Modifier) {
    val state by component.state.collectAsState()
    val resumed by component.isResumed.collectAsState()
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val spacing = MaterialTheme.spacing

    val errorText = state.error?.resolve()
    val connectionFailure = state.error is DashboardStore.ErrorReason.ConnectionFailed
    val listsFailures = (state.error as? DashboardStore.ErrorReason.ProfilesImported)?.failures?.isNotEmpty() == true
    val sheetOpen = state.importSheet != null
    val connectionSnackbar = remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(errorText, sheetOpen, resumed) {
        val msg = errorText ?: return@LaunchedEffect
        if (sheetOpen || !resumed) return@LaunchedEffect
        component.onDismissError()
        if (snackbarHostState.currentSnackbarData?.visuals?.message == msg) return@LaunchedEffect
        val snackbar = scope.launch {
            snackbarHostState.showSnackbar(
                message = msg,
                withDismissAction = listsFailures,
                duration = if (listsFailures) SnackbarDuration.Long else SnackbarDuration.Short,
            )
        }
        if (connectionFailure) connectionSnackbar.value = snackbar
    }
    val inErrorState = state.connectionState is ConnectionState.Error
    LaunchedEffect(inErrorState) {
        if (!inErrorState) connectionSnackbar.value?.cancel()
    }
    BackHandler(enabled = state.pendingSwitchProfileId != null) { component.onCancelSwitch() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLowest,
                    )
                )
            )
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = spacing.large),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DashboardTopBar(
                onImport = {
                    scope.launch {
                        val pasted = clipboard.getClipEntry()
                            ?.clipData
                            ?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)
                            ?.coerceToText(context)
                            ?.toString()
                            .orEmpty()
                        component.onOpenImport(pasted)
                    }
                },
                isImporting = state.isImporting,
            )
            Spacer(Modifier.height(spacing.small))
            ConnectionHero(
                connectionState = state.connectionState,
                connectedSinceMillis = state.connectedSinceMillis,
                hasActiveProfile = state.activeProfile != null,
                pendingSwitchName = state.pendingSwitchProfile?.name,
                onToggle = component::onToggleConnection,
                onConfirmSwitch = component::onConfirmSwitch,
                onCancelSwitch = component::onCancelSwitch,
                onOpenSession = component::onOpenSession,
            )
            Spacer(Modifier.height(spacing.xLarge))
            ProfilesCard(
                profiles = state.profiles,
                activeProfileId = state.activeProfileId,
                latencies = state.latencies,
                onSelect = component::onSelectProfile,
                onOpenConfig = component::onOpenProfileConfig,
                onPingAll = component::onPingAllProfiles,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.large),
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        ) { data -> Snackbar(snackbarData = data) }
    }

    state.importSheet?.let { seed ->
        ImportProfileSheet(
            seed = seed,
            isImporting = state.isImporting,
            error = state.importError,
            failures = state.importFailures,
            closing = state.importSheetClosing,
            onDismiss = component::onCloseImport,
            onImport = component::onImportProfile,
        )
    }
}

@Composable
private fun DashboardTopBar(
    onImport: () -> Unit,
    isImporting: Boolean,
) {
    val spacing = MaterialTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.large, vertical = spacing.medium),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_launcher_monochrome),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "AETHERIA",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                CircleShape
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "WEBRTC v2",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                letterSpacing = 0.5.sp,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Text(
                    text = "Stealth QUIC Tunnel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        IconButton(
            onClick = onImport,
            enabled = !isImporting,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
            modifier = Modifier
                .size(40.dp)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    CircleShape
                ),
        ) {
            if (isImporting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(SmallIconSize),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.dashboard_action_import_cd),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun DashboardStore.ErrorReason.resolve(): String = when (this) {
    DashboardStore.ErrorReason.NoActiveProfile -> stringResource(R.string.dashboard_error_no_profile)
    is DashboardStore.ErrorReason.DuplicateProfile ->
        stringResource(R.string.dashboard_error_duplicate_profile, name)
    is DashboardStore.ErrorReason.ConnectionFailed ->
        stringResource(R.string.dashboard_connection_error, message)
    is DashboardStore.ErrorReason.ImportFailed ->
        if (message.isBlank()) {
            stringResource(R.string.import_error_failed)
        } else {
            stringResource(R.string.dashboard_error_import_failed, message)
        }

    is DashboardStore.ErrorReason.ProfilesImported -> when {
        failures.isEmpty() -> pluralStringResource(R.plurals.import_links_done, imported, imported)
        imported == 0 -> stringResource(R.string.import_links_none) + "\n" + importFailuresText(failures)
        else -> stringResource(R.string.import_links_partial, imported, total) + "\n" + importFailuresText(failures)
    }
}

private val SmallIconSize = 20.dp
