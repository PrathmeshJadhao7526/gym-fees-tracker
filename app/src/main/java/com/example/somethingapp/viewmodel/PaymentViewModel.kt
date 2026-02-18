package com.example.somethingapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.somethingapp.GymFeesApp
import com.example.somethingapp.data.entity.Payment
import com.example.somethingapp.data.repository.PaymentRepository
import com.example.somethingapp.util.DateUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PaymentViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as GymFeesApp).database
    private val paymentRepo = PaymentRepository(db.paymentDao())

    private val _memberPayments = MutableStateFlow<List<Payment>>(emptyList())
    val memberPayments: StateFlow<List<Payment>> = _memberPayments.asStateFlow()

    fun loadPaymentsForMember(memberId: Long) {
        viewModelScope.launch {
            paymentRepo.getPaymentsByMember(memberId).collect { payments ->
                _memberPayments.value = payments
            }
        }
    }

    fun recordPayment(
        memberId: Long,
        amount: Double,
        date: String,
        method: String,
        note: String?,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            paymentRepo.insert(
                Payment(
                    memberId = memberId,
                    amount = amount,
                    date = date,
                    method = method,
                    note = note,
                    createdAt = DateUtils.nowTimestamp()
                )
            )
            onComplete()
        }
    }

    fun deletePayment(paymentId: Long) {
        viewModelScope.launch {
            paymentRepo.deleteById(paymentId)
        }
    }

    // For reports
    fun getPaymentsByDateRange(startDate: String, endDate: String): Flow<List<Payment>> =
        paymentRepo.getPaymentsByDateRange(startDate, endDate)

    fun getTotalCollected(startDate: String, endDate: String): Flow<Double> =
        paymentRepo.getTotalCollected(startDate, endDate)

    fun getPaymentCount(startDate: String, endDate: String): Flow<Int> =
        paymentRepo.getPaymentCount(startDate, endDate)

    fun getAllPayments(): Flow<List<Payment>> = paymentRepo.getAllPayments()
}
