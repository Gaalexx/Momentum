package com.project.momentum.presentation.common.assets

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.project.momentum.R

@Composable
internal fun ProfileTopBar(
    @StringRes title: Int,
    onBackClick: () -> Unit,
    action: @Composable () -> Unit
) {
    AppTopBar(
        label = title,
        titleStyle = MaterialTheme.typography.titleLarge,
        titlePadding = PaddingValues(horizontal = 68.dp, vertical = 12.dp),
        modifier = Modifier.heightIn(min = 64.dp)
    ) {
        CircleButton(
            onClick = onBackClick,
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.button_back),
            size = 44.dp,
            iconSize = 22.dp,
            iconColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 0.dp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp)
        ) {
            action()
        }
    }
}

private val avatarColors = listOf(Color(0xFF52435B), Color(0xFF344E4C), Color(0xFF34446C))

@Composable
internal fun ProfileAvatar(
    name: String,
    url: String?,
    modifier: Modifier = Modifier,
    large: Boolean = false
) {
    val initial = name.trim().take(1).uppercase()
    val color = avatarColors[initial.hashCode().mod(avatarColors.size)]
    val fallback = @Composable {
        Text(
            text = initial,
            style = MaterialTheme.typography.labelMedium,
            fontSize = if (large) 40.sp else 15.sp,
            lineHeight = if (large) 48.sp else 20.sp,
            color = Color.White,
            maxLines = 1
        )
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank()) {
            fallback()
        } else {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = stringResource(R.string.account_avatar),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = { fallback() },
                error = { fallback() }
            )
        }
    }
}

@Composable
internal fun ProfileIdentity(
    id: String,
    name: String,
    avatarUrl: String?,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    large: Boolean,
    content: @Composable (avatar: @Composable () -> Unit, userName: @Composable () -> Unit) -> Unit
) {
    val avatarModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState("person-avatar-$id"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> tween(750) }
            )
        }
    } else {
        Modifier
    }
    val nameModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState("person-name-$id"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> tween(750) },
                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds()
            )
        }
    } else {
        Modifier
    }

    content(
        {
            ProfileAvatar(
                name = name,
                url = avatarUrl,
                large = large,
                modifier = avatarModifier.size(if (large) 104.dp else 42.dp)
            )
        },
        {
            Text(
                text = name,
                modifier = nameModifier,
                style = if (large) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = if (large) 31.sp else 17.sp,
                lineHeight = if (large) 42.sp else 23.sp,
                textAlign = if (large) TextAlign.Center else TextAlign.Start,
                maxLines = if (large) 2 else 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    )
}
