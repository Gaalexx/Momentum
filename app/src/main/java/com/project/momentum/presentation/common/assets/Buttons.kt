package com.project.momentum.presentation.common.assets


import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.contentcreation.structures.SwipeOffsetHolder
import com.project.momentum.presentation.contentcreation.structures.rememberSwipeOffsetHolder
import com.project.momentum.presentation.settings.ui.SubscriptionOption
import kotlin.math.roundToInt


@Composable
fun BackCircleButtonAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButtonAdaptive(
        onClick = onClick,
        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
        contentDescription = "Back",
        iconScale = 0.55f,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun BackCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButton(
        onClick = onClick,
        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
        contentDescription = "Back",
        size = size,
        iconSize = size * 0.55f,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun AddFriendCircleButtonAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButtonAdaptive(
        onClick = onClick,
        icon = Icons.Outlined.PersonAdd,
        contentDescription = "Add friend",
        iconScale = 0.55f,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun AddFriendCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButton(
        onClick = onClick,
        icon = Icons.Outlined.PersonAdd,
        contentDescription = "Add friend",
        size = size,
        iconSize = size * 0.55f,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun ProfileCircleButtonAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButtonAdaptive(
        onClick = onClick,
        icon = Icons.Outlined.AccountCircle,
        contentDescription = "Profile",
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun ProfileCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButton(
        onClick = onClick,
        icon = Icons.Outlined.AccountCircle,
        contentDescription = "Profile",
        size = size,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun EditCircleButtonAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButtonAdaptive(
        onClick = onClick,
        icon = Icons.Outlined.Edit,
        contentDescription = "Edit profile",
        iconScale = 0.5f,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun EditCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButton(
        onClick = onClick,
        icon = Icons.Outlined.Edit,
        contentDescription = "Edit profile",
        size = size,
        iconSize = size * 0.5f,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun SettingsCircleButtonAdaptive(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
    filledIcon: Boolean = true,
) {
    val icon = if (filledIcon) Icons.Filled.Settings else Icons.Outlined.Settings

    CircleButtonAdaptive(
        modifier = modifier,
        onClick = onClick,
        icon = icon,
        contentDescription = "Settings",
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled
    )
}

@Composable
fun SettingsCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
    filledIcon: Boolean = true,
) {
    val icon = if (filledIcon) Icons.Filled.Settings else Icons.Outlined.Settings

    CircleButton(
        onClick = onClick,
        icon = icon,
        contentDescription = "Settings",
        size = size,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun CircleButton(
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    size: Dp = 50.dp,
    iconSize: Dp = size * 0.62f,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = backgroundColor,
        contentColor = iconColor,
        tonalElevation = 0.dp,
        shadowElevation = shadowElevation
    ) {
        IconButton(
            onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun CircleButtonAdaptive(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String? = null,
    iconScale: Float = 0.62f,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = backgroundColor,
        contentColor = iconColor,
        tonalElevation = 0.dp,
        shadowElevation = shadowElevation
    ) {
        IconButton(
            onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = Modifier.fillMaxSize(iconScale)
            )
        }
    }
}

@Composable
fun SettingsButtonAdaptive(
    onClick: () -> Unit,
    icon: ImageVector,
    text: String,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    iconColor: Color = textColor,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
            )
            .clickable { onClick() }) {
        Row(
            modifier = Modifier.background(
                color = MaterialTheme.colorScheme.surface
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = text, color = textColor, style = AppTextStyles.MainText
            )
        }
    }
}

@Composable
fun SettingsButton(
    onClick: () -> Unit,
    icon: ImageVector,
    text: String,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    iconColor: Color = textColor,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
            )
            .clickable { onClick() }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = Modifier.size(iconSize)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = text, color = textColor, style = AppTextStyles.MainText
            )
        }
    }
}

@Composable
fun FriendsPillButtonAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.button_friends),
    height: Dp = 50.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    elevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor,
            disabledContainerColor = backgroundColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.6f),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = elevation),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 0.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Group, contentDescription = null
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text, style = MaterialTheme.typography.titleMedium, color = contentColor
        )
    }
}

@Composable
fun FriendsPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.button_friends),
    height: Dp = 50.dp,
    iconSize: Dp = 20.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    elevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor,
            disabledContainerColor = backgroundColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.6f),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = elevation),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 0.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Group,
            contentDescription = null,
            modifier = Modifier.size(iconSize)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = text, style = MaterialTheme.typography.titleMedium, color = contentColor
        )
    }
}


