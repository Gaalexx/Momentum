package com.project.momentum.presentation.contentcreation.ui.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.project.momentum.R
import com.project.momentum.presentation.common.theme.MomentumTheme

@Composable
fun LockBubble(
    modifier: Modifier = Modifier, progress: () -> Float
) {

    val dynamicProperties = rememberLottieDynamicProperties(
        rememberLottieDynamicProperty(
            property = LottieProperty.COLOR,
            value = MaterialTheme.colorScheme.onSurface.toArgb(),
            keyPath = arrayOf("**")
        ), rememberLottieDynamicProperty(
            property = LottieProperty.STROKE_COLOR,
            value = MaterialTheme.colorScheme.onSurface.toArgb(),
            keyPath = arrayOf("**")
        )
    )

    Box(
        modifier = modifier
            .clip(
                CircleShape
            )
            .background(color = MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center
    ) {

        val composition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(R.raw.lock)
        )
        LottieAnimation(
            composition = composition,
            progress = progress,
            dynamicProperties = dynamicProperties,
        )
    }
}


@Preview
@Composable
private fun LockBubblePreview() = MomentumTheme {
    LockBubble(modifier = Modifier.size(100.dp), { 0.25f })
}
