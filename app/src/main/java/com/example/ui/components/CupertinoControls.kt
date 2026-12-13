package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DeepSlateInk
import com.example.ui.theme.IosCardBorder
import com.example.ui.theme.IosDragHandleGray
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosHairlineBorder
import com.example.ui.theme.IosPillBorder
import com.example.ui.theme.IosSearchBarFill
import com.example.ui.theme.IosSearchFill
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.IosSegmentedTrack
import com.example.ui.theme.IosSwitchGreen
import com.example.ui.theme.IosSwitchOffTrack
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOceanBlue
import kotlinx.coroutines.launch

val CupertinoSheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
val WareBahCardShape = RoundedCornerShape(18.dp)

@Composable
fun WareBahCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = WareBahCardShape,
    containerColor: Color = PureWhiteCard,
    border: BorderStroke = BorderStroke(1.dp, IosCardBorder),
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = border,
        shadowElevation = shadowElevation,
        content = content
    )
}

@Composable
fun WareBahCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: RoundedCornerShape = WareBahCardShape,
    containerColor: Color = PureWhiteCard,
    border: BorderStroke = BorderStroke(1.dp, IosCardBorder),
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = border,
        shadowElevation = shadowElevation,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CupertinoModalBottomSheet(
    onDismiss: () -> Unit,
    containerColor: Color = IosGroupedBackground,
    content: @Composable ColumnScope.(dismissSheet: () -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    var isDismissing by remember { mutableStateOf(false) }

    val dismissWithSpring: () -> Unit = {
        if (!isDismissing) {
            isDismissing = true
            coroutineScope.launch {
                try {
                    sheetState.hide()
                } finally {
                    onDismiss()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = CupertinoSheetShape,
        containerColor = containerColor,
        dragHandle = { CupertinoDragHandle() }
    ) {
        var entered by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { entered = true }

        val contentScale by animateFloatAsState(
            targetValue = if (entered) 1f else 0.985f,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessMedium
            ),
            label = "sheet_content_scale"
        )
        val contentAlpha by animateFloatAsState(
            targetValue = if (entered) 1f else 0.86f,
            animationSpec = tween(durationMillis = 160),
            label = "sheet_content_alpha"
        )
        val contentOffsetY by animateDpAsState(
            targetValue = if (entered) 0.dp else 10.dp,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessMedium
            ),
            label = "sheet_content_offset"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                    alpha = contentAlpha
                    translationY = contentOffsetY.toPx()
                }
        ) {
            content(dismissWithSpring)
        }
    }
}

@Composable
fun cupertinoFlatButtonElevation(): ButtonElevation = ButtonDefaults.buttonElevation(
    defaultElevation = 0.dp,
    pressedElevation = 0.dp,
    focusedElevation = 0.dp,
    hoveredElevation = 0.dp,
    disabledElevation = 0.dp
)

@Composable
fun cupertinoTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = PureWhiteCard,
    unfocusedContainerColor = IosSearchFill,
    disabledContainerColor = IosSearchFill.copy(alpha = 0.65f),
    focusedBorderColor = WareBahOceanBlue,
    unfocusedBorderColor = IosHairlineBorder,
    disabledBorderColor = IosHairlineBorder.copy(alpha = 0.7f),
    focusedLabelColor = WareBahOceanBlue,
    unfocusedLabelColor = IosSecondaryGray,
    cursorColor = WareBahOceanBlue
)

@Composable
fun CupertinoDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(4.5.dp)
                .clip(CircleShape)
                .background(IosDragHandleGray)
        )
    }
}

@Composable
fun CupertinoSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    inputTestTag: String? = null
) {
    Surface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = IosSearchBarFill,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = IosSecondaryGray,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = IosSecondaryGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = DeepSlateInk),
                    cursorBrush = SolidColor(WareBahOceanBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier)
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = IosSecondaryGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CupertinoSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeTrackColor: Color = IosSwitchGreen
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) activeTrackColor else IosSwitchOffTrack,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cupertino_switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cupertino_switch_thumb"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(51.dp)
                .height(31.dp)
                .clip(CircleShape)
                .background(if (enabled) trackColor else trackColor.copy(alpha = 0.5f)),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(27.dp)
                    .shadow(elevation = 2.dp, shape = CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(PureWhiteCard)
            )
        }
    }
}

data class SegmentedOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null,
    val activeColor: Color = WareBahNavy,
    val testTag: String? = null
)

@Composable
fun <T> CupertinoSegmentedControl(
    options: List<SegmentedOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = IosSegmentedTrack,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option.value == selectedValue
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) PureWhiteCard else Color.Transparent,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "segment_bg"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (isSelected) option.activeColor else IosSecondaryGray,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "segment_fg"
                )

                Surface(
                    onClick = { onSelect(option.value) },
                    shape = RoundedCornerShape(9.5.dp),
                    color = bgColor,
                    shadowElevation = if (isSelected) 1.5.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(if (option.testTag != null) Modifier.testTag(option.testTag) else Modifier)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (option.icon != null) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = fgColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = fgColor,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun <T> CupertinoCategoryPillRow(
    items: List<T>,
    selectedItem: T,
    onSelect: (T) -> Unit,
    labelProvider: (T) -> String,
    keyProvider: (T) -> String,
    modifier: Modifier = Modifier,
    testTagPrefix: String? = null
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(items, key = { keyProvider(it) }) { item ->
            val isSelected = item == selectedItem
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) WareBahNavy else PureWhiteCard,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "pill_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else DeepSlateInk,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "pill_fg"
            )

            Surface(
                onClick = { onSelect(item) },
                shape = CircleShape,
                color = containerColor,
                border = if (isSelected) null else BorderStroke(1.dp, IosPillBorder),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .height(38.dp)
                    .then(
                        if (testTagPrefix != null) {
                            Modifier.testTag("${testTagPrefix}_${keyProvider(item).lowercase()}")
                        } else {
                            Modifier
                        }
                    )
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(item),
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