@Composable
fun MyBigCircleForMainScreenActionAdaptive(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongPressStart: () -> Unit,
    onLongPressEnd: () -> Unit,
    enabled: Boolean = true,
    isRecording: Boolean = false,
    offsetHolder: SwipeOffsetHolder = rememberSwipeOffsetHolder(45.dp)
) {
    var longMode by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val haptic = LocalHapticFeedback.current


    LaunchedEffect(isRecording) {
        if (isRecording) {

            progress.snapTo(0f)

            while (true) {
                progress.animateTo(
                    targetValue = 1f, animationSpec = tween(
                        durationMillis = 950, easing = FastOutSlowInEasing
                    )
                )

                progress.animateTo(
                    targetValue = 0f, animationSpec = tween(
                        durationMillis = 1200, easing = FastOutSlowInEasing
                    )
                )
            }

        } else {
            progress.stop()
            progress.snapTo(0f)
        }
    }


    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (isRecording) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.84f)
                    .graphicsLayer {

                        val outerProgress =
                            progress.value * progress.value * (3f - 2f * progress.value)

                        val scale = 1f + 0.14f * outerProgress

                        scaleX = scale
                        scaleY = scale

                        alpha = 0.15f + 0.20f * progress.value

                        renderEffect = BlurEffect(
                            radiusX = 30f, radiusY = 30f, edgeTreatment = TileMode.Decal
                        )
                    }
                    .background(
                        color = MaterialTheme.colorScheme.primary, shape = CircleShape
                    ))


            Box(
                modifier = Modifier
                    .fillMaxSize(0.81f)
                    .graphicsLayer {

                        val scale = 1f + 0.08f * progress.value

                        scaleX = scale
                        scaleY = scale

                        alpha = 0.35f + 0.30f * progress.value

                        renderEffect = BlurEffect(
                            radiusX = 12f, radiusY = 12f, edgeTreatment = TileMode.Decal
                        )
                    }
                    .background(
                        color = MaterialTheme.colorScheme.primary, shape = CircleShape
                    ))
        }

        Box(
            modifier = Modifier
                .fillMaxSize(0.8f)
                .clip(CircleShape)
                .pointerInput(enabled) {

                    if (!enabled) {
                        return@pointerInput
                    }

                    detectTapGestures(
                        onTap = {
                            if (!offsetHolder.isLocked.value) {
                                onClick()
                            } else {
                                onLongPressEnd()
                                offsetHolder.isLocked.value = false
                                longMode = false
                            }
                        },

                        onLongPress = {
                            longMode = true

                            onLongPressStart()

                            haptic.performHapticFeedback(
                                HapticFeedbackType.LongPress
                            )
                        },

                        onPress = {
                            tryAwaitRelease()

                            if (longMode && !offsetHolder.isLocked.value) {
                                onLongPressEnd()
                                longMode = false
                            }
                        })
                }
                .pointerInput(Unit) {
                    if (offsetHolder.isLocked.value) return@pointerInput
                    detectDragGesturesAfterLongPress { change, dragAmount ->
                        change.consume()
                        offsetHolder.offsetYDif.intValue += dragAmount.y.roundToInt()
                    }
                }
                .background(MaterialTheme.colorScheme.inverseSurface))
    }
}

@Composable
fun BigCircleSendPhotoActionAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    innerColor: Color = MaterialTheme.colorScheme.inverseSurface,
    ring: Dp = 14.dp,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .background(outerColor), contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(0.8f)
                .clip(CircleShape)
                .background(innerColor)
        )

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Send,
            contentDescription = "Send",
            tint = MaterialTheme.colorScheme.inverseOnSurface,
            modifier = Modifier
                .fillMaxSize(0.34f)
                .rotate(-30f)
        )
    }
}

@Composable
fun BigCircleSendPhotoAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    outerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    innerColor: Color = MaterialTheme.colorScheme.inverseSurface,
    ring: Dp = 14.dp,
    enabled: Boolean = true,
) {
    BigCircleSendPhotoActionAdaptive(
        onClick = onClick,
        modifier = modifier.size(size),
        outerColor = outerColor,
        innerColor = innerColor,
        ring = ring,
        enabled = enabled
    )
}


@Composable
fun EditButtonAdaptive(
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    EditButton(onEditProfile = onEditProfile, modifier = modifier, iconSize = 24.dp, colors = colors)
}

@Composable
fun EditButton(
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 18.dp,
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    Button(
        onClick = onEditProfile,
        colors = colors,
        shape = RoundedCornerShape(dimensionResource(R.dimen.control_corner_radius)),
        modifier = modifier.heightIn(min = 32.dp),
        contentPadding = PaddingValues(
            horizontal = dimensionResource(R.dimen.small_padding), vertical = 0.dp
        )
    ) {
        Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = null,
            modifier = Modifier.size(iconSize),
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.extra_small_padding)))
        Text(text = stringResource(R.string.button_edit), style = AppTextStyles.SubButtonText, color = colors.contentColor)
    }
}

