package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BalajiRepository
import com.example.data.model.AppNotification
import com.example.data.model.ComplaintEntity
import com.example.data.model.CustomerEntity
import com.example.data.model.CustomerTab
import com.example.data.model.DocumentEntity
import com.example.data.model.NotificationKind
import com.example.data.model.OwnerTab
import com.example.data.model.PaymentEntity
import com.example.data.model.RoleMode
import com.example.data.model.formatInr
import com.example.data.model.getCustomerStatus
import com.example.data.model.getDaysRemaining
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BalajiUiState(
    val isLoading: Boolean = true,
    val customers: List<CustomerEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val complaints: List<ComplaintEntity> = emptyList(),
    val documents: List<DocumentEntity> = emptyList(),
    val role: RoleMode = RoleMode.CUSTOMER,
    val activeCustomerId: String = "BE-1001",
    val customerTab: CustomerTab = CustomerTab.DASHBOARD,
    val ownerTab: OwnerTab = OwnerTab.OVERVIEW
) {
    val activeCustomer: CustomerEntity?
        get() = customers.firstOrNull { it.id == activeCustomerId } ?: customers.firstOrNull()

    val notifications: List<AppNotification>
        get() = buildList {
            customers.forEach { c ->
                val days = getDaysRemaining(c.expiryDate)
                when {
                    days < 0 -> add(
                        AppNotification(
                            id = "exp-${c.id}",
                            kind = NotificationKind.EXPIRED,
                            title = "${c.name} expired ${-days}d ago",
                            subtitle = "${c.planName} • ${c.id}",
                            customerId = c.id,
                            actionLabel = if (role == RoleMode.CUSTOMER) "Renew" else "Remind"
                        )
                    )
                    days <= 7 -> add(
                        AppNotification(
                            id = "soon-${c.id}",
                            kind = NotificationKind.EXPIRING_SOON,
                            title = "${c.name} expires in ${days}d",
                            subtitle = "${c.planName} (${c.billingCycle}) • ${c.id}",
                            customerId = c.id,
                            actionLabel = if (role == RoleMode.CUSTOMER) "Renew" else "Remind"
                        )
                    )
                }
            }
            complaints.filter { it.status == "Open" && it.priority == "Urgent" }.forEach { t ->
                add(
                    AppNotification(
                        id = "cmp-${t.id}",
                        kind = NotificationKind.URGENT_TICKET,
                        title = "Urgent: ${t.category} (${t.customerName})",
                        subtitle = "${t.id} • ${t.description.take(48)}",
                        customerId = t.customerId,
                        actionLabel = "View"
                    )
                )
            }
            documents.filter { it.status == "Pending" }.forEach { d ->
                add(
                    AppNotification(
                        id = "doc-${d.id}",
                        kind = NotificationKind.PENDING_KYC,
                        title = "Pending KYC: ${d.docType}",
                        subtitle = "${d.customerName} • ${d.docNumber}",
                        customerId = d.customerId,
                        actionLabel = "Review"
                    )
                )
            }
        }

    val customerNotifications: List<AppNotification>
        get() = notifications.filter { it.customerId == activeCustomerId }

    val visibleNotifications: List<AppNotification>
        get() = if (role == RoleMode.OWNER) notifications else customerNotifications

    val totalRevenue: Int get() = payments.sumOf { it.amount }
    val totalGstCollected: Int get() = payments.sumOf { it.gstAmount }
    val activeCount: Int get() = customers.count { getCustomerStatus(it.expiryDate) == "Active" }
    val expiringSoonCount: Int get() = customers.count { getCustomerStatus(it.expiryDate) == "Expiring Soon" }
    val expiredCount: Int get() = customers.count { getCustomerStatus(it.expiryDate) == "Expired" }
    val openTicketCount: Int get() = complaints.count { it.status != "Resolved" }
    val pendingDocCount: Int get() = documents.count { it.status == "Pending" }
}

sealed interface UiToast {
    val message: String
    val isError: Boolean

    data class Success(override val message: String, override val isError: Boolean = false) : UiToast
    data class Info(override val message: String, override val isError: Boolean = false) : UiToast
    data class Error(override val message: String, override val isError: Boolean = true) : UiToast
}

private data class NavSelection(
    val role: RoleMode = RoleMode.CUSTOMER,
    val activeCustomerId: String = "BE-1001",
    val customerTab: CustomerTab = CustomerTab.DASHBOARD,
    val ownerTab: OwnerTab = OwnerTab.OVERVIEW
)

class BalajiViewModel(private val repository: BalajiRepository) : ViewModel() {

    private val navSelection = MutableStateFlow(NavSelection())
    private val _toast = MutableSharedFlow<UiToast>(extraBufferCapacity = 4)
    val toast = _toast.asSharedFlow()

