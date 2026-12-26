package com.example.data

import com.example.data.local.BalajiDao
import com.example.data.local.SeedData
import com.example.data.model.ComplaintEntity
import com.example.data.model.CustomerEntity
import com.example.data.model.DocumentEntity
import com.example.data.model.PaymentEntity
import com.example.data.model.addMonthsToDate
import com.example.data.model.calculatePlanPricing
import com.example.data.model.findBillingCycle
import com.example.data.model.findPlanTier
import com.example.data.model.todayIsoDate
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class BalajiRepository(private val dao: BalajiDao) {
    val customers: Flow<List<CustomerEntity>> = dao.observeCustomers()
    val payments: Flow<List<PaymentEntity>> = dao.observePayments()
    val complaints: Flow<List<ComplaintEntity>> = dao.observeComplaints()
    val documents: Flow<List<DocumentEntity>> = dao.observeDocuments()

    suspend fun ensureSeeded() {
        if (dao.customerCount() == 0) {
            dao.insertCustomers(SeedData.customers())
            dao.insertPayments(SeedData.payments())
            dao.insertComplaints(SeedData.complaints())
            dao.insertDocuments(SeedData.documents())
        }
    }

    suspend fun renewOrSwitchPlan(
        customer: CustomerEntity,
        planId: String,
        cycleId: String,
        paymentMode: String
    ): PaymentEntity {
        val plan = findPlanTier(planId)
        val cycle = findBillingCycle(cycleId)
        val pricing = calculatePlanPricing(plan, cycle.id)
        val today = todayIsoDate()
        val newExpiry = addMonthsToDate(customer.expiryDate, cycle.months)

        val updatedCustomer = customer.copy(
            planId = plan.id,
            planName = plan.name,
            billingCycle = cycle.id,
            startDate = today,
            expiryDate = newExpiry,
            lastReminderSent = null
        )
        val txnId = "TXN-BE-${9100 + Random.nextInt(899)}"
        val payment = PaymentEntity(
            id = txnId,
            customerId = customer.id,
            customerName = customer.name,
            planName = plan.name,
            billingCycle = cycle.id,
            baseAmount = pricing.baseAfterDiscount,
            gstAmount = pricing.gstAmount,
            amount = pricing.total,
            mode = paymentMode,
            date = today,
            status = "Paid"
        )
        dao.updateCustomer(updatedCustomer)
        dao.insertPayment(payment)
        return payment
    }

    suspend fun addCustomer(
        name: String,
        phone: String,
        email: String,
        address: String,
        planId: String,
        cycleId: String,
        routerMac: String,
        ontId: String,
        existingCount: Int
    ): CustomerEntity {
        val plan = findPlanTier(planId)
        val cycle = findBillingCycle(cycleId)
        val today = todayIsoDate()
        val expiry = addMonthsToDate(today, cycle.months)
        val newId = "BE-${1001 + existingCount + Random.nextInt(5, 90)}"
        val finalOnt = ontId.trim().ifEmpty { "BEONT-GZB-${8850 + existingCount}" }
        val finalMac = routerMac.trim().ifEmpty {
            List(6) { "%02X".format(Random.nextInt(256)) }.joinToString(":")
        }
        val customer = CustomerEntity(
            id = newId,
            name = name.trim(),
            phone = phone.trim(),
            email = email.trim(),
            address = address.trim(),
            connectionType = "FTTH Fiber",
            routerMac = finalMac,
            ontId = finalOnt,
            planId = plan.id,
            planName = plan.name,
            billingCycle = cycle.id,
            startDate = today,
            expiryDate = expiry
        )
        dao.insertCustomer(customer)
        return customer
    }

    suspend fun sendExpiryReminder(customerId: String) {
        dao.markReminderSent(customerId, todayIsoDate())
    }

    suspend fun raiseComplaint(
        customer: CustomerEntity,
        category: String,
        priority: String,
        description: String
    ): ComplaintEntity {
        val ticket = ComplaintEntity(
            id = "BE-CMP-${1050 + Random.nextInt(899)}",
            customerId = customer.id,
            customerName = customer.name,
            phone = customer.phone,
            category = category,
            priority = priority,
            description = description.trim(),
            dateRaised = todayIsoDate(),
            status = "Open",
            remarks = "Ticket registered. Support desk will assign a fiber engineer shortly."
        )
        dao.insertComplaint(ticket)
        return ticket
    }

    suspend fun updateComplaintStatus(
        complaint: ComplaintEntity,
        newStatus: String,
        remarks: String
    ) {
        dao.updateComplaint(
            complaint.copy(
                status = newStatus,
                remarks = remarks.trim()
            )
        )
    }

    suspend fun addDocument(
        customer: CustomerEntity,
        docType: String,
        docNumber: String,
        fileName: String,
        status: String = "Pending",
        attachmentUri: String? = null
    ): DocumentEntity {
        val doc = DocumentEntity(
            id = "DOC-${510 + Random.nextInt(480)}",
            customerId = customer.id,
            customerName = customer.name,
            docType = docType,
            docNumber = docNumber.trim(),
            fileName = fileName.trim().ifEmpty { "${docType.lowercase().replace(" ", "_")}.pdf" },
            uploadedDate = todayIsoDate(),
            status = status,
            attachmentUri = attachmentUri
        )
        dao.insertDocument(doc)
        return doc
    }

    suspend fun updateDocumentStatus(document: DocumentEntity, newStatus: String) {
        dao.updateDocument(document.copy(status = newStatus))
    }

    suspend fun resetDemoData() {
        dao.clearCustomers()
        dao.clearPayments()
        dao.clearComplaints()
        dao.clearDocuments()
        ensureSeeded()
    }
}
