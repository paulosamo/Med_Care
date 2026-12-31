package com.paulosa.medcare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulosa.medcare.data.model.Bill
import com.paulosa.medcare.data.repository.BillingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BillingUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val message: String? = null,
    val bills: List<Bill> = emptyList()
)

class BillingViewModel(
    private val uid: String,
    private val repository: BillingRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BillingUiState())
    val uiState: StateFlow<BillingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.ensureDemoBills(uid)
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(loading = false, error = error.message ?: "Could not load billing.")
                }
            }
            repository.observeBills(uid)
                .catch { error ->
                    _uiState.update {
                        it.copy(loading = false, error = error.message ?: "Could not load billing.")
                    }
                }
                .collect { bills ->
                    _uiState.update {
                        it.copy(loading = false, error = null, bills = bills)
                    }
                }
        }
    }

    fun recordDemoPayment(billId: String) {
        viewModelScope.launch {
            try {
                repository.recordDemoPayment(uid, billId)
                _uiState.update {
                    it.copy(message = "Demo payment recorded. No money was charged.")
                }
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: "Could not update the demo bill.") }
            }
        }
    }
}