    val uiState: StateFlow<BalajiUiState> = combine(
        repository.customers,
        repository.payments,
        repository.complaints,
        repository.documents,
        navSelection
    ) { customers, payments, complaints, documents, nav ->
        BalajiUiState(
            isLoading = customers.isEmpty(),
            customers = customers,
            payments = payments,
            complaints = complaints,
            documents = documents,
            role = nav.role,
            activeCustomerId = nav.activeCustomerId,
            customerTab = nav.customerTab,
            ownerTab = nav.ownerTab
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BalajiUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun setRole(role: RoleMode) {
        navSelection.value = navSelection.value.copy(role = role)
    }

    fun setCustomerTab(tab: CustomerTab) {
        navSelection.value = navSelection.value.copy(customerTab = tab)
    }

    fun setOwnerTab(tab: OwnerTab) {
        navSelection.value = navSelection.value.copy(ownerTab = tab)
    }

    fun selectActiveCustomer(customerId: String) {
        navSelection.value = navSelection.value.copy(activeCustomerId = customerId)
    }

    fun previewAsCustomer(customerId: String) {
        navSelection.value = navSelection.value.copy(
            role = RoleMode.CUSTOMER,
            activeCustomerId = customerId,
            customerTab = CustomerTab.DASHBOARD
        )
        _toast.tryEmit(UiToast.Info("Viewing customer portal for $customerId"))
    }

    fun renewOrSwitchPlan(
        customer: CustomerEntity,
        planId: String,
        cycleId: String,
        paymentMode: String,
        onComplete: (PaymentEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            val payment = repository.renewOrSwitchPlan(customer, planId, cycleId, paymentMode)
            _toast.tryEmit(
                UiToast.Success("Payment of ${formatInr(payment.amount)} recorded • ${payment.id}")
            )
            onComplete(payment)
        }
    }

    fun addCustomer(
        name: String,
        phone: String,
        email: String,
        address: String,
        planId: String,
        cycleId: String,
        routerMac: String,
        ontId: String,
        onComplete: () -> Unit = {}
    ) {
        if (name.isBlank() || phone.isBlank()) {
            _toast.tryEmit(UiToast.Error("Name and phone number are required"))
            return
        }
        viewModelScope.launch {
            val created = repository.addCustomer(
                name = name,
                phone = phone,
                email = email,
                address = address,
                planId = planId,
                cycleId = cycleId,
                routerMac = routerMac,
                ontId = ontId,
                existingCount = uiState.value.customers.size
            )
            _toast.tryEmit(UiToast.Success("Added ${created.name} (${created.id})"))
            onComplete()
        }
    }

    fun sendExpiryReminder(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.sendExpiryReminder(customer.id)
            _toast.tryEmit(
                UiToast.Success("Expiry reminder sent to ${customer.name} via SMS/WhatsApp")
            )
        }
    }

    fun raiseComplaint(
        customer: CustomerEntity,
        category: String,
        priority: String,
        description: String,
        onComplete: () -> Unit = {}
    ) {
        if (description.isBlank()) {
            _toast.tryEmit(UiToast.Error("Please describe the issue briefly"))
            return
        }
        viewModelScope.launch {
            val ticket = repository.raiseComplaint(customer, category, priority, description)
            _toast.tryEmit(UiToast.Success("Ticket ${ticket.id} raised successfully"))
            onComplete()
        }
    }

    fun updateComplaintStatus(
        complaint: ComplaintEntity,
        newStatus: String,
        remarks: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateComplaintStatus(complaint, newStatus, remarks)
            _toast.tryEmit(UiToast.Success("Ticket ${complaint.id} marked $newStatus"))
            onComplete()
        }
    }

    fun addDocument(
        customer: CustomerEntity,
        docType: String,
        docNumber: String,
        fileName: String,
        status: String = "Pending",
        attachmentUri: String? = null,
        onComplete: () -> Unit = {}
    ) {
        if (docNumber.isBlank()) {
            _toast.tryEmit(UiToast.Error("Document number is required"))
            return
        }
        viewModelScope.launch {
            val doc = repository.addDocument(customer, docType, docNumber, fileName, status, attachmentUri)
            _toast.tryEmit(UiToast.Success("Uploaded ${doc.docType} for ${customer.name}"))
            onComplete()
        }
    }

    fun updateDocumentStatus(document: DocumentEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateDocumentStatus(document, newStatus)
            _toast.tryEmit(UiToast.Success("${document.docType} marked $newStatus"))
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            _toast.tryEmit(UiToast.Info("Sample ISP data restored"))
        }
    }

    class Factory(private val repository: BalajiRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BalajiViewModel(repository) as T
        }
    }
}
