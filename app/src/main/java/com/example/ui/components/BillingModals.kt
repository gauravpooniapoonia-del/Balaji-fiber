package com.example.ui.components

import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BILLING_CYCLES
import com.example.data.model.COMPANY_ADDRESS
import com.example.data.model.COMPANY_GSTIN
import com.example.data.model.COMPANY_NAME
import com.example.data.model.COMPANY_PHONE
import com.example.data.model.CustomerEntity
import com.example.data.model.PAYMENT_MODES
import com.example.data.model.PLAN_TIERS
import com.example.data.model.PaymentEntity
import com.example.data.model.PlanTier
import com.example.data.model.addMonthsToDate
import com.example.data.model.buildInvoiceShareText
import com.example.data.model.calculatePlanPricing
import com.example.data.model.findBillingCycle
import com.example.data.model.formatDisplayDate
import com.example.data.model.formatInr
import com.example.ui.theme.BalajiTheme
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NavyDeep

@Composable
fun CheckoutModal(
    customer: CustomerEntity,
    initialPlan: PlanTier,
    initialCycleId: String,
    onDismiss: () -> Unit,
    onConfirmPayment: (planId: String, cycleId: String, paymentMode: String) -> Unit
) {
    val ext = BalajiTheme.extendedColors
    var selectedCycleId by remember { mutableStateOf(initialCycleId) }
    var selectedMode by remember { mutableStateOf(PAYMENT_MODES.first()) }
    val pricing = calculatePlanPricing(initialPlan, selectedCycleId)
    val cycle = findBillingCycle(selectedCycleId)
    val projectedExpiry = addMonthsToDate(customer.expiryDate, cycle.months)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Checkout & Recharge", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${initialPlan.name} • ${customer.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close checkout")
                    }
                }

                Text("Billing Cycle", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BILLING_CYCLES) { c ->
                        FilterChip(
                            selected = selectedCycleId == c.id,
                            onClick = { selectedCycleId = c.id },
                            label = { Text("${c.label} (${c.badge})") },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        InfoKeyValueRow("Plan Base (${cycle.months} mo)", formatInr(pricing.rawBase), mono = true)
                        if (pricing.discountAmount > 0) {
                            InfoKeyValueRow(
                                "Cycle Discount",
                                "-${formatInr(pricing.discountAmount)}",
                                mono = true,
                                highlightColor = ext.emeraldText
                            )
                        }
                        InfoKeyValueRow("Taxable Value", formatInr(pricing.baseAfterDiscount), mono = true)
                        InfoKeyValueRow("GST (18%)", formatInr(pricing.gstAmount), mono = true)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        InfoKeyValueRow(
                            "Total Payable",
                            formatInr(pricing.total),
                            mono = true,
                            highlightColor = MaterialTheme.colorScheme.primary
                        )
                        InfoKeyValueRow(
                            "New Valid Until",
                            formatDisplayDate(projectedExpiry),
                            mono = true,
                            highlightColor = ext.emeraldText
                        )
                    }
                }

                Text("Payment Mode", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PAYMENT_MODES) { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Button(
                    onClick = { onConfirmPayment(initialPlan.id, selectedCycleId, selectedMode) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_checkout_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Pay ${formatInr(pricing.total)} Now",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun RecordPaymentModal(
    customers: List<CustomerEntity>,
    onDismiss: () -> Unit,
    onRecord: (customer: CustomerEntity, planId: String, cycleId: String, mode: String) -> Unit
) {
    if (customers.isEmpty()) {
        onDismiss()
        return
    }
    var selectedCustomer by remember { mutableStateOf(customers.first()) }
    var selectedPlan by remember {
        mutableStateOf(PLAN_TIERS.firstOrNull { it.id == selectedCustomer.planId } ?: PLAN_TIERS[1])
    }
    var selectedCycleId by remember { mutableStateOf(selectedCustomer.billingCycle) }
    var selectedMode by remember { mutableStateOf("Cash") }
    val pricing = calculatePlanPricing(selectedPlan, selectedCycleId)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Record Collection", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close record payment")
                    }
                }

                Text("Subscriber", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(customers, key = { it.id }) { c ->
                        FilterChip(
                            selected = selectedCustomer.id == c.id,
                            onClick = {
                                selectedCustomer = c
                                selectedPlan = PLAN_TIERS.firstOrNull { it.id == c.planId } ?: PLAN_TIERS[1]
                                selectedCycleId = c.billingCycle
                            },
                            label = { Text(c.name.substringBefore(" ")) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Text("Plan Tier", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PLAN_TIERS, key = { it.id }) { p ->
                        FilterChip(
                            selected = selectedPlan.id == p.id,
                            onClick = { selectedPlan = p },
                            label = { Text(p.speedLabel) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Text("Cycle & Mode", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BILLING_CYCLES) { c ->
                        FilterChip(
                            selected = selectedCycleId == c.id,
                            onClick = { selectedCycleId = c.id },
                            label = { Text(c.label) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PAYMENT_MODES) { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        InfoKeyValueRow("Base Amount", formatInr(pricing.baseAfterDiscount), mono = true)
                        InfoKeyValueRow("GST (18%)", formatInr(pricing.gstAmount), mono = true)
                        InfoKeyValueRow(
                            "Total Receipt",
                            formatInr(pricing.total),
                            mono = true,
                            highlightColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Button(
                    onClick = { onRecord(selectedCustomer, selectedPlan.id, selectedCycleId, selectedMode) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_recorded_payment_button")
                ) {
                    Text("Save Payment (${formatInr(pricing.total)})", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun InvoiceModal(
    payment: PaymentEntity,
    customer: CustomerEntity?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cgst = payment.gstAmount / 2
    val sgst = payment.gstAmount - cgst

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                // Navy Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyDeep)
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = CyanAccent)
                                Text(
                                    text = COMPANY_NAME,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Filled.Close, contentDescription = "Close invoice", tint = Color.White)
                            }
                        }
                        Text(
                            text = "GST TAX INVOICE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanAccent
                        )
                        Text(
                            text = COMPANY_ADDRESS,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "GSTIN: $COMPANY_GSTIN • $COMPANY_PHONE",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("INVOICE NO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(payment.id, style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono))
                        }
                        StatusBadge(status = payment.status)
                    }

                    HorizontalDivider()

                    InfoKeyValueRow("Billed To", payment.customerName)
                    InfoKeyValueRow("Customer ID", payment.customerId, mono = true)
                    InfoKeyValueRow("Date", formatDisplayDate(payment.date))
                    if (customer != null) {
                        InfoKeyValueRow("ONT ID", customer.ontId, mono = true)
                    }
                    InfoKeyValueRow("Payment Mode", payment.mode)

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${payment.planName} (${payment.billingCycle})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            InfoKeyValueRow("Taxable Value", formatInr(payment.baseAmount), mono = true)
                            InfoKeyValueRow("CGST (9%)", formatInr(cgst), mono = true)
                            InfoKeyValueRow("SGST (9%)", formatInr(sgst), mono = true)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            InfoKeyValueRow(
                                "Grand Total",
                                formatInr(payment.amount),
                                mono = true,
                                highlightColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Tax Invoice ${payment.id} — $COMPANY_NAME")
                                    putExtra(Intent.EXTRA_TEXT, buildInvoiceShareText(payment, customer))
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share GST Invoice"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_invoice_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share")
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Done")
                        }
                    }
                }
            }
        }
    }
}
