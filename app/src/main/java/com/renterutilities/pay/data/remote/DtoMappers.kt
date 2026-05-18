package com.renterutilities.pay.data.remote

import com.renterutilities.pay.domain.model.PaymentReceipt
import com.renterutilities.pay.domain.model.RenterProfile
import com.renterutilities.pay.domain.model.RenterSession
import com.renterutilities.pay.domain.model.UtilityAccount
import com.renterutilities.pay.domain.model.UtilityCategory

fun RenterDto.toProfile(): RenterProfile =
    RenterProfile(
        id = id,
        fullName = fullName,
        unitLabel = unitLabel,
        leaseId = leaseId,
    )

fun LoginResponse.toSession(): RenterSession =
    RenterSession(
        accessToken = accessToken,
        renter = renter.toProfile(),
    )

fun UtilityAccountDto.toDomain(): UtilityAccount =
    UtilityAccount(
        id = id,
        providerName = providerName,
        category = runCatching { UtilityCategory.valueOf(category.uppercase()) }
            .getOrDefault(UtilityCategory.OTHER),
        accountNumberMasked = accountNumberMasked,
        amountDueCents = amountDueCents,
        dueDateIso = dueDateIso,
        isAutopayEnabled = isAutopayEnabled,
    )

fun PaymentReceiptDto.toDomain(): PaymentReceipt =
    PaymentReceipt(
        id = id,
        utilityAccountId = utilityAccountId,
        providerName = providerName,
        amountPaidCents = amountPaidCents,
        paidAtIso = paidAtIso,
        confirmationCode = confirmationCode,
    )
