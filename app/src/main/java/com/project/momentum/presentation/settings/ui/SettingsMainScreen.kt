package com.project.momentum.presentation.settings.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.domain.settings.model.ServerSettings
import com.project.momentum.presentation.common.assets.StableSwitch
import com.project.momentum.presentation.common.common.LoadingOverlay
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.navigation.viewmodel.AppStartViewModel
import com.project.momentum.presentation.settings.viewmodel.SettingsEffect
import com.project.momentum.presentation.settings.viewmodel.SettingsEvent
import com.project.momentum.presentation.settings.viewmodel.SettingsMainScreenViewModel

internal enum class NotificationSheet { Request, Disabled }

@Composable
fun SettingsMainScreenRoot(
    onBackClick: () -> Unit,
    onThemeChange: () -> Unit,
    onHiddenPosts: () -> Unit,
    onPremiumClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    appStartViewModel: AppStartViewModel,
    isDefaultTheme: Boolean,
    viewModel: SettingsMainScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val switches by appStartViewModel.settingsState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var sheet by rememberSaveable { mutableStateOf<NotificationSheet?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        sheet = if (it) null else NotificationSheet.Disabled
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsEffect.ShowError -> snackbar.showSnackbar(effect.message)
            }
        }
    }

    if (state.isLoading) {
        LoadingOverlay()
        return
    }

    Box {
        SettingsMainScreen(
            settings = switches.serverSettingsState,
            isDefaultTheme = isDefaultTheme,
            onEvent = { event, enabled ->
                viewModel.onEvent(event, appStartViewModel)
                if (enabled && !NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                    sheet = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        NotificationSheet.Request
                    } else NotificationSheet.Disabled
                }
            },
            onBackClick = onBackClick,
            onThemeChange = onThemeChange,
            onHiddenPosts = onHiddenPosts,
            onPremiumClick = onPremiumClick,
            onLogoutClick = onLogoutClick,
            onDeleteAccountClick = onDeleteAccountClick,
            sheet = sheet,
            onDismiss = { sheet = null },
            onRequestPermission = {
                sheet = null
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
    }
}

@Composable
internal fun SettingsMainScreen(
    settings: ServerSettings,
    isDefaultTheme: Boolean,
    onEvent: (SettingsEvent, Boolean) -> Unit,
    onBackClick: () -> Unit,
    onThemeChange: () -> Unit,
    onHiddenPosts: () -> Unit,
    onPremiumClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    sheet: NotificationSheet? = null,
    onDismiss: () -> Unit = {},
    onRequestPermission: () -> Unit = {}
) {
    SettingsLayout(R.string.settings_main_screen_headliner, onBackClick) {
        Spacer(Modifier.height(13.dp))
        SettingsHeading(R.string.settings_notifications_section)
        Spacer(Modifier.height(8.dp))
        SettingsGroup {
            NotificationRow(R.string.settings_notifications_in_app, settings.inAppNotifications) {
                onEvent(SettingsEvent.OnInAppNotifications, it)
            }
            SettingsDivider()
            NotificationRow(R.string.settings_notifications_publications, settings.publicationsEnabled) {
                onEvent(SettingsEvent.OnPublicationsEnabled, it)
            }
            SettingsDivider()
            NotificationRow(R.string.settings_notifications_reactions, settings.reactionsEnabled) {
                onEvent(SettingsEvent.OnReactionsEnabled, it)
            }
            SettingsDivider()
            NotificationRow(R.string.settings_friend_requests, settings.friendRequestEnabled) {
                onEvent(SettingsEvent.OnFriendRequestEnabled, it)
            }
        }

        Spacer(Modifier.height(28.dp))
        SettingsHeading(R.string.settings_themes)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeOption(
                title = R.string.app_name,
                selected = isDefaultTheme,
                swatches = listOf(
                    colorResource(R.color.momentum_background),
                    Color(0xFF424752),
                    colorResource(R.color.momentum_brand_blue)
                ),
                onClick = { if (!isDefaultTheme) onThemeChange() },
                modifier = Modifier.weight(1f)
            )
            ThemeOption(
                title = R.string.settings_system_theme,
                selected = !isDefaultTheme,
                swatches = listOf(Color(0xFF39454C), Color(0xFF8FABB2), Color(0xFFBFD0C4)),
                onClick = { if (isDefaultTheme) onThemeChange() },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(26.dp))
        SettingsHeading(R.string.settings_account)
        Spacer(Modifier.height(8.dp))
        SettingsGroup {
            AccountRow(R.string.settings_hidden_posts, onHiddenPosts)
            SettingsDivider()
            AccountRow(R.string.settings_premium_title, onPremiumClick, MaterialTheme.colorScheme.tertiary)
            SettingsDivider()
            AccountRow(R.string.settings_section_quit, onLogoutClick)
            SettingsDivider()
            AccountRow(R.string.settings_section_delete, onDeleteAccountClick, MaterialTheme.colorScheme.error)
        }

        when (sheet) {
            NotificationSheet.Request -> SettingsSheet(
                title = R.string.notification_permission_title,
                description = R.string.settings_permission_description,
                action = R.string.button_continue,
                cancel = R.string.settings_not_now,
                onAction = onRequestPermission,
                onDismiss = onDismiss
            )
            NotificationSheet.Disabled -> SettingsSheet(
                title = R.string.notifications_disabled_title,
                description = R.string.settings_notifications_disabled,
                action = R.string.settings_got_it,
                onAction = onDismiss,
                onDismiss = onDismiss
            )
            null -> Unit
        }
    }
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        content()
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outline)
}

@Composable
private fun NotificationRow(@StringRes title: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 49.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(title),
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge
        )
        StableSwitch(
            enabled = checked,
            width = 42.dp,
            height = 25.dp,
            thumbSize = 19.dp,
            disabledTrackColor = MaterialTheme.colorScheme.outline,
            thumbColor = if (checked) MaterialTheme.colorScheme.onPrimary else Color.White
        )
    }
}

@Composable
private fun ThemeOption(
    @StringRes title: Int,
    selected: Boolean,
    swatches: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxHeight()
            .selectionCard(selected, 18.dp)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy((-5).dp)) {
                swatches.forEach { color ->
                    Spacer(Modifier.size(23.dp).background(color, CircleShape))
                }
            }
            if (selected) {
                Icon(Icons.Default.Check, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(17.dp))
        Text(
            text = stringResource(title),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun AccountRow(
    @StringRes title: Int,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(title),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp),
            color = color
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(locale = "ru", widthDp = 390, heightDp = 844, showSystemUi = true)
@Composable
private fun SettingsMainScreenPreview() {
    MomentumTheme {
        SettingsMainScreen(ServerSettings(), true, { _, _ -> }, {}, {}, {}, {}, {}, {})
    }
}
