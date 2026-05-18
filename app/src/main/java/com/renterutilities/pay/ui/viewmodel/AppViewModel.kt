package com.renterutilities.pay.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.renterutilities.pay.data.repository.TenantRepository
import com.renterutilities.pay.domain.model.PaymentReceipt
import com.renterutilities.pay.domain.model.RenterSession
import com.renterutilities.pay.domain.model.UtilityAccount
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val repository: TenantRepository,
) : ViewModel() {
    val session = repository.session.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        null,
    )

    var utilities by mutableStateOf<List<UtilityAccount>>(emptyList())
        private set

    var paymentHistory by mutableStateOf<List<PaymentReceipt>>(emptyList())
        private set

    var lastReceipt by mutableStateOf<PaymentReceipt?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            session.collect { active ->
                if (active != null) {
                    refresh(active)
                } else {
                    utilities = emptyList()
                    paymentHistory = emptyList()
                }
            }
        }
    }

    fun login(
        email: String,
        password: String,
        leaseCode: String,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.login(email, password, leaseCode)
                .onSuccess { onSuccess() }
                .onFailure { errorMessage = it.message ?: "Login failed." }
            isLoading = false
        }
    }

    fun refresh(session: RenterSession) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.loadUtilities(session)
                .onSuccess { utilities = it }
                .onFailure { errorMessage = it.message }
            repository.paymentHistory(session)
                .onSuccess { paymentHistory = it }
            isLoading = false
        }
    }

    fun pay(
        session: RenterSession,
        billId: String,
        onSuccess: (PaymentReceipt) -> Unit,
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.payBill(session, billId, paymentMethodId = "demo-card")
                .onSuccess { receipt ->
                    lastReceipt = receipt
                    refresh(session)
                    onSuccess(receipt)
                }
                .onFailure { errorMessage = it.message ?: "Payment failed." }
            isLoading = false
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            utilities = emptyList()
            paymentHistory = emptyList()
            lastReceipt = null
            onComplete()
        }
    }
}

class AppViewModelFactory(
    private val repository: TenantRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            return AppViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
