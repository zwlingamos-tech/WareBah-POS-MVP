package com.example.ui.screens.buku555

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.CreditPaymentEntity
import com.example.data.local.CustomerEntity
import com.example.ui.ProFeatureGate
import com.example.ui.components.CupertinoCategoryPillRow
import com.example.ui.components.CupertinoModalBottomSheet
import com.example.ui.components.CupertinoSearchBar
import com.example.ui.components.WareBahCard
import com.example.ui.components.cupertinoFlatButtonElevation
import com.example.ui.components.cupertinoTextFieldColors
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashContainer
import com.example.ui.theme.IosCardBorder
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosHairlineBorder
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.PriceStyleLarge
import com.example.ui.theme.PriceStyleMedium
import com.example.ui.theme.PriceStyleSmall
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOceanBlue
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoftGreenBorder
import com.example.ui.theme.WhatsAppSoftMintBg
import com.example.util.formatDateShort
import com.example.util.formatRm
import com.example.util.formatRmCompact
import com.example.util.formatTimeShort
import com.example.util.normalizeMalaysianWhatsAppNumber
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.Locale

private enum class Buku555Filter(val key: String) {
    ALL("ALL"),
    OWES("OWES"),
    SETTLED("SETTLED")
}

@Composable
fun Buku555Screen(
    customers: List<CustomerEntity>,
    totalOutstandingCreditRm: Double,
    shopName: String = "Kedai Runcit WareBah",
    isProEnabled: Boolean,
    bottomBarClearance: Dp = 0.dp,
    onRequestPro: (ProFeatureGate) -> Unit,
    onAddCustomer: (String, String, Double) -> Unit,
    onUpdateCustomer: (Long, String, String) -> Unit,
    onDeleteCustomer: (CustomerEntity) -> Unit,
    onRecordPayment: (CustomerEntity, Double) -> Unit,
    observeCustomerPayments: (Long) -> Flow<List<CreditPaymentEntity>> = { flowOf(emptyList()) },
    modifier: Modifier = Modifier
) {
    val strings = LocalWareBahStrings.current
    val context = LocalContext.current

    var showAddCustomerSheet by remember { mutableStateOf(false) }
    var paymentCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(Buku555Filter.ALL) }

    val filteredCustomers by remember(customers, searchQuery, selectedFilter) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            customers.filter { customer ->
                val matchesQuery = q.isEmpty() ||
                    customer.name.lowercase().contains(q) ||
                    customer.phoneNumber.lowercase().contains(q)
                val hasDebt = customer.balanceRm > 0.005
                val matchesFilter = when (selectedFilter) {
                    Buku555Filter.ALL -> true
                    Buku555Filter.OWES -> hasDebt
                    Buku555Filter.SETTLED -> !hasDebt
                }
                matchesQuery && matchesFilter
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(IosGroupedBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = bottomBarClearance + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total Outstanding Credit Hero Summary Card (3-row vertical Column for full-width RM amount)
            item(key = "buku555_summary_hero") {
                val formattedCredit = formatRm(totalOutstandingCreditRm)
                val creditFontSize = when {
                    formattedCredit.length <= 10 -> 34.sp
                    formattedCredit.length <= 13 -> 29.sp
                    else -> 25.sp
                }
                val creditLineHeight = when {
                    formattedCredit.length <= 10 -> 40.sp
                    formattedCredit.length <= 13 -> 35.sp
                    else -> 31.sp
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(WareBahNavy, WareBahOceanBlue)
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                        .testTag("buku555_total_credit_card")
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 1. Top row: "Total Outstanding Credit" label + icon
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.totalOutstandingCredit,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 2. Middle row: Full-width RM amount (34.sp bold tabular monospace, auto-scales for >10 chars)
                        Text(
                            text = formattedCredit,
                            style = PriceStyleLarge.copy(
                                fontSize = creditFontSize,
                                lineHeight = creditLineHeight,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // 3. Bottom row: customer count on left, white "+ Add Customer" pill on right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.activeAccountsCount(customers.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .padding(end = 12.dp)
                            )

                            Surface(
                                onClick = { showAddCustomerSheet = true },
                                shape = RoundedCornerShape(20.dp),
                                color = PureWhiteCard,
                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.85f)),
                                shadowElevation = 0.dp,
                                modifier = Modifier.testTag("buku555_add_customer_fab")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PersonAdd,
                                        contentDescription = stringResource(R.string.cd_add_customer),
                                        tint = WareBahNavy,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "+ ${strings.addCustomer}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WareBahNavy,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar
            item(key = "buku555_search_bar") {
                CupertinoSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = strings.searchCustomersHint,
                    inputTestTag = "buku555_search_input",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Filter Pills ("All", "Owes Money", "Settled")
            item(key = "buku555_filter_pills") {
                CupertinoCategoryPillRow(
                    items = Buku555Filter.entries,
                    selectedItem = selectedFilter,
                    onSelect = { selectedFilter = it },
                    labelProvider = { filter ->
                        when (filter) {
                            Buku555Filter.ALL -> strings.bukuFilterAll
                            Buku555Filter.OWES -> strings.bukuFilterOwes
                            Buku555Filter.SETTLED -> strings.bukuFilterSettled
                        }
                    },
                    keyProvider = { it.key },
                    testTagPrefix = "buku555_filter_pill"
                )
            }

            // Customer Credit Cards or Clean Empty State
            if (filteredCustomers.isEmpty()) {
                item(key = "buku555_empty_state") {
                    val isNoCustomersAtAll = customers.isEmpty()
                    WareBahCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("buku555_empty_state")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isNoCustomersAtAll) Icons.Filled.MenuBook else Icons.Filled.Search,
                                contentDescription = null,
                                tint = IosSecondaryGray,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (isNoCustomersAtAll) {
                                    strings.noCustomersYetTitle
                                } else {
                                    strings.noMatchingCustomersTitle
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isNoCustomersAtAll) {
                                    strings.noCustomersYetHint
                                } else {
                                    strings.noMatchingCustomersHint
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = IosSecondaryGray
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredCustomers,
                    key = { it.id },
                    contentType = { "customer_card" }
                ) { customer ->
                    CustomerCreditCard(
                        customer = customer,
                        isProEnabled = isProEnabled,
                        onEditCustomer = { editingCustomer = customer },
                        onRecordPayment = { paymentCustomer = customer },
                        onWhatsAppRemind = {
                            if (!isProEnabled) {
                                onRequestPro(ProFeatureGate.WHATSAPP_REMINDER)
                            } else {
                                launchWhatsAppReminder(
                                    context = context,
                                    customer = customer,
                                    message = strings.whatsappReminderMessage(
                                        customer.name,
                                        formatRmCompact(customer.balanceRm),
                                        shopName
                                    ),
                                    fallbackToastText = strings.whatsappFallbackToast,
                                    chooserTitle = strings.sendReminderChooserTitle
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    if (showAddCustomerSheet) {
        AddCustomerSheet(
            onSave = { name, phone, opening ->
                onAddCustomer(name, phone, opening)
                showAddCustomerSheet = false
            },
            onDismiss = { showAddCustomerSheet = false }
        )
    }

    editingCustomer?.let { target ->
        val payments by remember(target.id) { observeCustomerPayments(target.id) }
            .collectAsStateWithLifecycle(initialValue = emptyList())
        EditCustomerSheet(
            customer = target,
            payments = payments,
            onSave = { updatedName, updatedPhone ->
                onUpdateCustomer(target.id, updatedName, updatedPhone)
                editingCustomer = null
            },
            onDelete = {
                onDeleteCustomer(target)
                editingCustomer = null
            },
            onDismiss = { editingCustomer = null }
        )
    }

    paymentCustomer?.let { target ->
        RecordPaymentSheet(
            customer = target,
            onConfirmPayment = { amount ->
                onRecordPayment(target, amount)
                paymentCustomer = null
            },
            onDismiss = { paymentCustomer = null }
        )
    }
}

@Composable
private fun CustomerCreditCard(
    customer: CustomerEntity,
    isProEnabled: Boolean,
    onEditCustomer: () -> Unit,
    onRecordPayment: () -> Unit,
    onWhatsAppRemind: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val hasDebt = customer.balanceRm > 0.005

    WareBahCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("buku555_customer_card_${customer.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onEditCustomer)
                        .padding(vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = customer.name.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = customer.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Phone,
                                contentDescription = null,
                                tint = IosSecondaryGray,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = customer.phoneNumber,
                                style = MaterialTheme.typography.bodySmall,
                                color = IosSecondaryGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${strings.lastPurchaseLabel}: ${formatDateShort(customer.lastPurchaseAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = IosSecondaryGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Surface(
                        color = if (hasDebt) AmberWarningContainer else EmeraldCashContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (hasDebt) formatRm(customer.balanceRm) else strings.settledBadge,
                            style = PriceStyleMedium,
                            color = if (hasDebt) AmberWarning else EmeraldCash,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = onEditCustomer,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("buku555_edit_customer_${customer.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.cd_edit_customer),
                            tint = IosSecondaryGray,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRecordPayment,
                    enabled = hasDebt,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("buku555_record_payment_${customer.id}"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Payments,
                        contentDescription = stringResource(R.string.cd_record_payment),
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = strings.recordPayment,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                if (isProEnabled) {
                    Button(
                        onClick = onWhatsAppRemind,
                        enabled = hasDebt,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("buku555_whatsapp_remind_${customer.id}"),
                        shape = RoundedCornerShape(14.dp),
                        elevation = cupertinoFlatButtonElevation(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = stringResource(R.string.cd_whatsapp_remind),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = strings.whatsappRemind,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                } else {
                    Surface(
                        onClick = onWhatsAppRemind,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("buku555_whatsapp_remind_${customer.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = WhatsAppSoftMintBg,
                        border = BorderStroke(1.dp, WhatsAppSoftGreenBorder),
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .padding(end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = stringResource(R.string.cd_whatsapp_remind),
                                    tint = EmeraldCash,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.remindShort,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldCash,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = AmberWarning,
                                shadowElevation = 0.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.pro_badge_short),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp
                                        ),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordPaymentSheet(
    customer: CustomerEntity,
    onConfirmPayment: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    var amountInput by remember(customer.id) { mutableStateOf(String.format(Locale.US, "%.2f", customer.balanceRm)) }
    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0

    CupertinoModalBottomSheet(onDismiss = onDismiss) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = strings.recordPaymentTitle, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${customer.name} • ${strings.currentBalance}: ${formatRm(customer.balanceRm)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IosSecondaryGray
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val quickPresets = listOf(
                            strings.fullBalanceChip to customer.balanceRm,
                            "RM 10" to minOf(10.0, customer.balanceRm),
                            "RM 20" to minOf(20.0, customer.balanceRm),
                            "RM 50" to minOf(50.0, customer.balanceRm)
                        )
                        quickPresets.forEach { (label, value) ->
                            Surface(
                                onClick = { amountInput = String.format(Locale.US, "%.2f", value) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.height(38.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 11.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { if (it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) amountInput = it },
                        label = { Text(strings.paymentAmountLabel) },
                        prefix = { Text("RM ", style = PriceStyleMedium) },
                        textStyle = PriceStyleMedium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("record_payment_amount_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Button(
                onClick = { if (parsedAmount > 0.0) onConfirmPayment(parsedAmount) },
                enabled = parsedAmount > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("record_payment_confirm_button"),
                shape = RoundedCornerShape(14.dp),
                elevation = cupertinoFlatButtonElevation(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash)
            ) {
                Text(
                    text = "${strings.confirm} (${formatRm(minOf(parsedAmount, customer.balanceRm))})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCustomerSheet(
    onSave: (String, String, Double) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+60 ") }
    var openingBalance by remember { mutableStateOf("") }

    CupertinoModalBottomSheet(onDismiss = onDismiss) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = strings.addCustomerTitle, style = MaterialTheme.typography.headlineSmall)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.customerNameLabel) },
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_customer_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(strings.phoneNumberLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_customer_phone_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = openingBalance,
                        onValueChange = { if (it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) openingBalance = it },
                        label = { Text(strings.openingBalanceOptional) },
                        prefix = { Text("RM ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, phone, openingBalance.toDoubleOrNull() ?: 0.0)
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("add_customer_save_button"),
                shape = RoundedCornerShape(14.dp),
                elevation = cupertinoFlatButtonElevation()
            ) {
                Text(strings.save, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditCustomerSheet(
    customer: CustomerEntity,
    payments: List<CreditPaymentEntity>,
    onSave: (String, String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    var name by remember(customer.id) { mutableStateOf(customer.name) }
    var phone by remember(customer.id) { mutableStateOf(customer.phoneNumber) }
    var showRemoveConfirm by remember { mutableStateOf(false) }
    val hasDebt = customer.balanceRm > 0.005

    CupertinoModalBottomSheet(onDismiss = onDismiss) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = strings.editCustomerTitle,
                style = MaterialTheme.typography.headlineSmall
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.customerNameLabel) },
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_customer_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(strings.phoneNumberLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_customer_phone_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim(), phone.trim())
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("edit_customer_save_button"),
                shape = RoundedCornerShape(14.dp),
                elevation = cupertinoFlatButtonElevation(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WareBahNavy,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = strings.saveChanges,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Repayment History Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_repayment_history_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = WareBahNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.repaymentHistoryTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = WareBahNavy
                        )
                    }

                    if (payments.isEmpty()) {
                        Text(
                            text = strings.noRepaymentsYet,
                            style = MaterialTheme.typography.bodySmall,
                            color = IosSecondaryGray
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            payments.forEachIndexed { index, payment ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${formatDateShort(payment.timestamp)} • ${formatTimeShort(payment.timestamp)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (payment.note.isNotBlank()) {
                                            Text(
                                                text = payment.note,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = IosSecondaryGray,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        text = "+${formatRm(payment.amountRm)}",
                                        style = PriceStyleSmall,
                                        color = EmeraldCash,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (index < payments.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = IosHairlineBorder
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { showRemoveConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("edit_customer_remove_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert)
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.removeCustomer,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    if (showRemoveConfirm) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirm = false },
            containerColor = PureWhiteCard,
            title = {
                Text(
                    text = strings.removeCustomerConfirmTitle,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = if (hasDebt) {
                        strings.removeCustomerBalanceWarning(
                            customer.name,
                            formatRm(customer.balanceRm)
                        )
                    } else {
                        strings.removeCustomerZeroConfirm(customer.name)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = CrimsonAlert),
                    modifier = Modifier.testTag("confirm_remove_customer_button")
                ) {
                    Text(
                        text = strings.confirmRemove,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

private fun launchWhatsAppReminder(
    context: Context,
    customer: CustomerEntity,
    message: String,
    fallbackToastText: String,
    chooserTitle: String
) {
    val waPhone = normalizeMalaysianWhatsAppNumber(customer.phoneNumber)
    val encodedText = Uri.encode(message)
    val waUri = Uri.parse("https://wa.me/$waPhone?text=$encodedText")
    val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(waIntent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, fallbackToastText, Toast.LENGTH_SHORT).show()
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
        }
    }
}
