package com.example.data.local

import com.example.data.model.ComplaintEntity
import com.example.data.model.CustomerEntity
import com.example.data.model.DocumentEntity
import com.example.data.model.PaymentEntity
import com.example.data.model.addDaysFromToday

object SeedData {
    fun customers(): List<CustomerEntity> = listOf(
        CustomerEntity(
            id = "BE-1001",
            name = "Rajesh Sharma",
            phone = "+91 98110 45231",
            email = "rajesh.sharma@gmail.com",
            address = "B-24, Raj Nagar Extension, Ghaziabad, UP 201017",
            connectionType = "FTTH Fiber",
            routerMac = "A4:2B:8C:11:4F:92",
            ontId = "BEONT-GZB-8841",
            planId = "fiber-100",
            planName = "Balaji Fiber 100",
            billingCycle = "Monthly",
            startDate = addDaysFromToday(-26),
            expiryDate = addDaysFromToday(4),
            lastReminderSent = null
        ),
        CustomerEntity(
            id = "BE-1002",
            name = "Priya Verma",
            phone = "+91 98732 19044",
            email = "priya.verma21@yahoo.in",
            address = "Flat 604, Gaur Homes, Govindpuram, Ghaziabad, UP",
            connectionType = "FTTH Fiber",
            routerMac = "C8:3A:35:7B:21:0D",
            ontId = "BEONT-GZB-8842",
            planId = "fiber-200",
            planName = "Balaji Fiber 200",
            billingCycle = "Quarterly",
            startDate = addDaysFromToday(-88),
            expiryDate = addDaysFromToday(2),
            lastReminderSent = null
        ),
        CustomerEntity(
            id = "BE-1003",
            name = "Amit Patel",
            phone = "+91 99104 66712",
            email = "amit.patel.biz@gmail.com",
            address = "H-112, Indirapuram, Sector 4, Ghaziabad, UP 201014",
            connectionType = "FTTH Fiber",
            routerMac = "F0:9F:C2:44:8A:11",
            ontId = "BEONT-GZB-8843",
            planId = "fiber-300",
            planName = "Balaji Fiber 300",
            billingCycle = "Yearly",
            startDate = addDaysFromToday(-110),
            expiryDate = addDaysFromToday(255),
            lastReminderSent = null
        ),
        CustomerEntity(
            id = "BE-1004",
            name = "Sunita Gupta",
            phone = "+91 98991 33408",
            email = "sunita.gupta@outlook.com",
            address = "D-19, Shastri Nagar, Ghaziabad, UP 201002",
            connectionType = "FTTH Fiber",
            routerMac = "B8:27:EB:99:1C:44",
            ontId = "BEONT-GZB-8844",
            planId = "fiber-50",
            planName = "Balaji Fiber 50",
            billingCycle = "Monthly",
            startDate = addDaysFromToday(-33),
            expiryDate = addDaysFromToday(-3),
            lastReminderSent = addDaysFromToday(-5)
        ),
        CustomerEntity(
            id = "BE-1005",
            name = "Vikram Singh",
            phone = "+91 97170 88219",
            email = "vikram.singh@gmail.com",
            address = "Plot 42, Vaishali Sector 6, Ghaziabad, UP 201010",
            connectionType = "FTTH Fiber",
            routerMac = "E4:F0:42:12:6D:77",
            ontId = "BEONT-GZB-8845",
            planId = "fiber-100",
            planName = "Balaji Fiber 100",
            billingCycle = "Quarterly",
            startDate = addDaysFromToday(-35),
            expiryDate = addDaysFromToday(55),
            lastReminderSent = null
        ),
        CustomerEntity(
            id = "BE-1006",
            name = "Neha Agarwal",
            phone = "+91 98185 77420",
            email = "neha.agarwal@gmail.com",
            address = "C-803, Mahagun Mascot, Crossing Republik, Ghaziabad",
            connectionType = "FTTH Fiber",
            routerMac = "D4:6E:0E:55:2A:89",
            ontId = "BEONT-GZB-8846",
            planId = "fiber-200",
            planName = "Balaji Fiber 200",
            billingCycle = "Yearly",
            startDate = addDaysFromToday(-359),
            expiryDate = addDaysFromToday(6),
            lastReminderSent = null
        ),
        CustomerEntity(
            id = "BE-1007",
            name = "Manoj Tiwari",
            phone = "+91 95601 22984",
            email = "manoj.tiwari84@gmail.com",
            address = "A-15, Vasundhara Sector 11, Ghaziabad, UP 201012",
            connectionType = "FTTH Fiber",
            routerMac = "00:1A:2B:3C:4D:5E",
            ontId = "BEONT-GZB-8847",
            planId = "fiber-50",
            planName = "Balaji Fiber 50",
            billingCycle = "Quarterly",
            startDate = addDaysFromToday(-20),
            expiryDate = addDaysFromToday(70),
            lastReminderSent = null
        ),
        CustomerEntity(
            id = "BE-1008",
            name = "Kavita Nair",
            phone = "+91 98109 61543",
            email = "kavita.nair@gmail.com",
            address = "Tower 3, Flat 201, Aditya World City, Ghaziabad",
            connectionType = "FTTH Fiber",
            routerMac = "70:4F:57:98:AB:12",
            ontId = "BEONT-GZB-8848",
            planId = "fiber-100",
            planName = "Balaji Fiber 100",
            billingCycle = "Yearly",
            startDate = addDaysFromToday(-90),
            expiryDate = addDaysFromToday(275),
            lastReminderSent = null
        )
    )

