package com.project.momentum.presentation.settings.ui

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.FormButton
import com.project.momentum.presentation.common.theme.MomentumTheme
import com.project.momentum.presentation.common.theme.PhonePreviews

internal enum class SubscriptionOption(
    @StringRes val title: Int,
    @StringRes val price: Int,
    @StringRes val monthlyPrice: Int? = null
) {
    Month(R.string.settings_premium_one_month, R.string.settings_premium_one_month_cost),
    Quarter(
        R.string.settings_premium_three_month,
        R.string.settings_premium_three_month_cost,
        R.string.settings_premium_three_month_cost_per_month
    ),
    Year(
        R.string.settings_premium_one_year,
        R.string.settings_premium_one_year_cost,
        R.string.settings_premium_one_year_cost_per_month
    )
}

@Composable
fun SettingsPremiumScreenRoot(onBackClick: () -> Unit) {
    val context = LocalContext.current
    SettingsPremiumScreen(
        onBackClick = onBackClick,
        onBuyClick = {
            Toast.makeText(context, R.string.settings_payment_unavailable, Toast.LENGTH_SHORT).show()
        }
    )
}

@Composable
internal fun SettingsPremiumScreen(
    onBackClick: () -> Unit,
    onBuyClick: (SubscriptionOption) -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(SubscriptionOption.Month) }

    SettingsLayout(R.string.settings_subscription, onBackClick) {
        Spacer(Modifier.height(13.dp))
        PremiumTitle()
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
        SettingsHeading(R.string.settings_premium_included)
        Spacer(Modifier.height(6.dp))
        PremiumFeatures()
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
        SettingsHeading(R.string.settings_premium_duration)
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            SubscriptionOption.entries.forEach { option ->
                SubscriptionOptionCard(
                    option = option,
                    selected = selected == option,
                    onClick = { selected = option }
                )
            }
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.form_section_spacing)))
        FormButton(
            text = stringResource(R.string.settings_buy_for, stringResource(selected.price)),
            onClick = { onBuyClick(selected) }
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun PremiumTitle() {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(
            Modifier.width(5.dp).fillMaxHeight()
                .background(MaterialTheme.colorScheme.tertiary, CircleShape)
        )
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp, lineHeight = 28.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.settings_section_premium),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, lineHeight = 52.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PremiumFeatures() {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(22.dp))
            .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp)
    ) {
        listOf(
            R.string.settings_premium_feature_voice,
            R.string.settings_premium_feature_no_limits,
            R.string.settings_premium_feature_friends,
            R.string.settings_premium_feature_no_ads,
            R.string.settings_premium_feature_cloud
        ).forEach { feature ->
            Row(
                modifier = Modifier.heightIn(min = 34.dp),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = stringResource(feature),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun SubscriptionOptionCard(
    option: SubscriptionOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp)
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 61.dp)
            .selectionCard(selected, 16.dp)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(start = 16.dp, end = 21.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (selected) {
            Box(
                modifier = Modifier.size(22.dp).background(colors.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, null, Modifier.size(16.dp), tint = colors.onPrimary)
            }
        } else {
            Spacer(Modifier.size(22.dp).border(2.dp, colors.outline, CircleShape))
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(option.title), style = style, color = colors.onSurface)
            option.monthlyPrice?.let {
                Text(
                    text = stringResource(it),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = colors.onSurfaceVariant
                )
            }
        }
        Text(
            text = stringResource(option.price),
            style = style.copy(fontWeight = FontWeight.Bold),
            color = colors.onSurface
        )
    }
}

@PhonePreviews
@Composable
private fun SettingsPremiumScreenPreview() {
    MomentumTheme {
        SettingsPremiumScreen(onBackClick = {}, onBuyClick = {})
    }
}
