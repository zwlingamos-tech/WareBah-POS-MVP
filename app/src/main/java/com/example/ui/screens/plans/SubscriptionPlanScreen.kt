package com.example.ui.screens.plans

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CupertinoSwitch
import com.example.ui.components.WareBahCard
import com.example.ui.components.cupertinoFlatButtonElevation
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashContainer
import com.example.ui.theme.IosCardBorder
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosHairlineBorder
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.LiquidGlassRimBottom
import com.example.ui.theme.LiquidGlassTopBarBottom
import com.example.ui.theme.LiquidGlassTopBarTop
import com.example.ui.theme.PriceStyleLarge
import com.example.ui.theme.ProGold
import com.example.ui.theme.ProGoldContainer
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOceanBlue
import com.example.ui.theme.WareBahOnOrangeContainer
import com.example.ui.theme.WareBahOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionPlanScreen(
    isProEnabled: Boolean,
    onTogglePro: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalWareBahStrings.current

    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = IosGroupedBackground,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                LiquidGlassTopBarTop,
                                LiquidGlassTopBarBottom
                            )
                        )
                    )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        title = {
                            Text(
                                text = strings.planScreenTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("plans_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = WareBahNavy
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        LiquidGlassRimBottom.copy(alpha = 0.45f),
                                        Color.White.copy(alpha = 0.85f),
                                        LiquidGlassRimBottom.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 2.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = WareBahNavy.copy(alpha = 0.14f),
                        spotColor = WareBahNavy.copy(alpha = 0.14f)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(WareBahNavy, WareBahOceanBlue)))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = ProGoldContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = if (isProEnabled) strings.badgePro else strings.badgeFree,
                            style = MaterialTheme.typography.labelMedium,
                            color = WareBahOnOrangeContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.planHeroHeadline,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = strings.planHeroSubhead,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // 1-Tap 14-Day Free Beta Pilot Toggle Card (Classic iOS Green CupertinoSwitch)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("beta_pilot_toggle_card"),
                shape = RoundedCornerShape(18.dp),
                color = if (isProEnabled) EmeraldCashContainer else ProGoldContainer,
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (isProEnabled) EmeraldCash.copy(alpha = 0.45f) else ProGold.copy(alpha = 0.45f)
                ),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = if (isProEnabled) EmeraldCash else ProGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = strings.betaPilotCardTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isProEnabled) EmeraldCash else Color(0xFF92400E)
                                )
                                Text(
                                    text = strings.betaPilotCardSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isProEnabled) EmeraldCash.copy(alpha = 0.9f) else Color(0xFF92400E)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        CupertinoSwitch(
                            checked = isProEnabled,
                            onCheckedChange = onTogglePro,
                            modifier = Modifier.testTag("beta_pilot_switch")
                        )
                    }

                    Button(
                        onClick = { onTogglePro(!isProEnabled) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("beta_pilot_toggle_button"),
                        shape = RoundedCornerShape(14.dp),
                        elevation = cupertinoFlatButtonElevation(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isProEnabled) EmeraldCash else WareBahOrange
                        )
                    ) {
                        Text(
                            text = if (isProEnabled) strings.betaPilotActiveLabel else strings.betaPilotInactiveLabel,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Free Tier Card
            PlanComparisonCard(
                title = strings.freeTierTitle,
                price = strings.freeTierPrice,
                subtitle = null,
                isCurrent = !isProEnabled,
                isHighlighted = false,
                features = listOf(
                    strings.freeFeatureScanner,
                    strings.freeFeatureManualPrice,
                    strings.freeFeatureOfflineStock,
                    strings.freeFeatureSalesSummary
                ),
                onClick = { if (isProEnabled) onTogglePro(false) },
                modifier = Modifier.testTag("plan_card_free")
            )

            // Pro Plan Card
            PlanComparisonCard(
                title = strings.proTierTitle,
                price = strings.proTierPrice,
                subtitle = strings.proTierNote,
                isCurrent = isProEnabled,
                isHighlighted = true,
                features = listOf(
                    strings.proFeatureLowStockDesc,
                    strings.proFeatureWhatsAppDesc,
                    strings.proFeatureCartonDesc,
                    strings.proFeatureExpiryDesc,
                    strings.proFeatureAuditPinDesc
                ),
                onClick = { if (!isProEnabled) onTogglePro(true) },
                modifier = Modifier.testTag("plan_card_pro")
            )
        }
    }
}

@Composable
private fun PlanComparisonCard(
    title: String,
    price: String,
    subtitle: String?,
    isCurrent: Boolean,
    isHighlighted: Boolean,
    features: List<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalWareBahStrings.current

    WareBahCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        border = BorderStroke(
            width = if (isCurrent) 1.5.dp else 1.dp,
            color = when {
                isCurrent -> WareBahNavy
                isHighlighted -> ProGold.copy(alpha = 0.5f)
                else -> IosCardBorder
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (isCurrent) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = strings.currentPlanBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = WareBahNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = price,
                style = PriceStyleLarge,
                color = if (isHighlighted) WareBahNavy else MaterialTheme.colorScheme.onSurface
            )

            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = IosSecondaryGray
                )
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = IosHairlineBorder,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            features.forEach { feature ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (isHighlighted) EmeraldCash else WareBahNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
