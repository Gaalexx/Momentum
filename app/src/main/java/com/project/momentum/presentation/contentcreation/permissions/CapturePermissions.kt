package com.project.momentum.presentation.contentcreation.permissions

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

internal data class CapturePermissions(val camera: Boolean, val microphone: Boolean)

@Composable
internal fun rememberCapturePermissions(): CapturePermissions {
    val context = LocalContext.current
    fun granted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun current() = CapturePermissions(
        camera = granted(Manifest.permission.CAMERA),
        microphone = granted(Manifest.permission.RECORD_AUDIO)
    )

    var permissions by remember { mutableStateOf(current()) }
    var requested by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions = current() }

    LaunchedEffect(Unit) {
        if (!requested) {
            requested = true
            val missing = listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                .filterNot(::granted)
            if (missing.isNotEmpty()) launcher.launch(missing.toTypedArray())
        }
    }
    LifecycleResumeEffect(context) {
        permissions = current()
        onPauseOrDispose { }
    }
    return permissions
}