    fun payments(): List<PaymentEntity> = listOf(
        PaymentEntity(
            id = "TXN-BE-9001",
            customerId = "BE-1001",
            customerName = "Rajesh Sharma",
            planName = "Balaji Fiber 100",
            billingCycle = "Monthly",
            baseAmount = 699,
            gstAmount = 126,
            amount = 825,
            mode = "UPI (GPay)",
            date = addDaysFromToday(-26),
            status = "Paid"
        ),
        PaymentEntity(
            id = "TXN-BE-9002",
            customerId = "BE-1002",
            customerName = "Priya Verma",
            planName = "Balaji Fiber 200",
            billingCycle = "Quarterly",
            baseAmount = 2697,
            gstAmount = 485,
            amount = 3182,
            mode = "UPI (PhonePe)",
            date = addDaysFromToday(-88),
            status = "Paid"
        ),
        PaymentEntity(
            id = "TXN-BE-9003",
            customerId = "BE-1003",
            customerName = "Amit Patel",
            planName = "Balaji Fiber 300",
            billingCycle = "Yearly",
            baseAmount = 12470,
            gstAmount = 2245,
            amount = 14715,
            mode = "Net Banking",
            date = addDaysFromToday(-110),
            status = "Paid"
        ),
        PaymentEntity(
            id = "TXN-BE-9004",
            customerId = "BE-1005",
            customerName = "Vikram Singh",
            planName = "Balaji Fiber 100",
            billingCycle = "Quarterly",
            baseAmount = 1887,
            gstAmount = 340,
            amount = 2227,
            mode = "Card",
            date = addDaysFromToday(-35),
            status = "Paid"
        ),
        PaymentEntity(
            id = "TXN-BE-9005",
            customerId = "BE-1007",
            customerName = "Manoj Tiwari",
            planName = "Balaji Fiber 50",
            billingCycle = "Quarterly",
            baseAmount = 1347,
            gstAmount = 242,
            amount = 1589,
            mode = "Cash",
            date = addDaysFromToday(-20),
            status = "Paid"
        ),
        PaymentEntity(
            id = "TXN-BE-9006",
            customerId = "BE-1008",
            customerName = "Kavita Nair",
            planName = "Balaji Fiber 100",
            billingCycle = "Yearly",
            baseAmount = 6710,
            gstAmount = 1208,
            amount = 7918,
            mode = "UPI (Paytm)",
            date = addDaysFromToday(-90),
            status = "Paid"
        )
    )

