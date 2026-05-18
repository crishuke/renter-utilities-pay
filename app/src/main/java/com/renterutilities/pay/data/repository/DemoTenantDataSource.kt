package com.renterutilities.pay.data.repository

import com.renterutilities.pay.domain.model.PaymentReceipt
import com.renterutilities.pay.domain.model.RenterProfile
import com.renterutilities.pay.domain.model.RenterSession
import com.renterutilities.pay.domain.model.UtilityAccount
import com.renterutilities.pay.domain.model.UtilityCategory
import java.time.LocalDate
import java.util.UUID

/**
 * Offline demo backend so the app runs before a real tenant API exists.
 */
class DemoTenantDataSource {
    private val receiptsByLease = mutableMapOf<String, MutableList<PaymentReceipt>>()

    fun login(email: String, password: String, leaseCode: String): RenterSession {
        require(email.isNotBlank() && password.isNotBlank() && leaseCode.isNotBlank()) {
            "Email, password, and lease code are required."
        }
        return RenterSession(
            accessToken = "demo-renter-token-${leaseCode.uppercase()}",
            renter = RenterProfile(
                id = "renter-demo-001",
                fullName = "Alex Renter",
                unitLabel = "Unit 4B",
                leaseId = leaseCode.uppercase(),
            ),
        )
    }

    fun utilitiesFor(leaseId: String): List<UtilityAccount> {
        val due = LocalDate.now().plusDays(12).toString()
        return listOf(
            account("electric", "City Power Co.", UtilityCategory.ELECTRIC, "•••• 4821", 8420, due),
            account("gas", "Metro Gas", UtilityCategory.GAS, "•••• 1190", 3150, due),
            account("water", "County Water", UtilityCategory.WATER, "•••• 7734", 2890, due),
            account("internet", "FiberLink", UtilityCategory.INTERNET, "•••• 2208", 5999, due),
        )
    }

    fun payBill(leaseId: String, billId: String): PaymentReceipt {
        val utility = utilitiesFor(leaseId).firstOrNull { it.id == billId }
            ?: error("Bill not found for this lease.")
        val receipt = PaymentReceipt(
            id = UUID.randomUUID().toString(),
            utilityAccountId = utility.id,
            providerName = utility.providerName,
            amountPaidCents = utility.amountDueCents,
            paidAtIso = LocalDate.now().toString(),
            confirmationCode = "PAY-${UUID.randomUUID().toString().take(8).uppercase()}",
        )
        receiptsByLease.getOrPut(leaseId) { mutableListOf() }.add(0, receipt)
        return receipt
    }

    fun paymentHistory(leaseId: String): List<PaymentReceipt> =
        receiptsByLease[leaseId].orEmpty()

    private fun account(
        id: String,
        provider: String,
        category: UtilityCategory,
        masked: String,
        cents: Long,
        due: String,
    ) = UtilityAccount(
        id = id,
        providerName = provider,
        category = category,
        accountNumberMasked = masked,
        amountDueCents = cents,
        dueDateIso = due,
        isAutopayEnabled = false,
    )
}
