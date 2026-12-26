package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.roundToInt

const val GST_RATE = 0.18
const val COMPANY_NAME = "Balaji Enterprises"
const val COMPANY_TAGLINE = "High-Speed FTTH Fiber Broadband"
const val COMPANY_ADDRESS = "Shop 14, RDC Raj Nagar, Ghaziabad, UP 201002"
const val COMPANY_PHONE = "+91 98110 00199"
const val COMPANY_EMAIL = "support@balajifiber.in"
const val COMPANY_GSTIN = "09AABCB1234F1Z5"

data class PlanTier(
    val id: String,
    val name: String,
    val speedMbps: Int,
    val speedLabel: String,
    val monthlyPrice: Int,
    val dataLimit: String,
    val perks: List<String>,
    val popular: Boolean = false
)

data class BillingCycle(
    val id: String,
    val label: String,
    val months: Int,
    val discount: Double,
    val badge: String
)

data class PlanPricing(
    val rawBase: Int,
    val discountAmount: Int,
    val baseAfterDiscount: Int,
    val gstAmount: Int,
    val total: Int,
    val months: Int,
    val discount: Double,
    val effectiveMonthly: Int
)

val PLAN_TIERS = listOf(
    PlanTier(
        id = "fiber-50",
        name = "Balaji Fiber 50",
        speedMbps = 50,
        speedLabel = "50 Mbps",
        monthlyPrice = 499,
        dataLimit = "Unlimited (3.3 TB FUP)",
        perks = listOf("Ideal for 2–3 devices", "Free standard router", "24×7 WhatsApp support")
    ),
    PlanTier(
        id = "fiber-100",
        name = "Balaji Fiber 100",
        speedMbps = 100,
        speedLabel = "100 Mbps",
        monthlyPrice = 699,
        popular = true,
        dataLimit = "Unlimited (3.3 TB FUP)",
        perks = listOf("Best for WFH & 4K streaming", "Dual-band Wi-Fi router", "Priority resolution")
    ),
    PlanTier(
        id = "fiber-200",
        name = "Balaji Fiber 200",
        speedMbps = 200,
        speedLabel = "200 Mbps",
        monthlyPrice = 999,
        dataLimit = "Unlimited (4 TB FUP)",
        perks = listOf("Low latency gaming", "Dual-band Gigabit router", "OTT bundle add-on eligible")
    ),
    PlanTier(
        id = "fiber-300",
        name = "Balaji Fiber 300",
        speedMbps = 300,
        speedLabel = "300 Mbps",
        monthlyPrice = 1299,
        dataLimit = "Unlimited (5 TB FUP)",
        perks = listOf("Heavy office & studio use", "Wi-Fi 6 ready ONT", "Dedicated technician line")
    )
)

val BILLING_CYCLES = listOf(
    BillingCycle(id = "Monthly", label = "Monthly", months = 1, discount = 0.0, badge = "1 Month"),
    BillingCycle(id = "Quarterly", label = "Quarterly", months = 3, discount = 0.10, badge = "Save 10%"),
    BillingCycle(id = "Yearly", label = "Yearly", months = 12, discount = 0.20, badge = "Save 20%")
)

val COMPLAINT_CATEGORIES = listOf(
    "No Internet",
    "Slow Speed",
    "Frequent Disconnection",
    "Billing Issue",
    "Router Hardware Issue",
    "Shifting Request"
)

val DOC_TYPES = listOf(
    "Aadhaar Card",
    "PAN Card",
    "Address Proof",
    "Customer Photo"
)

val PAYMENT_MODES = listOf(
    "UPI (GPay)",
    "UPI (PhonePe)",
    "UPI (Paytm)",
    "Net Banking",
    "Card",
    "Cash"
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val address: String,
    val connectionType: String = "FTTH Fiber",
    val routerMac: String,
    val ontId: String,
    val planId: String,
    val planName: String,
    val billingCycle: String,
    val startDate: String,
    val expiryDate: String,
    val lastReminderSent: String? = null
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val planName: String,
    val billingCycle: String,
    val baseAmount: Int,
    val gstAmount: Int,
    val amount: Int,
    val mode: String,
    val date: String,
    val status: String = "Paid"
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val phone: String,
    val category: String,
    val priority: String,
    val description: String,
    val dateRaised: String,
    val status: String,
    val remarks: String = ""
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val docType: String,
    val docNumber: String,
    val fileName: String,
    val uploadedDate: String,
    val status: String,
    val attachmentUri: String? = null
)

enum class RoleMode { CUSTOMER, OWNER }

enum class CustomerTab(val label: String) {
    DASHBOARD("Home"),
    PLANS("Plans"),
    COMPLAINTS("Support"),
    PROFILE("Profile")
}

