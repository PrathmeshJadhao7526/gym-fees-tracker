package com.example.somethingapp.data.repository

import com.example.somethingapp.data.dao.PaymentDao
import com.example.somethingapp.data.entity.Payment
import kotlinx.coroutines.flow.Flow

class PaymentRepository(private val paymentDao: PaymentDao) {

    fun getPaymentsByMember(memberId: Long): Flow<List<Payment>> =
        paymentDao.getPaymentsByMember(memberId)

    fun getPaymentsByDateRange(startDate: String, endDate: String): Flow<List<Payment>> =
        paymentDao.getPaymentsByDateRange(startDate, endDate)

    fun getAllPayments(): Flow<List<Payment>> = paymentDao.getAllPayments()

    fun getTotalCollected(startDate: String, endDate: String): Flow<Double> =
        paymentDao.getTotalCollected(startDate, endDate)

    suspend fun getTotalPaidByMember(memberId: Long): Double =
        paymentDao.getTotalPaidByMember(memberId)

    suspend fun getLastPaymentByMember(memberId: Long): Payment? =
        paymentDao.getLastPaymentByMember(memberId)

    fun getPaymentCount(startDate: String, endDate: String): Flow<Int> =
        paymentDao.getPaymentCount(startDate, endDate)

    suspend fun insert(payment: Payment): Long = paymentDao.insert(payment)

    suspend fun delete(payment: Payment) = paymentDao.delete(payment)

    suspend fun deleteById(id: Long) = paymentDao.deleteById(id)
}
