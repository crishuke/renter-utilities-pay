package com.renterutilities.pay.domain.model

enum class UtilityCategory {
    ELECTRIC,
    GAS,
    WATER,
    INTERNET,
    TRASH,
    OTHER,
}

data class RenterProfile(
    val id: String,
    val fullName: String,
    val unitLabel: String,
    val leaseId: String,
)

data class UtilityAccount(
    val id: String,
    val providerName: String,
    val category: UtilityCategory,
    val accountNumberMasked: String,
    val amountDueCents: Long,
    val dueDateIso: String,
    val isAutopayEnabled: Boolean,
)

data class UtilityBill(
    val id: String,
    val utilityAccountId: String,
    val providerName: String,
    val statementPeriod: String,
    val amountDueCents: Long,
    val dueDateIso: String,
    val status: BillStatus,
)

enum class BillStatus {
    OPEN,
    PAID,
    OVERDUE,
}

data class PaymentReceipt(
    val id: String,
    val utilityAccountId: String,
    val providerName: String,
    val amountPaidCents: Long,
    val paidAtIso: String,
    val confirmationCode: String,
)

data class RenterSession(
    val accessToken: String,
    val renter: RenterProfile,
)
