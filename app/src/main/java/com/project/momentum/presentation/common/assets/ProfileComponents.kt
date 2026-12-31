package com.project.momentum.presentation.common.assets

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
            val subcomposeFallback = @Composable{ Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center)
            {
                fallback()
            }
            }
            SubcomposeAsyncImage(
                model = url,
                contentDescription = stringResource(R.string.account_avatar),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = {
                    subcomposeFallback()
                },
                error = { subcomposeFallback() }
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
                modifier = if (large) {
                    avatarModifier.widthIn(max = 360.dp).fillMaxWidth(0.3f).aspectRatio(1f)
                } else avatarModifier.size(42.dp)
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
