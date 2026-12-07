package com.project.momentum.presentation.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.project.momentum.R
import com.project.momentum.presentation.common.assets.BackCircleButton
import com.project.momentum.presentation.common.assets.BuyButton
import com.project.momentum.presentation.common.assets.PremiumFeatureItem
import com.project.momentum.presentation.common.assets.SubscriptionOptionCard
import com.project.momentum.presentation.common.theme.AppTextStyles
import com.project.momentum.presentation.common.theme.MomentumTheme

data class SubscriptionOption(
    val title: String,
    val price: String,
    val month_cost: String,
)
@Composable
fun SettingsPremiumScreen(
    onBackClick: () -> Unit,
    onBuyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDuration by remember { mutableStateOf("Месяц") }

    val subscriptionOptions = listOf(
        SubscriptionOption(
            title = stringResource(R.string.settings_premium_one_month),
            price = stringResource(R.string.settings_premium_one_month_cost),
            month_cost = "",
        ),
        SubscriptionOption(
            title = stringResource(R.string.settings_premium_three_month),
            price = stringResource(R.string.settings_premium_three_month_cost),
            month_cost = stringResource(R.string.settings_premium_three_month_cost_per_month),
        ),
        SubscriptionOption(
            title = stringResource(R.string.settings_premium_one_year),
            price = stringResource(R.string.settings_premium_one_year_cost),
            month_cost = stringResource(R.string.settings_premium_one_year_cost_per_month),
        )
    )

    val isSmallScreen = LocalWindowInfo.current.containerDpSize.height < 700.dp

    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        // Верхняя панель с заголовком
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            BackCircleButton(
                onClick = onBackClick
            )

            Text(
                text = stringResource(R.string.settings_section_premium),
                style = AppTextStyles.Headlines,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.align(Alignment.Center)
            )
        }

//        if (!isSmallScreen) Spacer(modifier = Modifier.height(50.dp))

        Column(
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // Заголовок Premium
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = AppTextStyles.MainText,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(end = 4.dp)
                )

                Text(
                    text = stringResource(R.string.settings_premium_title),
                    style = AppTextStyles.MainText,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(end = 4.dp)
                )

                // Описание
                Text(
                    text = stringResource(R.string.settings_premium_description_1),
                    style = AppTextStyles.MainText,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                // Описание
                Text(
                    text = stringResource(R.string.settings_premium_description_2),
                    style = AppTextStyles.MainText,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

            // Список преимуществ
            PremiumFeatureItem(
                text = stringResource(R.string.settings_premium_feature_voice),
                icon = Icons.Default.Mic
            )

            PremiumFeatureItem(
                text = stringResource(R.string.settings_premium_feature_no_limits),
                icon = Icons.Default.AllInclusive
            )

            PremiumFeatureItem(
                text = stringResource(R.string.settings_premium_feature_friends),
                icon = Icons.Default.People
            )

            PremiumFeatureItem(
                text = stringResource(R.string.settings_premium_feature_no_ads),
                icon = Icons.Default.AdsClick
            )

            PremiumFeatureItem(
                text = stringResource(R.string.settings_premium_feature_cloud),
                icon = Icons.Default.Cloud
            )

            // Длительность подписки
            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.settings_premium_duration),
                    style = AppTextStyles.MainText,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 24.dp)
                )


            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subscriptionOptions.forEach { option ->
                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        SubscriptionOptionCard(
                            option = option,
                            isSelected = selectedDuration == option.title,
                            onSelect = { selectedDuration = option.title }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))


            BuyButton(
                modifier = Modifier,
                onBuyClick
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun SettingsPremiumScreenPreview() {
    MomentumTheme {
        SettingsPremiumScreen(
            onBackClick = {},
            onBuyClick = {}
        )
    }
}
