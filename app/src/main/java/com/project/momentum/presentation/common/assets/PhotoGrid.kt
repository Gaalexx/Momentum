package com.project.momentum.presentation.common.assets

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import com.project.momentum.R
import com.project.momentum.domain.media.model.MediaType
import com.project.momentum.domain.posts.model.PostData
import com.project.momentum.presentation.common.custom.gradientpicker.GradientPicker
import com.project.momentum.presentation.posts.reactions.PostDialogContent
import com.project.momentum.presentation.posts.reactions.ShowDialogContent
import com.project.momentum.presentation.posts.viewmodel.PostGridSection
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PhotoGrid(
    posts: List<PostData>,
    onPostClick: (PostData) -> Unit = {},
    onAddPhotoClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    showPlusButton: Boolean = true,
    columns: Int = 3
) {
    val displayItems = buildList<GridItem> {
        if (showPlusButton) add(GridItem.PlusButton)
        posts.forEach { post -> add(GridItem.Post(post)) }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(
            items = displayItems,
            key = { item ->
                when (item) {
                    is GridItem.Post -> item.post.id + item.post.presignedURL
                    GridItem.PlusButton -> "PLUS"
                }
            }
        ) { item ->
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                when (item) {
                    is GridItem.Post -> {
                        val post = item.post
                        SubcomposeAsyncImage(
                            model = post.presignedURL,
                            contentDescription = stringResource(
                                R.string.photo_grid_photo,
                                post.title
                            ),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { onPostClick(post) },
                            loading = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        )
                    }

                    GridItem.PlusButton -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            PlusButtonAdaptive(
                                onClick = onAddPhotoClick,
                                modifier = Modifier.size(48.dp),
                                backgroundColor = MaterialTheme.colorScheme.primary,
                                iconColor = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun S3PhotoGrid(
    sections: List<PostGridSection>,
    onPostClick: (Int) -> Unit,
    onLongPostClick: (String?) -> Unit,
    postDialogInfo: DialogInfo,
    layout: PostGridLayout,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    isLoading: Boolean = false,
    topPadding: Dp = if (layout == PostGridLayout.Hidden) 8.dp else 0.dp,
    header: (@Composable () -> Unit)? = null
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier,
        contentPadding = PaddingValues(
            start = layout.padding,
            end = layout.padding,
            top = topPadding,
            bottom = 20.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(layout.spacing),
        verticalArrangement = Arrangement.spacedBy(layout.spacing)
    ) {
        if (header != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    header()
                }
            }
        }

        if (isLoading) {
            if (layout == PostGridLayout.Gallery) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    GallerySectionTitle(stringResource(R.string.gallery_loading))
                }
            }
            items(8) {
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(layout.radius))
                )
            }
        } else {
            sections.forEach { section ->
                if (layout == PostGridLayout.Gallery) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        GalleryDate(section.date)
                    }
                }
                itemsIndexed(
                    items = section.posts,
                    key = { _, post -> post.id }
                ) { index, post ->
                    val transition = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                        with(sharedTransitionScope) {
                            Modifier.sharedElement(
                                sharedContentState = rememberSharedContentState("person-post-${post.id}"),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = { _, _ -> tween(750) }
                            )
                        }
                    } else {
                        Modifier
                    }

                    PostThumbnail(
                        post = post,
                        layout = layout,
                        onClick = { onPostClick(section.startIndex + index) },
                        onLongClick = { onLongPostClick(post.id) },
                        modifier = transition
                    )
                }
            }
        }
    }

    postDialogInfo.selectedPost?.let { selected ->
        Dialog(onDismissRequest = { onLongPostClick(null) }) {
            when (postDialogInfo) {
                is DialogInfo.PostDialogInfo -> PostDialogContent(
                    isOwner = selected.isOwner,
                    onHidePost = postDialogInfo.onHidePost,
                    onDeletePost = postDialogInfo.onDeletePost
                )

                is DialogInfo.Hidden -> ShowDialogContent(onShowPost = postDialogInfo.onShowPost)
            }
        }
    }
}

@Composable
private fun GalleryDate(date: LocalDate?) {
    val locale = LocalConfiguration.current.locales[0]
    val dateFormat = remember(locale) {
        val pattern = DateFormat.getBestDateTimePattern(locale, "MMMMd")
        DateTimeFormatter.ofPattern(pattern, locale)
    }
    GallerySectionTitle(date?.format(dateFormat) ?: stringResource(R.string.gallery_undated))
}

@Composable
private fun GallerySectionTitle(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge,
        fontSize = 17.sp,
        lineHeight = 28.sp,
        modifier = Modifier.padding(top = 24.dp, bottom = 7.dp)
    )
}

@Composable
private fun PostThumbnail(
    post: PostData,
    layout: PostGridLayout,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val isAudio = post.mediaType == MediaType.AUDIO
    val isVideo = post.mediaType == MediaType.VIDEO
    val background = if (isAudio) {
        val gradient = remember(post.id, colors) {
            GradientPicker.pick(colors, post.id.hashCode())
        }
        Modifier.background(gradient)
    } else {
        Modifier.background(colors.surfaceVariant)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(layout.radius))
            .then(background)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center
    ) {
        if (isAudio) {
            AudioWaveform(compact = layout == PostGridLayout.Profile)
        } else {
            SubcomposeAsyncImage(
                model = if (isVideo) videoThumbnailRequest(post.presignedURL) else post.presignedURL,
                contentDescription = if (isVideo) null else stringResource(R.string.photo_grid_photo, post.title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = { ThumbnailError() }
            )
        }

        if (isAudio || isVideo) {
            val alignment = if (isVideo && layout == PostGridLayout.Profile) {
                Alignment.BottomEnd
            } else {
                Alignment.BottomStart
            }
            Icon(
                imageVector = if (isAudio) Icons.Filled.Mic else Icons.Filled.PlayArrow,
                contentDescription = stringResource(if (isAudio) R.string.play_audio else R.string.play_video),
                tint = Color.White,
                modifier = Modifier
                    .align(alignment)
                    .padding(9.dp)
                    .background(Color.Black.copy(alpha = 0.58f), CircleShape)
                    .padding(horizontal = 7.dp, vertical = 4.dp)
                    .size(16.dp)
            )
        }
    }
}

private val waveformHeights = floatArrayOf(
    8f, 18f, 7f, 21f, 15f, 19f, 24f, 13f, 29f, 8f, 29f,
    19f, 23f, 26f, 13f, 27f, 7f, 23f, 14f, 16f, 15f
)

@Composable
private fun AudioWaveform(compact: Boolean) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth(0.76f)
            .height(if (compact) 18.dp else 32.dp)
    ) {
        val step = size.width / waveformHeights.size
        waveformHeights.forEachIndexed { index, height ->
            val x = step * (index + 0.5f)
            val halfHeight = size.height * height / 64f
            drawLine(
                color = Color.White.copy(alpha = if (index < 14) 1f else 0.65f),
                start = Offset(x, center.y - halfHeight),
                end = Offset(x, center.y + halfHeight),
                strokeWidth = step * 0.56f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ThumbnailError() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize()
    ) {
        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.photo_grid_error),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}
