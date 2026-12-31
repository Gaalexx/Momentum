package com.project.momentum.presentation.auth.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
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
        val sideArtworkMaxWidth = maxWidth - 320.dp
        val wide = maxWidth > maxHeight && sideArtworkMaxWidth >= 96.dp
        val compact = maxHeight < 600.dp || maxWidth < 360.dp
        val gap = if (compact) 8.dp else 16.dp
        val columnWidth = dimensionResource(R.dimen.form_max_width)
        Row(
            modifier = Modifier.widthIn(max = if (wide) columnWidth * 2 else columnWidth).fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (wide) {
                WelcomeCollage(Modifier.widthIn(max = sideArtworkMaxWidth).padding(gap))
            }
            Column(
                modifier = Modifier.weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = gap),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WelcomeBrand(compact)
                if (!wide) {
                    WelcomeCollage(Modifier.weight(1f, fill = false).padding(horizontal = 12.dp))
                }
                WelcomeTagline(compact, Modifier.padding(horizontal = 16.dp, vertical = gap))
                Column(
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.screen_horizontal_padding)),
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
}

@Composable
private fun WelcomeBrand(compact: Boolean) {
    val style = MaterialTheme.typography.displaySmall
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.auth_momentum_mark),
            contentDescription = null,
            modifier = if (compact) Modifier.size(34.dp, 18.dp) else Modifier.size(45.dp, 24.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.app_name),
            color = MaterialTheme.colorScheme.onSurface,
            style = style.copy(lineHeight = 1.2.em),
            textAlign = TextAlign.Center,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(
                minFontSize = 14.sp,
                maxFontSize = if (compact) 34.sp else style.fontSize,
            ),
        )
    }
}

@Composable
private fun WelcomeTagline(compact: Boolean, modifier: Modifier = Modifier) {
    val typography = MaterialTheme.typography
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.welcome_tagline),
            color = MaterialTheme.colorScheme.onSurface,
            style = typography.headlineSmall.copy(
                fontSize = if (compact) 18.sp else typography.headlineSmall.fontSize,
                lineHeight = 1.3.em,
                lineBreak = LineBreak.Heading,
            ),
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.welcome_tagline_detail),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = if (compact) typography.bodyMedium else typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun WelcomeCollage(modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        // All photo coordinates use the same viewport as welcome_hearts.xml.
        val unit = minOf(maxWidth / 366, maxHeight / 315, 1.dp)
        if (unit > 0.dp) WelcomeArtwork(unit)
    }
}

@Composable
private fun WelcomeArtwork(unit: Dp) {
    Box(Modifier.size(unit * 366, unit * 315), contentAlignment = AbsoluteAlignment.TopLeft) {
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
@Preview(name = "Landscape", locale = "ru", widthDp = 480, heightDp = 320, fontScale = 1.3f, showSystemUi = true)
@Preview(name = "Large text", locale = "ru", widthDp = 360, heightDp = 640, fontScale = 1.6f)
@Composable
private fun WelcomeScreenPreview() {
    MomentumTheme {
        WelcomeScreen(onRegister = {}, onLogin = {})
    }
}
