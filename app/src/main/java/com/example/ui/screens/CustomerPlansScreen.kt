package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BILLING_CYCLES
import com.example.data.model.CustomerEntity
import com.example.data.model.PLAN_TIERS
import com.example.data.model.PlanTier
import com.example.data.model.calculatePlanPricing
import com.example.data.model.formatInr
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.listContentPadding
import com.example.ui.theme.BalajiTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SaffronAmber

@Composable
fun CustomerPlansScreen(
    customer: CustomerEntity,
    onSelectPlan: (PlanTier, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = BalajiTheme.extendedColors
    var selectedCycleId by remember(customer.billingCycle) { mutableStateOf(customer.billingCycle) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = listContentPadding(extraBottom = 96),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Fiber Broadband Plans",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Unlimited FTTH speeds with zero hidden charges • +18% GST applies",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Billing Cycle Selector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BILLING_CYCLES.forEach { cycle ->
                        val isSelected = selectedCycleId == cycle.id
                        val bg by animateColorAsState(
                            if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            animationSpec = spring(),
                            label = "cycleBg"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .clickable { selectedCycleId = cycle.id }
                                .testTag("cycle_${cycle.id.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = cycle.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = cycle.badge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (cycle.discount > 0) ext.emeraldText else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Plan Cards
        items(PLAN_TIERS, key = { it.id }) { tier ->
            val pricing = calculatePlanPricing(tier, selectedCycleId)
            val isCurrent = customer.planId == tier.id
            val borderColor = when {
                tier.popular -> MaterialTheme.colorScheme.primary
                isCurrent -> ext.emeraldBorder
                else -> MaterialTheme.colorScheme.outlineVariant
            }
            val borderWidth = if (tier.popular) 2.dp else 1.dp

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(borderWidth, borderColor),
                tonalElevation = if (tier.popular) 2.dp else 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Badges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = tier.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${tier.speedLabel} • ${tier.dataLimit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (tier.popular) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = SaffronAmber,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "Popular",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            } else if (isCurrent) {
                                Surface(
                                    color = ext.emeraldBg,
                                    border = BorderStroke(1.dp, ext.emeraldBorder),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "Current",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.emeraldText,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Price Row
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatInr(pricing.effectiveMonthly),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/mo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        if (pricing.discountAmount > 0) {
                            Spacer(Modifier.width(4.dp))
                            Surface(
                                color = ext.emeraldBg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(bottom = 3.dp)
                            ) {
                                Text(
                                    text = "Save ${formatInr(pricing.discountAmount)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.emeraldText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Breakdown Strip
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            InfoKeyValueRow(
                                label = "Base (${pricing.months} mo)",
                                value = formatInr(pricing.baseAfterDiscount),
                                mono = true
                            )
                            InfoKeyValueRow(
                                label = "GST (18%)",
                                value = formatInr(pricing.gstAmount),
                                mono = true
                            )
                            InfoKeyValueRow(
                                label = "Payable Total",
                                value = formatInr(pricing.total),
                                mono = true,
                                highlightColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Perks
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        tier.perks.forEach { perk ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = ext.emeraldText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = perk,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // CTA
                    if (isCurrent) {
                        OutlinedButton(
                            onClick = { onSelectPlan(tier, selectedCycleId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("select_plan_${tier.id}"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Renew Current Plan", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = { onSelectPlan(tier, selectedCycleId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("select_plan_${tier.id}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Choose ${tier.speedLabel}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
