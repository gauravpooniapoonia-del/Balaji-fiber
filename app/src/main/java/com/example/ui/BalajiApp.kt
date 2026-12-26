package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CustomerEntity
import com.example.data.model.CustomerTab
import com.example.data.model.DocumentEntity
import com.example.data.model.NotificationKind
import com.example.data.model.OwnerTab
import com.example.data.model.PaymentEntity
import com.example.data.model.PlanTier
import com.example.data.model.RoleMode
import com.example.data.model.ComplaintEntity
import com.example.data.model.findPlanTier
import com.example.ui.components.AddCustomerModal
import com.example.ui.components.AddDocumentModal
import com.example.ui.components.BalajiTopBar
import com.example.ui.components.CheckoutModal
import com.example.ui.components.CustomerDetailModal
import com.example.ui.components.InvoiceModal
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PreviewDocumentModal
import com.example.ui.components.RaiseComplaintModal
import com.example.ui.components.RecordPaymentModal
import com.example.ui.components.ResolveComplaintModal
import com.example.ui.screens.CustomerComplaintsScreen
import com.example.ui.screens.CustomerDashboardScreen
import com.example.ui.screens.CustomerPlansScreen
import com.example.ui.screens.CustomerProfileScreen
import com.example.ui.screens.OwnerComplaintsScreen
import com.example.ui.screens.OwnerCustomersScreen
import com.example.ui.screens.OwnerDocumentsScreen
import com.example.ui.screens.OwnerOverviewScreen
import com.example.ui.screens.OwnerPaymentsScreen
import com.example.ui.theme.BalajiTheme

