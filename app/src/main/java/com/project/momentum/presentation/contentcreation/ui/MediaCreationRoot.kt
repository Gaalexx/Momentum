package com.project.momentum.presentation.contentcreation.ui

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.mainTopBarHeight
import com.project.momentum.presentation.contentcreation.models.ContentCreationMode
import com.project.momentum.presentation.contentcreation.models.MediaTypeToSend
import com.project.momentum.presentation.contentcreation.permissions.rememberCapturePermissions
import com.project.momentum.presentation.contentcreation.ui.assets.CreationModeSwitcher
import com.project.momentum.presentation.contentcreation.ui.assets.CreationModeSwitcherHeight
import com.project.momentum.presentation.contentcreation.ui.assets.MediaCreationPreviewCard
import com.project.momentum.presentation.contentcreation.ui.assets.MomentsSwipeIndicator
import com.project.momentum.presentation.contentcreation.ui.assets.RecordingControls
import com.project.momentum.presentation.contentcreation.ui.assets.SendMediaPreview
import com.project.momentum.presentation.contentcreation.ui.assets.ShutterInset
import com.project.momentum.presentation.contentcreation.ui.assets.ShutterSize
import com.project.momentum.presentation.contentcreation.viewmodel.CameraEvent
import com.project.momentum.presentation.contentcreation.viewmodel.ContentCreationViewModel
import com.project.momentum.presentation.contentcreation.viewmodel.MediaDraft
import com.project.momentum.presentation.contentcreation.viewmodel.MediaInputViewModel
import com.project.momentum.presentation.posts.viewmodel.PostsViewModel

private val CaptureControlsHeight = CreationModeSwitcherHeight + ShutterSize + 36.dp

@Composable
internal fun MediaCreationRoot(
    viewModel: MediaInputViewModel,
    postsViewModel: PostsViewModel,
    uploadViewModel: ContentCreationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissions = rememberCapturePermissions()
    val camera = state.contentCreationMode == ContentCreationMode.Camera
    val enabled = if (camera) permissions.camera else permissions.microphone
    var stream by remember { mutableStateOf<PreviewView?>(null) }
    var hasFlash by remember { mutableStateOf(false) }
    var frozenFrame by remember { mutableStateOf<Bitmap?>(null) }

    fun openSettings() {
        val uri = Uri.fromParts("package", context.packageName, null)
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
    }

    fun onEvent(event: CameraEvent) {
        val current = viewModel.state.value
        val stopping = current.isRecording && (event == CameraEvent.StopRecording ||
            (event == CameraEvent.ReleaseShutter && !current.isLocked))
        if (camera && stopping) {
            frozenFrame = stream?.bitmap
        }
        viewModel.onEvent(event)
        if (event == CameraEvent.FlipCamera) {
            hasFlash = viewModel.controller.cameraInfo?.hasFlashUnit() == true
        }
    }

    LaunchedEffect(state.captureFailed) {
        if (state.captureFailed) {
            frozenFrame = null
            Toast.makeText(context, R.string.capture_failed, Toast.LENGTH_SHORT).show()
            viewModel.onEvent(CameraEvent.ErrorShown)
        }
    }
    BackHandler(enabled = state.isRecording) { onEvent(CameraEvent.StopRecording) }
    LifecycleResumeEffect(viewModel) {
        onPauseOrDispose { viewModel.onEvent(CameraEvent.StopRecording) }
    }

    MediaComposer(
        draft = state.draft,
        frozenFrame = frozenFrame.takeIf { camera && enabled },
        uploadViewModel = uploadViewModel,
        postsViewModel = postsViewModel,
        onClose = {
            frozenFrame = if (stream == null) state.draft?.photo ?: frozenFrame else null
            viewModel.onEvent(CameraEvent.ClosePreview)
        },
        captureCard = { modifier ->
            MediaCreationPreviewCard(
                state = state, hasPermission = enabled,
                controller = viewModel.controller,
                onOpenSettings = ::openSettings,
                onStreamChanged = { view ->
                    stream = view
                    hasFlash = view?.controller?.cameraInfo?.hasFlashUnit() == true
                    if (view != null && viewModel.state.value.draft == null) frozenFrame = null
                },
                modifier = modifier
            )
        },
        captureControls = { modifier, gap ->
            Column(
                modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(gap))
                CreationModeSwitcher(state.contentCreationMode, !state.busy) {
                    onEvent(CameraEvent.ChangeMode(it))
                }
                Spacer(Modifier.height(gap - ShutterInset))
                RecordingControls(
                    state = state,
                    enabled = state.isRecording || (enabled && !state.busy && (!camera || stream != null)),
                    hasFlash = hasFlash,
                    onEvent = ::onEvent,
                    onMissingMic = ::openSettings,
                    hasMicrophone = permissions.microphone
                )
                if (!state.busy) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        MomentsSwipeIndicator()
                    }
                }
            }
        }
    )
}