@Composable
fun PlusButtonAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButtonAdaptive(
        onClick = onClick,
        icon = Icons.Filled.Add,
        contentDescription = stringResource(R.string.add_photo),
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun PlusButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shadowElevation: Dp = 6.dp,
    enabled: Boolean = true,
) {
    CircleButton(
        onClick = onClick,
        icon = Icons.Filled.Add,
        contentDescription = stringResource(R.string.add_photo),
        size = size,
        iconSize = size * 0.62f,
        backgroundColor = backgroundColor,
        iconColor = iconColor,
        shadowElevation = shadowElevation,
        enabled = enabled,
        modifier = modifier
    )
}

@Composable
fun ContinueButtonAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.button_continue),
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    backGroundColor: Color = MaterialTheme.colorScheme.primary,
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        containerColor = backGroundColor,
        contentColor = colors.contentColor,
    )
}

@Composable
fun ContinueButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.button_continue),
    height: Dp = dimensionResource(R.dimen.button_size),
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    ContinueButtonAdaptive(
        onClick = onClick, modifier = modifier.height(height), text = text, colors = colors
    )
}

@Composable
fun CancelButtonAdaptive(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.button_cancel),
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
    )
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = dimensionResource(R.dimen.thickness_divider),
                color = colors.contentColor,
                shape = RoundedCornerShape(dimensionResource(R.dimen.control_corner_radius)),
            ),
        containerColor = Color.Transparent,
        contentColor = colors.contentColor,
    )
}

@Composable
fun CancelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.button_cancel),
    height: Dp = dimensionResource(R.dimen.button_size),
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
    )
) {
    CancelButtonAdaptive(
        onClick = onClick, modifier = modifier.height(height), text = text, colors = colors
    )
}

@Composable
fun BuyButtonAdaptive(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    text: String = stringResource(R.string.settings_premium_buy),
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary
    )
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        containerColor = colors.containerColor,
        contentColor = colors.contentColor,
    )
}

@Composable
fun BuyButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    text: String = stringResource(R.string.settings_premium_buy),
    height: Dp = dimensionResource(R.dimen.button_size),
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary
    )
) {
    BuyButtonAdaptive(
        modifier = modifier.height(height), onClick = onClick, text = text, colors = colors
    )
}

@Composable
fun StableSwitch(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 52.dp,
    height: Dp = 32.dp,
    thumbSize: Dp = 24.dp,
    enabledTrackColor: Color = MaterialTheme.colorScheme.primary,
    disabledTrackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    thumbColor: Color = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
) {
    val trackRadius = height / 2
    val thumbRadius = thumbSize / 2

    val thumbOffset by animateDpAsState(
        targetValue = if (enabled) width - thumbSize - 6.dp else 6.dp, label = "thumbOffset"
    )

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(trackRadius))
            .background(if (enabled) enabledTrackColor else disabledTrackColor)
            .clickable { onEnabledChange(!enabled) }
            .padding(horizontal = 0.dp),
        contentAlignment = Alignment.CenterStart) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}


@Composable
fun SwitchRow(
    text: String, enabled: Boolean, onEnabledChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = AppTextStyles.MainText,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        StableSwitch(
            enabled = enabled, onEnabledChange = onEnabledChange
        )
    }
}

@Composable
fun PremiumFeatureItem(
    text: String, icon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = text, style = AppTextStyles.MainText, color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun SubscriptionOptionCard(
    option: SubscriptionOption, isSelected: Boolean, onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.8f)
            .clickable(onClick = onSelect),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isSelected) {
                        Modifier.border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = option.title,
                    style = AppTextStyles.SubHeadlines.copy(fontSize = 14.sp),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = option.price,
                    style = AppTextStyles.Headlines.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = option.month_cost,
                    style = AppTextStyles.SupportingText.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ThemeCard(
    cardColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    circleColor1: Color = MaterialTheme.colorScheme.primary,
    circleColor2: Color = MaterialTheme.colorScheme.primaryContainer,
    circleColor3: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
    isSelected: Boolean = false,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(circleColor1, circleColor2, circleColor3).forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(color)
                    )
                }
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 3.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(16.dp)
                        )
                )

                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(28.dp)
                        .padding(4.dp)
                )
            }
        }
    }
}

@Composable
fun ButtonForDeleteAdaptive(
    onClick: () -> Unit, text: String, color: Color
) {
    ButtonForDelete(onClick = onClick, text = text, color = color)
}

@Composable
fun ButtonForDelete(
    onClick: () -> Unit, text: String, color: Color
) {
    AppButton(
        text = text,
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = color,
        textStyle = MaterialTheme.typography.titleMedium,
    )
}


