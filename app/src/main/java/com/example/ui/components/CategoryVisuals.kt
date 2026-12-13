package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductCategory
import com.example.ui.ProFeatureGate
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.theme.CatDrinksBg
import com.example.ui.theme.CatDrinksFg
import com.example.ui.theme.CatFreshBg
import com.example.ui.theme.CatFreshFg
import com.example.ui.theme.CatHouseholdBg
import com.example.ui.theme.CatHouseholdFg
import com.example.ui.theme.CatPantryBg
import com.example.ui.theme.CatPantryFg
import com.example.ui.theme.CatSnacksBg
import com.example.ui.theme.CatSnacksFg
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOnOrangeContainer
import com.example.ui.theme.WareBahOrange
import com.example.ui.theme.WareBahOrangeContainer
import com.example.ui.theme.WareBahSkyContainer

data class CategoryVisual(
    val icon: ImageVector,
    val fgColor: Color,
    val bgColor: Color
)

fun categoryVisualFor(categoryKey: String): CategoryVisual {
    return when (ProductCategory.fromKey(categoryKey)) {
        ProductCategory.DRINKS -> CategoryVisual(Icons.Filled.LocalDrink, CatDrinksFg, CatDrinksBg)
        ProductCategory.PANTRY -> CategoryVisual(Icons.Filled.Kitchen, CatPantryFg, CatPantryBg)
        ProductCategory.FRESH_DAIRY -> CategoryVisual(Icons.Filled.Egg, CatFreshFg, CatFreshBg)
        ProductCategory.SNACKS -> CategoryVisual(Icons.Filled.Cookie, CatSnacksFg, CatSnacksBg)
        ProductCategory.HOUSEHOLD -> CategoryVisual(Icons.Filled.CleaningServices, CatHouseholdFg, CatHouseholdBg)
        ProductCategory.ALL -> CategoryVisual(Icons.Filled.Storefront, WareBahNavy, WareBahSkyContainer)
    }
}

@Composable
fun ProMiniBadge(
    modifier: Modifier = Modifier,
    locked: Boolean = true
) {
    Surface(
        modifier = modifier.wrapContentWidth(),
        color = WareBahOrangeContainer,
        shape = CircleShape,
        border = BorderStroke(0.5.dp, WareBahOrange.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = WareBahOnOrangeContainer,
                    modifier = Modifier.size(10.dp)
                )
            }
            Text(
                text = "PRO",
                style = MaterialTheme.typography.labelSmall,
                color = WareBahOnOrangeContainer,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProUpgradePromptSheet(
    feature: ProFeatureGate,
    onDismiss: () -> Unit,
    onActivateBetaPilot: () -> Unit,
    onViewFullPlan: () -> Unit
) {
    val strings = LocalWareBahStrings.current

    val featureHighlight = when (feature) {
        ProFeatureGate.LOW_STOCK_ALERTS -> strings.proFeatureLowStockDesc
        ProFeatureGate.WHATSAPP_REMINDER -> strings.proFeatureWhatsAppDesc
        ProFeatureGate.CARTON_CONVERTER -> strings.proFeatureCartonDesc
        ProFeatureGate.EXPIRY_ALERTS -> strings.proFeatureExpiryDesc
        ProFeatureGate.OWNER_PIN_PROFIT -> strings.proFeatureAuditPinDesc
        ProFeatureGate.AUDIT_HISTORY -> strings.proFeatureAuditHistoryDesc
    }

    CupertinoModalBottomSheet(onDismiss = onDismiss) { dismissSheet ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(WareBahOrangeContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = WareBahOrange,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = strings.proFeatureSheetTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = featureHighlight,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = strings.proFeatureSheetSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onActivateBetaPilot,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pro_sheet_activate_beta_button"),
                shape = RoundedCornerShape(14.dp),
                elevation = cupertinoFlatButtonElevation(),
                colors = ButtonDefaults.buttonColors(containerColor = WareBahOrange)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.activateBetaNow,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    dismissSheet()
                    onViewFullPlan()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pro_sheet_view_plan_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(text = strings.viewPlanDetails, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
