package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.AppNotification
import com.example.data.model.BILLING_CYCLES
import com.example.data.model.COMPLAINT_CATEGORIES
import com.example.data.model.ComplaintEntity
import com.example.data.model.CustomerEntity
import com.example.data.model.DOC_TYPES
import com.example.data.model.DocumentEntity
import com.example.data.model.NotificationKind
import com.example.data.model.PLAN_TIERS
import com.example.data.model.PaymentEntity
import com.example.data.model.formatDisplayDate
import com.example.data.model.formatInr
import com.example.data.model.getCustomerStatus
import com.example.ui.theme.BalajiTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.StatusEmerald

@Composable
fun AddCustomerModal(
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        phone: String,
        email: String,
        address: String,
        planId: String,
        cycleId: String,
        routerMac: String,
        ontId: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var routerMac by remember { mutableStateOf("") }
    var ontId by remember { mutableStateOf("") }
    var selectedPlanId by remember { mutableStateOf("fiber-100") }
    var selectedCycleId by remember { mutableStateOf("Monthly") }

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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("New FTTH Subscriber", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close add customer")
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_customer_name")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Number *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_customer_phone")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Installation Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Plan Tier", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PLAN_TIERS, key = { it.id }) { p ->
                        FilterChip(
                            selected = selectedPlanId == p.id,
                            onClick = { selectedPlanId = p.id },
                            label = { Text(p.speedLabel) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Text("Billing Cycle", style = MaterialTheme.typography.labelLarge)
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
                OutlinedTextField(
                    value = ontId,
                    onValueChange = { ontId = it },
                    label = { Text("ONT Serial ID (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = routerMac,
                    onValueChange = { routerMac = it },
                    label = { Text("Router MAC (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onCreate(name, phone, email, address, selectedPlanId, selectedCycleId, routerMac, ontId)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_customer_button")
                ) {
                    Text("Activate Connection", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun CustomerDetailModal(
    customer: CustomerEntity,
    payments: List<PaymentEntity>,
    complaints: List<ComplaintEntity>,
    onDismiss: () -> Unit,
    onSendReminder: () -> Unit,
    onPreviewPortal: () -> Unit
) {
    val status = getCustomerStatus(customer.expiryDate)
    val cPayments = payments.filter { it.customerId == customer.id }
    val cTickets = complaints.filter { it.customerId == customer.id }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(customer.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${customer.id} • ${customer.phone}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(status = status)
                }

                InfoKeyValueRow("Plan", "${customer.planName} (${customer.billingCycle})")
                InfoKeyValueRow("Valid Until", formatDisplayDate(customer.expiryDate), mono = true)
                InfoKeyValueRow("ONT Serial", customer.ontId, mono = true)
                InfoKeyValueRow("Router MAC", customer.routerMac, mono = true)
                InfoKeyValueRow("Total Paid", formatInr(cPayments.sumOf { it.amount }), mono = true)
                InfoKeyValueRow("Tickets", "${cTickets.size} total (${cTickets.count { it.status != "Resolved" }} open)")
                Text(
                    text = customer.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSendReminder,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Remind")
                    }
                    Button(
                        onClick = onPreviewPortal,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("User View")
                    }
                }
            }
        }
    }
}

@Composable
fun RaiseComplaintModal(
    customer: CustomerEntity,
    onDismiss: () -> Unit,
    onSubmit: (category: String, priority: String, description: String) -> Unit
) {
    var category by remember { mutableStateOf(COMPLAINT_CATEGORIES.first()) }
    var priority by remember { mutableStateOf("Normal") }
    var description by remember { mutableStateOf("") }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Raise Support Ticket", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${customer.name} • ${customer.ontId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close complaint dialog")
                    }
                }

                Text("Issue Category", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(COMPLAINT_CATEGORIES) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Text("Priority", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Normal", "Urgent").forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe the issue *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("complaint_desc_input")
                )

                Button(
                    onClick = { onSubmit(category, priority, description) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_complaint_button")
                ) {
                    Text("Submit Ticket", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ResolveComplaintModal(
    complaint: ComplaintEntity,
    onDismiss: () -> Unit,
    onSave: (newStatus: String, remarks: String) -> Unit
) {
    var status by remember { mutableStateOf(complaint.status) }
    var remarks by remember { mutableStateOf(complaint.remarks) }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Update Ticket ${complaint.id}", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${complaint.customerName} • ${complaint.category}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Open", "In Progress", "Resolved")) { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Technician Remarks") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("ticket_remarks_input")
                )

                Button(
                    onClick = { onSave(status, remarks) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_ticket_update_button")
                ) {
                    Text("Save Update", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun AddDocumentModal(
    customers: List<CustomerEntity>,
    defaultCustomerId: String,
    onDismiss: () -> Unit,
    onUpload: (customer: CustomerEntity, docType: String, docNumber: String, fileName: String, uri: String?) -> Unit
) {
    if (customers.isEmpty()) {
        onDismiss()
        return
    }
    var selectedCustomer by remember {
        mutableStateOf(customers.firstOrNull { it.id == defaultCustomerId } ?: customers.first())
    }
    var selectedType by remember { mutableStateOf(DOC_TYPES.first()) }
    var docNumber by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            if (fileName.isBlank()) {
                fileName = "kyc_${selectedType.lowercase().replace(" ", "_")}.jpg"
            }
        }
    }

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
                    Text("Upload KYC Document", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close upload dialog")
                    }
                }

                Text("Subscriber", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(customers, key = { it.id }) { c ->
                        FilterChip(
                            selected = selectedCustomer.id == c.id,
                            onClick = { selectedCustomer = c },
                            label = { Text(c.name.substringBefore(" ")) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Text("Document Type", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DOC_TYPES) { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = docNumber,
                    onValueChange = { docNumber = it },
                    label = { Text("Document ID / Number *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("kyc_number_input")
                )

                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text("File Label (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pick_kyc_image_button")
                ) {
                    Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (pickedUri != null) "Image Attached ✓" else "Attach Photo from Gallery")
                }

                Button(
                    onClick = {
                        onUpload(selectedCustomer, selectedType, docNumber, fileName, pickedUri?.toString())
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_kyc_button")
                ) {
                    Text("Save KYC Document", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun PreviewDocumentModal(
    document: DocumentEntity,
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onUpdateStatus: (String) -> Unit
) {
    val ext = BalajiTheme.extendedColors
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
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(document.docType, style = MaterialTheme.typography.titleLarge)
                    StatusBadge(status = document.status)
                }
                InfoKeyValueRow("Subscriber", document.customerName)
                InfoKeyValueRow("Customer ID", document.customerId, mono = true)
                InfoKeyValueRow("Document No", document.docNumber, mono = true)
                InfoKeyValueRow("File Name", document.fileName)
                InfoKeyValueRow("Uploaded", formatDisplayDate(document.uploadedDate))

                if (!document.attachmentUri.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(document.attachmentUri),
                        contentDescription = "Attached KYC image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                }

                if (isOwner) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onUpdateStatus("Verified") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusEmerald,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Verify")
                        }
                        OutlinedButton(
                            onClick = { onUpdateStatus("Rejected") },
                            border = BorderStroke(1.dp, ext.roseBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.roseText),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Reject")
                        }
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onActionClick: (AppNotification) -> Unit
) {
    val ext = BalajiTheme.extendedColors
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Alerts & Reminders (${notifications.size})",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (notifications.isEmpty()) {
                EmptyStateView(
                    title = "You're all caught up!",
                    subtitle = "No expiring plans, urgent tickets, or pending KYC reviews."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        val accent = when (item.kind) {
                            NotificationKind.EXPIRED, NotificationKind.URGENT_TICKET -> ext.roseText
                            NotificationKind.EXPIRING_SOON, NotificationKind.PENDING_KYC -> ext.amberText
                        }
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onActionClick(item) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(item.actionLabel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