@Preview(name = "Subscription Option Card", group = "Buttons")
@Composable
fun SubscriptionOptionCardPreview() = MomentumTheme {
    SubscriptionOptionCard(
        option = SubscriptionOption(
            title = "Год",
            price = "1200",
            month_cost = "100",
        ), isSelected = false, onSelect = {})
}

@Preview(name = "Subscription Option Card", group = "Buttons")
@Composable
fun ThemeCardPreview() = MomentumTheme {
    ThemeCard(
        isSelected = false, onClick = {})
}

@Preview(name = "Buy Buttons", group = "Buttons")
@Composable
fun BuyButtonPreview() = MomentumTheme {
    Column(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BuyButtonAdaptive(
            modifier = Modifier, {})
        BuyButton(
            modifier = Modifier, onClick = {})
    }
}

@Preview(name = "Continue And Cancel Buttons", group = "Buttons", showBackground = true)
@Composable
fun ContinueButtonPreview() = MomentumTheme {
    Column(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ContinueButtonAdaptive(
            {})
        CancelButtonAdaptive(
            {})
        ContinueButton(
            {})
        CancelButton(
            {})
    }
}


@Preview(
    name = "HardCoded Circle Buttons",
    group = "HardCoded Buttons",
    showBackground = true
)
@Composable
fun PreviewCircleButtonsHardCoded() = MomentumTheme {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackCircleButton(onClick = {})
        ProfileCircleButton(onClick = {})
        SettingsCircleButton(onClick = {})
        AddFriendCircleButton(onClick = {})
        EditCircleButton(onClick = {})
        PlusButton(onClick = {})
    }
}

@Preview(
    name = "Adaptive Circle Buttons",
    group = "Adaptive Buttons",
    showBackground = true
)
@Composable
fun PreviewCircleButtonsAdaptive() = MomentumTheme {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(50.dp))
        ProfileCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(50.dp))
        SettingsCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(50.dp))
        AddFriendCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(50.dp))
        EditCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(50.dp))
        PlusButtonAdaptive(onClick = {}, modifier = Modifier.size(50.dp))
    }
}


@Preview(
    name = "Adaptive Buttons Overview",
    group = "Adaptive Buttons",
    showBackground = true
)
@Composable
fun PreviewAdaptiveButtonsOverview() = MomentumTheme {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(48.dp))
            ProfileCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(48.dp))
            SettingsCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(48.dp))
            AddFriendCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(48.dp))
            EditCircleButtonAdaptive(onClick = {}, modifier = Modifier.size(48.dp))
            PlusButtonAdaptive(onClick = {}, modifier = Modifier.size(48.dp))
        }

        FriendsPillButtonAdaptive(onClick = {})

        SettingsButtonAdaptive(
            onClick = {},
            icon = Icons.Filled.Settings,
            text = "Конфиденциальность",
            textColor = MaterialTheme.colorScheme.tertiary
        )

        ContinueButtonAdaptive(onClick = {})
        CancelButtonAdaptive(onClick = {})
        BuyButtonAdaptive(onClick = {})
        EditButtonAdaptive(onEditProfile = {})
        ButtonForDeleteAdaptive(onClick = {}, text = "Удалить", color = MaterialTheme.colorScheme.error)
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewFriendsPill() = MomentumTheme {
    Row(
        Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FriendsPillButtonAdaptive(onClick = {})
        FriendsPillButton(onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSettingsButton() = MomentumTheme {
    Column(
        Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsButtonAdaptive(
            onClick = {},
            icon = Icons.Filled.Settings,
            text = "Конфиденциальность",
            textColor = MaterialTheme.colorScheme.tertiary
        )
        SettingsButton(
            onClick = {},
            icon = Icons.Filled.Settings,
            text = "Конфиденциальность",
            textColor = MaterialTheme.colorScheme.tertiary
        )
    }
}


@Preview(
    name = "Adaptive Big Circle Actions",
    group = "Adaptive Buttons",
    showBackground = true
)
@Composable
fun PreviewBigCircleAdaptive() = MomentumTheme {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BigCircleSendPhotoActionAdaptive(
            onClick = {}, modifier = Modifier.size(132.dp)
        )
    }
}


@Preview(showBackground = true)
@Composable
private fun PreviewEdit() = MomentumTheme {
    Row(
        Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EditButtonAdaptive({})
        EditButton({})
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewDeleteButtons() = MomentumTheme {
    Row(
        Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ButtonForDeleteAdaptive(
            onClick = {}, text = "Удалить", color = MaterialTheme.colorScheme.primary
        )
        ButtonForDelete(
            onClick = {}, text = "Удалить", color = MaterialTheme.colorScheme.primary
        )
    }
}
