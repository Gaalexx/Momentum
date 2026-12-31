package com.project.momentum.presentation.auth.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.FormButton
import com.project.momentum.presentation.common.assets.FormButtonStyle
import com.project.momentum.presentation.common.theme.AuthScreenStyle
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews

@Composable
fun WelcomeScreen(
    onRegister: () -> Unit,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
) = AuthScreenStyle {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val viewportHeight = maxHeight
        val collageWidth = minOf(
            (maxWidth - 24.dp).coerceAtLeast(1.dp),
            viewportHeight * 0.51f,
            366.dp,
        )
        Column(
            modifier = Modifier
                .widthIn(max = 390.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(
                    top = (viewportHeight * 0.072f).coerceIn(16.dp, 57.dp),
                    bottom = (viewportHeight * 0.064f).coerceIn(16.dp, 51.dp),
                ),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                WelcomeBrand()
                Spacer(Modifier.height(19.dp))
                WelcomeCollage(collageWidth)
                Spacer(Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .semantics(mergeDescendants = true) {},
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.welcome_tagline),
                        modifier = Modifier
                            .heightIn(min = 33.dp)
                            .wrapContentHeight(),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.welcome_tagline_detail),
                        modifier = Modifier
                            .heightIn(min = 30.dp)
                            .wrapContentHeight(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.screen_horizontal_padding))
                    .padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FormButton(
                    text = stringResource(R.string.welcome_register),
                    onClick = onRegister,
                )
                FormButton(
                    text = stringResource(R.string.welcome_login),
                    style = FormButtonStyle.Secondary,
                    onClick = onLogin,
                )
            }
        }
    }
}

@Composable
private fun WelcomeBrand() {
    Row(
        modifier = Modifier
            .heightIn(min = 70.dp)
            .padding(horizontal = 16.dp)
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.auth_momentum_mark),
            contentDescription = null,
            modifier = Modifier.size(45.dp, 24.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.app_name),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = MaterialTheme.typography.displaySmall.fontSize),
        )
    }
}

@Composable
private fun WelcomeCollage(width: Dp) {
    val unit = width / 366f
    Box(Modifier.size(width, unit * 315), contentAlignment = AbsoluteAlignment.TopLeft) {
        Icon(
            painter = painterResource(R.drawable.welcome_hearts),
            tint = MaterialTheme.colorScheme.primary,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
        WelcomePhoto(
            image = R.drawable.welcome_voice,
            modifier = Modifier
                .absoluteOffset(unit * 186, unit * 22)
                .size(unit * 153, unit * 190),
            angle = 10f,
            radius = unit * 37,
        )
        WelcomePhoto(
            image = R.drawable.welcome_friends,
            modifier = Modifier
                .absoluteOffset(unit * 25, unit * 135)
                .size(unit * 205, unit * 151),
            angle = -9f,
            radius = unit * 34,
        )
    }
}

@Composable
private fun WelcomePhoto(@DrawableRes image: Int, modifier: Modifier, angle: Float, radius: Dp) {
    Image(
        painter = painterResource(image),
        contentDescription = null,
        modifier = modifier
            .rotate(angle)
            .clip(RoundedCornerShape(radius)),
        contentScale = ContentScale.Crop,
    )
}

@PhonePreviews
@Composable
private fun WelcomeScreenPreview() {
    MomentumTheme {
        WelcomeScreen(onRegister = {}, onLogin = {})
    }
}
