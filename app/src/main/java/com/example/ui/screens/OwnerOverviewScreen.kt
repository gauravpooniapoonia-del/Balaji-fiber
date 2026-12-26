package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ComplaintEntity
import com.example.data.model.CustomerEntity
import com.example.data.model.OwnerTab
import com.example.data.model.PaymentEntity
import com.example.data.model.formatDisplayDate
import com.example.data.model.formatInr
import com.example.data.model.getCustomerStatus
import com.example.data.model.getDaysRemaining
import com.example.ui.BalajiUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HeroBannerImage
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.listContentPadding
import com.example.ui.theme.BalajiTheme
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusIndigo

@Composable
fun OwnerOverviewScreen(
    state: BalajiUiState,
    onNavigateTab: (OwnerTab) -> Unit,
    onSendReminder: (CustomerEntity) -> Unit,
    onViewCustomer: (CustomerEntity) -> Unit,
    onViewInvoice: (PaymentEntity) -> Unit,
    onRecordPaymentClick: () -> Unit,
    onResetDemoData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = BalajiTheme.extendedColors
    val expiringList = state.customers
        .filter { getDaysRemaining(it.expiryDate) <= 7 }
        .sortedBy { getDaysRemaining(it.expiryDate) }

    val revenueByMode = state.payments
        .groupBy { if (it.mode.startsWith("UPI")) "UPI" else it.mode }
        .mapValues { entry -> entry.value.sumOf { it.amount } }
        .entries
        .sortedByDescending { it.value }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = listContentPadding(extraBottom = 96),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Operations Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large),
                shape = MaterialTheme.shapes.large,
                color = NavyDeep,
                shadowElevation = 4.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HeroBannerImage(
                        drawableRes = R.drawable.img_network_hub,
                        contentDescription = "Balaji Enterprises network operations hub",
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        NavyDeep.copy(alpha = 0.96f),
                                        NavyDeep.copy(alpha = 0.78f),
                                        NavyDeep.copy(alpha = 0.28f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = StatusEmerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(StatusEmerald)
                                )
                                Text(
                                    text = "Balaji Enterprises • Live NOC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = formatInr(state.totalRevenue),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "Total collected incl. ${formatInr(state.totalGstCollected)} GST",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = onRecordPaymentClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("overview_record_payment_button")
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Record Payment", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 2x2 KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        title = "Active Users",
                        value = "${state.activeCount}/${state.customers.size}",
                        subtitle = "FTTH online",
                        icon = Icons.Filled.Groups,
                        accentColor = ext.emeraldText,
                        accentBg = ext.emeraldBg,
                        onClick = { onNavigateTab(OwnerTab.CUSTOMERS) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "Expiring ≤7d",
                        value = "${state.expiringSoonCount + state.expiredCount}",
                        subtitle = "${state.expiredCount} expired",
                        icon = Icons.Filled.WarningAmber,
                        accentColor = ext.amberText,
                        accentBg = ext.amberBg,
                        onClick = { onNavigateTab(OwnerTab.CUSTOMERS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        title = "GST Collected",
                        value = formatInr(state.totalGstCollected),
                        subtitle = "18% slab",
                        icon = Icons.Filled.CurrencyRupee,
                        accentColor = ext.blueText,
                        accentBg = ext.blueBg,
                        onClick = { onNavigateTab(OwnerTab.PAYMENTS) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "Open Tickets",
                        value = state.openTicketCount.toString(),
                        subtitle = "${state.pendingDocCount} pending KYC",
                        icon = Icons.Filled.SupportAgent,
                        accentColor = ext.roseText,
                        accentBg = ext.roseBg,
                        onClick = { onNavigateTab(OwnerTab.COMPLAINTS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Expiry Radar (7-day reminders)
        item {
            SectionHeader(
                title = "Expiry Radar (≤7 Days)",
                actionLabel = "All Users",
                onActionClick = { onNavigateTab(OwnerTab.CUSTOMERS) }
            )
        }
        if (expiringList.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No upcoming expiries",
                    subtitle = "All subscriber lines have more than 7 days remaining.",
                    icon = Icons.Filled.NotificationsActive
                )
            }
        } else {
            items(expiringList, key = { it.id }) { customer ->
                val days = getDaysRemaining(customer.expiryDate)
                val status = getCustomerStatus(customer.expiryDate)
                Surface(
                    onClick = { onViewCustomer(customer) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (days < 0) ext.roseBorder else ext.amberBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = customer.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatusBadge(status = status)
                            }
                            Text(
                                text = "${customer.planName} • ${
                                    if (days < 0) "Expired ${-days}d ago" else "Due in ${days}d"
                                }",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (customer.lastReminderSent != null) {
                                Text(
                                    text = "Reminded on ${formatDisplayDate(customer.lastReminderSent)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.emeraldText
                                )
                            }
                        }
                        Surface(
                            onClick = { onSendReminder(customer) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("remind_${customer.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Send,
                                    contentDescription = "Send expiry reminder to ${customer.name}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Remind",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Collection Breakdown Canvas Chart
        if (revenueByMode.isNotEmpty()) {
            item {
                val maxVal = revenueByMode.maxOf { it.value }.coerceAtLeast(1)
                val barColors = listOf(StatusBlue, StatusEmerald, StatusIndigo, StatusAmber, StatusCyan)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Collection by Payment Mode",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        revenueByMode.forEachIndexed { idx, entry ->
                            val fraction = entry.value.toFloat() / maxVal.toFloat()
                            val barColor = barColors[idx % barColors.size]
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = entry.key,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = formatInr(entry.value),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                ) {
                                    drawRoundRect(
                                        color = trackColor,
                                        size = Size(size.width, size.height),
                                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                                    )
                                    drawRoundRect(
                                        color = barColor,
                                        size = Size(size.width * fraction.coerceIn(0.04f, 1f), size.height),
                                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Transactions
        item {
            SectionHeader(
                title = "Recent Payments",
                actionLabel = "Ledger",
                onActionClick = { onNavigateTab(OwnerTab.PAYMENTS) }
            )
        }
        items(state.payments.take(3), key = { "ov-${it.id}" }) { payment ->
            Surface(
                onClick = { onViewInvoice(payment) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = payment.customerName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${payment.planName} • ${payment.mode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatInr(payment.amount),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ext.emeraldText
                    )
                }
            }
        }

        // Local Storage & Reset Demo Data
        item {
            OutlinedButton(
                onClick = onResetDemoData,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_demo_data_button")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reset Sample ISP Data", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