private data class NavItemData(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun BalajiApp(viewModel: BalajiViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val ext = BalajiTheme.extendedColors

    // Modal states
    var checkoutRequest by remember { mutableStateOf<Pair<PlanTier, String>?>(null) }
    var invoicePayment by remember { mutableStateOf<PaymentEntity?>(null) }
    var showAddCustomer by remember { mutableStateOf(false) }
    var viewCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var showRecordPayment by remember { mutableStateOf(false) }
    var showRaiseComplaint by remember { mutableStateOf(false) }
    var resolveComplaint by remember { mutableStateOf<ComplaintEntity?>(null) }
    var showAddDocument by remember { mutableStateOf(false) }
    var previewDocument by remember { mutableStateOf<DocumentEntity?>(null) }
    var showNotifications by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.toast.collect { toast ->
            snackbarHostState.showSnackbar(toast.message)
        }
    }

    // Back navigation from secondary tabs to Home/Overview
    BackHandler(
        enabled = (state.role == RoleMode.CUSTOMER && state.customerTab != CustomerTab.DASHBOARD) ||
            (state.role == RoleMode.OWNER && state.ownerTab != OwnerTab.OVERVIEW)
    ) {
        if (state.role == RoleMode.CUSTOMER) viewModel.setCustomerTab(CustomerTab.DASHBOARD)
        else viewModel.setOwnerTab(OwnerTab.OVERVIEW)
    }

    val customerNavItems = remember {
        listOf(
            NavItemData(CustomerTab.DASHBOARD.label, Icons.Filled.Home, Icons.Outlined.Home, "nav_cust_home"),
            NavItemData(CustomerTab.PLANS.label, Icons.Filled.Speed, Icons.Outlined.Speed, "nav_cust_plans"),
            NavItemData(CustomerTab.COMPLAINTS.label, Icons.Filled.SupportAgent, Icons.Outlined.SupportAgent, "nav_cust_support"),
            NavItemData(CustomerTab.PROFILE.label, Icons.Filled.Person, Icons.Outlined.Person, "nav_cust_profile")
        )
    }
    val ownerNavItems = remember {
        listOf(
            NavItemData(OwnerTab.OVERVIEW.label, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_own_overview"),
            NavItemData(OwnerTab.CUSTOMERS.label, Icons.Filled.Groups, Icons.Outlined.Groups, "nav_own_users"),
            NavItemData(OwnerTab.PAYMENTS.label, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_own_billing"),
            NavItemData(OwnerTab.DOCUMENTS.label, Icons.Filled.Badge, Icons.Outlined.Badge, "nav_own_kyc"),
            NavItemData(OwnerTab.COMPLAINTS.label, Icons.Filled.SupportAgent, Icons.Outlined.SupportAgent, "nav_own_tickets")
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                BalajiTopBar(
                    role = state.role,
                    notificationCount = state.visibleNotifications.size,
                    onRoleChange = viewModel::setRole,
                    onBellClick = { showNotifications = true }
                )
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ext.heroNavy,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        if (state.role == RoleMode.CUSTOMER) {
                            CustomerTab.entries.forEachIndexed { idx, tab ->
                                val item = customerNavItems[idx]
                                val selected = state.customerTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.setCustomerTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        } else {
                            OwnerTab.entries.forEachIndexed { idx, tab ->
                                val item = ownerNavItems[idx]
                                val selected = state.ownerTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.setOwnerTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag(item.tag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        if (state.role == RoleMode.CUSTOMER) {
                            CustomerTab.entries.forEachIndexed { idx, tab ->
                                val item = customerNavItems[idx]
                                val selected = state.customerTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.setCustomerTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) }
                                )
                            }
                        } else {
                            OwnerTab.entries.forEachIndexed { idx, tab ->
                                val item = ownerNavItems[idx]
                                val selected = state.ownerTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.setOwnerTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (state.isLoading || state.activeCustomer == null) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        val contentModifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 880.dp)
                        val activeCustomer = state.activeCustomer!!

                        if (state.role == RoleMode.CUSTOMER) {
                            when (state.customerTab) {
                                CustomerTab.DASHBOARD -> CustomerDashboardScreen(
                                    customer = activeCustomer,
                                    payments = state.payments,
                                    complaints = state.complaints,
                                    onRenewClick = { tier, cycle -> checkoutRequest = tier to cycle },
                                    onViewPlansClick = { viewModel.setCustomerTab(CustomerTab.PLANS) },
                                    onRaiseTicketClick = { showRaiseComplaint = true },
                                    onViewInvoiceClick = { invoicePayment = it },
                                    onViewAllTicketsClick = { viewModel.setCustomerTab(CustomerTab.COMPLAINTS) },
                                    modifier = contentModifier
                                )
                                CustomerTab.PLANS -> CustomerPlansScreen(
                                    customer = activeCustomer,
                                    onSelectPlan = { tier, cycle -> checkoutRequest = tier to cycle },
                                    modifier = contentModifier
                                )
                                CustomerTab.COMPLAINTS -> CustomerComplaintsScreen(
                                    customer = activeCustomer,
                                    complaints = state.complaints,
                                    onRaiseTicketClick = { showRaiseComplaint = true },
                                    modifier = contentModifier
                                )
                                CustomerTab.PROFILE -> CustomerProfileScreen(
                                    customer = activeCustomer,
                                    allCustomers = state.customers,
                                    documents = state.documents,
                                    onSwitchCustomer = viewModel::selectActiveCustomer,
                                    onUploadDocClick = { showAddDocument = true },
                                    onPreviewDocClick = { previewDocument = it },
                                    modifier = contentModifier
                                )
                            }
                        } else {
                            when (state.ownerTab) {
                                OwnerTab.OVERVIEW -> OwnerOverviewScreen(
                                    state = state,
                                    onNavigateTab = viewModel::setOwnerTab,
                                    onSendReminder = viewModel::sendExpiryReminder,
                                    onViewCustomer = { viewCustomer = it },
                                    onViewInvoice = { invoicePayment = it },
                                    onRecordPaymentClick = { showRecordPayment = true },
                                    onResetDemoData = viewModel::resetDemoData,
                                    modifier = contentModifier
                                )
                                OwnerTab.CUSTOMERS -> OwnerCustomersScreen(
                                    customers = state.customers,
                                    onAddCustomerClick = { showAddCustomer = true },
                                    onViewCustomerClick = { viewCustomer = it },
                                    onSendReminderClick = viewModel::sendExpiryReminder,
                                    modifier = contentModifier
                                )
                                OwnerTab.PAYMENTS -> OwnerPaymentsScreen(
                                    payments = state.payments,
                                    onRecordPaymentClick = { showRecordPayment = true },
                                    onViewInvoiceClick = { invoicePayment = it },
                                    modifier = contentModifier
                                )
                                OwnerTab.DOCUMENTS -> OwnerDocumentsScreen(
                                    documents = state.documents,
                                    onAddDocumentClick = { showAddDocument = true },
                                    onPreviewDocumentClick = { previewDocument = it },
                                    onUpdateStatus = viewModel::updateDocumentStatus,
                                    modifier = contentModifier
                                )
                                OwnerTab.COMPLAINTS -> OwnerComplaintsScreen(
                                    complaints = state.complaints,
                                    onResolveClick = { resolveComplaint = it },
                                    modifier = contentModifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Active Modals
    val activeCustomer = state.activeCustomer
    checkoutRequest?.let { (tier, cycleId) ->
        if (activeCustomer != null) {
            CheckoutModal(
                customer = activeCustomer,
                initialPlan = tier,
                initialCycleId = cycleId,
                onDismiss = { checkoutRequest = null },
                onConfirmPayment = { planId, cycle, mode ->
                    viewModel.renewOrSwitchPlan(activeCustomer, planId, cycle, mode) { payment ->
                        checkoutRequest = null
                        invoicePayment = payment
                    }
                }
            )
        }
    }

    invoicePayment?.let { payment ->
        InvoiceModal(
            payment = payment,
            customer = state.customers.firstOrNull { it.id == payment.customerId },
            onDismiss = { invoicePayment = null }
        )
    }

    if (showAddCustomer) {
        AddCustomerModal(
            onDismiss = { showAddCustomer = false },
            onCreate = { name, phone, email, address, planId, cycleId, mac, ont ->
                viewModel.addCustomer(name, phone, email, address, planId, cycleId, mac, ont) {
                    showAddCustomer = false
                }
            }
        )
    }

    viewCustomer?.let { c ->
        val latest = state.customers.firstOrNull { it.id == c.id } ?: c
        CustomerDetailModal(
            customer = latest,
            payments = state.payments,
            complaints = state.complaints,
            onDismiss = { viewCustomer = null },
            onSendReminder = { viewModel.sendExpiryReminder(latest) },
            onPreviewPortal = {
                viewCustomer = null
                viewModel.previewAsCustomer(latest.id)
            }
        )
    }

    if (showRecordPayment) {
        RecordPaymentModal(
            customers = state.customers,
            onDismiss = { showRecordPayment = false },
            onRecord = { cust, planId, cycleId, mode ->
                viewModel.renewOrSwitchPlan(cust, planId, cycleId, mode) { payment ->
                    showRecordPayment = false
                    invoicePayment = payment
                }
            }
        )
    }

    if (showRaiseComplaint && activeCustomer != null) {
        RaiseComplaintModal(
            customer = activeCustomer,
            onDismiss = { showRaiseComplaint = false },
            onSubmit = { cat, priority, desc ->
                viewModel.raiseComplaint(activeCustomer, cat, priority, desc) {
                    showRaiseComplaint = false
                }
            }
        )
    }

    resolveComplaint?.let { ticket ->
        ResolveComplaintModal(
            complaint = ticket,
            onDismiss = { resolveComplaint = null },
            onSave = { status, remarks ->
                viewModel.updateComplaintStatus(ticket, status, remarks) {
                    resolveComplaint = null
                }
            }
        )
    }

    if (showAddDocument) {
        AddDocumentModal(
            customers = state.customers,
            defaultCustomerId = state.activeCustomerId,
            onDismiss = { showAddDocument = false },
            onUpload = { cust, type, number, fileName, uri ->
                viewModel.addDocument(cust, type, number, fileName, attachmentUri = uri) {
                    showAddDocument = false
                }
            }
        )
    }

    previewDocument?.let { doc ->
        PreviewDocumentModal(
            document = doc,
            isOwner = state.role == RoleMode.OWNER,
            onDismiss = { previewDocument = null },
            onUpdateStatus = { newStatus ->
                viewModel.updateDocumentStatus(doc, newStatus)
                previewDocument = null
            }
        )
    }

    if (showNotifications) {
        NotificationsSheet(
            notifications = state.visibleNotifications,
            onDismiss = { showNotifications = false },
            onActionClick = { notif ->
                showNotifications = false
                val targetCustomer = state.customers.firstOrNull { it.id == notif.customerId }
                when (notif.kind) {
                    NotificationKind.EXPIRED, NotificationKind.EXPIRING_SOON -> {
                        if (targetCustomer != null) {
                            if (state.role == RoleMode.CUSTOMER) {
                                checkoutRequest = findPlanTier(targetCustomer.planId) to targetCustomer.billingCycle
                            } else {
                                viewModel.sendExpiryReminder(targetCustomer)
                            }
                        }
                    }
                    NotificationKind.URGENT_TICKET -> {
                        if (state.role == RoleMode.OWNER) viewModel.setOwnerTab(OwnerTab.COMPLAINTS)
                        else viewModel.setCustomerTab(CustomerTab.COMPLAINTS)
                    }
                    NotificationKind.PENDING_KYC -> {
                        if (state.role == RoleMode.OWNER) viewModel.setOwnerTab(OwnerTab.DOCUMENTS)
                        else viewModel.setCustomerTab(CustomerTab.PROFILE)
                    }
                }
            }
        )
    }
}
