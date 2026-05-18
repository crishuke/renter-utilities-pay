package com.renterutilities.pay.data.repository

import com.renterutilities.pay.data.remote.LoginRequest
import com.renterutilities.pay.data.remote.PayBillRequest
import com.renterutilities.pay.data.remote.TenantApi
import com.renterutilities.pay.data.remote.toDomain
import com.renterutilities.pay.data.remote.toSession
import com.renterutilities.pay.data.session.SessionStore
import com.renterutilities.pay.domain.model.PaymentReceipt
import com.renterutilities.pay.domain.model.RenterSession
import com.renterutilities.pay.domain.model.UtilityAccount
import kotlinx.coroutines.flow.Flow

class TenantRepository(
    private val api: TenantApi,
    private val sessionStore: SessionStore,
    private val demoDataSource: DemoTenantDataSource,
    private val useDemoBackend: Boolean,
) {
    val session: Flow<RenterSession?> = sessionStore.sessionFlow

    suspend fun login(email: String, password: String, leaseCode: String): Result<RenterSession> =
        runCatching {
            val session = if (useDemoBackend) {
                demoDataSource.login(email, password, leaseCode)
            } else {
                api.login(LoginRequest(email, password, leaseCode)).toSession()
            }
            sessionStore.save(session)
            session
        }

    suspend fun logout() {
        sessionStore.clear()
    }

    suspend fun loadUtilities(session: RenterSession): Result<List<UtilityAccount>> =
        runCatching {
            if (useDemoBackend) {
                demoDataSource.utilitiesFor(session.renter.leaseId)
            } else {
                api.listUtilities(bearer(session.accessToken)).map { it.toDomain() }
            }
        }

    suspend fun payBill(
        session: RenterSession,
        billId: String,
        paymentMethodId: String,
    ): Result<PaymentReceipt> =
        runCatching {
            if (useDemoBackend) {
                demoDataSource.payBill(session.renter.leaseId, billId)
            } else {
                api.payBill(
                    bearer(session.accessToken),
                    PayBillRequest(billId, paymentMethodId),
                ).toDomain()
            }
        }

    suspend fun paymentHistory(session: RenterSession): Result<List<PaymentReceipt>> =
        runCatching {
            if (useDemoBackend) {
                demoDataSource.paymentHistory(session.renter.leaseId)
            } else {
                api.paymentHistory(bearer(session.accessToken)).map { it.toDomain() }
            }
        }

    private fun bearer(token: String) = "Bearer $token"
}