enum class OwnerTab(val label: String) {
    OVERVIEW("Overview"),
    CUSTOMERS("Users"),
    PAYMENTS("Billing"),
    DOCUMENTS("KYC"),
    COMPLAINTS("Tickets")
}

enum class NotificationKind { EXPIRING_SOON, EXPIRED, URGENT_TICKET, PENDING_KYC }

data class AppNotification(
    val id: String,
    val kind: NotificationKind,
    val title: String,
    val subtitle: String,
    val customerId: String,
    val actionLabel: String
)

private fun isoFormatter(): SimpleDateFormat =
    SimpleDateFormat("yyyy-MM-dd", Locale.US)

private fun displayFormatter(): SimpleDateFormat =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

fun todayIsoDate(): String = isoFormatter().format(Calendar.getInstance().time)

fun addDaysFromToday(days: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, days)
    return isoFormatter().format(cal.time)
}

fun addMonthsToDate(baseDateStr: String?, months: Int): String {
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val start = Calendar.getInstance()
    val parsed = baseDateStr?.let { runCatching { isoFormatter().parse(it) }.getOrNull() }
    if (parsed != null && parsed.time > today.timeInMillis) {
        start.time = parsed
    } else {
        start.time = today.time
    }
    start.add(Calendar.MONTH, months)
    return isoFormatter().format(start.time)
}

fun getDaysRemaining(expiryDateStr: String): Int {
    val parsed = runCatching { isoFormatter().parse(expiryDateStr) }.getOrNull() ?: return 0
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val exp = Calendar.getInstance().apply {
        time = parsed
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val diffMs = exp.timeInMillis - today.timeInMillis
    return ceil(diffMs.toDouble() / TimeUnit.DAYS.toMillis(1).toDouble()).toInt()
}

fun getCustomerStatus(expiryDateStr: String): String {
    val days = getDaysRemaining(expiryDateStr)
    return when {
        days < 0 -> "Expired"
        days <= 7 -> "Expiring Soon"
        else -> "Active"
    }
}

fun formatDisplayDate(isoDateStr: String): String {
    val parsed = runCatching { isoFormatter().parse(isoDateStr) }.getOrNull() ?: return isoDateStr
    return displayFormatter().format(parsed)
}

fun formatInr(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}

fun findPlanTier(planId: String): PlanTier =
    PLAN_TIERS.firstOrNull { it.id == planId } ?: PLAN_TIERS[1]

fun findBillingCycle(cycleId: String): BillingCycle =
    BILLING_CYCLES.firstOrNull { it.id.equals(cycleId, ignoreCase = true) } ?: BILLING_CYCLES[0]

fun calculatePlanPricing(planTier: PlanTier, cycleId: String): PlanPricing {
    val cycle = findBillingCycle(cycleId)
    val rawBase = planTier.monthlyPrice * cycle.months
    val discountAmount = (rawBase * cycle.discount).roundToInt()
    val baseAfterDiscount = rawBase - discountAmount
    val gstAmount = (baseAfterDiscount * GST_RATE).roundToInt()
    val total = baseAfterDiscount + gstAmount
    val effectiveMonthly = (baseAfterDiscount.toDouble() / cycle.months).roundToInt()
    return PlanPricing(
        rawBase = rawBase,
        discountAmount = discountAmount,
        baseAfterDiscount = baseAfterDiscount,
        gstAmount = gstAmount,
        total = total,
        months = cycle.months,
        discount = cycle.discount,
        effectiveMonthly = effectiveMonthly
    )
}

fun buildInvoiceShareText(payment: PaymentEntity, customer: CustomerEntity?): String {
    val cgst = payment.gstAmount / 2
    val sgst = payment.gstAmount - cgst
    return buildString {
        appendLine("TAX INVOICE — $COMPANY_NAME")
        appendLine(COMPANY_ADDRESS)
        appendLine("GSTIN: $COMPANY_GSTIN | Phone: $COMPANY_PHONE")
        appendLine("--------------------------------")
        appendLine("Invoice No: ${payment.id}")
        appendLine("Date: ${formatDisplayDate(payment.date)}")
        appendLine("Customer: ${payment.customerName} (${payment.customerId})")
        if (customer != null) {
            appendLine("Address: ${customer.address}")
            appendLine("ONT ID: ${customer.ontId}")
        }
        appendLine("--------------------------------")
        appendLine("Plan: ${payment.planName} (${payment.billingCycle})")
        appendLine("Taxable Value: ${formatInr(payment.baseAmount)}")
        appendLine("CGST (9%): ${formatInr(cgst)}")
        appendLine("SGST (9%): ${formatInr(sgst)}")
        appendLine("Total Paid: ${formatInr(payment.amount)}")
        appendLine("Payment Mode: ${payment.mode}")
        appendLine("Status: ${payment.status}")
        appendLine("--------------------------------")
        append("Thank you for choosing $COMPANY_NAME!")
    }
}