@Composable
internal fun DeviceMediaPreview(
    uri: Uri,
    mediaType: MediaTypeToSend,
    onClose: () -> Unit,
    uploadViewModel: ContentCreationViewModel = hiltViewModel(key = "device-media"),
    postsViewModel: PostsViewModel = hiltViewModel()
) {
    MediaComposer(
        draft = MediaDraft(mediaType, uri),
        uploadViewModel = uploadViewModel,
        postsViewModel = postsViewModel,
        onClose = onClose,
        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(top = mainTopBarHeight())
    )
}

@Composable
private fun MediaComposer(
    draft: MediaDraft?,
    uploadViewModel: ContentCreationViewModel,
    postsViewModel: PostsViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    frozenFrame: Bitmap? = null,
    captureCard: @Composable (Modifier) -> Unit = {},
    captureControls: @Composable (Modifier, Dp) -> Unit = { _, _ -> }
) {
    val upload by uploadViewModel.state.collectAsStateWithLifecycle()
    val reviewing = draft != null
    val transition by animateFloatAsState(
        targetValue = if (reviewing) 1f else 0f,
        animationSpec = tween(220), label = "Media frame"
    )
    BoxWithConstraints(modifier.fillMaxSize().imePadding()) {
        val margin = dimensionResource(R.dimen.screen_horizontal_padding)
        val maxSide = dimensionResource(R.dimen.form_max_width)
        val gap = (maxHeight * 0.025f).coerceIn(8.dp, 24.dp)
        val top = gap / 2
        val captureSide = minOf(
            (maxWidth - 16.dp).coerceAtLeast(0.dp),
            (maxHeight - CaptureControlsHeight - top - gap * 2).coerceAtLeast(ShutterSize),
            maxHeight * 0.58f
        )
        val previewSide = minOf((maxWidth - margin * 2).coerceAtLeast(0.dp), maxHeight * 0.48f, maxSide)
        val side = lerp(captureSide, previewSide, transition)
        val panel = Modifier.heightIn(min = (maxHeight - side - top).coerceAtLeast(0.dp))
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(top))
            Box(
                Modifier.size(side).clip(RoundedCornerShape(10)),
                contentAlignment = Alignment.Center
            ) {
                if (draft?.photo != null) {
                    Image(
                        bitmap = draft.photo.asImageBitmap(),
                        contentDescription = stringResource(R.string.gallery_photo),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (draft?.uri == null) {
                    captureCard(Modifier.fillMaxSize())
                    if (frozenFrame != null) {
                        Image(
                            frozenFrame.asImageBitmap(), null,
                            Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                        )
                    }
                } else {
                    SendMediaPreview(
                        uri = draft.uri, type = draft.type, waveform = draft.waveform,
                        frozenFrame = frozenFrame, modifier = Modifier.fillMaxSize()
                    )
                }
            }
            AnimatedContent(
                targetState = reviewing,
                modifier = Modifier.fillMaxWidth(),
                transitionSpec = {
                    (fadeIn(tween(160, delayMillis = 55)) +
                        slideInVertically(tween(200)) { it / 14 }) togetherWith fadeOut(tween(90))
                },
                label = "Media controls"
            ) { showSend ->
                if (!showSend) {
                    captureControls(panel, gap)
                } else if (draft != null) {
                    SendPanel(
                        draft = draft, upload = upload, modifier = panel,
                        vm = uploadViewModel, postsViewModel = postsViewModel,
                        onClose = onClose
                    )
                }
            }
        }
    }
}
