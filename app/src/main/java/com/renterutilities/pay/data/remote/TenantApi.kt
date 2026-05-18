package com.renterutilities.pay.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Tenant-scoped API only. Owner/admin routes live on a separate host and app.
 * Backend must reject tokens with role != renter on these paths.
 */
interface TenantApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("utilities")
    suspend fun listUtilities(
        @Header("Authorization") authorization: String,
    ): List<UtilityAccountDto>

    @GET("utilities/{accountId}/bills")
    suspend fun listBills(
        @Header("Authorization") authorization: String,
        @Path("accountId") accountId: String,
    ): List<UtilityAccountDto>

    @POST("payments")
    suspend fun payBill(
        @Header("Authorization") authorization: String,
        @Body request: PayBillRequest,
    ): PaymentReceiptDto

    @GET("payments/history")
    suspend fun paymentHistory(
        @Header("Authorization") authorization: String,
    ): List<PaymentReceiptDto>
}
