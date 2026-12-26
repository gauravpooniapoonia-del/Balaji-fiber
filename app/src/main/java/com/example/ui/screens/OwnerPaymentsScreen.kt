package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PaymentEntity
import com.example.data.model.formatDisplayDate
import com.example.data.model.formatInr
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusBadge
import com.example.ui.components.listContentPadding
import com.example.ui.theme.BalajiTheme
import com.example.ui.theme.JetBrainsMono

@Composable
fun OwnerPaymentsScreen(
    payments: List<PaymentEntity>,
    onRecordPaymentClick: () -> Unit,
    onViewInvoiceClick: (PaymentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = BalajiTheme.extendedColors
    var modeFilter by remember { mutableStateOf("All") }
    val modeOptions = listOf("All", "UPI", "Cash", "Card", "Net Banking")

    val filtered = remember(payments, modeFilter) {
        if (modeFilter == "All") payments
        else payments.filter { it.mode.contains(modeFilter, ignoreCase = true) }
    }
    val totalCollected = filtered.sumOf { it.amount }
    val gstCollected = filtered.sumOf { it.gstAmount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = listContentPadding(extraBottom = 96),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Billing Ledger",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "GST tax invoices & collections",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onRecordPaymentClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("record_payment_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Record", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    title = "Collected",
                    value = formatInr(totalCollected),
                    subtitle = "${filtered.size} invoices",
                    icon = Icons.Filled.CurrencyRupee,
                    accentColor = ext.emeraldText,
                    accentBg = ext.emeraldBg,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "GST (18%)",
                    value = formatInr(gstCollected),
                    subtitle = "CGST + SGST",
                    icon = Icons.Filled.ReceiptLong,
                    accentColor = ext.blueText,
                    accentBg = ext.blueBg,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(modeOptions) { mode ->
                    FilterChip(
                        selected = modeFilter == mode,
                        onClick = { modeFilter = mode },
                        label = { Text(mode) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No transactions",
                    subtitle = "No payments match this filter yet.",
                    icon = Icons.Filled.ReceiptLong
                )
            }
        } else {
            items(filtered, key = { it.id }) { payment ->
                Surface(
                    onClick = { onViewInvoiceClick(payment) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ledger_txn_${payment.id}"),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ext.emeraldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = ext.emeraldText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = payment.customerName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${payment.planName} • ${payment.billingCycle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = "${payment.id} • ${formatDisplayDate(payment.date)} • ${payment.mode}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatInr(payment.amount),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusBadge(status = payment.status)
                        }
                    }
                }
            }
        }
    }
}
