package com.renterutilities.pay.data.remote

import com.squareup.moshi.Json

data class LoginRequest(
  @Json(name = "email") val email: String,
  @Json(name = "password") val password: String,
  @Json(name = "lease_code") val leaseCode: String,
)

data class LoginResponse(
  @Json(name = "access_token") val accessToken: String,
  @Json(name = "renter") val renter: RenterDto,
)

data class RenterDto(
  @Json(name = "id") val id: String,
  @Json(name = "full_name") val fullName: String,
  @Json(name = "unit_label") val unitLabel: String,
  @Json(name = "lease_id") val leaseId: String,
)

data class UtilityAccountDto(
  @Json(name = "id") val id: String,
  @Json(name = "provider_name") val providerName: String,
  @Json(name = "category") val category: String,
  @Json(name = "account_number_masked") val accountNumberMasked: String,
  @Json(name = "amount_due_cents") val amountDueCents: Long,
  @Json(name = "due_date") val dueDateIso: String,
  @Json(name = "autopay_enabled") val isAutopayEnabled: Boolean,
)

data class PayBillRequest(
  @Json(name = "bill_id") val billId: String,
  @Json(name = "payment_method_id") val paymentMethodId: String,
)

data class PaymentReceiptDto(
  @Json(name = "id") val id: String,
  @Json(name = "utility_account_id") val utilityAccountId: String,
  @Json(name = "provider_name") val providerName: String,
  @Json(name = "amount_paid_cents") val amountPaidCents: Long,
  @Json(name = "paid_at") val paidAtIso: String,
  @Json(name = "confirmation_code") val confirmationCode: String,
)