    fun complaints(): List<ComplaintEntity> = listOf(
        ComplaintEntity(
            id = "BE-CMP-1041",
            customerId = "BE-1001",
            customerName = "Rajesh Sharma",
            phone = "+91 98110 45231",
            category = "Slow Speed",
            priority = "Normal",
            description = "Getting around 40 Mbps on Wi-Fi instead of 100 Mbps during evening hours.",
            dateRaised = addDaysFromToday(-2),
            status = "In Progress",
            remarks = "Technician Deepak assigned for fiber signal check at Raj Nagar pole box."
        ),
        ComplaintEntity(
            id = "BE-CMP-1042",
            customerId = "BE-1004",
            customerName = "Sunita Gupta",
            phone = "+91 98991 33408",
            category = "No Internet",
            priority = "Urgent",
            description = "Red LOS light blinking on the ONT router since morning.",
            dateRaised = addDaysFromToday(-1),
            status = "Open",
            remarks = "Awaiting plan renewal & fiber patch cord inspection."
        ),
        ComplaintEntity(
            id = "BE-CMP-1043",
            customerId = "BE-1002",
            customerName = "Priya Verma",
            phone = "+91 98732 19044",
            category = "Billing Issue",
            priority = "Normal",
            description = "Need GST invoice updated with company name for reimbursement.",
            dateRaised = addDaysFromToday(-5),
            status = "Resolved",
            remarks = "Updated GST invoice sent to registered email address."
        )
    )

    fun documents(): List<DocumentEntity> = listOf(
        DocumentEntity(
            id = "DOC-501",
            customerId = "BE-1001",
            customerName = "Rajesh Sharma",
            docType = "Aadhaar Card",
            docNumber = "XXXX-XXXX-4821",
            fileName = "rajesh_aadhaar_front_back.pdf",
            uploadedDate = addDaysFromToday(-180),
            status = "Verified"
        ),
        DocumentEntity(
            id = "DOC-502",
            customerId = "BE-1001",
            customerName = "Rajesh Sharma",
            docType = "Address Proof",
            docNumber = "ELEC-GZB-99210",
            fileName = "pvvn_electricity_bill_rajesh.pdf",
            uploadedDate = addDaysFromToday(-180),
            status = "Verified"
        ),
        DocumentEntity(
            id = "DOC-503",
            customerId = "BE-1002",
            customerName = "Priya Verma",
            docType = "Aadhaar Card",
            docNumber = "XXXX-XXXX-7190",
            fileName = "priya_aadhaar.jpg",
            uploadedDate = addDaysFromToday(-90),
            status = "Verified"
        ),
        DocumentEntity(
            id = "DOC-504",
            customerId = "BE-1003",
            customerName = "Amit Patel",
            docType = "PAN Card",
            docNumber = "ABCDE1234F",
            fileName = "amit_patel_pan.pdf",
            uploadedDate = addDaysFromToday(-110),
            status = "Verified"
        ),
        DocumentEntity(
            id = "DOC-505",
            customerId = "BE-1004",
            customerName = "Sunita Gupta",
            docType = "Address Proof",
            docNumber = "RENT-2026-441",
            fileName = "sunita_rent_agreement.pdf",
            uploadedDate = addDaysFromToday(-33),
            status = "Pending"
        ),
        DocumentEntity(
            id = "DOC-506",
            customerId = "BE-1006",
            customerName = "Neha Agarwal",
            docType = "Customer Photo",
            docNumber = "KYC-IMG-882",
            fileName = "neha_passport_photo.jpg",
            uploadedDate = addDaysFromToday(-359),
            status = "Verified"
        )
    )
}
