package com.example.data.model

enum class TransactionType(
    val code: String,
    val hindiTitle: String,
    val englishTitle: String,
    val isReceivableEffect: Boolean, // true if affects receivable, false if affects payable
    val isIncrease: Boolean // true if increases balance, false if decreases balance
) {
    GIVEN(
        code = "GIVEN",
        hindiTitle = "उधार दिया (पैसा दिया)",
        englishTitle = "Money Given (Loan)",
        isReceivableEffect = true,
        isIncrease = true
    ),
    RECEIVED_BACK(
        code = "RECEIVED_BACK",
        hindiTitle = "वापस मिला (वसूल हुआ)",
        englishTitle = "Money Received Back",
        isReceivableEffect = true,
        isIncrease = false
    ),
    BORROWED(
        code = "BORROWED",
        hindiTitle = "उधार लिया (पैसा लिया)",
        englishTitle = "Money Borrowed",
        isReceivableEffect = false,
        isIncrease = true
    ),
    REPAID(
        code = "REPAID",
        hindiTitle = "वापस दिया (चुकता किया)",
        englishTitle = "Money Repaid",
        isReceivableEffect = false,
        isIncrease = false
    )
}

enum class PaymentMethod(
    val code: String,
    val hindiTitle: String,
    val englishTitle: String
) {
    CASH("CASH", "नकद (Cash)", "Cash"),
    UPI("UPI", "यूपीआई (UPI)", "UPI / GPay / PhonePe"),
    BANK_TRANSFER("BANK_TRANSFER", "बैंक ट्रांसफर (Net Banking)", "Bank Transfer"),
    CHEQUE("CHEQUE", "चेक (Cheque)", "Cheque"),
    OTHER("OTHER", "अन्य (Other)", "Other")
}

enum class TransactionStatus {
    ACTIVE,
    CANCELLED
}

enum class OpeningBalanceType(
    val code: String,
    val hindiTitle: String,
    val englishTitle: String
) {
    NONE("NONE", "कोई नहीं", "None"),
    RECEIVABLE("RECEIVABLE", "लेना बाकी (Receivable)", "Receivable"),
    PAYABLE("PAYABLE", "देना बाकी (Payable)", "Payable")
}

enum class AppLanguage {
    HINDI,
    ENGLISH
}
