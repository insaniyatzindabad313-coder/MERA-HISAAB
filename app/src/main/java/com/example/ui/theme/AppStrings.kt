package com.example.ui.theme

object AppStrings {
    fun appName(isHindi: Boolean) = if (isHindi) "मेरा हिसाब" else "MERA HISAAB"
    fun appTagline(isHindi: Boolean) = if (isHindi) "हर रुपये का पूरा हिसाब।" else "Every Rupee Accounted For."

    // Bottom Navigation
    fun navHome(isHindi: Boolean) = if (isHindi) "होम" else "Home"
    fun navPeople(isHindi: Boolean) = if (isHindi) "खातेदार" else "People"
    fun navTransactions(isHindi: Boolean) = if (isHindi) "लेन-देन" else "Transactions"
    fun navReports(isHindi: Boolean) = if (isHindi) "रिपोर्ट्स" else "Reports"
    fun navSettings(isHindi: Boolean) = if (isHindi) "सेटिंग्स" else "Settings"

    // Dashboard Cards
    fun totalReceivable(isHindi: Boolean) = if (isHindi) "मुझे लेने हैं" else "Total Receivable"
    fun totalReceivableSub(isHindi: Boolean) = if (isHindi) "कुल लेना बाकी" else "To Receive"
    fun totalPayable(isHindi: Boolean) = if (isHindi) "मुझे देने हैं" else "Total Payable"
    fun totalPayableSub(isHindi: Boolean) = if (isHindi) "कुल देना बाकी" else "To Pay"
    fun totalGiven(isHindi: Boolean) = if (isHindi) "कुल उधार दिया" else "Total Given"
    fun totalBorrowed(isHindi: Boolean) = if (isHindi) "कुल उधार लिया" else "Total Borrowed"

    // Quick Actions
    fun actionGiveMoney(isHindi: Boolean) = if (isHindi) "पैसा दिया" else "Gave Money"
    fun actionTakeMoney(isHindi: Boolean) = if (isHindi) "पैसा लिया" else "Took Money"
    fun actionReceivedBack(isHindi: Boolean) = if (isHindi) "पैसा वापस मिला" else "Received Back"
    fun actionRepaid(isHindi: Boolean) = if (isHindi) "पैसा वापस दिया" else "Repaid Money"
    fun actionAddPerson(isHindi: Boolean) = if (isHindi) "नया खाता जोड़ें" else "Add Person"
    fun actionCloseDay(isHindi: Boolean) = if (isHindi) "आज की बही बंद करें" else "Close Today's Ledger"
    fun actionDigitalBahi(isHindi: Boolean) = if (isHindi) "डिजिटल बही" else "Digital Bahi"

    // Today / Activity
    fun todayActivity(isHindi: Boolean) = if (isHindi) "आज की गतिविधि" else "Today's Activity"
    fun thisMonthActivity(isHindi: Boolean) = if (isHindi) "इस महीने की गतिविधि" else "This Month's Activity"
    fun recentTransactions(isHindi: Boolean) = if (isHindi) "हालिया लेन-देन" else "Recent Transactions"
    fun pendingAccounts(isHindi: Boolean) = if (isHindi) "बकाया खाते" else "Outstanding Accounts"
    fun viewAll(isHindi: Boolean) = if (isHindi) "सभी देखें" else "View All"

    // Transaction Details
    fun amount(isHindi: Boolean) = if (isHindi) "राशि (₹)" else "Amount (₹)"
    fun selectPerson(isHindi: Boolean) = if (isHindi) "व्यक्ति चुनें" else "Select Person"
    fun paymentMethod(isHindi: Boolean) = if (isHindi) "भुगतान का माध्यम" else "Payment Method"
    fun description(isHindi: Boolean) = if (isHindi) "विवरण / नोट" else "Description / Notes"
    fun referenceNo(isHindi: Boolean) = if (isHindi) "रेफरेंस नंबर (वैकल्पिक)" else "Reference No. (Optional)"
    fun date(isHindi: Boolean) = if (isHindi) "तारीख" else "Date"
    fun time(isHindi: Boolean) = if (isHindi) "समय" else "Time"
    fun save(isHindi: Boolean) = if (isHindi) "सुरक्षित करें" else "Save"
    fun cancel(isHindi: Boolean) = if (isHindi) "रद्द करें" else "Cancel"
    fun edit(isHindi: Boolean) = if (isHindi) "संपादित करें" else "Edit"
    fun reverseTx(isHindi: Boolean) = if (isHindi) "लेन-देन रद्द/रिवर्स करें" else "Reverse Transaction"
    fun reversalReason(isHindi: Boolean) = if (isHindi) "रद्द करने का कारण" else "Reason for Cancellation"
    fun editReason(isHindi: Boolean) = if (isHindi) "संशोधन का कारण" else "Reason for Modification"

    // Person Profile
    fun personDetails(isHindi: Boolean) = if (isHindi) "खातेदार का विवरण" else "Person Details"
    fun mobileNo(isHindi: Boolean) = if (isHindi) "मोबाइल नंबर" else "Mobile Number"
    fun address(isHindi: Boolean) = if (isHindi) "पता" else "Address"
    fun openingBalance(isHindi: Boolean) = if (isHindi) "प्रारंभिक शेष (Opening Balance)" else "Opening Balance"
    fun netBalance(isHindi: Boolean) = if (isHindi) "कुल शुद्ध शेष (Net Balance)" else "Net Balance"
    fun sendSms(isHindi: Boolean) = if (isHindi) "SMS भेजें" else "Send SMS"
    fun sendWhatsApp(isHindi: Boolean) = if (isHindi) "WhatsApp भेजें" else "Send WhatsApp"
    fun downloadPdf(isHindi: Boolean) = if (isHindi) "PDF बनाएं" else "Download PDF"
    fun shareStatement(isHindi: Boolean) = if (isHindi) "हिसाब शेयर करें" else "Share Statement"
    fun reminder(isHindi: Boolean) = if (isHindi) "तकादा / रिमाइंडर" else "Payment Reminder"

    // Digital Bahi
    fun auditTrail(isHindi: Boolean) = if (isHindi) "डिजिटल बही और ऑडिट इतिहास" else "Digital Bahi & Audit Trail"
    fun historicalReconstruction(isHindi: Boolean) = if (isHindi) "तारीख के अनुसार पुराना हिसाब देखें" else "Historical Balance Reconstruction"
    fun viewHistory(isHindi: Boolean) = if (isHindi) "पूरा बदलाव इतिहास देखें" else "View Modification History"
}
